package com.groid.cinematics.board.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.boss.BossRules;
import com.groid.cinematics.core.net.CineNetwork;
import com.groid.cinematics.solo.SoloBoard;
import com.groid.cinematics.solo.client.SoloHud;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import java.time.Instant;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.groid.cinematics.board.client.SpaceFx.*;

/**
 * The projector opened, in the space theme. Across the top a tier filter (Lesser to Mythic, or all); down the left the standings for that
 * filter (the fight HUD's gold, silver and bronze rows, gliding to their new places when the filter changes), its kills and solos, and either
 * the latest records (all tiers) or the tier's champion. On the right every boss of the filter, each drawn as itself and turning, a silhouette
 * until someone has killed it. Click a boss: it stands on a column of light beside its record, first blood, kills, abandoned fights, fastest
 * kill and everyone who has soloed it. Click a player: their statue, numbers, badges and the records they hold. Laid out on a 480 by 270 page,
 * shrunk to fit a smaller window.
 */
public class ProjectorScreen extends Screen {
    private static final int GW = 480, GH = 270, PX = 16, PY = 12, PW = 448, PH = 246;
    private static final int AX = PX + 134, AY = PY + 40, AW = 308, AH = 198, COLS = 5, ROWS = 3, TW = 60, TH = 64, PER = COLS * ROWS;
    private static final String[] TIER = {"Mini", "Lesser", "Greater", "Elite", "Apex", "Mythic"}, ROMAN = {"", "I", "II", "III", "IV", "V"};
    private static final int[] COLOR = BossRules.COLOR, WEIGHT = BossRules.WEIGHT;
    private static final ResourceLocation FLAG = badge("flag"), CUCK = badge("cuck");
    private static final ResourceLocation[] STAR = {badge("star_mini"), badge("star_1"), badge("star_2"), badge("star_3"), badge("star_4"), badge("star_5")};

    private enum View { GRID, BOSS, PLAYER }

    private record Hit(float x0, float y0, float x1, float y1, Runnable act, boolean drag) {}

    private final List<Hit> hits = new ArrayList<>();
    private final Map<String, Float> rowY = new HashMap<>();
    private View view = View.GRID;
    private CineNetwork.BossBoard boss;
    private CineNetwork.Standing player;
    private int tier, page, listScroll, listMax;
    private long opened, switched;
    private float k = 1, ox, oy, mx = -1, my = -1, yaw, dragX = Float.NaN, dragYaw;
    private List<Component> tip;

    public ProjectorScreen(CineNetwork.Standing selected) {
        super(Component.literal("Hall of Champions"));
        if (selected != null) {
            view = View.PLAYER;
            player = selected;
        }
    }

    private static ResourceLocation badge(String n) {
        return new ResourceLocation(GroidCinematics.MOD_ID, "textures/gui/badges/badge_" + n + ".png");
    }

    @Override
    protected void init() {
        k = Math.min(1, Math.min(width / (float) GW, height / (float) GH));
        ox = (width - GW * k) / 2;
        oy = (height - GH * k) / 2;
        if (opened == 0) {
            opened = switched = Util.getMillis();
            rocket(PX + PW / 2f, PY + PH);
        }
    }

    // ------------------------------------------------------------------ data

    private static List<CineNetwork.BossBoard> bosses() {
        return BoardClient.data().bosses();
    }

    private List<CineNetwork.BossBoard> filtered() {
        return bosses().stream().filter(b -> tier == 0 || b.tier() == tier).toList();
    }

    /** The holder of the boss's record (its fastest timed solo), or null. */
    static SoloBoard.Stat holder(CineNetwork.BossBoard b) {
        if (b.rows().isEmpty()) return null;
        SoloBoard.Stat r = b.rows().get(0);
        return r.solo() >= 0 && r.solo() != Long.MAX_VALUE ? r : null;
    }

    static List<CineNetwork.BossBoard> held(CineNetwork.Standing p, int tier) {
        List<CineNetwork.BossBoard> out = new ArrayList<>();
        for (var b : bosses()) {
            SoloBoard.Stat h = holder(b);
            if (h != null && h.id().equals(p.id()) && (tier == 0 || b.tier() == tier)) out.add(b);
        }
        return out;
    }

    private static int score(CineNetwork.Standing p, int tier) {
        if (tier == 0) return p.score();
        return held(p, tier).size() * WEIGHT[tier];
    }

    private List<CineNetwork.Standing> standings() {
        List<CineNetwork.Standing> out = new ArrayList<>(BoardClient.data().standings());
        out.sort(Comparator.comparingInt((CineNetwork.Standing p) -> -score(p, tier)).thenComparingInt(p -> -p.records()).thenComparing(CineNetwork.Standing::name));
        return out;
    }

