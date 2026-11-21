package com.groid.cinematics.trophy.client;

import com.groid.cine.client.ClientScenes;
import com.groid.cinematics.core.net.CineNetwork;
import com.groid.cinematics.solo.SoloBoard;
import com.groid.cinematics.solo.client.SoloHud;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/**
 * A trophy's stats, top left for a few seconds: the players ranked (soloists first, fastest solo first, then by fastest fight), each with their
 * face, name, kills, fastest fight and solo time. Styled as the boss fight's "Soloed by" list ({@code SoloHud}): the rows slide in one after
 * another, the first is gold (rippling, glinting, sparkling), the second silver, the third bronze, the rest plain.
 */
public final class TrophyStatsHud {
    private static final int IN = 10, HOLD = 160, OUT = 10, STAGGER = 3, ROW_H = 14;
    private static CineNetwork.BossStats cur;
    private static int age = -1;

    private TrophyStatsHud() {}

    public static void show(CineNetwork.BossStats s) {
        cur = s;
        age = 0;
        for (var r : s.rows()) SoloHud.skin(r.id(), r.name());                                          // start the fetches while it slides in
    }

    /** Whether the panel is up (for the dev test). */
    public static boolean showing() {
        return age >= 0 && cur != null;
    }

    public static void tick() {
        if (age >= 0 && cur != null && ++age > IN + HOLD + OUT + STAGGER * (cur.rows().size() + 2)) age = -1;
    }

    /** 0 hidden, 1 fully in, for a row that starts {@code delay} ticks late. */
    private static float slide(float t, int delay) {
        float in = Mth.clamp((t - delay) / IN, 0, 1);
        float out = Mth.clamp((t - delay - IN - HOLD) / OUT, 0, 1);
        return SoloHud.backOut(in) * (1 - out * out);
    }

    public static void draw(GuiGraphics g, float partial, int w, int h) {
        Minecraft mc = Minecraft.getInstance();
        if (age < 0 || cur == null || mc.player == null || mc.options.hideGui || ClientScenes.running()) return;
        float t = age + partial;
        float clock = mc.player.tickCount + partial;
        Font font = mc.font;
        String boss = name(cur.boss());
        var rows = cur.rows();
        int nameX = 6 + 8 + 14;
        int nameW = font.width("Player");
        for (var r : rows) nameW = Math.max(nameW, bold(font, r.name()));
        int time = bold(font, "00:00:000");
        int cKills = nameX + nameW + 10, cBest = cKills + Math.max(font.width("Kills"), bold(font, "000")) + 10, cSolo = cBest + time + 10;
        int width = Math.max(cSolo + time + 8, bold(font, boss) + 16);
        boolean more = cur.total() > rows.size();
        int bottom = 30 + Math.max(rows.size(), 1) * ROW_H + (more ? 12 : 0) + 2;
        row(g, t, 0, width, () -> {
            SoloHud.fade(g, 2, 2, width + 20, bottom, 0x000000, 150);                                  // dark underlay: the colors hold on any sky
            SoloHud.rankText(g, font, boss, 6, 6, 0, clock, true, 0xFFD24A);
            g.drawString(font, "Player", nameX, 19, 0xFFD24A, true);
            g.drawString(font, "Kills", cKills, 19, 0xFFD24A, true);
            g.drawString(font, "Best", cBest, 19, 0xFFD24A, true);
            g.drawString(font, "Solo", cSolo, 19, 0xFFD24A, true);
            if (rows.isEmpty()) g.drawString(font, "Nobody has fought it yet.", 6, 31, 0x888888, true);
        });
        int y = 30;
        for (int i = 0; i < rows.size(); i++) {
            var r = rows.get(i);
            int yy = y, k = i;
            row(g, t, (i + 1) * STAGGER, width, () -> {
                boolean solo = r.solo() >= 0;
                SoloHud.rankRow(g, font, k, yy, width, ROW_H, clock, SoloHud.skin(r.id(), r.name()));
                SoloHud.rankText(g, font, r.name(), nameX, yy + 3, k, clock + k * 9, true, 0xDDDDDD);
                SoloHud.rankText(g, font, String.valueOf(r.kills()), cKills, yy + 3, k, clock, false, 0xBBBBBB);
                SoloHud.rankText(g, font, r.best() < 0 ? "-" : SoloBoard.time(r.best()), cBest, yy + 3, k, clock, false, 0xBBBBBB);
                if (solo) SoloHud.rankText(g, font, SoloBoard.time(r.solo()), cSolo, yy + 3, k, clock, k == 0, 0xFFC93A);
                else g.drawString(font, "-", cSolo, yy + 3, 0x777777, true);
                SoloHud.rankSparkles(g, k, yy, width, ROW_H, clock);
            });
            y += ROW_H;
        }
        if (more) {
            int yy = y + 2;
            row(g, t, (rows.size() + 1) * STAGGER, width, () -> g.drawString(font, "+" + (cur.total() - rows.size()) + " more", nameX, yy, 0xAAAAAA, true));
        }
    }

    private static int bold(Font font, String s) {
        return font.width(Component.literal(s).withStyle(ChatFormatting.BOLD));
    }

    /** Draws one row slid in from the left edge by its progress. */
    private static void row(GuiGraphics g, float t, int delay, int width, Runnable body) {
        float s = slide(t, delay);
        if (s <= 0.001f) return;
        g.pose().pushPose();
        g.pose().translate((s - 1) * (width + 4), 0, 0);
        body.run();
        g.pose().popPose();
    }

    private static String name(String id) {
        return com.groid.cinematics.trophy.Trophies.bossName(id);
    }
}
