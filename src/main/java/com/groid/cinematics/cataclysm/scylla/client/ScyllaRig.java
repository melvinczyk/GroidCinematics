package com.groid.cinematics.cataclysm.scylla.client;

import com.groid.cinematics.client.Shot;
import com.groid.cinematics.perform.Ease;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * A scene's camera as a shot list, the way a film is cut: each shot has a start and an end tick, where the lens begins and ends
 * (a push-in, a crane, a slow orbit, a locked-off frame), its field of view, a little hand-held breath, and a hard cut at its
 * first tick. Positions are in her frame: blocks {@code front} (towards you), {@code right} (yours), {@code up}, from her feet.
 */
final class ScyllaRig {
    private static final class Cut {
        int t0, t1;
        /** eye and look at the start and end: f, r, u (or, for an orbit: angle in degrees, radius, height; look: f r u) */
        double[] e0 = new double[3], e1 = new double[3], l0 = new double[3], l1 = new double[3];
        float fov0 = 55, fov1 = 55, roll0, roll1;
        Ease ease = Ease.INOUT;
        double shake;
        boolean orbit, hardCut = true, free = true;
        /** The look point rides on her (follows the subject's feet) rather than the scene's fixed point. */
        double[] centre = new double[3];
    }

    private final List<Cut> cuts = new ArrayList<>();
    private Cut cur;

    /** A new shot from {@code t0} to {@code t1}. */
    ScyllaRig cut(int t0, int t1) {
        cur = new Cut();
        cur.t0 = t0;
        cur.t1 = t1;
        cuts.add(cur);
        return this;
    }

    /** The camera moves from here to there (front, right, up). */
    ScyllaRig eye(double f0, double r0, double u0, double f1, double r1, double u1) {
        cur.e0 = new double[]{f0, r0, u0};
        cur.e1 = new double[]{f1, r1, u1};
        return this;
    }

    /** The camera stays here. */
    ScyllaRig eye(double f, double r, double u) {
        return eye(f, r, u, f, r, u);
    }

    /** An orbit: round {@code (0, 0)} from {@code a0} to {@code a1} degrees (0 is in front of her, positive towards your right), radius, height. */
    ScyllaRig orbit(double a0, double a1, double r0, double r1, double h0, double h1) {
        cur.orbit = true;
        cur.e0 = new double[]{a0, r0, h0};
        cur.e1 = new double[]{a1, r1, h1};
        return this;
    }

    ScyllaRig look(double f0, double r0, double u0, double f1, double r1, double u1) {
        cur.l0 = new double[]{f0, r0, u0};
        cur.l1 = new double[]{f1, r1, u1};
        return this;
    }

    ScyllaRig look(double f, double r, double u) {
        return look(f, r, u, f, r, u);
    }

    ScyllaRig fov(float a, float b) {
        cur.fov0 = a;
        cur.fov1 = b;
        return this;
    }

    ScyllaRig fov(float a) {
        return fov(a, a);
    }

    ScyllaRig roll(float a, float b) {
        cur.roll0 = a;
        cur.roll1 = b;
        return this;
    }

    ScyllaRig ease(Ease e) {
        cur.ease = e;
        return this;
    }

    /** Hand-held: the lens drifts this far (blocks) and tilts a little. */
    ScyllaRig shake(double s) {
        cur.shake = s;
        return this;
    }

    /** This shot joins the last one without a cut (the camera keeps moving through the change). */
    ScyllaRig through() {
        cur.hardCut = false;
        return this;
    }

    /** The camera at tick {@code t} (and part of a tick {@code frac}), from her feet at {@code base} facing {@code front}/{@code right}. */
    Shot at(float t, Vec3 base, Vec3 front, Vec3 right) {
        Cut c = cuts.get(0);
        for (Cut k : cuts) if (t >= k.t0) c = k;
        float len = Math.max(1, c.t1 - c.t0);
        float u = Mth.clamp((t - c.t0) / len, 0F, 1F);
        float k = c.ease == Ease.SPLINE ? Ease.INOUT.shape(u) : c.ease.shape(u);
        double[] e = new double[3], l = new double[3];
        for (int i = 0; i < 3; i++) {
            e[i] = Mth.lerp(k, c.e0[i], c.e1[i]);
            l[i] = Mth.lerp(k, c.l0[i], c.l1[i]);
        }
        Vec3 eye, look = base.add(front.scale(l[0])).add(right.scale(l[1])).add(0, l[2], 0);
        if (c.orbit) {
            double a = Math.toRadians(e[0]);
            // 0 degrees is straight in front of her; positive swings to your right
            Vec3 dir = front.scale(Math.cos(a)).add(right.scale(Math.sin(a)));
            eye = base.add(dir.scale(e[1])).add(0, e[2], 0);
        } else {
            eye = base.add(front.scale(e[0])).add(right.scale(e[1])).add(0, e[2], 0);
        }
        float roll = Mth.lerp(k, c.roll0, c.roll1);
        if (c.shake > 0) {
            double s = c.shake, tt = t * 0.11;
            eye = eye.add(right.scale(s * (Math.sin(tt * 1.7) + 0.6 * Math.sin(tt * 3.1 + 1))))
                    .add(0, s * (Math.sin(tt * 1.3 + 2) + 0.5 * Math.sin(tt * 2.9)), 0)
                    .add(front.scale(s * 0.6 * Math.sin(tt * 1.1 + 4)));
            look = look.add(0, s * 0.5 * Math.sin(tt * 2.3), 0);
            roll += (float) (s * 6 * Math.sin(tt * 1.9));
        }
        boolean cut = c.hardCut && Math.abs(t - c.t0) < 1F;
        Shot shot = new Shot(eye, look, Mth.lerp(k, c.fov0, c.fov1), roll, cut);
        return c.free ? shot.asFree() : shot;
    }
}
