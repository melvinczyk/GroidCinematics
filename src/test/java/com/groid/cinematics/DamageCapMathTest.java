package com.groid.cinematics;

import com.groid.cinematics.core.caps.DamageCapMath;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DamageCapMathTest {
    private static float hit(DamageCapMath.Window w, float health, float drop, double hitCap, double sec, long now) {
        return DamageCapMath.apply(health, health - drop, hitCap, sec, w, now);
    }

    @Test void oneBlowIsHeldToThePerHitCap() {
        assertEquals(51000F, hit(new DamageCapMath.Window(), 52000F, 100000F, 1000, 0, 0));
    }

    @Test void smallBlowsPassUntouched() {
        assertEquals(51900F, hit(new DamageCapMath.Window(), 52000F, 100F, 1000, 1000, 0));
    }

    @Test void healingIsNeverTouched() {
        assertEquals(60F, DamageCapMath.apply(50F, 60F, 1, 1, new DamageCapMath.Window(), 0));
    }

    @Test void perSecondCapHoldsOverAnyRollingSecond() {
        DamageCapMath.Window w = new DamageCapMath.Window();
        float h = 52000F;
        float taken = 0;
        for (long t = 0; t < 40; t++) {            // a 1000 blow every tick for two seconds, cap 1000/hit and 1000/s
            float next = hit(w, h, 1000F, 1000, 1000, t);
            taken += h - next;
            h = next;
            if (t == 19) assertEquals(1000F, taken, 0.01F);          // the first second cost exactly the cap
        }
        assertEquals(2000F, taken, 0.01F);                           // and so did the second
    }

    @Test void windowSlidesInsteadOfResetting() {
        DamageCapMath.Window w = new DamageCapMath.Window();
        assertEquals(500F, 1000F - DamageCapMath.apply(1000F, 500F, 0, 500, w, 19), 0.01F);   // spends the whole second at tick 19
        assertEquals(1000F, DamageCapMath.apply(1000F, 400F, 0, 500, w, 20), 0.01F);          // tick 20 is inside [1,20]: nothing left
        assertEquals(500F, 1000F - DamageCapMath.apply(1000F, 400F, 0, 500, w, 39), 0.01F);   // tick 39: the tick-19 blow has aged out
    }

    @Test void adminKillIsNeverLimited() {
        assertEquals(-Float.MAX_VALUE, DamageCapMath.apply(52000F, -Float.MAX_VALUE, 1, 1, new DamageCapMath.Window(), 0));
    }

    @Test void zeroMeansNoLimit() {
        assertEquals(0F, DamageCapMath.apply(5000F, 0F, 0, 0, new DamageCapMath.Window(), 0));
    }
}
