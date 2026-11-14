/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.world.entity.Entity
 */
package com.groid.cinematics.added.bestiary.beasts.client;

import java.util.Arrays;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.world.entity.Entity;

public final class Blend {
    private static final Map<Entity, float[]> WEIGHTS = new WeakHashMap<Entity, float[]>();
    private static final Map<Entity, long[]> SEEN = new WeakHashMap<Entity, long[]>();
    private static final int SLOTS = 8;

    private Blend() {
    }

    public static float of(Entity e, int slot, boolean on, float seconds) {
        float target;
        float[] w = WEIGHTS.computeIfAbsent(e, k -> {
            float[] a = new float[8];
            Arrays.fill(a, Float.NaN);
            return a;
        });
        long[] t = SEEN.computeIfAbsent(e, k -> new long[8]);
        long now = System.nanoTime();
        float f = target = on ? 1.0f : 0.0f;
        if (Float.isNaN(w[slot])) {
            w[slot] = target;
        } else {
            float dt = Math.min(0.1f, (float)(now - t[slot]) / 1.0E9f);
            float step = dt / Math.max(0.01f, seconds);
            w[slot] = w[slot] < target ? Math.min(target, w[slot] + step) : Math.max(target, w[slot] - step);
        }
        t[slot] = now;
        float x = w[slot];
        return x * x * (3.0f - 2.0f * x);
    }
}

