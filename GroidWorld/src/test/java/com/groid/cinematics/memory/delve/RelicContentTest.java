package com.groid.cinematics.memory.delve;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Relics, procs and the build web are data (docs/delve/OVERHAUL.md section 5): a typo would silently do nothing in a run, and a tag nobody pays off would be a dead end. This also checks the
 * shape of the system: every tag has things that enable it and things that pay it off, because a pile of unrelated bonuses is not a build system.
 */
class RelicContentTest {
    private static final Set<String> ON = Set.of("hit", "crit", "kill", "hurt", "dash", "art", "flask", "room_start", "room_clear", "elite_kill");
    private static final Set<String> ACT = Set.of("burst", "nova", "chain", "ignite", "chill", "shock", "bleed", "poison", "mark", "heal", "absorb", "effect", "frag", "cdr", "dash");
    private static final Set<String> WHEN = Set.of("", "burning", "slowed", "poisoned", "shocked", "bleeding", "marked", "elite", "wounded", "far", "low", "full", "shielded", "shot", "melee", "surrounded");
    private static final Set<String> TYPES = Set.of("attr", "lifesteal", "thorns", "kill_heal", "kill_absorb", "crit", "first_strike", "low_health", "taken_mult", "no_heal", "frag_mult", "hit_fire", "hit_effect", "dmg",
            "kill_burst", "crit_burst", "kill_effect", "hurt_effect", "nth_hit", "nth_fire", "elite_kill_heal", "mark", "mark_at", "hurt_nova", "crit_effect", "proc", "reaction_mult", "reaction_cdr", "flask_max", "flask_heal",
            "dash_charges", "dash_cd", "art_power", "art_cd", "ally_power", "heal_mult", "curse_power");
    private static final Set<String> TAGS = Set.of("fire", "ice", "crit", "fast", "heavy", "ranged", "sustain", "guard", "storm", "bleed", "swarm", "loot", "art", "ally");

    private static void checkEffects(Boon b) {
        for (Boon.Effect f : b.fx()) {
            assertTrue(TYPES.contains(f.t()), b.id() + ": unknown effect " + f.t());
            assertTrue(WHEN.contains(f.when()), b.id() + ": unknown condition " + f.when());
            assertTrue(f.tag().isEmpty() || f.tag().equals("relic") || TAGS.contains(f.tag()), b.id() + ": unknown tag " + f.tag());
            if (f.t().equals("proc")) {
                assertTrue(ON.contains(f.on()), b.id() + ": unknown trigger " + f.on());
                assertTrue(ACT.contains(f.act()), b.id() + ": unknown act " + f.act());
                assertTrue(f.chance() >= 0 && f.chance() <= 1, b.id() + ": chance");
                if (f.act().equals("effect")) assertFalse(f.effect().isEmpty(), b.id() + ": an effect proc needs an effect");
                if (f.act().equals("burst") || f.act().equals("nova")) assertTrue(f.v() <= 3, b.id() + ": a burst of more than 3x a blow runs away");
            }
        }
    }

    @Test
    void relicsAreWellFormedAndUnique() {
        List<Boon> rs = DelveData.relics();
        assertTrue(rs.size() >= 40, "relics.json did not load: " + rs.size());
        Set<String> ids = new HashSet<>();
        for (Boon b : DelveData.boons()) assertTrue(ids.add(b.id()), "duplicate " + b.id());
        for (Boon r : rs) {
            assertTrue(ids.add(r.id()), "duplicate " + r.id());
            assertEquals("Relic", r.family(), r.id());
            assertEquals(1, r.max(), r.id() + ": a relic is unique");
            assertFalse(r.tags().isEmpty(), r.id() + ": a relic must count for a synergy");
            assertTrue(TAGS.containsAll(r.tags()), r.id() + " has an unknown tag " + r.tags());
            checkEffects(r);
        }
    }

    @Test
    void boonsAndClassesUseKnownEffects() {
        for (Boon b : DelveData.boons()) checkEffects(b);
        for (Classes.Cls c : Classes.all()) checkEffects(c.passive());
        for (Oaths.Oath o : Oaths.all()) checkEffects(o.passive());
    }

    @Test
    void everyEvolutionIsReachable() {
        int evolutions = 0;
        for (Boon r : DelveData.relics()) {
            if (r.evolve() != null) {
                evolutions++;
                Boon into = DelveData.boon(r.evolve().into());
                assertNotNull(into, r.id() + " evolves into nothing");
                assertTrue(into.evolved(), r.id() + "'s form must be marked evolved, or it is drawn plainly");
                int carriers = 0;
                for (Boon b : DelveData.boons()) if (b.tags().contains(r.evolve().tag())) carriers += b.max();
                for (Boon b : DelveData.relics()) if (!b.evolved() && b.tags().contains(r.evolve().tag())) carriers++;
                assertTrue(carriers >= r.evolve().count() + 2, r.id() + ": too few " + r.evolve().tag() + " items to ever reach " + r.evolve().count() + " (" + carriers + ")");
            }
            if (r.evolved()) {
                boolean from = false;
                for (Boon b : DelveData.relics()) if (b.evolve() != null && b.evolve().into().equals(r.id())) from = true;
                assertTrue(from, r.id() + " is evolved from nothing: it can never be held");
            }
        }
        assertTrue(evolutions >= 4, "too few evolutions");
    }

