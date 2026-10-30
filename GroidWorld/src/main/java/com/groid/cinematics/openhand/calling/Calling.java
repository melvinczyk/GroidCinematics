package com.groid.cinematics.openhand.calling;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.helvar.RogueSummon;
import com.groid.cinematics.openhand.HandCast;
import com.groid.cinematics.openhand.HandFx;
import com.groid.cinematics.openhand.HandMobs;
import com.groid.cinematics.openhand.OpenHand;
import com.groid.cinematics.openhand.mob.BellRinger;
import com.groid.cinematics.openhand.mob.Believer;
import com.groid.cinematics.openhand.mob.GildedOccultore;
import com.groid.cinematics.openhand.mob.OccultMob;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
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
import net.minecraft.world.entity.Mob;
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
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import org.jetbrains.annotations.Nullable;
import java.util.function.BiFunction;

/**
 * <b>The Calling.</b> Once Helvar is gone (docs/AGE_OF_THE_OPEN_HAND.md) the cult plants an altar in the wild at dawn and performs a rite that calls the Hierophant,
 * or something worse the stronger the rite is when it completes (the altar's ladder, {@link Rung}).
 * Nothing about it is hurried and nothing is free:
 * <ol>
 * <li><b>Gathering</b> (~35 s). The {@link Shrine} is raised piece by piece in Azazel's materials ({@link Palette}): the court levelled and paved outward from the
 *     centre, the dais and its pillar, braziers, the bell plinth, four <b>seals</b>, the wall and the eye columns. Six <b>Believers</b> climb out and kneel round the
 *     dais, the <b>Bell-Ringer</b> takes its plinth at the north gate, and the cult's guards (Occultores, Seepings, a Weaver, a Gehinnom Guard) climb out of the ground.
 *     Players can already be in the way.</li>
 * <li><b>The rite</b> ({@code riteSeconds}). A crimson bar fills while the Bell-Ringer tolls; each Believer's prayer quickens it. Break a seal (a few blows on its eye)
 *     and the rite is set back a fifth and the cult answers; break all four, or fell the Bell-Ringer (the Believers' prayer wards it), and the Calling is broken. Well
 *     along, a Gilded Occultore climbs out. Left alone, it completes.</li>
 * <li><b>Called.</b> The Hierophant (or what the rite's strength calls instead) steps out of the altar. The longer it stands the wider the altar's ground reaches ({@code callingRadius} over
 *     {@code callingGrowSeconds}): the land is turned into Azazel's, the cult's guards climb out of the frontier, and the Hierophant cannot be hurt while a seal stands
 *     (it takes {@link #WARD} of every blow). Break them all and it is open for {@link #OPEN_TICKS} ticks; then the seals are raised again, one by one, and the fight
 *     goes on. The Believers' prayer mends it while they live; the Bell-Ringer steps down and tolls for the cult, and rises again a minute after it falls. Its fall
 *     unmakes the altar and gives the land back, exactly.</li>
 * </ol>
 * Every block the altar changes is recorded and restored (the same discipline as Helvar's camps). Peaceful difficulty never starts a rite.
 */
public final class Calling {
    public enum Phase { GATHER, RITE, CALLED, ENDED }

    /**
     * The altar's ladder (docs/AGE_OF_THE_OPEN_HAND.md 9.2): what a completed rite calls by its strength (one point a standing seal, one a praying Believer), and what
     * the altar gives everyone near when it falls. Breaking seals and killing the congregation is how players choose the fight they want.
     */
    public enum Rung {
        HIEROPHANT("the Hierophant", 1500), CALLED_THING("the Called Thing", 2200), LORD("the Lord of Gehinnom", 3000), ECHO("an Echo of Paimon", 4000);

        public final String label;
        public final int xp;

        Rung(String label, int xp) {
            this.label = label;
            this.xp = xp;
        }
    }

    /** {@link #summon} kind: the Cult of Azazel's own Gehinnom Guard (nothing without that mod). */
    public static final String GEHINNOM_GUARD = "gehinnom_guard";

    public static final String BOSS_TAG = "GroidCallingBoss";
    public static final String GUARD_TAG = "GroidCallingSite";
    /** What the Hierophant takes of a blow while a seal stands. */
    public static final float WARD = 0.12F;
    /** What it takes while it is open (all seals down). */
    public static final float OPEN = 1.35F;
    public static final int OPEN_TICKS = 14 * 20;
    private static final int GATHER_SECONDS = 35;
    private static final int SEALS = 4;
    /** How much each praying Believer quickens the rite (rite seconds a second, each). */
    private static final double PRAYER = 0.10;
    /** What each praying Believer mends of the Hierophant's health a second. */
    private static final float MEND = 0.001F;
    private static final int RINGER_BACK_TICKS = 60 * 20;
    /** The Cult of Azazel's own soldier, an escort of the rite when that mod is installed. */
    private static final ResourceLocation CULT_GUARD = new ResourceLocation("netherman", "guardian");
    private static final String NAME = "groid_calling";

