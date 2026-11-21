package com.groid.cinematics.memory.delve;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertTrue;

/** docs/delve/KEEPERS.md, "Halls": every dungeon's keeper hall is measured to hold the Dungeon Guardian (4.5 wide, 12 high, its moves), or the floor builder quietly picks another boss. */
class KeeperHallTest {
    private static final double WIDTH = 4.5, HEIGHT = 12.0;                        // LabEntities.DUNGEON_GUARDIAN

    @Test
    void everyKeeperHallHoldsItsKeeper() throws Exception {
        try (var in = KeeperHallTest.class.getResourceAsStream("/data/groidcinematics/memory/delve/themes.json")) {
            JsonObject root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
            for (var e : root.getAsJsonArray("themes")) {
                JsonObject t = e.getAsJsonObject();
                String id = t.get("id").getAsString();
                if (!t.has("keeper_room")) continue;
                String piece = t.get("keeper_room").getAsString();
                String template = null;
                for (var r : t.getAsJsonArray("rooms")) if (r.getAsJsonObject().get("id").getAsString().equals(piece)) template = r.getAsJsonObject().get("template").getAsString();
                if (template == null) continue;                                       // a set whose keeper room is a plain piece id (Toxic's lab)
                Arena.Space room = Arena.space(template);
                Encounters.Variant v = Encounters.variant("guardian_" + id);
                assertTrue(v != null, id + " has a keeper");
                List<Encounters.Move> moves = new ArrayList<>(v.moves());
                for (Encounters.Phase f : v.phases()) moves.addAll(f.moves());
                assertTrue(Arena.fits(v.tier(), WIDTH, HEIGHT, moves, room), id + ": the keeper does not fit " + template + " (clear " + room.clear() + ", head " + room.head()
                        + "; needs " + Arena.needClear(v.tier(), WIDTH, moves) + " and " + Arena.needHead(v.tier(), HEIGHT) + ")");
            }
        }
    }
}
