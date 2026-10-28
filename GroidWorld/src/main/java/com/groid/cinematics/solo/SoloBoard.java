package com.groid.cinematics.solo;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.groid.cine.scene.SceneManager;
import com.groid.cinematics.CineConfig;
import com.groid.cinematics.core.net.CineNetwork;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.loading.FMLPaths;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import com.groid.cinematics.trophy.Trophies;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import java.util.UUID;

/**
 * Who has soloed which boss: the finisher of a fight who also dealt at least 95% of its damage, read from the pack's fight log
 * (kubejs/exported/boss_fights.json by default, {@code soloFile} in the config; boss_kills.json beside it gives each name's uuid).
 * A player near such a boss while it is being fought (boss_rewards.js stamps {@code groid_last_hit} on it) is sent the list, fastest solo
 * first, when the fight starts and again when it ends or they leave; the client slides it in top left for a few seconds ({@code SoloHud}).
 * A new fastest solo is announced to everyone (and the player it was taken from). A fight newly logged tells each of its fighters their time (and share, with two or more), once their cutscenes are over or 5 s after
 * ({@code FightResultHud}), and gives each fighter the boss's trophy ({@code trophy/TrophyRewards}). boss_rewards.js awards the Soloist's
 * Sigil by the same rule.
 */
public final class SoloBoard {
    private static final int RANGE = 48;
    /** Fixed: a solo is 95% of the fight's damage (boss_rewards.js SOLO_SHARE is the same). */
    public static final double SHARE = 0.95;
    /** A boss not hit for this long is no longer being fought. */
    private static final long QUIET_MS = 30_000;
    /** Seconds the list holds on screen at a fight's start and at its end. */
    private static final int HOLD_START = 8, HOLD_END = 6;
    /** Ticks after a fight is logged before its result shows, and after the last cutscene ends. */
    private static final int RESULT_DELAY = 100, AFTER_SCENE = 40;
    private static final Map<String, List<String>> SOLOS = new HashMap<>();
    /** Per boss, each soloist's fastest solo in ms (durationMs, or durationSeconds from older entries); absent when no solo was timed. */
    private static final Map<String, Map<String, Long>> BEST = new HashMap<>();
    private static final Map<String, UUID> UUIDS = new HashMap<>();
    /** Per boss, each fighter's fastest fight (solo or not) in ms, and their kills (boss_kills.json): a trophy's stats. */
    private static final Map<String, Map<String, Long>> FASTEST = new HashMap<>();
    private static final Map<String, Map<String, Integer>> KILLS = new HashMap<>();
    private static final Map<UUID, String> FIGHT = new HashMap<>();
    /** Fights already seen in the log; the first read only fills it, so a restart never replays old results. */
    private static final Set<String> SEEN = new HashSet<>();
    private static final List<Pending> PENDING = new ArrayList<>();
    private static boolean primed;
    private static long stamp = -1;

    private record Pending(String name, CineNetwork.FightResult msg, long[] ready) {}

    private SoloBoard() {}

    private static Path file() {
        return FMLPaths.GAMEDIR.get().resolve(CineConfig.SOLO_FILE.get());
    }

