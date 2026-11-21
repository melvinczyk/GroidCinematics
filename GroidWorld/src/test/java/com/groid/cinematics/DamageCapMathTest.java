package com.groid.cinematics;

import com.groid.cinematics.core.caps.DamageCapMath;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DamageCapMathTest {
    private static float hit(DamageCapMath.Window w, float health, float drop, double hitCap, double windowCap, int ticks, long now) {
        return DamageCapMath.apply(health, health - drop, hitCap, windowCap, ticks, w, now);
    }

    @Test void oneBlowIsHeldToThePerHitCap() {
        assertEquals(51000F, hit(new DamageCapMath.Window(), 52000F, 100000F, 1000, 0, 20, 0));
    }

    @Test void smallBlowsPassUntouched() {
        assertEquals(51900F, hit(new DamageCapMath.Window(), 52000F, 100F, 1000, 1000, 20, 0));
    }

    @Test void healingIsNeverTouched() {
        assertEquals(60F, DamageCapMath.apply(50F, 60F, 1, 1, 20, new DamageCapMath.Window(), 0));
    }

    @Test void windowCapHoldsOverAnyRollingWindow() {
        DamageCapMath.Window w = new DamageCapMath.Window();
        float h = 52000F, taken = 0;
        for (long t = 0; t < 40; t++) {            // a 1000 blow every tick for two seconds, cap 1000/hit and 1000 per 20 ticks
            float next = hit(w, h, 1000F, 1000, 1000, 20, t);
            taken += h - next;
            h = next;
            if (t == 19) assertEquals(1000F, taken, 0.01F);
        }
        assertEquals(2000F, taken, 0.01F);
    }

    @Test void windowSlidesInsteadOfResetting() {
        DamageCapMath.Window w = new DamageCapMath.Window();
        assertEquals(500F, 1000F - DamageCapMath.apply(1000F, 500F, 0, 500, 20, w, 19), 0.01F);
        assertEquals(1000F, DamageCapMath.apply(1000F, 400F, 0, 500, 20, w, 20), 0.01F);          // tick 20 is still inside the window: nothing left
        assertEquals(500F, 1000F - DamageCapMath.apply(1000F, 400F, 0, 500, 20, w, 39), 0.01F);   // tick 39: the tick-19 blow has aged out
    }

    @Test void aLongerWindowHoldsLonger() {
        DamageCapMath.Window w = new DamageCapMath.Window();
        assertEquals(500F, 1000F - DamageCapMath.apply(1000F, 500F, 0, 500, 100, w, 0), 0.01F);
        assertEquals(1000F, DamageCapMath.apply(1000F, 400F, 0, 500, 100, w, 60), 0.01F);        // 60 ticks later, still inside 100
        assertEquals(500F, 1000F - DamageCapMath.apply(1000F, 400F, 0, 500, 100, w, 100), 0.01F);
    }

    @Test void windowOffLeavesOnlyThePerHitCap() {
        DamageCapMath.Window w = new DamageCapMath.Window();
        float h = 5000F;
        for (long t = 0; t < 5; t++) h = hit(w, h, 1000F, 1000, 1000, 0, t);                       // window length 0 = off
        assertEquals(0F, h, 0.01F);
    }

    @Test void adminKillIsNeverLimited() {
        assertEquals(-Float.MAX_VALUE, DamageCapMath.apply(52000F, -Float.MAX_VALUE, 1, 1, 20, new DamageCapMath.Window(), 0));
    }

    @Test void zeroMeansNoLimit() {
        assertEquals(0F, DamageCapMath.apply(5000F, 0F, 0, 0, 20, new DamageCapMath.Window(), 0));
    }
}
