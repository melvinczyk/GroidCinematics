package com.groid.cinematics.azazel.client;

import com.groid.cinematics.client.CineSound;
import com.groid.cinematics.client.SceneCtx;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/**
 * Azazel's speech: his voice (White Mask Varre's, cloned: {@code voice.azazel.<line>}, tools/gen_voice.py) is heard as the line is
 * typed out in a box at the pace he says it, and the box stays up long enough to read. A line with no recording falls back to a
 * blip a letter (many low voices). His mask's mouth follows the voice's loudness ({@link #mouth}).
 */
final class AzazelTalk {
    /** A line: typed between {@code from} and {@code typed}, left up until {@code until} (scene ticks); {@code voice}: its recording. */
    record Line(String key, int from, int typed, int until, String voice) {
        Line(String key, int from, int typed, int until) {
            this(key, from, typed, until, null);
        }

        String text() {
            return Component.translatable(key).getString();
        }
    }

    /** Line {@code id} said at {@code from}: typed as long as it is spoken, up until it is over and {@code hold} more (at least two seconds). */
    static Line voiced(String id, int from, int hold) {
        int len = com.groid.cinematics.azazel.AzazelBeats.len(id);
        return new Line("cine.groidcinematics.azazel." + id, from, from + Math.max(8, (int) (len * 0.92F)), from + len + Math.max(hold, 40), id);
    }

    /** As above, cut off when {@code until} comes (a line that is interrupted). */
    static Line voiced(String id, int from, int hold, int until) {
        Line l = voiced(id, from, hold);
        return new Line(l.key, l.from, Math.min(l.typed, until - 2), until, id);
    }

    private static boolean recorded(Line l) {
        return l.voice != null && com.groid.cinematics.scene.VoiceBank.ticks(com.groid.cinematics.azazel.AzazelBeats.BANK, l.voice, -1) > 0;
    }

    private static final String BLIP = "groidcinematics:voice.azazel.blip";

    private AzazelTalk() {}

    static Line at(Line[] lines, float t) {
        for (Line l : lines) if (t >= l.from && t < l.until) return l;
        return null;
    }

    /** How many letters of a line of {@code len} are out at scene time {@code time}. */
    static int shown(Line l, int len, float time) {
        if (time < l.from) return 0;
        return Mth.clamp((int) ((time - l.from) / Math.max(1, l.typed - l.from) * len) + 1, 0, len);
    }

    /** How far his mouth is open at {@code time} (0..1): the voice's own loudness, or while letters come out with no recording. */
    static float mouth(Line[] lines, float time) {
        Line l = at(lines, time);
        if (l == null) return 0;
        if (recorded(l)) return Mth.clamp(com.groid.cinematics.scene.VoiceBank.level(com.groid.cinematics.azazel.AzazelBeats.BANK, l.voice, time - l.from) * 1.3F, 0, 1);
        if (time >= l.typed + 2) return 0;
        String s = l.text();
        int n = shown(l, s.length(), time);
        if (n <= 0 || n > s.length()) return 0;
        char ch = s.charAt(n - 1);
        if (Character.isWhitespace(ch) || ch == '.' || ch == ',') return 0.15F;
        float wob = Math.abs(Mth.sin(time * 1.35F)) * 0.6F + Math.abs(Mth.sin(time * 0.53F + n)) * 0.4F;
        return 0.3F + 0.7F * wob;
    }

    /** Once per scene tick: a blip for each letter that came out this tick (a space is a breath). */
    static void cues(SceneCtx c, Line[] lines, int t) {
        Line l = at(lines, t);
        if (l == null) return;
        if (recorded(l)) {
            if (t == l.from) CineSound.flat("groidcinematics:voice.azazel." + l.voice, 1F, 1F);
            return;
        }
        String s = l.text();
        int now = shown(l, s.length(), t), before = t == l.from ? 0 : shown(l, s.length(), t - 1);
        if (now <= before) return;
        char ch = s.charAt(now - 1);
        if (Character.isWhitespace(ch)) return;
        RandomSource r = c.random(t * 31L + now);
        float pitch = 0.5F + r.nextFloat() * 0.38F;
        // a stress on the first letter of a word and a drop on punctuation: the line has a rhythm
        if (now == 1 || s.charAt(now - 2) == ' ') pitch += 0.14F;
        if (ch == '.' || ch == ',') pitch -= 0.2F;
        CineSound.flat(BLIP, 0.75F, pitch);
        // the other voices: one an octave under, most of the time; now and then one a little over
        if (r.nextInt(3) != 0) CineSound.flat(BLIP, 0.45F, pitch * 0.5F);
        if (r.nextInt(5) == 0) CineSound.flat(BLIP, 0.2F, pitch * 1.5F);
    }

