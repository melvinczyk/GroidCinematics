package com.groid.cinematics.cinema.perform;

import net.minecraft.util.Mth;

/**
 * How a keyed value travels INTO a key from the one before it. {@link #SPLINE} flows on through the keys (a monotone cubic: no
 * stop at every key, no overshoot), which is what makes a gesture read as one motion; the others are local shapes for moves
 * that should punch, settle or wait.
 */
public enum Ease {
    /** Continuous velocity through the keys (the default). */
    SPLINE,
    LINEAR,
    /** Starts slow, ends fast (a wind-up). */
    IN,
    /** Starts fast, ends slow (a throw, a settle). */
    OUT,
    /** Slow, fast, slow. */
    INOUT,
    /** Explosive: nearly all of the move in the first fifth, then it settles (a blow, a flare of wings). */
    SNAP,
    /** Overshoots the key by a tenth and settles back. */
    BACK,
    /** Stays at the previous value until the key, then is there. */
    HOLD;

    /** The local shape for a segment, {@code u} 0..1. SPLINE is handled by the track. */
    public float shape(float u) {
        u = Mth.clamp(u, 0F, 1F);
        return switch (this) {
            case SPLINE, LINEAR -> u;
            case IN -> u * u * u;
            case OUT -> 1F - (1F - u) * (1F - u) * (1F - u);
            case INOUT -> u * u * (3F - 2F * u);
            case SNAP -> 1F - (float) Math.pow(1F - u, 5);
            case BACK -> {
                float c1 = 1.2F, c3 = c1 + 1F, v = u - 1F;
                yield 1F + c3 * v * v * v + c1 * v * v;
            }
            case HOLD -> u >= 1F ? 1F : 0F;
        };
    }
}
