package com.groid.cinematics.ecology;

import com.groid.cinematics.ecology.den.Dens;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * GROID: how a wild beast behaves (docs/proposals/BEAST_ECOLOGY.md, "Temper"). Every den resident and roamer:
 * <ul>
 * <li><b>Hostile to everything.</b> A player in sight range (40) is its target first; with none, it hunts the nearest other creature within 24 (cattle,
 * villagers, monsters, anything living that is not another beast; the Popo herds are prey too). The land around a beast empties.</li>
 * <li><b>Hard for anything but a player to hurt.</b> Damage from mobs, other beasts and the world takes a tenth; only a player (or a player's pet or
 * projectile) deals full damage. It never chokes in a wall or a crowd (big bodies in tight places).</li>
 * <li><b>A resident keeps to its den.</b> It patrols up to 24 blocks round its home, hunts up to 56 from it, and gives up a chase that drags past 72
 * and walks home. A roamer wanders where it likes.</li>
 * </ul>
 * Prey herds (the Popo) do not hunt.
 */
public final class Temper {
    public static final String HOME = "groid_home";
    private static final int PATROL = 24, HUNT_FROM_HOME = 56, GIVE_UP = 72, SIGHT_PLAYER = 40, SIGHT_PREY = 24;
    private static final Set<Mob> WILD = Collections.newSetFromMap(new WeakHashMap<>());

    private Temper() {}

    public static void init() {
        MinecraftForge.EVENT_BUS.addListener(Temper::join);
        MinecraftForge.EVENT_BUS.addListener(Temper::leave);
        MinecraftForge.EVENT_BUS.addListener(Temper::tick);
        MinecraftForge.EVENT_BUS.addListener(Temper::hurt);
    }

    public static boolean wild(Entity e) {
        return e.getTags().contains(Roaming.TAG) || e.getTags().contains(Dens.RESIDENT_TAG);
    }

    private static boolean prey(Entity e) {
        return e.getType().builtInRegistryHolder().key().location().getPath().equals("m3h_popo");
    }

    private static void join(EntityJoinLevelEvent e) {
        if (!e.getLevel().isClientSide && e.getEntity() instanceof Mob m && wild(m)) WILD.add(m);
    }

    private static void leave(EntityLeaveLevelEvent e) {
        if (e.getEntity() instanceof Mob m) WILD.remove(m);
    }

    private static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        long now = e.getServer().getTickCount();
        for (Mob m : WILD.toArray(new Mob[0])) {
            if (!m.isAlive() || m.level().isClientSide || (now + m.getId()) % 20 != 0) continue;
            think(m);
        }
    }

    private static void think(Mob m) {
        BlockPos home = m.getPersistentData().contains(HOME) ? BlockPos.of(m.getPersistentData().getLong(HOME)) : null;
        LivingEntity t = m.getTarget();
        // a chase that has dragged the resident too far from home ends
        if (home != null && t != null && (t.distanceToSqr(Vec3.atCenterOf(home)) > (double) GIVE_UP * GIVE_UP || m.distanceToSqr(Vec3.atCenterOf(home)) > (double) GIVE_UP * GIVE_UP)) {
            m.setTarget(null);
            walk(m, home, 8);
            return;
        }
        if (prey(m)) return;
        boolean keep = t != null && t.isAlive() && !(t instanceof Player p && (p.isCreative() || p.isSpectator()));
        if (!(keep && t instanceof Player)) {           // a player always takes over from prey
            LivingEntity player = m.level().getNearestPlayer(m.getX(), m.getY(), m.getZ(), SIGHT_PLAYER,
                    en -> en instanceof Player p && !p.isCreative() && !p.isSpectator() && (home == null || p.distanceToSqr(Vec3.atCenterOf(home)) < (double) HUNT_FROM_HOME * HUNT_FROM_HOME));
            if (player != null) { m.setTarget(player); return; }
        }
        if (keep) return;
        AABB around = m.getBoundingBox().inflate(SIGHT_PREY, 12, SIGHT_PREY);
        LivingEntity best = null;
        double bd = Double.MAX_VALUE;
        for (LivingEntity c : m.level().getEntitiesOfClass(LivingEntity.class, around, c -> c != m && c.isAlive() && !(c instanceof Player) && !(c instanceof ArmorStand)
                && (!wild(c) || prey(c)) && !c.isInvulnerable())) {
            if (home != null && c.distanceToSqr(Vec3.atCenterOf(home)) > (double) HUNT_FROM_HOME * HUNT_FROM_HOME) continue;
            double d = c.distanceToSqr(m);
            if (d < bd) { bd = d; best = c; }
        }
        if (best != null) { m.setTarget(best); return; }
        if (home == null) return;
        // nothing to kill: patrol the den, and come back when it has strayed
        double away = Math.sqrt(m.distanceToSqr(Vec3.atCenterOf(home)));
        if (away > PATROL + 8) walk(m, home, 8);
        else if (m.getNavigation().isDone() && m.getRandom().nextInt(4) == 0) walk(m, home, PATROL);
    }

    private static void walk(Mob m, BlockPos home, int spread) {
        int x = home.getX() + m.getRandom().nextInt(spread * 2 + 1) - spread, z = home.getZ() + m.getRandom().nextInt(spread * 2 + 1) - spread;
        m.getNavigation().moveTo(x + .5, home.getY(), z + .5, 1.0);
    }

    private static void hurt(LivingHurtEvent e) {
        LivingEntity v = e.getEntity();
        if (v.level().isClientSide || !wild(v)) return;
        var src = e.getSource();
        if (src.is(DamageTypes.IN_WALL) || src.is(DamageTypes.CRAMMING)) { e.setCanceled(true); return; }
        if (src.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;    // /kill, the void
        Entity by = src.getEntity();
        boolean player = by instanceof Player || (by instanceof OwnableEntity o && o.getOwner() instanceof Player);
        if (!player) e.setAmount(e.getAmount() * 0.1F);
    }

    /** Marks a beast as living at this spot (a den resident). */
    public static void home(Mob m, BlockPos at) {
        m.getPersistentData().putLong(HOME, at.asLong());
    }

}
