package com.groid.cinematics.board.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.boss.BossRules;
import com.groid.cinematics.core.net.CineNetwork;
import com.groid.cinematics.solo.SoloBoard;
import com.groid.cinematics.solo.client.SoloHud;
import com.groid.cinematics.trophy.Trophies;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * The plinth opened. Standings: every ranked player down the left; the chosen one on the right, turning to follow the mouse in the gear they
 * last wore, with their numbers and badges. Records: every boss with the holder of its fastest solo (hover for the next four).
 */
public class BoardScreen extends Screen {
    private static final int LIST_W = 136, ROW_H = 16, TOP = 28, REC_H = 18;
    private static final int GOLD = 0xE8C25A, DIM = 0x8A8478, TEXT = 0xE0DCD2, LINE = 0xFF4A4030;
    private static final ResourceLocation FLAG = badge("flag"), HAND = badge("hand");
    private static final ResourceLocation[] STAR = {badge("star_mini"), badge("star_1"), badge("star_2"), badge("star_3"), badge("star_4"), badge("star_5")};
    private UUID selected;
    private boolean records;
    private int scroll, x0, y0, w, h;

    public BoardScreen(UUID selected) {
        super(Component.literal("Champions"));
        CineNetwork.Standing c = BoardClient.champion();
        this.selected = selected != null ? selected : c != null ? c.id() : null;
    }

    private static ResourceLocation badge(String n) {
        return new ResourceLocation(GroidCinematics.MOD_ID, "textures/gui/badges/badge_" + n + ".png");
    }

    @Override
    protected void init() {
        w = Math.min(width - 16, 400);
        h = Math.min(height - 16, 240);
        x0 = (width - w) / 2;
        y0 = (height - h) / 2;
    }

    private List<CineNetwork.Standing> standings() {
        return BoardClient.data().standings();
    }

    private CineNetwork.Standing chosen() {
        for (var s : standings()) if (s.id().equals(selected)) return s;
        return standings().isEmpty() ? null : standings().get(0);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float partial) {
        renderBackground(g);
        g.fill(x0, y0, x0 + w, y0 + h, 0xE0141210);
        g.fill(x0, y0 + 20, x0 + w, y0 + 21, LINE);
        g.drawString(font, "Champions", x0 + 8, y0 + 6, GOLD, false);
        tab(g, "Records", x0 + w - 8, records, mx, my);
        tab(g, "Standings", x0 + w - 8 - font.width("Records") - 14, !records, mx, my);
        if (records) records(g, mx, my);
        else standingsTab(g, mx, my);
        super.render(g, mx, my, partial);
    }

    /** A tab's label, right aligned to {@code right}, underlined when open. */
    private void tab(GuiGraphics g, String label, int right, boolean open, int mx, int my) {
        int x = right - font.width(label);
        boolean over = mx >= x - 2 && mx < right + 2 && my >= y0 + 2 && my < y0 + 19;
        g.drawString(font, label, x, y0 + 6, open ? TEXT : over ? 0xC0BAAE : DIM, false);
        if (open) g.fill(x, y0 + 17, right, y0 + 18, 0xFF000000 | GOLD);
    }

