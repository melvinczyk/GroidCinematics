package com.groid.cine.perform;

import net.minecraft.world.phys.Vec3;

/**
 * A damped spring chasing a moving target, as a pure function of time (BBS2's deterministic drag, with a spring's overshoot): each call
 * starts the mass at rest on the target {@link #window} ticks back and integrates forward, so the same time gives the same answer on every
 * screen, in the simulator, scrubbed or played. What it is for: a body that leans into a start and rocks back at a stop, a head that trails
 * a turn, a camera operator who overshoots the subject and settles. {@code hz} how quick (1-4), {@code damping} 0..1 (0.3 bouncy, 1 none).
 */
public final class Spring {
    /** A value of time. */
    @FunctionalInterface
    public interface Of { double at(float time); }

    /** A point of time. */
    @FunctionalInterface
    public interface Point { Vec3 at(float time); }

    private final double w, z;
    private final float window, step;

    private Spring(float hz, float damping) {
        this.w = 2 * Math.PI * hz;
        this.z = damping;
        // long enough to forget the start (four time constants), at least a second
        this.window = (float) Math.max(20, Math.min(80, 4 / (Math.max(0.15, damping) * w) * 20));
        this.step = 0.5F;
    }

    public static Spring of(float hz, float damping) { return new Spring(hz, damping); }

    public float window() { return window; }

    /** Where the spring is at {@code time}, chasing {@code target}. */
    public double at(Of target, float time) {
        float t0 = time - window;
        double x = target.at(t0), v = 0;
        double h = step / 20.0;
        for (float t = t0; t < time - 1e-4F; t += step) {
            double a = w * w * (target.at(t + step) - x) - 2 * z * w * v;
            v += a * h;
            x += v * h;
        }
        return x;
    }

    /** The same, a point at a time (three springs on one clock). */
    public Vec3 point(Point target, float time) {
        float t0 = time - window;
        Vec3 p = target.at(t0);
        double x = p.x, y = p.y, zz = p.z, vx = 0, vy = 0, vz = 0;
        double h = step / 20.0, k = w * w, c = 2 * z * w;
        for (float t = t0; t < time - 1e-4F; t += step) {
            Vec3 g = target.at(t + step);
            vx += (k * (g.x - x) - c * vx) * h;
            vy += (k * (g.y - y) - c * vy) * h;
            vz += (k * (g.z - zz) - c * vz) * h;
            x += vx * h;
            y += vy * h;
            zz += vz * h;
        }
        return new Vec3(x, y, zz);
    }
}
