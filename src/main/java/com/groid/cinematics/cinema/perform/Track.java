package com.groid.cinematics.cinema.perform;

import java.util.Arrays;

/**
 * One animated number: keys (time, value, how it arrives), sampled at any time. Before the first key and after the last it
 * holds. Between keys a {@link Ease#SPLINE} segment is a monotone cubic Hermite (Fritsch-Carlson), so a value passes through
 * its keys without stopping and never overshoots them; a key reached by any other ease stands still there.
 */
public final class Track {
    private final float[] t, v, m;
    private final Ease[] e;

    Track(float[] t, float[] v, Ease[] e) {
        this.t = t;
        this.v = v;
        this.e = e;
        int n = t.length;
        m = new float[n];
        if (n < 3) return;
        float[] d = new float[n - 1], h = new float[n - 1];
        for (int i = 0; i < n - 1; i++) {
            h[i] = Math.max(1e-4F, t[i + 1] - t[i]);
            d[i] = (v[i + 1] - v[i]) / h[i];
        }
        for (int i = 1; i < n - 1; i++) {
            // a key reached or left by a local ease stands still
            if (e[i] != Ease.SPLINE || e[i + 1] != Ease.SPLINE) continue;
            if (d[i - 1] * d[i] <= 0) continue;
            float w1 = 2 * h[i] + h[i - 1], w2 = h[i] + 2 * h[i - 1];
            m[i] = (w1 + w2) / (w1 / d[i - 1] + w2 / d[i]);
        }
    }

    /** A track from keys written in order: {@code Track.of().key(0, 0).key(40, 5, Ease.INOUT).build()}. */
    public static Builder of() {
        return new Builder();
    }

    public static final class Builder {
        private final java.util.List<float[]> keys = new java.util.ArrayList<>();
        private final java.util.List<Ease> eases = new java.util.ArrayList<>();

        public Builder key(float t, float v, Ease e) {
            keys.add(new float[]{t, v});
            eases.add(e);
            return this;
        }

        public Builder key(float t, float v) {
            return key(t, v, Ease.SPLINE);
        }

        public Track build() {
            int n = keys.size();
            float[] t = new float[n], v = new float[n];
            Ease[] e = new Ease[n];
            for (int i = 0; i < n; i++) {
                t[i] = keys.get(i)[0];
                v[i] = keys.get(i)[1];
                e[i] = eases.get(i);
            }
            return new Track(t, v, e);
        }
    }

    public float at(float time) {
        int n = t.length;
        if (n == 0) return 0F;
        if (time <= t[0]) return v[0];
        if (time >= t[n - 1]) return v[n - 1];
        int i = Arrays.binarySearch(t, time);
        if (i < 0) i = -i - 2;
        if (i >= n - 1) return v[n - 1];
        float h = Math.max(1e-4F, t[i + 1] - t[i]), u = (time - t[i]) / h;
        Ease ease = e[i + 1];
        if (ease != Ease.SPLINE) return v[i] + (v[i + 1] - v[i]) * ease.shape(u);
        float u2 = u * u, u3 = u2 * u;
        return (2 * u3 - 3 * u2 + 1) * v[i] + (u3 - 2 * u2 + u) * h * m[i] + (-2 * u3 + 3 * u2) * v[i + 1] + (u3 - u2) * h * m[i + 1];
    }
}