    private void standingsTab(GuiGraphics g, int mx, int my) {
        List<CineNetwork.Standing> all = standings();
        int lx = x0 + 6, ly = y0 + TOP;
        if (all.isEmpty()) {
            g.drawString(font, "Nobody has beaten a boss yet.", lx, ly, DIM, false);
            return;
        }
        CineNetwork.Standing c = chosen();
        for (int i = 0; i < all.size(); i++) {
            var s = all.get(i);
            int y = ly + i * ROW_H;
            if (y + ROW_H > y0 + h - 18) break;
            boolean sel = s == c, over = mx >= lx && mx < lx + LIST_W && my >= y && my < y + ROW_H;
            if (sel || over) g.fill(lx, y, lx + LIST_W, y + ROW_H - 1, sel ? 0x40E8C25A : 0x18FFFFFF);
            g.drawString(font, String.valueOf(s.rank()), lx + 4, y + 4, s.rank() == 1 && s.score() > 0 ? GOLD : DIM, false);
            face(g, s.id(), s.name(), lx + 18, y + 3);
            g.drawString(font, font.plainSubstrByWidth(s.name(), LIST_W - 60), lx + 30, y + 4, TEXT, false);
            String sc = String.valueOf(s.score());
            g.drawString(font, sc, lx + LIST_W - 4 - font.width(sc), y + 4, s.score() > 0 ? GOLD : DIM, false);
        }
        g.fill(x0 + LIST_W + 12, y0 + TOP, x0 + LIST_W + 13, y0 + h - 22, LINE);
        if (c != null) card(g, c, x0 + LIST_W + 20, mx, my);
        String how = "Points: hold a boss's fastest solo. Harder bosses are worth more.";
        g.drawString(font, how, x0 + 6, y0 + h - 12, 0x6E685C, false);
        if (my >= y0 + h - 14 && my < y0 + h - 2 && mx >= x0 + 6 && mx < x0 + 6 + font.width(how))
            g.renderTooltip(font, Component.literal("Mini 1, Lesser 4, Greater 9, Elite 16, Apex 25, Mythic 36"), mx, my);
    }

    /** One player: their statue, numbers and badges. */
    private void card(GuiGraphics g, CineNetwork.Standing s, int rx, int mx, int my) {
        int modelX = rx + 34, feet = y0 + h - 34;
        InventoryScreen.renderEntityInInventoryFollowsMouse(g, modelX, feet, 58, modelX - mx, feet - 100 - my, BoardClient.statue(s));
        int tx = rx + 80, ty = y0 + TOP;
        g.drawString(font, s.name(), tx, ty, s.rank() == 1 && s.score() > 0 ? GOLD : TEXT, false);
        g.drawString(font, "#" + s.rank() + "  ·  " + s.score() + (s.score() == 1 ? " point" : " points"), tx, ty + 12, DIM, false);
        String[][] rows = {{"Records held", "" + s.records()}, {"Solos", "" + s.solos()}, {"Kills", "" + s.kills()},
                {"Bosses beaten", "" + s.bosses()}, {"First kills", "" + s.firsts()}};
        int right = x0 + w - 10;
        for (int i = 0; i < rows.length; i++) {
            int y = ty + 32 + i * 13;
            g.drawString(font, rows[i][0], tx, y, 0xB0AA9E, false);
            g.drawString(font, rows[i][1], right - font.width(rows[i][1]), y, TEXT, false);
        }
        badges(g, s, tx, ty + 32 + rows.length * 13 + 10, mx, my);
    }

    /** A star per tier with how many distinct bosses of it they have beaten, the first-kill flag, and the cuck hand (assists). */
    private void badges(GuiGraphics g, CineNetwork.Standing s, int x, int y, int mx, int my) {
        g.drawString(font, "Badges", x, y, DIM, false);
        List<ResourceLocation> tex = new ArrayList<>();
        List<Integer> count = new ArrayList<>();
        List<String> tips = new ArrayList<>();
        for (int t = 5; t >= 0; t--) {
            if (s.stars()[t] == 0) continue;
            tex.add(STAR[t]);
            count.add(s.stars()[t]);
            tips.add(BossRules.LABEL[t] + ": " + s.stars()[t] + " beaten");
        }
        if (s.firsts() > 0) {
            tex.add(FLAG);
            count.add(s.firsts());
            tips.add("First kill: " + s.firsts() + (s.firsts() == 1 ? " boss" : " bosses") + " nobody had killed before");
        }
        if (s.assists() > 0) {
            tex.add(HAND);
            count.add(s.assists());
            tips.add("Cuck: " + s.assists() + (s.assists() == 1 ? " fight" : " fights") + " helped, someone else got the kill");
        }
        if (tex.isEmpty()) g.drawString(font, "none yet", x, y + 12, 0x5E5850, false);
        String tip = null;
        int left = x, right = x0 + w - 10;
        y += 12;
        for (int i = 0; i < tex.size(); i++) {
            String c = String.valueOf(count.get(i));
            int bw = 13 + font.width(c);
            if (x + bw > right) {                                                                       // wrap
                x = left;
                y += 13;
            }
            g.blit(tex.get(i), x, y, 0, 0, 11, 10, 11, 10);
            g.drawString(font, c, x + 13, y + 1, TEXT, false);
            if (mx >= x && mx < x + bw && my >= y && my < y + 10) tip = tips.get(i);
            x += bw + 6;
        }
        if (tip != null) g.renderTooltip(font, Component.literal(tip), mx, my);
    }