    /** Reread when the file changed (the pack rewrites it on every boss death). */
    private static synchronized void load(MinecraftServer server) {
        long tick = server.getTickCount();
        Path f = file();
        long t;
        try { t = Files.getLastModifiedTime(f).toMillis() ^ Files.size(f); } catch (Exception e) { t = -2; }
        if (t == stamp) return;
        stamp = t;
        SOLOS.clear();
        BEST.clear();
        UUIDS.clear();
        FASTEST.clear();
        KILLS.clear();
        try {
            JsonObject all = JsonParser.parseString(Files.readString(f, StandardCharsets.UTF_8)).getAsJsonObject();
            for (var boss : all.entrySet()) {
                if (!boss.getValue().isJsonArray()) continue;
                Set<String> names = new LinkedHashSet<>();
                Map<String, Long> best = new HashMap<>();
                int i = 0;
                for (var fight : boss.getValue().getAsJsonArray()) {
                    JsonObject o = fight.getAsJsonObject();
                    String key = boss.getKey() + "|" + (o.has("time") ? o.get("time").getAsString() : "#" + i);
                    i++;
                    if (SEEN.add(key) && primed) {
                        queue(server, boss.getKey(), o, tick, FASTEST.getOrDefault(boss.getKey(), Map.of()), best);
                        com.groid.cinematics.trophy.TrophyRewards.award(server, boss.getKey(), o);
                    }
                    long took = ms(o);
                    if (took >= 0 && o.has("participants"))
                        for (String n : o.getAsJsonObject("participants").keySet()) FASTEST.computeIfAbsent(boss.getKey(), k -> new HashMap<>()).merge(n, took, Math::min);
                    if (!o.has("finisher") || o.get("finisher").isJsonNull() || !o.has("participants")) continue;
                    String fin = o.get("finisher").getAsString();
                    JsonObject p = o.getAsJsonObject("participants");
                    if (!p.has(fin) || p.getAsJsonObject(fin).get("share").getAsDouble() < SHARE) continue;
                    names.add(fin);
                    long ms = ms(o);
                    if (ms >= 0) best.merge(fin, ms, Math::min);
                }
                if (!names.isEmpty()) {
                    List<String> ranked = new ArrayList<>(names);
                    ranked.sort(Comparator.comparingLong(n -> best.getOrDefault(n, Long.MAX_VALUE)));    // fastest first, untimed last
                    SOLOS.put(boss.getKey(), ranked);
                    BEST.put(boss.getKey(), best);
                }
            }
        } catch (Exception ex) {
            stamp = -3;                                                                                  // missing or half written: read again next time
        }
        primed = true;
        try {
            JsonObject kills = JsonParser.parseString(Files.readString(f.resolveSibling("boss_kills.json"), StandardCharsets.UTF_8)).getAsJsonObject();
            for (var e : kills.entrySet()) {
                if (!e.getValue().isJsonObject()) continue;
                JsonObject who = e.getValue().getAsJsonObject();
                if (who.has("uuid"))
                    try { UUIDS.put(e.getKey(), UUID.fromString(who.get("uuid").getAsString())); } catch (Exception ignored) {}
                for (String group : new String[]{"bosses", "minibosses"})
                    if (who.has(group) && who.get(group).isJsonObject())
                        for (var b : who.getAsJsonObject(group).entrySet())
                            if (b.getValue().isJsonObject() && b.getValue().getAsJsonObject().has("kills"))
                                KILLS.computeIfAbsent(b.getKey(), k -> new HashMap<>()).put(e.getKey(), b.getValue().getAsJsonObject().get("kills").getAsInt());
            }
        } catch (Exception ignored) {}
    }

    /** A newly logged fight: each fighter's result, held until the delay and their cutscenes are over. */
    private static void queue(MinecraftServer server, String boss, JsonObject o, long tick, Map<String, Long> before, Map<String, Long> soloBest) {
        if (!o.has("participants")) return;
        JsonObject p = o.getAsJsonObject("participants");
        String fin = o.has("finisher") && !o.get("finisher").isJsonNull() ? o.get("finisher").getAsString() : "";
        int fighters = p.size();
        for (var e : p.entrySet()) {
            float share = (float) e.getValue().getAsJsonObject().get("share").getAsDouble();
            boolean solo = e.getKey().equals(fin) && share >= SHARE;
            long took = ms(o), prior = before.getOrDefault(e.getKey(), -1L);
            long saved = took >= 0 && prior > took ? prior - took : -1;                                  // a better time than their last best
            if (solo && took >= 0 && record(server, boss, e.getKey(), took, soloBest)) saved = -1;                // a record is announced instead of a personal best
            if (saved > 0)
                server.getPlayerList().broadcastSystemMessage(Component.literal(e.getKey() + " set a new personal best against " + Trophies.bossName(boss) + ": "
                        + time(took) + " (-" + time(saved) + ")").withStyle(ChatFormatting.GOLD), false);
            PENDING.add(new Pending(e.getKey(), new CineNetwork.FightResult(boss, took, share, fighters, solo, saved), new long[]{tick + RESULT_DELAY}));
        }
    }

