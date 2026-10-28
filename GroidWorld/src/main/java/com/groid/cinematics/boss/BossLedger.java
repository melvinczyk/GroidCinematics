package com.groid.cinematics.boss;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.groid.cinematics.GroidCinematics;
import net.minecraft.core.UUIDUtil;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.ToIntFunction;

/**
 * Every boss fight that has ended, and what they add up to. The one record of the pack's boss history: {@code fights.json} (every fight, compact)
 * and {@code stats.json} (what the fights mean: kills, assists, first blood, records, medals, badges, ranks, worked out by {@link BossRules} so the
 * website reads them instead of working them out again). Both live in {@code <game dir>/groid/} and are written whole, to a temporary file
 * moved into place, the last good {@code fights.json} kept beside it as {@code fights.json.bak}.
 * <p>
 * {@code fights.json} (format 2): {@code players} [[uuid, name]], {@code bosses} [id], {@code fights} [{b: boss index, t: start ms, ms: length,
 * k: 1 killed / 0 abandoned, hp: max health, f: finisher's player index or -1, w: their weapon, env: damage no player dealt, heal: health it
 * regained, lg: 1 for a fight read from the old KubeJS log ({@link LegacyTimes}), p: [[player index, damage, blows, deaths, role]]}] with role 2 credited, 1 assisted, 0 below the floor; and {@code legacy}
 * {player index: {boss index: [kills, first ms, last ms]}}, what the old KubeJS kill counter knew of fights its log never held.
 * The first start with no {@code fights.json} reads the KubeJS files (kubejs/exported/boss_fights.json and boss_kills.json) once.
 * <p>
 * Pure Java over plain values: no game state, so the tests run it on real exports.
 */
public final class BossLedger {
    public static final int FORMAT = 2;
    private static final int[] WEIGHT = BossRules.WEIGHT;
    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();
    private static final ExecutorService IO = Executors.newSingleThreadExecutor(r -> {
        Thread t = new Thread(r, "groid-boss-ledger");
        t.setDaemon(true);
        return t;
    });

    /** How a boss is described to the ledger: its tier (0 miniboss) and name. Kept out of the ledger so tests need no registry. */
    public interface Catalogue {
        int tier(String boss);

        String name(String boss);
    }

    /**
     * Which fight times from the old KubeJS log count toward bests, records and medals. That log missed health its events never saw (half its
     * fights account for less than half the boss's health, a quarter "lasted" under three seconds), so ALL trusts every one, PLAUSIBLE only
     * those that account for at least half the boss's health and lasted three seconds or more, NONE none of them. Kills, assists and first
     * blood count whatever this is.
     */
    public enum LegacyTimes { ALL, PLAUSIBLE, NONE }

    public static LegacyTimes legacyTimes = LegacyTimes.PLAUSIBLE;

    /** Whether this fight's time counts toward bests, records and medals. */
    public static boolean timed(Fight f) {
        if (f.ms() <= 0) return false;
        if (!f.legacy || legacyTimes == LegacyTimes.ALL) return true;
        return legacyTimes == LegacyTimes.PLAUSIBLE && f.ms() >= 3000 && BossRules.total(f) >= f.maxHealth * 0.5;
    }

    private final List<Fight> fights = new ArrayList<>();
    private final Map<UUID, String> names = new LinkedHashMap<>();
    /** What the old kill counter knew that no logged fight shows: per player, per boss, [kills, first, last]. */
    private final Map<UUID, Map<String, long[]>> legacy = new LinkedHashMap<>();
    private long version;
    private Summary summary;

    public synchronized List<Fight> fights() {
        return List.copyOf(fights);
    }

    public synchronized long version() {
        return version;
    }

    public synchronized String name(UUID id) {
        return names.getOrDefault(id, id.toString());
    }

    public synchronized Map<UUID, String> names() {
        return Map.copyOf(names);
    }

    public synchronized void add(Fight f) {
        fights.add(f);
        for (Fight.Hit h : f.hits) names.put(h.id, h.name);
        version++;
        summary = null;
    }

