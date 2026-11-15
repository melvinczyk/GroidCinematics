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

import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.event.entity.EntityMobGriefingEvent;
import net.minecraftforge.eventbus.api.Event;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

/**
 * GROID: how a wild beast behaves (docs/proposals/BEAST_ECOLOGY.md, "Temper"). Every den resident and roamer:
 * <ul>
 * <li><b>Hostile to everything.</b> A player in sight range (40) is its target first; with none, it hunts the nearest other creature within 24 (cattle,
 * villagers, monsters, anything living that is not another beast; the Popo herds are prey too). The land around a beast empties.</li>
 * <li><b>Hard for anything but a player to hurt.</b> Damage from mobs, other beasts and the world takes a tenth; only a player (or a player's pet or
 * projectile) deals full damage. It never chokes in a wall or a crowd; a body found inside blocks is moved to the nearest spot it fits.</li>
 * <li><b>A resident keeps to its den.</b> It patrols up to 24 blocks round its home, hunts up to 56 from it, and gives up a chase that drags past 72
 * and walks home. A roamer wanders where it likes.</li>
 * </ul>
 * Prey herds (the Popo) do not hunt.
 */
public final class Temper {
    public static final String HOME = "groid_home";
    private static final boolean DEBUG = Boolean.getBoolean("groidcine.temperlog") || !System.getProperty("groidcine.autoshot", "").isEmpty();
    private static final int PATROL = 24, HUNT_FROM_HOME = 56, GIVE_UP = 72, SIGHT_PLAYER = 40, SIGHT_PREY = 24;
    private static final Set<Mob> WILD = Collections.newSetFromMap(new WeakHashMap<>());
    /** Per beast: where it was at the last progress sample, and how many samples running it has wanted to move and not. */
    private static final Map<Mob, double[]> PROGRESS = new WeakHashMap<>();

    private Temper() {}

    public static void init() {
        MinecraftForge.EVENT_BUS.addListener(Temper::join);
        MinecraftForge.EVENT_BUS.addListener(Temper::leave);
        MinecraftForge.EVENT_BUS.addListener(Temper::tick);
        MinecraftForge.EVENT_BUS.addListener(Temper::hurt);
        MinecraftForge.EVENT_BUS.addListener(net.minecraftforge.eventbus.api.EventPriority.LOWEST, Temper::griefing);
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
        if (com.groid.cinematics.added.beast.Hunt.away(m)) return;   // fleeing to its den or asleep there: the Hunt has it
        BlockPos home = m.getPersistentData().contains(HOME) ? BlockPos.of(m.getPersistentData().getLong(HOME)) : null;
        if (unstick(m, home)) return;
        if (progress(m, home)) return;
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
        // aim only at spots its body fits (a big beast sent to a point inside a den wall pushes into the rock)
        for (int tries = 0; tries < 6; tries++) {
            int x = home.getX() + m.getRandom().nextInt(spread * 2 + 1) - spread, z = home.getZ() + m.getRandom().nextInt(spread * 2 + 1) - spread;
            BlockPos at = freeSpot(m, new BlockPos(x, home.getY(), z), 2);
            if (at != null) { m.getNavigation().moveTo(at.getX() + .5, at.getY(), at.getZ() + .5, 1.0); return; }
        }
    }

    /**
     * A beast whose body is inside blocks is moved to the nearest spot it fits. Causes: a den is written chunk by chunk, so the rock of the
     * resident's neighbouring chunks lands round it after it is placed; a big body shoved into a den mouth or wall. Two checks in a row (2 s)
     * before it moves, so a beast brushing a wall in a fight is left alone. Returns true when it moved.
     */
    private static boolean unstick(Mob m, BlockPos home) {
        var tag = m.getPersistentData();
        if (fits(m.level(), m.getBoundingBox().deflate(0.15))) { tag.remove("groid_stuck"); return false; }
        int n = tag.getInt("groid_stuck") + 1;
        tag.putInt("groid_stuck", n);
        if (n < 2) return false;
        BlockPos at = freeSpot(m, m.blockPosition(), 10);
        if (at == null && home != null) at = freeSpot(m, home, 16);
        if (at == null) return false;
        m.getNavigation().stop();
        m.teleportTo(at.getX() + .5, at.getY(), at.getZ() + .5);
        tag.remove("groid_stuck");
        return true;
    }

