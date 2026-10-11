package com.groid.cinematics.lore.helvar.army;

import com.groid.cinematics.lore.helvar.Bearers;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/**
 * How the host fights as one. <b>Perception:</b> a unit acts on what it sees (line of sight within {@link #SIGHT}) and hears
 * ({@link #HEAR}, a sneaking player half that); the first to notice shouts, and everything of its host within {@link #SHOUT} turns on
 * the same player. A player who strikes one is noticed by all near it. They keep to a target they can see and let it go after
 * {@link #LOSE} ticks without sight.
 * <b>The line:</b> nothing of Helvar's ever targets or hurts another of his (whatever mod its body is from), and no single blow can
 * take more than a fraction of what a unit has, so the host cannot be cut down one blow at a time.
 */
public final class Aggro {
    public static final double SIGHT = 30, HEAR = 11, SHOUT = 28, STRIKE_ALERT = 42;
    public static final int LOSE = 20 * 14;
    private static final String SEEN = "GroidSeen";
    /** Game time at which the director last held this unit in formation (it takes no player as a target while it is fresh). */
    public static final String HOLD = "GroidHold";

    public static final double HOST_REACH = 90;

    private Aggro() {}

    /** The nearest survival player within {@code reach} of this unit, seen or not (the host does not lose anyone behind a wall or a bush). */
    public static ServerPlayer nearestPlayer(ServerLevel level, Mob m, double reach) {
        ServerPlayer best = null;
        double bd = reach * reach;
        for (ServerPlayer p : level.players()) {
            if (p.isSpectator() || p.isCreative() || !p.isAlive()) continue;
            double d = m.distanceToSqr(p);
            if (d < bd) { best = p; bd = d; }
        }
        return best;
    }

    public static boolean hosts(LivingEntity e) {
        return e instanceof Mob && Abilities.helvars(e);
    }

    /** The player this unit sees or hears now, or null. */
    public static Player notice(ServerLevel level, Mob m) {
        Player best = null;
        double bd = 1e9;
        for (Player p : level.players()) {
            if (p.isSpectator() || p.isCreative() || !p.isAlive()) continue;
            double d = m.distanceTo(p);
            boolean hear = d < (p.isShiftKeyDown() ? HEAR * 0.5 : HEAR);
            if (d < bd && (hear || (d < SIGHT && m.hasLineOfSight(p) && facing(m, p)))) {
                best = p;
                bd = d;
            }
        }
        return best;
    }

    /** Within a wide cone of where it looks (or close enough to be felt). */
    private static boolean facing(Mob m, Player p) {
        if (m.distanceTo(p) < 7) return true;
        var look = m.getViewVector(1F).multiply(1, 0, 1);
        var to = p.position().subtract(m.position()).multiply(1, 0, 1);
        if (look.lengthSqr() < 1e-4 || to.lengthSqr() < 1e-4) return true;
        return look.normalize().dot(to.normalize()) > -0.2;
    }

    /** {@code by} noticed {@code who}: it and every one of its host near it turn on them. */
    public static void alert(ServerLevel level, Mob by, LivingEntity who, double radius) {
        String host = by.getPersistentData().getString(Units.HOST), camp = by.getPersistentData().getString("GroidCamp");
        for (Mob m : level.getEntitiesOfClass(Mob.class, by.getBoundingBox().inflate(radius, 12, radius), m -> m.isAlive() && hosts(m))) {
            CompoundTagHolder h = new CompoundTagHolder(m);
            boolean same = (!host.isEmpty() && host.equals(h.host)) || (!camp.isEmpty() && camp.equals(h.camp)) || m == by;
            if (!same || m instanceof HostEntities.Ephemeral || m.getPersistentData().getBoolean("GroidStandard")) continue;
            if (m.getTarget() == null || !m.getTarget().isAlive()) m.setTarget(who);
            m.getPersistentData().putLong(SEEN, level.getGameTime());
        }
    }

    private record CompoundTagHolder(String host, String camp) {
        CompoundTagHolder(Mob m) {
            this(m.getPersistentData().getString(Units.HOST), m.getPersistentData().getString("GroidCamp"));
        }
    }

    /** Called every so often for a unit that has a target: refresh while it sees it, drop it after {@link #LOSE} without. */
    public static void keep(ServerLevel level, Mob m) {
        LivingEntity t = m.getTarget();
        if (t == null) return;
        long now = level.getGameTime();
        if (!t.isAlive() || m.distanceTo(t) > 70 || (t instanceof Player p && (p.isSpectator() || p.isCreative()))) {
            m.setTarget(null);
            return;
        }
        if (m.hasLineOfSight(t) || m.distanceTo(t) < 8) m.getPersistentData().putLong(SEEN, now);
        else if (now - m.getPersistentData().getLong(SEEN) > LOSE) m.setTarget(null);
    }

    // ------------------------------------------------------------------ the line

    @SubscribeEvent
    public static void target(LivingChangeTargetEvent e) {
        if (e.getNewTarget() != null && hosts(e.getEntity()) && hosts(e.getNewTarget())) e.setCanceled(true);
        else if (e.getNewTarget() instanceof Player && hosts(e.getEntity()) && e.getEntity().level().getGameTime() - e.getEntity().getPersistentData().getLong(HOLD) < 30
                && e.getEntity().getPersistentData().contains(HOLD)) e.setCanceled(true);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void attacked(LivingAttackEvent e) {
        if (!hosts(e.getEntity())) return;
        var src = e.getSource().getEntity();
        if (src instanceof LivingEntity le && le != e.getEntity() && hosts(le)) e.setCanceled(true);
    }

    /** What its arrows carry: the wither, applied on a hit (an arrow with an effect trails potion swirls through the air). */
    @SubscribeEvent
    public static void arrowWither(LivingHurtEvent e) {
        if (e.getSource().getDirectEntity() != null && e.getSource().getDirectEntity().getPersistentData().getBoolean("GroidKeptArrow") && !hosts(e.getEntity()))
            e.getEntity().addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.WITHER, 70, 0));
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void hurt(LivingHurtEvent e) {
        LivingEntity v = e.getEntity();
        if (!(v.level() instanceof ServerLevel level) || !hosts(v) || v instanceof HostEntities.Ephemeral || v instanceof com.groid.cinematics.lore.helvar.clone.SoulClone) return;
        if (!(e.getSource().getEntity() instanceof LivingEntity by) || hosts(by)) return;
        // no one blow takes more than a share of it
        float cap = Math.max(10F, v.getMaxHealth() * 0.12F);
        if (e.getAmount() > cap) e.setAmount(cap);
        // struck: the host near it turns on whoever did it
        if (v instanceof Mob m && by instanceof Player p && !p.isCreative() && !p.isSpectator()) alert(level, m, p, STRIKE_ALERT);
    }
}
