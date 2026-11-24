package com.groid.cinematics.memory;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AshesTest {
    @Test
    void repeatsPayLessAndCool() {
        assertEquals(1.0, Ashes.mult(0), 1e-9);
        assertEquals(0.75, Ashes.mult(1), 1e-9);
        assertEquals(Ashes.FLOOR, Ashes.mult(20), 1e-9);
        assertEquals(1.0, Ashes.cooled(2, Ashes.COOL_TICKS), 1e-9);
        assertEquals(0.0, Ashes.cooled(1, Ashes.COOL_TICKS * 5), 1e-9);
    }

    @Test
    void forgeCeilingFollowsTheBestOrbWon() {
        assertEquals(1, Ashes.ceiling(-1));
        assertEquals(2, Ashes.ceiling(0));
        assertEquals(3, Ashes.ceiling(1));
        assertEquals(4, Ashes.ceiling(2));
    }
}
