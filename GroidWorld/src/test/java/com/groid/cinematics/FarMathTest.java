package com.groid.cinematics;

import com.groid.cinematics.farland.FarMath;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FarMathTest {
    @Test void theBorderIsASquare() {
        assertEquals(0, FarMath.depth(25000, 100, 25000));
        assertEquals(0, FarMath.depth(-300, -25000, 25000));
        assertEquals(1000, FarMath.depth(26000, 26000, 25000));
        assertTrue(FarMath.depth(20000, 20000, 25000) < 0, "the corner of a circle is inside a square");
    }

    @Test void theRampRisesWithoutACliff() {
        assertEquals(0, FarMath.strength(-2000, 2000));
        assertEquals(0, FarMath.strength(-5000, 2000));
        assertEquals(0.5, FarMath.strength(-1000, 2000), 1e-9);
        assertEquals(1, FarMath.strength(0, 2000));
        assertEquals(1, FarMath.strength(300, 2000));
        assertEquals(0, FarMath.strength(-1, 0), "no ramp: a hard line");
        assertEquals(1, FarMath.strength(0, 0));
    }

    @Test void aHardCeilingOnlyBringsDown() {
        assertEquals(2.5, FarMath.hard(9.0, 2.5, 1), 1e-9);
        assertEquals(1.0, FarMath.hard(1.0, 2.5, 1), 1e-9);
        assertEquals(5.75, FarMath.hard(9.0, 2.5, 0.5), 1e-9);
        assertEquals(9.0, FarMath.hard(9.0, 2.5, 0), 1e-9);
    }

    @Test void theSoftCurveKeepsGearOrdered() {
        assertEquals(300, FarMath.soft(300, 400, 400));
        double a = FarMath.soft(600, 300, 300), b = FarMath.soft(5000, 300, 300);
        assertTrue(b > a, "better gear still counts for more");
        assertTrue(b < 300 + 300, "but never past knee + span");
        assertTrue(b / a < 2, "a 5000 build and a 600 build land within 2x");
        assertEquals(FarMath.soft(900, 300, 300) , FarMath.softEased(900, 300, 300, 1), 1e-9);
        assertEquals(900, FarMath.softEased(900, 300, 300, 0), 1e-9);
    }

    @Test void theModifierLandsOnTheTarget() {
        assertEquals(0, FarMath.scale(100, 100));
        assertEquals(0, FarMath.scale(0, 5));
        assertEquals(40, 100 * (1 + FarMath.scale(100, 40)), 1e-9);
    }
}
