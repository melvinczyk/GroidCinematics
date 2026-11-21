package com.groid.cinematics;

import com.groid.cinematics.boss.BossLedger;
import com.groid.cinematics.boss.BossRules;
import com.groid.cinematics.boss.Fight;
import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BossLedgerTest {
    private static final UUID A = UUID.fromString("00000000-0000-4000-8000-00000000000a"), B = UUID.fromString("00000000-0000-4000-8000-00000000000b"),
            C = UUID.fromString("00000000-0000-4000-8000-00000000000c");
    private static final BossLedger.Catalogue CAT = new BossLedger.Catalogue() {
        @Override
        public int tier(String boss) {
            return boss.endsWith("mini") ? 0 : boss.endsWith("mythic") ? 5 : 1;
        }

        @Override
        public String name(String boss) {
            return boss;
        }
    };

    private static Fight kill(String boss, long start, long ms, String finisher, Object... hits) {
        Fight f = new Fight(boss, start);
        f.end = start + ms;
        f.killed = true;
        f.maxHealth = 1000;
        f.finisher = finisher;
        for (int i = 0; i < hits.length; i += 3) f.hit((UUID) hits[i], (String) hits[i + 1]).damage = ((Number) hits[i + 2]).doubleValue();
        return f;
    }

    private static List<String> names(List<Fight.Hit> hs) {
        return hs.stream().map(h -> h.name).toList();
    }

    @Test void aPairSplitsTheKillAboveAQuarter() {
        assertEquals(List.of("a", "b"), names(BossRules.credited(kill("x", 0, 1, "a", A, "a", 700, B, "b", 300))));
        assertEquals(List.of("a"), names(BossRules.credited(kill("x", 0, 1, "a", A, "a", 800, B, "b", 200))));
    }

    @Test void fiveEvenSharesAreFiveKills() {
        Fight f = kill("x", 0, 1, "a", A, "a", 200, B, "b", 200, C, "c", 200, UUID.randomUUID(), "d", 200, UUID.randomUUID(), "e", 200);
        assertEquals(5, BossRules.credited(f).size());
    }

    @Test void aTapBelowTheFloorIsNotAFighter() {
        Fight f = kill("x", 0, 1, "a", A, "a", 960, B, "b", 10);
        assertEquals(List.of("a"), names(BossRules.fighters(f)));
        assertTrue(BossRules.solo(f));
        f.env = 100;                                                                                   // the world took a tenth: no longer 95% theirs
        assertFalse(BossRules.solo(f));
    }

    @Test void anAbandonedFightCountsForNobody() {
        Fight f = kill("x", 0, 1, null, A, "a", 500);
        f.killed = false;
        assertTrue(BossRules.credited(f).isEmpty());
        BossLedger l = new BossLedger();
        l.add(f);
        assertEquals(1, l.summary(CAT).bosses().get("x").abandoned);
        assertEquals(0, l.summary(CAT).bosses().get("x").kills);
    }

    @Test void recordsScoreFirstBloodAndBadges() {
        BossLedger l = new BossLedger();
        l.add(kill("x_mythic", 1000, 90_000, "a", A, "a", 1000));
        l.add(kill("x_mythic", 200_000, 60_000, "b", B, "b", 1000));
        l.add(kill("y_mini", 300_000, 5_000, "a", A, "a", 600, B, "b", 400));
        BossLedger.Summary s = l.summary(CAT);
        assertEquals(List.of(A), s.bosses().get("x_mythic").pioneers);
        assertEquals(List.of(B, A), s.bosses().get("x_mythic").soloists());                             // b's 60 s beats a's 90 s
        assertEquals(1, s.players().get(B).records);
        assertEquals(0, s.players().get(A).records);
        assertEquals(1, s.players().get(A).stars[5]);                                                   // badges still count every boss beaten
        assertEquals(1, s.players().get(A).stars[0]);
        assertEquals(36, s.players().get(B).score);                                                     // only the record holder scores the boss
        assertEquals(0, s.players().get(A).score);                                                      // first blood and a shared mini kill score nothing
        assertEquals(B, s.ranked().get(0).id);
        assertEquals(1, s.ranked().get(0).rank);
    }

    @Test void fightsJsonRoundTrips() {
        BossLedger l = new BossLedger();
        Fight f = kill("x", 1000, 1234, "a", A, "a", 700.25, B, "b", 300);
        f.env = 12;
        f.hit(A, "a").deaths = 2;
        l.add(f);
        BossLedger back = BossLedger.read(l.fightsJson());
        assertEquals(l.fightsJson().replaceAll("\"saved\":\"[^\"]+\"", ""), back.fightsJson().replaceAll("\"saved\":\"[^\"]+\"", ""));
        Fight g = back.fights().get(0);
        assertEquals(1234, g.ms());
        assertEquals(2, g.of(A).deaths);
        assertEquals("a", g.finisher);
    }

    @Test void kubejsHistoryIsMigrated() {
        String fights = """
                {"twilightforest:naga": [
                  {"time": "2026-09-01T10:00:00Z", "maxHealth": 200, "totalDamage": 220, "durationSeconds": 83.4, "finisher": "a",
                   "finisherWeapon": "minecraft:stone_sword", "participants": {"a": {"damage": 200, "share": 0.91}}}]}""";
        String kills = """
                {"a": {"uuid": "00000000-0000-4000-8000-00000000000a", "bosses": {"twilightforest:naga": {"kills": 3},
                         "twilightforest:lich": {"kills": 2, "first": "2026-08-20T00:00:00Z", "last": "2026-08-21T00:00:00Z"}}},
                 "b": {"uuid": "00000000-0000-4000-8000-00000000000b", "minibosses": {"x_mini": {"kills": 1}}}}""";
        BossLedger l = BossLedger.migrate(fights, kills);
        assertEquals(1, l.fights().size());
        Fight f = l.fights().get(0);
        assertEquals(83_400, f.ms());
        assertEquals(20, f.env, 1e-9);
        BossLedger.Summary s = l.summary(CAT);
        assertEquals(1, s.bosses().get("twilightforest:naga").players.get(A).kills);                   // the log knows a: it wins over the counter
        assertEquals(2, s.bosses().get("twilightforest:lich").players.get(A).kills);                   // the log never saw the lich: the counter stands
        assertEquals(1, s.bosses().get("x_mini").players.get(B).kills);
        BossLedger back = BossLedger.read(l.fightsJson());
        assertEquals(2, back.summary(CAT).bosses().get("twilightforest:lich").players.get(A).kills);
    }

    /** The real server export, when there is one: {@code -Dgroid.export=<dir with boss_fights.json and boss_kills.json>}. */
    @Test void realExportMigrates() throws Exception {
        String dir = System.getProperty("groid.export");
        if (dir == null) return;
        Path d = Path.of(dir);
        BossLedger l = BossLedger.migrate(Files.readString(d.resolve("boss_fights.json")), Files.readString(d.resolve("boss_kills.json")));
        BossLedger.Catalogue cat = packCatalogue(d.resolve("Groid Tags.zip"));
        BossLedger.Summary s = l.summary(cat);
        System.out.println("[real] fights " + l.fights().size() + ", bosses " + s.bosses().size() + ", players " + s.players().size());
        for (var p : s.ranked())
            System.out.println("[real] #" + p.rank + " " + p.name + " score " + p.score + " kills " + p.kills + " assists " + p.assists + " bosses " + p.bosses
                    + " firsts " + p.firsts + " solos " + p.solos + " records " + p.records);
        String json = l.fightsJson();
        System.out.println("[real] fights.json " + json.length() + " bytes (was " + Files.size(d.resolve("boss_fights.json")) + " + " + Files.size(d.resolve("boss_kills.json")) + ")");
        System.out.println("[real] stats.json " + l.statsJson(cat).length() + " bytes");
        Files.writeString(Path.of(System.getProperty("java.io.tmpdir"), "groid_fights_migrated.json"), json);
        Files.writeString(Path.of(System.getProperty("java.io.tmpdir"), "groid_stats_migrated.json"), l.statsJson(cat));
        assertEquals(l.fights().size(), BossLedger.read(json).fights().size());
    }

    /** The tiers and names the Groid Tags datapack gives (beside the export as "Groid Tags.zip"), else the test's own. */
    private static BossLedger.Catalogue packCatalogue(Path zip) throws Exception {
        if (!Files.exists(zip)) return CAT;
        java.util.Map<String, Integer> tiers = new java.util.HashMap<>();
        java.util.Map<String, String> names = new java.util.HashMap<>();
        try (var z = new java.util.zip.ZipFile(zip.toFile())) {
            for (int t = 0; t <= 5; t++) {
                var en = z.getEntry("data/groid/tags/entity_types/" + (t == 0 ? "minibosses" : "bosses_tier" + t) + ".json");
                for (var v : com.google.gson.JsonParser.parseString(new String(z.getInputStream(en).readAllBytes())).getAsJsonObject().getAsJsonArray("values"))
                    tiers.put(v.isJsonObject() ? v.getAsJsonObject().get("id").getAsString() : v.getAsString(), t);
            }
            var r = z.getEntry("data/groid/groid_bosses/roster.json");
            if (r != null) for (var e : com.google.gson.JsonParser.parseString(new String(z.getInputStream(r).readAllBytes())).getAsJsonObject().getAsJsonObject("names").entrySet())
                names.put(e.getKey(), e.getValue().getAsString());
        }
        return new BossLedger.Catalogue() {
            @Override
            public int tier(String boss) {
                return tiers.getOrDefault(boss, -1);
            }

            @Override
            public String name(String boss) {
                return names.getOrDefault(boss, boss);
            }
        };
    }
}
