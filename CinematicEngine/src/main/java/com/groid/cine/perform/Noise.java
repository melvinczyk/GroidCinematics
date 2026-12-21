package com.groid.cine.perform;

/**
 * Smooth noise as a pure function of time and a seed: value noise with a quintic fade, two octaves (a slow drift and a quicker flutter, as
 * BBS2's wind and NarrativeCraft's shake layer them). -1..1, never the same twice on the beat, the same on every screen.
 */
public final class Noise {
    private Noise() {}

    /** One octave at {@code x} (in cycles), -1..1. */
    public static float value(double x, long seed) {
        long i = (long) Math.floor(x);
        double f = x - i;
        double u = f * f * f * (f * (f * 6 - 15) + 10);
        float a = Gaze.unit(seed, (int) i) * 2F - 1F, b = Gaze.unit(seed, (int) (i + 1)) * 2F - 1F;
        return (float) (a + (b - a) * u);
    }

    /** Two octaves, {@code rate} cycles a second at {@code time} ticks: the slow one two thirds of it, the quick one (2.7x) the rest. */
    public static float smooth(float time, long seed, float rate) {
        double x = time / 20.0 * rate;
        return value(x, seed) * 0.67F + value(x * 2.7 + 17.3, seed ^ 0x5DEECE66DL) * 0.33F;
    }
}