    private void records(GuiGraphics g, int mx, int my) {
        List<CineNetwork.BossBoard> bs = BoardClient.data().bosses();
        int top = y0 + TOP, bottom = y0 + h - 6, rows = (bottom - top) / REC_H;
        scroll = Math.max(0, Math.min(scroll, bs.size() - rows));
        List<Component> tip = null;
        for (int i = 0; i < rows && scroll + i < bs.size(); i++) {
            var b = bs.get(scroll + i);
            int y = top + i * REC_H, x = x0 + 6;
            boolean hover = mx >= x && mx < x0 + w - 6 && my >= y && my < y + REC_H;
            if (hover) g.fill(x, y, x0 + w - 6, y + REC_H - 1, 0x18FFFFFF);
            ItemStack st = stack(b.boss());
            if (!st.isEmpty()) g.renderItem(st, x, y);
            int tier = Math.max(0, Math.min(5, b.tier()));
            g.drawString(font, font.plainSubstrByWidth(Trophies.bossName(b.boss()), 150), x + 20, y + 5, b.tier() >= 0 ? BossRules.COLOR[tier] : TEXT, false);
            SoloBoard.Stat r = b.rows().isEmpty() ? null : b.rows().get(0);
            int right = x0 + w - 10;
            if (r == null || r.solo() < 0 || r.solo() == Long.MAX_VALUE) {
                g.drawString(font, "no solo yet", right - font.width("no solo yet"), y + 5, 0x5E5850, false);
            } else {
                String t = SoloBoard.time(r.solo());
                g.drawString(font, t, right - font.width(t), y + 5, GOLD, false);
                int nx = right - font.width(t) - 10 - font.width(r.name());
                g.drawString(font, r.name(), nx, y + 5, TEXT, false);
                face(g, r.id(), r.name(), nx - 12, y + 4);
            }
            if (hover) tip = runnersUp(b);
        }
        if (tip != null && tip.size() > 1) g.renderComponentTooltip(font, tip, mx, my);
    }

    /** The boss's fastest five solos. */
    private static List<Component> runnersUp(CineNetwork.BossBoard b) {
        List<Component> out = new ArrayList<>();
        out.add(Component.literal(Trophies.bossName(b.boss())));
        for (var r : b.rows()) {
            if (out.size() == 6 || r.solo() < 0) break;
            out.add(Component.literal((out.size()) + ". " + r.name() + "  " + SoloBoard.time(r.solo())));
        }
        return out;
    }

    private static ItemStack stack(String boss) {
        Trophies.Row r = Trophies.of(new ResourceLocation(boss));
        return r == null ? ItemStack.EMPTY : r.stack(null);
    }

    /** An 8 px face, hat layer over it. */
    private static void face(GuiGraphics g, UUID id, String name, int x, int y) {
        ResourceLocation skin = SoloHud.skin(id, name);
        g.blit(skin, x, y, 8, 8, 8, 8, 64, 64);
        g.blit(skin, x, y, 40, 8, 8, 8, 64, 64);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        int recordsX = x0 + w - 8 - font.width("Records"), standX = recordsX - 14 - font.width("Standings");
        if (my >= y0 + 2 && my < y0 + 19) {
            if (mx >= recordsX - 2 && mx < x0 + w - 6) { records = true; return true; }
            if (mx >= standX - 2 && mx < recordsX - 12) { records = false; return true; }
        }
        if (!records && mx >= x0 + 6 && mx < x0 + 6 + LIST_W && my >= y0 + TOP) {
            int i = (int) ((my - y0 - TOP) / ROW_H);
            if (i < standings().size()) {
                selected = standings().get(i).id();
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double delta) {
        if (records) scroll = Math.max(0, scroll - (int) Math.signum(delta));
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
