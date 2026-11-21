package com.groid.cine.client;

import com.groid.cine.net.CineNet;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** The engine's pure parts: a storyboard's shots and cues on the clock, the camera moves, a held clock. No game needed. */
class StoryboardTest {
    private static SceneCtx ctx(int elapsed, boolean paused) {
        return new SceneCtx(new CineNet.Start(1, "test", -1, Vec3.ZERO, 0, 0, 200, 7, elapsed, paused));
    }

    private static Shot at(double x) {
        return new Shot(new Vec3(x, 0, 0), new Vec3(x, 0, 5), 70, false);
    }

    @Test
    void shotsCutInAndHandOver() {
        Storyboard sb = Storyboard.of()
                .shot(0, 10, "a", (c, k, t) -> at(k))
                .shot(10, 20, "b", (c, k, t) -> at(100 + k))
                .shot(20, 30, "c", (c, k, t) -> at(200)).blend();
        SceneCtx c = ctx(0, false);
        assertTrue(sb.shot(c).cut(), "a shot cuts in on its first tick");
        c.set(5, false);
        Shot mid = sb.shot(c);
        assertFalse(mid.cut());
        assertEquals(0.5, mid.eye().x, 1e-6, "k runs 0..1 through the shot");
        c.set(10, false);
        assertTrue(sb.shot(c).cut());
        assertEquals(100, sb.shot(c).eye().x, 1e-6);
        c.set(20, false);
        assertFalse(sb.shot(c).cut(), "a blended shot eases in");
        c.set(30, false);
        assertNull(sb.shot(c), "past the last shot the camera goes back to the player");
        c.set(12, false);
        assertEquals("2/3 b [10-20]", sb.shotName(c));
    }

    @Test
    void previewSamplesAnyTimeWithoutTheClock() {
        Storyboard sb = Storyboard.of().shot(0, 100, "slide", (c, k, t) -> at(t));
        SceneCtx c = ctx(0, false);
        assertEquals(42.5, sb.preview(c, 42.5F).eye().x, 1e-6);
        assertEquals(0, c.t(), "previewing never moves the clock");
    }

    @Test
    void cuesFireOnTheirTicks() {
        List<String> fired = new ArrayList<>();
        Storyboard sb = Storyboard.of()
                .at(3, (c, t) -> fired.add("at" + t))
                .during(5, 8, (c, t) -> fired.add("d" + t))
                .every(10, 20, 4, (c, t) -> fired.add("e" + t));
        SceneCtx c = ctx(0, false);
        for (int t = 0; t < 25; t++) sb.tick(c, t);
        assertEquals(List.of("at3", "d5", "d6", "d7", "e10", "e14", "e18"), fired);
    }

    @Test
    void aHeldClockStandsStill() {
        SceneCtx c = ctx(40, true);
        c.advance();
        c.advance();
        assertEquals(40, c.t());
        assertEquals(40F, c.time(0.7F), 1e-6, "no frame-to-frame drift while held");
        c.set(40, false);
        c.advance();
        assertEquals(41, c.t());
        assertEquals(41.5F, c.time(0.5F), 1e-6);
    }

    @Test
    void aClientAheadOfALaggingServerSlowsSmoothly() {
        SceneCtx c = ctx(100, false);
        c.sync(95);
        assertFalse(c.slowed(), "a few ticks ahead is left alone");
        c.sync(80);
        assertTrue(c.slowed());
        c.advance();
        c.advance();
        assertEquals(101, c.t(), "half speed: two client ticks are one scene tick");
        assertEquals(101.25F, c.time(0.5F), 1e-6, "and the frame between moves at half speed too, never back");
        c.sync(101);
        assertFalse(c.slowed());
        c.sync(130);
        assertEquals(101, c.t(), "behind: never jumped (the cues between would fire at once)");
    }

    @Test
    void camMoves() {
        Shot o = Cam.orbit(Vec3.ZERO, 10, 2, 0, 90, 0, 60);
        assertEquals(10, o.eye().z, 1e-6, "yaw 0 is south");
        assertEquals(2, o.eye().y, 1e-6);
        Shot o2 = Cam.orbit(Vec3.ZERO, 10, 2, 0, 90, 1, 60);
        assertEquals(-10, o2.eye().x, 1e-6, "yaw 90 is west");
        // the dolly zoom keeps the subject's width filling the frame
        Shot near = Cam.dollyZoom(Vec3.ZERO, new Vec3(0, 0, 1), 5, 5, 20, 0), far = Cam.dollyZoom(Vec3.ZERO, new Vec3(0, 0, 1), 5, 5, 20, 1);
        double w0 = 2 * 5 * Math.tan(Math.toRadians(near.fov() / 2)), w1 = 2 * 20 * Math.tan(Math.toRadians(far.fov() / 2));
        assertEquals(w0, w1, 1e-3);
        assertEquals(0, Cam.ramp(0, 10, 20), 1e-6);
        assertEquals(1, Cam.window(30, 0, 10, 40, 50), 1e-6);
        assertEquals(0.5, Cam.window(45, 0, 10, 40, 50), 1e-6);
        // the hand-held camera is the same on every screen and drifts only a little
        Shot base = at(0);
        Shot h1 = Cam.handheld(base, 0.2F, 33), h2 = Cam.handheld(base, 0.2F, 33);
        assertEquals(h1.eye(), h2.eye());
        assertTrue(h1.eye().distanceTo(base.eye()) < 0.5);
    }

    @Test
    void camPathHoldsItsEnds() {
        CamPath p = CamPath.of().key(0, new Vec3(0, 0, 0), Vec3.ZERO, 70).key(20, new Vec3(10, 0, 0), Vec3.ZERO, 40);
        assertNotNull(p.at(-5));
        assertEquals(0, p.at(-5).eye().x, 1e-6);
        assertEquals(10, p.at(50).eye().x, 1e-6);
        assertTrue(p.at(10).exact());
    }
}
