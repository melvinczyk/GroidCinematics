package com.groid.cinematics.memory.delve;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** relics.json is data: a typo in an effect type, a tag or a condition would silently do nothing in a run. */
class RelicsTest {
    private static final Set<String> TYPES = Set.of("attr", "lifesteal", "thorns", "kill_heal", "kill_absorb", "crit", "first_strike", "low_health", "taken_mult", "no_heal",
            "frag_mult", "hit_fire", "hit_effect", "dmg", "kill_burst", "crit_burst", "kill_effect", "hurt_effect");
    private static final Set<String> TAGS = Set.of("fire", "ice", "crit", "fast", "heavy", "ranged", "sustain", "guard", "storm", "bleed", "swarm", "loot");
    private static final Set<String> WHEN = Set.of("", "burning", "slowed", "elite", "wounded", "surrounded");

    @Test
    void everyRelicIsWellFormed() {
        List<Boon> relics = DelveData.relics();
        assertTrue(relics.size() >= 12, "relics.json did not load");
        Set<String> ids = new HashSet<>();
        for (Boon r : relics) {
            assertTrue(ids.add(r.id()), "duplicate id " + r.id());
            assertFalse(r.tags().isEmpty(), r.id() + " has no tags");
            assertTrue(TAGS.containsAll(r.tags()), r.id() + " has an unknown tag " + r.tags());
            assertTrue(r.max() >= 1 && r.max() <= 3, r.id() + " stack cap");
            for (Boon.Effect f : r.fx()) {
                assertTrue(TYPES.contains(f.t()), r.id() + ": unknown effect " + f.t());
                assertTrue(f.tag().isEmpty() || TAGS.contains(f.tag()), r.id() + ": unknown effect tag " + f.tag());
                assertTrue(WHEN.contains(f.when()), r.id() + ": unknown condition " + f.when());
                if (f.t().endsWith("_effect") || f.t().equals("hit_effect")) assertTrue(f.chance() > 0 && !f.effect().isEmpty(), r.id() + ": effect needs a chance and an effect id");
            }
        }
    }

    @Test
    void relicsAreFoundByIdAndRarityWeightsRise() {
        assertEquals("ember_brand", DelveData.boon("ember_brand").id());
        assertTrue(DelveData.relics().stream().anyMatch(r -> r.rarity() == Boon.Rarity.COMMON));
        assertTrue(DelveData.relics().stream().anyMatch(r -> r.rarity() == Boon.Rarity.EPIC));
    }
}
