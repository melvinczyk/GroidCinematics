package com.groid.cinematics.openhand.calling;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.helvar.RogueSummon;
import com.groid.cinematics.openhand.HandFx;
import com.groid.cinematics.openhand.HandMobs;
import com.groid.cinematics.openhand.OpenHand;
import com.groid.cinematics.openhand.mob.OccultMob;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.function.BiFunction;

/**
 * <b>The Calling.</b> Once Helvar is gone (docs/AGE_OF_THE_OPEN_HAND.md) the cult plants an altar in the wild at dawn and performs a rite that calls the Hierophant.
 * Nothing about it is hurried and nothing is free:
 * <ol>
 * <li><b>Gathering</b> (~35 s). The circle is drawn outward from the centre, block by block, in Azazel's materials ({@link Palette}); four <b>seals</b> rise round it and
 *     the cult's guards (Occultores, Seepings, a Weaver) climb out of the ground. Players can already be in the way.</li>
 * <li><b>The rite</b> ({@code riteSeconds}). A crimson bar fills. Break a seal (a few blows on its eye) and the rite is set back a fifth and the cult answers with a wave;
 *     break all four and the Calling is broken. Left alone, it completes.</li>
 * <li><b>Called.</b> The Hierophant steps out of the altar. The longer it stands the wider the altar's ground reaches ({@code callingRadius} over
 *     {@code callingGrowSeconds}): the land is turned into Azazel's, the cult's guards climb out of the frontier, and the Hierophant cannot be hurt while a seal stands
 *     (it takes {@link #WARD} of every blow). Break them all and it is open for {@link #OPEN_TICKS} ticks; then the seals are raised again, one by one, and the fight
 *     goes on. Its fall unmakes the altar and gives the land back, exactly.</li>
 * </ol>
 * Every block the altar changes is recorded and restored (the same discipline as Helvar's camps). Peaceful difficulty never starts a rite.
 */
public final class Calling {
    public enum Phase { GATHER, RITE, CALLED, ENDED }

    public static final String BOSS_TAG = "GroidCallingBoss";
    public static final String GUARD_TAG = "GroidCallingSite";
    /** What the Hierophant takes of a blow while a seal stands. */
    public static final float WARD = 0.12F;
    /** What it takes while it is open (all seals down). */
    public static final float OPEN = 1.35F;
    public static final int OPEN_TICKS = 14 * 20;
    private static final int GATHER_SECONDS = 35;
    private static final int SEALS = 4;
    private static final double SEAL_R = 7.0;
    private static final String NAME = "groid_calling";

    /** Set by the compat that provides the Hierophant (illage): spawns it at the point, in the world, and returns it. Null: the rite never starts. */
    public static BiFunction<ServerLevel, Vec3, LivingEntity> bossFactory;

    private Calling() {}

    // ------------------------------------------------------------------ data

    static final class Site {
        UUID id = UUID.randomUUID();
        BlockPos pos;
        Phase phase = Phase.GATHER;
        long born, calledAt, openUntil;
        int rite, built, tithe;
        double radius = 10;
        UUID boss;
        boolean wild = true;
        final List<BlockPos> seals = new ArrayList<>();
        final List<Boolean> up = new ArrayList<>();
        final List<Long> rebuildAt = new ArrayList<>();
        final Set<Long> touched = new HashSet<>();
        final List<BlockPos> changed = new ArrayList<>();
        final List<BlockState> before = new ArrayList<>();
        ServerBossEvent bar;

        int sealsUp() {
            int n = 0;
            for (boolean b : up) if (b) n++;
            return n;
        }

        CompoundTag save() {
            CompoundTag t = new CompoundTag();
            t.putUUID("id", id);
            t.putLong("pos", pos.asLong());
            t.putInt("phase", phase.ordinal());
            t.putLong("born", born);
            t.putLong("calledAt", calledAt);
            t.putLong("openUntil", openUntil);
            t.putInt("rite", rite);
            t.putInt("built", built);
            t.putDouble("radius", radius);
            if (boss != null) t.putUUID("boss", boss);
            long[] sp = new long[seals.size()];
            long[] rb = new long[seals.size()];
            byte[] upb = new byte[seals.size()];
            for (int i = 0; i < seals.size(); i++) {
                sp[i] = seals.get(i).asLong();
                rb[i] = rebuildAt.get(i);
                upb[i] = (byte) (up.get(i) ? 1 : 0);
            }
            t.putLongArray("seals", sp);
            t.putLongArray("rebuild", rb);
            t.putByteArray("up", upb);
            // the record: a palette of states and, for each changed block, where and which palette entry it was
            Map<BlockState, Integer> pal = new HashMap<>();
            ListTag palette = new ListTag();
            long[] at = new long[changed.size()];
            int[] idx = new int[changed.size()];
            for (int i = 0; i < changed.size(); i++) {
                at[i] = changed.get(i).asLong();
                BlockState s = before.get(i);
                Integer k = pal.get(s);
                if (k == null) {
                    k = palette.size();
                    pal.put(s, k);
                    palette.add(NbtUtils.writeBlockState(s));
                }
                idx[i] = k;
            }
            t.put("palette", palette);
            t.putLongArray("at", at);
            t.putIntArray("idx", idx);
            return t;
        }