    /** A new fastest solo of {@code boss}: told to everyone, and to the player it was taken from. */
    private static boolean record(MinecraftServer server, String boss, String who, long took, Map<String, Long> soloBest) {
        String holder = null;
        long old = Long.MAX_VALUE;
        for (var b : soloBest.entrySet()) if (b.getValue() < old) { old = b.getValue(); holder = b.getKey(); }
        if (holder != null && took >= old) return false;
        String bn = Trophies.bossName(boss);
        Component msg = holder == null
                ? Component.literal("★ " + who + " set the first solo record against " + bn + ": " + time(took))
                : holder.equals(who) ? Component.literal("★ " + who + " broke their own " + bn + " record: " + time(took) + " (-" + time(old - took) + ")")
                : Component.literal("★ " + who + " took the " + bn + " record from " + holder + ": " + time(took) + " (-" + time(old - took) + ")");
        server.getPlayerList().broadcastSystemMessage(msg.copy().withStyle(ChatFormatting.GOLD), false);
        ServerPlayer lost = holder == null || holder.equals(who) ? null : server.getPlayerList().getPlayerByName(holder);
        if (lost != null) {
            lost.sendSystemMessage(Component.literal("Your " + bn + " record is gone. Take it back.").withStyle(ChatFormatting.RED), true);
            lost.playNotifySound(net.minecraft.sounds.SoundEvents.WITHER_SPAWN, net.minecraft.sounds.SoundSource.PLAYERS, 0.3F, 1.6F);
        }
        return true;
    }

    /** One player's record against a boss: kills, fastest fight and fastest solo in ms (-1: none). */
    public record Stat(String name, UUID id, int kills, long best, long solo) {}

    /** Everyone who has fought {@code boss}: soloists first (fastest solo first), then by fastest fight, then by kills. */
    public static List<Stat> stats(MinecraftServer s, String boss) {
        load(s);
        Set<String> names = new LinkedHashSet<>(KILLS.getOrDefault(boss, Map.of()).keySet());
        names.addAll(FASTEST.getOrDefault(boss, Map.of()).keySet());
        List<Stat> out = new ArrayList<>();
        for (String n : names)
            out.add(new Stat(n, uuid(s, n), KILLS.getOrDefault(boss, Map.of()).getOrDefault(n, 0), FASTEST.getOrDefault(boss, Map.of()).getOrDefault(n, -1L),
                    BEST.getOrDefault(boss, Map.of()).getOrDefault(n, SOLOS.getOrDefault(boss, List.of()).contains(n) ? Long.MAX_VALUE : -1L)));
        out.sort(Comparator.comparingLong((Stat t) -> t.solo() < 0 ? Long.MAX_VALUE : Math.min(t.solo(), Long.MAX_VALUE - 1))
                .thenComparingLong(t -> t.best() < 0 ? Long.MAX_VALUE : t.best()).thenComparingInt(t -> -t.kills()));
        return out;
    }

    /** mm:ss:ms (ms as three digits), or "--:--:---" for a fight logged without a clock. */
    public static String time(long ms) {
        if (ms < 0 || ms == Long.MAX_VALUE) return "--:--:---";
        return String.format("%02d:%02d:%03d", ms / 60000, ms / 1000 % 60, ms % 1000);
    }

    /** A fight's length in ms, or -1 when it was not timed. */
    public static long ms(JsonObject o) {
        if (o.has("durationMs") && !o.get("durationMs").isJsonNull()) return o.get("durationMs").getAsLong();
        if (o.has("durationSeconds") && !o.get("durationSeconds").isJsonNull()) return Math.round(o.get("durationSeconds").getAsDouble() * 1000);
        return -1;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ServerTickEvent e) {
        if (e.phase != TickEvent.Phase.END) return;
        MinecraftServer s = e.getServer();
        long now = s.getTickCount();
        if (now % 5 == 0) results(s, now);
        if (now % 20 != 0) return;
        load(s);
        if (!CineConfig.SOLO_HUD.get()) return;
        for (ServerPlayer p : s.getPlayerList().getPlayers()) {
            String boss = fought(p);
            String was = FIGHT.getOrDefault(p.getUUID(), "");
            if (boss.equals(was)) continue;
            FIGHT.put(p.getUUID(), boss);
            if (boss.isEmpty()) send(s, p, was, HOLD_END);                                                 // the fight ended, or they left it
            else send(s, p, boss, HOLD_START);
        }
    }

