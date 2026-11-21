package com.groid.cinematics.memory.client.ui;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.groid.cinematics.core.net.CineNetwork;
import com.groid.cinematics.memory.delve.DelveItems;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.groid.cinematics.board.client.ForgeFx.*;
import static com.groid.cinematics.memory.client.ui.DelveUi.*;

/**
 * What stays between runs (docs/delve/UPGRADES.md), in the Hall's iron-and-ember look. Upgrades: the four ranked lines as gauges (rungs you climb). Classes: a roster of each class's real
 * signature weapon, its rank and the three talent paths as lanes of rune plates joined by links that flow once learned. Unlocks: the one-time unlocks in rows. Goals, Found, Runs.
 * It reacts: plates lift under the mouse, what you can afford pulses, a purchase flashes and throws sparks from the plate, the Echo count rolls up or down, a refused click shakes the
 * button, and the tab bar slides. The server sends the whole view as JSON and checks every purchase. Everything is laid out in one panel scaled to fit; nothing is drawn outside it.
 */
public class RemembranceScreen extends Screen {
    private static final float W = 380, H = 222;
    private static final String[] TABS = {"Upgrades", "Classes", "Unlocks", "Goals", "Found", "Runs"};
    private static final int[] TAB_RGB = {0xFF6F8D, 0xFFD24A, 0xB560FF, 0x8FE08F, 0x7FD0E8, 0xFF8A6A};
    private static final int ROW = 24, GOAL_ROW = 25, CODEX_COLS = 16;
    private static final String[] LINES = {"Vitality", "Might", "Haste", "Armor"};
    private static final int[] LINE_RGB = {0xFF6F8D, 0xFF9A4D, 0x8BE07A, 0x6AB7FF};
    private static final String[][] LINE_ART = {RuneIcon.HEART, RuneIcon.BURST, RuneIcon.WING, RuneIcon.SHIELD};
    private static final String[] LINE_NAME = {"Vitality", "Might", "Haste", "Resolve"};
    private static final int[] PATH_RGB = {0xFF6A5C, 0x6AD3FF, 0xC28BFF};
    private static final Map<String, Integer> GROUP_RGB = Map.of("Coin", 0xFFD24A, "Boons", 0xB560FF, "Start", 0x8FE08F, "Survive", 0xFF8A6A, "Legend", 0xFFAA00, "Trade", 0x7FD0E8);

    private static int tab;
    private static String selected = "", selectedClass = "", selectedTalent = "";
    private static long tabAt;
    private static float tabBar = -1, echoShown = -1;
    private static Set<String> lastOwned;
    private static String shakeId = "", lastHover = "";
    private static long shakeAt;

    private final JsonObject v;
    private final Map<String, Long> fresh = new HashMap<>();
    private final Set<String> burstDone = new HashSet<>();
    private float k = 1, X, Y, mx = -1, my = -1;
    private int scroll;
    private long now;
    private String tip, hoverKey;
    private final List<Runnable> clicks = new ArrayList<>();
    private final List<float[]> boxes = new ArrayList<>();

    private RemembranceScreen(JsonObject v) {
        super(Component.literal("Upgrades"));
        this.v = v;
        if (selectedClass.isEmpty() || find(selectedClass) == null) selectedClass = v.get("cls").getAsString();
        Set<String> owned = new HashSet<>();
        for (JsonElement e : v.getAsJsonArray("unlocks")) if (e.getAsJsonObject().get("state").getAsInt() == 2) owned.add(e.getAsJsonObject().get("id").getAsString());
        for (JsonElement c : v.getAsJsonArray("classes"))
            for (JsonElement p : c.getAsJsonObject().getAsJsonArray("paths"))
                for (JsonElement n : p.getAsJsonObject().getAsJsonArray("nodes")) if (n.getAsJsonObject().get("state").getAsInt() == 2) owned.add(n.getAsJsonObject().get("id").getAsString());
        long t = Util.getMillis();
        if (lastOwned != null) for (String id : owned) if (!lastOwned.contains(id)) fresh.put(id, t);          // bought a moment ago: it flashes and throws sparks
        lastOwned = owned;
        if (echoShown < 0) echoShown = v.get("echoes").getAsInt();
        if (tabBar < 0) tabBar = 0;
    }

    /** Dev: which tab shows. */
    public static void devTab(int t) {
        tab = t;
        tabAt = Util.getMillis();
    }

    public static void open(String json) {
        Minecraft.getInstance().setScreen(new RemembranceScreen(JsonParser.parseString(json).getAsJsonObject()));
    }

