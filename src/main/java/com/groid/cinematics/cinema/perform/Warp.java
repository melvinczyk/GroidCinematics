package com.groid.cinematics.cinema.perform;

import java.util.ArrayList;
import java.util.List;

/**
 * Slow motion: the scene's clock mapped onto the actors' clock, as ReplayMod's time keyframes map the camera path onto the replay. Keys of
 * (scene time, speed); between keys the speed runs straight from one to the next, and the actors' time is its integral, so a ramp from full
 * speed into a crawl and back out is one continuous motion with no jump. Before the first key the speed is the first key's.
 *
 * <pre>
 * Warp w = Warp.of(0).key(10, 1).key(14, 0.1F).key(30, 0.1F).key(34, 1);  // actors' time = w.at(sceneTime)
 * </pre>
 */
public final class Warp {
    private final float origin;
    private final List<float[]> keys = new ArrayList<>();

    private Warp(float origin) {
        this.origin = origin;
    }

    /** A warp whose actors' clock equals the scene's at {@code origin}. */
    public static Warp of(float origin) {
        return new Warp(origin);
    }

    /** At scene time {@code t} the actors run at {@code speed} (1 real time, 0.1 a tenth, 0 frozen). Keys in order. */
    public Warp key(float t, float speed) {
        keys.add(new float[]{t, speed});
        return this;
    }

    public float speed(float t) {
        int n = keys.size();
        if (n == 0) return 1;
        if (t <= keys.get(0)[0]) return keys.get(0)[1];
        for (int i = 0; i < n - 1; i++) {
            float[] a = keys.get(i), b = keys.get(i + 1);
            if (t <= b[0]) return a[1] + (b[1] - a[1]) * (t - a[0]) / Math.max(1e-4F, b[0] - a[0]);
        }
        return keys.get(n - 1)[1];
    }

    /** The actors' time at scene time {@code t}. */
    public float at(float t) {
        return origin + integral(origin, t);
    }

    /** The speed integrated from {@code a} to {@code b} (negative if b is before a). */
    private float integral(float a, float b) {
        if (b < a) return -integral(b, a);
        // the breakpoints between a and b: the speed is linear between them, so each piece is a trapezoid
        float sum = 0, x = a;
        for (float[] k : keys) {
            if (k[0] <= x) continue;
            if (k[0] >= b) break;
            sum += (speed(x) + speed(k[0])) * 0.5F * (k[0] - x);
            x = k[0];
        }
        return sum + (speed(x) + speed(b)) * 0.5F * (b - x);
    }
}
