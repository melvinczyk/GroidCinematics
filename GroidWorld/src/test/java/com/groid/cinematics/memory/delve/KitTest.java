package com.groid.cinematics.memory.delve;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** docs/delve/KITS.md: every kit and evolution item is a real pack item (gear.json or curios.json, from the pack's own dumps), the signature weapon starts at tier 1-2 and ends at tier 3 at most, and each class has two variants. */
class KitTest {
    private static JsonObject res(String f) throws Exception {
        try (var in = KitTest.class.getResourceAsStream("/data/groidcinematics/memory/delve/" + f)) {
            return JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }

    @Test
    void kitsUseRealPackItemsAndStayBalanced() throws Exception {
        Map<String, Integer> tier = new HashMap<>();
        for (String k : new String[]{"weapons", "armor"}) res("gear.json").getAsJsonArray(k).forEach(e -> tier.put(e.getAsJsonObject().get("id").getAsString(), e.getAsJsonObject().get("tier").getAsInt()));
        Set<String> curios = new HashSet<>();
        res("curios.json").getAsJsonArray("curios").forEach(e -> curios.add(e.getAsJsonObject().get("id").getAsString()));
        res("classes.json").getAsJsonArray("classes").forEach(e -> {
            JsonObject c = e.getAsJsonObject();
            String id = c.get("id").getAsString();
            JsonObject kit = c.getAsJsonObject("kit");
            String sig = kit.getAsJsonArray("items").get(0).getAsString();
            assertTrue(tier.containsKey(sig), id + ": signature " + sig + " is not in the gear pool");
            int last = tier.get(sig);
            assertTrue(last <= 2, id + ": signature starts above tier 2");
            for (var ev : c.getAsJsonArray("evolve")) {
                String it = ev.getAsString();
                assertTrue(tier.containsKey(it), id + ": evolution " + it + " is not in the gear pool");
                assertTrue(tier.get(it) >= last && tier.get(it) <= 3, id + ": evolution " + it + " breaks the tier curve");
                last = tier.get(it);
            }
            assertEquals(2, c.getAsJsonArray("evolve").size(), id + " needs two evolutions");
            if (kit.has("curios")) kit.getAsJsonArray("curios").forEach(k -> assertTrue(curios.contains(k.getAsString()), id + ": " + k + " is not in curios.json"));
            for (String slot : new String[]{"head", "chest", "legs", "feet"}) assertTrue(kit.has(slot), id + " lacks " + slot);
        });
    }

    @Test
    void everyClassHasTwoVariants() {
        for (Classes.Cls c : Classes.all()) {
            if (!c.parent().isEmpty()) continue;
            long n = Classes.all().stream().filter(v -> v.parent().equals(c.id())).count();
            assertEquals(2, n, c.id() + " should have two variants");
        }
        assertTrue(Classes.all().size() >= 30);
    }
}