    /**
     * Never stuck (owner, 2026-11-14): every 3 s a beast that wants to move (a target, a path, or strayed from home) and has not moved a block is
     * blocked. First it digs: every block in its way that its strength allows goes (all beasts: soil, sand, wood, leaves, plants, glass, wool; big
     * ones, 2 blocks wide or 150 health and up, stone and deepslate too; never anything unbreakable, a block entity, obsidian or a den's crying
     * obsidian). After 12 s blocked it is moved: near its target, else home, else the surface over it (a beast fallen into a cave).
     */
    private static boolean progress(Mob m, BlockPos home) {
        if ((m.level().getGameTime() + m.getId()) % 60 >= 20) return false;          // one sample in three thinks
        LivingEntity t = m.getTarget();
        boolean target = t != null && t.isAlive();
        boolean strayed0 = home != null && m.distanceToSqr(Vec3.atCenterOf(home)) > (double) (PATROL + 8) * (PATROL + 8);

        Vec3 goal0 = target ? t.position() : home != null ? Vec3.atBottomCenterOf(home) : null;
        boolean strayed = strayed0;
        if (goal0 == null && fallen(m)) { goal0 = Vec3.atBottomCenterOf(surface(m)); strayed = true; }     // nothing to chase, no home: back up to the light
        boolean wants = target && m.distanceToSqr(t) > Math.pow(m.getBbWidth() / 2 + t.getBbWidth() / 2 + 2.5, 2) || !m.getNavigation().isDone() || strayed;
        double gd = goal0 == null ? 0 : goal0.distanceTo(m.position());
        double[] last = PROGRESS.get(m);
        if (last == null || !wants) { PROGRESS.put(m, new double[]{m.getX(), m.getY(), m.getZ(), 0, gd}); return false; }
        double moved = Math.sqrt(m.distanceToSqr(last[0], last[1], last[2]));
        double rose = m.getY() - last[1];
        boolean below = goal0 != null && goal0.y - m.getY() > 3;           // fallen in a hole or a cave under its goal
        boolean closer = gd < last[4] - 1.0;
        last[0] = m.getX(); last[1] = m.getY(); last[2] = m.getZ(); last[4] = Math.min(last[4], gd);
        // progress: it moved and (when its goal is above it) it climbed or got closer; shuffling round a pit is not progress
        if (moved > 1.0 && (below ? rose >= 2.0 : true) || !below && closer) { last[3] = 0; return false; }
        last[3]++;
        if (DEBUG) com.groid.cinematics.GroidCinematics.LOG.info("[temper] {} blocked {} (target {}, home {}, nav done {})", m.getType().getDescriptionId(), (int) last[3],
                target ? t.getType().getDescriptionId() : "none", home, m.getNavigation().isDone());
        Vec3 goal = goal0;
        if (last[3] < 4) {
            if (goal != null) dig(m, goal);
            if (strayed && !target && home != null && m.getNavigation().isDone()) walk(m, home, 8);
            return false;
        }
        BlockPos at = null;
        if (target && t.distanceToSqr(m) < 64 * 64) at = freeSpot(m, t.blockPosition(), 6);
        if (at == null && home != null) at = freeSpot(m, home, 12);
        if (at == null) at = freeSpot(m, surface(m), 8);
        last[3] = 0;
        if (at == null) return false;
        if (DEBUG) com.groid.cinematics.GroidCinematics.LOG.info("[temper] {} moved out to {}", m.getType().getDescriptionId(), at.toShortString());
        m.getNavigation().stop();
        m.teleportTo(at.getX() + .5, at.getY(), at.getZ() + .5);
        return true;
    }

