package com.groid.cinematics.board.client;

import com.groid.cinematics.core.net.CineNetwork;
import com.groid.cinematics.solo.SoloBoard;
import com.groid.cinematics.solo.client.SoloHud;
import com.groid.cinematics.trophy.Trophies;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

/**
 * The bulletin board opened: a grid of every boss's trophy on the left (the star is the overall top kills ranking), and the chosen one's
 * ranked players on the right with the same rows as the fight's "Soloed by" list.
 */
public class BoardScreen extends Screen {
    private static final int CELL = 22, COLS = 5, GRID_W = CELL * COLS, ROW_H = 14, TOP = 30;
    private int sel = -1, scroll, x0, y0, w, h;

    public BoardScreen() {
        super(Component.literal("Bulletin Board"));
    }

    @Override
    protected void init() {
        w = Math.min(width - 16, 420);
        h = Math.min(height - 16, 250);
        x0 = (width - w) / 2;
        y0 = (height - h) / 2;
    }

    private List<CineNetwork.BossBoard> bosses() {
        return BoardClient.data().bosses();
    }

    private int gridRows() {
        return (h - TOP - 8) / CELL;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        renderBackground(g);
        float clock = minecraft.player == null ? 0 : minecraft.player.tickCount + partial;
        SoloHud.fade(g, x0, y0, x0 + w, y0 + h, 0x000000, 200);
        g.fill(x0, y0 + 22, x0 + w, y0 + 23, 0xFFB8862B);
        g.drawString(font, "Bulletin Board", x0 + 8, y0 + 7, 0xFFD24A, true);
        List<CineNetwork.BossBoard> bs = bosses();
        int gx = x0 + 6, gy = y0 + TOP;
        ItemStack hover = null;
        String hoverName = null;
        g.enableScissor(gx, gy, gx + GRID_W, y0 + h - 4);
        for (int i = -1; i < bs.size(); i++) {
            int idx = i + 1, cx = gx + idx % COLS * CELL, cy = gy + (idx / COLS - scroll) * CELL;
            if (cy < gy - CELL || cy > y0 + h) continue;
            boolean over = mx >= cx && mx < cx + CELL && my >= cy && my < cy + CELL;
            g.fill(cx + 1, cy + 1, cx + CELL - 1, cy + CELL - 1, i == sel ? 0xAAB8862B : over ? 0x66FFFFFF : 0x44FFFFFF);
            ItemStack st = i < 0 ? new ItemStack(Items.NETHER_STAR) : stack(bs.get(i).boss());
            g.renderItem(st, cx + 3, cy + 3);
            if (over) {
                hover = st;
                hoverName = i < 0 ? "Medal table" : Trophies.bossName(bs.get(i).boss());
            }
        }
        g.disableScissor();
        int rx = x0 + GRID_W + 18, rw = w - GRID_W - 24;
        if (sel < 0) overall(g, rx, rw, clock);
        else boss(g, bs.get(sel), rx, rw, clock);
        if (hoverName != null) g.renderTooltip(font, Component.literal(hoverName), mx, my);
        super.render(g, mx, my, partial);
    }

    private static ItemStack stack(String boss) {
        Trophies.Row r = Trophies.of(new ResourceLocation(boss));
        return r == null ? ItemStack.EMPTY : r.stack(null);
    }

    private void overall(GuiGraphics g, int rx, int rw, float clock) {
        g.drawString(font, "Medal table", rx, y0 + 7, 0xFFD24A, true);
        g.drawString(font, "Gold: fastest solo. Silver: second. Bronze: third.", rx, y0 + TOP, 0x887766, true);
        var rows = BoardClient.data().overall();
        if (rows.isEmpty()) g.drawString(font, "Nobody has soloed a boss yet.", rx, y0 + TOP + 14, 0x888888, true);
        for (int i = 0; i < rows.size(); i++) {
            var r = rows.get(i);
            int y = y0 + TOP + 14 + i * ROW_H;
            if (y + ROW_H > y0 + h) break;
            SoloHud.rankRow(g, font, i, y, rw, ROW_H, clock, SoloHud.skin(r.id(), r.name()));
            SoloHud.rankText(g, font, r.name(), rx + 22, y + 3, i, clock + i * 9, true, 0xDDDDDD);
            String n = r.kills() + " G  " + r.best() + " S  " + r.solo() + " B";
            SoloHud.rankText(g, font, n, rx + rw - 6 - font.width(n), y + 3, i, clock, i == 0, 0xBBBBBB);
            SoloHud.rankSparkles(g, i, y, rw, ROW_H, clock);
        }
    }

    private void boss(GuiGraphics g, CineNetwork.BossBoard b, int rx, int rw, float clock) {
        SoloHud.rankText(g, font, Trophies.bossName(b.boss()), rx, y0 + 7, 0, clock, true, 0xFFD24A);
        int nameX = rx + 22, cKills = rx + rw - 150, cBest = rx + rw - 110, cSolo = rx + rw - 55;
        int hy = y0 + TOP;
        g.drawString(font, "Player", nameX, hy, 0xFFD24A, true);
        g.drawString(font, "Kills", cKills, hy, 0xFFD24A, true);
        g.drawString(font, "Best", cBest, hy, 0xFFD24A, true);
        g.drawString(font, "Solo", cSolo, hy, 0xFFD24A, true);
        if (b.rows().isEmpty()) g.drawString(font, "Nobody has fought it yet.", rx, hy + 14, 0x888888, true);
        for (int i = 0; i < b.rows().size(); i++) {
            var r = b.rows().get(i);
            int y = hy + 12 + i * ROW_H;
            if (y + ROW_H > y0 + h) break;
            SoloHud.rankRow(g, font, i, y, rw, ROW_H, clock, SoloHud.skin(r.id(), r.name()));
            SoloHud.rankText(g, font, r.name(), nameX, y + 3, i, clock + i * 9, true, 0xDDDDDD);
            SoloHud.rankText(g, font, String.valueOf(r.kills()), cKills, y + 3, i, clock, false, 0xBBBBBB);
            SoloHud.rankText(g, font, r.best() < 0 ? "-" : SoloBoard.time(r.best()), cBest, y + 3, i, clock, false, 0xBBBBBB);
            if (r.solo() >= 0) SoloHud.rankText(g, font, SoloBoard.time(r.solo()), cSolo, y + 3, i, clock, i == 0, 0xFFC93A);
            else g.drawString(font, "-", cSolo, y + 3, 0x777777, true);
            SoloHud.rankSparkles(g, i, y, rw, ROW_H, clock);
        }
        if (b.total() > b.rows().size())
            g.drawString(font, "+" + (b.total() - b.rows().size()) + " more", rx, y0 + h - 12, 0xAAAAAA, true);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int gx = x0 + 6, gy = y0 + TOP;
        if (mx >= gx && mx < gx + GRID_W && my >= gy && my < y0 + h - 4) {
            int idx = (int) ((mx - gx) / CELL) + ((int) ((my - gy) / CELL) + scroll) * COLS;
            if (idx <= bosses().size()) {
                sel = idx - 1;
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double delta) {
        int total = (bosses().size() + 1 + COLS - 1) / COLS;
        scroll = Math.max(0, Math.min(Math.max(0, total - gridRows()), scroll - (int) Math.signum(delta)));
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
