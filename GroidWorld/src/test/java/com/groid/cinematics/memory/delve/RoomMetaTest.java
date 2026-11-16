package com.groid.cinematics.memory.delve;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The rule behind docs/delve/FLOW.md: no boss in a room that cannot hold it. Every set's end rooms and arenas are measured, and held to {@link Arena}'s numbers. */
class RoomMetaTest {
    private static JsonObject json(String name) throws Exception {
        try (InputStream in = RoomMetaTest.class.getResourceAsStream("/data/groidcinematics/memory/delve/" + name)) {
            assertNotNull(in, name);
            return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }

    @Test void everyArenaHoldsWhatItIsFor() throws Exception {
        JsonObject meta = json("room_meta.json"), themes = json("themes.json");
        List<String> bad = new ArrayList<>();
        for (JsonElement te : themes.getAsJsonArray("themes")) {
            JsonObject t = te.getAsJsonObject();
            String set = t.get("id").getAsString();
            for (JsonElement re : t.getAsJsonArray("rooms")) {
                JsonObject r = re.getAsJsonObject();
                String id = r.get("id").getAsString();
                JsonObject m = meta.getAsJsonObject(r.get("template").getAsString());
                assertNotNull(m, set + "/" + id + " was never measured: run tools/room_meta.py");
                Set<String> kinds = new HashSet<>();
                if (r.has("kinds")) for (JsonElement k : r.getAsJsonArray("kinds")) kinds.add(k.getAsString());
                int clear = m.get("clear").getAsInt(), head = m.get("head").getAsInt();
                if (kinds.contains("miniboss") && (clear < Arena.MINIBOSS_CLEAR || head < Arena.MINIBOSS_HEAD)) bad.add(set + "/" + id + " is a miniboss arena with clear " + clear + " head " + head);
                if (kinds.contains("nemesis") && (clear < Arena.ROOM_CLEAR || head < Arena.ROOM_HEAD)) bad.add(set + "/" + id + " may hold an optional boss with clear " + clear + " head " + head);
                if (r.has("weight") && r.get("weight").getAsInt() > 0 && kinds.contains("combat") && clear < Arena.FIGHT_CLEAR) bad.add(set + "/" + id + " is fought in with clear " + clear);
                if (id.equals(t.get("guardian").getAsString()) && (clear < Arena.ROOM_CLEAR || head < Arena.ROOM_HEAD)) bad.add(set + "/" + id + " is the guardian's room with clear " + clear + " head " + head);
                boolean minotaur = "asterion".equals(set) || "toxic".equals(set);                   // the Minotaur fights in its own built arena: its boss room is only the gate to it; Zaevorath's lab was built for him (he never moves)
                if (t.has("boss_room") && !minotaur && id.equals(t.get("boss_room").getAsString()) && (clear < Arena.BOSS_CLEAR || head < Arena.BOSS_HEAD))
                    bad.add(set + "/" + id + " is the boss's room with clear " + clear + " head " + head);
            }
        }
        assertTrue(bad.isEmpty(), String.join("\n", bad));
    }

    /** Every set can stage its whole script: halls, fights, quiet rooms, connectors, arenas on the way on, an optional boss's room for a branch. */
    @Test void everySetHasEveryCategory() throws Exception {
        JsonObject themes = json("themes.json");
        for (JsonElement te : themes.getAsJsonArray("themes")) {
            JsonObject t = te.getAsJsonObject();
            Set<String> have = new HashSet<>();
            for (JsonElement re : t.getAsJsonArray("rooms")) {
                JsonObject r = re.getAsJsonObject();
                if (r.has("weight") && r.get("weight").getAsInt() <= 0) continue;
                if (r.has("kinds")) for (JsonElement k : r.getAsJsonArray("kinds")) have.add(k.getAsString());
            }
            for (String k : List.of("passage", "hall", "combat", "explore", "miniboss", "nemesis", "boon", "rest", "treasure"))
                assertTrue(have.contains(k), t.get("id").getAsString() + " has no room for " + k + " (has " + have + ")");
            assertFalse(t.get("guardian").getAsString().isEmpty());
        }
    }

    @Test void aBossGoesByItsBodyAndItsMoves() {
        Arena.Space court = new Arena.Space(31, 11, 900, net.minecraft.core.BlockPos.ZERO), cramped = new Arena.Space(8, 12, 700, net.minecraft.core.BlockPos.ZERO), low = new Arena.Space(40, 5, 2000, net.minecraft.core.BlockPos.ZERO);
        assertTrue(Arena.fits(Encounters.Tier.BOSS, 2.0, 4.0, List.of(Encounters.Move.NOVA), court));
        assertFalse(Arena.fits(Encounters.Tier.MINIBOSS, 1.0, 2.0, List.of(), cramped), "a big room full of pillars holds no miniboss");
        assertFalse(Arena.fits(Encounters.Tier.MINIBOSS, 1.0, 2.0, List.of(), low), "nor does a low one");
        assertFalse(Arena.fits(Encounters.Tier.BOSS, 6.0, 8.0, List.of(Encounters.Move.CHARGE), court), "a vast body needs a vast floor");
        assertTrue(Arena.needClear(Encounters.Tier.BOSS, 2.0, List.of(Encounters.Move.STORM)) >= Arena.needClear(Encounters.Tier.BOSS, 2.0, List.of()));
    }
}