        static Site load(CompoundTag t) {
            Site s = new Site();
            s.id = t.getUUID("id");
            s.pos = BlockPos.of(t.getLong("pos"));
            s.phase = Phase.values()[Math.min(Phase.values().length - 1, t.getInt("phase"))];
            s.born = t.getLong("born");
            s.calledAt = t.getLong("calledAt");
            s.openUntil = t.getLong("openUntil");
            s.rite = t.getInt("rite");
            s.built = t.getInt("built");
            s.radius = t.getDouble("radius");
            if (t.hasUUID("boss")) s.boss = t.getUUID("boss");
            long[] sp = t.getLongArray("seals"), rb = t.getLongArray("rebuild");
            byte[] upb = t.getByteArray("up");
            for (int i = 0; i < sp.length; i++) {
                s.seals.add(BlockPos.of(sp[i]));
                s.rebuildAt.add(i < rb.length ? rb[i] : 0L);
                s.up.add(i < upb.length && upb[i] != 0);
            }
            List<BlockState> palette = new ArrayList<>();
            for (Tag p : t.getList("palette", Tag.TAG_COMPOUND))
                palette.add(NbtUtils.readBlockState(net.minecraft.core.registries.BuiltInRegistries.BLOCK.asLookup(), (CompoundTag) p));
            long[] at = t.getLongArray("at");
            int[] idx = t.getIntArray("idx");
            for (int i = 0; i < at.length && i < idx.length; i++) {
                s.touched.add(at[i]);
                s.changed.add(BlockPos.of(at[i]));
                s.before.add(palette.get(idx[i]));
            }
            return s;
        }
    }

    public static final class Data extends SavedData {
        final List<Site> sites = new ArrayList<>();
        long lastRollDay = -1;

        static Data load(CompoundTag t) {
            Data d = new Data();
            for (Tag s : t.getList("sites", Tag.TAG_COMPOUND)) d.sites.add(Site.load((CompoundTag) s));
            d.lastRollDay = t.getLong("lastRollDay");
            return d;
        }

        @Override
        public CompoundTag save(CompoundTag t) {
            ListTag l = new ListTag();
            for (Site s : sites) l.add(s.save());
            t.put("sites", l);
            t.putLong("lastRollDay", lastRollDay);
            return t;
        }
    }

    static Data data(ServerLevel overworld) {
        return overworld.getDataStorage().computeIfAbsent(Data::load, Data::new, NAME);
    }

    // ------------------------------------------------------------------ queries (the Hierophant and the commands ask)

    private static Site siteOfBoss(Entity boss) {
        if (!(boss.level() instanceof ServerLevel sl) || !boss.getPersistentData().hasUUID(BOSS_TAG)) return null;
        UUID id = boss.getPersistentData().getUUID(BOSS_TAG);
        for (Site s : data(sl.getServer().overworld()).sites) if (s.id.equals(id)) return s;
        return null;
    }

    /** What the Hierophant takes of a blow right now: {@link #WARD} while a seal stands, {@link #OPEN} while the altar is broken open, otherwise 1. */
    public static float wardFactor(Entity boss) {
        Site s = siteOfBoss(boss);
        if (s == null || s.phase != Phase.CALLED) return 1F;
        if (s.sealsUp() > 0) return WARD;
        return boss.level().getGameTime() < s.openUntil ? OPEN : 1F;
    }

    /** A body of the cult climbs out near {@code near} for this altar's Hierophant (nothing if the altar already has all the guards it may). */
    public static void summon(Entity boss, String kind, BlockPos near, double r) {
        Site s = siteOfBoss(boss);
        if (s == null || !(boss.level() instanceof ServerLevel ow) || guards(ow, s).size() >= CineConfig.HAND_CALLING_GUARDS.get() + 4) return;
        spawnAt(ow, s, kind, near, r);
    }

    /** Is there room for more of the cult's guards round the Hierophant (they never outnumber {@code callingGuards})? */
    public static boolean guardRoom(Entity boss) {
        Site s = siteOfBoss(boss);
        return s == null || guards((ServerLevel) boss.level(), s).size() < CineConfig.HAND_CALLING_GUARDS.get();
    }

    /** The altar's centre and ground radius for this Hierophant, or null. */
    public static Vec3 centre(Entity boss) {
        Site s = siteOfBoss(boss);
        return s == null ? null : Vec3.atBottomCenterOf(s.pos);
    }

    public static double radius(Entity boss) {
        Site s = siteOfBoss(boss);
        return s == null ? 0 : s.radius;
    }

    public static boolean enabled() {
        return CineConfig.HAND_CALLING.get() && bossFactory != null && HandMobs.OCCULTORE != null;
    }

    // ------------------------------------------------------------------ starting