    @Override
    protected void init() {
        k = Math.min(1, Math.min(width / (W + 8), height / (H + 8)));
        X = (width / k - W) / 2;
        Y = (height / k - H) / 2;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics g) {}

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        now = Util.getMillis();
        mx = mouseX / k;
        my = mouseY / k;
        tip = null;
        hoverKey = null;
        clicks.clear();
        boxes.clear();
        g.pose().pushPose();
        g.pose().scale(k, k, 1);
        panel(g, Math.round(width / k), Math.round(height / k), X, Y, W, H, EDGE);
        heatGlow(g, X + 2, Y + H - 40, W - 4, 38, now, .8f);
        embers(g, X + 4, Y + 30, W - 8, H - 34, now, 6, 91, .55f);
        text(g, TABS[tab].toUpperCase(java.util.Locale.ROOT), X + 6, Y + 6, HOT, 1);
        int echoes = v.get("echoes").getAsInt();
        echoShown += (echoes - echoShown) * .18f;                                                      // the Echo count rolls to its new value
        if (Math.abs(echoes - echoShown) < .5f) echoShown = echoes;
        amount(g, new net.minecraft.world.item.ItemStack(DelveItems.point()), String.valueOf(Math.round(echoShown)), X + W - 6, Y + 6, echoShown > echoes + .5f ? BAD : POINTS);
        tabs(g);
        float top = Y + 37, rise = Math.max(0, 1 - (now - tabAt) / 160f) * 5;                           // a tab's content slides up into place
        g.pose().pushPose();
        g.pose().translate(0, rise, 0);
        switch (tab) {
            case 0 -> upgrades(g, top);
            case 1 -> classes(g, top);
            case 2 -> unlocks(g, top);
            case 3 -> goals(g, top);
            case 4 -> found(g, top);
            default -> runs(g, top);
        }
        g.pose().popPose();
        sparks(g, now);
        if (hoverKey != null && !hoverKey.equals(lastHover)) Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.get(), 1.7f, .18f));
        lastHover = hoverKey == null ? "" : hoverKey;
        if (tip != null) {
            List<FormattedCharSequence> lines = font.split(Component.literal(tip), 150);
            float px = Math.min(mx + 8, width / k - 160), py = Math.min(my + 8, height / k - 8 - lines.size() * 10);
            g.pose().pushPose();
            g.pose().translate(0, 0, 400);
            fill(g, px - 3, py - 3, px + 154, py + lines.size() * 10 + 2, PLATE, .98f);
            frame(g, px - 3, py - 3, 157, lines.size() * 10 + 5, 1, EDGE, .9f);
            for (int i = 0; i < lines.size(); i++) g.drawString(font, lines.get(i), (int) px, (int) py + i * 10, 0xFF000000 | ASH, false);
            g.pose().popPose();
        }
        g.pose().popPose();
    }

    private void tabs(GuiGraphics g) {
        float tx = X + 6, target = tx;
        float[] xs = new float[TABS.length], ws = new float[TABS.length];
        for (int i = 0; i < TABS.length; i++) {
            ws[i] = font.width(TABS[i]) + 18;
            xs[i] = tx;
            tx += ws[i] + 2;
        }
        target = xs[tab];
        tabBar = tabBar < 0 ? target : tabBar + (target - tabBar) * .3f;
        for (int i = 0; i < TABS.length; i++) {
            boolean on = tab == i, hov = over(xs[i], Y + 18, xs[i] + ws[i], Y + 32);
            fill(g, xs[i], Y + 18, xs[i] + ws[i], Y + 32, on ? PLATE_HI : hov ? PLATE_HI : PLATE, on ? 1 : hov ? .8f : 1);
            RuneIcon.draw(g, "tab_" + TABS[i], TAB_RGB[i], xs[i] + 2, Y + 20, 10, now, on || hov ? 1 : .35f);
            text(g, TABS[i], xs[i] + 14, Y + 21, on ? HOT : hov ? ASH : DIM, 1);
            if (hov) hoverKey = "tab" + i;
            int t = i;
            click(xs[i], Y + 18, xs[i] + ws[i], Y + 32, () -> {
                if (tab != t) tabAt = Util.getMillis();
                tab = t;
                scroll = 0;
                Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.get(), 1.2f, .5f));
            });
        }
        int w = 0;
        for (int i = 0; i < TABS.length; i++) if (i == tab) w = (int) ws[i];
        fill(g, tabBar, Y + 31, tabBar + w, Y + 33, TAB_RGB[tab], 1);                                   // the bar slides to the tab
    }

    // ---- Upgrades: the four ranked lines as gauges ----

    private void upgrades(GuiGraphics g, float top) {
        Map<String, List<JsonObject>> lines = new LinkedHashMap<>();
        for (String l : LINES) lines.put(l, new ArrayList<>());
        for (JsonElement e : v.getAsJsonArray("unlocks")) {
            JsonObject o = e.getAsJsonObject();
            List<JsonObject> l = lines.get(o.get("path").getAsString());
            if (l != null) l.add(o);
        }
        float gap = 5, cw = (W - 12 - 3 * gap) / 4f, ch = H - 37 - 36;
        StringBuilder total = new StringBuilder();
        for (int c = 0; c < LINES.length; c++) {
            List<JsonObject> rungs = lines.get(LINES[c]);
            if (rungs.isEmpty()) continue;
            float cx = X + 6 + c * (cw + gap);
            int rgb = LINE_RGB[c], owned = 0;
            JsonObject next = null;
            for (JsonObject r : rungs) {
                if (r.get("state").getAsInt() == 2) owned++;
                else if (next == null) next = r;
            }
            boolean hovCard = over(cx, top, cx + cw, top + ch);
            fill(g, cx, top, cx + cw, top + ch, PLATE, 1);
            frame(g, cx, top, cw, ch, 1, hovCard ? rgb : SEAM, hovCard ? .9f : 1);
            if (owned > 0) fill(g, cx + 1, top + 1, cx + cw - 1, top + 3, rgb, .35f + .1f * owned);
            float lift = hovCard ? -1.5f + Mth.sin(now / 260f) * .5f : 0;
            RuneIcon.drawPicto(g, "line_" + LINES[c], LINE_ART[c], rgb, cx + cw / 2 - 15, top + 6 + lift, 30, now, owned > 0 ? .7f + .3f * owned / rungs.size() : .4f);
            textC(g, LINE_NAME[c], cx + cw / 2, top + 40, HOT, 1);
            String per = rungs.get(0).get("desc").getAsString();
            String sum = bonus(per, owned);
            textC(g, owned == 0 ? "None yet" : sum, cx + cw / 2, top + 51, owned == 0 ? FAINT : GOOD, 1);
            if (owned > 0) total.append(total.length() == 0 ? "" : "   ").append(sum);
            float ry = top + 64;
            for (int i = 0; i < rungs.size(); i++) {
                JsonObject r = rungs.get(i);
                int st = r.get("state").getAsInt();
                float x0 = cx + 4, x1 = cx + cw - 4, y0 = ry + i * 18;
                boolean isNext = r == next, hov = over(x0, y0, x1, y0 + 16);
                int face = st == 2 ? 0x1E3320 : isNext && st == 1 ? PLATE_HI : PLATE;
                fill(g, x0, y0, x1, y0 + 16, face, 1);
                float pulse = isNext && st == 1 ? .55f + .45f * Mth.sin(now / 240f) : 1;
                frame(g, x0, y0, x1 - x0, 16, 1, hov && isNext ? GOLD : st == 2 ? rgb : isNext && st == 1 ? GOLD : SEAM, st == 2 ? .8f : pulse);
                if (st == 2) fill(g, x0 + 1, y0 + 1, x0 + 4, y0 + 15, rgb, 1);
                text(g, roman(i + 1), x0 + 6, y0 + 4, st == 2 ? HOT : isNext ? ASH : FAINT, 1);
                text(g, cut(shortStat(r.get("desc").getAsString()), (int) (x1 - x0 - 34)), x0 + 22, y0 + 4, st == 2 ? ASH : isNext ? ASH : FAINT, 1);
                if (st == 2) textR(g, "ok", x1 - 4, y0 + 4, GOOD, 1);
                else textR(g, String.valueOf(r.get("cost").getAsInt()), x1 - 4, y0 + 4, st == 1 ? POINTS : FAINT, 1);
                if (st == 0 && !isNext) fill(g, x0 + 1, y0 + 1, x1 - 1, y0 + 15, 0x000000, .4f);
                if (hov) {
                    hoverKey = r.get("id").getAsString();
                    tip = r.get("name").getAsString() + "\n" + r.get("desc").getAsString() + (st == 0 && isNext ? "\nNeeds " + r.get("needs").getAsString() : "");
                }
                String id = r.get("id").getAsString();
                float bx = (x0 + x1) / 2f, by = y0 + 8;
                if (fresh.containsKey(id)) celebrate(g, id, bx, by, x0, y0, x1 - x0, 16, rgb);
                if (isNext) click(x0, y0, x1, y0 + 16, () -> {
                    if (st == 1) send(id);
                    else shake(id);
                });
            }
        }
        float by = top + ch + 6;
        fill(g, X + 6, by, X + W - 6, by + 26, PLATE, 1);
        frame(g, X + 6, by, W - 12, 26, 1, SEAM, 1);
        text(g, "Always on", X + 12, by + 4, DIM, 1);
        text(g, total.length() == 0 ? "Buy a rung to start. Every run, every class." : cut(total.toString(), (int) W - 28), X + 12, by + 15, total.length() == 0 ? FAINT : GOOD, 1);
    }

    /** "+2 health (rank 1 of 4)" times {@code n}: "+4 health". */
    private static String bonus(String desc, int n) {
        String s = stat(desc);
        java.util.regex.Matcher m = java.util.regex.Pattern.compile("([+-]?)(\\d+)(%?)\\s*(.*)").matcher(s);
        if (!m.matches()) return s;
        return m.group(1) + Integer.parseInt(m.group(2)) * n + m.group(3) + " " + m.group(4);
    }

    private static String stat(String desc) {
        int i = desc.indexOf(" (");
        return i < 0 ? desc : desc.substring(0, i);
    }

    /** "+2% damage" as "+2% dmg": short enough for a rung. */
    private static String shortStat(String desc) {
        return stat(desc).replace("health", "hp").replace("damage", "dmg").replace("speed", "spd");
    }

    private static String roman(int n) {
        return switch (n) {
            case 1 -> "I";
            case 2 -> "II";
            case 3 -> "III";
            default -> "IV";
        };
    }

    /** A purchase just landed on this plate: a white strike over it and a shower of sparks, once. */
    private void celebrate(GuiGraphics g, String id, float cx, float cy, float x, float y, float w, float h, int rgb) {
        long age = now - fresh.get(id);
        strike(g, x, y, w, h, age);
        if (burstDone.add(id)) burst(cx, cy, rgb, 16);
    }

    private void shake(String id) {
        shakeId = id;
        shakeAt = Util.getMillis();
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.VILLAGER_NO, 1f, .5f));
    }

    private float shakeOf(String id) {
        long age = now - shakeAt;
        return id.equals(shakeId) && age < 320 ? Mth.sin(age / 24f) * (1 - age / 320f) * 3 : 0;
    }

    /** The purchase button shared by the tabs: the price with the Echo icon, and the word. A click sends {@code id}; a refused one shakes it. */
    private void buyButton(GuiGraphics g, float x, float y, float w, int cost, boolean can, String word, String id) {
        float sh = shakeOf(id);
        x += sh;
        boolean hov = over(x, y, x + w, y + 14);
        float pulse = can ? .6f + .4f * Mth.sin(now / 260f) : 1;
        fill(g, x, y, x + w, y + 14, can && hov ? EDGE : PLATE_HI, 1);
        frame(g, x, y, w, 14, 1, can ? GOLD : id.equals(shakeId) && now - shakeAt < 320 ? BAD : SEAM, can ? (hov ? 1 : pulse) : 1);
        item(g, new net.minecraft.world.item.ItemStack(DelveItems.point()), x + 8, y + 2, 10);
        text(g, String.valueOf(cost), x + 21, y + 3, can ? POINTS : FAINT, 1);
        textR(g, word, x + w - 8, y + 3, can ? HOT : FAINT, 1);
        if (hov) hoverKey = "buy" + id;
        click(x, y, x + w, y + 14, () -> {
            if (can) send(id);
            else shake(id);
        });
    }

    private void send(String id) {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.AMETHYST_BLOCK_CHIME, 1f));
        CineNetwork.CHANNEL.sendToServer(new CineNetwork.RemembranceBuy(id));
    }

    // ---- Unlocks: the one-time ones, a row per group ----

    private static boolean oneTime(JsonObject o) {
        String p = o.get("path").getAsString();
        if (p.equals("Class")) return false;                                                           // classes are bought on the Classes tab
        for (String l : LINES) if (l.equals(p)) return false;                                         // the ranked lines have their own tab
        return true;
    }

    private void unlocks(GuiGraphics g, float top) {
        Map<String, List<JsonObject>> paths = new LinkedHashMap<>();
        JsonObject first = null, chosen = null;
        for (JsonElement e : v.getAsJsonArray("unlocks")) {
            JsonObject o = e.getAsJsonObject();
            if (!oneTime(o)) continue;
            paths.computeIfAbsent(o.get("path").getAsString(), x -> new ArrayList<>()).add(o);
            if (first == null) first = o;
            if (o.get("id").getAsString().equals(selected)) chosen = o;
        }
        int rows = rowsFit();
        scroll = Math.max(0, Math.min(scroll, Math.max(0, paths.size() - rows)));
        float listR = X + W - 114, y = top;
        int idx = 0;
        JsonObject hovered = null;
        for (Map.Entry<String, List<JsonObject>> p : paths.entrySet()) {
            if (idx++ < scroll) continue;
            if (y + ROW > Y + H - 6) break;
            int rgb = GROUP_RGB.getOrDefault(p.getKey(), STEEL);
            fill(g, X + 6, y + 2, X + 9, y + 18, rgb, .8f);
            text(g, cut(p.getKey(), 44), X + 13, y + 7, ASH, 1);
            Map<String, Float> at = new LinkedHashMap<>();
            float x = X + 60;
            for (JsonObject o : p.getValue()) {
                at.put(o.get("id").getAsString(), x);
                x += 26;
            }
            for (JsonObject o : p.getValue()) {                                                       // the links first, so the plates sit on top; learned ones carry light
                String need = o.has("needsId") ? o.get("needsId").getAsString() : "";
                Float nx = at.get(need), me = at.get(o.get("id").getAsString());
                if (nx != null) link(g, nx + 20, y + 10, me, y + 10, o.get("state").getAsInt() > 0, rgb);
            }
            for (JsonObject o : p.getValue()) {
                float nx = at.get(o.get("id").getAsString());
                String id = o.get("id").getAsString();
                int state = o.get("state").getAsInt();
                boolean hov = over(nx, y, nx + 20, y + 20), sel = o == chosen;
                plateAt(g, id, rgb, nx, y, 20, state, hov, sel);
                if (fresh.containsKey(id)) celebrate(g, id, nx + 10, y + 10, nx, y, 20, 20, rgb);
                if (hov) {
                    hovered = o;
                    hoverKey = id;
                }
                click(nx, y, nx + 20, y + 20, () -> selected = id);
            }
            y += ROW;
        }
        if (paths.size() > rows) {                                                                       // a scroll bar, so a long list is never cut off without a sign
            float bh = rows * ROW, th = Math.max(10, bh * rows / paths.size());
            float bt = top + (bh - th) * scroll / Math.max(1, paths.size() - rows);
            fill(g, listR - 3, top, listR, top + bh, PLATE, 1);
            fill(g, listR - 3, bt, listR, bt + th, EDGE, 1);
        }
        if (hovered != null) chosen = hovered;
        if (chosen == null) chosen = first;
        if (chosen == null) return;
        int rgb = GROUP_RGB.getOrDefault(chosen.get("path").getAsString(), STEEL), state = chosen.get("state").getAsInt();
        float dx = X + W - 108, by = Y + H - 24;
        fill(g, dx, top, X + W - 6, Y + H - 6, PLATE, 1);
        frame(g, dx, top, 102, Y + H - 6 - top, 1, SEAM, 1);
        RuneIcon.draw(g, chosen.get("id").getAsString(), rgb, dx + 33, top + 5, 36, now, state == 2 ? 1 : state == 1 ? .8f : .3f);
        float ty = wrapC(g, chosen.get("name").getAsString(), dx + 51, top + 45, HOT, 98) + 3;
        wrapC(g, chosen.get("desc").getAsString(), dx + 51, ty, ASH, 98);
        String needs = chosen.get("needs").getAsString();
        if (state == 2) textC(g, "Owned", dx + 51, by + 3, GOOD, 1);
        else {
            if (state == 0 && !needs.isEmpty()) textC(g, cut("Needs " + needs, 98), dx + 51, by - 10, BAD, 1);
            buyButton(g, dx + 4, by, 94, chosen.get("cost").getAsInt(), state == 1, "Buy", chosen.get("id").getAsString());
        }
    }

    /** One rune plate in its state: owned (the family colour, lit), buyable (gold and pulsing), or locked (dim); it lifts and grows under the mouse. */
    private void plateAt(GuiGraphics g, String key, int rgb, float x, float y, float size, int state, boolean hov, boolean sel) {
        float cx = x + size / 2, cy = y + size / 2;
        g.pose().pushPose();
        if (hov) {
            g.pose().translate(cx, cy, 0);
            g.pose().scale(1.14f, 1.14f, 1);
            g.pose().translate(-cx, -cy, 0);
        }
        fill(g, x - 1, y - 1, x + size + 1, y + size + 1, state == 2 ? 0x1E3320 : state == 1 ? PLATE_HI : PLATE, 1);
        float pulse = state == 1 ? .5f + .5f * Mth.sin(now / 240f) : 1;
        if (state == 1) glow(g, x - 1, y - 1, size + 2, size + 2, GOLD, .5f + .5f * pulse);
        frame(g, x - 1, y - 1, size + 2, size + 2, 1, sel || hov ? GOLD : state == 2 ? rgb : state == 1 ? GOLD : SEAM, state == 1 && !hov ? .5f + .5f * pulse : 1);
        RuneIcon.draw(g, key, rgb, x, y, size, now, state == 2 ? 1 : state == 1 ? .7f : .15f);
        if (state == 0) fill(g, x, y, x + size, y + size, 0x000000, .45f);
        g.pose().popPose();
    }

    /** A link from (x0, y0) to (x1, y1): dull when its far end is locked, bright with light running along it when it is learned. */
    private void link(GuiGraphics g, float x0, float y0, float x1, float y1, boolean live, int rgb) {
        float len = Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0));
        if (len < 1) return;
        float t0 = x0 == x1 ? Math.min(y0, y1) : Math.min(x0, x1);
        if (x0 == x1) fill(g, x0 - 1, Math.min(y0, y1), x0 + 1, Math.max(y0, y1), live ? lerp(rgb, 0x000000, .45f) : SEAM, 1);
        else fill(g, Math.min(x0, x1), y0 - 1, Math.max(x0, x1), y0 + 1, live ? lerp(rgb, 0x000000, .45f) : SEAM, 1);
        if (!live) return;
        for (int i = 0; i < 3; i++) {                                                                      // little lights run down the learned link
            float u = ((now / 900f) + i / 3f) % 1f, p = t0 + u * len;
            if (x0 == x1) fill(g, x0 - 1, p, x0 + 1, p + 2, lerp(rgb, 0xFFFFFF, .7f), .9f);
            else fill(g, p, y0 - 1, p + 2, y0 + 1, lerp(rgb, 0xFFFFFF, .7f), .9f);
        }
    }

    private int rowsFit() {
        return (int) ((H - 43) / ROW);
    }

    // ---- Classes ----

    private JsonObject find(String id) {
        for (JsonElement e : v.getAsJsonArray("classes")) if (e.getAsJsonObject().get("id").getAsString().equals(id)) return e.getAsJsonObject();
        return null;
    }

    private void classes(GuiGraphics g, float top) {
        JsonArray all = v.getAsJsonArray("classes");
        JsonObject cur = find(selectedClass);
        if (cur == null) return;
        float lx = X + 6, rowH = 17, lw = 92;
        for (int i = 0; i < all.size(); i++) {                                                           // the roster: each class's real weapon, its rank and a thin XP bar
            JsonObject c = all.get(i).getAsJsonObject();
            float y = top + i * rowH;
            boolean open = c.get("open").getAsBoolean(), sel = c == cur, hov = over(lx, y, lx + lw, y + rowH - 1);
            float nudge = hov && !sel ? 2 : 0;
            fill(g, lx, y, lx + lw, y + rowH - 1, sel || hov ? PLATE_HI : PLATE, 1);
            frame(g, lx, y, lw, rowH - 1, 1, sel ? GOLD : hov ? EDGE : SEAM, 1);
            if (sel) fill(g, lx + 1, y + 1, lx + 3, y + rowH - 2, GOLD, .5f + .4f * Mth.sin(now / 300f));
            draw(g, c.get("icon").getAsString(), lx + 4 + nudge, y + 1, 14);
            if (!open) fill(g, lx + 4, y + 1, lx + 18, y + 15, 0x000000, .55f);
            text(g, cut(c.get("name").getAsString(), 56), lx + 21 + nudge, y + 3, open ? (sel ? HOT : ASH) : FAINT, 1);
            if (open) {
                int from = c.get("from").getAsInt(), to = c.get("to").getAsInt(), xp = c.get("xp").getAsInt();
                float frac = to > 0 ? Mth.clamp((xp - from) / (float) Math.max(1, to - from), 0, 1) : 1;
                fill(g, lx + 21, y + 12, lx + lw - 20, y + 14, PLATE, 1);
                fill(g, lx + 21, y + 12, lx + 21 + (lw - 41) * frac, y + 14, c.get("points").getAsInt() > 0 ? GOOD : EMBER, 1);
                textR(g, String.valueOf(c.get("rank").getAsInt()), lx + lw - 4, y + 3, c.get("points").getAsInt() > 0 ? GOOD : DIM, 1);
                if (c.get("points").getAsInt() > 0) fill(g, lx + lw - 5, y + 12, lx + lw - 3, y + 14, GOOD, .5f + .5f * Mth.sin(now / 200f));
            } else text(g, "locked", lx + lw - 30, y + 3, FAINT, 1);
            if (hov) hoverKey = "cls" + i;
            String id = c.get("id").getAsString();
            click(lx, y, lx + lw, y + rowH - 1, () -> {
                selectedClass = id;
                selectedTalent = "";
            });
        }
        float mxL = X + 106, mxR = X + W - 114;                                                          // the middle: rank, XP bar and the three lanes
        boolean open = cur.get("open").getAsBoolean();
        text(g, cur.get("name").getAsString() + (open ? "  Rank " + cur.get("rank").getAsInt() : "  (locked)"), mxL, top, HOT, 1);
        if (open) {
            int rank = cur.get("rank").getAsInt(), from = cur.get("from").getAsInt(), to = cur.get("to").getAsInt(), xp = cur.get("xp").getAsInt();
            float bw = mxR - mxL;
            fill(g, mxL, top + 11, mxL + bw, top + 15, PLATE_HI, 1);
            if (to > 0) fill(g, mxL, top + 11, mxL + bw * Math.min(1f, (xp - from) / (float) Math.max(1, to - from)), top + 15, EMBER, 1);
            else fill(g, mxL, top + 11, mxL + bw, top + 15, GOOD, 1);
            int pts = cur.get("points").getAsInt();
            textR(g, pts + (pts == 1 ? " point" : " points"), mxR, top, pts > 0 ? GOOD : DIM, 1);
            if (pts > 0) glow(g, mxR - font.width(pts + (pts == 1 ? " point" : " points")) - 2, top - 2, font.width(pts + (pts == 1 ? " point" : " points")) + 4, 11, GOOD, .4f + .3f * Mth.sin(now / 260f));
            if (to > 0 && over(mxL, top + 9, mxR, top + 17)) tip = xp + " of " + to + " XP to rank " + (rank + 1) + ". Every run as " + cur.get("name").getAsString() + " or its variants earns XP, won or lost.";
        }
        JsonArray paths = cur.getAsJsonArray("paths");
        float colW = (mxR - mxL) / 3f, ny = top + 36;
        JsonObject hovered = null, chosen = null;
        for (int c = 0; c < paths.size(); c++) {
            JsonObject po = paths.get(c).getAsJsonObject();
            int rgb = PATH_RGB[c % 3];
            float cx = mxL + c * colW + colW / 2f;
            fill(g, cx - colW / 2 + 3, top + 20, cx + colW / 2 - 3, top + 32, PLATE, 1);
            fill(g, cx - colW / 2 + 3, top + 31, cx + colW / 2 - 3, top + 32, rgb, .8f);
            textC(g, cut(po.get("name").getAsString(), (int) colW - 6), cx, top + 22, ASH, 1);
            JsonArray ns = po.getAsJsonArray("nodes");
            for (int t = 1; t < ns.size(); t++) link(g, cx, ny + (t - 1) * 36 + 22, cx, ny + t * 36, ns.get(t).getAsJsonObject().get("state").getAsInt() == 2 || ns.get(t - 1).getAsJsonObject().get("state").getAsInt() == 2 && ns.get(t).getAsJsonObject().get("state").getAsInt() > 0, rgb);
            for (int t = 0; t < ns.size(); t++) {
                JsonObject n = ns.get(t).getAsJsonObject();
                String id = n.get("id").getAsString();
                int state = n.get("state").getAsInt();
                float ty = ny + t * 36, nx = cx - 11;
                boolean hov = over(nx, ty, nx + 22, ty + 22), sel = id.equals(selectedTalent);
                plateAt(g, id, rgb, nx, ty, 22, state, hov, sel);
                if (state != 2) textR(g, String.valueOf(n.get("cost").getAsInt()), nx + 22, ty + 15, state == 1 ? POINTS : FAINT, 1);
                if (fresh.containsKey(id)) celebrate(g, id, nx + 11, ty + 11, nx, ty, 22, 22, rgb);
                if (hov) {
                    hovered = n;
                    hoverKey = id;
                }
                if (sel) chosen = n;
                click(nx, ty, nx + 22, ty + 22, () -> selectedTalent = id);
            }
        }
        if (open && cur.get("spent").getAsInt() > 0 && !v.get("late").getAsBoolean()) {                  // a respec gives every point back, free, at the door
            float rx = mxL, ry = Y + H - 20;
            boolean hov = over(rx, ry, rx + 70, ry + 14);
            fill(g, rx, ry, rx + 70, ry + 14, hov ? EDGE : PLATE_HI, 1);
            frame(g, rx, ry, 70, 14, 1, GOLD, 1);
            textC(g, "Respec (free)", rx + 35, ry + 3, HOT, 1);
            String id = "respec_" + cur.get("id").getAsString();
            click(rx, ry, rx + 70, ry + 14, () -> send(id));
        } else if (open && v.get("late").getAsBoolean()) {
            text(g, "Talents change at the door", mxL, Y + H - 17, FAINT, 1);
        }
        float dx = X + W - 108, dy = top;                                                                // the right: the talent under the mouse, or the class
        fill(g, dx, dy, X + W - 6, Y + H - 6, PLATE, 1);
        frame(g, dx, dy, 102, Y + H - 6 - dy, 1, SEAM, 1);
        JsonObject show = hovered != null ? hovered : chosen;
        if (!open) {                                                                                      // a locked class: what it is and what it costs
            draw(g, cur.get("icon").getAsString(), dx + 33, dy + 5, 36);
            float ty = wrapC(g, cur.get("name").getAsString(), dx + 51, dy + 45, HOT, 98) + 3;
            ty = wrapC(g, cur.get("desc").getAsString(), dx + 51, ty, ASH, 98) + 3;
            wrapC(g, "Leans " + cur.get("lean").getAsString() + ". Talents unlock with the class.", dx + 51, ty, DIM, 98);
            if (cur.has("unlock")) buyButton(g, dx + 4, Y + H - 24, 94, cur.get("cost").getAsInt(), cur.get("canBuy").getAsBoolean(), "Unlock", cur.get("unlock").getAsString());
        } else if (show != null) {
            int pi = 0;
            for (int c = 0; c < paths.size(); c++) for (JsonElement n : paths.get(c).getAsJsonObject().getAsJsonArray("nodes")) if (n.getAsJsonObject() == show) pi = c;
            int state = show.get("state").getAsInt();
            RuneIcon.draw(g, show.get("id").getAsString(), PATH_RGB[pi % 3], dx + 33, dy + 5, 36, now, state == 2 ? 1 : state == 1 ? .8f : .3f);
            float ty = wrapC(g, show.get("name").getAsString(), dx + 51, dy + 45, HOT, 98) + 3;
            wrapC(g, show.get("desc").getAsString(), dx + 51, ty, ASH, 98);
            float by = Y + H - 24;
            if (state == 2) textC(g, "Owned", dx + 51, by + 3, GOOD, 1);
            else {
                if (!show.get("why").getAsString().isEmpty()) wrapC(g, show.get("why").getAsString(), dx + 51, by - 22, BAD, 98);
                buyButton(g, dx + 4, by, 94, show.get("cost").getAsInt(), state == 1 && !v.get("late").getAsBoolean(), "Learn", show.get("id").getAsString());
            }
        } else {
            draw(g, cur.get("icon").getAsString(), dx + 33, dy + 5, 36);
            float ty = wrapC(g, cur.get("name").getAsString(), dx + 51, dy + 45, HOT, 98) + 3;
            ty = wrapC(g, cur.get("desc").getAsString(), dx + 51, ty, ASH, 98) + 3;
            StringBuilder vs = new StringBuilder();
            for (JsonElement e : cur.getAsJsonArray("variants")) vs.append(vs.length() == 0 ? "" : ", ").append(e.getAsString());
            ty = wrapC(g, "Variants: " + vs, dx + 51, ty, DIM, 98) + 3;
            wrapC(g, "Pick a talent to read it. Each rank is one point; a whole path costs ten.", dx + 51, ty, FAINT, 98);
        }
    }

    /** Wrapped, centred text in a box {@code w} wide about {@code cx}; answers the y below it. */
    private float wrapC(GuiGraphics g, String s, float cx, float y, int rgb, int w) {
        for (FormattedCharSequence l : font.split(Component.literal(s), w)) {
            g.drawString(font, l, Math.round(cx - font.width(l) / 2f), Math.round(y), 0xFF000000 | rgb, true);
            y += 10;
        }
        return y;
    }

    // ---- Goals, Found, Runs ----

    private int goalRows() {
        return (int) ((H - 43) / GOAL_ROW);
    }

    private void goals(GuiGraphics g, float top) {
        JsonArray dd = v.getAsJsonArray("deeds");
        int done = 0;
        for (JsonElement e : dd) if (e.getAsJsonObject().get("done").getAsBoolean()) done++;
        textR(g, done + "/" + dd.size(), X + W - 40, Y + 6, STEEL, 1);
        for (int i = scroll, r = 0; i < dd.size() && r < goalRows(); i++, r++) {
            JsonObject o = dd.get(i).getAsJsonObject();
            float y = top + r * GOAL_ROW;
            boolean is = o.get("done").getAsBoolean(), hov = over(X + 6, y, X + W - 6, y + 23);
            int have = o.get("have").getAsInt(), at = o.get("at").getAsInt();
            fill(g, X + 6, y, X + W - 6, y + 23, is ? 0x1E3320 : hov ? PLATE_HI : PLATE, 1);
            draw(g, o.get("icon").getAsString(), X + 9, y + 3, 16);
            text(g, cut(o.get("name").getAsString(), (int) W - 100), X + 30, y + 3, is ? GOOD : HOT, 1);
            fill(g, X + 30, y + 15, X + W - 54, y + 19, PLATE_HI, 1);
            float frac = Mth.clamp(have / (float) Math.max(1, at), 0, 1);
            fill(g, X + 30, y + 15, X + 30 + (W - 84) * frac, y + 19, is ? GOOD : EMBER, 1);
            if (!is && frac > 0) fill(g, X + 30 + (W - 84) * frac - 2, y + 15, X + 30 + (W - 84) * frac, y + 19, HOT, .6f + .4f * Mth.sin(now / 200f));
            if (is) textR(g, "Done", X + W - 10, y + 7, GOOD, 1);
            else if (o.get("pays").getAsInt() > 0) amount(g, new net.minecraft.world.item.ItemStack(DelveItems.point()), String.valueOf(o.get("pays").getAsInt()), X + W - 10, y + 7, POINTS);
        }
    }

    private void found(GuiGraphics g, float top) {
        JsonArray cx = v.getAsJsonArray("codex");
        int have = 0;
        for (JsonElement e : cx) if (!e.getAsJsonObject().get("name").getAsString().equals("???")) have++;
        textR(g, have + "/" + cx.size(), X + W - 40, Y + 6, STEEL, 1);
        int rows = (int) ((H - 43) / 22), first = scroll * CODEX_COLS;
        for (int i = first; i < Math.min(cx.size(), first + CODEX_COLS * rows); i++) {
            JsonObject o = cx.get(i).getAsJsonObject();
            float x = X + 6 + ((i - first) % CODEX_COLS) * 22, y = top + ((i - first) / CODEX_COLS) * 22;
            boolean seen = !o.get("name").getAsString().equals("???"), hov = over(x, y, x + 20, y + 20);
            fill(g, x, y, x + 20, y + 20, hov ? PLATE_HI : PLATE, 1);
            frame(g, x, y, 20, 20, 1, seen ? rarity(o.get("rarity").getAsString()) : SEAM, seen ? .8f : 1);
            if (seen) draw(g, o.get("icon").getAsString(), x + 2 - (hov ? 1 : 0), y + 2 - (hov ? 1 : 0), hov ? 18 : 16);
            else textC(g, "?", x + 10, y + 6, FAINT, 1);
            if (hov) {
                tip = seen ? o.get("name").getAsString() + "\n" + o.get("desc").getAsString() : "Not found yet";
                hoverKey = "cx" + i;
            }
        }
    }

    private void runs(GuiGraphics g, float top) {
        JsonArray h = v.getAsJsonArray("history");
        if (h.isEmpty()) textC(g, "No runs yet", X + W / 2, top + 60, DIM, 1);
        for (int r = 0; r < Math.min(11, h.size()); r++) {
            String[] f = h.get(r).getAsString().split("\\|");
            if (f.length < 7) continue;
            float y = top + r * 15;
            fill(g, X + 6, y, X + W - 6, y + 13, over(X + 6, y, X + W - 6, y + 13) ? PLATE_HI : PLATE, 1);
            boolean won = f[3].equals("WON"), woke = f[3].equals("WOKE");
            text(g, won ? "Cleared" : woke ? "Left" : "Died", X + 9, y + 3, won ? GOOD : woke ? SPARK : BAD, 1);
            text(g, cut(f[0].replace("The ", ""), 120), X + 56, y + 3, ASH, 1);
            text(g, cut(f[1], 70), X + 190, y + 3, DIM, 1);
            text(g, "D" + f[2], X + 270, y + 3, STEEL, 1);
            amount(g, new net.minecraft.world.item.ItemStack(DelveItems.point()), "+" + f[6], X + W - 9, y + 3, POINTS);
        }
    }

    private boolean over(float x0, float y0, float x1, float y1) {
        return mx >= x0 && mx < x1 && my >= y0 && my < y1;
    }

    private void click(float x0, float y0, float x1, float y1, Runnable r) {
        boxes.add(new float[]{x0, y0, x1, y1});
        clicks.add(r);
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        float cx = (float) x / k, cy = (float) y / k;
        for (int i = boxes.size() - 1; i >= 0; i--) {
            float[] b = boxes.get(i);
            if (cx >= b[0] && cx < b[2] && cy >= b[1] && cy < b[3]) {
                clicks.get(i).run();
                return true;
            }
        }
        return super.mouseClicked(x, y, button);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (minecraft != null && minecraft.options.keyInventory.matches(key, scan)) {
            onClose();
            return true;
        }
        int step = key == 262 || key == 69 ? 1 : key == 263 || key == 81 ? -1 : 0;                       // right/E and left/Q change tab
        if (step != 0) {
            tab = (tab + step + TABS.length) % TABS.length;
            tabAt = Util.getMillis();
            scroll = 0;
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double delta) {
        int rows = 0;
        if (tab == 2) {
            Set<String> paths = new java.util.LinkedHashSet<>();
            for (JsonElement e : v.getAsJsonArray("unlocks")) if (oneTime(e.getAsJsonObject())) paths.add(e.getAsJsonObject().get("path").getAsString());
            rows = paths.size() - rowsFit();
        } else if (tab == 3) rows = v.getAsJsonArray("deeds").size() - goalRows();
        else if (tab == 4) rows = (v.getAsJsonArray("codex").size() + CODEX_COLS - 1) / CODEX_COLS - (int) ((H - 43) / 22);
        scroll = Math.max(0, Math.min(Math.max(0, rows), scroll - (int) Math.signum(delta)));
        return true;
    }
}