    /** The ground round it: the highest surface on a ring just past its body (the floor of a pit or shaft it is in does not count). */
    private static BlockPos surface(Mob m) {
        int r = (int) Math.ceil(m.getBbWidth() / 2) + 3;
        BlockPos best = m.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, m.blockPosition());
        for (int a = 0; a < 8; a++) {
            BlockPos p = m.level().getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    m.blockPosition().offset((int) Math.round(r * Math.cos(a * Math.PI / 4)), 0, (int) Math.round(r * Math.sin(a * Math.PI / 4))));
            if (p.getY() > best.getY()) best = p;
        }
        return best;
    }

    /** More than 4 blocks below the ground round it (in a pit, a shaft, a cave), and not a beast that lives in caves or water. */
    private static boolean fallen(Mob m) {
        if (surface(m).getY() - m.getY() <= 4 || m.isInWater()) return false;
        String path = m.getType().builtInRegistryHolder().key().location().getPath();
        for (Habitats.Habitat h : Habitats.ALL)
            if (h.id().equals(path)) return h.place() != Habitats.Place.CAVE && h.place() != Habitats.Place.WATER;
        return true;
    }

    /** Breaks what stands between the beast and its goal: its own body's slab pushed two blocks toward the goal, from a block over its feet up
     * (down too when the goal is below it, up through the roof when above). */
    private static void dig(Mob m, Vec3 goal) {
        var lvl = m.level();
        Vec3 d = goal.subtract(m.position());
        Vec3 flat = new Vec3(d.x, 0, d.z);
        if (flat.lengthSqr() > 1e-4) flat = flat.normalize().scale(2.0);
        // up: a staircase (the block at its feet ahead stays as the next step, everything over it goes); down: through the floor; level: its body's slab
        AABB box = m.getBoundingBox().move(flat.x, 0, flat.z);
        double minY = box.minY + (d.y > 2 ? 1.0 : d.y < -2 ? -1 : 0.5), maxY = box.maxY + (d.y > 2 ? 2 : 0);
        boolean strong = m.getBbWidth() >= 4.0 || m.getMaxHealth() >= 300;
        int broke = 0, cap = Math.max(48, (int) (m.getBbWidth() * m.getBbWidth() * 4));     // enough for a big body's slab
        for (BlockPos p : BlockPos.betweenClosed((int) Math.floor(box.minX), (int) Math.floor(minY), (int) Math.floor(box.minZ),
                (int) Math.floor(box.maxX), (int) Math.floor(maxY), (int) Math.floor(box.maxZ))) {
            if (broke >= cap) break;
            BlockState s = lvl.getBlockState(p);
            if (s.isAir() || s.getCollisionShape(lvl, p).isEmpty() && !s.is(BlockTags.LEAVES)) continue;
            if (!breakable(lvl, p, s, strong)) continue;
            lvl.destroyBlock(p, false, m);
            broke++;
        }
        if (DEBUG) com.groid.cinematics.GroidCinematics.LOG.info("[temper] {} dug {} blocks", m.getType().getDescriptionId(), broke);
    }

    private static boolean breakable(net.minecraft.world.level.Level lvl, BlockPos p, BlockState s, boolean strong) {
        float h = s.getDestroySpeed(lvl, p);
        if (h < 0 || lvl.getBlockEntity(p) != null) return false;
        if (s.is(net.minecraft.world.level.block.Blocks.OBSIDIAN) || s.is(net.minecraft.world.level.block.Blocks.CRYING_OBSIDIAN)) return false;
        if (s.is(BlockTags.MINEABLE_WITH_SHOVEL) || s.is(BlockTags.MINEABLE_WITH_AXE) || s.is(BlockTags.MINEABLE_WITH_HOE) || s.is(BlockTags.LEAVES)) return h <= 3.0F;
        if (h <= 0.6F) return true;                                         // glass, wool, plants, ice
        return strong && s.is(BlockTags.MINEABLE_WITH_PICKAXE) && h <= 3.5F;   // stone, deepslate, cobblestone, not ores' deep kin or metal
    }

    /** Wild beasts always pass the mobGriefing check, whatever the game rule or the config says (their own attacks break the land too). */
    private static void griefing(EntityMobGriefingEvent e) {
        if (e.getEntity() != null && wild(e.getEntity())) e.setResult(Event.Result.ALLOW);
    }

    /** The nearest spot (by distance, within r across and a little up and down) where the mob's body fits and it stands on something. */
    public static BlockPos freeSpot(Mob m, BlockPos near, int r) {
        var lvl = m.level();
        double w = m.getBbWidth() / 2, h = m.getBbHeight();
        BlockPos best = null;
        double bd = Double.MAX_VALUE;
        for (int dx = -r; dx <= r; dx++)
            for (int dz = -r; dz <= r; dz++) {
                double d0 = dx * dx + dz * dz;
                if (d0 > r * r || d0 >= bd) continue;
                for (int dy = -4; dy <= 6; dy++) {
                    BlockPos p = near.offset(dx, dy, dz);
                    double d = d0 + dy * dy * 2;
                    if (d >= bd || !lvl.hasChunkAt(p)) continue;
                    if (lvl.getBlockState(p.below()).getCollisionShape(lvl, p.below()).isEmpty() && lvl.getFluidState(p.below()).isEmpty() && !m.isNoGravity()) continue;
                    AABB box = new AABB(p.getX() + .5 - w, p.getY(), p.getZ() + .5 - w, p.getX() + .5 + w, p.getY() + h, p.getZ() + .5 + w);
                    if (fits(lvl, box)) { best = p; bd = d; }
                }
            }
        return best;
    }

    private static boolean fits(net.minecraft.world.level.Level lvl, AABB box) {
        return lvl.noCollision(box);           // blocks (and hard bodies like boats); other mobs do not count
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
