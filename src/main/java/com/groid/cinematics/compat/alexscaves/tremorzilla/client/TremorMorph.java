package com.groid.cinematics.compat.alexscaves.tremorzilla.client;

import java.util.HashMap;
import java.util.Map;

/**
 * Client only: a skin crossfade in progress for a boss, set by its scene each frame. The renderer draws the {@code from} look
 * and the {@code to} look over it at {@code progress}. Cleared when the scene ends.
 */
public final class TremorMorph {
    public record Morph(int from, int to, float progress) {}

    private static final Map<Integer, Morph> MORPHS = new HashMap<>();

    private TremorMorph() {}

    public static void set(int entityId, int from, int to, float progress) {
        MORPHS.put(entityId, new Morph(from, to, Math.max(0F, Math.min(1F, progress))));
    }

    public static Morph get(int entityId) {
        return MORPHS.get(entityId);
    }

    public static void clear(int entityId) {
        MORPHS.remove(entityId);
    }
}
