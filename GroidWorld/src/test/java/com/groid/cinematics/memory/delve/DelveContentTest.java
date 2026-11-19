package com.groid.cinematics.memory.delve;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Classes and event rooms are data (docs/delve/ROGUELIKE.md §10): a typo would silently do nothing in a run. */
class DelveContentTest {
    private static final Set<String> FAMILIES = Set.of("Edge", "Guard", "Step", "Spark", "Mind", "Tide");

    @Test
    void classesLoadAndEachButTheWarriorIsAnUnlock() {
        assertTrue(Classes.all().size() >= 5, "classes.json did not load");
        Set<String> unlocks = new HashSet<>();
        for (Remembrance.Unlock u : Remembrance.unlocks()) unlocks.add(u.id());
        for (Classes.Cls c : Classes.all()) {
            assertTrue(FAMILIES.contains(c.lean()), c.id() + " leans to an unknown family " + c.lean());
            assertFalse(c.items().isEmpty(), c.id() + " has no weapon");
            assertFalse(c.passive().fx().isEmpty(), c.id() + " has no passive");
            assertTrue(c.unlock().isEmpty() || !c.parent().isEmpty() || unlocks.contains(c.unlock()), c.id() + ": no unlock " + c.unlock());
        }
        assertEquals(Classes.WARRIOR, Classes.all().get(0).id());
        assertEquals(1, Classes.open(Set.of()).size(), "only the Warrior is free");
    }

    @Test
    void eventsUseKnownVerbsAndAlwaysOfferAFreeWayOut() {
        assertTrue(Events.all().size() >= 5, "events.json did not load");
        for (Events.Event e : Events.all()) {
            assertTrue(e.options().size() >= 2 && e.options().size() <= 3, e.id() + ": two or three options");
            boolean free = false;
            for (Events.Option o : e.options()) {
                assertTrue(Events.COSTS.containsAll(o.cost().keySet()), e.id() + ": unknown cost " + o.cost().keySet());
                for (Events.Verb v : o.gain()) assertTrue(Events.GAINS.contains(v.t()), e.id() + ": unknown gain " + v.t());
                for (Events.Verb v : o.fail()) assertTrue(Events.GAINS.contains(v.t()), e.id() + ": unknown fail " + v.t());
                assertTrue(o.chance() > 0 && o.chance() <= 1, e.id() + ": chance");
                if (o.cost().isEmpty()) free = true;
            }
            assertTrue(free, e.id() + ": a player must always be able to walk away");
        }
    }

    /** Each thing has its own icon, and none is a near twin of another (two sizes of one gem, a pair of one key): a class's unlock and goal may share the class's. */
    @Test
    void iconsAreNotRepeated() {
        java.util.Map<String, String> seen = new java.util.HashMap<>();
        java.util.Set<String> classes = new HashSet<>();
        for (Classes.Cls c : Classes.all()) {
            check(seen, c.icon(), "class " + c.id());
            classes.add(c.icon());
        }
        for (Oaths.Oath o : Oaths.all()) check(seen, o.icon(), "trade-off " + o.id());
        for (Remembrance.Unlock u : Remembrance.unlocks()) if (!classes.contains(u.icon()) && !u.id().startsWith("oath_") && !u.id().matches(".*_[2-9]")) check(seen, u.icon(), "unlock " + u.id());      // the ranks of a line share its icon
        for (Deeds.Deed d : Deeds.all()) if (!classes.contains(d.icon())) check(seen, d.icon(), "goal " + d.id());
        for (Events.Event e : Events.all()) check(seen, e.icon(), "event " + e.id());
    }

    private static void check(java.util.Map<String, String> seen, String icon, String who) {
        assertFalse(icon.isEmpty(), who + " has no icon");
        assertFalse(icon.contains("rune"), who + ": a rune means a boon, and the colours look alike at this size");
        String stem = icon.replaceAll("_?(small|big)?[0-9]*$", "");
        String was = seen.put(stem, who);
        assertTrue(was == null, who + " looks like " + was + " (" + icon + ")");
    }
}
