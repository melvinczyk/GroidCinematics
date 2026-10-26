package com.groid.cinematics.solo.client;

import com.groid.cine.client.ClientScenes;
import com.groid.cinematics.CineConfig;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;

import java.util.List;
import java.util.UUID;

/**
 * "Soloed by" with each soloist's face, name and best solo time (mm:ss:ms), fastest first, top left. Slides in when a fight with a soloed
 * boss starts and again when it ends or the player leaves, holds a few seconds, slides out; the clock stops during cutscenes. Names shimmer
 * gold, silver, bronze, then white.
 */
public final class SoloHud {
    private static final int IN = 10, OUT = 10, STAGGER = 3, ROWS = 10;
    /** Rank colors and their shimmer highlight: gold, silver, bronze, the rest. */
    private static final int[][] RANK = {{0xFFC21E, 0xFFF4C2}, {0xBCC6D2, 0xFFFFFF}, {0xD08A4A, 0xFFDAB4}, {0xDDDDDD, 0xFFFFFF}};
    private static List<String> names = List.of();
    private static List<UUID> ids = List.of();
    private static List<Long> times = List.of();
    private static int hold, age = -1;

    private SoloHud() {}

    public static void set(String boss, List<String> n, List<UUID> u, List<Long> t, int seconds) {
        names = n;
        ids = u;
        times = t;
        hold = seconds * 20;
        age = n.isEmpty() ? -1 : 0;
    }

    public static void register(RegisterGuiOverlaysEvent e) {
        e.registerAbove(VanillaGuiOverlay.HOTBAR.id(), "solo_board", (gui, g, partial, w, h) -> draw(g, partial));
        e.registerAbove(VanillaGuiOverlay.HOTBAR.id(), "fight_result", (gui, g, partial, w, h) -> FightResultHud.draw(g, partial, w, h));
        MinecraftForge.EVENT_BUS.addListener(SoloHud::tick);
    }

    private static void tick(TickEvent.ClientTickEvent e) {
        Minecraft mc = Minecraft.getInstance();
        if (e.phase != TickEvent.Phase.END || mc.isPaused() || ClientScenes.running()) return;
        if (age >= 0 && ++age > IN + hold + OUT + STAGGER * ROWS) age = -1;
        FightResultHud.tick();
    }

    /** 0 hidden, 1 fully in, for a row that starts {@code delay} ticks late. */
    private static float slide(float t, int delay) {
        float in = Mth.clamp((t - delay) / IN, 0, 1);
        float out = Mth.clamp((t - delay - IN - hold) / OUT, 0, 1);
        return backOut(in) * (1 - out * out);
    }

    static float backOut(float x) {
        float c = 1.70158f;
        return 1 + (c + 1) * (float) Math.pow(x - 1, 3) + c * (float) Math.pow(x - 1, 2);
    }

    private static void draw(GuiGraphics g, float partial) {
        Minecraft mc = Minecraft.getInstance();
        if (age < 0 || names.isEmpty() || mc.player == null || mc.options.hideGui || ClientScenes.running() || !CineConfig.SOLO_HUD.get()) return;
        float t = age + partial;
        Font font = mc.font;
        int shown = Math.min(names.size(), ROWS);
        int col = 6 + 14 + font.width("Soloed by");
        for (int i = 0; i < shown; i++) col = Math.max(col, 6 + 14 + font.width(names.get(i)));
        col += 10;
        int width = col + font.width("00:00:000") + 6;
        int y = 6;
        int c = col;
        row(g, t, 0, width, () -> {
            g.drawString(font, "Soloed by", 6, 6, 0xFFD24A, true);
            g.drawString(font, "Best time", c, 6, 0xFFD24A, true);
        });
        y += 12;
        for (int i = 0; i < shown; i++) {
            int yy = y, k = i;
            int[] rank = RANK[Math.min(i, 3)];
            row(g, t, (i + 1) * STAGGER, width, () -> {
                var skin = mc.getSkinManager().getInsecureSkinLocation(new GameProfile(ids.get(k), names.get(k)));
                net.minecraft.client.gui.components.PlayerFaceRenderer.draw(g, skin, 6, yy, 10);
                shimmer(g, font, names.get(k), 6 + 14, yy + 1, rank[0], rank[1], t + k * 7, 255);
                g.drawString(font, time(times.get(k)), c, yy + 1, rank[0], true);
            });
            y += 12;
        }
        if (names.size() > ROWS) {
            int yy = y;
            row(g, t, (ROWS + 1) * STAGGER, width, () -> g.drawString(font, "+" + (names.size() - ROWS) + " more", 6, yy, 0xAAAAAA, true));
        }
    }

    /** Draws one row slid in from the left edge by its progress. */
    private static void row(GuiGraphics g, float t, int delay, int width, Runnable body) {
        float s = slide(t, delay);
        if (s <= 0.001f) return;
        g.pose().pushPose();
        g.pose().translate((s - 1) * width, 0, 0);
        body.run();
        g.pose().popPose();
    }

    /** Text with a highlight sweeping across it, letter by letter ({@code alpha} 6..255). */
    static void shimmer(GuiGraphics g, Font font, String text, int x, int y, int base, int hi, float t, int alpha) {
        float sweep = (t * 0.5f) % (text.length() + 14) - 5;
        for (int i = 0; i < text.length(); i++) {
            float k = Mth.clamp(1 - Math.abs(i - sweep) / 3f, 0, 1);
            String ch = String.valueOf(text.charAt(i));
            g.drawString(font, ch, x, y, alpha << 24 | lerp(base, hi, k), true);
            x += font.width(ch);
        }
    }

    static int lerp(int a, int b, float k) {
        int r = (int) Mth.lerp(k, a >> 16 & 255, b >> 16 & 255), gr = (int) Mth.lerp(k, a >> 8 & 255, b >> 8 & 255), bl = (int) Mth.lerp(k, a & 255, b & 255);
        return r << 16 | gr << 8 | bl;
    }

    /** mm:ss:ms (ms as three digits), or "--:--:---" for a fight logged without a clock. */
    static String time(long ms) {
        if (ms < 0) return "--:--:---";
        return String.format("%02d:%02d:%03d", ms / 60000, ms / 1000 % 60, ms % 1000);
    }
}
