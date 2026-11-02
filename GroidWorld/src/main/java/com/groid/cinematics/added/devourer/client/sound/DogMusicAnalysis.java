package com.groid.cinematics.added.devourer.client.sound;

/**
 * GROID: the standalone mod analysed its soundtrack to drive the sky, the vignette and the boss bar. The soundtrack is another composer's work and is not part of this
 * port, so there is nothing to analyse: this keeps the same calls and answers with a slow synthetic pulse, so those visuals still breathe without music.
 */
public final class DogMusicAnalysis {
    public static final int SPECTRUM_BARS = 128;

    private DogMusicAnalysis() {}

    public enum Band { BASS, MID, TREBLE }

    /** Nothing is playing, so the music-reactive parts of the bar stay quiet. */
    public static boolean isActive() { return false; }

    public static float loudness() { return 0.0F; }

    public static float spectrum(int index) { return 0.0F; }

    public static float level(Band band) { return 0.0F; }

    public static boolean beat(Band band) { return false; }

    public static float pulse(Band band) { return 0.0F; }

    /** A slow 0..1 swell with the given period, standing in for the music's breathing. */
    public static float breath(Band band, float periodSeconds) {
        double t = System.nanoTime() / 1.0e9 / Math.max(0.1F, periodSeconds);
        return (float) (0.5 + 0.5 * Math.sin(t * Math.PI * 2.0));
    }

    /** No beats without music. */
    public static float punch(Band band, float periodSeconds) { return 0.0F; }

    public static void reset() {}
}
