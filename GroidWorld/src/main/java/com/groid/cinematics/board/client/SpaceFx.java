package com.groid.cinematics.board.client;

import com.groid.cinematics.GroidCinematics;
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
 * The projector's space theme, drawn with flat fills like the rest of the game's GUI: drifting nebula, twinkling stars, comets, the odd
 * UFO, glowing frames with a light running round them, columns of light, warp lines, sparks. After Immersive Screens' space theme (MIT,
 * Vitral; its sprites and licence are in {@code textures/gui/space/}), ported here so the pack does not need that mod. Times are wall-clock ms.
 */
public final class SpaceFx {
    public static final int VIOLET = 0x8A5BFF, LILAC = 0xDCD3FF, ICE = 0xA8E7FF, SHEEN = 0xEDE7FF, FRAME = 0x8A7CFF, MOTE = 0xC8B8FF;
    private static final int[] NEBULA = {0xC040E0, 0x4060F0, 0x30C0D0, 0xF050B0}, STAR = {0xFFFFFF, 0xDCD3FF, 0xA8E7FF, 0xFFD6F4, 0xFFF4C8};
    public static final ResourceLocation STAR4 = sprite("star4"), UFO_0 = sprite("ufo_0"), UFO_1 = sprite("ufo_1"), ROCKET = sprite("rocket");
    private static long nextComet = -1, cometStart = -1, nextUfo = -1, ufoStart = -1;
    private static float cometX, cometY, cometDx, cometDy, ufoY;
    private static boolean ufoRight;
    private static final List<Spark> SPARKS = new ArrayList<>();

    private SpaceFx() {}

    private static ResourceLocation sprite(String n) {
        return new ResourceLocation(GroidCinematics.MOD_ID, "textures/gui/space/" + n + ".png");
    }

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

