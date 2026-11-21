package com.groid.cinematics.solo;

import com.google.gson.JsonObject;
import com.groid.cine.scene.SceneManager;
import com.groid.cinematics.CineConfig;
import com.groid.cinematics.boss.BossFights;
import com.groid.cinematics.boss.BossLedger;
import com.groid.cinematics.boss.BossRules;
import com.groid.cinematics.boss.Fight;
import com.groid.cinematics.core.net.CineNetwork;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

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
import java.util.UUID;

/**
 * Who has soloed which boss, and everyone's record against each: read from the boss ledger ({@code boss.BossLedger}, kept by
 * {@code boss.BossFights}). A solo is the finisher dealing at least 95% of the fight's damage ({@code boss.BossRules}).
 * A player who comes near a boss is sent the list, fastest solo first, once; the client slides it in top left for a few seconds
 * ({@code SoloHud}). Coming and going does not show it again: only five minutes away from that boss, or the boss being killed (the next
 * fight), does. A summon (Summoner Scrolls) is no boss and shows nothing. A new fastest solo is told to everyone by the kill's toast
 * ({@code BossFights}). A fight just ended tells each of its fighters their time (and share, with two or more), once their cutscenes are over or 5 s after
 * ({@code FightResultHud}); its trophies are handed out by {@code trophy/TrophyRewards}.
 */
public final class SoloBoard {
    private static final int RANGE = 48;
    /** A solo is 95% of the fight's damage. */
    public static final double SHARE = BossRules.SOLO;
    /** Seconds the list holds on screen; ticks away from a boss before coming back shows it again. */
    private static final int HOLD = 8, FORGET = 5 * 60 * 20;
    /** Ticks after a fight ends before its result shows, and after the last cutscene ends. */
    private static final int RESULT_DELAY = 100, AFTER_SCENE = 40;
    private static final Map<String, List<String>> SOLOS = new HashMap<>();
    /** Per boss, each soloist's fastest timed solo in ms; absent when no solo was timed. */
    private static final Map<String, Map<String, Long>> BEST = new HashMap<>();
    private static final Map<String, UUID> UUIDS = new HashMap<>();
    /** Per boss, each fighter's fastest fight (solo or not) in ms, and their kills: a trophy's stats. */
    private static final Map<String, Map<String, Long>> FASTEST = new HashMap<>();
    private static final Map<String, Map<String, Integer>> KILLS = new HashMap<>();
    /** Per player, each boss they have been shown the list of, and the tick they were last near one. */
    private static final Map<UUID, Map<String, Long>> SHOWN = new HashMap<>();
    private static final List<Pending> PENDING = new ArrayList<>();
    private static long stamp = -1;
    private static BossLedger seen;

    private record Pending(String name, CineNetwork.FightResult msg, long[] ready) {}

    private SoloBoard() {}

    /** Rebuilt whenever the ledger changes. */
    private static synchronized void load(MinecraftServer server) {
        BossLedger l = BossFights.ledger();
        if (l == seen && l.version() == stamp) return;
        seen = l;
        stamp = l.version();
        SOLOS.clear();
        BEST.clear();
        UUIDS.clear();
        FASTEST.clear();
        KILLS.clear();
        for (BossLedger.BossSum b : l.summary(BossFights.CATALOGUE).bosses().values()) {
            for (var e : b.players.entrySet()) {
                String n = l.name(e.getKey());
                BossLedger.Record r = e.getValue();
                UUIDS.put(n, e.getKey());
                KILLS.computeIfAbsent(b.id, k -> new HashMap<>()).put(n, r.kills);
                if (r.best >= 0) FASTEST.computeIfAbsent(b.id, k -> new HashMap<>()).put(n, r.best);
                if (r.solo >= 0 && r.solo != Long.MAX_VALUE) BEST.computeIfAbsent(b.id, k -> new HashMap<>()).put(n, r.solo);
            }
            List<String> solos = b.soloists().stream().map(l::name).toList();
            if (!solos.isEmpty()) SOLOS.put(b.id, solos);
        }
    }