    // ------------------------------------------------------------------ what it adds up to

    /** One player's record against one boss. Times in ms (-1: none). */
    public static final class Record {
        public int kills, assists, fights;
        public long best = -1, solo = -1, first = -1, last = -1, bestAt = -1, soloAt = -1, shareAt = -1;
        /** Their biggest share of any fight against it, and that boss's max health then. */
        public double bestShare, shareHp;

        void seen(long t) {
            if (first < 0 || t < first) first = t;
            if (t > last) last = t;
        }
    }

    public static final class BossSum {
        public final String id;
        public int kills, abandoned;
        public long first = -1, last = -1;
        public final Map<UUID, Record> players = new LinkedHashMap<>();
        /** First blood: everyone the first kill was credited to, whoever only assisted it, and when. */
        public List<UUID> pioneers = List.of(), party = List.of();
        public long pioneerAt = -1;

        BossSum(String id) {
            this.id = id;
        }

        /** Soloists, fastest first (an untimed solo last). */
        public List<UUID> soloists() {
            List<UUID> out = new ArrayList<>();
            for (var e : players.entrySet()) if (e.getValue().solo >= 0) out.add(e.getKey());
            out.sort(Comparator.comparingLong(u -> players.get(u).solo));
            return out;
        }
    }

    public static final class PlayerSum {
        public final UUID id;
        public String name;
        public int kills, assists, bosses, firsts, solos, records, score, rank;
        public final int[] medals = new int[3];
        /** Distinct bosses beaten (killed or helped), by tier: [0] minibosses, [1..5] tiers. */
        public final int[] stars = new int[6];

        PlayerSum(UUID id, String name) {
            this.id = id;
            this.name = name;
        }
    }

    public record Summary(Map<String, BossSum> bosses, Map<UUID, PlayerSum> players, List<PlayerSum> ranked) {}

    public synchronized Summary summary(Catalogue cat) {
        if (summary == null) summary = sum(cat);
        return summary;
    }

