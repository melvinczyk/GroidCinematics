package com.groid.cinematics;

import com.groid.cinematics.added.kotm.KotmStrike;
import com.groid.cinematics.added.kotm.SlowRotMoveControl;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** GROID 0.206: the KOTM beasts' physical blows (KotmStrike's band) and their turn (SlowRotMoveControl): the geometry a fight depends on. */
class KotmStrikeTest {
    // Minecraft yaw: 0 faces +z, 90 faces -x; "right" of a beast facing +z is -x
    private static final double PLAYER_HALF = 0.3, PLAYER_H = 1.8;

    private static boolean hits(double yaw, double dx, double dz, double feetOff, float b0, float b1, double r0, double r1, double y0, double y1) {
        return KotmStrike.inBand(yaw, dx, dz, PLAYER_HALF, feetOff, feetOff + PLAYER_H, b0, b1, r0, r1, y0, y1);
    }

    @Test void bearingIsZeroAheadPositiveRight() {
        assertEquals(0, KotmStrike.bearing(0, 0, 5), 1e-6);
        assertEquals(90, KotmStrike.bearing(0, -5, 0), 1e-6);
        assertEquals(-90, KotmStrike.bearing(0, 5, 0), 1e-6);
        assertEquals(180, Math.abs(KotmStrike.bearing(0, 0, -5)), 1e-6);
        assertEquals(0, KotmStrike.bearing(90, -5, 0), 1e-6);          // facing -x, -x is ahead
    }

    @Test void biteReachesTheQuarryBeforeItsJawsAtGroundLevel() {
        // a front bite: +-30 degrees, 0..8 out, from the ground to 9 up (a tall jaw that comes down)
        assertTrue(hits(0, 0, 7.5, 0, -30, 30, 0, 8, -1, 9));
        assertTrue(hits(0, 0, 8.2, 0, -30, 30, 0, 8, -1, 9), "its edge counts: 8.2 off, 0.3 wide, reach 8");
        assertFalse(hits(0, 0, 8.6, 0, -30, 30, 0, 8, -1, 9));
        assertFalse(hits(0, 0, -5, 0, -30, 30, 0, 8, -1, 9), "behind it");
        assertFalse(hits(0, 0, 5, 12, -30, 30, 0, 8, -1, 9), "far over its head");
    }

    @Test void theQuarrysWidthWidensTheAngleCloseIn() {
        // just outside 30 degrees at 1.2 blocks: its half width covers the rest
        double a = Math.toRadians(35), d = 1.2;
        assertTrue(hits(0, -Math.sin(a) * d, Math.cos(a) * d, 0, -30, 30, 0, 8, -1, 9));
        double far = 7;
        assertFalse(hits(0, -Math.sin(a) * far, Math.cos(a) * far, 0, -30, 30, 0, 8, -1, 9));
    }

    @Test void aStompCoversEverythingUnderAndAround() {
        for (int deg = 0; deg < 360; deg += 15) {
            double a = Math.toRadians(deg);
            assertTrue(hits(37, Math.cos(a) * 3, Math.sin(a) * 3, 0, -180, 180, 0, 5, -1, 6));
        }
        assertTrue(hits(37, 0, 0, 0, -180, 180, 0, 5, -1, 6), "right under its middle");
    }

    @Test void aRingBandMissesWhoIsInsideIt() {
        // a tail sweep from 4 to 16 out: one hugging the hips is not the tail's
        assertFalse(hits(0, 0, -2, 0, 100, 180, 4, 16, -1, 4));
        assertTrue(hits(0, 0, -10, 0, 100, 180, 4, 16, -1, 4));
    }

    @Test void aSweepTravelsAcrossItsBand() {
        KotmStrike s = KotmStrike.of("x", 30, 12).band(90, 180, 0, 16, -1, 4).live(3, true);
        float[] w0 = s.window(0), w2 = s.window(2);
        assertTrue(w0[0] < 100 && w0[1] < 130, "starts at its flank");
        assertTrue(w2[1] >= 180 && w2[0] > 140, "ends behind");
        KotmStrike back = KotmStrike.of("x", 30, 12).band(-90, -180, 0, 16, -1, 4).live(3, true);
        assertTrue(back.window(0)[1] >= -92 && back.window(2)[0] <= -178, "given high to low, it travels that way");
        // every bearing of the band is in some tick's slice
        for (int b = 90; b <= 180; b += 3) {
            boolean in = false;
            for (int i = 0; i < 3; i++) in |= b >= s.window(i)[0] && b <= s.window(i)[1];
            assertTrue(in, "bearing " + b);
        }
    }

    @Test void reachFromEdgeCountsTheStep() {
        KotmStrike s = KotmStrike.of("x", 20, 10).band(-30, 30, 0, 8, -1, 9);
        assertEquals(8 - 2.5 - 0.4, s.reachFromEdge(2.5), 1e-6);
        s.step(0.5, 4, 6);
        assertEquals(8 + 3 - 2.5 - 0.4, s.reachFromEdge(2.5), 1e-6);
    }

    @Test void aBeastSlowsToPivotInsteadOfCircling() {
        assertEquals(1F, SlowRotMoveControl.pace(10, 20), 1e-6);
        assertTrue(SlowRotMoveControl.pace(90, 20) <= 0.3F + 1e-6, "turned right round: it plants and pivots");
        assertTrue(SlowRotMoveControl.pace(60, 20) < 0.55F);
        assertTrue(SlowRotMoveControl.pace(0, 2) < 0.7F, "it eases in as it arrives");
    }

    @Test void slowingShrinksTheTurningCircleBelowAnyReach() {
        // Jet Oxuwar on a run: 0.2 speed x 2.4 (its sprint) x 1.9 (the chase) ~ 2 blocks a tick of walk at 10 degrees a tick
        double full = SlowRotMoveControl.turnRadius(2.0, 10);
        assertTrue(full > 10, "the old circle: " + full);
        // near (turn x1.8) and off its nose by 60 degrees: the circle must fit within its own reach (about 5 from the middle)
        double near = SlowRotMoveControl.turnRadius(2.0 * SlowRotMoveControl.pace(60, 8), 18);
        assertTrue(near < 5, "the new circle: " + near);
    }
}
