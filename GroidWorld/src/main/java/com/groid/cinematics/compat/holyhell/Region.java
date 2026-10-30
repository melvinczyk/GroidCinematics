package com.groid.cinematics.compat.holyhell;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.helvar.army.HostDirector;
import com.groid.cinematics.openhand.HandCast;
import com.groid.cinematics.openhand.HandFx;
import com.groid.cinematics.openhand.calling.Calling;
import com.groid.cinematics.wisp.WispBases;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * <b>The altar's land</b> (needs HolyHell): while an altar stands (once its rite has begun) the cult spreads over the land about it, and every body out there feeds
 * its veil ({@link Veil}).
 * <ul>
 * <li><b>Zealot packs</b> (three to a pack, two packs, three at night) run 55-75 blocks out, hunt players and drag the land's beasts to the altar ({@link Zealot}).</li>
 * <li><b>An Offering swarm</b> (six) circles over the altar's land and dives on whoever flies ({@link Offering}).</li>
 * <li><b>A Seraph</b> hangs over the village nearest the altar (within 160), or over the altar with none ({@link Seraph}).</li>
 * <li><b>Raids</b>, every {@code cultRaidMinutes}: a Penitent leads three Zealots and three Offerings on the player base nearest the altar (within 400; a player's
 *     bed when no base is known), the way Helvar's hosts march on bases. They come while someone is there to meet them, they take the base's animals, and when
 *     the Penitent falls the rest sink. Left alone they go back into the ground after six minutes.</li>
 * </ul>
 * Never on Peaceful, never before the rite, nothing spawned where no player is within 200 blocks (what is out there stays).
 */
public final class Region {
    static final String RAID = "GroidCultRaid", RAID_AT = "GroidCultRaidAt";
    static final String PACK = "pack", SWARM = "swarm", WATCH = "watch", RAIDER = "raid";
    private static final int RAID_TICKS = 6 * 60 * 20;
    private static final Map<UUID, Integer> COUNTS = new HashMap<>();
    private static final Map<UUID, long[]> NEXT = new HashMap<>();             // per altar: next pack, next offering, next raid

    private Region() {}

    /** How many of the cult are out on this altar's land (last counted; what feeds its veil). */
    public static int count(UUID site) {
        return COUNTS.getOrDefault(site, 0);
    }