    /** The shape of the web: every tag has at least three carriers, and each of the statuses has someone who applies it and someone who cashes it in. */
    @Test
    void everyTagAndStatusIsPartOfTheWeb() {
        Map<String, Integer> carriers = new HashMap<>();
        Map<String, Integer> appliers = new HashMap<>();
        Set<String> payoffs = new HashSet<>();
        List<Boon> all = new java.util.ArrayList<>(DelveData.boons());
        all.addAll(DelveData.relics());
        for (Boon b : all) {
            for (String t : b.tags()) carriers.merge(t, 1, Integer::sum);
            for (Boon.Effect f : b.fx()) {
                if (f.t().equals("proc") && Set.of("ignite", "chill", "shock", "bleed", "poison", "mark").contains(f.act())) appliers.merge(f.act(), 1, Integer::sum);
                if (f.t().equals("hit_fire")) appliers.merge("ignite", 1, Integer::sum);
                if (f.t().equals("mark")) appliers.merge("mark", 1, Integer::sum);
                if (f.t().equals("hit_effect") && f.effect().endsWith("slowness")) appliers.merge("chill", 1, Integer::sum);
                if (!f.when().isEmpty()) payoffs.add(f.when());
                if (f.t().equals("reaction_mult")) payoffs.add("reaction");
            }
        }
        for (String t : TAGS) assertTrue(carriers.getOrDefault(t, 0) >= 3, "tag " + t + " has only " + carriers.getOrDefault(t, 0) + " carriers");
        for (String s : List.of("ignite", "chill", "shock", "bleed", "poison", "mark")) assertTrue(appliers.getOrDefault(s, 0) >= (s.equals("poison") ? 1 : 3), "status " + s + " has too few appliers: " + appliers.getOrDefault(s, 0));
        for (String p : List.of("burning", "slowed", "bleeding", "poisoned", "marked", "reaction", "low", "shielded")) if (!p.equals("low")) assertTrue(payoffs.contains(p), "nothing pays off " + p);
    }

    /** Most relics must change a rule or carry a cost: a plain +x% is a boon's job. */
    @Test
    void relicsAreNotJustNumbers() {
        int plain = 0;
        for (Boon r : DelveData.relics()) {
            boolean rule = false;
            for (Boon.Effect f : r.fx()) if (!Set.of("attr", "frag_mult").contains(f.t())) rule = true;
            if (!rule && r.fx().size() < 2) plain++;
        }
        assertTrue(plain <= 2, plain + " relics are a single plain number");
    }

    @Test
    void reactionsNeedTwoAndArePure() {
        assertEquals("Shatter", DelveEvents.reaction(true, true, false, false, false));
        assertEquals("Overload", DelveEvents.reaction(true, false, false, true, false));
        assertEquals("Stasis", DelveEvents.reaction(false, true, false, true, false));
        assertEquals("Fester", DelveEvents.reaction(false, false, true, false, true));
        assertEquals(null, DelveEvents.reaction(true, false, false, false, false), "one status alone reacts with nothing");
        assertEquals(null, DelveEvents.reaction(false, false, false, false, false));
    }

    @Test
    void statusStacksCapAndExpire() {
        Status s = new Status();
        s.addBleed(3, 0);
        assertTrue(s.bleeding(50));
        s.addBleed(9, 50);
        assertEquals(Status.MAX, s.bleed, "stacks cap");
        assertFalse(s.bleeding(50 + Status.LASTS + 1), "it runs out");
        s.addBleed(1, 500);
        assertEquals(1, s.bleed, "stale stacks do not come back");
        s.addShock(2, 0);
        assertTrue(s.shocked(Status.LASTS));
    }

    @Test
    void damageSoftCapAndArtFloors() {
        assertEquals(3.0, DelveEvents.softCap(3.0));
        assertEquals(4.0, DelveEvents.softCap(4.0));
        assertEquals(5.0, DelveEvents.softCap(7.0), 1e-9, "past x4 a multiplier counts a third");
        assertEquals(40, Arts.artCooldown(1, -0.9), "an Art never comes round in under two seconds");
        assertEquals(280, Arts.artCooldown(14, 0));
        assertEquals(0, Arts.flaskMax(2, 0, -99), "an oath of no flasks never makes a negative count");
        assertEquals(3, Arts.flaskMax(2, 1, 0));
    }
}
