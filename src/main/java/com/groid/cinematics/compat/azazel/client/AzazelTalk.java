package com.groid.cinematics.compat.azazel.client;

import com.groid.cinematics.cinema.client.CineSound;
import com.groid.cinematics.cinema.client.SceneCtx;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/**
 * Azazel's speech: his voice (White Mask Varre's, cloned: {@code voice.azazel.<line>}, tools/gen_voice.py) is heard and subtitled in the letterbox like every boss's (CineSound.line). A line with no recording falls back to a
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
        int len = com.groid.cinematics.compat.azazel.AzazelBeats.len(id);
        return new Line("cine.groidcinematics.azazel." + id, from, from + Math.max(8, (int) (len * 0.92F)), from + len + Math.max(hold, 40), id);
    }

    /** As above, cut off when {@code until} comes (a line that is interrupted). */
    static Line voiced(String id, int from, int hold, int until) {
        Line l = voiced(id, from, hold);
        return new Line(l.key, l.from, Math.min(l.typed, until - 2), until, id);
    }

    private static boolean recorded(Line l) {
        return l.voice != null && com.groid.cinematics.cinema.scene.VoiceBank.ticks(com.groid.cinematics.compat.azazel.AzazelBeats.BANK, l.voice, -1) > 0;
    }

    private static final Component NAME = Component.translatable("cine.groidcinematics.azazel.title");
    private static final int NAME_COLOR = 0xF2C25A;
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
        if (recorded(l)) return Mth.clamp(com.groid.cinematics.cinema.scene.VoiceBank.level(com.groid.cinematics.compat.azazel.AzazelBeats.BANK, l.voice, time - l.from) * 1.3F, 0, 1);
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
            // the same way every boss speaks: the voice, and the line in the letterbox under his name
            if (t == l.from) CineSound.line(com.groid.cinematics.compat.azazel.AzazelBeats.BANK, l.voice, c.anchor, NAME, NAME_COLOR);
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
}
