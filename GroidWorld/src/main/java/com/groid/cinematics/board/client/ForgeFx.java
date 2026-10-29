package com.groid.cinematics.board.client;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * The champion's forge theme, drawn with flat fills like the rest of the game's GUI: soot-black iron plates with rivets, molten cracks with
 * heat running along them, embers rising, a glow of heat from below, anvil sparks that fly up and fall. The board in the world and the Hall
 * of Champions it opens to share it. Times are wall-clock ms.
 */
public final class ForgeFx {
    /** Ember orange (the accent), ash (light text), steel (the one cool colour), white heat, the iron's warm edge, a spark. */
    public static final int EMBER = 0xFF7A1F, ASH = 0xEAD7C0, STEEL = 0x9FC6D8, HOT = 0xFFE6B0, EDGE = 0x9A5A2E, SPARK = 0xFFB347;
    /** The iron, darkest first: the soot behind everything, a plate, a raised or hovered plate, the seams and rules. */
    public static final int SOOT = 0x110B08, PLATE = 0x1C1410, PLATE_HI = 0x33221A, SEAM = 0x4A3426;
    /** Labels, hints, and what is not there yet. */
    public static final int DIM = 0xB09680, FAINT = 0x7A6656;
    /** Metal cooling: white heat, yellow, orange, cherry, dull red. */
    private static final int[] HEAT = {0xFFF4D6, 0xFFD24A, 0xFF8A1F, 0xD6401A, 0x7A1C10};
    private static final List<Spark> SPARKS = new ArrayList<>();
    private static long nextShower = -1;

    private ForgeFx() {}

    // ---------------------------------------------------------------- basics

    public static int argb(int rgb, float a) {
        return Mth.clamp((int) (a * 255), 0, 255) << 24 | rgb & 0xFFFFFF;
    }

    public static void fill(GuiGraphics g, float x0, float y0, float x1, float y1, int rgb, float a) {
        if (a > 0.004f) g.fill(Math.round(x0), Math.round(y0), Math.round(x1), Math.round(y1), argb(rgb, Math.min(1, a)));
    }

    public static float hash(int n) {
        n = n << 13 ^ n;
        int m = n * (n * n * 15731 + 789221) + 1376312589 & Integer.MAX_VALUE;
        return (float) m / Integer.MAX_VALUE;
    }

    public static float clamp01(float t) {
        return Mth.clamp(t, 0, 1);
    }

    public static float easeOutBack(float t) {
        t = clamp01(t);
        float c1 = 1.70158f, c3 = c1 + 1, u = t - 1;
        return 1 + c3 * u * u * u + c1 * u * u;
    }

    /** Smoothstepped keyframes. */
    public static float keys(float t, float[] ts, float[] vs) {
        if (t <= ts[0]) return vs[0];
        for (int i = 0; i < ts.length - 1; i++)
            if (t <= ts[i + 1]) {
                float k = (t - ts[i]) / (ts[i + 1] - ts[i]);
                k = k * k * (3 - 2 * k);
                return vs[i] + (vs[i + 1] - vs[i]) * k;
            }
        return vs[vs.length - 1];
    }

    /** The panel's entrance: dropped onto the anvil, a jolt, settled ({@code t} 0..1). */
    public static float popScale(float t) {
        return keys(t, new float[]{0, .45f, .75f, 1}, new float[]{.6f, 1.03f, .995f, 1});
    }

    public static float popSquash(float t) {
        return keys(t, new float[]{0, .3f, 1}, new float[]{.85f, 1, 1});
    }

    public static int lerp(int a, int b, float k) {
        int r = (int) Mth.lerp(k, a >> 16 & 255, b >> 16 & 255), gr = (int) Mth.lerp(k, a >> 8 & 255, b >> 8 & 255), bl = (int) Mth.lerp(k, a & 255, b & 255);
        return r << 16 | gr << 8 | bl;
    }

    /** Metal at {@code t}: 0 white hot, 1 dull red. */
    public static int heat(float t) {
        t = clamp01(t) * (HEAT.length - 1);
        int i = Math.min(HEAT.length - 2, (int) t);
        return lerp(HEAT[i], HEAT[i + 1], t - i);
    }

    // ---------------------------------------------------------------- text

    /** Text at alpha {@code a} (the font draws anything under 4/255 opaque, so faint text is skipped). */
    public static void text(GuiGraphics g, String s, float x, float y, int rgb, float a) {
        if (a < 0.03f) return;
        g.drawString(font(), s, Math.round(x), Math.round(y), argb(rgb, a), true);
    }

