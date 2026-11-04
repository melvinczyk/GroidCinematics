package com.groid.cinematics.memory.delve;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** the tagged boons in boons.json are data: a typo in an effect type, a tag or a condition would silently do nothing in a run. */
class BoonTagsTest {
    private static final Set<String> TYPES = Set.of("attr", "lifesteal", "thorns", "kill_heal", "kill_absorb", "crit", "first_strike", "low_health", "taken_mult", "no_heal",
            "frag_mult", "hit_fire", "hit_effect", "dmg", "kill_burst", "crit_burst", "kill_effect", "hurt_effect",
            "nth_hit", "nth_fire", "elite_kill_heal", "mark", "mark_at", "hurt_nova", "crit_effect",
            "proc", "reaction_mult", "reaction_cdr", "flask_max", "flask_heal", "dash_charges", "dash_cd", "art_power", "art_cd", "ally_power", "heal_mult", "curse_power");
    private static final Set<String> TAGS = Set.of("fire", "ice", "crit", "fast", "heavy", "ranged", "sustain", "guard", "storm", "bleed", "swarm", "loot", "art", "ally");
    private static final Set<String> WHEN = Set.of("", "burning", "slowed", "poisoned", "shocked", "bleeding", "marked", "elite", "wounded", "far", "low", "full", "shielded", "shot", "melee", "surrounded");

    @Test
    void everyRelicIsWellFormed() {
        List<Boon> relics = DelveData.boons().stream().filter(b -> !b.tags().isEmpty()).toList();
        assertTrue(relics.size() >= 8, "the tagged boons did not load");
        Set<String> ids = new HashSet<>();
        for (Boon r : relics) {
            assertTrue(ids.add(r.id()), "duplicate id " + r.id());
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
    void duoBoonsNeedTwoRealFamiliesAndLegendariesAreGated() {
        Set<String> families = new HashSet<>();
        for (Boon b : DelveData.boons()) if (!b.duo()) families.add(b.family());
        Set<String> unlocks = new HashSet<>();
        for (Remembrance.Unlock u : Remembrance.unlocks()) unlocks.add(u.id());
        int duos = 0;
        for (Boon b : DelveData.boons()) {
            if (b.duo()) {
                duos++;
                assertEquals(2, b.needs().size(), b.id() + ": a duo names two families");
                assertTrue(families.containsAll(b.needs()), b.id() + ": unknown family in " + b.needs());
                assertTrue(b.needs().contains(b.family()), b.id() + ": a duo belongs to one of its families");
            }
            assertTrue(b.gate().isEmpty() || unlocks.contains(b.gate()), b.id() + ": gated on an unknown unlock " + b.gate());
        }
        assertTrue(duos >= 5, "duo boons did not load");
        Build fresh = new Build();
        assertFalse(DelveData.boons().stream().anyMatch(b -> b.rarity() == Boon.Rarity.LEGENDARY && fresh.open(b)), "a legendary is open without the Legend unlock");
    }
}