    /** Set by the compat that provides the Hierophant (illage): spawns it at the point, in the world, and returns it. Null: the lowest rung calls the Called Thing. */
    public static BiFunction<ServerLevel, Vec3, LivingEntity> bossFactory;

    /**
     * The cult's HolyHell bodies (compat/holyhell, only with HolyHell installed): the <b>veil</b> over the court, its Veilkeepers and the region that feeds them, the
     * sacrifices, the raids. Null without it: the altar works as before.
     */
    public interface Hooks {
        /** Every second of a living altar (not ENDED), wherever its players are. {@code secs}: seconds since it was planted. */
        void second(ServerLevel ow, UUID site, BlockPos pos, Phase phase, long secs, double radius, @Nullable LivingEntity boss);

        /** What the veil leaves of a blow on what the altar called (1: no veil over it). */
        float ward(UUID site);

        /** How fast the rite runs (1: as ever; the veil slows it while it stands, so breaking it is a race, not a lost cause). */
        float riteRate(UUID site);

        /** The altar's rite completed and {@code boss} stepped out. */
        void called(ServerLevel ow, UUID site, LivingEntity boss);

        /** The altar ended ({@code won}: what it called fell). */
        void ended(ServerLevel ow, UUID site, boolean won);
    }

    public static Hooks hooks;
    /** What each sacrifice on the altar adds to what it calls (health and damage), and the most it can add. */
    public static final double SACRIFICE_POWER = 0.06, SACRIFICE_MAX = 0.6;
    private static final UUID TITHE_POWER = UUID.fromString("7d0c6e44-2f1a-4c0b-8f51-3b6a9e2d7c10");

    private Calling() {}

    // ------------------------------------------------------------------ data

    static final class Site {
        UUID id = UUID.randomUUID();
        BlockPos pos;
        Phase phase = Phase.GATHER;
        long born, calledAt, openUntil;
        int rite, built, tithe;
        double radius = 10;
        UUID boss, ringer;
        /** What the rite called (saved: the altar pays by it). */
        Rung rung = Rung.HIEROPHANT;
        /** Dev: what the rite calls whatever its strength (not saved). */
        Rung forced;
        long ringerBack;
        /** Where what it called was last seen (to tell "not loaded" from "gone"). */
        long bossAt;
        boolean wild = true, gilded;
        int frontiers;
        /** Prayer not yet turned into rite seconds (not saved: under a second's worth). */
        double prayer;
        final List<BlockPos> seals = new ArrayList<>();
        /** The altar's statues of Azazel (AltarStatue), removed with it. */
        final List<UUID> statues = new ArrayList<>();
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
            net.minecraft.nbt.ListTag st = new net.minecraft.nbt.ListTag();
            for (UUID u : statues) st.add(net.minecraft.nbt.NbtUtils.createUUID(u));
            t.put("statues", st);
            t.putLong("pos", pos.asLong());
            t.putInt("phase", phase.ordinal());
            t.putLong("born", born);
            t.putLong("calledAt", calledAt);
            t.putLong("openUntil", openUntil);
            t.putInt("rite", rite);
            t.putInt("built", built);
            t.putDouble("radius", radius);
            if (boss != null) t.putUUID("boss", boss);
            if (ringer != null) t.putUUID("ringer", ringer);
            t.putInt("rung", rung.ordinal());
            t.putLong("ringerBack", ringerBack);
            t.putBoolean("gilded", gilded);
            t.putInt("frontiers", frontiers);
            t.putInt("tithe", tithe);
            t.putLong("bossAt", bossAt);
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
            for (net.minecraft.nbt.Tag u : t.getList("statues", net.minecraft.nbt.Tag.TAG_INT_ARRAY)) s.statues.add(net.minecraft.nbt.NbtUtils.loadUUID(u));
            s.pos = BlockPos.of(t.getLong("pos"));
            s.phase = Phase.values()[Math.min(Phase.values().length - 1, t.getInt("phase"))];
            s.born = t.getLong("born");
            s.calledAt = t.getLong("calledAt");
            s.openUntil = t.getLong("openUntil");
            s.rite = t.getInt("rite");
            s.built = t.getInt("built");
            s.radius = t.getDouble("radius");
            if (t.hasUUID("boss")) s.boss = t.getUUID("boss");
            if (t.hasUUID("ringer")) s.ringer = t.getUUID("ringer");
            s.rung = Rung.values()[Math.min(Rung.values().length - 1, t.getInt("rung"))];
            s.ringerBack = t.getLong("ringerBack");
            s.gilded = t.getBoolean("gilded");
            s.frontiers = t.getInt("frontiers");
            s.tithe = t.getInt("tithe");
            s.bossAt = t.getLong("bossAt");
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
        float veil = hooks == null ? 1F : hooks.ward(s.id);
        if (s.sealsUp() > 0) return WARD * veil;
        return (boss.level().getGameTime() < s.openUntil ? OPEN : 1F) * veil;
    }