    /** The box, at the foot of the frame; the words in pale gold with two echoes behind them (the other voices). */
    static void draw(GuiGraphics g, int w, int h, Line[] lines, float time, int bar) {
        Line l = at(lines, time);
        if (l == null) return;
        Font font = Minecraft.getInstance().font;
        String s = l.text();
        int n = shown(l, s.length(), time);
        float scale = Math.max(1.4F, Math.min(2.4F, w / 520F));
        int boxW = (int) Math.min(w - 60, 520 * scale / 1.4F);
        int pad = (int) (8 * scale);
        var rows = font.split(Component.literal(s), (int) ((boxW - pad * 2) / scale));
        int lineH = (int) (10 * scale);
        int boxH = Math.max(rows.size(), 1) * lineH + pad * 2;
        int x0 = (w - boxW) / 2, y1 = h - Math.max(bar, 12) - (int) (26 * scale), y0 = y1 - boxH;
        float fade = Mth.clamp((l.until - time) / 8F, 0, 1) * Mth.clamp((time - l.from) / 4F + 0.4F, 0, 1);
        int a = (int) (fade * 255);
        if (a < 6) return;
        // the box: black, a pale double rule
        g.fill(x0, y0, x0 + boxW, y1, (int) (fade * 232) << 24);
        int rule = (a << 24) | 0xE8DCC0;
        g.fill(x0, y0, x0 + boxW, y0 + 2, rule);
        g.fill(x0, y1 - 2, x0 + boxW, y1, rule);
        g.fill(x0, y0, x0 + 2, y1, rule);
        g.fill(x0 + boxW - 2, y0, x0 + boxW, y1, rule);
        g.fill(x0 + 5, y0 + 5, x0 + boxW - 5, y0 + 6, (a / 3 << 24) | 0xB0182A);
        // the text, row by row, only as far as it has been typed
        var pose = g.pose();
        int left = n;
        for (int row = 0; row < rows.size() && left > 0; row++) {
            StringBuilder sb = new StringBuilder();
            rows.get(row).accept((i, style, cp) -> {
                sb.appendCodePoint(cp);
                return true;
            });
            String full = sb.toString();
            String part = full.substring(0, Math.min(full.length(), left));
            left -= full.length() + 1;
            float ty = y0 + pad + row * lineH;
            pose.pushPose();
            pose.translate(x0 + pad, ty, 0);
            pose.scale(scale, scale, 1);
            // the other voices: a little off, crimson and gold, shaking
            float sx = (float) Math.sin(time * 1.7) * 0.5F, sy = (float) Math.cos(time * 2.3) * 0.5F;
            g.drawString(font, part, (int) (-1.5F + sx), (int) sy, (a / 3 << 24) | 0xB0182A, false);
            g.drawString(font, part, (int) (1.5F - sx), (int) -sy, (a / 4 << 24) | 0xF2C25A, false);
            g.drawString(font, part, 0, 0, (a << 24) | 0xFFF1CF, false);
            pose.popPose();
        }
        // done: the little mark that waits
        if (n >= s.length() && ((int) (time / 6)) % 2 == 0) {
            int mx = x0 + boxW - pad - 10, my = y1 - pad - 6;
            g.fill(mx, my, mx + 8, my + 2, rule);
            g.fill(mx + 1, my + 2, mx + 7, my + 4, rule);
            g.fill(mx + 2, my + 4, mx + 6, my + 6, rule);
            g.fill(mx + 3, my + 6, mx + 5, my + 8, rule);
        }
    }
}
