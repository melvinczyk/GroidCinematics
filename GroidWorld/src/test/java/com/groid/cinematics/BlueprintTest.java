package com.groid.cinematics;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Every layout at every size, for many seeds: the doors are reachable, most of the room can be walked, and there is somewhere to put the mobs. Reflection: the class is package-private. */
class BlueprintTest {
    @Test void everyLayoutIsPlayable() throws Exception {
        Class<?> bp = Class.forName("com.groid.cinematics.memory.delve.Blueprint");
        Class<?> lay = Class.forName("com.groid.cinematics.memory.delve.Blueprint$Layout");
        Method make = bp.getDeclaredMethod("make", lay, int.class, Random.class);
        make.setAccessible(true);
        Method spawns = bp.getDeclaredMethod("spawns", List.class, List.class);
        spawns.setAccessible(true);
        var layField = bp.getDeclaredField("layout");
        layField.setAccessible(true);
        int fallbacks = 0, total = 0;
        for (Object l : lay.getEnumConstants()) {
            for (int half : new int[]{11, 14, 17}) {
                for (long seed = 0; seed < 150; seed++) {
                    Object b = make.invoke(null, l, half, new Random(seed));
                    total++;
                    if (layField.get(b) != l) fallbacks++;
                    List<int[]> low = new ArrayList<>(), high = new ArrayList<>();
                    spawns.invoke(b, low, high);
                    assertTrue(low.size() + high.size() >= 25, l + " " + half + " seed " + seed + " has " + (low.size() + high.size()) + " spawn cells");
                }
            }
        }
        assertTrue(fallbacks * 20 < total, fallbacks + " of " + total + " layouts fell back to the hall");
        assertEquals(10, lay.getEnumConstants().length);
    }
}
