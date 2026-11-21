package com.groid.cinematics.vfx;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;

/**
 * GROID: a colour over life (docs/VFX.md "Colours"): one colour or keys {@code [[0, "#fff6d8"], [0.3, "tint"], [1, "tint*0.3"]]}. A colour is
 * {@code #rrggbb}, {@code white}, {@code black}, {@code tint} / {@code tint2} (the two colours the caller sends, so one file serves every beast that
 * shares a shape of effect), {@code tint:0.4} (white toward the tint by 0.4: a pale, hot version) or {@code tint*0.4} (the tint darkened). An instance
 * bakes it with its own tints into a table once ({@link #bake}).
 */
public final class VfxGradient {
    public static final VfxGradient WHITE = new VfxGradient(new float[] {0}, new int[] {0xFFFFFF}, new int[] {0}, new float[] {1});
    public static final int N = 33;

    private final float[] kt;
    private final int[] rgb, src;   // src: 0 the colour itself, 1 tint, 2 tint2
    private final float[] k;        // src 1/2: >0 white toward the tint by k (1: the tint); <0 the tint times -k

    private VfxGradient(float[] kt, int[] rgb, int[] src, float[] k) {
        this.kt = kt;
        this.rgb = rgb;
        this.src = src;
        this.k = k;
    }

    /** Whether it reads a tint (an effect whose colours are all fixed ignores the caller's). */
    public boolean tinted() {
        for (int s : src) if (s != 0) return true;
        return false;
    }

    /** A table of {@link #N} colours (0..1 over life) for these tints. */
    public int[] bake(int tint, int tint2) {
        int[] out = new int[N];
        int[] c = new int[kt.length];
        for (int i = 0; i < kt.length; i++) c[i] = resolve(i, tint, tint2);
        for (int s = 0; s < N; s++) {
            float t = s / (float) (N - 1);
            if (t <= kt[0] || kt.length == 1) {
                out[s] = c[0];
                continue;
            }
            int j = 1;
            while (j < kt.length - 1 && t > kt[j]) j++;
            if (t >= kt[kt.length - 1]) {
                out[s] = c[kt.length - 1];
                continue;
            }
            float u = (t - kt[j - 1]) / Math.max(1e-6F, kt[j] - kt[j - 1]);
            out[s] = lerp(c[j - 1], c[j], u);
        }
        return out;
    }

    private int resolve(int i, int tint, int tint2) {
        if (src[i] == 0) return rgb[i];
        int t = src[i] == 1 ? tint : tint2;
        return k[i] >= 0 ? lerp(0xFFFFFF, t, k[i]) : mul(t, -k[i]);
    }

    public static int lerp(int a, int b, float u) {
        int r = (int) (((a >> 16) & 255) + ((((b >> 16) & 255) - ((a >> 16) & 255)) * u));
        int g = (int) (((a >> 8) & 255) + ((((b >> 8) & 255) - ((a >> 8) & 255)) * u));
        int bl = (int) ((a & 255) + (((b & 255) - (a & 255)) * u));
        return (clamp(r) << 16) | (clamp(g) << 8) | clamp(bl);
    }

    public static int mul(int c, float m) {
        return (clamp((int) (((c >> 16) & 255) * m)) << 16) | (clamp((int) (((c >> 8) & 255) * m)) << 8) | clamp((int) ((c & 255) * m));
    }

    private static int clamp(int v) {
        return v < 0 ? 0 : Math.min(255, v);
    }

    public static VfxGradient parse(JsonElement e, VfxGradient dflt) {
        if (e == null || e.isJsonNull()) return dflt;
        if (e.isJsonPrimitive()) return one(e.getAsString(), 0);
        JsonArray a = e.getAsJsonArray();
        int n = a.size();
        float[] kt = new float[n], k = new float[n];
        int[] rgb = new int[n], src = new int[n];
        for (int i = 0; i < n; i++) {
            JsonArray key = a.get(i).getAsJsonArray();
            kt[i] = key.get(0).getAsFloat();
            VfxGradient c = one(key.get(1).getAsString(), kt[i]);
            rgb[i] = c.rgb[0];
            src[i] = c.src[0];
            k[i] = c.k[0];
        }
        return new VfxGradient(kt, rgb, src, k);
    }

    private static VfxGradient one(String s, float t) {
        s = s.trim().toLowerCase(java.util.Locale.ROOT);
        int src = 0, rgb = 0xFFFFFF;
        float k = 1;
        if (s.startsWith("tint")) {
            src = s.startsWith("tint2") ? 2 : 1;
            String rest = s.substring(src == 2 ? 5 : 4);
            if (rest.startsWith(":")) k = Float.parseFloat(rest.substring(1));
            else if (rest.startsWith("*")) k = -Float.parseFloat(rest.substring(1));
        } else if (s.equals("white")) {
            rgb = 0xFFFFFF;
        } else if (s.equals("black")) {
            rgb = 0;
        } else if (s.startsWith("#")) {
            rgb = Integer.parseInt(s.substring(1), 16) & 0xFFFFFF;
        } else {
            throw new IllegalArgumentException("not a colour: " + s);
        }
        return new VfxGradient(new float[] {t}, new int[] {rgb}, new int[] {src}, new float[] {k});
    }
}