    private Summary sum(Catalogue cat) {
        Map<String, BossSum> bosses = new LinkedHashMap<>();
        for (Fight f : fights) {
            BossSum b = bosses.computeIfAbsent(f.boss, BossSum::new);
            if (!f.killed) {
                b.abandoned++;
                continue;
            }
            b.kills++;
            long when = f.end > 0 ? f.end : f.start;                                                   // a kill is dated by the death
            if (b.first < 0 || when < b.first) b.first = when;
            b.last = Math.max(b.last, when);
            List<Fight.Hit> fs = BossRules.fighters(f), led = new ArrayList<>(), lent = new ArrayList<>();
            boolean solo = BossRules.solo(f);
            for (int i = 0; i < fs.size(); i++) {
                Fight.Hit h = fs.get(i);
                double share = BossRules.share(f, h);
                Record r = b.players.computeIfAbsent(h.id, k -> new Record());
                r.fights++;
                r.seen(when);
                if (BossRules.credited(i, fs.size(), share)) {
                    r.kills++;
                    led.add(h);
                } else {
                    r.assists++;
                    lent.add(h);
                }
                long ms = timed(f) ? f.ms() : -1;
                if (ms > 0 && (r.best < 0 || ms < r.best)) {
                    r.best = ms;
                    r.bestAt = when;
                }
                if (share > r.bestShare) {
                    r.bestShare = share;
                    r.shareAt = when;
                    r.shareHp = f.maxHealth;
                }
                if (solo && h.name.equals(f.finisher)) {
                    long t = ms > 0 ? ms : Long.MAX_VALUE;                                             // an untimed solo still counts, ranked last
                    if (r.solo < 0 || t < r.solo) {
                        r.solo = t;
                        r.soloAt = when;
                    }
                }
            }
            if (!led.isEmpty() && (b.pioneerAt < 0 || when < b.pioneerAt)) {
                b.pioneerAt = when;
                b.pioneers = led.stream().map(h -> h.id).toList();
                b.party = lent.stream().map(h -> h.id).toList();
            }
        }
        // the old counter's kills, for a player and boss no logged fight shows (a log that began halfway through erases nothing)
        legacy.forEach((who, map) -> map.forEach((boss, v) -> {
            BossSum b = bosses.computeIfAbsent(boss, BossSum::new);
            if (b.players.containsKey(who)) return;
            Record r = new Record();
            r.kills = (int) v[0];
            if (v[1] > 0) r.seen(v[1]);
            if (v[2] > 0) r.seen(v[2]);
            b.players.put(who, r);
            if (r.first > 0 && (b.first < 0 || r.first < b.first)) b.first = r.first;
            b.last = Math.max(b.last, r.last);
            b.kills = Math.max(b.kills, r.kills);
        }));

        Map<UUID, PlayerSum> players = new LinkedHashMap<>();
        for (BossSum b : bosses.values()) {
            int tier = Math.max(0, Math.min(5, cat.tier(b.id)));
            List<UUID> soloists = b.soloists();
            for (int m = 0; m < Math.min(3, soloists.size()); m++)
                if (b.players.get(soloists.get(m)).solo != Long.MAX_VALUE) player(players, soloists.get(m)).medals[m]++;
            if (!soloists.isEmpty() && b.players.get(soloists.get(0)).solo != Long.MAX_VALUE) player(players, soloists.get(0)).records++;
            for (var e : b.players.entrySet()) {
                PlayerSum p = player(players, e.getKey());
                Record r = e.getValue();
                p.kills += r.kills;
                p.assists += r.assists;
                if (r.solo >= 0) p.solos++;
                if (r.kills > 0 || r.assists > 0) {
                    p.bosses++;
                    if (cat.tier(b.id) >= 0) p.stars[tier]++;
                }
            }
            for (UUID u : b.pioneers) player(players, u).firsts++;
        }
        List<PlayerSum> ranked = new ArrayList<>(players.values());
        for (PlayerSum p : ranked) for (int t = 0; t < 6; t++) p.score += WEIGHT[t] * p.stars[t];
        ranked.sort(Comparator.comparingInt((PlayerSum p) -> -p.score).thenComparingInt(p -> -p.firsts).thenComparingInt(p -> -p.assists)
                .thenComparing(p -> p.name.toLowerCase()));
        for (int i = 0; i < ranked.size(); i++) ranked.get(i).rank = i + 1;
        return new Summary(bosses, players, ranked);
    }

    private PlayerSum player(Map<UUID, PlayerSum> players, UUID id) {
        return players.computeIfAbsent(id, k -> new PlayerSum(k, names.getOrDefault(k, k.toString())));
    }

    /** Players ordered by any count from the summary, most first. */
    public static List<PlayerSum> by(Summary s, ToIntFunction<PlayerSum> key) {
        List<PlayerSum> out = new ArrayList<>(s.players().values());
        out.sort(Comparator.comparingInt((PlayerSum p) -> -key.applyAsInt(p)).thenComparing(p -> p.name.toLowerCase()));
        return out;
    }

    // ------------------------------------------------------------------ fights.json