    public static float easeOutCubic(float t) {
        float u = 1 - clamp01(t);
        return 1 - u * u * u;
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

    /** The panel's entrance: squashed, overshooting, settling ({@code t} 0..1). */
    public static float popScale(float t) {
        return keys(t, new float[]{0, .45f, .75f, 1}, new float[]{.1f, 1.05f, .985f, 1});
    }

    public static float popSquash(float t) {
        return keys(t, new float[]{0, .3f, 1}, new float[]{.4f, 1, 1});
    }

    public static int lerp(int a, int b, float k) {
        int r = (int) Mth.lerp(k, a >> 16 & 255, b >> 16 & 255), gr = (int) Mth.lerp(k, a >> 8 & 255, b >> 8 & 255), bl = (int) Mth.lerp(k, a & 255, b & 255);
        return r << 16 | gr << 8 | bl;
    }

    static float twinkle(long now, int n) {
        return 0.5f + 0.5f * Mth.sin(now / 1000f * (1.2f + hash(n + 5) * 2.4f) + hash(n + 7) * Mth.TWO_PI);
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

    /** The four-point star, spinning and breathing, centred on (x, y). */
    public static void star4(GuiGraphics g, float x, float y, long now) {
        float tw = 0.6f + 0.4f * Mth.sin(now / 180f);
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().mulPose(com.mojang.math.Axis.ZP.rotation(now / 600f));
        g.pose().scale(0.7f + 0.3f * tw, 0.7f + 0.3f * tw, 1);
        sprite(g, STAR4, -3.5f, -3.5f, 7, 7, 1);
        g.pose().popPose();
    }

    // ---------------------------------------------------------------- frames and glows

    public static void frame(GuiGraphics g, float x, float y, float w, float h, int t, int rgb, float a) {
        if (w <= 2 * t || h <= 2 * t) return;
        fill(g, x + t, y, x + w - t, y + t, rgb, a);
        fill(g, x + t, y + h - t, x + w - t, y + h, rgb, a);
        fill(g, x, y + t, x + t, y + h - t, rgb, a);
        fill(g, x + w - t, y + t, x + w, y + h - t, rgb, a);
    }

    /** Four fading rings outside the box. */
    public static void glow(GuiGraphics g, float x, float y, float w, float h, int rgb, float s) {
        float[] rings = {0.42f, 0.26f, 0.14f, 0.06f};
        for (int i = 0; i < rings.length; i++) frame(g, x - i - 1, y - i - 1, w + 2 * (i + 1), h + 2 * (i + 1), 1, rgb, rings[i] * s);
    }

    /** A light running round the box's edge; {@code phase} 0..1 is once round. */
    public static void sheen(GuiGraphics g, float x, float y, float w, float h, int rgb, float phase, float s) {
        int per = (int) (2 * (w + h)), head = Math.round(phase * per);
        for (int k = 0; k < 34; k += 2) {
            int p = Math.floorMod(head - k, per);
            float[] xy = perimeter(x, y, w, h, p);
            fill(g, xy[0], xy[1], xy[0] + 2, xy[1] + 2, rgb, s * (1 - k / 34f));
        }
    }

    private static float[] perimeter(float x, float y, float w, float h, float p) {
        if (p < w) return new float[]{x + p, y};
        p -= w;
        if (p < h) return new float[]{x + w - 2, y + p};
        p -= h;
        if (p < w) return new float[]{x + w - 2 - p, y + h - 2};
        p -= w;
        return new float[]{x, y + h - 2 - Math.min(p, h - 2)};
    }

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

    public static void ring(GuiGraphics g, float cx, float cy, float rx, float ry, int rgb, float a) {
        int n = Math.max(12, Math.round(rx * 2));
        for (int k = 0; k < n; k++) {
            double an = k * Math.PI * 2 / n;
            int x = Math.round(cx + (float) Math.cos(an) * rx), y = Math.round(cy + (float) Math.sin(an) * ry);
            fill(g, x, y, x + 1, y + 1, rgb, a);
        }
    }

    // ---------------------------------------------------------------- space

    /** Soft round clouds of colour, drifting and breathing. */
    public static void nebula(GuiGraphics g, int x0, int y0, int w, int h, long now, float alpha, int seed) {
        float sec = now / 1000f;
        clip(g, x0, y0, x0 + w, y0 + h);
        g.drawManaged(() -> {
            for (int i = 0; i < 4; i++) {
                int n = seed + i * 23;
                float cx = x0 + w * (0.15f + 0.7f * hash(n)) + Mth.sin(sec * 0.07f + i * 1.7f) * w * 0.08f;
                float cy = y0 + h * (0.15f + 0.7f * hash(n + 1)) + Mth.cos(sec * 0.05f + i) * h * 0.08f;
                int r = Math.round(Math.min(w, h) * (0.28f + 0.22f * hash(n + 2)));
                blob(g, cx, cy, r, 0.62f, NEBULA[i % NEBULA.length], alpha * (0.75f + 0.25f * Mth.sin(sec * 0.3f + i * 2)));
            }
        });
        unclip(g);
    }

    private static void blob(GuiGraphics g, float cx, float cy, int radius, float squash, int rgb, float alpha) {
        int ry = Math.max(2, Math.round(radius * squash));
        float[] shells = {1, .78f, .56f, .34f};
        for (int dy = -ry; dy < ry; dy += 2) {
            float v = (dy + 1f) / ry, row = 1 - v * v;
            if (row <= 0) continue;
            for (float k : shells) {
                float inside = row - (1 - k * k);
                if (inside <= 0) continue;
                int half = Math.round(radius * (float) Math.sqrt(inside));
                fill(g, cx - half, cy + dy, cx + half, cy + dy + 2, rgb, alpha * 0.11f);
            }
        }
    }

    /** Stars that twinkle, a few big four-pointed ones; {@code drift} px/s to the left. */
    public static void stars(GuiGraphics g, int x0, int y0, int w, int h, long now, int count, int seed, float alpha, float drift) {
        float shift = now / 1000f * drift;
        g.drawManaged(() -> {
            for (int i = 0; i < count; i++) {
                int n = seed + i * 17;
                float fx = (hash(n + 1) * w - shift * (0.4f + 0.6f * hash(n + 6))) % w;
                if (fx < 0) fx += w;
                int x = x0 + Math.round(fx), y = y0 + Math.round(hash(n + 2) * h);
                float big = hash(n + 3), tw = twinkle(now, n), a = alpha * (0.3f + 0.7f * tw);
                int rgb = STAR[(int) (hash(n + 4) * STAR.length) % STAR.length];
                if (big > 0.96f) {
                    fill(g, x, y - 1, x + 1, y + 2, rgb, a);
                    fill(g, x - 1, y, x + 2, y + 1, rgb, a);
                    if (tw > 0.75f) {
                        fill(g, x, y - 2, x + 1, y + 3, rgb, a * .5f);
                        fill(g, x - 2, y, x + 3, y + 1, rgb, a * .5f);
                    }
                } else if (big > 0.8f) fill(g, x, y, x + 2, y + 1, rgb, a);
                else fill(g, x, y, x + 1, y + 1, rgb, a * .8f);
            }
        });
    }

    /** Every few seconds a comet streaks across. */
    public static void comets(GuiGraphics g, int w, int h, long now) {
        if (nextComet < 0 || now < cometStart - 60000) nextComet = now + 1200;
        if (cometStart < 0 && now >= nextComet) {
            int n = (int) (now / 7);
            boolean right = hash(n) > 0.5f;
            cometStart = now;
            cometX = right ? w * (0.05f + 0.4f * hash(n + 1)) : w * (0.55f + 0.4f * hash(n + 1));
            cometY = h * (0.03f + 0.3f * hash(n + 2));
            cometDx = (right ? 1 : -1) * (220 + 120 * hash(n + 3));
            cometDy = 90 + 70 * hash(n + 4);
            nextComet = now + 2600 + (long) (hash(n + 5) * 3400);
        }
        if (cometStart < 0) return;
        float t = (now - cometStart) / 900f;
        if (t >= 1) {
            cometStart = -1;
            return;
        }
        float a = t < .15f ? t / .15f : t > .7f ? (1 - t) / .3f : 1, s = (now - cometStart) / 1000f;
        float x = cometX + cometDx * s, y = cometY + cometDy * s, len = Mth.sqrt(cometDx * cometDx + cometDy * cometDy), ux = cometDx / len, uy = cometDy / len;
        for (int k = 26; k >= 0; k--) fill(g, x - ux * k, y - uy * k, x - ux * k + 1, y - uy * k + 1, k < 6 ? 0xFFFFFF : MOTE, a * (1 - k / 26f));
        fill(g, x - 1, y, x + 2, y + 1, 0xFFFFFF, a);
        fill(g, x, y - 1, x + 1, y + 2, 0xFFFFFF, a);
    }

    /** Now and then a little UFO wobbles across the top. */
    public static void ufo(GuiGraphics g, int w, int h, long now) {
        if (nextUfo < 0 || now < ufoStart - 60000) nextUfo = now + 6000;
        if (ufoStart < 0 && now >= nextUfo) {
            int n = (int) (now / 11);
            ufoStart = now;
            ufoRight = hash(n) > 0.5f;
            ufoY = h * (0.06f + 0.12f * hash(n + 1));
            nextUfo = now + 14000 + (long) (hash(n + 2) * 8000);
        }
        if (ufoStart < 0) return;
        float t = (now - ufoStart) / 4200f;
        if (t >= 1) {
            ufoStart = -1;
            return;
        }
        float x = ufoRight ? -20 + (w + 40) * t : w + 20 - (w + 40) * t, y = ufoY + Mth.sin(t * Mth.PI * 6) * 4;
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().mulPose(com.mojang.math.Axis.ZP.rotation(Mth.sin(t * Mth.PI * 6 + 1) * 0.1f));
        sprite(g, now / 160 % 2 == 0 ? UFO_0 : UFO_1, -8, -4, 16, 8, 1);
        g.pose().popPose();
    }

    /** A little constellation hung off a corner. */
    public static void constellation(GuiGraphics g, float x, float y, long now) {
        int[][] pts = {{-26, -6}, {-15, -12}, {-6, -5}, {4, -14}, {10, 2}};
        for (int i = 0; i < pts.length - 1; i++) line(g, x + pts[i][0], y + pts[i][1], x + pts[i + 1][0], y + pts[i + 1][1], MOTE, .31f);
        for (int i = 0; i < pts.length; i++) {
            float tw = twinkle(now, 60 + i), px = x + pts[i][0], py = y + pts[i][1], a = .55f + .45f * tw;
            fill(g, px, py - 1, px + 1, py + 2, 0xFFFFFF, a);
            fill(g, px - 1, py, px + 2, py + 1, 0xFFFFFF, a);
            if (tw > .8f) halo(g, px, py, 4, LILAC, .8f);
        }
    }

    /** A column of light widening upward from {@code foot}, motes rising in it, rings spreading at its foot; {@code grow} 0..1 raises it. */
    public static void beam(GuiGraphics g, float cx, float foot, float top, float w, long now, int rgb, float grow) {
        int height = Math.round((foot - top) * grow);
        g.drawManaged(() -> {
            for (int k = 0; k < height; k += 2) {
                float t = k / Math.max(1f, foot - top), half = Math.round(5 + (w * .5f - 5) * t), wave = .5f + .5f * Mth.sin(k * .25f - now / 90f);
                fill(g, cx - half, foot - k - 2, cx + half, foot - k, rgb, (0.13f + 0.08f * wave) * (1 - 0.6f * t));
            }
            for (int i = 0; i < 16; i++) {
                float ph = (now / 1000f * (0.6f + hash(i) * .6f) + hash(i + 40)) % 1, y = Math.round(foot - (foot - top) * ph * grow);
                float t = (foot - y) / Math.max(1f, foot - top), half = Math.round(5 + (w * .5f - 5) * t), x = cx + Math.round((hash(i + 80) - .5f) * 2 * half);
                fill(g, x, y, x + 1, y + 2, SHEEN, .9f * (1 - ph));
            }
            for (int r = 0; r < 2; r++) {
                float ph = ((now + r * 350) % 700) / 700f, rx = Math.round(6 + w * .45f * ph);
                ring(g, cx, foot, rx, Math.max(1, Math.round(rx * .3f)), MOTE, .7f * (1 - ph));
            }
        });
    }

    /** Lines bursting out of a point for the first 450 ms of {@code age}. */
    public static void warp(GuiGraphics g, float cx, float cy, long age, int seed) {
        if (age < 0 || age >= 450) return;
        float t = age / 450f;
        for (int i = 0; i < 26; i++) {
            double an = hash(i * 7 + seed) * Math.PI * 2;
            float r0 = 30 + 160 * t + hash(i * 7 + 1) * 40, r1 = r0 + 18 + 30 * (1 - t), ux = (float) Math.cos(an), uy = (float) Math.sin(an);
            line(g, cx + ux * r0, cy + uy * r0 * .7f, cx + ux * r1, cy + uy * r1 * .7f, i % 3 == 0 ? ICE : LILAC, .8f * (1 - t));
        }
    }

    // ---------------------------------------------------------------- sparks

    private static final class Spark {
        float x, y, vx, vy, grav, size = 2, sx = 1, sy = 1, rot;
        long born, life = 600;
        int rgb = 0xFFFFFF;
        ResourceLocation img;
        int iw, ih;
    }

    /** A ring of sparks out of (x, y). */
    public static void burst(float x, float y, int rgb, int n) {
        long now = net.minecraft.Util.getMillis();
        for (int i = 0; i < n; i++) {
            double an = i * Math.PI * 2 / n;
            Spark s = new Spark();
            s.x = x;
            s.y = y;
            s.vx = (float) Math.cos(an) * 70;
            s.vy = (float) Math.sin(an) * 30;
            s.rgb = i % 2 == 0 ? 0xFFFFFF : rgb;
            s.born = now;
            SPARKS.add(s);
        }
    }

    /** A rocket off from (x, y), trailing fire, with a ring of sparks where it left. */
    public static void rocket(float x, float y) {
        long now = net.minecraft.Util.getMillis();
        float vx = 40, vy = -260;
        Spark r = new Spark();
        r.img = ROCKET;
        r.iw = 8;
        r.ih = 11;
        r.x = x;
        r.y = y;
        r.vx = vx;
        r.vy = vy;
        r.grav = -120;
        r.rot = (float) Math.atan2(vx, -vy);
        r.sx = r.sy = 1.4f;
        r.life = 1300;
        r.born = now;
        SPARKS.add(r);
        for (int i = 0; i < 18; i++) {
            float s = i * .045f;
            Spark f = new Spark();
            f.x = x + vx * s;
            f.y = y + vy * s - 60 * s * s + 9;
            f.vx = (hash(i * 13) - .5f) * 40;
            f.vy = 30 + hash(i * 13 + 1) * 30;
            f.size = 2 + (i % 3 == 0 ? 1 : 0);
            f.rgb = i % 2 == 0 ? 0xFFC870 : 0xFF7AD8;
            f.born = now + (long) (s * 1000);
            f.life = 380;
            SPARKS.add(f);
        }
        burst(x, y, 0xA6E9FF, 14);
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
            float t = age / 1000f, x = s.x + s.vx * t, y = s.y + s.vy * t + .5f * s.grav * t * t, a = 1 - (float) age / s.life;
            if (s.img != null) {
                g.pose().pushPose();
                g.pose().translate(x, y, 0);
                g.pose().mulPose(com.mojang.math.Axis.ZP.rotation(s.rot));
                g.pose().scale(s.sx, s.sy, 1);
                sprite(g, s.img, -s.iw / 2f, -s.ih / 2f, s.iw, s.ih, a);
                g.pose().popPose();
            } else fill(g, x, y, x + s.size * s.sx, y + s.size * s.sy, s.rgb, a);
        }
    }
}
