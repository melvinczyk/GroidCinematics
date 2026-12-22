package com.groid.cine.client;

import com.groid.cine.CinematicEngine;

import java.util.Arrays;
import java.util.Locale;

/**
 * How evenly a scene plays: the time between frames, and how much of each went into the scene's own drawing. Shown in the overlay
 * ({@link CineDebug}); a frame that took long is logged once a shot with the shot it fell in, and every scene logs a line when it ends, so that a
 * run of scenes can be searched for the ones that stutter.
 */
final class FrameTimes {
    /** Frames kept for the overlay: a few seconds of them. */
    private static final int KEEP = 256;
    /** A frame this long (ms) is a hitch anybody sees. */
    private static final float HITCH = 100;

    private static final float[] RECENT = new float[KEEP], OWN = new float[KEEP], SORTED = new float[KEEP];
    /** The whole scene's, by the millisecond (the last: that long or longer). */
    private static final int[] COUNT = new int[501];
    private static int frames, hitches, worstAt;
    private static float worst;
    private static double sum, ownSum;
    private static long last, own, began;
    private static String worstIn = "", reported = "";

    private FrameTimes() {}

    static void started() {
        frames = hitches = worstAt = 0;
        worst = 0;
        sum = ownSum = 0;
        last = own = 0;
        worstIn = reported = "";
        Arrays.fill(COUNT, 0);
    }

    /** The scene's own work begins and ends (its camera, its drawing, its picture's edge): summed over the frame. */
    static void begin() { began = System.nanoTime(); }

    static void end() { own += System.nanoTime() - began; }

    /** Start of a frame. */
    static void frame(SceneCtx c) {
        long now = System.nanoTime();
        if (last != 0 && !c.paused()) {
            float ms = (now - last) / 1e6F, mine = own / 1e6F;
            RECENT[frames % KEEP] = ms;
            OWN[frames % KEEP] = mine;
            frames++;
            sum += ms;
            ownSum += mine;
            COUNT[Math.min(COUNT.length - 1, (int) ms)]++;
            if (ms > worst || ms > HITCH) {
                String shot = CineDebug.shotName(c);
                if (ms > worst) {
                    worst = ms;
                    worstAt = c.t();
                    worstIn = shot;
                }
                if (ms > HITCH) {
                    hitches++;
                    if (!shot.equals(reported) || hitches == 1) {
                        reported = shot;
                        CinematicEngine.LOG.info("[cine] slow: '{}' tick {}{}: a frame of {} ms ({} the scene's own)", c.key, c.t(), shot, Math.round(ms), Math.round(mine));
                    }
                }
            }
        }
        last = now;
        own = 0;
    }

    static void ended(SceneCtx c) {
        if (frames < 20) return;
        CinematicEngine.LOG.info(String.format(Locale.ROOT, "[cine] '%s' played: %d frames, %.0f fps, slowest 1%% %.0f ms, worst %.0f ms at tick %d%s, %d over %.0f ms; its own drawing %.2f ms a frame",
                c.key, frames, frames * 1000 / sum, slowest(), worst, worstAt, worstIn, hitches, HITCH, ownSum / frames));
    }

    /** The time 99 frames in a hundred stay under, over the scene. */
    private static float slowest() {
        int left = Math.max(1, frames / 100);
        for (int i = COUNT.length - 1; i >= 0; i--) if ((left -= COUNT[i]) <= 0) return i;
        return 0;
    }

    /** For the overlay: the last few seconds. */
    static String line() {
        int n = Math.min(KEEP, frames);
        if (n < 2) return "";
        System.arraycopy(RECENT, 0, SORTED, 0, n);
        Arrays.sort(SORTED, 0, n);
        double a = 0, b = 0;
        for (int i = 0; i < n; i++) {
            a += RECENT[i];
            b += OWN[i];
        }
        return String.format(Locale.ROOT, "%.0f fps  frame %.1f ms, 1%% %.1f, worst %.1f (scene %.0f)  its own %.2f ms", n * 1000 / a, a / n, SORTED[Math.min(n - 1, (int) (n * 0.99))], SORTED[n - 1], worst, b / n);
    }
}
