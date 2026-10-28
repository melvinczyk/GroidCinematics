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
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import java.util.UUID;

/**
 * Who has soloed which boss, and everyone's record against each: read from the boss ledger ({@code boss.BossLedger}, kept by
 * {@code boss.BossFights}). A solo is the finisher dealing at least 95% of the fight's damage ({@code boss.BossRules}).
 * A player near a boss while it is being fought is sent the list, fastest solo first, when the fight starts and again when it ends or they
 * leave; the client slides it in top left for a few seconds ({@code SoloHud}). A new fastest solo is announced to everyone (and the player it was
 * taken from). A fight just ended tells each of its fighters their time (and share, with two or more), once their cutscenes are over or 5 s after
 * ({@code FightResultHud}); its trophies are handed out by {@code trophy/TrophyRewards}.
 */
public final class SoloBoard {
    private static final int RANGE = 48;
    /** A solo is 95% of the fight's damage. */
    public static final double SHARE = BossRules.SOLO;
    /** Seconds the list holds on screen at a fight's start and at its end. */
    private static final int HOLD_START = 8, HOLD_END = 6;
    /** Ticks after a fight ends before its result shows, and after the last cutscene ends. */
    private static final int RESULT_DELAY = 100, AFTER_SCENE = 40;
    private static final Map<String, List<String>> SOLOS = new HashMap<>();
    /** Per boss, each soloist's fastest timed solo in ms; absent when no solo was timed. */
    private static final Map<String, Map<String, Long>> BEST = new HashMap<>();
    private static final Map<String, UUID> UUIDS = new HashMap<>();
    /** Per boss, each fighter's fastest fight (solo or not) in ms, and their kills: a trophy's stats. */
    private static final Map<String, Map<String, Long>> FASTEST = new HashMap<>();
    private static final Map<String, Map<String, Integer>> KILLS = new HashMap<>();
    private static final Map<UUID, String> FIGHT = new HashMap<>();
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

    /** A fight just ended (before the ledger has it): each fighter's result, held until the delay and their cutscenes are over; a record or personal best announced. */
    public static void newFight(MinecraftServer server, Fight f) {
        load(server);
        long tick = server.getTickCount();
        Map<String, Long> before = FASTEST.getOrDefault(f.boss, Map.of()), soloBest = BEST.getOrDefault(f.boss, Map.of());
        List<Fight.Hit> fighters = BossRules.fighters(f);
        boolean soloed = BossRules.solo(f);
        for (Fight.Hit h : fighters) {
            float share = (float) BossRules.share(f, h);
            boolean solo = soloed && h.name.equals(f.finisher);
            long took = f.ms(), prior = before.getOrDefault(h.name, -1L);
            long saved = took > 0 && prior > took ? prior - took : -1;                                    // a better time than their last best
            if (solo && took > 0 && record(server, f.boss, h.name, took, soloBest)) saved = -1;              // a record is announced instead of a personal best
            if (saved > 0)
                server.getPlayerList().broadcastSystemMessage(Component.literal(h.name + " set a new personal best against " + Trophies.bossName(f.boss) + ": "
                        + time(took) + " (-" + time(saved) + ")").withStyle(ChatFormatting.GOLD), false);
            PENDING.add(new Pending(h.name, new CineNetwork.FightResult(f.boss, took, share, fighters.size(), solo, saved), new long[]{tick + RESULT_DELAY}));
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

    /** Changes each time the ledger does (and with a new ledger after a restart), so a listener knows when its copy is stale. */
    public static synchronized long version(MinecraftServer s) {
        load(s);
        return ((long) System.identityHashCode(seen) << 32) ^ stamp;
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