    public synchronized String fightsJson() {
        Map<UUID, Integer> pIdx = new LinkedHashMap<>();
        Map<String, Integer> bIdx = new LinkedHashMap<>();
        names.keySet().forEach(u -> pIdx.put(u, pIdx.size()));
        JsonArray fs = new JsonArray();
        for (Fight f : fights) {
            JsonObject o = new JsonObject();
            o.addProperty("b", bIdx.computeIfAbsent(f.boss, k -> bIdx.size()));
            o.addProperty("t", f.start);
            o.addProperty("ms", f.ms());
            o.addProperty("k", f.killed ? 1 : 0);
            o.addProperty("hp", Math.round(f.maxHealth * 10) / 10.0);
            int fin = -1;
            if (f.finisher != null) for (Fight.Hit h : f.hits) if (h.name.equals(f.finisher)) fin = pIdx.computeIfAbsent(h.id, k -> pIdx.size());
            o.addProperty("f", fin);
            if (f.weapon != null) o.addProperty("w", f.weapon);
            if (f.env > 0) o.addProperty("env", round(f.env));
            if (f.healed > 0) o.addProperty("heal", round(f.healed));
            if (f.legacy) o.addProperty("lg", 1);
            List<Fight.Hit> fighters = BossRules.fighters(f), credited = BossRules.credited(f);
            JsonArray p = new JsonArray();
            for (Fight.Hit h : f.ranked()) {
                JsonArray row = new JsonArray();
                row.add(pIdx.computeIfAbsent(h.id, k -> pIdx.size()));
                row.add(round(h.damage));
                row.add(h.blows);
                row.add(h.deaths);
                row.add(credited.contains(h) ? 2 : fighters.contains(h) ? 1 : 0);
                p.add(row);
            }
            o.add("p", p);
            fs.add(o);
        }
        JsonObject leg = new JsonObject();
        legacy.forEach((who, map) -> {
            JsonObject m = new JsonObject();
            map.forEach((boss, v) -> {
                JsonArray a = new JsonArray();
                for (long x : v) a.add(x);
                m.add(String.valueOf(bIdx.computeIfAbsent(boss, k -> bIdx.size())), a);
            });
            leg.add(String.valueOf(pIdx.computeIfAbsent(who, k -> pIdx.size())), m);
        });
        JsonObject root = new JsonObject();
        root.addProperty("format", FORMAT);
        root.addProperty("saved", iso(System.currentTimeMillis()));
        JsonArray ps = new JsonArray();
        pIdx.forEach((u, i) -> {
            JsonArray a = new JsonArray();
            a.add(u.toString());
            a.add(names.getOrDefault(u, u.toString()));
            ps.add(a);
        });
        root.add("players", ps);
        JsonArray bs = new JsonArray();
        bIdx.keySet().forEach(bs::add);
        root.add("bosses", bs);
        root.add("fights", fs);
        root.add("legacy", leg);
        return GSON.toJson(root);
    }

    public static BossLedger read(String json) {
        BossLedger l = new BossLedger();
        JsonObject root = JsonParser.parseString(json).getAsJsonObject();
        List<UUID> ps = new ArrayList<>();
        for (JsonElement e : root.getAsJsonArray("players")) {
            JsonArray a = e.getAsJsonArray();
            UUID u = UUID.fromString(a.get(0).getAsString());
            ps.add(u);
            l.names.put(u, a.get(1).getAsString());
        }
        List<String> bs = new ArrayList<>();
        for (JsonElement e : root.getAsJsonArray("bosses")) bs.add(e.getAsString());
        for (JsonElement e : root.getAsJsonArray("fights")) {
            JsonObject o = e.getAsJsonObject();
            Fight f = new Fight(bs.get(o.get("b").getAsInt()), o.get("t").getAsLong());
            f.end = f.start + o.get("ms").getAsLong();
            f.killed = o.get("k").getAsInt() == 1;
            f.maxHealth = o.get("hp").getAsFloat();
            f.weapon = o.has("w") ? o.get("w").getAsString() : null;
            f.env = o.has("env") ? o.get("env").getAsDouble() : 0;
            f.healed = o.has("heal") ? o.get("heal").getAsDouble() : 0;
            f.legacy = o.has("lg");
            for (JsonElement r : o.getAsJsonArray("p")) {
                JsonArray a = r.getAsJsonArray();
                UUID u = ps.get(a.get(0).getAsInt());
                Fight.Hit h = f.hit(u, l.names.get(u));
                h.damage = a.get(1).getAsDouble();
                h.blows = a.get(2).getAsInt();
                h.deaths = a.get(3).getAsInt();
            }
            int fin = o.get("f").getAsInt();
            if (fin >= 0) f.finisher = l.names.get(ps.get(fin));
            l.fights.add(f);
        }
        if (root.has("legacy")) for (var e : root.getAsJsonObject("legacy").entrySet()) {
            Map<String, long[]> m = l.legacy.computeIfAbsent(ps.get(Integer.parseInt(e.getKey())), k -> new LinkedHashMap<>());
            for (var b : e.getValue().getAsJsonObject().entrySet()) {
                JsonArray a = b.getValue().getAsJsonArray();
                m.put(bs.get(Integer.parseInt(b.getKey())), new long[]{a.get(0).getAsLong(), a.get(1).getAsLong(), a.get(2).getAsLong()});
            }
        }
        l.version = 1;
        return l;
    }