    /** A body of the cult climbs out near {@code near} for this altar's Hierophant (nothing if the altar already has all the guards it may). */
    public static void summon(Entity boss, String kind, BlockPos near, double r) {
        Site s = siteOfBoss(boss);
        if (s == null || !(boss.level() instanceof ServerLevel ow) || fighters(ow, s).size() >= CineConfig.HAND_CALLING_GUARDS.get() + 4) return;
        spawnAt(ow, s, kind, near, r);
    }

    /** Is there room for more of the cult's guards round the Hierophant (they never outnumber {@code callingGuards})? */
    public static boolean guardRoom(Entity boss) {
        Site s = siteOfBoss(boss);
        return s == null || fighters((ServerLevel) boss.level(), s).size() < CineConfig.HAND_CALLING_GUARDS.get();
    }

    /** The altar's centre and ground radius for this Hierophant, or null. */
    /** Every standing altar's centre (for the cult's pilgrims and its dawn bells). */
    /** A living altar, as the compats see it. */
    public record Altar(UUID id, BlockPos pos, Phase phase, long born) {}

    /** Every living altar (not ending). */
    public static List<Altar> living(MinecraftServer server) {
        List<Altar> out = new ArrayList<>();
        for (Site s : data(server.overworld()).sites) if (s.phase != Phase.ENDED) out.add(new Altar(s.id, s.pos, s.phase, s.born));
        return out;
    }

    public static List<BlockPos> altars(MinecraftServer server) {
        List<BlockPos> out = new ArrayList<>();
        for (Site s : data(server.overworld()).sites) if (s.phase != Phase.ENDED) out.add(s.pos);
        return out;
    }

    public static Vec3 centre(Entity boss) {
        Site s = siteOfBoss(boss);
        return s == null ? null : Vec3.atBottomCenterOf(s.pos);
    }

    public static double radius(Entity boss) {
        Site s = siteOfBoss(boss);
        return s == null ? 0 : s.radius;
    }

