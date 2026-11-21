package com.groid.cinematics.memory.delve;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.util.RandomSource;
import org.junit.jupiter.api.Test;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The dungeon tree, the Descents and the Portal (docs/delve/PROGRESSION.md sections 4 and 7), over the shipped themes.json. */
class DescentTest {
    private static List<Descents.Node> tree() {
        try (var in = DescentTest.class.getResourceAsStream("/data/groidcinematics/memory/delve/themes.json")) {
            JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            return Descents.tree(root);
        } catch (Exception e) {
            throw new AssertionError(e);
        }
    }

    @Test
    void theTreeIsSoundAndEveryDungeonHasABossOnEveryFloor() {
        List<Descents.Node> t = tree();
        assertEquals(11, t.size());
        assertTrue(Descents.sound(t), "no orphan and no cycle");
        assertFalse(Descents.roots(t).isEmpty(), "some dungeons open at the start");
        for (Descents.Node n : t) {
            assertTrue(n.power() >= 1, n.id());
            assertTrue(n.maxDescent() >= 2, n.id() + " has at least Descents 1 and 2");
            for (int d = 1; d <= n.maxDescent(); d++) {
                Descents.Descent x = n.descents().get(d - 1);
                assertEquals(Descents.floors(d), x.floors(), n.id() + " Descent " + d + " floors");
                assertEquals(x.floors(), x.ladder().size(), n.id() + " Descent " + d + ": a boss on every floor");
                assertEquals("final", x.ladder().get(2), n.id() + ": the floor 3 boss is the keystone");
            }
            if (n.maxDescent() >= 3) assertEquals("keeper", n.descents().get(2).ladder().get(4), n.id() + ": Descent 3 ends on Zaevorath");
            assertEquals(n.parent() == null ? 1.0 : Descents.node(t, n.parent()).power() + 0.15, n.power(), 1e-9, n.id() + ": power rises a step a level");
        }
    }

    @Test
    void aKeystoneKillAttunesOpensChildrenAndTheNextDescent() {
        List<Descents.Node> t = tree();
        Remembrance.Record r = new Remembrance.Record();
        assertTrue(Descents.open(t, r, "frozen"));
        assertFalse(Descents.open(t, r, "copper"), "a child waits for its parent's keystone");
        assertFalse(Descents.attuned(r, "frozen"));
        assertEquals(1, Descents.highest(t, r, "frozen"));
        assertEquals(0, Descents.highest(t, r, "copper"), "a locked dungeon has no Descent");
        List<String> news = Descents.record(t, r, "frozen", 1, true, false);
        assertTrue(Descents.attuned(r, "frozen"));
        assertTrue(Descents.open(t, r, "copper") && Descents.open(t, r, "toxic"));
        assertFalse(Descents.open(t, r, "magnetic"), "a grandchild needs its parent beaten too");
        assertEquals(2, Descents.highest(t, r, "frozen"));
        assertEquals(1, Descents.highest(t, r, "copper"));
        assertTrue(news.stream().anyMatch(s -> s.contains("copper")) && news.stream().anyMatch(s -> s.contains("Descent 2")), news.toString());
        assertEquals(1, r.count("cleared.frozen.1"), "the record key");
        assertTrue(Descents.record(t, r, "frozen", 1, true, false).isEmpty(), "a later kill unlocks nothing new");
        Descents.record(t, r, "frozen", 2, true, false);
        assertEquals(3, Descents.highest(t, r, "frozen"));
        Descents.record(t, r, "frozen", 3, true, false);
        assertEquals(3, Descents.highest(t, r, "frozen"), "there is no Descent 4");
        assertFalse(Descents.mastered(r, "frozen"));
        List<String> m = Descents.record(t, r, "frozen", 3, true, true);
        assertTrue(Descents.mastered(r, "frozen") && Descents.endlessOpen(r, "frozen"));
        assertTrue(m.contains("Endless opens"));
        assertEquals(1, r.count("keeper.frozen"));
    }

    @Test
    void everyDungeonReachesDescentThree() {
        List<Descents.Node> t = tree();
        Remembrance.Record r = new Remembrance.Record();
        Descents.unlock(t, r, "dwemer", 3);
        assertEquals(3, Descents.highest(t, r, "dwemer"), "Dwemer has its keeper (the Boiler Hall)");
        assertEquals(4, Descents.floors(Descents.node(t, "dwemer"), 2));
        assertEquals(5, Descents.floors(null, 3), "no table: the default");
    }

    @Test
    void endlessKeepsTheBestFloor() {
        Remembrance.Record r = new Remembrance.Record();
        Descents.endless(r, "tomb", 7);
        Descents.endless(r, "tomb", 4);
        assertEquals(7, r.count(Descents.endlessKey("tomb")));
        Descents.endless(r, "tomb", 9);
        assertEquals(9, r.count("endless.tomb"));
    }

