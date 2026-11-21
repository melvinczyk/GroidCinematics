package com.groid.cinematics.added.beast;

import com.google.common.collect.MapMaker;
import java.util.Collections;
import java.util.Map;
import java.util.Set;

/**
 * GROID: per-entity state for the beast engine. Keyed by the entity <b>object</b>, weakly, and safe for two threads.
 * <p>
 * {@code Entity.equals} and {@code hashCode} compare the network id, and in single player the client's copy of a mob has the server's id: a plain
 * {@code WeakHashMap<Entity, ...>} gave both sides one shared entry. {@link BeastGait}'s last-position slot was written by the server, then read by
 * the client against its own interpolated (lagging) position, so a beast walking forward measured as backing up: it played its back-step pinned at
 * 0.4x (a glide), and the clip flipped every tick between the server's choice and the client's (a stutter). Both threads also wrote one unsynchronised
 * map. {@link MapMaker#weakKeys()} compares keys by identity and is concurrent. docs/MOB_ART.md, pitfall 24.
 */
public final class BeastMaps {
    private BeastMaps() {}

    public static <K, V> Map<K, V> weak() {
        return new MapMaker().weakKeys().concurrencyLevel(2).makeMap();
    }

    public static <K> Set<K> weakSet() {
        return Collections.newSetFromMap(weak());
    }
}
