package com.groid.cinematics.memory.delve;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** docs/delve/ROGUELIKE.md: curses carry a severity and a kind and a real upside; every mastery rank opens something that exists. */
class CurseMasteryTest {
    @Test
    void cursesHaveSeverityKindAndAnUpside() {
        var curses = DelveData.curses();
        assertTrue(curses.size() >= 12, "curses did not load");
        Set<String> ids = new HashSet<>();
        Set<Boon.Rarity> sev = new HashSet<>();
        for (Boon c : curses) {
            assertTrue(ids.add(c.id()), "duplicate curse " + c.id());
            assertTrue(c.tags().size() == 1 && Set.of("toll", "hex", "edict").contains(c.tags().get(0)), c.id() + " needs one kind");
            sev.add(c.rarity());
            boolean up = false;
            for (Boon.Effect f : c.fx()) up |= f.v() > 0 && !f.t().equals("taken_mult") || f.t().equals("proc") || f.t().equals("no_heal") && c.fx().size() > 1;
            assertTrue(up, c.id() + " gives nothing for its price");
        }
        assertEquals(3, sev.size(), "minor, major and dire curses are all needed");
    }

    @Test
    void masteryOpensRealContent() {
        Set<String> unlocks = new HashSet<>();
        Remembrance.unlocks().forEach(u -> unlocks.add(u.id()));
        Set<String> grants = new HashSet<>();
        Deeds.all().forEach(d -> grants.add(d.grant()));
        for (Classes.Cls c : Classes.all()) {
            if (!c.parent().isEmpty()) {                                              // a variant opens with its class's second mastery and earns that class's counts
                assertTrue(Classes.of(c.parent()) != null && Classes.of(c.parent()).parent().isEmpty(), c.id() + " varies an unknown class");
                assertEquals("mastery_" + c.parent() + "_2", c.unlock());
                assertTrue(grants.contains(c.unlock()), c.id() + " opens with a goal nothing sets");
                continue;
            }
            assertTrue(c.mastery() != null, c.id() + " has no mastery passive");
            assertTrue(grants.contains("mastery_" + c.id() + "_1") && grants.contains("mastery_" + c.id() + "_2"), c.id() + " ranks are not granted by a goal");
            assertTrue(c.unlock().isEmpty() || unlocks.contains(c.unlock()), c.id() + " has no unlock");
            assertTrue(DelveData.boons().stream().anyMatch(b -> b.unlock().equals("mastery_" + c.id() + "_1") && b.family().equals(c.lean()) || b.unlock().equals("mastery_" + c.id() + "_1")), c.id() + " has no signature boon");
        }
        for (Boon b : DelveData.boons()) {
            if (b.unlock().isEmpty() || b.unlock().startsWith("mastery_")) continue;
            assertTrue(unlocks.contains(b.unlock()) || grants.contains(b.unlock()), b.id() + " waits on an unlock nothing gives: " + b.unlock());
        }
    }
}
