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
    void levelFollowsDepthAndStaysPlayable() {
        assertEquals(1, Rating.level(0, 1.0, 0, 0));
        assertTrue(Rating.level(0, 1.0, 5, 0) <= 8, "floor 1 is gentle");
        assertTrue(Rating.level(0, 1.0, 17, 0) <= 25, "the last floor is not a wall");
        assertTrue(Rating.level(0, 1.0, 17, 0) > Rating.level(0, 1.0, 5, 0));
        assertTrue(Rating.level(10, 1.0, 6, 0) > Rating.level(0, 1.0, 6, 0), "a far orb is tougher");
        assertTrue(Rating.level(0, 1.0, 6, 10) > Rating.level(0, 1.0, 6, 0), "Pact is tougher");
        assertEquals(0, Rating.level(0, 0, 5, 5), "scale 0 leaves Auto Leveling alone");
    }
}