    // ------------------------------------------------------------------ the old KubeJS files, read once

    /**
     * The KubeJS exports turned into a ledger: every logged fight (its fighters only, which is all that log kept; the rest of its damage is
     * {@code env}), and the kill counter's numbers for each player and boss as {@code legacy}. Names are matched to uuids through boss_kills.json.
     */
    public static BossLedger migrate(String fightsJson, String killsJson) {
        BossLedger l = new BossLedger();
        Map<String, UUID> uuids = new HashMap<>();
        JsonObject kills = killsJson == null ? new JsonObject() : JsonParser.parseString(killsJson).getAsJsonObject();
        for (var e : kills.entrySet()) {
            JsonObject who = e.getValue().getAsJsonObject();
            UUID u = who.has("uuid") ? UUID.fromString(who.get("uuid").getAsString()) : UUIDUtil.createOfflinePlayerUUID(e.getKey());
            uuids.put(e.getKey(), u);
            l.names.put(u, e.getKey());
        }
        JsonObject log = fightsJson == null ? new JsonObject() : JsonParser.parseString(fightsJson).getAsJsonObject();
        List<Fight> all = new ArrayList<>();
        for (var boss : log.entrySet()) {
            if (!boss.getValue().isJsonArray()) continue;
            for (JsonElement el : boss.getValue().getAsJsonArray()) {
                JsonObject o = el.getAsJsonObject();
                long start = o.has("time") ? Instant.parse(o.get("time").getAsString()).toEpochMilli() : 0;
                long ms = o.has("durationMs") && !o.get("durationMs").isJsonNull() ? o.get("durationMs").getAsLong()
                        : o.has("durationSeconds") && !o.get("durationSeconds").isJsonNull() ? Math.round(o.get("durationSeconds").getAsDouble() * 1000) : 0;
                Fight f = new Fight(boss.getKey(), start - ms);                                        // the log stamped the death
                f.end = start;
                f.killed = true;
                f.legacy = true;
                f.maxHealth = o.has("maxHealth") ? o.get("maxHealth").getAsFloat() : 0;
                f.finisher = str(o.get("finisher"));
                f.weapon = str(o.get("finisherWeapon"));
                double dealt = 0;
                if (o.has("participants")) for (var p : o.getAsJsonObject("participants").entrySet()) {
                    UUID u = uuids.computeIfAbsent(p.getKey(), UUIDUtil::createOfflinePlayerUUID);
                    l.names.putIfAbsent(u, p.getKey());
                    Fight.Hit h = f.hit(u, p.getKey());
                    h.damage = p.getValue().getAsJsonObject().get("damage").getAsDouble();
                    dealt += h.damage;
                }
                double total = o.has("totalDamage") && !o.get("totalDamage").isJsonNull() ? o.get("totalDamage").getAsDouble() : dealt;
                f.env = Math.max(0, total - dealt);
                all.add(f);
            }
        }
        all.sort(Comparator.comparingLong(f -> f.start));
        all.forEach(l.fights::add);
        // the counter, for what the log never saw (or saw only as somebody's help)
        Map<String, Map<UUID, Integer>> inLog = new HashMap<>();
        for (Fight f : all) for (Fight.Hit h : f.hits) inLog.computeIfAbsent(f.boss, k -> new HashMap<>()).merge(h.id, 1, Integer::sum);
        for (var e : kills.entrySet()) {
            UUID u = uuids.get(e.getKey());
            JsonObject who = e.getValue().getAsJsonObject();
            for (String group : new String[]{"bosses", "minibosses"}) {
                if (!who.has(group) || !who.get(group).isJsonObject()) continue;
                for (var b : who.getAsJsonObject(group).entrySet()) {
                    if (inLog.getOrDefault(b.getKey(), Map.of()).containsKey(u)) continue;
                    JsonObject r = b.getValue().getAsJsonObject();
                    long k = r.has("kills") ? r.get("kills").getAsLong() : 0;
                    if (k <= 0) continue;
                    l.legacy.computeIfAbsent(u, x -> new LinkedHashMap<>()).put(b.getKey(), new long[]{k, time(r.get("first")), time(r.get("last"))});
                }
            }
        }
        l.version = 1;
        return l;
    }

