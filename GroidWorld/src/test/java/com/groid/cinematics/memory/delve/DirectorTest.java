package com.groid.cinematics.memory.delve;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DirectorTest {
    private static ResourceLocation id(String n) {
        return new ResourceLocation("test", n);
    }

    private static final Theme T = new Theme("t", "Test", List.of(), "s", "g", 6, List.of(
            new Theme.Family(id("grunt"), Theme.Role.MELEE, 2, 0, 10),
            new Theme.Family(id("archer"), Theme.Role.RANGED, 3, 0, 6),
            new Theme.Family(id("runner"), Theme.Role.SKIRMISHER, 3, 0, 5),
            new Theme.Family(id("ogre"), Theme.Role.BRUTE, 7, 1, 3)),
            List.of(id("boss_a"), id("boss_b")), null, id("seal"), id("bars"), null);

    /** Waves come in role order (quick foes, shooters, brutes), an elite room puts its elite in the last wave, a guardian fights alone at the end. */
    @Test void wavesHaveAShape() {
        for (long seed = 0; seed < 300; seed++) {
            RandomSource r = RandomSource.create(seed);
            Director d = new Director();
            int depth = (int) (seed % 18);
            List<List<Director.Spawn>> purge = d.purge(T, depth, false, false, false, 1, r);
            assertFalse(purge.isEmpty());
            assertTrue(purge.size() <= 4);                                                        // bigger fights (2026-11-12) come in up to four waves
            int last = -1;
            for (List<Director.Spawn> w : purge) {
                assertFalse(w.isEmpty());
                for (Director.Spawn s : w) {
                    int o = s.role() == Theme.Role.BRUTE ? 2 : s.role() == Theme.Role.RANGED || s.role() == Theme.Role.SUPPORT ? 1 : 0;
                    assertTrue(o >= last, "role order broken, seed " + seed);
                    last = o;
                    assertFalse(s.elite());
                }
            }
            List<List<Director.Spawn>> elite = d.purge(T, depth, true, false, false, 1, r);
            List<Director.Spawn> lastWave = elite.get(elite.size() - 1);
            assertTrue(lastWave.get(0).elite() && !lastWave.get(0).traits().isEmpty());
            assertEquals(1, elite.stream().flatMap(List::stream).filter(Director.Spawn::elite).count());
            List<List<Director.Spawn>> guard = d.purge(T, depth, false, true, false, 1, r);
            List<Director.Spawn> g = guard.get(guard.size() - 1);
            assertTrue(g.size() == 1 && g.get(0).guardian());
            assertFalse(g.get(0).traits().contains(Trait.WARDING), "a guardian fights alone: no warding");
            assertEquals(Director.guardianTraits(depth), g.get(0).traits().size());
            List<Director.Spawn> hunt = d.hunt(T, depth, false, r);
            assertTrue(hunt.get(0).leader() && hunt.get(0).elite());
            assertEquals(1, hunt.stream().filter(Director.Spawn::leader).count());
            assertNotNull(d.one(T, depth, 3, r));
        }
    }

    /** Traits never repeat on one foe. */
    @Test void traitsAreDistinct() {
        RandomSource r = RandomSource.create(3);
        for (int i = 0; i < 500; i++) {
            List<Trait> t = Director.traits(3, i % 2 == 0, r);
            assertEquals(3, t.stream().distinct().count());
        }
    }
}