    public static void textR(GuiGraphics g, String s, float right, float y, int rgb, float a) {
        text(g, s, right - font().width(s), y, rgb, a);
    }

    public static void textC(GuiGraphics g, String s, float cx, float y, int rgb, float a) {
        text(g, s, cx - font().width(s) / 2f, y, rgb, a);
    }

    /** Text {@code k} times the size, its top left at (x, y). */
    public static void big(GuiGraphics g, String s, float x, float y, float k, int rgb, float a) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(k, k, 1);
        text(g, s, 0, 0, rgb, a);
        g.pose().popPose();
    }

    /** A highlight sweeping through the text letter by letter. */
    public static void shimmer(GuiGraphics g, String s, float x, float y, int base, int hi, float t, float a) {
        if (a < 0.03f) return;
        float sweep = (t * 0.5f) % (s.length() + 14) - 5;
        Font f = font();
        for (int i = 0; i < s.length(); i++) {
            float k = clamp01(1 - Math.abs(i - sweep) / 3f);
            String ch = String.valueOf(s.charAt(i));
            g.drawString(f, ch, Math.round(x), Math.round(y), argb(lerp(base, hi, k), a), true);
            x += f.width(ch);
        }
    }

    /**
     * Text fresh off the anvil, {@code k} times the size: each letter its own heat, a wave of white heat rolling through, a soft glow behind
     * it. {@code cool} 0 keeps it white-hot, 1 lets it fall to orange between the waves.
     */
    public static void molten(GuiGraphics g, String s, float x, float y, float k, float t, float cool, float a) {
        if (a < 0.03f) return;
        Font f = font();
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(k, k, 1);
        float wave = (t * 0.35f) % (s.length() + 10) - 5, cx = 0;
        int w = f.width(s);
        fill(g, -2, 2, w + 2, 7, EMBER, .10f * a);                                                   // the glow behind the letters
        fill(g, -1, 1, w + 1, 8, EMBER, .08f * a);
        for (int i = 0; i < s.length(); i++) {
            float hot = clamp01(1 - Math.abs(i - wave) / 3.5f), flick = .08f * Mth.sin(t * .4f + i * 1.7f);
            String ch = String.valueOf(s.charAt(i));
            g.drawString(f, ch, Math.round(cx), 0, argb(heat(cool * (.55f + flick) * (1 - hot)), a), true);
            cx += f.width(ch);
        }
        g.pose().popPose();
    }

    /** {@code s} cut to {@code w} px with "..". */
    public static String cut(String s, int w) {
        Font f = font();
        if (f.width(s) <= w) return s;
        while (s.length() > 1 && f.width(s + "..") > w) s = s.substring(0, s.length() - 1);
        return s + "..";
    }

    /** {@code s} cut to {@code w} px as the ranked rows draw it: bold (a pixel wider a letter) for the top three. */
    public static String cut(String s, int w, int rank) {
        if (rank >= 3) return cut(s, w);
        Font f = font();
        if (f.width(s) + s.length() <= w) return s;
        while (s.length() > 1 && f.width(s + "..") + s.length() + 2 > w) s = s.substring(0, s.length() - 1);
        return s + "..";
    }

    public static Font font() {
        return Minecraft.getInstance().font;
    }

    /** Set while drawing into a texture of its own, where the window's scissor does not apply: clipping is skipped. */
    public static boolean offscreen;

    /** A scissor over the box as the pose has moved and scaled it (the game's scissor takes screen coordinates). */
    public static void clip(GuiGraphics g, float x0, float y0, float x1, float y1) {
        if (offscreen) return;
        org.joml.Vector3f a = g.pose().last().pose().transformPosition(x0, y0, 0, new org.joml.Vector3f()), b = g.pose().last().pose().transformPosition(x1, y1, 0, new org.joml.Vector3f());
        g.enableScissor((int) Math.floor(Math.min(a.x, b.x)), (int) Math.floor(Math.min(a.y, b.y)), (int) Math.ceil(Math.max(a.x, b.x)), (int) Math.ceil(Math.max(a.y, b.y)));
    }

    public static void unclip(GuiGraphics g) {
        if (!offscreen) g.disableScissor();
    }

    public static void sprite(GuiGraphics g, ResourceLocation id, float x, float y, int w, int h, float a) {
        if (a <= 0.01f) return;
        RenderSystem.enableBlend();
        RenderSystem.setShaderColor(1, 1, 1, Math.min(1, a));
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.blit(id, 0, 0, 0, 0, w, h, w, h);
        g.pose().popPose();
        RenderSystem.setShaderColor(1, 1, 1, 1);
    }

    /** A glint of white heat, four short rays flaring and turning, centred on (x, y). */
    public static void glint(GuiGraphics g, float x, float y, long now) {
        float tw = .5f + .5f * Mth.sin(now / 160f);
        int r = 2 + Math.round(2 * tw);
        boolean diag = now / 400 % 2 == 0;
        for (int k = 1; k <= r; k++) {
            float a = (1 - k / (r + 1f)) * (.6f + .4f * tw);
            int c = k == 1 ? HOT : SPARK;
            int dx = diag ? k : 0, dy = diag ? k : 0;
            if (diag) {
                fill(g, x + dx, y + dy, x + dx + 1, y + dy + 1, c, a);
                fill(g, x - dx, y - dy, x - dx + 1, y - dy + 1, c, a);
                fill(g, x + dx, y - dy, x + dx + 1, y - dy + 1, c, a);
                fill(g, x - dx, y + dy, x - dx + 1, y + dy + 1, c, a);
            } else {
                fill(g, x + k, y, x + k + 1, y + 1, c, a);
                fill(g, x - k, y, x - k + 1, y + 1, c, a);
                fill(g, x, y + k, x + 1, y + k + 1, c, a);
                fill(g, x, y - k, x + 1, y - k + 1, c, a);
            }
        }
        fill(g, x, y, x + 1, y + 1, 0xFFFFFF, 1);
    }

    // ---------------------------------------------------------------- iron

    public static void frame(GuiGraphics g, float x, float y, float w, float h, int t, int rgb, float a) {
        if (w <= 2 * t || h <= 2 * t) return;
        fill(g, x + t, y, x + w - t, y + t, rgb, a);
        fill(g, x + t, y + h - t, x + w - t, y + h, rgb, a);
        fill(g, x, y + t, x + t, y + h - t, rgb, a);
        fill(g, x + w - t, y + t, x + w, y + h - t, rgb, a);
    }

    /** Four fading rings outside the box: heat coming off it. */
    public static void glow(GuiGraphics g, float x, float y, float w, float h, int rgb, float s) {
        float[] rings = {0.42f, 0.26f, 0.14f, 0.06f};
        for (int i = 0; i < rings.length; i++) frame(g, x - i - 1, y - i - 1, w + 2 * (i + 1), h + 2 * (i + 1), 1, rgb, rings[i] * s);
    }

    /** A rivet: a lit head, its shadow below and right. */
    public static void rivet(GuiGraphics g, float x, float y, float a) {
        fill(g, x, y, x + 2, y + 2, 0x6E5A4C, a);
        fill(g, x, y, x + 1, y + 1, 0xB49A84, a);
        fill(g, x + 1, y + 2, x + 3, y + 3, 0x000000, .5f * a);
        fill(g, x + 2, y + 1, x + 3, y + 2, 0x000000, .5f * a);
    }

    /** An iron plate: its face, lit on the top and left edges and shadowed on the others, a rivet in each corner when it is tall enough to keep them off its words. */
    public static void plate(GuiGraphics g, float x, float y, float w, float h, int face, float a) {
        fill(g, x, y, x + w, y + h, face, a);
        fill(g, x, y, x + w, y + 1, lerp(face, 0xC8A890, .35f), a);
        fill(g, x, y + 1, x + 1, y + h, lerp(face, 0xC8A890, .2f), a);
        fill(g, x + 1, y + h - 1, x + w, y + h, 0x000000, .55f * a);
        fill(g, x + w - 1, y + 1, x + w, y + h - 1, 0x000000, .4f * a);
        if (w >= 24 && h >= 26) {
            rivet(g, x + 2, y + 2, a);
            rivet(g, x + w - 5, y + 2, a);
            rivet(g, x + 2, y + h - 5, a);
            rivet(g, x + w - 5, y + h - 5, a);
        }
    }

    /** The heavy outer frame: a bevelled iron band {@code t} px wide with rivets along it, a hot seam on its inner edge. */
    public static void bezel(GuiGraphics g, float x, float y, float w, float h, int t, long now, float a) {
        int iron = 0x2A201B;
        fill(g, x, y, x + w, y + t, iron, a);
        fill(g, x, y + h - t, x + w, y + h, iron, a);
        fill(g, x, y + t, x + t, y + h - t, iron, a);
        fill(g, x + w - t, y + t, x + w, y + h - t, iron, a);
        frame(g, x, y, w, h, 1, 0x5C4A3E, a);                                                        // its lit outer lip
        frame(g, x + t - 1, y + t - 1, w - 2 * t + 2, h - 2 * t + 2, 1, 0x000000, .6f * a);
        float pulse = .55f + .25f * Mth.sin(now / 900f);
        frame(g, x + t, y + t, w - 2 * t, h - 2 * t, 1, EMBER, pulse * a);                           // the hot seam inside it
        int step = 22;
        for (float rx = x + 6; rx < x + w - 6; rx += step) {
            rivet(g, rx, y + t / 2f - 1, a);
            rivet(g, rx, y + h - t / 2f - 1, a);
        }
        for (float ry = y + 6 + step; ry < y + h - 6 - step / 2f; ry += step) {
            rivet(g, x + t / 2f - 1, ry, a);
            rivet(g, x + w - t / 2f - 1, ry, a);
        }
    }

    /** Soot and scale over a plate: blotches a shade darker or lighter, fixed by {@code seed}, so the iron is not a flat colour. */
    public static void scale(GuiGraphics g, float x0, float y0, float w, float h, int seed, float a) {
        int n = Math.round(w * h / 160);
        for (int i = 0; i < n; i++) {
            float bx = x0 + hash(seed + i * 3) * w, by = y0 + hash(seed + i * 3 + 1) * h, s = 2 + hash(seed + i * 3 + 2) * 6;
            fill(g, bx, by, Math.min(x0 + w, bx + s), Math.min(y0 + h, by + Math.max(1, s / 3)), i % 3 == 0 ? 0x3A2C24 : 0x000000, (i % 3 == 0 ? .22f : .28f) * a);
        }
    }

    /** Heat rising from the foot of the box, wavering. */
    public static void heatGlow(GuiGraphics g, float x0, float y0, float w, float h, long now, float a) {
        int band = 2;
        for (int k = 0; k < h; k += band) {
            float t = k / h, wave = .5f + .5f * Mth.sin(k * .21f - now / 260f);
            fill(g, x0, y0 + h - k - band, x0 + w, y0 + h - k, lerp(0xD6401A, 0xFF8A1F, t), a * (1 - t) * (1 - t) * (.16f + .05f * wave));
        }
    }

    /** A soft round glow of heat, brightest at its heart. */
    public static void halo(GuiGraphics g, float cx, float cy, int r, int rgb, float a) {
        for (int k = r; k > 0; k -= 2) fill(g, cx - k, cy - k, cx + k, cy + k, rgb, a * (1 - k / (r + 1f)) * 0.35f);
    }

    /** Corner brackets just outside the box: a selection. */
    public static void brackets(GuiGraphics g, float x, float y, float w, float h, int rgb, float a) {
        float o = 3, l = 7, x0 = x - o, y0 = y - o, x1 = x + w + o, y1 = y + h + o;
        fill(g, x0, y0, x0 + l, y0 + 1, rgb, a);
        fill(g, x0, y0, x0 + 1, y0 + l, rgb, a);
        fill(g, x1 - l, y0, x1, y0 + 1, rgb, a);
        fill(g, x1 - 1, y0, x1, y0 + l, rgb, a);
        fill(g, x0, y1 - 1, x0 + l, y1, rgb, a);
        fill(g, x0, y1 - l, x0 + 1, y1, rgb, a);
        fill(g, x1 - l, y1 - 1, x1, y1, rgb, a);
        fill(g, x1 - 1, y1 - l, x1, y1, rgb, a);
    }

    public static void line(GuiGraphics g, float x0, float y0, float x1, float y1, int rgb, float a) {
        int n = Math.max(1, Math.round(Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0))));
        for (int k = 0; k <= n; k++) {
            int x = Math.round(x0 + (x1 - x0) * k / n), y = Math.round(y0 + (y1 - y0) * k / n);
            fill(g, x, y, x + 1, y + 1, rgb, a);
        }
    }

    // ---------------------------------------------------------------- fire

    /**
     * Cracks in the iron with molten metal showing through: {@code count} jagged seams fixed by {@code seed}, each a dull halo under a hot
     * core, with a pulse of heat running along it from end to end.
     */
    public static void cracks(GuiGraphics g, float x0, float y0, float w, float h, long now, int count, int seed, float a) {
        g.drawManaged(() -> {
            for (int c = 0; c < count; c++) {
                int n = seed + c * 53;
                float x = x0 + hash(n) * w, y = y0 + hash(n + 1) * h, dir = hash(n + 2) * Mth.TWO_PI;
                int segs = 10 + (int) (hash(n + 3) * 14);
                float speed = 1400 + hash(n + 4) * 1400, run = (now / speed + hash(n + 5)) % 1.6f;
                for (int s = 0; s < segs; s++) {
                    dir += (hash(n + 10 + s) - .5f) * 1.6f;
                    float nx = Mth.clamp(x + Mth.cos(dir) * 3, x0, x0 + w - 1), ny = Mth.clamp(y + Mth.sin(dir) * 3, y0, y0 + h - 2);
                    float along = s / (float) segs, hot = clamp01(1 - Math.abs(along - run) * 4), taper = 1 - Math.abs(along - .5f) * 1.4f;
                    line(g, x, y + 1, nx, ny + 1, 0x7A1C10, a * .35f * taper);                         // the dull halo
                    line(g, x, y, nx, ny, heat(.75f - .6f * hot), a * (.45f + .55f * hot) * taper);   // the core, heating as the pulse passes
                    x = nx;
                    y = ny;
                }
            }
        });
    }

    /** Embers rising from the foot of the box, swaying, cooling from yellow to red as they climb and going out. */
    public static void embers(GuiGraphics g, float x0, float y0, float w, float h, long now, int count, int seed, float a) {
        g.drawManaged(() -> {
            for (int i = 0; i < count; i++) {
                int n = seed + i * 31;
                float life = 2600 + hash(n) * 3200, ph = ((now + hash(n + 1) * life) % life) / life;
                float x = x0 + hash(n + 2) * w + Mth.sin(now / (500f + hash(n + 3) * 500) + i) * (2 + 4 * ph), y = y0 + h - ph * h * (.6f + .4f * hash(n + 4));
                if (x < x0 || x >= x0 + w - 1) continue;
                float flick = .7f + .3f * Mth.sin(now / 70f + i * 2.3f), fade = ph < .1f ? ph / .1f : 1 - ph;
                int size = hash(n + 5) > .8f ? 2 : 1;
                fill(g, x, y, x + size, y + size, heat(.15f + .8f * ph), a * fade * flick);
            }
        });
    }

    // ---------------------------------------------------------------- sparks

    private static final class Spark {
        float x, y, vx, vy, grav = 260;
        long born, life = 600;
        int rgb = 0xFFFFFF;
    }

    /** Anvil sparks out of (x, y): thrown up and out, falling, cooling to {@code rgb} as they go. */
    public static void burst(float x, float y, int rgb, int n) {
        long now = net.minecraft.Util.getMillis();
        int seed = (int) now;
        for (int i = 0; i < n; i++) {
            float an = -Mth.HALF_PI + (hash(seed + i * 7) - .5f) * 2.6f, sp = 60 + hash(seed + i * 7 + 1) * 90;
            Spark s = new Spark();
            s.x = x;
            s.y = y;
            s.vx = Mth.cos(an) * sp;
            s.vy = Mth.sin(an) * sp;
            s.rgb = i % 3 == 0 ? rgb : SPARK;
            s.born = now;
            s.life = 380 + (long) (hash(seed + i * 7 + 2) * 360);
            SPARKS.add(s);
        }
    }

    /** The hammer comes down: a flash of white heat over the box, gone in {@code 380} ms ({@code age} ms since it struck). */
    public static void strike(GuiGraphics g, float x, float y, float w, float h, long age) {
        if (age < 0 || age >= 380) return;
        float t = age / 380f;
        fill(g, x, y, x + w, y + h, HOT, .22f * (1 - t) * (1 - t));
        frame(g, x, y, w, h, 2, 0xFFFFFF, .9f * (1 - t));
    }

    /** Now and then a shower of sparks off a point along a top edge, as if struck. */
    public static void showers(float x, float y, float w, long now) {
        if (nextShower < 0 || now < nextShower - 60000) nextShower = now + 1800;
        if (now < nextShower) return;
        int n = (int) (now / 13);
        burst(x + w * (.1f + .8f * hash(n)), y, EMBER, 10 + (int) (hash(n + 1) * 8));
        nextShower = now + 3500 + (long) (hash(n + 2) * 4500);
    }

    public static void sparks(GuiGraphics g, long now) {
        for (Iterator<Spark> it = SPARKS.iterator(); it.hasNext(); ) {
            Spark s = it.next();
            long age = now - s.born;
            if (age < 0) continue;
            if (age > s.life) {
                it.remove();
                continue;
            }
            float t = age / 1000f, x = s.x + s.vx * t, y = s.y + s.vy * t + .5f * s.grav * t * t, k = (float) age / s.life;
            float px = x - s.vx * .02f, py = y - (s.vy + s.grav * t) * .02f;                         // a short streak behind it
            line(g, px, py, x, y, lerp(HOT, s.rgb, k), 1 - k * k);
        }
    }
}
