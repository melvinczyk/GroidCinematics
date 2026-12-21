package com.groid.cine.client;

import com.groid.cine.perform.Ease;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * A keyframed camera move, the way ReplayMod's camera paths are built: keys of (time, eye, look-at, fov, roll), the eye and the look-at
 * each carried along a centripetal Catmull-Rom spline through their keys (ReplayMod's CatmullRomSplineInterpolator; centripetal, so a
 * tight corner never loops or overshoots), fov and roll along a monotone cubic. {@code ease} on a key reshapes the time into it (a move
 * that starts slow and lands hard), without bending the path. Sampled at any time, between ticks included: hand it to
 * {@link CineScript#frameShot} and the move is as smooth as the frame rate.
 *
 * <pre>
 * CamPath p = CamPath.of().key(0, eye0, look0, 70).key(20, eye1, look1, 40, 0, Ease.IN).key(30, eye2, look2, 20, 360, Ease.OUT);
 * Shot s = p.at(time);
 * </pre>
 */
public final class CamPath {
    private record Key(float t, Vec3 eye, Vec3 look, float fov, float roll, Ease ease) {}

    private final List<Key> keys = new ArrayList<>();
    private Ease travel;
    private double[] table;

    private CamPath() {}

    public static CamPath of() {
        return new CamPath();
    }

    public CamPath key(float t, Vec3 eye, Vec3 look, float fov) {
        return key(t, eye, look, fov, keys.isEmpty() ? 0 : keys.get(keys.size() - 1).roll, Ease.SPLINE);
    }

    public CamPath key(float t, Vec3 eye, Vec3 look, float fov, float roll) {
        return key(t, eye, look, fov, roll, Ease.SPLINE);
    }

    /** A key at {@code t} (ticks, any clock the caller samples with); {@code ease}: how the time runs into it from the key before. */
    public CamPath key(float t, Vec3 eye, Vec3 look, float fov, float roll, Ease ease) {
        keys.add(new Key(t, eye, look, fov, roll, ease));
        return this;
    }

    /**
     * (After Aperture's speed paths, ideas only.) The eye travels the whole path at an even speed, eased by {@code ease} from the first key
     * to the last (INOUT: starts and lands soft), instead of each segment in its own keys' time: no lurch where keys are spaced unevenly.
     * The keys' times still set the start and the end; their eases are not used.
     */
    public CamPath uniform(Ease ease) {
        this.travel = ease;
        this.table = null;
        return this;
    }

    public float start() {
        return keys.isEmpty() ? 0 : keys.get(0).t;
    }

    public float end() {
        return keys.isEmpty() ? 0 : keys.get(keys.size() - 1).t;
    }

    /** The camera at {@code time}: free and exact (the path is the motion), held at its ends. */
    public Shot at(float time) {
        if (travel != null && keys.size() > 2) return even(time);
        int n = keys.size();
        if (n == 0) return new Shot(Vec3.ZERO, new Vec3(0, 0, 1), 70, 0, false).asExact();
        if (n == 1 || time <= keys.get(0).t) return shot(keys.get(0));
        if (time >= keys.get(n - 1).t) return shot(keys.get(n - 1));
        int i = 0;
        while (i < n - 2 && keys.get(i + 1).t <= time) i++;
        Key a = keys.get(i), b = keys.get(i + 1);
        float u = (time - a.t) / Math.max(1e-4F, b.t - a.t);
        // a local ease bends time; SPLINE leaves it linear and lets the spline carry speed through the key
        float k = b.ease == Ease.SPLINE ? u : b.ease.shape(u);
        Key p0 = keys.get(Math.max(0, i - 1)), p3 = keys.get(Math.min(n - 1, i + 2));
        Vec3 eye = catmull(p0.eye, a.eye, b.eye, p3.eye, k);
        Vec3 look = catmull(p0.look, a.look, b.look, p3.look, k);
        float fov = cubic(p0.fov, a.fov, b.fov, p3.fov, k);
        float roll = cubic(p0.roll, a.roll, b.roll, p3.roll, k);
        return new Shot(eye, look, fov, roll, false).asExact();
    }

    private static final int SAMPLES = 64;

    /** The path at an even speed: the eased fraction of its length, found in a table of the length along it. */
    private Shot even(float time) {
        int n = keys.size(), segs = n - 1, m = segs * SAMPLES;
        if (table == null) {
            double[] tab = new double[m + 1];
            Vec3 last = place(0);
            for (int j = 1; j <= m; j++) {
                Vec3 p = place(j / (double) SAMPLES);
                tab[j] = tab[j - 1] + p.distanceTo(last);
                last = p;
            }
            table = tab;
        }
        float k = travel.shape((time - start()) / Math.max(1e-4F, end() - start()));
        double want = k * table[m];
        int lo = 0, hi = m;
        while (hi - lo > 1) {
            int mid = (lo + hi) >>> 1;
            if (table[mid] < want) lo = mid; else hi = mid;
        }
        double span = table[hi] - table[lo];
        double s = (lo + (span < 1e-9 ? 0 : (want - table[lo]) / span)) / SAMPLES;
        int i = Math.min(segs - 1, (int) Math.floor(s));
        float u = (float) (s - i);
        Key a = keys.get(i), b = keys.get(i + 1), p0 = keys.get(Math.max(0, i - 1)), p3 = keys.get(Math.min(n - 1, i + 2));
        return new Shot(catmull(p0.eye, a.eye, b.eye, p3.eye, u), catmull(p0.look, a.look, b.look, p3.look, u), cubic(p0.fov, a.fov, b.fov, p3.fov, u),
                cubic(p0.roll, a.roll, b.roll, p3.roll, u), false).asExact();
    }

    /** The eye at spline parameter {@code s} (segment index + fraction). */
    private Vec3 place(double s) {
        int n = keys.size(), i = Math.min(n - 2, (int) Math.floor(s));
        float u = (float) (s - i);
        Key a = keys.get(i), b = keys.get(i + 1), p0 = keys.get(Math.max(0, i - 1)), p3 = keys.get(Math.min(n - 1, i + 2));
        return catmull(p0.eye, a.eye, b.eye, p3.eye, u);
    }

    private static Shot shot(Key k) {
        return new Shot(k.eye, k.look, k.fov, k.roll, false).asExact();
    }

    /** Centripetal Catmull-Rom (alpha 0.5) through p1..p2, with p0 and p3 as the neighbours (doubled at the ends). */
    static Vec3 catmull(Vec3 p0, Vec3 p1, Vec3 p2, Vec3 p3, float u) {
        if (p0 == p1) p0 = p1.add(p1.subtract(p2));
        if (p3 == p2) p3 = p2.add(p2.subtract(p1));
        double t0 = 0;
        double t1 = t0 + knot(p0, p1);
        double t2 = t1 + knot(p1, p2);
        double t3 = t2 + knot(p2, p3);
        if (t2 - t1 < 1e-6) return p1;
        double t = Mth.lerp(u, t1, t2);
        Vec3 a1 = mix(p0, p1, t0, t1, t), a2 = mix(p1, p2, t1, t2, t), a3 = mix(p2, p3, t2, t3, t);
        Vec3 b1 = mix(a1, a2, t0, t2, t), b2 = mix(a2, a3, t1, t3, t);
        return mix(b1, b2, t1, t2, t);
    }

    private static double knot(Vec3 a, Vec3 b) {
        return Math.max(1e-4, Math.sqrt(a.distanceTo(b)));
    }

    private static Vec3 mix(Vec3 a, Vec3 b, double ta, double tb, double t) {
        double d = tb - ta;
        if (Math.abs(d) < 1e-9) return a;
        return a.scale((tb - t) / d).add(b.scale((t - ta) / d));
    }

    /** A Catmull-Rom (uniform) through v1..v2 for a number, clamped so it never overshoots its two keys. */
    private static float cubic(float v0, float v1, float v2, float v3, float u) {
        float m1 = (v2 - v0) * 0.5F, m2 = (v3 - v1) * 0.5F;
        if ((v2 - v1) * m1 <= 0) m1 = 0;
        if ((v2 - v1) * m2 <= 0) m2 = 0;
        float u2 = u * u, u3 = u2 * u;
        float r = (2 * u3 - 3 * u2 + 1) * v1 + (u3 - 2 * u2 + u) * m1 + (-2 * u3 + 3 * u2) * v2 + (u3 - u2) * m2;
        float lo = Math.min(v1, v2), hi = Math.max(v1, v2);
        return Mth.clamp(r, lo, hi);
    }
}
