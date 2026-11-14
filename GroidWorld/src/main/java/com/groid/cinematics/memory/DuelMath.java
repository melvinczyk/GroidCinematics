package com.groid.cinematics.memory;

/** The Memory Duel's arithmetic (docs/delve/MEMORY_HALL.md), no Minecraft: unit tested. */
public final class DuelMath {
    private DuelMath() {}

    /**
     * The MULTIPLY_TOTAL amount that brings an attribute worth {@code value} down to {@code ceiling} (applied last, so it lands exactly there); 0 when it is
     * already at or under the ceiling. A ceiling of 0 takes all of it.
     */
    public static double clamp(double value, double ceiling) {
        if (ceiling < 0 || value <= 0 || value <= ceiling) return 0;
        return ceiling / value - 1;
    }
}