    @Test
    void theDevUnlockOpensAnyDungeon() {
        List<Descents.Node> t = tree();
        Remembrance.Record r = new Remembrance.Record();
        Descents.unlock(t, r, "archaion", 1);
        assertTrue(Descents.open(t, r, "archaion"), "its parents are attuned");
        assertTrue(Descents.attuned(r, "stone_labyrinth") && Descents.attuned(r, "asterion"));
        assertFalse(Descents.attuned(r, "archaion"), "open but not beaten: a Portal dungeon");
        Descents.unlock(t, r, "archaion", 3);
        assertEquals(3, Descents.highest(t, r, "archaion"));
        for (Descents.Node n : t) {
            Descents.unlock(t, r, n.id(), 1);
            assertTrue(Descents.open(t, r, n.id()), n.id());
        }
    }

    /** The Portal (decided 2026-11-19): 60% of the weight on dungeons not yet beaten, the rest on beaten ones, completed ones included. */
    @Test
    void thePortalWeighsUnbeatenDungeonsSixtyPercent() {
        List<Descents.Node> t = tree();
        Remembrance.Record r = new Remembrance.Record();
        Descents.record(t, r, "frozen", 1, true, false);
        Descents.record(t, r, "tomb", 1, true, false);
        List<String> owned = List.of("frozen", "tomb", "stone_labyrinth", "copper", "toxic", "sanctum");
        RandomSource rnd = RandomSource.create(5);
        Map<String, Integer> hits = new HashMap<>();
        int n = 40000;
        for (int i = 0; i < n; i++) hits.merge(Descents.portalPick(owned, r, rnd), 1, Integer::sum);
        int unbeaten = 0;
        for (String s : List.of("stone_labyrinth", "copper", "toxic", "sanctum")) unbeaten += hits.getOrDefault(s, 0);
        assertEquals(0.6, unbeaten / (double) n, 0.015, "60% on the dungeons you have not beaten");
        assertTrue(hits.get("frozen") > 0 && hits.get("tomb") > 0, "beaten ones stay in the pool");
        assertEquals(0.15, hits.get("copper") / (double) n, 0.015, "split evenly among the unbeaten");
        assertEquals(0.2, hits.get("frozen") / (double) n, 0.015, "and among the beaten");
        List<String> allBeaten = new ArrayList<>(List.of("frozen", "tomb"));
        for (int i = 0; i < 50; i++) assertTrue(allBeaten.contains(Descents.portalPick(allBeaten, r, rnd)), "with nothing unbeaten the whole weight goes to the beaten");
        assertEquals("copper", Descents.portalPick(List.of("copper"), r, rnd));
        assertNull(Descents.portalPick(List.of(), r, rnd));
        assertNotNull(Descents.node(t, "copper"));
    }

    @Test
    void anAttunedPortalPickRunsAtTheHighestDescent() {
        List<Descents.Node> t = tree();
        Remembrance.Record r = new Remembrance.Record();
        Descents.record(t, r, "tomb", 1, true, false);
        assertEquals(2, Descents.highest(t, r, "tomb"));
        Descents.record(t, r, "tomb", 2, true, false);
        assertEquals(3, Descents.highest(t, r, "tomb"), "decided 2026-11-19: the highest Descent opened");
        assertEquals(1, Descents.highest(t, r, "frozen"), "an unbeaten dungeon starts at Descent 1");
    }

    @Test
    void theRecordSurvivesSaving() {
        List<Descents.Node> t = tree();
        Remembrance.Record r = new Remembrance.Record();
        Descents.record(t, r, "frozen", 1, true, false);
        Descents.endless(r, "frozen", 6);
        Remembrance.Record back = Remembrance.Record.load(r.save());
        assertTrue(Descents.attuned(back, "frozen"));
        assertEquals(6, back.count("endless.frozen"));
        assertEquals(2, Descents.highest(t, back, "frozen"));
    }

    /** The Dungeon Guardian is every dungeon's keeper (floor 5): one per set, never in a roster's boss list, so no earlier floor can draw it. */
    @Test
    void everyDungeonHasAKeeperAndNoRosterDrawsItEarly() throws Exception {
        try (var in = DescentTest.class.getResourceAsStream("/data/groidcinematics/memory/delve/encounters.json")) {
            JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            java.util.Set<String> variants = new java.util.HashSet<>();
            for (var e : root.getAsJsonArray("variants")) variants.add(e.getAsJsonObject().get("id").getAsString());
            for (Descents.Node n : tree()) {
                assertTrue(variants.contains("guardian_" + n.id()), n.id() + " has a keeper");
                JsonObject ros = root.getAsJsonObject("rosters").getAsJsonObject(n.id());
                for (var b : ros.getAsJsonArray("bosses")) assertFalse(Encounters.keeper(b.getAsString()), n.id() + ": the keeper is not a plain boss");
                for (var b : ros.getAsJsonArray("guardians")) assertFalse(Encounters.keeper(b.getAsString()), n.id() + ": the keeper is not a guardian");
            }
        }
    }
}
