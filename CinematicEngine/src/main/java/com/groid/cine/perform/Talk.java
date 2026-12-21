package com.groid.cine.perform;

/**
 * A speaker moves while talking (NarrativeCraft bobs a speaker's head with noise through every line; a still head with a moving mouth
 * reads as a puppet): a drift of the head, smaller in the chest, and a nod on each stressed beat. Degrees to add, pitch (+ down), yaw,
 * roll, scaled by {@code level} 0..1 (ramp it in and out of the line; a shout is 1.5). Pure.
 */
public final class Talk {
    private Talk() {}

    /** The head: ~3 degrees of drift at level 1, and a nod (down then back) at each of {@code beats} (ticks), if any. */
    public static float[] head(float time, long seed, float level, float... beats) {
        if (level <= 0) return new float[3];
        float p = Noise.smooth(time, seed, 1.4F) * 2.6F, yw = Noise.smooth(time, seed + 1, 0.9F) * 3.4F,
                r = Noise.smooth(time, seed + 2, 0.7F) * 2.2F;
        for (float b : beats) p += nod(time - b) * 5F;
        return new float[]{p * level, yw * level, r * level};
    }

    /** The chest: a third of the head's drift, the other way round in yaw (the head leads, the chest answers). */
    public static float[] chest(float time, long seed, float level) {
        if (level <= 0) return new float[3];
        return new float[]{Noise.smooth(time - 3, seed, 1.4F) * 0.9F * level, -Noise.smooth(time - 4, seed + 1, 0.9F) * 1.1F * level,
                Noise.smooth(time - 3, seed + 2, 0.7F) * 0.8F * level};
    }

    /** A nod's shape {@code u} ticks after its beat: down quick (3 ticks), back slower, a little past (0 outside). */
    public static float nod(float u) {
        if (u < -3 || u > 12) return 0F;
        if (u < 0) return (u + 3) / 3F * 0.3F;
        if (u < 3) return 0.3F + 0.7F * u / 3F;
        float k = (u - 3) / 9F;
        return (float) (Math.cos(k * Math.PI) * 0.6 + 0.4) * (1 - k) - 0.15F * (float) Math.sin(k * Math.PI);
    }
}
