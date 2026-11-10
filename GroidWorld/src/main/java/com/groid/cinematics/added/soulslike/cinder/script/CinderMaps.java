package com.groid.cinematics.added.soulslike.cinder.script;

import java.util.HashMap;
import java.util.Map;

/** GROID: his clip tables are hundreds of {@code Map.entry} calls in one {@code Map.ofEntries}, which javac's generic inference cannot hold in memory; this takes them flat. */
public final class CinderMaps {
    private CinderMaps() {}

    public static Map<String, int[]> of(Object... keysAndValues) {
        Map<String, int[]> map = new HashMap<>();
        for (int i = 0; i < keysAndValues.length; i += 2) map.put((String) keysAndValues[i], (int[]) keysAndValues[i + 1]);
        return Map.copyOf(map);
    }
}