    /** Dawn: after Helvar is gone, a chance that the cult plants an altar near a player under open sky. */
    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        MinecraftServer server = e.getServer();
        if (server.getTickCount() % 20 != 0) return;
        ServerLevel ow = server.overworld();
        Data d = data(ow);
        if (enabled() && OpenHand.helvarGone(server) && ow.getDifficulty() != net.minecraft.world.Difficulty.PEACEFUL) {
            long dayTime = ow.getDayTime();
            long day = dayTime / 24000L;
            if (dayTime % 24000L < 600 && d.lastRollDay != day) {                       // the first half minute of the morning, once a day
                d.lastRollDay = day;
                d.setDirty();
                if (d.sites.size() < CineConfig.HAND_CALLING_MAX.get() && ow.random.nextDouble() < CineConfig.HAND_CALLING_CHANCE.get()) plantNearPlayer(ow);
            }
        }
        for (Site s : new ArrayList<>(d.sites)) second(ow, d, s);
    }

    /** Looks for ground 70-120 blocks from a random player that is wild, flat and open, and plants an altar there. Null when none was found. */
    public static BlockPos plantNearPlayer(ServerLevel ow) {
        List<ServerPlayer> ps = new ArrayList<>(ow.players());
        ps.removeIf(p -> p.isCreative() || p.isSpectator());
        if (ps.isEmpty()) return null;
        ServerPlayer p = ps.get(ow.random.nextInt(ps.size()));
        for (int tries = 0; tries < 24; tries++) {
            double a = ow.random.nextDouble() * Math.PI * 2, r = 70 + ow.random.nextDouble() * 50;
            int x = (int) (p.getX() + Math.cos(a) * r), z = (int) (p.getZ() + Math.sin(a) * r);
            if (!ow.hasChunk(x >> 4, z >> 4)) continue;
            BlockPos top = ow.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z));
            if (!suitable(ow, p, top)) continue;
            plant(ow, top);
            return top;
        }
        return null;
    }

    private static boolean suitable(ServerLevel ow, ServerPlayer p, BlockPos stand) {
        if (!ow.getFluidState(stand.below()).isEmpty() || !RogueSummon.wild(ow, p, stand)) return false;
        Data d = data(ow);
        for (Site s : d.sites) if (s.pos.distSqr(stand) < 200 * 200) return false;
        int lo = stand.getY(), hi = stand.getY();
        for (int dx = -9; dx <= 9; dx += 3)
            for (int dz = -9; dz <= 9; dz += 3) {
                BlockPos q = ow.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, stand.offset(dx, 0, dz));
                if (!ow.hasChunkAt(q) || !ow.getFluidState(q.below()).isEmpty()) return false;
                lo = Math.min(lo, q.getY());
                hi = Math.max(hi, q.getY());
            }
        return hi - lo <= 5;
    }

    /** Plants an altar centred on this surface point and begins the Gathering. */
    public static Site plant(ServerLevel ow, BlockPos at) {
        Site s = new Site();
        s.pos = at.immutable();
        s.born = ow.getGameTime();
        for (int i = 0; i < SEALS; i++) {
            s.seals.add(sealBase(s, i));
            s.up.add(false);
            s.rebuildAt.add(0L);
        }
        data(ow).sites.add(s);
        data(ow).setDirty();
        ow.playSound(null, at, SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 4F, 0.5F);
        GroidCinematics.LOG.info("[cine] the cult plants an altar at {}", at);
        return s;
    }

    private static BlockPos sealBase(Site s, int i) {
        double a = Math.PI / 2 * i + Math.PI / 4;
        return ground(null, s.pos.getX() + (int) Math.round(Math.cos(a) * SEAL_R), s.pos.getZ() + (int) Math.round(Math.sin(a) * SEAL_R), s.pos);
    }

    /** A column's surface block position near the altar (its y follows the altar's when the level is not at hand). */
    private static BlockPos ground(ServerLevel level, int x, int z, BlockPos near) {
        if (level == null) return new BlockPos(x, near.getY() - 1, z);
        return level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z)).below();
    }

    // ------------------------------------------------------------------ a second in the life of an altar

    private static void second(ServerLevel ow, Data d, Site s) {
        if (!ow.hasChunkAt(s.pos) && s.phase != Phase.ENDED) return;                    // nobody there, nothing happens
        long now = ow.getGameTime();
        boolean near = anyNear(ow, s, 96);
        switch (s.phase) {
            case GATHER -> {
                if (!near) return;
                if (s.built == 0) beginGather(ow, s);
                gather(ow, s);
                if ((now - s.born) / 20 >= GATHER_SECONDS) {
                    s.phase = Phase.RITE;
                    HandFx.bell(ow, s.pos, 4F, 0.5F);
                }
                d.setDirty();
            }
            case RITE -> {
                if (!near) return;
                rite(ow, s);
                d.setDirty();
            }
            case CALLED -> {
                called(ow, s, near);
                d.setDirty();
            }
            case ENDED -> {
                if (restore(ow, s)) {
                    d.sites.remove(s);
                    d.setDirty();
                }
            }
        }
        bar(ow, s);
        scenery(ow, s);
    }

    private static boolean anyNear(ServerLevel ow, Site s, double r) {
        for (ServerPlayer p : ow.players()) if (!p.isSpectator() && p.distanceToSqr(s.pos.getX(), p.getY(), s.pos.getZ()) < r * r) return true;
        return false;
    }

    // ------------------------------------------------------------------ gathering: the circle is drawn, the seals rise, the guards climb out

    private static void beginGather(ServerLevel ow, Site s) {
        s.built = 1;
        HandFx.bell(ow, s.pos, 5F, 0.45F);
        for (int i = 0; i < 4; i++) spawn(ow, s, "occultore", 11);
        for (int i = 0; i < 2; i++) spawn(ow, s, "seeping", 13);
        spawn(ow, s, "weaver", 10);
    }

    private static void gather(ServerLevel ow, Site s) {
        // the floor ring by ring, outward: radius grows half a block a second
        double r = s.built * 0.5;
        if (r <= 9) {
            circle(ow, s, r);
            s.built++;
        }
        long secs = (ow.getGameTime() - s.born) / 20;
        if (secs == 2) altar(ow, s);
        for (int i = 0; i < SEALS; i++) if (secs == 18 + i * 3 && !s.up.get(i)) raiseSeal(ow, s, i);
        if (secs == 24) for (int i = 0; i < 8; i++) {                                  // the columns round the edge
            double a = Math.PI * 2 * i / 8;
            BlockPos g = ground(ow, s.pos.getX() + (int) Math.round(Math.cos(a) * 10), s.pos.getZ() + (int) Math.round(Math.sin(a) * 10), s.pos);
            for (int h = 1; h <= 3; h++) put(ow, s, g.above(h), h == 3 ? Palette.eye() : Palette.column());
        }
    }

    private static void circle(ServerLevel ow, Site s, double r) {
        int rr = (int) Math.ceil(r) + 1;
        for (int dx = -rr; dx <= rr; dx++)
            for (int dz = -rr; dz <= rr; dz++) {
                double d = Math.sqrt(dx * dx + dz * dz);
                if (d > r || d < r - 1.0) continue;
                BlockPos g = ground(ow, s.pos.getX() + dx, s.pos.getZ() + dz, s.pos);
                if (Math.abs(g.getY() - s.pos.getY()) > 4) continue;
                put(ow, s, g, floor(ow, d));
                clearAbove(ow, s, g, 3);
            }
        ow.sendParticles(HandFx.GOLD, s.pos.getX() + 0.5, s.pos.getY() + 0.3, s.pos.getZ() + 0.5, 6, r * 0.6, 0.3, r * 0.6, 0);
    }

    /** The floor's material by distance from the centre. */
    private static BlockState floor(ServerLevel ow, double d) {
        int roll = ow.random.nextInt(100);
        if (d <= 2.5) return roll < 60 ? Palette.mosaic() : Blocks.GILDED_BLACKSTONE.defaultBlockState();
        if (d <= 5.5) return roll < 45 ? Blocks.GILDED_BLACKSTONE.defaultBlockState() : roll < 80 ? Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState() : Blocks.CRACKED_POLISHED_BLACKSTONE_BRICKS.defaultBlockState();
        return roll < 55 ? Blocks.CRIMSON_NYLIUM.defaultBlockState() : roll < 80 ? Blocks.NETHERRACK.defaultBlockState() : roll < 92 ? Blocks.BLACKSTONE.defaultBlockState() : Palette.honey();
    }

    private static void altar(ServerLevel ow, Site s) {
        BlockPos g = ground(ow, s.pos.getX(), s.pos.getZ(), s.pos);
        put(ow, s, g, Blocks.CRYING_OBSIDIAN.defaultBlockState());
        for (int h = 1; h <= 3; h++) put(ow, s, g.above(h), Blocks.GILDED_BLACKSTONE.defaultBlockState());
        put(ow, s, g.above(4), Blocks.GOLD_BLOCK.defaultBlockState());
        put(ow, s, g.above(5), Palette.eye());
        HandFx.column(ow, Vec3.atBottomCenterOf(g.above()), 1.5, 5);
        HandFx.bell(ow, g, 3F, 0.6F);
    }

    private static void raiseSeal(ServerLevel ow, Site s, int i) {
        BlockPos base = s.seals.get(i);
        BlockPos g = ground(ow, base.getX(), base.getZ(), s.pos);
        s.seals.set(i, g);                                                              // the real surface now the ground is made
        clearAbove(ow, s, g, 6);
        put(ow, s, g, Blocks.CRYING_OBSIDIAN.defaultBlockState());
        for (int h = 1; h <= 3; h++) put(ow, s, g.above(h), Blocks.GILDED_BLACKSTONE.defaultBlockState());
        put(ow, s, g.above(4), Palette.eye());
        s.up.set(i, true);
        HandFx.column(ow, Vec3.atBottomCenterOf(g.above()), 1.0, 5);
        ow.playSound(null, g, SoundEvents.ANVIL_PLACE, SoundSource.HOSTILE, 1.5F, 0.5F);
        HandFx.bell(ow, g, 1.5F, 0.8F);
    }

    // ------------------------------------------------------------------ the rite

    private static void rite(ServerLevel ow, Site s) {
        int total = CineConfig.HAND_RITE_SECONDS.get();
        s.rite++;
        HandFx.bell(ow, s.pos, 2.5F + 2F * s.rite / total, 0.5F + 0.4F * s.rite / total);
        // the guards stay; a few more climb out as it nears its end
        if (s.rite % 20 == 0 && guards(ow, s).size() < CineConfig.HAND_CALLING_GUARDS.get()) spawn(ow, s, ow.random.nextBoolean() ? "occultore" : "seeping", 12);
        if (s.rite >= total) call(ow, s);
    }

    /** The rite is complete: the Hierophant steps out of the altar. */
    private static void call(ServerLevel ow, Site s) {
        if (bossFactory == null) {
            end(ow, s, false);
            return;
        }
        Vec3 at = Vec3.atBottomCenterOf(s.pos.above(2));
        LivingEntity boss = bossFactory.apply(ow, at);
        if (boss == null) {
            end(ow, s, false);
            return;
        }
        boss.getPersistentData().putUUID(BOSS_TAG, s.id);
        boss.getPersistentData().putBoolean(OccultMob.TAG, true);
        s.boss = boss.getUUID();
        s.phase = Phase.CALLED;
        s.calledAt = ow.getGameTime();
        s.radius = 12;
        HandFx.column(ow, at, 3, 9);
        HandFx.bell(ow, s.pos, 6F, 0.4F);
        ow.playSound(null, s.pos, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 3F, 0.5F);
        GroidCinematics.LOG.info("[cine] the Calling is complete at {}: the Hierophant stands", s.pos);
    }

    // ------------------------------------------------------------------ called: the ground widens, the cult climbs out, the seals hold

    private static void called(ServerLevel ow, Site s, boolean near) {
        long now = ow.getGameTime();
        LivingEntity boss = boss(ow, s);
        if (boss == null || !boss.isAlive()) {
            end(ow, s, true);
            return;
        }
        if (near) {
            double grow = Math.min(1.0, (now - s.calledAt) / (CineConfig.HAND_CALLING_GROW_SECONDS.get() * 20.0));
            s.radius = 12 + (CineConfig.HAND_CALLING_RADIUS.get() - 12) * grow;
            transform(ow, s);
            if (now % 400 < 20 && guards(ow, s).size() < CineConfig.HAND_CALLING_GUARDS.get()) frontier(ow, s);
        }
        // it is bound to the altar's ground: it is brought back, in smoke, when it strays past the edge
        Vec3 c = Vec3.atBottomCenterOf(s.pos);
        if (boss.position().subtract(c).multiply(1, 0, 1).length() > s.radius + 3) {
            ow.sendParticles(HandFx.DEEP, boss.getX(), boss.getY() + 1, boss.getZ(), 30, 0.6, 1.2, 0.6, 0.02);
            boss.teleportTo(c.x, s.pos.getY() + 1, c.z);
            ow.sendParticles(HandFx.CRIMSON, boss.getX(), boss.getY() + 1, boss.getZ(), 30, 0.6, 1.2, 0.6, 0.05);
        }
        // the seals: all down opens it for a while, then they are raised again one by one
        if (s.sealsUp() == 0 && s.openUntil == 0) {
            s.openUntil = now + OPEN_TICKS;
            for (int i = 0; i < SEALS; i++) s.rebuildAt.set(i, s.openUntil + i * 160L);
            ow.playSound(null, s.pos, SoundEvents.BELL_RESONATE, SoundSource.HOSTILE, 4F, 0.4F);
        }
        for (int i = 0; i < SEALS; i++) if (!s.up.get(i) && s.openUntil != 0 && now >= s.rebuildAt.get(i)) {
            raiseSeal(ow, s, i);
            if (s.sealsUp() == 1) s.openUntil = 0;                                          // one standing again: the ward is back
        }
    }

    private static LivingEntity boss(ServerLevel ow, Site s) {
        if (s.boss == null) return null;
        Entity e = ow.getEntity(s.boss);
        return e instanceof LivingEntity l ? l : null;
    }

    /** The ground inside the radius becomes Azazel's, ~100 columns a second, natural ground only, every block recorded. */
    private static void transform(ServerLevel ow, Site s) {
        for (int i = 0; i < 110; i++) {
            double a = ow.random.nextDouble() * Math.PI * 2, r = Math.sqrt(ow.random.nextDouble()) * s.radius;
            int x = s.pos.getX() + (int) Math.round(Math.cos(a) * r), z = s.pos.getZ() + (int) Math.round(Math.sin(a) * r);
            if (!ow.hasChunk(x >> 4, z >> 4)) continue;
            BlockPos top = ground(ow, x, z, s.pos);
            if (s.touched.contains(top.asLong()) || Math.abs(top.getY() - s.pos.getY()) > 14) continue;
            BlockState was = ow.getBlockState(top);
            if (!com.groid.cinematics.helvar.army.Warp.natural(was)) continue;
            double f = r / Math.max(1, s.radius);
            int roll = ow.random.nextInt(100);
            BlockState to = f < 0.35 ? (roll < 35 ? Blocks.GILDED_BLACKSTONE.defaultBlockState() : roll < 70 ? Blocks.BLACKSTONE.defaultBlockState() : roll < 90 ? Blocks.CRIMSON_NYLIUM.defaultBlockState() : Palette.honey())
                    : (roll < 50 ? Blocks.NETHERRACK.defaultBlockState() : roll < 75 ? Blocks.CRIMSON_NYLIUM.defaultBlockState() : roll < 87 ? Blocks.BLACKSTONE.defaultBlockState()
                    : roll < 94 ? Blocks.MAGMA_BLOCK.defaultBlockState() : roll < 98 ? Blocks.RED_NETHER_BRICKS.defaultBlockState() : Palette.honey());
            put(ow, s, top, to);
            clearAbove(ow, s, top, 2);
            BlockPos up = top.above();
            if (f > 0.4 && ow.random.nextInt(60) == 0 && ow.getBlockState(up).isAir() && !Palette.web().isAir()) put(ow, s, up, Palette.web());
            else if (ow.random.nextInt(70) == 0 && ow.getBlockState(up).isAir()) for (int h = 0; h < 2 + ow.random.nextInt(2); h++) put(ow, s, up.above(h), Palette.column());
        }
    }

    // ------------------------------------------------------------------ the cult's guards

    private static List<OccultMob> guards(ServerLevel ow, Site s) {
        return ow.getEntitiesOfClass(OccultMob.class, new AABB(s.pos).inflate(CineConfig.HAND_CALLING_RADIUS.get() + 40, 40, CineConfig.HAND_CALLING_RADIUS.get() + 40),
                m -> m.isAlive() && m.getPersistentData().hasUUID(GUARD_TAG) && m.getPersistentData().getUUID(GUARD_TAG).equals(s.id));
    }

    /** A body of the cult climbs out of the ground about {@code r} blocks from the altar. */
    private static void spawn(ServerLevel ow, Site s, String kind, double r) {
        EntityType<? extends OccultMob> type = HandMobs.byName(kind);
        if (type == null) return;
        for (int tries = 0; tries < 8; tries++) {
            double a = ow.random.nextDouble() * Math.PI * 2;
            int x = s.pos.getX() + (int) Math.round(Math.cos(a) * r), z = s.pos.getZ() + (int) Math.round(Math.sin(a) * r);
            if (!ow.hasChunk(x >> 4, z >> 4)) continue;
            BlockPos g = ow.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z));
            if (Math.abs(g.getY() - s.pos.getY()) > 6) continue;
            OccultMob m = type.create(ow);
            if (m == null) return;
            m.moveTo(g.getX() + 0.5, g.getY(), g.getZ() + 0.5, ow.random.nextFloat() * 360F, 0);
            m.getPersistentData().putUUID(GUARD_TAG, s.id);
            m.finalizeSpawn(ow, ow.getCurrentDifficultyAt(g), MobSpawnType.EVENT, null, null);
            m.setPersistenceRequired();
            ow.addFreshEntity(m);
            return;
        }
    }

    /** A batch from the frontier of the gilded ground: a few Occultores and a caster. */
    private static void frontier(ServerLevel ow, Site s) {
        double r = Math.max(14, s.radius * 0.85);
        spawn(ow, s, "occultore", r);
        spawn(ow, s, "occultore", r);
        spawn(ow, s, ow.random.nextInt(3) == 0 ? "weaver" : "seeping", r);
    }

    // ------------------------------------------------------------------ the seals break

    @SubscribeEvent
    public static void broken(BlockEvent.BreakEvent e) {
        if (!(e.getLevel() instanceof ServerLevel sl) || sl.dimension() != Level.OVERWORLD) return;
        Data d = data(sl);
        for (Site s : d.sites) {
            if (s.phase != Phase.RITE && s.phase != Phase.CALLED) continue;
            for (int i = 0; i < s.seals.size(); i++) {
                BlockPos g = s.seals.get(i);
                if (!s.up.get(i) || e.getPos().getX() != g.getX() || e.getPos().getZ() != g.getZ() || e.getPos().getY() < g.getY() || e.getPos().getY() > g.getY() + 4) continue;
                e.setCanceled(true);
                sealBroken(sl, s, i, e.getPlayer());
                d.setDirty();
                return;
            }
        }
    }

    private static void sealBroken(ServerLevel ow, Site s, int i, Player by) {
        BlockPos g = s.seals.get(i);
        s.up.set(i, false);
        for (int h = 0; h <= 4; h++) {
            BlockPos q = g.above(h);
            ow.setBlock(q, h == 0 ? Blocks.BLACKSTONE.defaultBlockState() : Blocks.AIR.defaultBlockState(), 3);
        }
        HandFx.column(ow, Vec3.atBottomCenterOf(g.above()), 1.4, 5);
        ow.playSound(null, g, SoundEvents.WITHER_BREAK_BLOCK, SoundSource.HOSTILE, 2F, 0.5F);
        HandFx.bell(ow, g, 3F, 0.35F);
        if (s.phase == Phase.RITE) {
            int total = CineConfig.HAND_RITE_SECONDS.get();
            s.rite = Math.max(0, s.rite - total / 5);                                    // set back a fifth
            if (s.sealsUp() == 0) {
                end(ow, s, false);                                                       // all four down before it was complete: the Calling is broken
                return;
            }
        }
        // the cult answers where it was struck
        for (int k = 0; k < 2; k++) spawnAt(ow, s, "occultore", g, 3);
        if (by instanceof ServerPlayer p) p.hurt(ow.damageSources().magic(), 6F);
    }

    private static void spawnAt(ServerLevel ow, Site s, String kind, BlockPos near, double r) {
        EntityType<? extends OccultMob> type = HandMobs.byName(kind);
        if (type == null) return;
        OccultMob m = type.create(ow);
        if (m == null) return;
        double a = ow.random.nextDouble() * Math.PI * 2;
        BlockPos g = ow.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, near.offset((int) Math.round(Math.cos(a) * r), 0, (int) Math.round(Math.sin(a) * r)));
        m.moveTo(g.getX() + 0.5, g.getY(), g.getZ() + 0.5, ow.random.nextFloat() * 360F, 0);
        m.getPersistentData().putUUID(GUARD_TAG, s.id);
        m.finalizeSpawn(ow, ow.getCurrentDifficultyAt(g), MobSpawnType.EVENT, null, null);
        m.setPersistenceRequired();
        ow.addFreshEntity(m);
    }

    // ------------------------------------------------------------------ ending: the altar is unmade and the land given back

    /** {@code won}: the Hierophant fell (the Calling is undone and the guards fall with it); otherwise the rite was broken (the cult withdraws). */
    private static void end(ServerLevel ow, Site s, boolean won) {
        s.phase = Phase.ENDED;
        for (OccultMob m : guards(ow, s)) {
            ow.sendParticles(HandFx.CRIMSON, m.getX(), m.getY() + 1, m.getZ(), 20, 0.4, 1.0, 0.4, 0.04);
            m.discard();
        }
        LivingEntity boss = boss(ow, s);
        if (boss != null && boss.isAlive() && !won) boss.discard();
        HandFx.bell(ow, s.pos, 5F, won ? 0.7F : 0.4F);
        int xp = won ? 1500 : 250;
        for (ServerPlayer p : ow.players()) if (p.distanceToSqr(s.pos.getX(), p.getY(), s.pos.getZ()) < 70 * 70) p.giveExperiencePoints(xp);
        GroidCinematics.LOG.info("[cine] the Calling at {} ends ({})", s.pos, won ? "the Hierophant fell" : "the rite was broken");
    }

    /** Gives the land back, last block first, a few hundred a second, only where it is loaded. True when all of it is back. */
    private static boolean restore(ServerLevel ow, Site s) {
        int n = 0;
        for (int i = s.changed.size() - 1; i >= 0 && n < 500; i--) {
            BlockPos p = s.changed.get(i);
            if (!ow.hasChunkAt(p)) continue;                                              // not loaded: it waits for someone to come back
            ow.setBlock(p, s.before.get(i), 2);
            s.changed.remove(i);
            s.before.remove(i);
            s.touched.remove(p.asLong());
            n++;
        }
        return s.changed.isEmpty();
    }

    // ------------------------------------------------------------------ the world changes block by block

    /** Sets a block, remembering what was there (once). */
    private static void put(ServerLevel ow, Site s, BlockPos p, BlockState to) {
        if (!ow.hasChunkAt(p) || to.isAir() && ow.getBlockState(p).isAir()) return;
        if (s.touched.add(p.asLong())) {
            s.changed.add(p.immutable());
            s.before.add(ow.getBlockState(p));
        }
        ow.setBlock(p, to, 2);
    }

    /** Clears plants and loose growth above a made block (never a player's own building). */
    private static void clearAbove(ServerLevel ow, Site s, BlockPos g, int h) {
        for (int i = 1; i <= h; i++) {
            BlockPos q = g.above(i);
            BlockState st = ow.getBlockState(q);
            if (st.isAir()) continue;
            if (st.is(BlockTags.REPLACEABLE_BY_TREES) || st.is(BlockTags.FLOWERS) || st.is(BlockTags.CROPS) || st.is(Blocks.SNOW) || st.is(BlockTags.LEAVES) || st.is(BlockTags.LOGS)) put(ow, s, q, Blocks.AIR.defaultBlockState());
        }
    }

    // ------------------------------------------------------------------ what players see

    /** The bar: the rite filling (crimson), then the Hierophant's ward while it stands. Shown to everyone within 80. */
    private static void bar(ServerLevel ow, Site s) {
        if (s.phase == Phase.ENDED) {
            if (s.bar != null) {
                s.bar.removeAllPlayers();
                s.bar = null;
            }
            return;
        }
        if (s.bar == null) s.bar = new ServerBossEvent(Component.translatable("bar.groidcinematics.calling"), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.NOTCHED_10);
        if (s.phase == Phase.CALLED) {
            s.bar.setName(Component.translatable(s.sealsUp() > 0 ? "bar.groidcinematics.calling.ward" : "bar.groidcinematics.calling.open"));
            s.bar.setColor(s.sealsUp() > 0 ? BossEvent.BossBarColor.PURPLE : BossEvent.BossBarColor.YELLOW);
            s.bar.setProgress(Math.max(0F, Math.min(1F, s.sealsUp() / (float) SEALS)));
        } else {
            s.bar.setName(Component.translatable("bar.groidcinematics.calling"));
            s.bar.setColor(BossEvent.BossBarColor.RED);
            s.bar.setProgress(s.phase == Phase.GATHER ? 0F : Math.min(1F, s.rite / (float) CineConfig.HAND_RITE_SECONDS.get()));
        }
        for (ServerPlayer p : ow.players()) {
            boolean in = p.distanceToSqr(s.pos.getX(), p.getY(), s.pos.getZ()) < 80 * 80;
            if (in) s.bar.addPlayer(p);
            else s.bar.removePlayer(p);
        }
    }

    /** Ambient life of an altar: embers and ash over the ground, a thread of gold from each standing seal to the centre. */
    private static void scenery(ServerLevel ow, Site s) {
        if (s.phase == Phase.ENDED) return;
        double r = s.phase == Phase.CALLED ? s.radius : 9;
        for (ServerPlayer p : ow.players()) {
            if (p.distanceToSqr(s.pos.getX(), p.getY(), s.pos.getZ()) > (r + 24) * (r + 24)) continue;
            if (p.distanceToSqr(s.pos.getX(), p.getY(), s.pos.getZ()) < (r + 6) * (r + 6)) {
                ow.sendParticles(p, ParticleTypes.ASH, false, p.getX(), p.getY() + 3, p.getZ(), 16, 9, 4, 9, 0.02);
                ow.sendParticles(p, ParticleTypes.CRIMSON_SPORE, false, p.getX(), p.getY() + 1, p.getZ(), 10, 8, 3, 8, 0.02);
                ow.sendParticles(p, ParticleTypes.LAVA, false, p.getX(), p.getY() + 0.5, p.getZ(), 1, 6, 1, 6, 0);
                if (ow.random.nextInt(8) == 0) ow.playSound(null, p.blockPosition(), SoundEvents.AMBIENT_CRIMSON_FOREST_MOOD.get(), SoundSource.AMBIENT, 1.2F, 0.7F);
            }
        }
        Vec3 c = Vec3.atBottomCenterOf(s.pos).add(0, 5.5, 0);
        for (int i = 0; i < s.seals.size(); i++) if (s.up.get(i)) {
            Vec3 top = Vec3.atBottomCenterOf(s.seals.get(i)).add(0, 5, 0);
            HandFx.line(ow, top, c, HandFx.GOLD);
            ow.sendParticles(HandFx.CRIMSON, top.x, top.y, top.z, 4, 0.15, 0.3, 0.15, 0.02);
        }
    }

    // ------------------------------------------------------------------ the Hierophant's death

    @SubscribeEvent
    public static void died(LivingDeathEvent e) {
        if (!e.getEntity().getPersistentData().hasUUID(BOSS_TAG) || !(e.getEntity().level() instanceof ServerLevel sl)) return;
        Site s = siteOfBoss(e.getEntity());
        if (s != null && s.phase == Phase.CALLED) {
            end(sl, s, true);
            data(sl.getServer().overworld()).setDirty();
        }
    }

    // ------------------------------------------------------------------ for the commands

    public static List<String> status(MinecraftServer server) {
        List<String> out = new ArrayList<>();
        ServerLevel ow = server.overworld();
        for (Site s : data(ow).sites)
            out.add(s.phase + " at " + s.pos.toShortString() + (s.phase == Phase.RITE ? ", rite " + s.rite + "/" + CineConfig.HAND_RITE_SECONDS.get() : "")
                    + (s.phase == Phase.CALLED ? ", radius " + (int) s.radius + ", seals up " + s.sealsUp() : "") + ", " + s.changed.size() + " blocks changed");
        if (out.isEmpty()) out.add("no altar");
        return out;
    }

    /** Dev: finishes the Gathering now. */
    public static boolean toRite(MinecraftServer server) {
        ServerLevel ow = server.overworld();
        for (Site s : data(ow).sites) if (s.phase == Phase.GATHER) {
            long need = (long) (GATHER_SECONDS + 1) * 20;
            s.born = ow.getGameTime() - need;
            return true;
        }
        return false;
    }

    /** Dev: the rite is all but done. */
    public static boolean riteAlmost(MinecraftServer server) {
        for (Site s : data(server.overworld()).sites) if (s.phase == Phase.RITE) {
            s.rite = CineConfig.HAND_RITE_SECONDS.get() - 3;
            return true;
        }
        return false;
    }

    /** Dev: breaks one standing seal as if by a player. */
    public static boolean breakSeal(MinecraftServer server) {
        ServerLevel ow = server.overworld();
        for (Site s : data(ow).sites) {
            if (s.phase != Phase.RITE && s.phase != Phase.CALLED) continue;
            for (int i = 0; i < s.seals.size(); i++) if (s.up.get(i)) {
                sealBroken(ow, s, i, null);
                data(ow).setDirty();
                return true;
            }
        }
        return false;
    }

    /** Dev: ends every altar (the land is given back). */
    public static int clear(MinecraftServer server) {
        ServerLevel ow = server.overworld();
        int n = 0;
        for (Site s : data(ow).sites) {
            if (s.phase != Phase.ENDED) end(ow, s, false);
            n++;
        }
        data(ow).setDirty();
        return n;
    }

    /** Dev: an altar at once, centred on {@code at}. */
    public static Site plantHere(ServerLevel ow, BlockPos at) {
        BlockPos g = ow.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, at);
        return plant(ow, g);
    }

    /** Dev: the grown radius, so a test need not wait. */
    public static boolean growTo(MinecraftServer server, double r) {
        for (Site s : data(server.overworld()).sites) if (s.phase == Phase.CALLED) {
            s.radius = r;
            s.calledAt = server.overworld().getGameTime() - (long) ((r - 12) / Math.max(1, CineConfig.HAND_CALLING_RADIUS.get() - 12) * CineConfig.HAND_CALLING_GROW_SECONDS.get() * 20);
            return true;
        }
        return false;
    }
}
