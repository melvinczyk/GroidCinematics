package com.groid.cinematics.memory;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** docs/delve/MEMORY_HALL.md: the player's ceiling brings a stat down to it exactly and never raises one. */
class DuelMathTest {
    @Test
    void overTheCeilingLandsOnIt() {
        double v = 80, c = 60;
        assertEquals(c, v * (1 + DuelMath.clamp(v, c)), 1e-9);
    }

    @Test
    void underOrAtTheCeilingIsLeftAlone() {
        assertEquals(0, DuelMath.clamp(20, 60));
        assertEquals(0, DuelMath.clamp(60, 60));
        assertEquals(0, DuelMath.clamp(0, 60));
    }

    @Test
    void ceilingZeroTakesItAll() {
        assertEquals(-1, DuelMath.clamp(0.3, 0), 1e-9);
    }
}
