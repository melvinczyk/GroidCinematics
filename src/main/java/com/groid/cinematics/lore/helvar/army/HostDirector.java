package com.groid.cinematics.lore.helvar.army;

import com.groid.cinematics.CineConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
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
 * Helvar's host: an army that is in the world whether or not anyone is watching it.
 * <ul>
 * <li><b>Mustering.</b> A player who has called the Wither (he is paying attention), on the Overworld's surface, is now and then made the
 * reason for a host: it musters some 220 blocks off and marches on its <b>objective</b>, the nearest village to that player if there is
 * one ("the drums will be beaten at dusk and the column will walk until it finds a village", his Edict), else the player. A camp of his
 * can also send one out ({@link Camps}).</li>
 * <li><b>The march.</b> Unwatched, the host is a column on the map that moves (saved, so it marches on across restarts). Everyone
 * within {@link #HEAR} blocks hears its drums from where it is ("Drums to the north-east"). When a player comes within
 * {@link #MATERIALIZE} blocks it stands up out of the ground there, in formation, and marches for real; when they leave, it sinks back
 * into the column and goes on.</li>
 * <li><b>The fight.</b> Its Standard-Bearer decides it. Kill him and the host breaks (its souls go, he pays out). Let him live four
 * minutes of fighting, or run, and he plants the standard: a camp ({@link Camps}). At a village no one defends it plants there.</li>
 * <li><b>Attention.</b> Every host broken and camp fallen draws more of his attention ({@link #attention}): the next host is larger and
 * brings worse things (tier 1 to 4: Legionaries, Archers, a Binder; then the Drummer, Cavalry and a Clerk; then the Mutant Soul Zombie
 * and a Charred Knight; then the Knight and Revenant together, more of everything).</li>
 * </ul>
 */
public final class HostDirector {
    public static final int HEAR = 320, MATERIALIZE = 96, LEAVE = 140, MUSTER_DIST = 220, PLANT_AFTER = 20 * 60 * 4, FLEE_PLANT = 20 * 150,
            COOLDOWN = 20 * 60 * 60, SIEGE = 20 * 90;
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
        public long lastWave;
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

    /** What a host of this tier marches with (front to back), {@code extra} more players than one. */
    public static List<String> roster(int tier, int extra) {
        List<String> r = new ArrayList<>();
        int legion = 14 + (tier >= 2 ? 4 : 0) + (tier >= 4 ? 4 : 0) + extra * 4, archers = 7 + (tier >= 2 ? 3 : 0) + extra * 2, zombies = 10 + (tier >= 3 ? 6 : 0) + extra * 2;
        for (int i = 0; i < legion; i++) r.add("legionary");
        for (int i = 0; i < zombies; i++) r.add("zombie");
        r.add("standard");
        if (tier >= 2) r.add("charred");
        if (tier >= 3) {
            r.add("mutant");
            r.add("charred");
            r.add("revenant");
        }
        if (tier >= 4) {
            r.add("mknight");
            r.add("ossuary");
            r.add("revenant");
            r.add("bearer");
            r.add("bearer");
            r.add("bearer");
        }
        if (tier >= 2) r.add("drummer");
        for (int i = 0; i < archers; i++) r.add("archer");
        r.add("binder");
        if (tier >= 2) r.add("binder");
        if (tier >= 2) r.add("clerk");
        if (tier >= 4) r.add("clerk");
        int cav = tier >= 4 ? 4 : tier >= 2 ? 2 : 0;
        for (int i = 0; i < cav; i++) r.add("cav");
        return r;
    }

    /** What a unit of this host has over its kind: the army is not what one player can cut down in a minute. */
    static void harden(Mob m, int tier) {
        if (tier <= 1) return;
        Units.scale(m, net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH, 0.25 * (tier - 1));
        Units.scale(m, net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE, 0.15 * (tier - 1));
        m.setHealth(m.getMaxHealth());
    }

    // ------------------------------------------------------------------ ticking

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END || !CineConfig.ENABLED.get()) return;
        MinecraftServer server = e.getServer();
        ServerLevel level = server.overworld();
        long now = level.getGameTime();
        boolean second = server.getTickCount() % 20 == 0;
        if (second) {
            Camps.tick(level);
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
        BlockPos village = p == null ? null : village(level, p.blockPosition(), 160);
        if (village == null && from != null) village = village(level, from, 200);
        h.objective = village;
        h.objectiveName = village == null ? "" : "the village at " + village.getX() + ", " + village.getZ();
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
        if (p != null) p.getPersistentData().putLong("GroidHostNext", level.getGameTime() + COOLDOWN);
        // the horn, from where it musters
        for (ServerPlayer o : level.players()) {
            double dist = Math.hypot(o.getX() - h.x, o.getZ() - h.z);
            if (dist > HEAR + 80) continue;
            Vec3 dir = new Vec3(h.x - o.getX(), 0, h.z - o.getZ()).normalize().scale(Math.min(dist, 60));
            o.connection.send(new net.minecraft.network.protocol.game.ClientboundSoundPacket(SoundEvents.RAID_HORN, SoundSource.HOSTILE,
                    o.getX() + dir.x, o.getY(), o.getZ() + dir.z, 9F, 0.6F, level.random.nextLong()));
        }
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
        if (h.objective != null && h.arrivedAt >= 0 && now - h.arrivedAt > 20 * 60 * 40 && level.isLoaded(h.objective)) {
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
            materialize(level, h);
            return;
        }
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
        int per = 9;
        int[] rowCount = new int[64];
        List<String> order = new ArrayList<>(h.roster.isEmpty() ? roster(h.tier, 0) : h.roster);
        if (h.total == 0) h.total = order.size();
        for (String kind : order) {
            int row = switch (kind) {
                case "legionary" -> 0;
                case "zombie" -> -1;
                case "standard", "mutant", "mknight", "ossuary", "charred", "revenant", "bearer" -> 1;
                case "drummer" -> 2;
                case "archer", "binder", "clerk" -> 3;
                case "cav" -> 1;
                default -> 2;
            };
            int slot = rowCount[row + 1]++;
            int col = (slot % per) - per / 2;
            double back = row * 3.6 + (slot / per) * 2.4;
            double off = col * 2.8 + (kind.equals("cav") ? (slot % 2 == 0 ? 12 : -12) : 0) + (level.random.nextDouble() - 0.5);
            BlockPos at = ground(level, h.x + side.x * off - face.x * back, h.z + side.z * off - face.z * back);
            if (!level.hasChunkAt(at) || !level.getBlockState(at.below()).getFluidState().isEmpty()) at = ground(level, h.x, h.z);
            Mob m = Units.unit(level, kind, at, h.id);
            if (m == null) continue;
            harden(m, h.tier);
            m.setYRot((float) Math.toDegrees(Math.atan2(-face.x, face.z)));
            m.yBodyRot = m.getYRot();
            level.addFreshEntity(m);
            h.units.add(m.getUUID());
            if (kind.equals("standard")) h.standard = m.getUUID();
        }
        h.roster.clear();
        h.materialized = true;
        h.farSince = -1;
        h.bar = new ServerBossEvent(Component.literal("Helvar's Host").withStyle(ChatFormatting.AQUA), BossEvent.BossBarColor.BLUE, BossEvent.BossBarOverlay.NOTCHED_10);
        h.bar.setDarkenScreen(false);
        level.playSound(null, ground(level, h.x, h.z), SoundEvents.RAID_HORN.get(), SoundSource.HOSTILE, 12F, 0.55F);
        if (h.standard != null && level.getEntity(h.standard) instanceof HostEntities.Acts a) a.act("horn");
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
        Mob standard = h.standard == null ? null : level.getEntity(h.standard) instanceof Mob s && s.isAlive() ? s : null;
        if (h.bar != null) {
            h.bar.setName(Component.literal(h.brokenAt >= 0 ? "Helvar's Host (broken)" : h.objectiveName.isEmpty() ? "Helvar's Host" : "Helvar's Host, marching on " + h.objectiveName)
                    .withStyle(ChatFormatting.AQUA));
            h.bar.setProgress(Math.max(0F, Math.min(1F, alive.size() / (float) Math.max(1, h.total))));
            for (ServerPlayer o : level.players()) {
                boolean near = alive.stream().anyMatch(m -> m.distanceToSqr(o) < 130 * 130);
                if (near) h.bar.addPlayer(o); else h.bar.removePlayer(o);
            }
        }
        if (h.brokenAt >= 0) {                         // the Standard-Bearer fell: the rest go, soul by soul
            for (Mob m : alive) if (level.random.nextFloat() < 0.2F) puff(level, m);
            if (alive.isEmpty() || now - h.brokenAt > 20 * 20) {
                alive.forEach(m -> puff(level, m));
                end(h);
            }
            return;
        }
        if (alive.isEmpty()) {
            end(h);
            return;
        }
        if (standard == null && h.standard != null) {   // he fell: the host breaks (see broke())
            h.brokenAt = now;
            return;
        }
        Mob lead = standard != null ? standard : alive.get(0);
        h.x = lead.getX();
        h.z = lead.getZ();
        d.setDirty();
        // nobody near any more: it sinks back into the column
        boolean watched = level.players().stream().anyMatch(o -> !o.isSpectator() && alive.stream().anyMatch(m -> m.distanceTo(o) < LEAVE));
        if (!watched) {
            if (h.farSince < 0) h.farSince = now;
            if (now - h.farSince > 20 * 30) {
                sink(level, h, alive);
                return;
            }
        } else h.farSince = -1;
        // perception: each acts on what it sees and hears; the first to notice shouts and its neighbours turn with it
        boolean engaged = false;
        for (Mob m : alive) {
            if (m instanceof HostEntities.Ephemeral) continue;
            if (m.getTarget() != null && m.getTarget().isAlive()) {
                Aggro.keep(level, m);
                if (m.getTarget() != null) engaged = true;
                continue;
            }
            var who = Aggro.notice(level, m);
            if (who != null) {
                Aggro.alert(level, m, who, Aggro.SHOUT);
                engaged = true;
            }
        }
        if (engaged && h.engagedAt < 0) {
            h.engagedAt = now;
            if (standard instanceof HostEntities.Acts a) a.act("horn");
            level.playSound(null, standard != null ? standard.blockPosition() : lead.blockPosition(), SoundEvents.RAID_HORN.get(), SoundSource.HOSTILE, 10F, 0.6F);
        }
        if (engaged) reinforce(level, h, standard, alive, now);
        Vec3 g = goal(level, h);
        Vec3 face = g == null ? Vec3.ZERO : new Vec3(g.x - lead.getX(), 0, g.z - lead.getZ());
        // the march: the Standard-Bearer leads toward the goal in waypoints; the rest keep their places round him
        for (Mob m : alive) {
            if (m.getTarget() != null && m.getTarget().isAlive()) continue;
            if (m == lead) {
                if (!engaged && g != null && face.length() > 8) {
                    Vec3 step = face.normalize().scale(Math.min(14, face.length()));
                    BlockPos w = ground(level, lead.getX() + step.x, lead.getZ() + step.z);
                    m.getNavigation().moveTo(w.getX() + 0.5, w.getY(), w.getZ() + 0.5, 0.75);
                }
                continue;
            }
            double dl = m.distanceTo(lead);
            if (dl > 7) m.getNavigation().moveTo(lead, dl > 20 ? 1.1 : 0.85);
        }
        // at its village with no one to stop it: it sacks it a while, then plants the standard there
        if (h.objective != null && g != null && lead.distanceToSqr(g) < 30 * 30) {
            if (h.arrivedAt < 0) h.arrivedAt = now;
            if (!engaged && now - h.arrivedAt > SIEGE && standard != null) plant(level, h, standard, alive);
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

    /** While it fights, the host does not run out: the Standard-Bearer calls more up out of the ground behind the line, in waves. */
    private static void reinforce(ServerLevel level, Host h, Mob standard, List<Mob> alive, long now) {
        if (standard == null || h.waves >= 3 + h.tier || now - h.lastWave < 20 * 28 || alive.size() > h.total * 0.8) return;
        h.lastWave = now;
        h.waves++;
        int n = 3 + h.tier;
        for (int i = 0; i < n; i++) {
            double a = level.random.nextDouble() * Math.PI * 2, r = 5 + level.random.nextDouble() * 4;
            BlockPos at = ground(level, standard.getX() + Math.cos(a) * r, standard.getZ() + Math.sin(a) * r);
            Mob m = Units.unit(level, i % 3 == 2 && h.tier >= 2 ? "archer" : i % 3 == 1 ? "zombie" : "legionary", at, h.id);
            if (m == null) continue;
            harden(m, h.tier);
            level.addFreshEntity(m);
            h.units.add(m.getUUID());
            h.total++;
            if (standard.getTarget() != null) m.setTarget(standard.getTarget());
        }
        HostSfx.boom(level, standard.position(), 8F, 0.7F);
        if (standard instanceof HostEntities.Acts a) a.act("horn");
    }

    private static void plant(ServerLevel level, Host h, Mob standard, List<Mob> alive) {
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
            if (h.id.equals(hostId) && h.brokenAt < 0) {
                h.brokenAt = level.getGameTime();
                attend(level.getServer(), 1);
                for (ServerPlayer o : level.players())
                    if (Math.hypot(o.getX() - h.x, o.getZ() - h.z) < 160) Camps.title(o, "THE HOST IS BROKEN", "Its souls are let go");
            }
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