    static void forget(UUID site) {
        COUNTS.remove(site);
        NEXT.remove(site);
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || e.getServer().getTickCount() % 20 != 3) return;
        ServerLevel ow = e.getServer().overworld();
        boolean on = CineConfig.HOLY_CULT.get() && ow.getDifficulty() != Difficulty.PEACEFUL;
        long now = ow.getGameTime();
        for (Calling.Altar a : Calling.living(e.getServer())) {
            List<Mob> land = ow.getEntitiesOfClass(Mob.class, new AABB(a.pos()).inflate(420, 120, 420), m -> m.isAlive() && Cult.ours(m, a.id())
                    && !Veil.ANCHOR.equals(m.getPersistentData().getString(Veil.ROLE)));
            COUNTS.put(a.id(), land.size());
            raids(ow, land, now);
            if (!on || a.phase() == Calling.Phase.GATHER || !ow.hasChunkAt(a.pos()) || ow.getNearestPlayer(a.pos().getX(), a.pos().getY(), a.pos().getZ(), 200, false) == null) continue;
            long[] next = NEXT.computeIfAbsent(a.id(), k -> new long[]{now, now, now + 4 * 60 * 20});
            int packs = (int) land.stream().filter(m -> PACK.equals(role(m))).count();
            if (packs < (ow.isNight() ? 9 : 6) && now >= next[0]) {
                pack(ow, a);
                next[0] = now + 30 * 20;
            }
            if (land.stream().filter(m -> SWARM.equals(role(m))).count() < 6 && now >= next[1]) {
                Vec3 c = Vec3.atBottomCenterOf(a.pos()).add(ow.random.nextGaussian() * 8, 18, ow.random.nextGaussian() * 8);
                Offering o = spawn(ow, HolyHellCompat.OFFERING, c, a.id(), SWARM);
                if (o != null) o.post(Vec3.atBottomCenterOf(a.pos()));
                next[1] = now + 5 * 20;
            }
            if (land.stream().noneMatch(m -> WATCH.equals(role(m)))) watch(ow, a);
            if (now >= next[2]) next[2] = now + (raid(ow, a) ? CineConfig.CULT_RAID_MINUTES.get() * 60 * 20L : 60 * 20L);
        }
    }

    private static String role(Mob m) {
        return m.getPersistentData().getString(Veil.ROLE);
    }

    /** Three Zealots climb out together, 55-75 blocks from the altar. */
    private static void pack(ServerLevel ow, Calling.Altar a) {
        Vec3 at = around(ow, a.pos(), 55 + ow.random.nextInt(20));
        if (at == null) return;
        for (int i = 0; i < 3; i++) spawn(ow, HolyHellCompat.ZEALOT, at.add(ow.random.nextGaussian() * 2, 0, ow.random.nextGaussian() * 2), a.id(), PACK);
        ow.playSound(null, BlockPos.containing(at), SoundEvents.WOLF_HOWL, SoundSource.HOSTILE, 4F, 0.5F);
    }

    /** The Seraph takes its watch over the village nearest the altar, or over the altar. */
    private static void watch(ServerLevel ow, Calling.Altar a) {
        BlockPos v = HostDirector.village(ow, a.pos(), 160);
        Vec3 post = Vec3.atBottomCenterOf(v != null ? v : a.pos());
        if (!ow.hasChunkAt(BlockPos.containing(post))) return;
        double gy = ow.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BlockPos.containing(post)).getY();
        Seraph s = spawn(ow, HolyHellCompat.SERAPH, new Vec3(post.x, gy + 12, post.z), a.id(), WATCH);
        if (s != null) {
            s.post(new Vec3(post.x, gy, post.z));
            HandCast.sendNear(ow, HandCast.SUN, s.position(), s.position(), 1.8, 30);
            ow.playSound(null, s.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.HOSTILE, 4F, 0.5F);
        }
    }

    // ------------------------------------------------------------------ raids

    /** Where a raid from this altar goes: the player base nearest it, else the nearest bed of a player online. */
    @Nullable
    static BlockPos objective(ServerLevel ow, BlockPos altar) {
        BlockPos base = WispBases.nearest(ow, altar, 400);
        if (base != null) return base;
        BlockPos best = null;
        for (ServerPlayer p : ow.players()) {
            BlockPos bed = p.getRespawnPosition();
            if (bed == null || p.getRespawnDimension() != Level.OVERWORLD || bed.distSqr(altar) > 400 * 400) continue;
            if (best == null || bed.distSqr(altar) < best.distSqr(altar)) best = bed;
        }
        return best;
    }

    /** A raid sets out on the nearest base, if someone is there to meet it. True when it did. */
    static boolean raid(ServerLevel ow, Calling.Altar a) {
        BlockPos goal = objective(ow, a.pos());
        if (goal == null || !ow.hasChunkAt(goal) || ow.getNearestPlayer(goal.getX(), goal.getY(), goal.getZ(), 96, false) == null) return false;
        Vec3 toward = Vec3.atBottomCenterOf(a.pos()).subtract(Vec3.atBottomCenterOf(goal)).multiply(1, 0, 1);
        toward = toward.lengthSqr() < 1 ? new Vec3(1, 0, 0) : toward.normalize();
        Vec3 from = Vec3.atBottomCenterOf(goal).add(toward.scale(40));
        if (!ow.hasChunkAt(BlockPos.containing(from))) return false;
        from = new Vec3(from.x, ow.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BlockPos.containing(from)).getY(), from.z);
        Penitent lead = spawn(ow, HolyHellCompat.PENITENT, from, a.id(), RAIDER);
        if (lead == null) return false;
        lead.march(goal);
        tagRaid(lead, lead.getUUID(), ow.getGameTime());
        for (int i = 0; i < 3; i++) {
            Zealot z = spawn(ow, HolyHellCompat.ZEALOT, from.add(ow.random.nextGaussian() * 3, 0, ow.random.nextGaussian() * 3), a.id(), RAIDER);
            if (z != null) {
                z.march(goal);
                tagRaid(z, lead.getUUID(), ow.getGameTime());
            }
            Offering o = spawn(ow, HolyHellCompat.OFFERING, from.add(ow.random.nextGaussian() * 3, 12, ow.random.nextGaussian() * 3), a.id(), RAIDER);
            if (o != null) {
                o.post(Vec3.atBottomCenterOf(goal));
                tagRaid(o, lead.getUUID(), ow.getGameTime());
            }
        }
        HandFx.bell(ow, BlockPos.containing(from), 6F, 0.4F);
        HandFx.bell(ow, goal, 4F, 0.4F);
        GroidCinematics.LOG.info("[cult] a raid sets out from the altar at {} on {}", a.pos(), goal);
        return true;
    }

    private static void tagRaid(Mob m, UUID lead, long at) {
        m.getPersistentData().putUUID(RAID, lead);
        m.getPersistentData().putLong(RAID_AT, at);
    }

    /** A raid whose Penitent has fallen, or that has been out too long, sinks one body a second. */
    private static void raids(ServerLevel ow, List<Mob> land, long now) {
        for (Mob m : land) {
            if (!m.getPersistentData().hasUUID(RAID)) continue;
            UUID lead = m.getPersistentData().getUUID(RAID);
            boolean over = now - m.getPersistentData().getLong(RAID_AT) > RAID_TICKS;
            if (!over && !lead.equals(m.getUUID()) && !(ow.getEntity(lead) instanceof Penitent p && p.isAlive())) over = true;
            if (over) {
                Cult.sink(m);
                return;
            }
        }
    }

    // ------------------------------------------------------------------ spawning

    @Nullable
    private static Vec3 around(ServerLevel ow, BlockPos c, double r) {
        for (int tries = 0; tries < 8; tries++) {
            double a = ow.random.nextDouble() * Math.PI * 2;
            int x = c.getX() + (int) Math.round(Math.cos(a) * r), z = c.getZ() + (int) Math.round(Math.sin(a) * r);
            if (!ow.hasChunk(x >> 4, z >> 4)) continue;
            BlockPos g = ow.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z));
            if (!ow.getFluidState(g.below()).isEmpty()) continue;
            return Vec3.atBottomCenterOf(g);
        }
        return null;
    }

    /** One of the cult climbs out of the ground at {@code at} (a column of light where it rises). */
    @Nullable
    static <T extends Mob> T spawn(ServerLevel ow, @Nullable net.minecraftforge.registries.RegistryObject<EntityType<T>> type, Vec3 at, @Nullable UUID site, String role) {
        if (type == null || !ow.hasChunkAt(BlockPos.containing(at))) return null;
        T m = type.get().create(ow);
        if (m == null) return null;
        m.moveTo(at.x, at.y, at.z, ow.random.nextFloat() * 360F, 0);
        m.finalizeSpawn(ow, ow.getCurrentDifficultyAt(m.blockPosition()), MobSpawnType.EVENT, null, null);
        Cult.enlist(m, site);
        m.getPersistentData().putString(Veil.ROLE, role);
        ow.addFreshEntity(m);
        HandCast.sendNear(ow, HandCast.PILLAR, at, at, 0.9, 18);
        return m;
    }
}
