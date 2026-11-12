package com.groid.cinematics.vfx;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;

/**
 * GROID: a number of an effect (docs/VFX.md "Numbers"): a constant ({@code 2}), a range picked once at spawn ({@code [1, 3]}), or a curve over the
 * life of a particle or a mesh ({@code [[0, 0], [0.2, 1, "out"], [1, 0]]}: time 0..1, value, the ease into that key). A curve is baked into a small
 * table when the file loads, so reading it per particle per frame is one lookup and one lerp.
 */
public final class VfxCurve {
    public static final VfxCurve ZERO = new VfxCurve(0, 0, null), ONE = new VfxCurve(1, 1, null);
    private static final int N = 33;

    public final float min, max;
    private final float[] lut;

    private VfxCurve(float min, float max, float[] lut) {
        this.min = min;
        this.max = max;
        this.lut = lut;
    }

    public static VfxCurve of(float v) {
        return new VfxCurve(v, v, null);
    }

    public static VfxCurve range(float a, float b) {
        return new VfxCurve(a, b, null);
    }

    /** True for a curve over life; false for a constant or a range (then {@link #pick} gives the value). */
    public boolean overLife() {
        return lut != null;
    }

    /** A constant or a range: the value for a random {@code r} in 0..1. A curve: its value at 0. */
    public float pick(float r) {
        return lut != null ? lut[0] : min + (max - min) * r;
    }

    /** A curve: its value at {@code t} (0..1). A constant or a range: {@code pick(r)}. */
    public float at(float t, float r) {
        if (lut == null) return min + (max - min) * r;
        if (t <= 0) return lut[0];
        if (t >= 1) return lut[N - 1];
        float f = t * (N - 1);
        int i = (int) f;
        return lut[i] + (lut[i + 1] - lut[i]) * (f - i);
    }

    public float at(float t) {
        return at(t, 0.5F);
    }

    public static VfxCurve parse(JsonElement e, VfxCurve dflt) {
        if (e == null || e.isJsonNull()) return dflt;
        if (e.isJsonPrimitive()) return of(e.getAsFloat());
        JsonArray a = e.getAsJsonArray();
        if (a.size() == 0) return dflt;
        if (a.get(0).isJsonPrimitive()) {
            if (a.size() == 1) return of(a.get(0).getAsFloat());
            return range(a.get(0).getAsFloat(), a.get(1).getAsFloat());
        }
        int n = a.size();
        float[] kt = new float[n], kv = new float[n];
        String[] ease = new String[n];
        for (int i = 0; i < n; i++) {
            JsonArray k = a.get(i).getAsJsonArray();
            kt[i] = k.get(0).getAsFloat();
            kv[i] = k.get(1).getAsFloat();
            ease[i] = k.size() > 2 ? k.get(2).getAsString() : "linear";
        }
        float[] lut = new float[N];
        float lo = Float.MAX_VALUE, hi = -Float.MAX_VALUE;
        for (int s = 0; s < N; s++) {
            float t = s / (float) (N - 1);
            lut[s] = sample(kt, kv, ease, t);
            lo = Math.min(lo, lut[s]);
            hi = Math.max(hi, lut[s]);
        }
        return new VfxCurve(lo, hi, lut);
    }

    private static float sample(float[] kt, float[] kv, String[] ease, float t) {
        if (t <= kt[0]) return kv[0];
        for (int i = 1; i < kt.length; i++) {
            if (t <= kt[i]) {
                float u = (t - kt[i - 1]) / Math.max(1e-6F, kt[i] - kt[i - 1]);
                return kv[i - 1] + (kv[i] - kv[i - 1]) * ease(ease[i], u);
            }
        }
        return kv[kv.length - 1];
    }

    /** The eases a key may name (the same in tools/vfx_editor). */
    public static float ease(String e, float u) {
        switch (e) {
            case "in": return u * u;
            case "out": return 1 - (1 - u) * (1 - u);
            case "in3": return u * u * u;
            case "out3": { float v = 1 - u; return 1 - v * v * v; }
            case "smooth": return u * u * (3 - 2 * u);
            case "step": return u < 1 ? 0 : 1;
            case "back": { float c = 1.70158F, v = u - 1; return 1 + (c + 1) * v * v * v + c * v * v; }     // overshoots, then settles
            default: return u;
        }
    }
}
