package com.groid.cine.perform;

/**
 * Secondary motion down a chain (a tail, a cape, a braid, wings' tips), after BBS2's physics chains: each joint springs after the one above
 * it, stiffer at the root and looser toward the tip ({@code tipStiffness} of the root's: 0.4, BBS2's: "a flat stiffness reads stiff and
 * lifeless"), with a wind of two octaves of noise (a slow gust, a quick flutter). Driven by one angle of time (how the chain's base turns:
 * the body's yaw, a lean); gives each joint's angle relative to its parent, degrees, to add to the animation. Pure: integrated over a
 * window back from {@code time}, all joints in one pass.
 */
public final class Chain {
    private final int joints;
    private final double[] w;
    private final double z;
    private final float gust, flutter, window;
    private final long seed;

    private Chain(int joints, float hz, float damping, float tipStiffness, float gust, float flutter, long seed) {
        this.joints = joints;
        this.w = new double[joints];
        for (int i = 0; i < joints; i++) {
            double k = joints == 1 ? 1 : 1 + (tipStiffness - 1) * i / (joints - 1.0);
            w[i] = 2 * Math.PI * hz * Math.sqrt(k);
        }
        this.z = damping;
        this.gust = gust;
        this.flutter = flutter;
        this.seed = seed;
        this.window = (float) Math.min(80, Math.max(20, 4 / (Math.max(0.15, damping) * w[joints - 1]) * 20));
    }

    /** {@code joints} joints, the root's spring {@code hz}, damping 0..1 (~0.55: the tip trails, runs a little past, settles; 0.35 rings), {@code tipStiffness} of the root's at the tip (0.4). */
    public static Chain of(int joints, float hz, float damping, float tipStiffness) {
        return new Chain(joints, hz, damping, tipStiffness, 0F, 0F, 1L);
    }

    /** With wind: {@code gust} degrees of slow sway at the root's spring, {@code flutter} of quick, growing toward the tip. */
    public Chain wind(float gust, float flutter, long seed) {
        return new Chain(joints, (float) (w[0] / (2 * Math.PI)), (float) z, joints == 1 ? 1F : (float) Math.pow(w[joints - 1] / w[0], 2), gust, flutter, seed);
    }

    /** Each joint's angle off its parent at {@code time}, driven by the base's angle {@code base}. */
    public float[] at(Spring.Of base, float time) {
        double[] x = new double[joints], v = new double[joints];
        float t0 = time - window, step = 0.5F;
        double b0 = base.at(t0), h = step / 20.0;
        for (int i = 0; i < joints; i++) x[i] = b0;
        for (float t = t0; t < time - 1e-4F; t += step) {
            double parent = base.at(t + step);
            for (int i = 0; i < joints; i++) {
                double tip = (i + 1.0) / joints;
                double air = gust * Noise.smooth(t, seed + i, 0.25F) + flutter * tip * Noise.smooth(t, seed + 31 + i, 2.2F);
                double a = w[i] * w[i] * (parent + air - x[i]) - 2 * z * w[i] * v[i];
                v[i] += a * h;
                x[i] += v[i] * h;
                parent = x[i];
            }
        }
        float[] out = new float[joints];
        double above = base.at(time);
        for (int i = 0; i < joints; i++) {
            out[i] = (float) Math.max(-45, Math.min(45, x[i] - above));
            above = x[i];
        }
        return out;
    }
}
