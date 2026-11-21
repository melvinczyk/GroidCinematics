package com.groid.cinematics.solo.client;

import com.groid.cine.client.ClientScenes;
import com.groid.cinematics.core.net.CineNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * After a boss fight is logged (the server waits out its cutscenes, or 5 s): the player's fight time, their damage share when two or more
 * fought, and for a solo a big gold "SOLOED" that punches in. Upper middle of the screen; the clock stops during cutscenes.
 */
public final class FightResultHud {
    private static final int IN = 12, HOLD = 100, SOLO_HOLD = 130, OUT = 18;
    private static final Deque<CineNetwork.FightResult> QUEUE = new ArrayDeque<>();
    private static CineNetwork.FightResult cur;
    private static int age;

    private FightResultHud() {}

    public static void show(CineNetwork.FightResult r) {
        QUEUE.add(r);
    }

    private static int life() {
        return IN + (cur.solo() ? SOLO_HOLD : HOLD) + OUT;
    }

    static void tick() {
        if (cur != null && ++age > life()) cur = null;
        if (cur == null && !QUEUE.isEmpty()) {
            cur = QUEUE.poll();
            age = 0;
            Minecraft.getInstance().getSoundManager().play(cur.solo()
                    ? SimpleSoundInstance.forUI(SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 1f, 0.8f)
                    : SimpleSoundInstance.forUI(SoundEvents.PLAYER_LEVELUP, 1.2f, 0.5f));
        }
    }

    static void draw(GuiGraphics g, float partial, int w, int h) {
        Minecraft mc = Minecraft.getInstance();
        if (cur == null || mc.player == null || mc.options.hideGui || ClientScenes.running()) return;
        float t = age + partial;
        float in = Mth.clamp(t / IN, 0, 1);
        float out = Mth.clamp((t - life() + OUT) / OUT, 0, 1);
        int a = (int) (255 * Math.min(in, 1 - out));
        if (a < 6) return;
        Font font = mc.font;
        int cx = w / 2;
        String boss = name(cur.boss());
        String time = SoloHud.time(cur.ms());
        String share = cur.fighters() >= 2 ? String.format("%.1f%%", cur.share() * 100) : null;
        if (cur.solo()) {
            int y = h / 4 + 10;
            float line = SoloHud.backOut(Mth.clamp((t - 4) / 16, 0, 1)) * 110;                          // gold rules spreading from the middle
            int lc = a << 24 | 0xFFC21E;
            g.fill(cx - (int) line, y - 2, cx - 34, y - 1, lc);
            g.fill(cx + 34, y - 2, cx + (int) line, y - 1, lc);
            float s = Mth.lerp(SoloHud.backOut(in), 6f, 3f);                                           // punches in from big
            g.pose().pushPose();
            g.pose().translate(cx, y - 1, 0);
            g.pose().scale(s, s, 1);
            String word = "SOLOED";
            SoloHud.shimmer(g, font, word, -font.width(word) / 2, -4, 0xFFC21E, 0xFFFBE0, t * 1.4f, a);
            g.pose().popPose();
            centered(g, font, boss, cx, y + 20, 0xFFFFFF, a);
            String stats = "Time " + time + (share != null ? "   Damage " + share : "");
            centered(g, font, stats, cx, y + 32, 0xFFE7A0, a);
            if (cur.saved() > 0) centered(g, font, "NEW PERSONAL BEST  -" + SoloHud.time(cur.saved()), cx, y + 44, 0x6BFF8A, a);
        } else {
            int y = h / 4;
            float rise = (1 - SoloHud.backOut(in)) * 8;
            g.pose().pushPose();
            g.pose().translate(0, rise, 0);
            int width = Math.max(font.width(boss + " defeated"), 120) + 20;
            int rows = (share != null ? 3 : 2) + (cur.saved() > 0 ? 1 : 0);
            g.fill(cx - width / 2, y - 5, cx + width / 2, y + rows * 12 + 3, (a * 100 / 255) << 24);
            centered(g, font, boss + " defeated", cx, y, 0xFFFFFF, a);
            pair(g, font, "Fight time", time, cx, y + 12, a);
            if (share != null) pair(g, font, "Damage dealt", share, cx, y + 24, a);
            if (cur.saved() > 0) centered(g, font, "NEW PERSONAL BEST  -" + SoloHud.time(cur.saved()), cx, y + (share != null ? 36 : 24), 0x6BFF8A, a);
            g.pose().popPose();
        }
    }

    private static void pair(GuiGraphics g, Font font, String label, String value, int cx, int y, int a) {
        int lw = font.width(label + "  "), w = lw + font.width(value);
        g.drawString(font, label, cx - w / 2, y, a << 24 | 0xAAAAAA, true);
        g.drawString(font, value, cx - w / 2 + lw, y, a << 24 | 0xFFD24A, true);
    }

    private static void centered(GuiGraphics g, Font font, String s, int cx, int y, int color, int a) {
        g.drawString(font, s, cx - font.width(s) / 2, y, a << 24 | color, true);
    }

    private static String name(String id) {
        return com.groid.cinematics.trophy.Trophies.bossName(id);
    }
}