    /** A fight just ended (before the ledger has it): each fighter's result, held until the delay and their cutscenes are over; true when it set a new record. */
    public static boolean newFight(MinecraftServer server, Fight f) {
        load(server);
        long tick = server.getTickCount();
        Map<String, Long> before = FASTEST.getOrDefault(f.boss, Map.of()), soloBest = BEST.getOrDefault(f.boss, Map.of());
        List<Fight.Hit> fighters = BossRules.fighters(f);
        boolean soloed = BossRules.solo(f), record = false;
        for (Fight.Hit h : fighters) {
            float share = (float) BossRules.share(f, h);
            boolean solo = soloed && h.name.equals(f.finisher);
            long took = f.ms(), prior = before.getOrDefault(h.name, -1L);
            long saved = took > 0 && prior > took ? prior - took : -1;                                    // a better time than their last best
            if (solo && took > 0 && record(took, soloBest)) record = true;
            PENDING.add(new Pending(h.name, new CineNetwork.FightResult(f.boss, took, share, fighters.size(), solo, saved), new long[]{tick + RESULT_DELAY}));
        }
        return record;
    }

    /** {@code took} beats every timed solo in {@code soloBest} (or there is none): a new record. Whoever lost it hears from {@code Rivalry}. */
    private static boolean record(long took, Map<String, Long> soloBest) {
        for (long t : soloBest.values()) if (took >= t) return false;
        return true;
    }

    /** {@code boss}'s record (its fastest timed solo) in ms, or -1. */
    public static synchronized long record(String boss) {
        long best = -1;
        for (long t : BEST.getOrDefault(boss, Map.of()).values()) if (best < 0 || t < best) best = t;
        return best;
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

    /** m:ss, for a toast and the boards; under a second, the milliseconds ("742 ms"). */
    public static String clock(long ms) {
        if (ms >= 0 && ms < 1000) return ms + " ms";
        return ms / 60000 + ":" + String.format("%02d", ms / 1000 % 60);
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
            Map<String, Long> shown = SHOWN.computeIfAbsent(p.getUUID(), k -> new HashMap<>());
            shown.values().removeIf(t -> now - t > FORGET);
            String boss = fought(p);
            if (!boss.isEmpty() && shown.put(boss, now) == null) send(s, p, boss, HOLD);                  // once, however often they come and go
        }
        SHOWN.keySet().removeIf(id -> s.getPlayerList().getPlayer(id) == null && SHOWN.get(id).isEmpty());
    }

    /** {@code boss} was killed: the next fight with one shows its list again. */
    public static void forget(String boss) {
        for (Map<String, Long> m : SHOWN.values()) m.remove(boss);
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
        if (com.groid.cinematics.boss.BossRoster.tier(boss) < 1) return;                                 // minibosses are not timed or listed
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

    /** The registry id of the nearest boss within range that is alive (summoned or hit, no fight needed yet; a player's Summoner Scrolls summon is no boss), or "". */
    private static String fought(ServerPlayer p) {
        String best = "";
        double d = Double.MAX_VALUE;
        for (LivingEntity m : p.level().getEntitiesOfClass(LivingEntity.class, new AABB(p.blockPosition()).inflate(RANGE), x -> x != p && !(x instanceof ServerPlayer))) {
            String id = BuiltInRegistries.ENTITY_TYPE.getKey(m.getType()).toString();
            if (m.isDeadOrDying() || com.groid.cinematics.boss.BossRoster.summon(m) || !(SOLOS.containsKey(id) || Trophies.of(BuiltInRegistries.ENTITY_TYPE.getKey(m.getType())) != null)) continue;
            double dd = m.distanceToSqr(p);
            if (dd < d) { d = dd; best = id; }
        }
        return best;
    }

    /** Changes each time the ledger does (and with a new ledger after a restart), so a listener knows when its copy is stale. */
    public static synchronized long version(MinecraftServer s) {
        load(s);
        return ((long) System.identityHashCode(seen) << 32) ^ stamp;
    }

    public static UUID uuid(MinecraftServer s, String name) {
        UUID u = UUIDS.get(name);
        if (u != null) return u;
        ServerPlayer on = s.getPlayerList().getPlayerByName(name);
        if (on != null) return on.getUUID();
        return s.getProfileCache().get(name).map(com.mojang.authlib.GameProfile::getId).orElseGet(() -> net.minecraft.core.UUIDUtil.createOfflinePlayerUUID(name));
    }
}
