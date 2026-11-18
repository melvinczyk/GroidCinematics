package com.groid.cinematics.farland;

/** The far lands' arithmetic (docs/proposals/FAR_PRESSURE.md), no Minecraft: unit tested. The border is a square (the larger of |x| and |z|). */
public final class FarMath {
    private FarMath() {}

    /** Blocks past the border on the square norm: negative before it, 0 on it, positive inside the far lands. */
    public static double depth(double x, double z, double border) {
        return Math.max(Math.abs(x), Math.abs(z)) - border;
    }

    /** How hard the far lands bind a player {@code depth} blocks past the border: 0 before the ramp, 1 on the border and past it, a smooth rise between. */
    public static double strength(double depth, double ramp) {
        if (depth >= 0) return 1;
        if (ramp <= 0 || depth <= -ramp) return 0;
        double t = 1 + depth / ramp;
        return t * t * (3 - 2 * t);
    }

    /** A hard ceiling eased in by {@code t}: a value over {@code ceiling} is moved {@code t} of the way down to it. */
    public static double hard(double value, double ceiling, double t) {
        return value <= ceiling ? value : value + (ceiling - value) * t;
    }

    /** A soft curve: up to {@code knee} the value is untouched; past it each block counts for less, so it can never pass {@code knee + span}. */
    public static double soft(double value, double knee, double span) {
        if (value <= knee || span <= 0) return value <= knee ? value : knee;
        double over = value - knee;
        return knee + over / (1 + over / span);
    }

    /** The soft curve eased in by {@code t}. */
    public static double softEased(double value, double knee, double span, double t) {
        return value + (soft(value, knee, span) - value) * t;
    }

    /** The MULTIPLY_TOTAL amount that turns an attribute worth {@code value} into {@code target}; 0 when nothing changes. */
    public static double scale(double value, double target) {
        if (value <= 0 || Math.abs(target - value) < 1e-9) return 0;
        return target / value - 1;
    }
}