    private static String str(JsonElement e) {
        return e == null || e.isJsonNull() ? null : e.getAsString();
    }

    private static long time(JsonElement e) {
        try {
            return e == null || e.isJsonNull() ? 0 : Instant.parse(e.getAsString()).toEpochMilli();
        } catch (Exception ex) {
            return 0;
        }
    }

    // ------------------------------------------------------------------ stats.json: what the website shows

    public synchronized String statsJson(Catalogue cat) {
        Summary s = summary(cat);
        JsonObject root = new JsonObject();
        root.addProperty("format", FORMAT);
        root.addProperty("updated", iso(System.currentTimeMillis()));
        JsonObject rules = new JsonObject();
        rules.addProperty("floor", BossRules.FLOOR);
        rules.addProperty("even", BossRules.EVEN);
        rules.addProperty("solo", BossRules.SOLO);
        root.add("rules", rules);
        JsonArray tiers = new JsonArray();
        for (int t = 0; t < 6; t++) {
            JsonObject o = new JsonObject();
            o.addProperty("label", BossRules.LABEL[t]);
            o.addProperty("color", String.format("#%06X", BossRules.COLOR[t]));
            o.addProperty("weight", WEIGHT[t]);
            tiers.add(o);
        }
        root.add("tiers", tiers);
        JsonObject bosses = new JsonObject();
        for (BossSum b : s.bosses().values()) {
            JsonObject o = new JsonObject();
            o.addProperty("name", cat.name(b.id));
            o.addProperty("tier", cat.tier(b.id));
            o.addProperty("kills", b.kills);
            o.addProperty("abandoned", b.abandoned);
            o.add("first", isoOrNull(b.first));
            o.add("last", isoOrNull(b.last));
            if (b.pioneerAt >= 0) {
                JsonObject p = new JsonObject();
                p.add("by", people(b.pioneers));
                p.add("party", people(b.party));
                p.addProperty("at", iso(b.pioneerAt));
                o.add("pioneer", p);
            }
            List<UUID> solos = b.soloists();
            if (!solos.isEmpty()) {
                Record r = b.players.get(solos.get(0));
                JsonObject rec = person(solos.get(0));
                rec.addProperty("ms", r.solo == Long.MAX_VALUE ? -1 : r.solo);
                rec.addProperty("at", iso(r.soloAt));
                o.add("record", rec);
            }
            JsonArray ps = new JsonArray();
            b.players.forEach((u, r) -> {
                JsonObject p = person(u);
                p.addProperty("kills", r.kills);
                p.addProperty("assists", r.assists);
                p.addProperty("fights", r.fights);
                p.addProperty("bestMs", r.best);
                p.addProperty("soloMs", r.solo == Long.MAX_VALUE ? -1 : r.solo);
                p.addProperty("bestShare", Math.round(r.bestShare * 1000) / 10.0);
                p.add("bestShareAt", isoOrNull(r.shareAt));
                p.addProperty("bestShareHp", Math.round(r.shareHp));
                p.add("first", isoOrNull(r.first));
                p.add("last", isoOrNull(r.last));
                ps.add(p);
            });
            o.add("players", ps);
            bosses.add(b.id, o);
        }
        root.add("bosses", bosses);
        JsonObject players = new JsonObject();
        for (PlayerSum p : s.ranked()) {
            JsonObject o = new JsonObject();
            o.addProperty("name", p.name);
            o.addProperty("rank", p.rank);
            o.addProperty("score", p.score);
            o.addProperty("kills", p.kills);
            o.addProperty("assists", p.assists);
            o.addProperty("bosses", p.bosses);
            o.addProperty("firsts", p.firsts);
            o.addProperty("solos", p.solos);
            o.addProperty("records", p.records);
            JsonArray m = new JsonArray();
            for (int x : p.medals) m.add(x);
            o.add("medals", m);
            JsonObject stars = new JsonObject();
            for (int t = 0; t < 6; t++) if (p.stars[t] > 0) stars.addProperty(t == 0 ? "mini" : String.valueOf(t), p.stars[t]);
            o.add("stars", stars);
            players.add(p.id.toString(), o);
        }
        root.add("players", players);
        return new GsonBuilder().disableHtmlEscaping().setPrettyPrinting().create().toJson(root);
    }

