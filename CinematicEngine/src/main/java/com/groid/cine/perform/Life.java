package com.groid.cine.perform;

/**
 * What keeps a held pose alive, as pure functions of time and a seed (each actor its own): breathing, a slow sway of the body, the
 * weight shifting. Small angles, degrees, to add on top of whatever the clip is doing.
 */
public final class Life {
    private Life() {}

    /** The breath, -1..1 (in at +1), at {@code rate} breaths a minute (~14 at rest, ~30 out of breath), its depth varying a little. */
    public static float breath(float time, long seed, float rate) {
        double s = time / 20.0 * rate / 60.0 + Gaze.unit(seed, 3);
        return (float) (Math.sin(s * 2 * Math.PI) * (0.85 + 0.15 * Math.sin(s * 0.37 * 2 * Math.PI)));
    }

    /** The body's slow sway: pitch, yaw, roll in degrees, {@code amount} at most (~1.5 standing, ~4 floating). */
    public static float[] sway(float time, long seed, float amount) {
        double t = time / 20.0;
        double p = Gaze.unit(seed, 5) * 10;
        return new float[]{(float) (wave(t * 0.21 + p, 1.0, 2.7) * amount * 0.6), (float) (wave(t * 0.17 + p + 3, 1.0, 2.3) * amount),
                (float) (wave(t * 0.19 + p + 7, 1.0, 3.1) * amount * 0.7)};
    }

    private static double wave(double t, double a, double b) {
        return Math.sin(t * a * 2 * Math.PI) * 0.65 + Math.sin(t * b * 2 * Math.PI + 1.3) * 0.35;
    }
}