    private static String date(long ms) {
        return ms <= 0 ? "" : Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault()).toLocalDate().toString();
    }

    private static String clock(long ms) {
        return ms < 0 ? "-" : ms / 60000 + ":" + String.format("%02d", ms / 1000 % 60);
    }

    private static CineNetwork.Standing standing(String name) {
        for (var p : BoardClient.data().standings()) if (p.name().equals(name)) return p;
        return null;
    }

    // ------------------------------------------------------------------ input

    private boolean hit(float x0, float y0, float x1, float y1, Runnable act) {
        hits.add(new Hit(x0, y0, x1, y1, act, false));
        return over(x0, y0, x1, y1);
    }

    private boolean over(float x0, float y0, float x1, float y1) {
        return mx >= x0 && mx < x1 && my >= y0 && my < y1;
    }

    private void go(View v, CineNetwork.BossBoard b, CineNetwork.Standing p) {
        view = v;
        if (b != null) boss = b;
        if (p != null) player = p;
        switched = Util.getMillis();
        yaw = 30;
        listScroll = 0;
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        float vx = (float) ((x - ox) / k), vy = (float) ((y - oy) / k);
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit h = hits.get(i);
            if (vx < h.x0 || vx >= h.x1 || vy < h.y0 || vy >= h.y1) continue;
            if (h.drag) {
                dragX = vx;
                dragYaw = yaw;
            } else h.act.run();
            return true;
        }
        return super.mouseClicked(x, y, button);
    }

    @Override
    public boolean mouseDragged(double x, double y, int button, double dx, double dy) {
        if (!Float.isNaN(dragX)) yaw = dragYaw - ((float) ((x - ox) / k) - dragX) * 2;
        return true;
    }

    @Override
    public boolean mouseReleased(double x, double y, int button) {
        dragX = Float.NaN;
        return super.mouseReleased(x, y, button);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double delta) {
        int d = -(int) Math.signum(delta);
        if (view == View.GRID) {
            int pages = Math.max(1, (filtered().size() + PER - 1) / PER), np = Mth.clamp(page + d, 0, pages - 1);
            if (np != page) {
                page = np;
                switched = Util.getMillis();
            }
        } else if (view == View.PLAYER) listScroll = Mth.clamp(listScroll + d, 0, listMax);
        return true;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    // ------------------------------------------------------------------ drawing

    @Override
    public void renderBackground(GuiGraphics g) {}

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        long now = Util.getMillis(), age = now - opened;
        float clock = now / 50f;
        mx = (mouseX - ox) / k;
        my = (mouseY - oy) / k;
        hits.clear();
        tip = null;
        // behind: the world dimmed, nebula and drifting stars over the whole window
        g.fill(0, 0, width, height, 0xE005040C);
        nebula(g, 0, 0, width, height, now, .45f, 77);
        stars(g, 0, 0, width, height, now, Math.min(260, width * height / 900), 501, .9f, 3);
        g.pose().pushPose();
        g.pose().translate(ox, oy, 0);
        g.pose().scale(k, k, 1);
        warp(g, PX + PW / 2f, PY + PH / 2f, age, 3);
        // the panel pops in: squashed, overshooting, settling
        float t = clamp01(age / 520f), s = popScale(t), sx = popSquash(t), cx = PX + PW / 2f, cy = PY + PH / 2f;
        g.pose().pushPose();
        g.pose().translate(cx, cy, 0);
        g.pose().scale(s * sx, s, 1);
        g.pose().translate(-cx, -cy, 0);
        float pulse = .75f + .25f * Mth.sin(now / 2800f * Mth.TWO_PI);
        fill(g, PX, PY, PX + PW, PY + PH, 0x0B0918, .94f);
        glow(g, PX, PY, PW, PH, VIOLET, pulse);
        frame(g, PX, PY, PW, PH, 1, FRAME, 1);
        nebula(g, PX + 2, PY + 2, PW - 4, PH - 4, now, .5f, 41);
        stars(g, PX + 3, PY + 3, PW - 6, PH - 6, now, 160, 977, .7f, 0);
        sheen(g, PX, PY, PW, PH, SHEEN, (now / 6000f) % 1, .55f);
        header(g, now, clock);
        left(g, now, clock);
        long va = now - switched;
        switch (view) {
            case GRID -> grid(g, now, va);
            case BOSS -> bossView(g, now, clock, va);
            case PLAYER -> playerView(g, now, clock, va);
        }
        g.pose().popPose();
        constellation(g, PX + PW - 4, PY - 1, now);
        comets(g, GW, GH, now);
        ufo(g, GW, GH, now);
        sparks(g, now);
        g.pose().popPose();
        if (tip != null) g.renderComponentTooltip(font, tip, mouseX, mouseY);
    }

    private void tip(String a, int ca, String b, int cb) {
        tip = new ArrayList<>();
        tip.add(Component.literal(a).withStyle(st -> st.withColor(ca)));
        if (b != null) tip.add(Component.literal(b).withStyle(st -> st.withColor(cb)));
    }

    private void header(GuiGraphics g, long now, float clock) {
        shimmer(g, "Hall of Champions", PX + 8, PY + 7, 0xC9B8FF, 0xFFFFFF, clock * 1.2f, 1);
        float x = AX;
        int y = PY + 22;
        for (int tr = 0; tr <= 5; tr++) {
            String label = tr == 0 ? "All" : TIER[tr];
            int w = font.width(label) + (tr == 0 ? 8 : 16), col = tr == 0 ? LILAC : COLOR[tr];
            boolean on = tier == tr;
            int tt = tr;
            float tx = x;
            boolean over = hit(x, y, x + w, y + 14, () -> {
                if (tier == tt) return;
                tier = tt;
                page = 0;
                if (view == View.BOSS) view = View.GRID;
                switched = Util.getMillis();
                burst(tx + w / 2f, y + 7, col, 10);
            });
            if (on) {
                fill(g, x, y, x + w, y + 14, col, .18f);
                glow(g, x, y, w, 14, col, .9f);
                frame(g, x, y, w, 14, 1, col, .9f);
            } else if (over) fill(g, x, y, x + w, y + 14, col, .1f);
            if (tr > 0) sprite(g, STAR[tr], x + 3, y + 2, 11, 10, 1);
            text(g, label, x + (tr > 0 ? 15 : 4), y + 3, on ? 0xFFFFFF : over ? lerp(col, 0xFFFFFF, .4f) : col, 1);
            if (on && tr > 0) star4(g, x + w - 1, y + 1, now);
            x += w + 3;
        }
        List<CineNetwork.BossBoard> list = filtered();                                                // how much of the filter has been soloed
        long claimed = list.stream().filter(b -> holder(b) != null).count();
        int bx = AX, bw = PW - 140, by = PY + 37, fw = Math.round(bw * claimed / (float) Math.max(1, list.size()));
        fill(g, bx, by, bx + bw, by + 1, 0x2A2350, 1);
        fill(g, bx, by, bx + fw, by + 1, tier == 0 ? VIOLET : COLOR[tier], 1);
        fill(g, bx + fw - 2, by - 1, bx + fw, by + 2, 0xFFFFFF, .9f);
        textR(g, claimed + " / " + list.size(), PX + PW - 8, PY + 8, 0x9F94D8, 1);
    }

    private void left(GuiGraphics g, long now, float clock) {
        int x = PX + 6, w = 120, y = PY + 24;
        text(g, tier == 0 ? "Standings" : TIER[tier] + " standings", x + 2, y, tier == 0 ? 0x9F94D8 : COLOR[tier], 1);
        y += 12;
        List<CineNetwork.Standing> st = standings();
        for (int i = 0; i < Math.min(5, st.size()); i++) {
            var p = st.get(i);
            float target = y + i * 16, cur = rowY.getOrDefault(p.name(), target), ry = cur + (target - cur) * .18f;   // rows glide to their new place
            rowY.put(p.name(), ry);
            float enter = clamp01((now - opened - 250 - i * 90) / 260f), slide = (1 - easeOutBack(enter)) * -(w + 10);
            int iy = Math.round(ry);
            boolean sel = view == View.PLAYER && player != null && player.id().equals(p.id());
            boolean over = hit(x, iy, x + w, iy + 15, () -> go(View.PLAYER, null, p));
            g.pose().pushPose();
            g.pose().translate(x - 2 + slide, 0, 0);
            SoloHud.rankRow(g, font, i, iy, w + 2, 15, clock, SoloHud.skin(p.id(), p.name()));
            SoloHud.rankText(g, font, cut(p.name(), w - 46), 28, iy + 4, i, clock + i * 9, true, 0xDDDDDD);
            String sc = String.valueOf(score(p, tier));
            SoloHud.rankText(g, font, sc, w - 1 - font.width(sc) - (i < 3 ? 1 : 0), iy + 4, i, clock, false, 0xBBBBBB);
            if (i < 3) SoloHud.rankSparkles(g, i, iy, w + 2, 15, clock);
            g.pose().popPose();
            if (over || sel) brackets(g, x + 1, iy + 1, w - 2, 13, sel ? 0xFFFFFF : LILAC, sel ? .9f : .6f);
        }
        List<CineNetwork.BossBoard> list = filtered();                                                // the filter in two numbers
        int kills = list.stream().mapToInt(CineNetwork.BossBoard::kills).sum();
        long soloed = list.stream().filter(b -> holder(b) != null).count();
        y = PY + 122;
        fill(g, x, y, x + w, y + 1, 0x2A2350, 1);
        y += 6;
        text(g, "Kills", x + 2, y, 0x8F86B8, 1);
        textR(g, String.valueOf(kills), x + w - 2, y, 0xFFFFFF, 1);
        text(g, "Soloed", x + 2, y + 11, 0x8F86B8, 1);
        textR(g, soloed + " / " + list.size(), x + w - 2, y + 11, 0xFFD24A, 1);
        y += 26;
        if (tier == 0) latest(g, now, x, y, w);
        else if (!st.isEmpty() && score(st.get(0), tier) > 0) tierChampion(g, now, clock, st.get(0), x, y);
    }

    /** The newest records, newest first. */
    private void latest(GuiGraphics g, long now, int x, int y, int w) {
        text(g, "Latest records", x + 2, y, 0x9F94D8, 1);
        List<CineNetwork.BossBoard> recent = new ArrayList<>(bosses().stream().filter(b -> holder(b) != null && b.recordAt() > 0).toList());
        recent.sort(Comparator.comparingLong(b -> -b.recordAt()));
        for (int i = 0; i < Math.min(5, recent.size()); i++) {
            var b = recent.get(i);
            SoloBoard.Stat h = holder(b);
            int ry = y + 11 + i * 15, col = COLOR[b.tier()];
            float a = clamp01((now - switched - 200 - i * 70) / 220f);
            boolean over = hit(x, ry, x + w, ry + 14, () -> go(View.BOSS, b, null));
            fill(g, x, ry, x + w, ry + 14, over ? 0x24184E : 0x120E26, .85f * a);
            fill(g, x, ry, x + 2, ry + 14, col, a);
            face(g, h, x + 4, ry + 3, 8);
            text(g, cut(b.name(), 62), x + 15, ry + 3, col, a);
            textR(g, clock(h.solo()), x + w - 3, ry + 3, 0xFFD24A, a);
            if (over) {
                glow(g, x, ry, w, 14, col, .7f);
                tip(h.name() + "  " + SoloBoard.time(h.solo()), 0xFFD24A, date(b.recordAt()), 0x9F94D8);
            }
        }
    }

    private void tierChampion(GuiGraphics g, long now, float clock, CineNetwork.Standing top, int x, int y) {
        int col = COLOR[tier];
        beam(g, x + 30, y + 82, y + 14, 46, now, col, 1);
        BossModels.entity(g, BoardClient.statue(top), x + 4, y, 52, 84, Mth.sin(now / 2200f) * 25 - 10, Mth.sin(now / 1400f) * 20, 0, false, "statue");
        if (hit(x + 4, y, x + 56, y + 84, () -> go(View.PLAYER, null, top))) brackets(g, x + 6, y + 2, 48, 80, LILAC, .8f);
        text(g, "Champion", x + 60, y + 18, col, 1);
        shimmer(g, cut(top.name(), 60), x + 60, y + 30, 0xFFC93A, 0xFFFBE0, clock * 1.3f, 1);
        big(g, String.valueOf(score(top, tier)), x + 60, y + 44, 2, 0xFFD24A, 1);
        int n = held(top, tier).size();
        text(g, n + (n == 1 ? " record" : " records"), x + 60, y + 64, 0xC9B8FF, 1);
    }

    private static void face(GuiGraphics g, SoloBoard.Stat s, int x, int y, int size) {
        net.minecraft.client.gui.components.PlayerFaceRenderer.draw(g, SoloHud.skin(s.id(), s.name()), x, y, size);
    }

    private void grid(GuiGraphics g, long now, long va) {
        List<CineNetwork.BossBoard> list = filtered();
        int pages = Math.max(1, (list.size() + PER - 1) / PER);
        page = Math.min(page, pages - 1);
        for (int i = 0; i < PER; i++) {
            int idx = page * PER + i;
            if (idx >= list.size()) break;
            var b = list.get(idx);
            int cx = AX + i % COLS * (TW + 2), cy = AY + i / COLS * (TH + 3), col = COLOR[b.tier()];
            float pop = easeOutBack(clamp01((va - i * 28) / 260f));
            if (pop <= .01f) continue;
            boolean over = hit(cx, cy, cx + TW, cy + TH, () -> {
                burst(cx + TW / 2f, cy + TH / 2f, col, 14);
                go(View.BOSS, b, null);
            });
            boolean known = b.kills() > 0;
            SoloBoard.Stat h = holder(b);
            g.pose().pushPose();
            g.pose().translate(cx + TW / 2f, cy + TH / 2f, 0);
            g.pose().scale(pop, pop, 1);
            g.pose().translate(-(cx + TW / 2f), -(cy + TH / 2f), 0);
            fill(g, cx, cy, cx + TW, cy + TH, over ? 0x1C1440 : 0x120E26, .92f);
            fill(g, cx, cy + TH - 1, cx + TW, cy + TH, col, known ? .9f : .35f);
            if (h != null) fill(g, cx, cy, cx + TW, cy + 1, 0xFFC93A, .5f);
            if (over) {
                glow(g, cx, cy, TW, TH, col, .9f);
                frame(g, cx, cy, TW, TH, 1, col, 1);
            }
            if (!known) halo(g, cx + TW / 2f, cy + 26, 16, col, .45f);
            float spin = (now / (over ? 700f : 2600f) + i * .7f) * 57.3f % 360;
            if (!BossModels.draw(g, b.boss(), cx + 3, cy + 2, TW - 6, 46, spin, !known)) textC(g, "?", cx + TW / 2f, cy + 20, col, 1);
            if (!known) textC(g, "???", cx + TW / 2f, cy + 50, 0x5A5080, 1);
            else if (h != null) {
                face(g, h, cx + 4, cy + 50, 8);
                textR(g, clock(h.solo()), cx + TW - 3, cy + 50, 0xFFD24A, 1);
            } else textR(g, b.kills() + " kills", cx + TW - 3, cy + 50, 0x9F94D8, 1);
            if (over) {
                tip(b.name(), col, TIER[b.tier()] + " " + ROMAN[b.tier()], 0x9F94D8);
                star4(g, cx + TW - 2, cy + 2, now);
            }
            g.pose().popPose();
        }
        if (pages > 1) for (int i = 0; i < pages; i++) {                                                  // page dots; the wheel turns them
            int dx = AX + AW / 2 - pages * 4 + i * 8, dy = AY + AH - 1, pi = i;
            hit(dx - 2, dy - 3, dx + 5, dy + 4, () -> {
                page = pi;
                switched = Util.getMillis();
            });
            fill(g, dx, dy, dx + 4, dy + 2, i == page ? 0xFFFFFF : 0x4A3F80, 1);
            if (i == page) halo(g, dx + 2, dy + 1, 5, VIOLET, .7f);
        }
    }

    private void back(GuiGraphics g, long now, int x, int y) {
        int w = 30, h = 13;
        boolean over = hit(x, y, x + w, y + h, () -> go(View.GRID, null, null));
        glow(g, x, y, w, h, VIOLET, over ? 1 : .6f);
        fill(g, x, y, x + w, y + h, over ? 0x24184E : 0x150F30, .95f);
        frame(g, x, y, w, h, 1, 0x7A5CE0, 1);
        textC(g, "Back", x + w / 2f, y + 3, over ? 0xFFFFFF : LILAC, 1);
        float rx = w / 2f + 4, ry = h / 2f + 3, cx = x + w / 2f, cy = y + h / 2f;                        // a moon going round the button
        double base = now / 2400.0 * Math.PI * 2;
        for (int kk = 6; kk >= 0; kk--) {
            double a = base - kk * .035;
            float px = Math.round(cx + (float) Math.cos(a) * rx), py = Math.round(cy + (float) Math.sin(a) * ry);
            if (kk == 0) {
                halo(g, px, py, 4, SHEEN, .8f);
                fill(g, px - 1, py - 1, px + 1, py + 1, 0xFFFFFF, 1);
            } else fill(g, px, py, px + 1, py + 1, MOTE, .6f * (1 - kk / 7f));
        }
    }

    private void statBox(GuiGraphics g, int x, int y, int w, String label, String value, int col, long now, int delay) {
        float a = clamp01((now - switched - delay) / 220f), lift = (1 - easeOutBack(a)) * 6;
        g.pose().pushPose();
        g.pose().translate(0, lift, 0);
        fill(g, x, y, x + w, y + 22, 0x140F2C, .9f * a);
        frame(g, x, y, w, 22, 1, 0x3A2F78, a);
        text(g, label, x + 4, y + 3, 0x8F86B8, a);
        text(g, value, x + 4, y + 12, col, a);
        g.pose().popPose();
    }

    /** The model's box, turned by dragging (and slowly by itself when not). */
    private void dragBox(int x, int y, int w, int h) {
        hits.add(new Hit(x, y, x + w, y + h, () -> {}, true));
        if (Float.isNaN(dragX)) yaw += 0.35f;
    }

    private void bossView(GuiGraphics g, long now, float clock, long va) {
        var b = boss;
        int col = COLOR[b.tier()], x0 = AX, y0 = AY, mid = x0 + 104;
        boolean known = b.kills() > 0;
        warp(g, x0 + 52, y0 + 90, va, 11);
        back(g, now, x0, y0);
        beam(g, x0 + 52, y0 + 190, y0 + 30, 90, now, col, easeOutCubic(va / 450f));
        dragBox(x0, y0 + 18, 104, 168);
        float pop = keys(clamp01(va / 520f), new float[]{0, .45f, .75f, 1}, new float[]{.2f, 1.06f, .98f, 1});
        g.pose().pushPose();
        g.pose().translate(x0 + 52, y0 + 186, 0);
        g.pose().scale(pop, pop, 1);
        g.pose().translate(-(x0 + 52), -(y0 + 186), 0);
        if (!known) halo(g, x0 + 52, y0 + 100, 40, col, .5f);
        if (!BossModels.draw(g, b.boss(), x0, y0 + 18, 104, 168, yaw, !known)) big(g, "?", x0 + 44, y0 + 80, 3, col, 1);
        g.pose().popPose();
        // the name punched in, its tier
        float nk = easeOutBack(clamp01(va / 300f)), ns = (1 + (1 - nk) * 1.5f) * 1.5f;
        g.pose().pushPose();
        g.pose().translate(mid + 6, y0 + 2, 0);
        g.pose().scale(ns, ns, 1);
        shimmer(g, cut(b.name(), 128), 0, 0, col, 0xFFFFFF, clock * 1.2f, clamp01(va / 150f));
        g.pose().popPose();
        sprite(g, STAR[b.tier()], mid + 6, y0 + 17, 11, 10, 1);
        text(g, TIER[b.tier()] + " " + ROMAN[b.tier()], mid + 20, y0 + 18, col, 1);
        // the record, and first blood
        int y = y0 + 32;
        SoloBoard.Stat h = holder(b);
        if (h != null) {
            float a = clamp01((va - 120) / 240f);
            fill(g, mid + 4, y, mid + 200, y + 30, 0x2A1D08, .55f * a);
            glow(g, mid + 4, y, 196, 30, 0xFFC93A, (.5f + .2f * Mth.sin(now / 400f)) * a);
            frame(g, mid + 4, y, 196, 30, 1, 0xC27C00, a);
            text(g, "Record", mid + 8, y + 4, 0xFFD24A, a);
            face(g, h, mid + 8, y + 15, 10);
            if (a > .5f) SoloHud.rankText(g, font, h.name(), mid + 21, y + 16, 0, clock, true, 0);
            String tm = SoloBoard.time(h.solo());
            g.pose().pushPose();
            g.pose().translate(mid + 199 - font.width(tm) * 1.5f - 3, y + 4, 0);
            g.pose().scale(1.5f, 1.5f, 1);
            shimmer(g, tm, 0, 0, 0xFFC21E, 0xFFFBE0, clock * 1.4f, a);
            g.pose().popPose();
            textR(g, date(b.recordAt()), mid + 197, y + 19, 0x9C8A60, a);
        } else {
            fill(g, mid + 4, y, mid + 200, y + 30, 0x140F2C, .8f);
            frame(g, mid + 4, y, 196, 30, 1, 0x3A2F78, 1);
            text(g, "Record", mid + 8, y + 4, 0x8F86B8, 1);
            text(g, known ? "Nobody has soloed it" : "-", mid + 8, y + 16, 0xC9B8FF, 1);
        }
        y += 35;
        if (!b.firstBy().isEmpty()) {
            text(g, "First blood", mid + 6, y, 0xFF8A8A, 1);
            textR(g, date(b.firstAt()), mid + 200, y, 0x9F7070, 1);
            int fx = mid + 6;
            for (int i = 0; i < Math.min(3, b.firstBy().size()); i++) {
                CineNetwork.Standing p = standing(b.firstBy().get(i));
                if (p != null) net.minecraft.client.gui.components.PlayerFaceRenderer.draw(g, SoloHud.skin(p.id(), p.name()), fx, y + 10, 8);
                fx += 10;
            }
            text(g, cut(String.join(", ", b.firstBy()), 196 - (fx - mid)), fx + 2, y + 10, 0xFFFFFF, 1);
            y += 22;
        }
        int third = 63;
        statBox(g, mid + 4, y, third, "Kills", String.valueOf(b.kills()), 0xFFFFFF, now, 160);
        statBox(g, mid + 4 + third + 3, y, third, "Abandoned", String.valueOf(b.abandoned()), b.abandoned() > 0 ? 0xFF6E8A : 0xC9B8FF, now, 210);
        statBox(g, mid + 4 + 2 * (third + 3), y, third, "Fastest kill", b.fastest() > 0 ? clock(b.fastest()) : "-", ICE, now, 260);
        y += 28;
        // soloed by: the fight HUD's rows, sliding in one after another
        text(g, "Soloed by", mid + 6, y, 0xFFD24A, 1);
        y += 11;
        List<SoloBoard.Stat> solos = b.rows().stream().filter(r -> r.solo() >= 0).limit(5).toList();
        if (solos.isEmpty()) text(g, "-", mid + 6, y + 2, 0x6A6090, 1);
        for (int i = 0; i < solos.size(); i++) {
            var r = solos.get(i);
            float s = clamp01((va - 200 - i * 70) / 200f), off = (1 - easeOutBack(s)) * -60;
            if (s <= 0) continue;
            int ry = y + i * 15, rx = mid + 4, w = 196;
            CineNetwork.Standing p = standing(r.name());
            boolean over = hit(rx, ry, rx + w, ry + 14, () -> { if (p != null) go(View.PLAYER, null, p); });
            g.pose().pushPose();
            g.pose().translate(rx - 2 + off, 0, 0);
            SoloHud.rankRow(g, font, i, ry, w + 2, 14, clock, SoloHud.skin(r.id(), r.name()));
            SoloHud.rankText(g, font, r.name(), 28, ry + 3, i, clock + i * 9, true, 0xDDDDDD);
            String tm = SoloBoard.time(r.solo());
            SoloHud.rankText(g, font, tm, w - 2 - font.width(tm) - (i < 3 ? 1 : 0), ry + 3, i, clock, i == 0, 0xBBBBBB);
            if (i < 3) SoloHud.rankSparkles(g, i, ry, w + 2, 14, clock);
            g.pose().popPose();
            if (over) brackets(g, rx + 1, ry + 1, w - 2, 12, LILAC, .7f);
        }
    }

    private void playerView(GuiGraphics g, long now, float clock, long va) {
        var p = player;
        List<CineNetwork.Standing> st = standings();
        int rank = 0;
        for (int i = 0; i < st.size(); i++) if (st.get(i).id().equals(p.id())) rank = i;
        int x0 = AX, y0 = AY, mid = x0 + 104;
        warp(g, x0 + 52, y0 + 90, va, 19);
        back(g, now, x0, y0);
        beam(g, x0 + 52, y0 + 190, y0 + 30, 80, now, rank == 0 ? 0xFFC93A : VIOLET, easeOutCubic(va / 450f));
        dragBox(x0 + 6, y0 + 20, 92, 160);
        float head = Mth.clamp((mx - (x0 + 52)) / 2.5f, -45, 45);                                   // the head follows the cursor
        float pop = keys(clamp01(va / 520f), new float[]{0, .45f, .75f, 1}, new float[]{.2f, 1.06f, .98f, 1});
        g.pose().pushPose();
        g.pose().translate(x0 + 52, y0 + 180, 0);
        g.pose().scale(pop, pop, 1);
        g.pose().translate(-(x0 + 52), -(y0 + 180), 0);
        BossModels.entity(g, BoardClient.statue(p), x0 + 6, y0 + 20, 92, 160, yaw % 360 - 30, -head, Mth.clamp((my - (y0 + 50)) / 4f, -25, 25), false, "statue");
        g.pose().popPose();
        // name, place and score
        float a = clamp01(va / 150f);
        g.pose().pushPose();
        g.pose().translate(mid + 6, y0 + 2, 0);
        g.pose().scale(1.5f, 1.5f, 1);
        if (rank < 3 && a > .5f) SoloHud.rankText(g, font, p.name(), 0, 0, rank, clock, true, 0xFFFFFF);
        else text(g, p.name(), 0, 0, 0xFFFFFF, a);
        g.pose().popPose();
        text(g, "#" + (rank + 1) + (tier > 0 ? "  " + TIER[tier] : ""), mid + 6, y0 + 17, rank < 3 ? new int[]{0xFFC93A, 0xC7D1DD, 0xC4702F}[rank] : 0xBBBBBB, 1);
        String sc = String.valueOf(score(p, tier));
        big(g, sc, mid + 200 - font.width(sc) * 2.5f, y0, 2.5f, 0xFFD24A, 1);
        // the numbers
        List<CineNetwork.BossBoard> held = new ArrayList<>(held(p, tier));
        Object[][] vals = {{"Records", held.size(), 0xFFD24A}, {"Solos", p.solos(), 0xFFFFFF}, {"Kills", p.kills(), 0xFFFFFF}, {"Bosses", p.bosses(), ICE},
                {"Firsts", p.firsts(), 0xFF8A8A}};
        for (int i = 0; i < vals.length; i++)
            statBox(g, mid + 4 + i * 39, y0 + 28, 37, (String) vals[i][0], String.valueOf(vals[i][1]), (Integer) vals[i][2], now, 120 + i * 50);
        // badges: a star per tier, first blood, the cuck
        List<Object[]> items = new ArrayList<>();
        for (int t = 5; t >= 1; t--) if (p.stars()[t] > 0) items.add(new Object[]{STAR[t], p.stars()[t], TIER[t] + ": " + p.stars()[t] + " beaten", COLOR[t]});
        if (p.stars()[0] > 0) items.add(new Object[]{STAR[0], p.stars()[0], "Minibosses: " + p.stars()[0] + " beaten", COLOR[0]});
        if (p.firsts() > 0) items.add(new Object[]{FLAG, p.firsts(), "First blood: " + p.firsts(), 0xFF8A8A});
        if (p.assists() > 0) items.add(new Object[]{CUCK, p.assists(), "Cuck: " + p.assists(), 0xA8C0FF});
        float bx = mid + 6;
        int by = y0 + 56;
        for (int i = 0; i < items.size(); i++) {
            Object[] it = items.get(i);
            float ia = clamp01((va - 300 - i * 60) / 200f);
            if (ia <= 0) continue;
            String n = String.valueOf(it[1]);
            int w = 13 + font.width(n);
            float sc2 = easeOutBack(ia);
            g.pose().pushPose();
            g.pose().translate(bx + 5, by + 5, 0);
            g.pose().scale(sc2, sc2, 1);
            g.pose().translate(-(bx + 5), -(by + 5), 0);
            if (over(bx, by, bx + w, by + 10)) {
                halo(g, bx + 5, by + 5, 8, (Integer) it[3], .9f);
                tip((String) it[2], (Integer) it[3], null, 0);
            }
            sprite(g, (ResourceLocation) it[0], bx, by, 11, 10, 1);
            text(g, n, bx + 13, by + 1, 0xFFFFFF, 1);
            g.pose().popPose();
            bx += w + 6;
        }
        // the records they hold: click one for its boss
        int y = y0 + 72;
        text(g, "Records held", mid + 6, y, 0xFFD24A, 1);
        y += 11;
        held.sort(Comparator.comparingInt((CineNetwork.BossBoard b) -> -b.tier()).thenComparingLong(b -> holder(b).solo()));
        int vis = 7;
        listMax = Math.max(0, held.size() - vis);
        listScroll = Math.min(listScroll, listMax);
        for (int i = 0; i < Math.min(vis, held.size() - listScroll); i++) {
            var b = held.get(listScroll + i);
            float ia = clamp01((va - 380 - i * 45) / 200f);
            int ry = y + i * 14, rx = mid + 4, w = 196, col = COLOR[b.tier()];
            boolean over = hit(rx, ry, rx + w, ry + 13, () -> go(View.BOSS, b, null));
            fill(g, rx, ry, rx + w, ry + 13, over ? 0x24184E : 0x120E26, .85f * ia);
            fill(g, rx, ry, rx + 2, ry + 13, col, ia);
            sprite(g, STAR[b.tier()], rx + 4, ry + 2, 11, 10, ia);
            text(g, cut(b.name(), 120), rx + 17, ry + 3, col, ia);
            textR(g, SoloBoard.time(holder(b).solo()), rx + w - 3, ry + 3, 0xFFD24A, ia);
            if (over) glow(g, rx, ry, w, 13, col, .7f);
        }
        if (held.isEmpty()) text(g, "-", mid + 6, y + 2, 0x6A6090, 1);
        if (listMax > 0) {
            int th = Math.max(8, Math.round(98f * vis / held.size())), ty = y + Math.round((98 - th) * listScroll / (float) listMax);
            fill(g, mid + 202, y, mid + 203, y + 98, 0x2A2350, 1);
            fill(g, mid + 201, ty, mid + 204, ty + th, VIOLET, 1);
        }
    }
}
