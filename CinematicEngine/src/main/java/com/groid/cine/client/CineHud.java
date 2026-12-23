package com.groid.cine.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * What a scene draws over the frame: the tint and dark edge, flashes, the letterbox with the line being spoken in its lower
 * bar (whole, or typed out as it is said), a boss's title card (Souls style: the name huge and letter-spaced in a burning gradient, a rule
 * drawn out under it, the epithet beneath), a place card in the corner, words floating in the world ({@link #caption}), and the fade to black
 * over all of it.
 */
public final class CineHud {
    /** A title card: {@code c1} to {@code c2} across the name's letters; in, hold and out in ticks. */
    public record Title(Component main, Component sub, int c1, int c2, int in, int hold, int out, float scale) {
        public Title(Component main, Component sub, int c1, int c2, int in, int hold, int out) {
            this(main, sub, c1, c2, in, hold, out, 4.5F);
        }
    }

    @Nullable private static Title title;
    private static long titleAt;
    @Nullable private static Component line;
    @Nullable private static Component speaker;
    private static int speakerColor = 0xFFB040;
    private static long lineUntil;
    /** The subtitle's letters are typed out over this many ticks from {@link #lineAt} (0: shown whole). */
    private static int typeTicks;
    private static long lineAt;
    @Nullable private static Component cardSmall, cardBig;
    private static long cardAt;
    private static int cardTicks;

    /** Words in the world: at a point, or over an entity's head as it moves. */
    private record Caption(Component text, @Nullable Vec3 at, @Nullable Entity on, long from, int ticks) {}

    private static final List<Caption> CAPTIONS = new ArrayList<>();
    @Nullable private static Component barkLine;
    @Nullable private static Component barkWho;
    private static long barkUntil;

    private CineHud() {}

    public static void title(Title t) {
        title = t;
        titleAt = begun();
        CineDebug.note("title " + t.main().getString());
    }

    /** The subtitle in the lower bar for {@code ticks}. */
    public static void say(Component who, int color, Component text, int ticks) {
        speaker = who;
        speakerColor = color;
        line = text;
        typeTicks = 0;
        lineAt = begun();
        // left up a good while after it is said (until the next line replaces it): long lines need reading
        lineUntil = lineAt + ticks + 50;
        CineDebug.note("say " + text.getString());
    }

    /** As {@link #say}, the words typed out over {@code spoken} ticks (the line's own length), so they keep pace with the voice. */
    public static void sayTyped(Component who, int color, Component text, int ticks, int spoken) {
        say(who, color, text, ticks);
        typeTicks = Math.max(1, spoken);
    }

    /**
     * A place card, low on the left: {@code small} (a dimension, a chapter) over {@code big} (the place), in and out over {@code ticks}. Lines
     * of the letterbox are drawn clear of it.
     */
    public static void card(Component small, Component big, int ticks) {
        cardSmall = small;
        cardBig = big;
        cardAt = begun();
        cardTicks = ticks;
        CineDebug.note("card " + big.getString());
    }

    /** Words floating in the world at {@code at} for {@code ticks}, facing the camera, readable through anything in front of them. */
    public static void caption(Component text, Vec3 at, int ticks) {
        CAPTIONS.add(new Caption(text, at, null, begun(), ticks));
        CineDebug.note("caption " + text.getString());
    }

    /** Words over {@code e}'s head for {@code ticks}, carried with it (a speech bubble). */
    public static void speech(Entity e, Component text, int ticks) {
        CAPTIONS.add(new Caption(text, null, e, begun(), ticks));
        CineDebug.note("speech " + text.getString());
    }

    static void clearCaptions() {
        CAPTIONS.clear();
        cardBig = null;
    }

    /** The captions in the world, after particles (camera-relative). */
    static void renderCaptions(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float pt) {
        if (CAPTIONS.isEmpty()) return;
        Minecraft mc = Minecraft.getInstance();
        long now = gameTime();
        CAPTIONS.removeIf(c -> now >= c.from + c.ticks || (c.on != null && c.on.isRemoved()));
        Font font = mc.font;
        var camRot = mc.gameRenderer.getMainCamera().rotation();
        for (Caption c : CAPTIONS) {
            Vec3 p = c.on != null ? c.on.getPosition(pt).add(0, c.on.getBbHeight() + 0.6, 0) : c.at;
            float age = now - c.from + pt;
            float a = Mth.clamp(Math.min(age / 8F, (c.ticks - age) / 8F), 0, 1);
            if (a <= 0.02F) continue;
            pose.pushPose();
            pose.translate(p.x - cam.x, p.y - cam.y, p.z - cam.z);
            pose.mulPose(camRot);
            // a fixed size on screen whatever the distance, so a caption across a hall reads as well as one close by
            float scale = 0.025F * (float) Math.max(1.0, p.distanceTo(cam) / 8.0);
            pose.scale(-scale, -scale, scale);
            var mat = pose.last().pose();
            var rows = font.split(c.text, 220);
            float y = -rows.size() * 5.5F;
            int alpha = (int) (a * 255);
            for (FormattedCharSequence row : rows) {
                float x = -font.width(row) / 2F;
                font.drawInBatch(row, x, y, (alpha << 24) | 0xF2EDE4, false, mat, buffers, Font.DisplayMode.SEE_THROUGH, (int) (a * 0x60) << 24,
                        LightTexture.FULL_BRIGHT);
                y += 11;
            }
            pose.popPose();
        }
        buffers.endBatch();
    }

    /** A boss's line in the fight: small, above the hotbar, outside any scene. */
    public static void bark(Component who, Component text, int ticks) {
        barkWho = who;
        barkLine = text;
        barkUntil = gameTime() + ticks + 30;
    }

    public static boolean hasBark() {
        return barkLine != null && gameTime() < barkUntil;
    }

    public static boolean hasTitle() {
        return title != null;
    }

    public static void clear() {
        title = null;
        line = null;
        cardBig = null;
    }

    public static boolean hasCard() {
        return cardBig != null;
    }

    /** When something said or shown now began: earlier than now if its cue is late (the game hung), so it goes when it would have. */
    private static long begun() {
        return gameTime() - CineSound.late();
    }

    private static long gameTime() {
        return GameClock.time();
    }

    static void render(GuiGraphics g, int w, int h, float pt) {
        Minecraft mc = Minecraft.getInstance();
        float tint = CineFx.tint(pt);
        if (tint > 0.004F) g.fill(0, 0, w, h, ((int) (Mth.clamp(tint, 0, 1) * 255) << 24) | (CineFx.tintColor() & 0xFFFFFF));
        float v = CineFx.vignetteNow(pt);
        if (v > 0.004F) vignette(g, w, h, v);
        SceneCtx c = ClientScenes.ctx();
        CineScript s = ClientScenes.script();
        float fl = CineFx.flash(pt);
        if (fl > 0) g.fill(0, 0, w, h, ((int) (Math.min(1F, fl) * 255) << 24) | (CineFx.flashColor() & 0xFFFFFF));
        float k = CineCamera.bars(pt);
        int bar = Math.round(h * 0.11F * k);
        if (k > 0) {
            g.fill(0, 0, w, bar, 0xFF000000);
            g.fill(0, h - bar, w, h, 0xFF000000);
        }
        if (c != null && s != null) s.hud(c, g, w, h, pt);
        if (title != null) drawTitle(g, mc.font, w, h, pt);
        if (cardBig != null) drawCard(g, mc.font, w, h, pt, Math.max(bar, 26));
        if (line != null && gameTime() < lineUntil && ClientScenes.running()) drawLine(g, mc.font, w, h, Math.max(bar, 26));
        if (barkLine != null && gameTime() < barkUntil && !ClientScenes.running()) {
            Component full = Component.empty().append(barkWho.copy().withStyle(st -> st.withColor(0xFFB040).withBold(true))).append("  ")
                    .append(barkLine.copy().withStyle(st -> st.withColor(0xF2EDE4)));
            int alpha = Math.max(8, (int) (Mth.clamp((barkUntil - gameTime()) / 12F, 0, 1) * 255));
            var rows = mc.font.split(full, w - 80);
            float y = h - 78 - rows.size() * 11;
            for (FormattedCharSequence row : rows) {
                g.drawString(mc.font, row, (w - mc.font.width(row)) / 2, (int) y, (alpha << 24) | 0xFFFFFF, true);
                y += 11;
            }
        }
        SceneSkip.render(g, w, h, bar);
        float f = CineFx.fade(pt);
        if (f > 0) g.fill(0, 0, w, h, ((int) (Math.min(1F, f) * 255) << 24));
    }

    private static void vignette(GuiGraphics g, int w, int h, float a) {
        int bands = 16;
        for (int i = 0; i < bands; i++) {
            float k0 = 1F - i / (float) bands;
            int alpha = (int) (a * 235 * k0 * k0);
            if (alpha < 4) continue;
            int col = alpha << 24;
            int ix = (int) (w * 0.25F * i / bands);
            int iy = (int) (h * 0.25F * i / bands);
            int bw = (int) (w * 0.25F / bands) + 1;
            int bh = (int) (h * 0.25F / bands) + 1;
            g.fill(ix, iy, ix + bw, h - iy, col);
            g.fill(w - ix - bw, iy, w - ix, h - iy, col);
            g.fill(ix + bw, iy, w - ix - bw, iy + bh, col);
            g.fill(ix + bw, h - iy - bh, w - ix - bw, h - iy, col);
        }
    }

    private static void drawCard(GuiGraphics g, Font font, int w, int h, float pt, int bar) {
        float age = gameTime() - cardAt + pt;
        if (age >= cardTicks) {
            cardBig = null;
            return;
        }
        float a = Math.min(smooth(age / 14F), 1F - smooth((age - cardTicks + 20) / 20F));
        if (a <= 0.02F) return;
        int x = 22, y = h - bar - 46;
        int alpha = (int) (a * 255);
        // the rule grows out first, then the words come up over it
        int rule = (int) (Math.max(font.width(cardBig) * 1.6F, font.width(cardSmall)) * smooth(age / 20F));
        g.fill(x, y + 30, x + rule, y + 31, ((int) (a * 180) << 24) | 0xE8DCC8);
        if (cardSmall != null && !cardSmall.getString().isEmpty())
            g.drawString(font, cardSmall.getString().toUpperCase(java.util.Locale.ROOT), x, y, (Math.max(8, (int) (alpha * 0.8F)) << 24) | 0xBFB4A0, true);
        var pose = g.pose();
        pose.pushPose();
        pose.translate(x, y + 12, 0);
        pose.scale(1.6F, 1.6F, 1);
        g.drawString(font, cardBig, 0, 0, (Math.max(8, alpha) << 24) | 0xF2EDE4, true);
        pose.popPose();
    }

    /** The part of the line shown now: all of it, or as far as it has been typed. */
    private static Component shown(Component text) {
        if (typeTicks <= 0) return text;
        String full = text.getString();
        int n = (int) Mth.clamp((gameTime() - lineAt) / (float) typeTicks * full.length() + 1, 0, full.length());
        return Component.literal(full.substring(0, n)).withStyle(text.getStyle());
    }

    private static void drawLine(GuiGraphics g, Font font, int w, int h, int bar) {
        Component full = Component.empty().append(speaker == null ? Component.empty()
                        : speaker.copy().withStyle(st -> st.withColor(speakerColor).withBold(true)))
                .append(speaker == null ? "" : "  ").append(shown(line).copy().withStyle(st -> st.withColor(0xF2EDE4)));
        // large enough to read at a glance; fades in and out
        float scale = Math.max(1F, Math.min(1.6F, (w - 40) / 420F));
        var rows = font.split(full, (int) ((w - 120) / scale));
        long left = lineUntil - gameTime();
        float a = Mth.clamp(left / 12F, 0, 1);
        int alpha = Math.max(8, (int) (a * 255));
        float lineH = 11 * scale;
        float y = h - Math.max(bar, rows.size() * lineH + 8) + Math.max(3, (Math.max(bar, rows.size() * lineH + 8) - rows.size() * lineH) / 2);
        var pose = g.pose();
        for (FormattedCharSequence row : rows) {
            pose.pushPose();
            pose.translate(w / 2F, y, 0);
            pose.scale(scale, scale, 1);
            g.drawString(font, row, Math.max(-font.width(row) / 2, (int) (8 / scale - w / 2F / scale)) + 1, 0, (alpha << 24) | 0xFFFFFF, true);
            pose.popPose();
            y += lineH;
        }
    }

    private static void drawTitle(GuiGraphics g, Font font, int w, int h, float pt) {
        Title t = title;
        float age = gameTime() - titleAt + pt;
        float total = t.in() + t.hold() + t.out();
        if (age >= total) {
            title = null;
            return;
        }
        float a = age < t.in() ? smooth(age / t.in()) : age < t.in() + t.hold() ? 1F : 1F - smooth((age - t.in() - t.hold()) / t.out());
        if (a <= 0.02F) return;
        String main = t.main().getString();
        float scale = t.scale();
        // letter-spaced: each letter placed by hand, the gap a fifth of an em
        float gap = 2.2F;
        // a name too long for the screen breaks at its spaces into lines, one over the other, then shrinks if a single word is still too wide
        float maxW = w * 0.9F;
        java.util.List<String> lines = new java.util.ArrayList<>();
        String cur = "";
        for (String word : main.split(" ")) {
            String next = cur.isEmpty() ? word : cur + " " + word;
            if (!cur.isEmpty() && lineWidth(font, next, gap) * scale > maxW) {
                lines.add(cur);
                cur = word;
            } else cur = next;
        }
        lines.add(cur);
        float width = 0;
        for (String l : lines) width = Math.max(width, lineWidth(font, l, gap));
        if (width * scale > maxW) scale = maxW / width;
        float lh = 11F * scale;
        float top = h * 0.40F - (lines.size() - 1) * lh / 2F;
        float cy = top + (lines.size() - 1) * lh;
        // the name drifts a touch larger the whole time it is up
        float grow = 1F + 0.06F * (age / total);
        var pose = g.pose();
        int n = main.length();
        int gi = 0;
        for (int ln = 0; ln < lines.size(); ln++) {
            String line = lines.get(ln);
            pose.pushPose();
            pose.translate(w / 2F, top + ln * lh, 0);
            pose.scale(scale * grow, scale * grow, 1);
            float x = -lineWidth(font, line, gap) / 2F;
            for (int i = 0; i < line.length(); i++, gi++) {
                String ch = String.valueOf(line.charAt(i));
                float k = n <= 1 ? 0 : gi / (float) (n - 1);
                // each letter lights a little after the one before it, and flickers like a flame
                float li = Mth.clamp((age - gi * 2.5F) / 8F, 0, 1);
                float flick = 0.85F + 0.15F * (float) Math.sin(age * 0.9 + gi * 1.7);
                int col = lerpColor(t.c1(), t.c2(), k);
                int glowA = (int) (a * li * 70);
                if (glowA >= 4) {
                    // a soft halo: the letter again, offset round itself, faint
                    for (float[] o : new float[][]{{0.6F, 0}, {-0.6F, 0}, {0, 0.6F}, {0, -0.6F}}) {
                        pose.pushPose();
                        pose.translate(o[0], o[1], 0);
                        g.drawString(font, ch, (int) x, -4, (glowA << 24) | (t.c1() & 0xFFFFFF), false);
                        pose.popPose();
                    }
                }
                int alpha = (int) (a * li * 255 * flick);
                if (alpha >= 4) {
                    pose.pushPose();
                    pose.translate(x - (int) x, 0, 0);
                    g.drawString(font, ch, (int) x, -4, (alpha << 24) | (col & 0xFFFFFF), true);
                    pose.popPose();
                }
                x += font.width(ch) + gap;
            }
            pose.popPose();
            gi++;   // the space the line broke at
        }
        // the rule, drawn out from the middle
        float rk = smooth(Mth.clamp((age - 4) / 22F, 0, 1));
        int half = (int) (width * scale * 0.62F * rk);
        int ry = (int) (cy + 7 * scale * grow);
        int ra = (int) (a * 200);
        if (half > 0 && ra >= 4) {
            g.fill(w / 2 - half, ry, w / 2 + half, ry + 1, (ra << 24) | (t.c1() & 0xFFFFFF));
            g.fill(w / 2 - half / 2, ry + 1, w / 2 + half / 2, ry + 2, ((ra / 2) << 24) | (t.c2() & 0xFFFFFF));
        }
        // the epithet, in later
        float sa = a * Mth.clamp((age - 14) / 16F, 0, 1);
        if (sa > 0.02F && !t.sub().getString().isEmpty()) {
            String sub = t.sub().getString();
            float ss = 1.35F;
            float sw = 0;
            for (int i = 0; i < sub.length(); i++) sw += font.width(String.valueOf(sub.charAt(i))) + 1.0F;
            pose.pushPose();
            pose.translate(w / 2F, ry + 9, 0);
            pose.scale(ss, ss, 1);
            float sx = -sw / 2F;
            for (int i = 0; i < sub.length(); i++) {
                String ch = String.valueOf(sub.charAt(i));
                g.drawString(font, ch, (int) sx, 0, ((int) (sa * 235) << 24) | 0xE8DCC8, true);
                sx += font.width(ch) + 1.0F;
            }
            pose.popPose();
        }
    }

    private static float lineWidth(Font font, String s, float gap) {
        float w = 0;
        for (int i = 0; i < s.length(); i++) w += font.width(String.valueOf(s.charAt(i))) + (i + 1 < s.length() ? gap : 0);
        return w;
    }

    private static float smooth(float k) {
        k = Mth.clamp(k, 0, 1);
        return k * k * (3 - 2 * k);
    }

    public static int lerpColor(int a, int b, float k) {
        int r = (int) Mth.lerp(k, (a >> 16) & 255, (b >> 16) & 255);
        int gg = (int) Mth.lerp(k, (a >> 8) & 255, (b >> 8) & 255);
        int bb = (int) Mth.lerp(k, a & 255, b & 255);
        return (r << 16) | (gg << 8) | bb;
    }
}
