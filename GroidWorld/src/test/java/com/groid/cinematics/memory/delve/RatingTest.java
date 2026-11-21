package com.groid.cinematics.memory.delve;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** docs/delve/ROGUELIKE.md: the rating counts from the configured far distance, the foes' boost rises with rating and Pact (no Auto Leveling in the realm). */
class RatingTest {
    @Test
    void ratingStartsAtTheConfiguredDistance() {
        assertEquals(0, Rating.of(25000, 0.25, 10, 24999));
        assertEquals(0, Rating.of(25000, 0.25, 10, 25000));
        assertEquals(0, Rating.of(25000, 0.25, 10, 31000));
        assertEquals(1, Rating.of(25000, 0.25, 10, 31250));
        assertEquals(4, Rating.of(25000, 0.25, 10, 50000));
        assertEquals(10, Rating.of(25000, 0.25, 10, 1_000_000), "capped");
        assertEquals(1, Rating.of(4000, 0.25, 10, 5000), "a nearer far distance rates the same share");
    }

    @Test
    void boostRisesWithRatingAndPactOnly() {
        assertEquals(Rating.Boost.NONE, Rating.boost(0, 0), "a plain orb adds nothing on the depth ramp");
        assertEquals(1.5, Rating.boost(10, 0).hp(), 1e-9);
        assertEquals(1.3, Rating.boost(10, 0).dmg(), 1e-9);
        assertTrue(Rating.boost(0, 10).hp() > 1 && Rating.boost(0, 10).dmg() > 1, "Pact is tougher");
    }
}
