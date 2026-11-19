package com.groid.cinematics.memory.delve;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** docs/delve/UPGRADES.md: every base class has three chained paths of four talents, ranks come from XP, points are spent and given back, and no path breaks the caps. */
class TalentTest {
    @Test
    void everyBaseClassHasThreePathsOfFour() {
        for (Classes.Cls c : Classes.all()) {
            if (!c.parent().isEmpty()) continue;
            var paths = Talents.paths(c.id());
            assertEquals(3, paths.size(), c.id() + " paths");
            for (String p : paths) {
                var chain = Talents.of(c).stream().filter(t -> t.path().equals(p)).toList();
                assertEquals(4, chain.size(), c.id() + "/" + p);
                for (int i = 0; i < 4; i++) {
                    assertEquals(i + 1, chain.get(i).tier());
                    assertEquals(i + 1, chain.get(i).cost());
                    assertEquals(i == 0 ? "" : chain.get(i - 1).id(), chain.get(i).needs());
                    assertFalse(chain.get(i).boon().fx().isEmpty(), chain.get(i).id() + " does nothing");
                }
            }
        }
    }

    @Test
    void idsAreUniqueAndNeedsExist() {
        Set<String> ids = new HashSet<>();
        for (var t : Talents.all()) assertTrue(ids.add(t.id()), "duplicate " + t.id());
        for (var t : Talents.all()) assertTrue(t.needs().isEmpty() || ids.contains(t.needs()), t.id() + " needs " + t.needs());
    }

    @Test
    void ranksComeFromXpAndPointsAreSpentAndReturned() {
        assertEquals(0, Talents.rank(0));
        assertEquals(1, Talents.rank(Talents.xpFor(1)));
        assertEquals(Talents.maxRank(), Talents.rank(1_000_000));
        assertEquals(10, Talents.maxRank());
        Remembrance.Record r = new Remembrance.Record();
        var first = Talents.of("warrior_bastion_1");
        assertFalse(Talents.buy(r, first), "no points yet");
        r.add(Talents.XP + "warrior", Talents.xpFor(3));                                   // rank 3: three points
        assertEquals(3, Talents.points(r, "warrior"));
        assertFalse(Talents.buy(r, Talents.of("warrior_bastion_2")), "a talent needs the one before it");
        assertTrue(Talents.buy(r, first));
        assertTrue(Talents.buy(r, Talents.of("warrior_bastion_2")));
        assertEquals(0, Talents.points(r, "warrior"));
        assertFalse(Talents.buy(r, Talents.of("warrior_bastion_3")), "the third costs 3 and none are left");
        assertEquals(2, Talents.respec(r, "warrior"));
        assertEquals(3, Talents.points(r, "warrior"));
    }

    @Test
    void aWholePathStaysInsideTheBudget() {
        for (Classes.Cls c : Classes.all()) {
            if (!c.parent().isEmpty()) continue;
            for (String p : Talents.paths(c.id())) {
                Map<String, Double> sum = new HashMap<>();
                for (var t : Talents.of(c)) if (t.path().equals(p)) for (Boon.Effect e : t.boon().fx()) {
                    String key = e.t().equals("attr") ? e.attr() : e.t();
                    sum.merge(key, e.t().equals("crit") ? e.chance() : e.v(), Double::sum);
                }
                String w = c.id() + "/" + p + " ";
                assertTrue(sum.getOrDefault("lifesteal", 0.0) <= 0.16, w + "life steal");
                assertTrue(sum.getOrDefault("thorns", 0.0) <= 0.5, w + "thorns");
                assertTrue(sum.getOrDefault("taken_mult", 0.0) >= -0.22, w + "damage taken");
                assertTrue(sum.getOrDefault("crit", 0.0) <= 0.30, w + "crit chance");
                assertTrue(sum.getOrDefault("minecraft:generic.max_health", 0.0) <= 12, w + "health");
                assertTrue(sum.getOrDefault("minecraft:generic.attack_damage", 0.0) <= 0.16, w + "damage");
                assertTrue(sum.getOrDefault("minecraft:generic.movement_speed", 0.0) <= 0.16, w + "speed");
                assertTrue(sum.getOrDefault("minecraft:generic.armor", 0.0) <= 6, w + "armor");
            }
        }
    }

    @Test
    void hallLinesChainAndEveryRankIsAnUnlock() {
        Set<String> ids = new HashSet<>();
        Remembrance.unlocks().forEach(u -> ids.add(u.id()));
        for (Upgrades.Line l : Upgrades.LINES) for (int i = 1; i <= l.max(); i++) assertTrue(ids.contains(l.id() + "_" + i), l.id() + "_" + i);
        assertEquals(2, Upgrades.rank(Set.of("hardy_1", "hardy_2", "hardy_4"), "hardy"), "ranks count in a chain");
    }
}
