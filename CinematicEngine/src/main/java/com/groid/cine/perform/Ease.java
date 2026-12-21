package com.groid.cine.perform;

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
    HOLD,
    /** Springs past the key and rings down onto it (BBS2's elastic: a pop, a boing). */
    ELASTIC,
    /** Drops onto the key and bounces (a landing, something set down hard). */
    BOUNCE;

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
            case ELASTIC -> u <= 0 ? 0F : u >= 1 ? 1F : (float) (Math.pow(2, -10 * u) * Math.sin((u * 10 - 0.75) * 2 * Math.PI / 3) + 1);
            case BOUNCE -> 1F - (float) (Math.abs(Math.cos(4.5 * Math.PI * u)) * Math.exp(-5 * u)) * (1F - u);
        };
    }

    /**
     * BBS2's motion shift: the time into a move skewed without changing the move's shape ({@code shift} -0.4..0.4: + holds back and lands
     * late, a wind-up; - goes early and settles long). Monotone: f(0.5 + shift) = 0.5.
     */
    public static float shifted(float u, float shift) {
        u = Mth.clamp(u, 0F, 1F);
        float c = Mth.clamp(0.5F + shift, 0.08F, 0.92F);
        double p = Math.log(0.5) / Math.log(c);
        return (float) Math.pow(u, p);
    }
}
