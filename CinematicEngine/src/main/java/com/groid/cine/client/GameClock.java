package com.groid.cine.client;

/**
 * Which of its ticks the game has lost. After a hang (a chunk storm, a garbage collection, a texture upload) the client runs at most ten ticks
 * at once and forgets the rest, while the sound card plays on: every scene was behind its own voices from then on. Counted here from the real
 * time between frames, so that a scene can make them up in the same frame.
 */
final class GameClock {
    /** The most ticks the game runs in one frame (Minecraft.runTick). */
    static final int MOST = 10;
    private static long last;
    private static int inFrame;
    private static double owed;
    /** Ticks the game has had, those it lost included; it stands still while the game is paused. */
    private static long time;

    private GameClock() {}

    /** Start of a client tick. */
    static void tick(long nanos, boolean paused) {
        if (++inFrame == 1) {
            owed = last == 0 ? 1 : (nanos - last) / 5e7;
            last = nanos;
        }
        if (!paused) time += 1 + lost();
    }

    /** What titles and subtitles are timed by. Not the world's game time: the server sets that right a second after a hang, and they would jump again. */
    static long time() {
        return time;
    }

    /** The frame's ticks are over. */
    static void frame() {
        inFrame = 0;
    }

    /** In the last tick of a frame that ran all it may: how many more there should have been. */
    static int lost() {
        return inFrame == MOST ? Math.max(0, (int) Math.round(owed) - MOST) : 0;
    }

    /** How many ticks ago the tick running now was due. */
    static int late() {
        return Math.max(0, (int) Math.round(owed) - inFrame);
    }

    /** From nothing (the tests). */
    static void reset() {
        last = 0;
        inFrame = 0;
        owed = 0;
    }
}
