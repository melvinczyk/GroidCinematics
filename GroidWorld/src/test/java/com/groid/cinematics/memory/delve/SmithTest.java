package com.groid.cinematics.memory.delve;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The blacksmith's ceiling (docs/delve/ROGUELIKE.md): the orb's and the floor's, never past mythic, and every step costs more than the last. */
class SmithTest {
    @Test
    void ceilingRisesWithFloorAndOrb() {
        assertEquals(1, Smith.cap(0, 0, false, 0));
        assertEquals(2, Smith.cap(0, 0, false, 2));          // an Artifact run never passes rare
        assertEquals(3, Smith.cap(1, 0, false, 2));
        assertEquals(3, Smith.cap(0, 6, true, 2));           // Difficulty 6 lifts the orb a step
        assertEquals(4, Smith.cap(2, 0, true, 2));           // mythic only for the top orb, on the last floor
        assertEquals(3, Smith.cap(2, 0, true, 1));
    }

    @Test
    void stepsCostMore() {
        for (int i = 2; i < Smith.UP.length; i++) assertTrue(Smith.UP[i] > Smith.UP[i - 1] * 2 - 1);
    }
}