    public static boolean enabled() {
        return CineConfig.HAND_CALLING.get() && HandMobs.OCCULTORE != null;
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
            s.seals.add(Shrine.seal(s, i));
            s.up.add(false);
            s.rebuildAt.add(0L);
        }
        data(ow).sites.add(s);
        data(ow).setDirty();
        ow.playSound(null, at, SoundEvents.BELL_BLOCK, SoundSource.HOSTILE, 4F, 0.5F);
        GroidCinematics.LOG.info("[cine] the cult plants an altar at {}", at);
        return s;
    }

    /** A column's surface block. */
    private static BlockPos ground(ServerLevel level, int x, int z) {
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
        if (hooks != null && s.phase != Phase.ENDED) hooks.second(ow, s.id, s.pos, s.phase, (now - s.born) / 20, s.radius, boss(ow, s));
    }

    private static boolean anyNear(ServerLevel ow, Site s, double r) {
        for (ServerPlayer p : ow.players()) if (!p.isSpectator() && p.distanceToSqr(s.pos.getX(), p.getY(), s.pos.getZ()) < r * r) return true;
        return false;
    }

    // ------------------------------------------------------------------ gathering: the circle is drawn, the seals rise, the guards climb out

    private static void beginGather(ServerLevel ow, Site s) {
        s.built = 1;
        HandFx.bell(ow, s.pos, 5F, 0.45F);
        for (int i = 0; i < 4; i++) spawn(ow, s, "occultore", 14);
    }

    /** A second of the Gathering: the shrine rises a piece at a time, the congregation and the keeper of the rite take their places, the guards climb out. */
    private static void gather(ServerLevel ow, Site s) {
        long secs = (ow.getGameTime() - s.born) / 20;
        Shrine.build(ow, s, secs);
        if (secs >= 15 && secs < 15 + Shrine.BELIEVERS) believer(ow, s, (int) (secs - 15));
        if (secs == 18) ringer(ow, s);
        if (secs == 10) for (int i = 0; i < 2; i++) spawn(ow, s, "seeping", 15);
        if (secs == 20) spawn(ow, s, "weaver", 13);
        if (secs == 30) cultGuard(ow, s, 15);
        for (int i = 0; i < SEALS; i++) if (secs == 21 + i * 3 && !s.up.get(i)) raiseSeal(ow, s, i);
    }

    private static void raiseSeal(ServerLevel ow, Site s, int i) {
        BlockPos g = s.seals.get(i);
        Shrine.sealPlinth(ow, s, i);
        clearAbove(ow, s, g.below(), 6);
        put(ow, s, g, Blocks.CRYING_OBSIDIAN.defaultBlockState());
        for (int h = 1; h <= 3; h++) put(ow, s, g.above(h), Blocks.GILDED_BLACKSTONE.defaultBlockState());
        put(ow, s, g.above(4), Palette.eye());
        s.up.set(i, true);
        HandFx.column(ow, Vec3.atBottomCenterOf(g.above()), 1.0, 5);
        ow.playSound(null, g, SoundEvents.ANVIL_PLACE, SoundSource.HOSTILE, 1.5F, 0.5F);
        HandFx.bell(ow, g, 1.5F, 0.8F);
    }

    // ------------------------------------------------------------------ the rite

    /** A second of the rite: it goes on only while the Bell-Ringer tolls, and each praying Believer quickens it (their prayer drawn to the bell in gold). */
    private static void rite(ServerLevel ow, Site s) {
        int total = CineConfig.HAND_RITE_SECONDS.get();
        BellRinger r = ringer(ow, s, true);
        if (r == null || r.isRising()) return;
        List<Believer> praying = believers(ow, s);
        int before = s.rite;
        s.prayer += (1 + PRAYER * praying.size()) * (hooks == null ? 1F : hooks.riteRate(s.id));
        while (s.prayer >= 1) {
            s.rite++;
            s.prayer -= 1;
        }
        if (ow.getGameTime() / 20 % 2 == 0) r.ring(2.5F + 2F * s.rite / total, 0.5F + 0.4F * s.rite / total);
        for (Believer b : praying) HandFx.line(ow, b.position().add(0, 0.8, 0), r.position().add(0, 2.6, 0), HandFx.GOLD);
        // the guards stay; a few more climb out as it nears its end, and the Gilded once it is well along
        if (s.rite / 20 != before / 20 && fighters(ow, s).size() < CineConfig.HAND_CALLING_GUARDS.get()) spawn(ow, s, ow.random.nextBoolean() ? "occultore" : "seeping", 12);
        if (!s.gilded && s.rite >= total * 0.6) {
            s.gilded = true;
            spawn(ow, s, "gilded_occultore", 9);
            HandFx.bell(ow, s.pos, 4F, 0.4F);
        }
        rouse(ow, s);
        if (s.rite >= total) call(ow, s);
    }

    /** The rite is complete: what its strength calls steps out of the altar. */
    private static void call(ServerLevel ow, Site s) {
        Shrine.openPillar(ow, s);
        Vec3 at = Shrine.top(s);
        int strength = s.sealsUp() + believers(ow, s).size();
        s.rung = s.forced != null ? s.forced : rung(strength);
        LivingEntity boss = raise(ow, s, at);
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
        BellRinger r = ringer(ow, s, false);
        if (r != null) r.anchor(null);                                                   // it steps down from its plinth and fights
        ow.playSound(null, s.pos, SoundEvents.WITHER_SPAWN, SoundSource.HOSTILE, 3F, 0.5F);
        empower(boss, s.tithe);
        if (hooks != null) hooks.called(ow, s.id, boss);
        GroidCinematics.LOG.info("[cine] the Calling is complete at {} (strength {}): {} stands", s.pos, strength, s.rung.label);
    }

    /** The rung a rite of this strength calls: an Echo of Paimon at full strength (no seal broken, the whole congregation praying; it feeds the True Paimon's ash). */
    static Rung rung(int strength) {
        if (com.groid.cinematics.openhand.paimon.PaimonGate.exists() && strength >= CineConfig.PAIMON_STRENGTH.get()) return Rung.ECHO;
        if (strength >= CineConfig.LADDER_LORD.get()) return Rung.LORD;
        if (strength >= CineConfig.LADDER_CALLED.get()) return Rung.CALLED_THING;
        return Rung.HIEROPHANT;
    }

    /** Raises the site's rung on the dais top; a rung that cannot come (its mod missing) is stepped down to one that can, and the site's rung says which came. */
    private static LivingEntity raise(ServerLevel ow, Site s, Vec3 at) {
        if (s.rung == Rung.ECHO) {
            LivingEntity echo = com.groid.cinematics.openhand.paimon.PaimonGate.echo(ow, at);
            if (echo != null) return echo;
            s.rung = Rung.LORD;
        }
        if (s.rung == Rung.HIEROPHANT) {
            if (bossFactory != null) return bossFactory.apply(ow, at);
            s.rung = Rung.CALLED_THING;
        }
        EntityType<? extends OccultMob> type = HandMobs.byName(s.rung == Rung.LORD ? "lord_of_gehinnom" : "called_thing");
        OccultMob m = type == null ? null : type.create(ow);
        if (m == null) return null;
        m.moveTo(at.x, at.y, at.z, ow.random.nextFloat() * 360F, 0);
        m.finalizeSpawn(ow, ow.getCurrentDifficultyAt(m.blockPosition()), MobSpawnType.EVENT, null, null);
        m.setPersistenceRequired();
        ow.addFreshEntity(m);
        return m;
    }

    /** Dev: every altar's rite calls this rung when it completes, whatever its strength. */
    public static int force(MinecraftServer server, Rung rung) {
        int n = 0;
        for (Site s : data(server.overworld()).sites) if (s.phase == Phase.GATHER || s.phase == Phase.RITE) {
            s.forced = rung;
            n++;
        }
        return n;
    }

    // ------------------------------------------------------------------ called: the ground widens, the cult climbs out, the seals hold

    private static void called(ServerLevel ow, Site s, boolean near) {
        long now = ow.getGameTime();
        LivingEntity boss = boss(ow, s);
        if (boss == null) {
            // not found: only gone if the chunk it was last seen in has its entities loaded (a real death ends it in died(); this is a body removed some other way)
            BlockPos last = s.bossAt == 0 ? s.pos : BlockPos.of(s.bossAt);
            if (ow.areEntitiesLoaded(net.minecraft.world.level.ChunkPos.asLong(last)) && ow.areEntitiesLoaded(net.minecraft.world.level.ChunkPos.asLong(s.pos))) end(ow, s, false);
            return;
        }
        if (!boss.isAlive()) return;                                                       // dying: died() ends it
        s.bossAt = boss.blockPosition().asLong();
        if (near) {
            double grow = Math.min(1.0, (now - s.calledAt) / (CineConfig.HAND_CALLING_GROW_SECONDS.get() * 20.0));
            s.radius = 12 + (CineConfig.HAND_CALLING_RADIUS.get() - 12) * grow;
            transform(ow, s);
            if (now % 400 < 20 && fighters(ow, s).size() < CineConfig.HAND_CALLING_GUARDS.get()) frontier(ow, s);
        }
        // the congregation's prayer mends it, drawn to it in gold
        for (Believer b : believers(ow, s)) {
            boss.heal(boss.getMaxHealth() * MEND);
            if (now / 20 % 2 == 0) HandFx.line(ow, b.position().add(0, 0.8, 0), boss.position().add(0, boss.getBbHeight() * 0.6, 0), HandFx.GOLD);
        }
        // the Bell-Ringer, fallen, climbs back onto its plinth a while later and steps down again
        if (ringer(ow, s, false) == null) {
            if (s.ringerBack == 0) s.ringerBack = now + RINGER_BACK_TICKS;
            else if (now >= s.ringerBack && near) {
                s.ringerBack = 0;
                BellRinger r = ringer(ow, s);
                if (r != null) r.anchor(null);
            }
        }
        rouse(ow, s);
        // it is bound to the altar's ground: it is brought back, in smoke, when it strays past the edge
        Vec3 c = Vec3.atBottomCenterOf(s.pos);
        if (boss.position().subtract(c).multiply(1, 0, 1).length() > s.radius + 3) {
            HandCast.sendNear(ow, HandCast.SIGIL, boss.position(), boss.position(), 1.6, 12);
            Vec3 top = Shrine.top(s);
            boss.teleportTo(top.x, top.y, top.z);
            HandCast.sendNear(ow, HandCast.PILLAR, boss.position(), boss.position(), 1.4, 18);
        }
        // the seals: all down opens it for a while, then they are raised again one by one
        if (s.sealsUp() == 0 && s.openUntil == 0) {
            s.openUntil = now + OPEN_TICKS;
            for (int i = 0; i < SEALS; i++) s.rebuildAt.set(i, s.openUntil + i * 160L);
            ow.playSound(null, s.pos, SoundEvents.BELL_RESONATE, SoundSource.HOSTILE, 4F, 0.4F);
        }
        for (int i = 0; i < SEALS; i++) if (!s.up.get(i) && s.rebuildAt.get(i) > 0 && now >= s.rebuildAt.get(i)) {
            s.rebuildAt.set(i, 0L);                                                         // each is raised once, in its turn, whatever the others do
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
            BlockPos top = ground(ow, x, z);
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

    /** Everything of this altar's: guards, the congregation, the Bell-Ringer, the Cult's own escorts. */
    private static List<Mob> guards(ServerLevel ow, Site s) {
        return ow.getEntitiesOfClass(Mob.class, new AABB(s.pos).inflate(CineConfig.HAND_CALLING_RADIUS.get() + 40, 40, CineConfig.HAND_CALLING_RADIUS.get() + 40),
                m -> m.isAlive() && m.getPersistentData().hasUUID(GUARD_TAG) && m.getPersistentData().getUUID(GUARD_TAG).equals(s.id));
    }

    /** The ones that fight (what {@code callingGuards} counts): not the Believers, not the Bell-Ringer. */
    private static List<Mob> fighters(ServerLevel ow, Site s) {
        List<Mob> l = guards(ow, s);
        l.removeIf(m -> m instanceof Believer || m instanceof BellRinger);
        return l;
    }

    private static List<Believer> believers(ServerLevel ow, Site s) {
        List<Believer> out = new ArrayList<>();
        for (Mob m : guards(ow, s)) if (m instanceof Believer b && !b.isRising() && b.distanceToSqr(Vec3.atCenterOf(s.pos)) < 30 * 30) out.add(b);
        return out;
    }

    /** This altar's Bell-Ringer, or null. {@code raise}: none standing (never seen, or lost to an unloaded chunk) means one climbs onto the plinth now. */
    private static BellRinger ringer(ServerLevel ow, Site s, boolean raise) {
        if (s.ringer != null && ow.getEntity(s.ringer) instanceof BellRinger r && r.isAlive()) return r;
        return raise ? ringer(ow, s) : null;
    }

    /** The Bell-Ringer climbs onto its plinth (held there for the rite). */
    private static BellRinger ringer(ServerLevel ow, Site s) {
        if (HandMobs.BELL_RINGER == null) return null;
        BellRinger r = HandMobs.BELL_RINGER.get().create(ow);
        if (r == null) return null;
        BlockPos p = Shrine.plinth(s);
        r.moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 0F, 0);                     // facing south, into the court
        r.getPersistentData().putUUID(GUARD_TAG, s.id);
        r.finalizeSpawn(ow, ow.getCurrentDifficultyAt(p), MobSpawnType.EVENT, null, null);
        r.setPersistenceRequired();
        r.anchor(p);
        ow.addFreshEntity(r);
        s.ringer = r.getUUID();
        HandFx.column(ow, Vec3.atBottomCenterOf(p), 1.6, 5);
        HandFx.bell(ow, p, 4F, 0.45F);
        return r;
    }

    /** The k-th Believer climbs out at its place in the ring, facing the altar, and bows. */
    private static void believer(ServerLevel ow, Site s, int k) {
        if (HandMobs.BELIEVER == null) return;
        Believer b = HandMobs.BELIEVER.get().create(ow);
        if (b == null) return;
        BlockPos p = Shrine.believer(s, k);
        float face = (float) Math.toDegrees(Math.atan2(s.pos.getZ() - p.getZ(), s.pos.getX() - p.getX())) - 90F;
        b.moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, face, 0);
        b.setYHeadRot(face);
        b.setYBodyRot(face);
        b.getPersistentData().putUUID(GUARD_TAG, s.id);
        b.finalizeSpawn(ow, ow.getCurrentDifficultyAt(p), MobSpawnType.EVENT, null, null);
        b.setPersistenceRequired();
        ow.addFreshEntity(b);
    }

    /** The Cult of Azazel's own Gehinnom Guard (when that mod is installed) climbs out as an escort: tagged as the cult's, hardened, set on players. */
    private static void cultGuard(ServerLevel ow, Site s, double r) {
        for (int tries = 0; tries < 8; tries++) {
            double a = ow.random.nextDouble() * Math.PI * 2;
            int x = s.pos.getX() + (int) Math.round(Math.cos(a) * r), z = s.pos.getZ() + (int) Math.round(Math.sin(a) * r);
            if (!ow.hasChunk(x >> 4, z >> 4)) continue;
            BlockPos g = ow.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z));
            if (Math.abs(g.getY() - s.pos.getY()) > 6) continue;
            cultGuardAt(ow, s, g);
            return;
        }
    }

    /** One Gehinnom Guard climbs out at {@code g} (nothing without the Cult of Azazel). */
    private static void cultGuardAt(ServerLevel ow, Site s, BlockPos g) {
        var reg = net.minecraftforge.registries.ForgeRegistries.ENTITY_TYPES;
        EntityType<?> type = reg.containsKey(CULT_GUARD) ? reg.getValue(CULT_GUARD) : null;
        if (type == null || !(type.create(ow) instanceof Mob m)) return;
        m.moveTo(g.getX() + 0.5, g.getY(), g.getZ() + 0.5, ow.random.nextFloat() * 360F, 0);
        m.getPersistentData().putUUID(GUARD_TAG, s.id);
        m.getPersistentData().putBoolean(OccultMob.TAG, true);
        m.finalizeSpawn(ow, ow.getCurrentDifficultyAt(g), MobSpawnType.EVENT, null, null);
        m.setPersistenceRequired();
        OccultMob.harden(m);
        ow.addFreshEntity(m);
        HandFx.column(ow, m.position(), 1.4, 5);
    }

    /** The Cult's escorts are set on the nearest player (their own AI may wait to be provoked). */
    private static void rouse(ServerLevel ow, Site s) {
        for (Mob m : guards(ow, s)) {
            if (m instanceof OccultMob || m.getTarget() != null && m.getTarget().isAlive()) continue;
            Player p = ow.getNearestPlayer(m, 32);
            if (p != null && !p.isCreative() && !p.isSpectator()) m.setTarget(p);
        }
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
        s.frontiers++;
        spawn(ow, s, "occultore", r);
        spawn(ow, s, "occultore", r);
        spawn(ow, s, ow.random.nextInt(3) == 0 ? "weaver" : "seeping", r);
        List<Mob> all = guards(ow, s);
        if (s.frontiers % 4 == 0 && all.stream().noneMatch(m -> m instanceof GildedOccultore)) spawn(ow, s, "gilded_occultore", r);
        if (s.frontiers % 3 == 0 && all.stream().filter(m -> !(m instanceof OccultMob)).count() < 2) cultGuard(ow, s, r);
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
        if (GEHINNOM_GUARD.equals(kind)) {
            double a = ow.random.nextDouble() * Math.PI * 2;
            cultGuardAt(ow, s, ow.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, near.offset((int) Math.round(Math.cos(a) * r), 0, (int) Math.round(Math.sin(a) * r))));
            return;
        }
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

    /** {@code won}: what it called fell (the Calling is undone and the guards fall with it); otherwise the rite was broken (the cult withdraws). */
    private static void end(ServerLevel ow, Site s, boolean won) {
        s.phase = Phase.ENDED;
        if (hooks != null) hooks.ended(ow, s.id, won);
        for (Mob m : guards(ow, s)) {
            HandCast.sendNear(ow, HandCast.SIGIL, m.position(), m.position(), 1.2, 14);
            m.discard();
        }
        LivingEntity boss = boss(ow, s);
        if (boss != null && boss.isAlive() && !won) boss.discard();
        Shrine.removeStatues(ow, s);
        HandFx.bell(ow, s.pos, 5F, won ? 0.7F : 0.4F);
        int xp = won ? s.rung.xp : 250;
        for (ServerPlayer p : ow.players()) if (p.distanceToSqr(s.pos.getX(), p.getY(), s.pos.getZ()) < 70 * 70) p.giveExperiencePoints(xp);
        GroidCinematics.LOG.info("[cine] the Calling at {} ends ({})", s.pos, won ? s.rung.label + " fell" : "the rite was broken");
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
    static void put(ServerLevel ow, Site s, BlockPos p, BlockState to) {
        if (!ow.hasChunkAt(p) || to.isAir() && ow.getBlockState(p).isAir()) return;
        if (s.touched.add(p.asLong())) {
            s.changed.add(p.immutable());
            s.before.add(ow.getBlockState(p));
        }
        ow.setBlock(p, to, 2);
    }

    /** Clears plants and loose growth above a made block (never a player's own building). */
    static void clearAbove(ServerLevel ow, Site s, BlockPos g, int h) {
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
            s.bar.setName(Component.translatable("bar.groidcinematics.calling"));        // the colour and the fill say whether the seals hold; no words do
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
                if (ow.random.nextInt(8) == 0) ow.playSound(null, p.blockPosition(), SoundEvents.AMBIENT_CRIMSON_FOREST_MOOD.get(), SoundSource.AMBIENT, 1.2F, 0.7F);
            }
        }
        Vec3 c = Shrine.crown(s);
        for (int i = 0; i < s.seals.size(); i++) if (s.up.get(i)) {
            Vec3 top = Vec3.atCenterOf(s.seals.get(i).above(4));
            HandFx.line(ow, top, c, HandFx.GOLD);
        }
    }

    // ------------------------------------------------------------------ what was left in unloaded chunks

    /**
     * A body of an altar that has ended (it was in an unloaded chunk when the altar ended), or a Bell-Ringer that is not its altar's own (one was raised again while
     * this one was unloaded), goes back into the ground as it loads.
     */
    @SubscribeEvent
    public static void joined(net.minecraftforge.event.entity.EntityJoinLevelEvent e) {
        if (!(e.getLevel() instanceof ServerLevel sl) || !e.loadedFromDisk()) return;
        var tag = e.getEntity().getPersistentData();
        UUID id = tag.hasUUID(GUARD_TAG) ? tag.getUUID(GUARD_TAG) : tag.hasUUID(BOSS_TAG) ? tag.getUUID(BOSS_TAG) : null;
        if (id == null) return;
        Site site = null;
        for (Site s : data(sl.getServer().overworld()).sites) if (s.id.equals(id) && s.phase != Phase.ENDED) site = s;
        boolean stray = site == null || e.getEntity() instanceof BellRinger && site.ringer != null && !site.ringer.equals(e.getEntity().getUUID());
        if (stray) e.setCanceled(true);
    }

    // ------------------------------------------------------------------ the Hierophant's death

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void died(LivingDeathEvent e) {
        if (e.getEntity() instanceof BellRinger r && r.getPersistentData().hasUUID(GUARD_TAG) && r.level() instanceof ServerLevel rl) {
            UUID id = r.getPersistentData().getUUID(GUARD_TAG);
            Data d = data(rl.getServer().overworld());
            for (Site s : new ArrayList<>(d.sites)) if (s.id.equals(id) && (s.phase == Phase.GATHER || s.phase == Phase.RITE)) {
                HandFx.bell(rl, r.blockPosition(), 6F, 0.3F);                                // the bell falls silent before the rite is done: the Calling is broken
                rl.playSound(null, r.blockPosition(), SoundEvents.BELL_RESONATE, SoundSource.HOSTILE, 4F, 0.3F);
                end(rl, s, false);
                d.setDirty();
            }
            return;
        }
        if (!e.getEntity().getPersistentData().hasUUID(BOSS_TAG) || !(e.getEntity().level() instanceof ServerLevel sl)) return;
        Site s = siteOfBoss(e.getEntity());
        if (s != null && s.phase == Phase.CALLED) {
            end(sl, s, true);
            data(sl.getServer().overworld()).setDirty();
        }
    }

    // ------------------------------------------------------------------ sacrifices (compat/holyhell: the Zealots drag the land's beasts to the altar)

    /**
     * A beast (or a villager) is given to the altar {@code site}: during the rite it quickens it by a twentieth; once something has been called it grows by
     * {@link #SACRIFICE_POWER} (health and damage, at most {@link #SACRIFICE_MAX}) and is mended by as much. Every sacrifice is counted for what the next rite calls.
     */
    public static void sacrifice(ServerLevel ow, UUID site, Vec3 at) {
        Data d = data(ow.getServer().overworld());
        for (Site s : d.sites) if (s.id.equals(site) && s.phase != Phase.ENDED) {
            s.tithe++;
            if (s.phase == Phase.RITE) s.rite = Math.min(CineConfig.HAND_RITE_SECONDS.get() - 1, s.rite + CineConfig.HAND_RITE_SECONDS.get() / 20);
            LivingEntity boss = boss(ow, s);
            if (s.phase == Phase.CALLED && boss != null && boss.isAlive()) {
                empower(boss, s.tithe);
                boss.heal((float) (boss.getMaxHealth() * SACRIFICE_POWER));
                HandFx.line(ow, at, boss.position().add(0, boss.getBbHeight() * 0.6, 0), HandFx.CRIMSON);
            }
            HandFx.column(ow, at, 1.2, 6);
            HandFx.bell(ow, s.pos, 3F, 0.35F);
            ow.playSound(null, BlockPos.containing(at), SoundEvents.WITHER_SHOOT, SoundSource.HOSTILE, 2F, 0.5F);
            GroidCinematics.LOG.info("[cult] the altar at {} has a sacrifice ({} in all)", s.pos, s.tithe);
            d.setDirty();
            return;
        }
    }

    /** How many sacrifices the altar {@code site} has had (0 if there is no such altar). */
    public static int tithe(MinecraftServer server, UUID site) {
        for (Site s : data(server.overworld()).sites) if (s.id.equals(site)) return s.tithe;
        return 0;
    }

    /** Health and damage of what an altar called, raised by its sacrifices (a fixed modifier, replaced as the count grows). */
    private static void empower(LivingEntity boss, int tithe) {
        double add = Math.min(SACRIFICE_MAX, tithe * SACRIFICE_POWER);
        for (var attr : new net.minecraft.world.entity.ai.attributes.Attribute[]{net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH,
                net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE}) {
            var a = boss.getAttribute(attr);
            if (a == null) continue;
            float frac = boss.getHealth() / boss.getMaxHealth();
            a.removeModifier(TITHE_POWER);
            if (add > 0) a.addPermanentModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(TITHE_POWER, "groid_tithe", add,
                    net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.MULTIPLY_TOTAL));
            if (attr == net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH) com.groid.cinematics.core.caps.DamageCaps.uncapped(() -> boss.setHealth(boss.getMaxHealth() * frac));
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
