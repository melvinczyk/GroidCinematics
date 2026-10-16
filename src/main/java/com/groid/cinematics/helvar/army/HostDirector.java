package com.groid.cinematics.helvar.army;

import com.groid.cinematics.CineConfig;
import com.groid.cinematics.helvar.clone.Ledger;
import com.groid.cinematics.wisp.WispBases;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Helvar's Army: an army that is in the world whether or not anyone is watching it.
 * <ul>
 * <li><b>Mustering.</b> A player who has called the Wither (he is paying attention), on the Overworld's surface, is now and then made the
 * reason for a host: it musters some 220 blocks off and marches on its <b>objective</b>, the nearest village to that player if there is
 * one ("the drums will be beaten at dusk and the column will walk until it finds a village", his Edict), else the player. A camp of his
 * can also send one out ({@link Camps}).</li>
 * <li><b>The march.</b> Unwatched, the host is a column on the map that moves (saved, so it marches on across restarts). Everyone
 * within {@link #HEAR} blocks hears its drums from where it is ("Drums to the north-east"). When a player comes within
 * {@link #MATERIALIZE} blocks it stands up out of the ground there, in formation, and marches for real; when they leave, it sinks back
 * into the column and goes on.</li>
 * <li><b>The fight.</b> Its Standard-Bearer decides it. He cannot fall until a quarter of the army has; when he does the rest dissolve soul by soul within seconds (armyVanishOnBannerFall; off: they fight on leaderless). Let him live two
 * minutes of fighting, or run, and he plants the standard: a camp ({@link Camps}). At a village no one defends it plants there.</li>
 * <li><b>Attention.</b> Every host broken and camp fallen draws more of his attention ({@link #attention}): the next host is larger and
 * brings worse things (tier 1 to 4: Legionaries, Archers, a Binder; then the Drummer, Cavalry and a Clerk; then the Mutant Soul Zombie
 * and a Charred Knight; then the Knight and Revenant together, more of everything).</li>
 * </ul>
 */
public final class HostDirector {
    public static final double CHARGE = 18;                      // the front is this close to the player: the line breaks into the charge
    public static final int HEAR = 320, MATERIALIZE = 96, LEAVE = 140, MUSTER_DIST = 220, PLANT_AFTER = 20 * 60 * 2, FLEE_PLANT = 20 * 90,
            SIEGE = 20 * 40, MAX_UNITS = 90;
    private static final double MARCH = 1.6;                       // blocks a second, on the map
    private static final ResourceLocation WITHERING_HEIGHTS = new ResourceLocation("minecraft", "nether/summon_wither");
    private static final String NAME = "groid_helvar_hosts";

    // ------------------------------------------------------------------ state

    public static final class Host {
        public UUID id = UUID.randomUUID();
        public UUID player;                        // who it was sent for (may be null: mustered by a camp for a village)
        public BlockPos objective;                 // a village's meeting point, or null: the player
        public String objectiveName = "";
        public double x, z;
        public int tier = 1;
        public final List<String> roster = new ArrayList<>();      // what is still in it (kinds), while it is a column
        public boolean materialized, broken;
        public final List<UUID> units = new ArrayList<>();
        public UUID standard;
        public long engagedAt = -1, farSince = -1, brokenAt = -1, arrivedAt = -1, nextHeard, startedAt;
        public int total, waves;
        public long lastWave, lastRead, lastHorn;
        public float killed;                       // fraction of the army that has fallen (set each pass; gates the Standard-Bearer)
        public boolean leaderFell;
        public long capSince = -1;                // since when it has been taking ground (a siege or a fight): the dark spreads with it (not saved)
        public boolean charged;                    // the line has broken into the charge (not saved: a reload re-forms it)
        public boolean wrath;                      // the Standard has gone below half and the host is enraged (not saved: a reload re-arms it)
        public Vec3 heading;                       // the way it faces and marches (kept while it has no goal)
        ServerBossEvent bar;

        CompoundTag save() {
            CompoundTag t = new CompoundTag();
            t.putUUID("id", id);
            if (player != null) t.putUUID("player", player);
            if (objective != null) t.putLong("objective", objective.asLong());
            t.putString("objectiveName", objectiveName);
            t.putDouble("x", x);
            t.putDouble("z", z);
            t.putInt("tier", tier);
            ListTag r = new ListTag();
            for (String s : roster) r.add(StringTag.valueOf(s));
            t.put("roster", r);
            t.putLong("arrivedAt", arrivedAt);
            t.putLong("startedAt", startedAt);
            t.putInt("total", total);
            return t;
        }

        static Host load(CompoundTag t) {
            Host h = new Host();
            h.id = t.getUUID("id");
            if (t.hasUUID("player")) h.player = t.getUUID("player");
            if (t.contains("objective")) h.objective = BlockPos.of(t.getLong("objective"));
            h.objectiveName = t.getString("objectiveName");
            h.x = t.getDouble("x");
            h.z = t.getDouble("z");
            h.tier = t.getInt("tier");
            for (Tag s : t.getList("roster", Tag.TAG_STRING)) h.roster.add(s.getAsString());
            h.arrivedAt = t.getLong("arrivedAt");
            h.startedAt = t.getLong("startedAt");
            h.total = t.getInt("total");
            return h;
        }
    }

    public static final class Data extends SavedData {
        public final List<Host> hosts = new ArrayList<>();
        public int attention;

        static Data load(CompoundTag tag) {
            Data d = new Data();
            for (Tag t : tag.getList("hosts", Tag.TAG_COMPOUND)) d.hosts.add(Host.load((CompoundTag) t));
            d.attention = tag.getInt("attention");
            return d;
        }

        @Override
        public CompoundTag save(CompoundTag tag) {
            ListTag l = new ListTag();
            for (Host h : hosts) if (!h.broken) {
                // a host on the field is saved as the column it would sink back into
                if (h.materialized) h.roster.clear();
                l.add(h.save());
            }
            tag.put("hosts", l);
            tag.putInt("attention", attention);
            return tag;
        }
    }

    private HostDirector() {}

    public static Data data(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(Data::load, Data::new, NAME);
    }

    /** How hard the next host is (1..4), from how much of his attention the world has drawn. */
    public static int tier(MinecraftServer server) {
        return 1 + Math.min(3, data(server).attention / 2);
    }

    public static void attend(MinecraftServer server, int n) {
        Data d = data(server);
        d.attention += n;
        d.setDirty();
    }

    /** On start every host is a column again (its units, if any were saved, are cleaned away as they load: see Abilities#joined). */
    @SubscribeEvent
    public static void started(ServerStartedEvent e) {
        for (Host h : data(e.getServer()).hosts) {
            h.materialized = false;
            h.units.clear();
            if (h.roster.isEmpty()) h.roster.addAll(roster(h.tier, 0));
        }
    }

    // ------------------------------------------------------------------ the roster

    /** Army size by tier: small 100, medium 150, large 200, epic 200-250 (a little more for each extra player near the one it is sent for). */
    public static int size(int tier, int extra) {
        int base = switch (Math.max(1, Math.min(4, tier))) {
            case 1 -> 100;
            case 2 -> 150;
            case 3 -> 200;
            default -> 200 + new java.util.Random().nextInt(51);
        };
        base = (int) Math.round(base * CineConfig.ARMY_SIZE.get() * CineConfig.ARMY_TONE.get());
        return base + extra * (base / 10);
    }

    /** What a host of this tier marches with (front to back): the specials of its tier, and the rest filled out in Legionaries, Soul Zombies and Archers. */
    public static List<String> roster(int tier, int extra) {
        int t = Math.max(1, Math.min(4, tier));
        List<String> r = new ArrayList<>();
        r.add("standard");
        add(r, "drummer", new int[]{2, 3, 5, 8}[t - 1]);
        add(r, "binder", new int[]{1, 2, 3, 4}[t - 1]);
        add(r, "clerk", new int[]{0, 1, 2, 3}[t - 1]);
        add(r, "cav", heavy(new int[]{0, 4, 8, 16}[t - 1]));
        add(r, "charred", heavy(new int[]{2, 4, 6, 10}[t - 1]));
        add(r, "mutant", heavy(new int[]{0, 2, 4, 6}[t - 1]));
        add(r, "revenant", heavy(new int[]{0, 2, 4, 8}[t - 1]));
        add(r, "mknight", heavy(new int[]{0, 0, 2, 4}[t - 1]));
        add(r, "ossuary", heavy(new int[]{0, 0, 0, 4}[t - 1]));
        add(r, "bearer", heavy(new int[]{0, 0, 2, 6}[t - 1]));
        int fill = Math.max(0, size(t, extra) - r.size());
        int zombies = fill / 4, archers = fill / 4, legion = fill - zombies - archers;
        add(r, "legionary", legion);
        add(r, "zombie", zombies);
        add(r, "archer", archers);
        return r;
    }

    /** A tier's count of a heavy kind, scaled by {@code armyHeavyScale} (at least one while the tier has any and the scale is not 0). */
    private static int heavy(int n) {
        double k = CineConfig.ARMY_HEAVY.get();
        return n <= 0 || k <= 0 ? 0 : Math.max(1, (int) Math.round(n * k));
    }

    private static void add(List<String> r, String kind, int n) {
        for (int i = 0; i < n; i++) r.add(kind);
    }

    /**
     * What a unit of this host has over its kind: the army is not what one player can cut down in a minute. Every tier is tougher than the last
     * (tier 1: +30% health, +15% damage, +2 armour; tier 4: +120%, +60%, +8 armour, +9% speed), scaled by {@code armyHardness}.
     */
    static void harden(Mob m, int tier) {
        Units.add(m, net.minecraft.world.entity.ai.attributes.Attributes.FOLLOW_RANGE, 90);       // they will cross a county for you
        double k = CineConfig.ARMY_HARDNESS.get();
        if (k <= 0) return;
        int t = Math.max(1, Math.min(4, tier));
        Units.scale(m, net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH, 0.30 * t * k);
        Units.scale(m, net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE, 0.15 * t * k);
        Units.add(m, net.minecraft.world.entity.ai.attributes.Attributes.ARMOR, 2.0 * t * k);
        if (t >= 3) Units.scale(m, net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED, 0.045 * (t - 1) * k);
        m.setHealth(m.getMaxHealth());
    }

    // ------------------------------------------------------------------ ticking

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !CineConfig.ENABLED.get()) return;
        MinecraftServer server = e.getServer();
        ServerLevel level = server.overworld();
        if (com.groid.cinematics.openhand.OpenHand.helvarGone(server)) {                  // Helvar is dead to the world: nothing marches, nothing is planted
            if (server.getTickCount() % 20 == 0) dissolve(server, level);
            return;
        }
        long now = level.getGameTime();
        boolean second = server.getTickCount() % 20 == 0;
        if (server.getTickCount() % 40 == 0) Drums.tick(level);
        if (second) {
            Camps.tick(level);
            Warp.sky(level);
            if (CineConfig.HOST_CHANCE.get() > 0) {
                for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                    if (p.level() != level || !eligible(level, p)) continue;
                    if (now < p.getPersistentData().getLong("GroidHostNext") || level.random.nextDouble() >= CineConfig.HOST_CHANCE.get() || active(server, p) != null) continue;
                    muster(level, p, null);
                }
            }
        }
        Data d = data(server);
        for (Host h : new ArrayList<>(d.hosts)) {
            if (h.materialized) field(level, d, h, now);
            else if (second) column(level, d, h, now);
        }
        if (d.hosts.removeIf(h -> h.broken)) d.setDirty();
    }

    /** The pressure lifts (docs/AGE_OF_THE_OPEN_HAND.md §2): every camp gives its land back and every host dissolves, soul by soul. */
    private static void dissolve(MinecraftServer server, ServerLevel level) {
        for (var k : new ArrayList<>(Camps.data(level).camps)) Camps.fall(level, Camps.data(level), k, null);
        Data d = data(server);
        if (d.hosts.isEmpty()) return;
        for (Host h : d.hosts) {
            for (UUID u : h.units)
                for (ServerLevel l : server.getAllLevels())
                    if (l.getEntity(u) instanceof Mob m) {
                        puff(l, m);
                        break;
                    }
            h.broken = true;
            if (h.bar != null) h.bar.removeAllPlayers();
        }
        d.hosts.clear();
        d.setDirty();
    }

    private static boolean eligible(ServerLevel level, ServerPlayer p) {
        if (p.isSpectator() || p.gameMode.getGameModeForPlayer() == GameType.CREATIVE || level.getDifficulty() == Difficulty.PEACEFUL) return false;
        if (!level.canSeeSky(p.blockPosition()) || Camps.near(level, p.blockPosition(), 160)) return false;
        var adv = level.getServer().getAdvancements().getAdvancement(WITHERING_HEIGHTS);          // the Wither has been summoned: he is paying attention
        return adv == null || p.getAdvancements().getOrStartProgress(adv).isDone();
    }

    public static Host active(MinecraftServer server, ServerPlayer p) {
        for (Host h : data(server).hosts) if (!h.broken && p.getUUID().equals(h.player)) return h;
        return null;
    }

    /** A host musters: for {@code p} (marching on the village nearest them, or on them), from {@code from} if given (a camp). */
    public static Host muster(ServerLevel level, ServerPlayer p, BlockPos from) {
        Host h = new Host();
        h.player = p == null ? null : p.getUUID();
        h.tier = tier(level.getServer());
        BlockPos base = p == null ? null : WispBases.nearest(level, p.blockPosition(), 160);          // where players keep their things draws it before a village does
        BlockPos village = base != null ? base : p == null ? null : village(level, p.blockPosition(), 160);
        if (village == null && from != null) village = village(level, from, 200);
        h.objective = village;
        h.objectiveName = village == null ? "" : (base != null ? "the base at " : "the village at ") + village.getX() + ", " + village.getZ();
        int extra = p == null ? 0 : (int) level.players().stream().filter(o -> o != p && o.distanceTo(p) < 80).count();
        h.roster.addAll(roster(h.tier, extra));
        h.total = h.roster.size();
        BlockPos aim = village != null ? village : p != null ? p.blockPosition() : from;
        if (from != null) {
            h.x = from.getX();
            h.z = from.getZ();
        } else {
            double a = level.random.nextDouble() * Math.PI * 2;
            h.x = aim.getX() + Math.cos(a) * MUSTER_DIST;
            h.z = aim.getZ() + Math.sin(a) * MUSTER_DIST;
        }
        h.startedAt = level.getGameTime();
        Data d = data(level.getServer());
        d.hosts.add(h);
        d.setDirty();
        if (p != null) p.getPersistentData().putLong("GroidHostNext", level.getGameTime() + 20L * 60 * CineConfig.HOST_COOLDOWN.get());
        // the war horn, from where it musters
        HostSfx.horn(level, h.x, h.z, HEAR + 80);
        for (ServerPlayer near : level.players())                           // everyone who can hear the horn is warned, in red, not only the one it came for
            if (near == p || Math.hypot(near.getX() - h.x, near.getZ() - h.z) <= HEAR + 80)
                com.groid.cinematics.wisp.Wisps.warn(near, com.groid.cinematics.wisp.Wisps.Kind.MUSTER, com.groid.cinematics.wisp.Wisps.compass(near, h.x, h.z));
        return h;
    }

    /** A host musters for the village at {@code village} (a Herald read it an Edict): it marches on it from {@link #MUSTER_DIST} blocks off. */
    public static Host musterAt(ServerLevel level, BlockPos village) {
        Host h = new Host();
        h.tier = tier(level.getServer());
        h.objective = village;
        h.objectiveName = "the village at " + village.getX() + ", " + village.getZ();
        h.roster.addAll(roster(h.tier, 0));
        h.total = h.roster.size();
        double a = level.random.nextDouble() * Math.PI * 2;
        h.x = village.getX() + Math.cos(a) * MUSTER_DIST;
        h.z = village.getZ() + Math.sin(a) * MUSTER_DIST;
        h.startedAt = level.getGameTime();
        Data d = data(level.getServer());
        d.hosts.add(h);
        d.setDirty();
        HostSfx.horn(level, h.x, h.z, HEAR + 80);
        for (ServerPlayer near : level.players())
            if (Math.hypot(near.getX() - h.x, near.getZ() - h.z) <= HEAR + 80 || Math.hypot(near.getX() - village.getX(), near.getZ() - village.getZ()) <= 200)
                com.groid.cinematics.wisp.Wisps.warn(near, com.groid.cinematics.wisp.Wisps.Kind.MUSTER, com.groid.cinematics.wisp.Wisps.compass(near, h.x, h.z));
        return h;
    }

    /** Spawns a host on the field at once, {@code dist} blocks ahead of {@code p} (the test command). */
    public static Host spawnNow(ServerLevel level, ServerPlayer p, double dist, double yawDeg) {
        Host h = muster(level, p, null);
        h.objective = null;
        h.objectiveName = "";
        double a = Math.toRadians(yawDeg);
        h.x = p.getX() + Math.cos(a) * dist;
        h.z = p.getZ() + Math.sin(a) * dist;
        materialize(level, h);
        return h;
    }

    public static Host spawnNow(ServerLevel level, ServerPlayer p, double dist, double yawDeg, int tier) {
        Host h = muster(level, p, null);
        h.tier = tier;
        h.roster.clear();
        h.roster.addAll(roster(tier, 0));
        h.total = h.roster.size();
        h.objective = null;
        double a = Math.toRadians(yawDeg);
        h.x = p.getX() + Math.cos(a) * dist;
        h.z = p.getZ() + Math.sin(a) * dist;
        materialize(level, h);
        return h;
    }

    /** The nearest village meeting point (a bell) within {@code r}, or null. */
    public static BlockPos village(ServerLevel level, BlockPos near, int r) {
        return level.getPoiManager().findClosest(t -> t.is(PoiTypes.MEETING), near, r, PoiManager.Occupancy.ANY).orElse(null);
    }

    static String compass(double fx, double fz, double tx, double tz) {
        double a = Math.toDegrees(Math.atan2(tz - fz, tx - fx));          // 0 = east, 90 = south
        String[] dirs = {"east", "south-east", "south", "south-west", "west", "north-west", "north", "north-east"};
        return dirs[(int) Math.floorMod(Math.round(a / 45.0), 8)];
    }

    private static BlockPos ground(ServerLevel level, double x, double z) {
        return level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BlockPos.containing(x, 0, z));
    }

    private static Vec3 goal(ServerLevel level, Host h) {
        if (h.objective != null) return Vec3.atCenterOf(h.objective);
        ServerPlayer p = h.player == null ? null : level.getServer().getPlayerList().getPlayer(h.player);
        return p == null || p.level() != level ? null : p.position();
    }

    // ------------------------------------------------------------------ the column (unwatched)

    private static void column(ServerLevel level, Data d, Host h, long now) {
        Vec3 g = goal(level, h);
        if (g == null) {                                  // its player has gone: it disperses
            h.broken = true;
            return;
        }
        double dx = g.x - h.x, dz = g.z - h.z, dist = Math.hypot(dx, dz);
        if (dist > 6) {
            h.x += dx / dist * Math.min(MARCH, dist);
            h.z += dz / dist * Math.min(MARCH, dist);
            d.setDirty();
        } else if (h.objective != null && h.arrivedAt < 0) {
            h.arrivedAt = now;
            d.setDirty();
        }
        // heard: drums from where it is
        if (now >= h.nextHeard) {
            h.nextHeard = now + 20 * 14;
            for (ServerPlayer o : level.players()) {
                double od = Math.hypot(o.getX() - h.x, o.getZ() - h.z);
                if (od > HEAR || od < MATERIALIZE) continue;
                HostSfx.drumsFrom(level, o, h.x, h.z, 4F);
            }
        }
        // a village taken with no one there: after a siege it plants (when someone comes, it is there, besieging)
        if (h.objective != null && h.arrivedAt >= 0 && now - h.arrivedAt > 20 * 60 * 10 && level.isLoaded(h.objective)) {
            if (WispBases.near(level, h.objective)) { h.broken = true; return; }        // a base is not planted on: it gives up
            BlockPos at = ground(level, h.objective.getX() + 24, h.objective.getZ() + 8);
            Mob s = Units.unit(level, "standard", at, h.id);
            if (s != null) {
                s.getPersistentData().putString("GroidCamp", s.getUUID().toString());     // a camp's, before it joins (Abilities#joined)
                level.addFreshEntity(s);
                Camps.plantNow(level, s);
                h.broken = true;
            }
            return;
        }
        // someone near: it stands up out of the ground
        for (ServerPlayer o : level.players()) {
            if (o.isSpectator() || Math.hypot(o.getX() - h.x, o.getZ() - h.z) > MATERIALIZE) continue;
            if (!level.hasChunkAt(BlockPos.containing(h.x, 64, h.z))) continue;
            if (Land.find(level, h.x, h.z, 48) == null) continue;      // over the sea: it marches on until there is land to stand on
            materialize(level, h);
            return;
        }
    }

    private static final String SLOT_BACK = "GroidSlotBack", SLOT_OFF = "GroidSlotOff";

    private static String rankOf(String kind) {
        return switch (kind) {
            case "mutant", "mknight", "ossuary", "charred", "revenant", "bearer" -> "heavy";
            case "binder", "clerk" -> "rear";
            default -> kind;
        };
    }

    /**
     * Where the {@code k}th unit of its rank stands, as {back, side} from the Standard-Bearer (back is how far behind him; negative is ahead).
     * An army, not a crowd: a loose screen of Soul Zombies far ahead, then the Legionaries in wide ranks, the heavies about the Standard, the
     * Drummers among them, the Archers in ranks well back, the Binders and Clerks behind them, the Cavalry out on both wings. Each rank starts
     * where the one before it ends (whatever the host's size). Slots are kept by the unit and held on the march.
     */
    private static double[] slot(ServerLevel level, String kind, int k, java.util.Map<String, Integer> n) {
        var r = level.random;
        double side = ((k + 1) / 2) * (k % 2 == 1 ? 1 : -1);          // 0, +1, -1, +2, -2 ...: ranks fill from the middle out
        int legionRows = (n.getOrDefault("legionary", 0) + 14) / 15, heavyRows = (n.getOrDefault("heavy", 0) + 6) / 7, archerRows = (n.getOrDefault("archer", 0) + 11) / 12;
        double heavyAt = -4 + legionRows * 3.4 + 3, archerAt = heavyAt + heavyRows * 4.5 + 6, rearAt = archerAt + archerRows * 3.4 + 5;
        return switch (rankOf(kind)) {
            case "zombie" -> new double[]{-14 - (k / 20) * 3.6 - r.nextDouble() * 2, (((k % 20) + 1) / 2) * (k % 2 == 1 ? 1 : -1) * 3.6 + (r.nextDouble() - 0.5) * 2};
            case "legionary" -> new double[]{-4 + (k / 15) * 3.4, ((k % 15 + 1) / 2) * (k % 2 == 1 ? 1 : -1) * 3.4};
            case "standard" -> new double[]{0, 0};
            case "heavy" -> new double[]{heavyAt + (k / 7) * 4.5, ((k % 7 + 1) / 2) * (k % 2 == 1 ? 1 : -1) * 5.5};
            case "drummer" -> new double[]{heavyAt + 1 + (k / 4) * 4, ((k % 4) - 1.5) * 9};         // spread through the host, so each beats for those round it
            case "archer" -> new double[]{archerAt + (k / 12) * 3.4, ((k % 12 + 1) / 2) * (k % 2 == 1 ? 1 : -1) * 3.6};
            case "rear" -> new double[]{rearAt + (k / 5) * 3.5, ((k % 5 + 1) / 2) * (k % 2 == 1 ? 1 : -1) * 5};
            case "cav" -> new double[]{2 + (k / 2) * 5, (k % 2 == 0 ? 1 : -1) * (34 + (k / 2) * 2)};
            default -> new double[]{10, side * 4};
        };
    }

    /** The point in the world where this unit keeps its place while the host walks, or null if it has none (it follows the leader). */
    private static Vec3 place(ServerLevel level, Host h, Mob m, Mob lead) {
        var t = m.getPersistentData();
        if (!t.contains(SLOT_BACK) || h.heading == null) return null;
        Vec3 f = h.heading, side = new Vec3(-f.z, 0, f.x);
        double back = t.getDouble(SLOT_BACK), off = t.getDouble(SLOT_OFF);
        double sx = lead.getX() + side.x * off - f.x * back, sz = lead.getZ() + side.z * off - f.z * back;
        BlockPos g = Land.at(level, sx, sz);
        if (g == null) return null;                                // water or nothing there: it follows the leader instead
        return new Vec3(g.getX() + 0.5, g.getY(), g.getZ() + 0.5);
    }

    /** The column stands up: its units rise out of the ground in formation, the Standard-Bearer at the heart, facing its goal. */
    public static void materialize(ServerLevel level, Host h) {
        Vec3 g = goal(level, h);
        Vec3 face = g == null ? new Vec3(1, 0, 0) : new Vec3(g.x - h.x, 0, g.z - h.z);
        face = face.lengthSqr() < 1 ? new Vec3(1, 0, 0) : face.normalize();
        Vec3 side = new Vec3(-face.z, 0, face.x);
        h.units.clear();
        h.standard = null;
        h.materialized = true;                  // before its units join the world (Abilities#joined keeps only a live host's)
        h.heading = face;
        java.util.Map<String, Integer> filled = new java.util.HashMap<>(), counts = new java.util.HashMap<>();
        List<String> order = new ArrayList<>(h.roster.isEmpty() ? roster(h.tier, 0) : h.roster);
        if (h.total == 0) h.total = order.size();
        for (String kind : order) counts.merge(rankOf(kind), 1, Integer::sum);
        BlockPos centre = Land.find(level, h.x, h.z, 48);
        if (centre == null) centre = ground(level, h.x, h.z);
        for (String kind : order) {
            int k = filled.merge(rankOf(kind), 1, Integer::sum) - 1;
            double[] slot = slot(level, kind, k, counts);
            double back = slot[0], off = slot[1];
            // always on dry open ground: the nearest land to its slot, else beside the Standard (never in water, never under the earth)
            BlockPos at = Land.find(level, h.x + side.x * off - face.x * back, h.z + side.z * off - face.z * back, 12);
            if (at == null) at = Land.find(level, centre.getX() + (level.random.nextDouble() - 0.5) * 10, centre.getZ() + (level.random.nextDouble() - 0.5) * 10, 24);
            if (at == null) at = centre;
            Mob m = Units.unit(level, kind, at, h.id);
            if (m == null) continue;
            harden(m, h.tier);
            m.getPersistentData().putDouble(SLOT_BACK, back);
            m.getPersistentData().putDouble(SLOT_OFF, off);
            m.setYRot((float) Math.toDegrees(Math.atan2(-face.x, face.z)));
            m.yBodyRot = m.getYRot();
            level.addFreshEntity(m);
            h.units.add(m.getUUID());
            if (kind.equals("standard")) h.standard = m.getUUID();
        }
        h.roster.clear();
        h.materialized = true;
        h.farSince = -1;
        h.bar = new ServerBossEvent(Component.literal("Helvar's Army").withStyle(ChatFormatting.AQUA), BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.NOTCHED_10);
        h.bar.setDarkenScreen(false);
        HostSfx.horn(level, h.x, h.z, HEAR + 80);
        if (h.standard != null && level.getEntity(h.standard) instanceof HostEntities.Acts a) a.act("horn");
        if (level.getNearestPlayer(h.x, level.getSeaLevel(), h.z, 160, false) instanceof net.minecraft.server.level.ServerPlayer near)
            com.groid.cinematics.wisp.Wisps.warn(near, com.groid.cinematics.wisp.Wisps.Kind.HOST);
    }

    // ------------------------------------------------------------------ the field (watched)

    private static List<Mob> alive(ServerLevel level, Host h) {
        List<Mob> out = new ArrayList<>();
        for (UUID id : h.units) if (level.getEntity(id) instanceof Mob m && m.isAlive()) out.add(m);
        return out;
    }

    private static void field(ServerLevel level, Data d, Host h, long now) {
        if (level.getServer().getTickCount() % 10 != 0) return;
        List<Mob> alive = alive(level, h);
        h.killed = 1F - alive.size() / (float) Math.max(1, h.total);
        Mob standard = h.standard == null ? null : level.getEntity(h.standard) instanceof Mob s && s.isAlive() ? s : null;
        if (h.bar != null) {
            h.bar.setName(Component.literal(h.brokenAt >= 0 ? "Helvar's Army (broken)" : h.objectiveName.isEmpty() ? "Helvar's Army" : "Helvar's Army, marching on " + h.objectiveName)
                    .withStyle(ChatFormatting.AQUA));
            h.bar.setProgress(Math.max(0F, Math.min(1F, alive.size() / (float) Math.max(1, h.total))));
            for (ServerPlayer o : level.players()) {
                boolean near = false;
                for (Mob m : alive) if (m.distanceToSqr(o) < 130 * 130) { near = true; break; }
                if (near) h.bar.addPlayer(o); else h.bar.removePlayer(o);
            }
        }
        if (h.brokenAt >= 0) {                         // the Standard-Bearer fell: the rest go, soul by soul
            for (Mob m : alive) if (level.random.nextFloat() < 0.35F) puff(level, m);
            if (alive.isEmpty() || now - h.brokenAt > 20 * 8) {
                alive.forEach(m -> puff(level, m));
                end(h);
            }
            return;
        }
        if (alive.isEmpty()) {
            end(h);
            return;
        }
        Mob lead = standard != null ? standard : alive.get(0);
        h.x = lead.getX();
        h.z = lead.getZ();
        d.setDirty();
        frostWalk(level, alive);
        // nobody near any more: it sinks back into the column
        boolean watched = false;
        for (ServerPlayer o : level.players()) {
            if (o.isSpectator()) continue;
            for (Mob m : alive) if (m.distanceToSqr(o) < LEAVE * LEAVE) { watched = true; break; }
            if (watched) break;
        }
        if (!watched) {
            if (h.farSince < 0) h.farSince = now;
            if (now - h.farSince > 20 * 30) {
                sink(level, h, alive);
                return;
            }
        } else h.farSince = -1;
        // the line holds its formation while the player is still far: it marches on them in ranks and only breaks into the charge when the
        // front is close (or it is struck), all together. Until then no unit takes a target (Aggro.target vetoes the mods' own goals too).
        ServerPlayer near = null;
        double nearD = 1e9;
        boolean struck = false;
        for (Mob m : alive) {
            if (m instanceof HostEntities.Ephemeral) continue;
            ServerPlayer p = Aggro.nearestPlayer(level, m, Aggro.HOST_REACH);
            if (p != null && m.distanceTo(p) < nearD) { near = p; nearD = m.distanceTo(p); }
            if (m.getLastHurtByMob() instanceof net.minecraft.world.entity.player.Player && m.tickCount - m.getLastHurtByMobTimestamp() < 100) struck = true;
        }
        if (near == null) h.charged = false;
        else if (!h.charged && (nearD < CHARGE || struck)) h.charged = true;
        boolean hold = near != null && !h.charged;
        // no unit of his ignores a player: it goes for the nearest one within reach, seen or not, and one that has found someone calls the host
        boolean engaged = false;
        ServerPlayer prey = null;
        for (Mob m : alive) {
            if (m instanceof HostEntities.Ephemeral) continue;
            if (hold) {
                m.getPersistentData().putLong(Aggro.HOLD, now);
                if (m.getTarget() instanceof net.minecraft.world.entity.player.Player) m.setTarget(null);
                continue;
            }
            if (m.getTarget() != null && m.getTarget().isAlive() && !(m.getTarget() instanceof net.minecraft.world.entity.player.Player pl && (pl.isCreative() || pl.isSpectator()))) {
                engaged = true;
                if (prey == null && m.getTarget() instanceof ServerPlayer sp) prey = sp;
                continue;
            }
            ServerPlayer p = Aggro.nearestPlayer(level, m, Aggro.HOST_REACH);
            if (p != null) {
                m.setTarget(p);
                if (prey == null) prey = p;
                engaged = true;
            }
        }
        if (prey != null && level.getServer().getTickCount() % 40 == 0) for (Mob m : alive)            // the whole host turns on whoever the first found
            if (!(m instanceof HostEntities.Ephemeral) && m != standard && (m.getTarget() == null || !m.getTarget().isAlive()) && m.distanceTo(prey) < Aggro.HOST_REACH * 1.6) m.setTarget(prey);
        boolean atVillage = h.objective != null && g0v(level, h) != null && lead.distanceToSqr(g0v(level, h)) < 30 * 30;
        if (engaged || atVillage) {                                  // taking ground: the sky darkens and the souls rise round it
            if (h.capSince < 0) h.capSince = now;
            atmosphere(level, h, lead, now);
        } else h.capSince = -1;
        if (engaged && h.engagedAt < 0) {
            h.engagedAt = now;
            if (standard instanceof HostEntities.Acts a) a.act("horn");
        }
        if (engaged && now - h.lastHorn > 20 * 30) {                 // the horn sounds again and again through the fight
            h.lastHorn = now;
            if (standard instanceof HostEntities.Acts a) a.act("horn");
            HostSfx.horn(level, lead.getX(), lead.getZ(), HEAR);
        }
        if (engaged) reinforce(level, h, standard, alive, now, prey);
        Vec3 g0 = goal(level, h);
        Vec3 g = hold ? near.position() : g0;                        // marching on the player in ranks, or on its village
        Vec3 face = g == null ? Vec3.ZERO : new Vec3(g.x - lead.getX(), 0, g.z - lead.getZ());
        if (face.length() > 8) h.heading = face.normalize();
        // the march: the Standard-Bearer leads toward the goal in waypoints; every other unit keeps its own place in the formation round him
        for (Mob m : alive) {
            if (!(m instanceof HostEntities.Ephemeral)) {                // an army approaches: walking pace until the fight is near
                var tg = m.getTarget();
                Units.pace(m, tg != null && tg.isAlive() ? m.distanceTo(tg) : hold ? nearD : 0);
            }
            if (m.getTarget() != null && m.getTarget().isAlive()) continue;
            if (m == lead) {
                if (!engaged && g != null && face.length() > 8) {
                    Vec3 step = face.normalize().scale(Math.min(14, face.length()));
                    BlockPos w = ground(level, lead.getX() + step.x, lead.getZ() + step.z);
                    m.getNavigation().moveTo(w.getX() + 0.5, w.getY(), w.getZ() + 0.5, 0.75);
                }
                continue;
            }
            if ((now / 10 + m.getId()) % 4 != 0) continue;           // each re-plans every two seconds, not all at once
            Vec3 spot = place(level, h, m, lead);
            if (spot == null) {
                double dl = m.distanceTo(lead);
                if (dl > 7) m.getNavigation().moveTo(lead, dl > 20 ? 1.1 : 0.85);
                continue;
            }
            double dd = m.position().distanceTo(spot);
            if (dd > 2.2) m.getNavigation().moveTo(spot.x, spot.y, spot.z, dd > 30 ? 1.25 : dd > 10 ? 1.0 : 0.72);
            else if (h.heading != null) {                              // in place: face the way it marches
                m.getNavigation().stop();
                float yaw = (float) Math.toDegrees(Math.atan2(-h.heading.x, h.heading.z));
                m.setYRot(yaw);
                m.yBodyRot = yaw;
                m.setYHeadRot(yaw);
            }
        }
        // at its village with no one to stop it: it sacks it a while, then plants the standard there
        if (h.objective != null && g0 != null && lead.distanceToSqr(g0) < 30 * 30) {
            if (h.arrivedAt < 0) h.arrivedAt = now;
            // unopposed it takes the village in SIEGE; fought over, it still holds it once it has stood PLANT_AFTER in the fight
            boolean taken = !engaged ? now - h.arrivedAt > SIEGE : h.engagedAt >= 0 && now - Math.max(h.engagedAt, h.arrivedAt) >= PLANT_AFTER;
            if (h.bar != null && !engaged) h.bar.setName(Component.literal("Helvar's Army, taking " + h.objectiveName + " (" + Math.min(99, (int) ((now - h.arrivedAt) * 100 / SIEGE)) + "%)")
                    .withStyle(ChatFormatting.AQUA));
            if (taken && standard != null && !standard.isPassenger()) plant(level, h, standard, alive);
            return;
        }
        // the Standard-Bearer plants the banner where he stands: if they have fought four minutes and he lives, or they have run
        ServerPlayer target = h.player == null ? null : level.getServer().getPlayerList().getPlayer(h.player);
        double sd = standard == null || target == null ? 0 : standard.distanceTo(target);
        if (sd > 170) { if (h.farSince < 0) h.farSince = now; }
        boolean held = h.engagedAt >= 0 && now - h.engagedAt >= PLANT_AFTER;
        boolean fled = target != null && sd > 170 && h.farSince >= 0 && now - h.farSince >= FLEE_PLANT;
        if (standard != null && (held || fled) && !standard.isPassenger()) plant(level, h, standard, alive);
    }

    private static Vec3 g0v(ServerLevel level, Host h) {
        return h.objective == null ? null : Vec3.atCenterOf(h.objective);
    }

    /** Frost Walker for the whole host: the water in reach of every walker freezes under it, so the column crosses a river and a shore does not drown it. */
    private static void frostWalk(ServerLevel level, List<Mob> alive) {
        BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos();
        for (Mob m : alive) {
            if (m.isNoGravity() || m instanceof net.minecraft.world.entity.FlyingMob || m.isPassenger()) continue;
            BlockPos f = m.blockPosition();
            boolean wet = m.isInWater();
            if (!wet && !m.onGround() && m.getDeltaMovement().y > -0.1) continue;
            int y = wet ? f.getY() : f.getY() - 1;
            for (int dx = -3; dx <= 3; dx++)
                for (int dz = -3; dz <= 3; dz++) {
                    if (dx * dx + dz * dz > 11) continue;
                    q.set(f.getX() + dx, y, f.getZ() + dz);
                    if (wet && m.getBoundingBox().intersects(new net.minecraft.world.phys.AABB(q))) continue;       // never ice round its own legs
                    var st = level.getBlockState(q);
                    if (st.getBlock() != net.minecraft.world.level.block.Blocks.WATER || st.getValue(net.minecraft.world.level.block.LiquidBlock.LEVEL) != 0) continue;
                    if (!level.getBlockState(q.above()).isAir() || !level.getFluidState(q).isSource()) continue;
                    level.setBlockAndUpdate(q, net.minecraft.world.level.block.Blocks.FROSTED_ICE.defaultBlockState());
                    level.scheduleTick(q, net.minecraft.world.level.block.Blocks.FROSTED_ICE, Mth.nextInt(level.random, 60, 120));
                }
        }
    }

    /** Where the host is taking ground: souls rise everywhere in it, ash on the wind, for every player in its dark (the sky itself is the client's: {@link Warp#sky}). */
    private static void atmosphere(ServerLevel level, Host h, Mob lead, long now) {
        double r = captureRadius(h, now);
        for (ServerPlayer p : level.players()) {
            double dx = p.getX() - lead.getX(), dz = p.getZ() - lead.getZ();
            if (dx * dx + dz * dz > (r + 40) * (r + 40)) continue;
            level.sendParticles(p, ParticleTypes.SOUL, false, p.getX(), p.getY() + 1, p.getZ(), 24, 14, 5, 14, 0.04);
            level.sendParticles(p, ParticleTypes.SOUL_FIRE_FLAME, false, p.getX(), p.getY() + 0.3, p.getZ(), 5, 12, 1.5, 12, 0.01);
            level.sendParticles(p, ParticleTypes.WHITE_ASH, false, p.getX(), p.getY() + 3, p.getZ(), 16, 12, 5, 12, 0.02);
        }
        level.sendParticles(ParticleTypes.SOUL, lead.getX(), lead.getY() + 1, lead.getZ(), 30, r * 0.35, 4, r * 0.35, 0.05);
        if (now % 200 == 0) level.playSound(null, lead.blockPosition(), SoundEvents.AMBIENT_SOUL_SAND_VALLEY_MOOD.get(), SoundSource.AMBIENT, 2F, 0.8F);
    }

    /** How wide the dark is: it spreads from the Standard-Bearer at a block a second while the host takes ground, to 64 blocks. */
    static double captureRadius(Host h, long now) {
        return h.capSince < 0 ? 0 : Math.min(64, 18 + (now - h.capSince) / 20.0);
    }

    /** The ground every host on the field is taking right now, as {x, z, radius}, for {@link Warp#sky}. */
    static List<double[]> grounds(ServerLevel level, long now) {
        List<double[]> out = new ArrayList<>();
        for (Host h : data(level.getServer()).hosts)
            if (!h.broken && h.materialized && h.capSince >= 0 && h.brokenAt < 0) out.add(new double[]{h.x, h.z, captureRadius(h, now)});
        return out;
    }

    /** What a reinforcing wave of this tier is made of, in turn: the rank and file first, then the heavies as the host gets greater. */
    private static String waveKind(int tier, int i) {
        String[] kinds = switch (Math.max(1, Math.min(4, tier))) {
            case 1 -> new String[]{"legionary", "zombie", "legionary", "archer"};
            case 2 -> new String[]{"legionary", "zombie", "archer", "legionary", "charred", "zombie"};
            case 3 -> new String[]{"legionary", "charred", "archer", "zombie", "revenant", "legionary", "binder", "zombie"};
            default -> new String[]{"legionary", "charred", "revenant", "archer", "mutant", "legionary", "binder", "revenant", "zombie", "mknight"};
        };
        return kinds[i % kinds.length];
    }

    /** Raises {@code n} of this tier's units out of the ground round {@code around}, in the host's service. */
    private static void raiseWave(ServerLevel level, Host h, Mob around, int n, double min, double span, boolean heavy) {
        for (int i = 0; i < n; i++) {
            if (Math.round(h.total * (1F - h.killed)) + i > MAX_UNITS) break;       // a hard ceiling on bodies at once (server load)
            double a = level.random.nextDouble() * Math.PI * 2, r = min + level.random.nextDouble() * span;
            BlockPos at = Land.find(level, around.getX() + Math.cos(a) * r, around.getZ() + Math.sin(a) * r, 12);
            if (at == null) continue;
            Mob m = Units.unit(level, heavy ? (i % 2 == 0 ? "charred" : "legionary") : waveKind(h.tier, i), at, h.id);
            if (m == null) continue;
            harden(m, h.tier);
            m.getPersistentData().putDouble(SLOT_BACK, 4 + level.random.nextDouble() * 10);
            m.getPersistentData().putDouble(SLOT_OFF, (level.random.nextDouble() - 0.5) * 30);
            level.addFreshEntity(m);
            h.units.add(m.getUUID());
            h.total++;
            ServerPlayer tgt = Aggro.nearestPlayer(level, m, Aggro.HOST_REACH * 2);
            if (tgt != null) m.setTarget(tgt);
        }
    }

    /**
     * While it fights, the host does not run out: the Standard-Bearer calls more up out of the ground behind the line, in waves (every 20 s,
     * 8 + 5 per tier at a time, the heavier kinds in the later tiers). Below half his life the Standard is <b>enraged</b> (the whole host
     * quickens and hits harder, and his guard rises). And he reads names from the ledger ({@link Ledger#call}): a player he has entered, to
     * their face.
     */
    private static void reinforce(ServerLevel level, Host h, Mob standard, List<Mob> alive, long now, ServerPlayer prey) {
        if (standard == null) return;
        if (!h.wrath && standard.getHealth() < standard.getMaxHealth() * 0.5F) {
            h.wrath = true;
            int amp = h.tier >= 3 ? 1 : 0;
            for (Mob m : alive) {
                if (m instanceof HostEntities.Ephemeral) continue;
                m.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 20 * 60, amp));
                m.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 20 * 60, amp));
            }
            raiseWave(level, h, standard, 4 + 2 * h.tier, 3, 4, true);
            HostSfx.boom(level, standard.position(), 12F, 0.5F);
            if (standard instanceof HostEntities.Acts a) a.act("horn");
        }
        // the reading: after he has been fighting a while, and again every so often, one name at a time
        if (prey != null && now - h.lastRead > 20 * 40 && now - h.engagedAt > 20 * 25 && Ledger.cloneCount(level, standard) < 1 + h.tier / 2) {
            h.lastRead = now;
            if (Ledger.call(level, standard, prey, h.tier >= 3) && standard instanceof HostEntities.Acts a) a.act("horn");
        }
        if (h.waves >= 5 + h.tier * 3 || now - h.lastWave < 20 * 20 || alive.size() > h.total * 0.9) return;
        h.lastWave = now;
        h.waves++;
        raiseWave(level, h, standard, 8 + h.tier * 5, 5, 4, false);
        HostSfx.boom(level, standard.position(), 8F, 0.7F);
        if (standard instanceof HostEntities.Acts a) a.act("horn");
    }

    private static void plant(ServerLevel level, Host h, Mob standard, List<Mob> alive) {
        // never at anyone's base either: it withdraws as it does from a bed
        if (WispBases.near(level, standard.blockPosition())) {
            Vec3 away = standard.position().subtract(Vec3.atCenterOf(WispBases.nearest(level, standard.blockPosition(), WispBases.RADIUS))).multiply(1, 0, 1);
            away = (away.lengthSqr() < 1 ? new Vec3(1, 0, 0) : away.normalize()).scale(110);
            h.objective = BlockPos.containing(standard.getX() + away.x, standard.getY(), standard.getZ() + away.z);
            h.objectiveName = "a camp of its own";
            h.arrivedAt = -1;
            sink(level, h, alive);
            return;
        }
        // never at anyone's door: within 48 of a player's respawn point the host withdraws instead (back into the column, away)
        for (ServerPlayer o : level.players()) {
            BlockPos home = o.getRespawnPosition();
            if (home != null && o.getRespawnDimension() == Level.OVERWORLD && home.distSqr(standard.blockPosition()) < 48 * 48) {
                Vec3 away = standard.position().subtract(Vec3.atCenterOf(home)).multiply(1, 0, 1).normalize().scale(90);
                h.objective = BlockPos.containing(standard.getX() + away.x, standard.getY(), standard.getZ() + away.z);
                h.objectiveName = "a camp of its own";
                sink(level, h, alive);
                return;
            }
        }
        if (!Camps.canPlant(level, standard.blockPosition())) {
            sink(level, h, alive);
            h.broken = true;
            return;
        }
        for (Mob m : alive) if (m != standard) m.getPersistentData().putString("GroidCamp", standard.getUUID().toString());
        if (standard instanceof HostEntities.Acts) {
            standard.getPersistentData().putString("GroidCamp", standard.getUUID().toString());
            ((HostEntities.Acts) standard).act("plant");
            Camps.plantSoon(level, standard);
        } else Camps.plantNow(level, standard);
        end(h);
    }

    /** It sinks back into the column: its units go down into the ground and their kinds are kept. */
    private static void sink(ServerLevel level, Host h, List<Mob> alive) {
        h.roster.clear();
        for (Mob m : alive) {
            h.roster.add(m.getPersistentData().getString(Units.KIND));
            level.sendParticles(ParticleTypes.SOUL, m.getX(), m.getY() + 0.5, m.getZ(), 6, 0.3, 0.3, 0.3, 0.03);
            m.discard();
        }
        h.units.clear();
        h.materialized = false;
        if (h.bar != null) h.bar.removeAllPlayers();
        h.bar = null;
    }

    private static void end(Host h) {
        h.broken = true;
        if (h.bar != null) h.bar.removeAllPlayers();
    }

    private static void puff(ServerLevel level, Mob m) {
        level.sendParticles(ParticleTypes.SOUL, m.getX(), m.getY() + m.getBbHeight() * 0.6, m.getZ(), 16, 0.3, 0.5, 0.3, 0.08);
        level.playSound(null, m.blockPosition(), SoundEvents.SOUL_ESCAPE, SoundSource.HOSTILE, 1.0F, 0.8F);
        m.discard();
    }

    /** The Standard-Bearer of a host still on the march has fallen: the host breaks. */
    public static void broke(ServerLevel level, UUID hostId) {
        for (Host h : data(level.getServer()).hosts)
            if (h.id.equals(hostId) && !h.leaderFell) {
                h.leaderFell = true;
                if (CineConfig.ARMY_ROUT.get()) h.brokenAt = level.getGameTime();               // the rest go, soul by soul ({@link #field})
                attend(level.getServer(), 1);
                for (ServerPlayer o : level.players())
                    if (Math.hypot(o.getX() - h.x, o.getZ() - h.z) < 160) Camps.title(o, "THE ARMY'S BANNER HAS FALLEN", CineConfig.ARMY_ROUT.get() ? "The host dissolves" : "Finish what is left");
            }
    }

    /** The Standard-Bearer of this host cannot fall until a quarter of the army has. */
    public static boolean shielded(MinecraftServer server, String hostId) {
        for (Host h : data(server).hosts)
            if (h.id.toString().equals(hostId)) return !h.broken && h.materialized && !h.leaderFell && h.killed < 0.25F;
        return false;
    }

    /** Is this host still on the march (its units are kept), or gone (its units are cleaned away)? */
    public static boolean isHost(MinecraftServer server, String id) {
        for (Host h : data(server).hosts) if (!h.broken && h.materialized && h.id.toString().equals(id)) return true;
        return false;
    }

    /** Units the host knows by id (so a unit that joins is counted). */
    public static void enlist(MinecraftServer server, String hostId, Entity e) {
        for (Host h : data(server).hosts) if (h.id.toString().equals(hostId) && !h.units.contains(e.getUUID())) {
            h.units.add(e.getUUID());
            h.total++;
        }
    }
}