    private static void results(MinecraftServer s, long now) {
        for (Iterator<Pending> it = PENDING.iterator(); it.hasNext(); ) {
            Pending r = it.next();
            ServerPlayer p = s.getPlayerList().getPlayerByName(r.name());
            if (p == null || !CineConfig.FIGHT_RESULTS.get()) { it.remove(); continue; }
            if (SceneManager.watching(p)) r.ready()[0] = Math.max(r.ready()[0], now + AFTER_SCENE);
            else if (now >= r.ready()[0]) {
                CineNetwork.send(p, r.msg());
                it.remove();
            }
        }
    }

    private static void send(MinecraftServer s, ServerPlayer p, String boss, int hold) {
        List<String> names = SOLOS.getOrDefault(boss, List.of());
        boolean solo = !names.isEmpty();
        Map<String, Long> best = solo ? BEST.getOrDefault(boss, Map.of()) : FASTEST.getOrDefault(boss, Map.of());
        if (!solo) {                                                                                     // nobody has soloed it: the fastest fights
            names = new ArrayList<>(best.keySet());
            names.sort(Comparator.comparingLong(best::get));
        }
        List<UUID> ids = new ArrayList<>();
        List<Long> times = new ArrayList<>();
        for (String n : names) {
            ids.add(uuid(s, n));
            times.add(best.getOrDefault(n, -1L));
        }
        CineNetwork.send(p, new CineNetwork.SoloList(boss, names, ids, times, hold, solo));
    }

    /** The registry id of the nearest boss within range that is alive (summoned or hit, no fight needed yet), or "". */
    private static String fought(ServerPlayer p) {
        String best = "";
        double d = Double.MAX_VALUE;
        for (LivingEntity m : p.level().getEntitiesOfClass(LivingEntity.class, new AABB(p.blockPosition()).inflate(RANGE), x -> x != p && !(x instanceof ServerPlayer))) {
            String id = BuiltInRegistries.ENTITY_TYPE.getKey(m.getType()).toString();
            if (m.isDeadOrDying() || !(SOLOS.containsKey(id) || Trophies.of(BuiltInRegistries.ENTITY_TYPE.getKey(m.getType())) != null)) continue;
            double dd = m.distanceToSqr(p);
            if (dd < d) { d = dd; best = id; }
        }
        return best;
    }

    /** Bumped each time the fight log is reread, so a listener knows when its copy is stale. */
    public static synchronized long version(MinecraftServer s) {
        load(s);
        return stamp;
    }

    /**
     * The medal table: per player, the bosses they hold the fastest timed solo of (gold, stored in {@code kills}), the second fastest (silver, in
     * {@code best}) and the third (bronze, in {@code solo}). Most gold first, then silver, then bronze. Only trophy bosses count.
     */
    public static List<Stat> medals(MinecraftServer s) {
        load(s);
        Map<String, int[]> tally = new HashMap<>();
        for (Trophies.Row row : Trophies.ROWS.values()) {
            int place = 0;
            for (Stat t : stats(s, row.boss().toString())) {
                if (place == 3 || t.solo() < 0 || t.solo() == Long.MAX_VALUE) break;
                tally.computeIfAbsent(t.name(), k -> new int[3])[place++]++;
            }
        }
        List<Stat> out = new ArrayList<>();
        for (var e : tally.entrySet()) out.add(new Stat(e.getKey(), uuid(s, e.getKey()), e.getValue()[0], e.getValue()[1], e.getValue()[2]));
        out.sort(Comparator.comparingInt((Stat t) -> -t.kills()).thenComparingInt(t -> (int) -t.best()).thenComparingInt(t -> (int) -t.solo()).thenComparing(Stat::name));
        return out;
    }

    public static UUID uuid(MinecraftServer s, String name) {
        UUID u = UUIDS.get(name);
        if (u != null) return u;
        ServerPlayer on = s.getPlayerList().getPlayerByName(name);
        if (on != null) return on.getUUID();
        return s.getProfileCache().get(name).map(com.mojang.authlib.GameProfile::getId).orElseGet(() -> net.minecraft.core.UUIDUtil.createOfflinePlayerUUID(name));
    }
}
