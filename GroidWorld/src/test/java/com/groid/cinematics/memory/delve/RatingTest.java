package com.groid.cinematics.memory.delve;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** docs/delve/RATING.md: the rating counts from the configured far distance, the level follows the find distance and rises with depth and Pact. */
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
    void levelRisesWithDistanceDepthAndPactAndIsCapped() {
        double at = Rating.counted(25000, 0.25, 10, 25000), far = Rating.counted(25000, 0.25, 10, 60000);
        int base = Rating.level(at, 0.02375, 0.12, 0, 0);
        assertTrue(Rating.level(far, 0.02375, 0.12, 0, 0) > base, "further out is tougher");
        assertTrue(Rating.level(at, 0.02375, 0.12, 17, 0) > base);
        assertTrue(Rating.level(at, 0.02375, 0.12, 0, 10) > base);
        assertEquals(Rating.level(Rating.counted(25000, 0.25, 10, 2_000_000), 0.02375, 0.12, 0, 0), Rating.level(Rating.counted(25000, 0.25, 10, 3_000_000), 0.02375, 0.12, 0, 0), "capped");
        assertEquals(0, Rating.level(at, 0.02375, 0, 5, 5), "share 0 leaves Auto Leveling alone");
        assertEquals(71, base, "25000 blocks x 0.02375 x 0.12");
    }
}