    private JsonObject person(UUID u) {
        JsonObject o = new JsonObject();
        o.addProperty("name", names.getOrDefault(u, u.toString()));
        o.addProperty("uuid", u.toString());
        return o;
    }

    private JsonArray people(List<UUID> us) {
        JsonArray a = new JsonArray();
        for (UUID u : us) a.add(person(u));
        return a;
    }

    private static JsonElement isoOrNull(long t) {
        return t < 0 ? JsonNull.INSTANCE : new com.google.gson.JsonPrimitive(iso(t));
    }

    public static String iso(long ms) {
        return Instant.ofEpochMilli(ms).toString();
    }

    private static double round(double d) {
        return Math.round(d * 10) / 10.0;
    }

    // ------------------------------------------------------------------ disk

    /** Both files, written off the server thread from strings made on it. */
    public void save(Path dir, Catalogue cat, boolean now) {
        String f = fightsJson(), s = statsJson(cat);
        Runnable w = () -> {
            try {
                Files.createDirectories(dir);
                Path fights = dir.resolve("fights.json");
                if (Files.exists(fights)) Files.copy(fights, dir.resolve("fights.json.bak"), StandardCopyOption.REPLACE_EXISTING);
                write(fights, f);
                write(dir.resolve("stats.json"), s);
            } catch (IOException ex) {
                GroidCinematics.LOG.error("[bosses] could not write the boss ledger to {}: {}", dir, ex.toString());
            }
        };
        if (now) w.run();
        else IO.execute(w);
    }

    private static void write(Path p, String text) throws IOException {
        Path tmp = p.resolveSibling(p.getFileName() + ".tmp");
        Files.writeString(tmp, text, StandardCharsets.UTF_8);
        try {
            Files.move(tmp, p, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException atomicUnsupported) {
            Files.move(tmp, p, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    /** The ledger in {@code dir}, else the KubeJS files migrated, else an empty one. */
    public static BossLedger open(Path dir, Path kubejsExported) {
        Path f = dir.resolve("fights.json");
        for (Path p : new Path[]{f, dir.resolve("fights.json.bak")}) {
            if (!Files.exists(p)) continue;
            try {
                BossLedger l = read(Files.readString(p, StandardCharsets.UTF_8));
                GroidCinematics.LOG.info("[bosses] {} fights from {}", l.fights.size(), p);
                return l;
            } catch (Exception ex) {
                GroidCinematics.LOG.error("[bosses] {} is unreadable ({}); trying the backup", p, ex.toString());
            }
        }
        Path oldFights = kubejsExported.resolve("boss_fights.json"), oldKills = kubejsExported.resolve("boss_kills.json");
        if (Files.exists(oldFights) || Files.exists(oldKills)) {
            try {
                BossLedger l = migrate(Files.exists(oldFights) ? Files.readString(oldFights, StandardCharsets.UTF_8) : null,
                        Files.exists(oldKills) ? Files.readString(oldKills, StandardCharsets.UTF_8) : null);
                l.version = 1;
                GroidCinematics.LOG.info("[bosses] migrated {} fights and {} players' kill counts from {}", l.fights.size(), l.legacy.size(), kubejsExported);
                return l;
            } catch (Exception ex) {
                GroidCinematics.LOG.error("[bosses] could not read the KubeJS boss files in {}: {}", kubejsExported, ex.toString());
            }
        }
        return new BossLedger();
    }
}
