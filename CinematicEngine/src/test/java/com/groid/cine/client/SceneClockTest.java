package com.groid.cine.client;

import com.groid.cine.net.CineNet;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The scene's clock against the real one: after a hang, and against a server ahead of it or behind. */
class SceneClockTest {
    private long now;

    private static SceneCtx ctx() {
        return new SceneCtx(new CineNet.Start(1, "test", -1, Vec3.ZERO, 0, 0, 2000, 7, 0, false));
    }

    @BeforeEach
    void fresh() {
        GameClock.reset();
        now = 1_000_000_000L;
    }

    /** One frame, {@code ms} after the last, running the ticks the game would (ten at most). */
    private void frame(SceneCtx c, int ms) {
        now += ms * 1_000_000L;
        for (int i = 0, n = Math.min(10, ms / 50); i < n; i++) {
            GameClock.tick(now, false);
            c.advance();
            int lost = GameClock.lost();
            if (lost > 0) c.lost(lost);
        }
        GameClock.frame();
    }

    @Test
    void aHangIsMadeUp() {
        SceneCtx c = ctx();
        for (int i = 0; i < 20; i++) frame(c, 50);
        assertEquals(20, c.t());
        frame(c, 2500);
        assertEquals(70, c.t(), "ten ticks run and forty made up");
        frame(c, 50);
        assertEquals(71, c.t());
    }

    @Test
    void aShortHangIsTheGamesOwnToMakeUp() {
        SceneCtx c = ctx();
        frame(c, 50);
        frame(c, 400);
        assertEquals(9, c.t());
        frame(c, 500);
        assertEquals(19, c.t(), "exactly as many as the game runs: none lost");
    }

    @Test
    void theServersClockComingInWithAHangIsNotCountedTwice() {
        SceneCtx c = ctx();
        for (int i = 0; i < 20; i++) frame(c, 50);
        c.sync(70);
        frame(c, 2500);
        assertEquals(70, c.t());
    }

    @Test
    void subtitlesAreOnTheSameClock() {
        SceneCtx c = ctx();
        frame(c, 50);
        long t = GameClock.time();
        frame(c, 3000);
        assertEquals(60, GameClock.time() - t);
        GameClock.tick(now, true);
        assertEquals(60, GameClock.time() - t, "held while the game is paused");
    }

    @Test
    void lateCuesKnowHowLate() {
        SceneCtx c = ctx();
        frame(c, 50);
        now += 300_000_000L;
        GameClock.tick(now, false);
        assertEquals(5, GameClock.late(), "the first of six is five ticks late");
        for (int i = 0; i < 5; i++) GameClock.tick(now, false);
        assertEquals(0, GameClock.late());
    }

    @Test
    void aClientBehindDrawsLevelAndNeverJumps() {
        SceneCtx c = ctx();
        int server = 8;
        for (int i = 0; i < 200; i++, server++) {
            if (i % 20 == 0) c.sync(server);
            int was = c.t();
            c.advance();
            assertTrue(c.t() - was <= 2, "smoothly");
        }
        assertTrue(Math.abs(server - c.t()) <= 2, "level again: " + (server - c.t()));
    }

    @Test
    void aClientFarAheadWaitsForTheServer() {
        SceneCtx c = ctx();
        c.set(60, false);
        int server = 20;
        for (int i = 0; i < 200; i++, server++) {
            if (i % 20 == 0) c.sync(server);
            c.advance();
        }
        assertTrue(Math.abs(server - c.t()) <= 10, "level again: " + (server - c.t()));
    }
}
