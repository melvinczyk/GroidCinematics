package com.groid.cinematics.trophy.client;

import com.groid.cine.client.ClientScenes;
import com.groid.cinematics.core.net.CineNetwork;
import com.groid.cinematics.solo.SoloBoard;
import com.groid.cinematics.solo.client.SoloHud;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** A trophy's stats, top left for a few seconds: each player's face, name, kills, fastest fight and solo time; soloists first, in gold. */
public final class TrophyStatsHud {
    private static final int IN = 8, HOLD = 160, OUT = 10, ROW_H = 12;
    private static CineNetwork.BossStats cur;
    private static int age = -1;

    private TrophyStatsHud() {}

    public static void show(CineNetwork.BossStats s) {
        cur = s;
        age = 0;
    }

    public static void tick() {
        if (age >= 0 && ++age > IN + HOLD + OUT) age = -1;
    }

    public static void draw(GuiGraphics g, float partial, int w, int h) {
        Minecraft mc = Minecraft.getInstance();
        if (age < 0 || cur == null || mc.player == null || mc.options.hideGui || ClientScenes.running()) return;
        float t = age + partial;
        float in = SoloHud.backOut(Mth.clamp(t / IN, 0, 1)), out = Mth.clamp((t - IN - HOLD) / OUT, 0, 1);
        Font font = mc.font;
        String boss = name(cur.boss());
        int nameW = font.width("Player");
        for (var r : cur.rows()) nameW = Math.max(nameW, font.width(r.name()) + 10);
        int cKills = 6 + 12 + nameW + 8, cBest = cKills + font.width("Kills") + 10, cSolo = cBest + font.width("00:00:000") + 10;
        int width = Math.max(cSolo + font.width("00:00:000") + 8, font.width(Component.literal(boss).withStyle(ChatFormatting.BOLD)) + 16);
        int rows = cur.rows().size() + (cur.total() > cur.rows().size() ? 1 : 0);
        int height = 30 + Math.max(rows, 1) * ROW_H + 4;
        int x0 = 4 - width + (int) (width * in * (1 - out * out));
        g.pose().pushPose();
        g.pose().translate(x0, 4, 0);
        g.fill(0, 0, width, height, 0xB0101014);
        g.fill(0, 0, width, 1, 0xFFFFC93A);
        g.drawString(font, Component.literal(boss).withStyle(ChatFormatting.BOLD), 6, 5, 0xFFD24A, true);
        g.drawString(font, cur.total() + (cur.total() == 1 ? " player" : " players"), width - 6 - font.width(cur.total() + (cur.total() == 1 ? " player" : " players")), 5, 0x888888, true);
        int hy = 18;
        g.drawString(font, "Player", 6 + 12, hy, 0xAAAAAA, false);
        g.drawString(font, "Kills", cKills, hy, 0xAAAAAA, false);
        g.drawString(font, "Best", cBest, hy, 0xAAAAAA, false);
        g.drawString(font, "Solo", cSolo, hy, 0xAAAAAA, false);
        int y = 30;
        if (cur.rows().isEmpty()) g.drawString(font, "Nobody has fought it yet.", 6, y, 0x888888, true);
        for (var r : cur.rows()) {
            boolean solo = r.solo() >= 0;
            if (solo) SoloHud.fade(g, 1, y - 1, width, y + ROW_H - 1, 0xFFC21E, 70);
            net.minecraft.client.gui.components.PlayerFaceRenderer.draw(g, SoloHud.skin(r.id(), r.name()), 6, y, 9);
            g.drawString(font, (solo ? "★ " : "") + r.name(), 6 + 12, y + 1, solo ? 0xFFD24A : 0xFFFFFF, true);
            g.drawString(font, String.valueOf(r.kills()), cKills, y + 1, 0xDDDDDD, true);
            g.drawString(font, r.best() < 0 ? "-" : SoloBoard.time(r.best()), cBest, y + 1, 0xDDDDDD, true);
            g.drawString(font, solo ? SoloBoard.time(r.solo()) : "-", cSolo, y + 1, solo ? 0xFFC93A : 0x777777, true);
            y += ROW_H;
        }
        if (cur.total() > cur.rows().size()) g.drawString(font, "+" + (cur.total() - cur.rows().size()) + " more", 6, y + 1, 0x888888, true);
        g.pose().popPose();
    }

    private static String name(String id) {
        return com.groid.cinematics.trophy.Trophies.bossName(id);
    }
}
