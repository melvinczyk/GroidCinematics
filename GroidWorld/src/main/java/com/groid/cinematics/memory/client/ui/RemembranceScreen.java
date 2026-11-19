package com.groid.cinematics.memory.client.ui;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.groid.cinematics.core.net.CineNetwork;
import com.groid.cinematics.memory.delve.DelveItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.groid.cinematics.board.client.ForgeFx.*;
import static com.groid.cinematics.memory.client.ui.DelveUi.*;

/**
 * What stays between runs (docs/delve/UPGRADES.md): Upgrades (the Hall's lines of ranked bonuses and the one-time unlocks, a row per line), Classes (each class's rank, points and its three talent
 * paths, with the class's unlock), Goals, Found (every boon and reaction, unfound ones dark) and Runs. The server sends the whole view as JSON and checks every purchase.
 * Everything is laid out inside one panel that is scaled down to fit a small window; nothing is drawn outside it.
 */
public class RemembranceScreen extends Screen {
    private static final float W = 380, H = 222;
    private static final String[] TABS = {"Upgrades", "Classes", "Goals", "Found", "Runs"};
    private static final String[] TAB_ICONS = {"point", "iron_ring", "golden_key2", "paper", "stick3"};
    private static final int ROW = 24, GOAL_ROW = 25, CODEX_COLS = 16;
    private static int tab;
    private static String selected = "", selectedClass = "", selectedTalent = "";

    private final JsonObject v;
    private float k = 1, X, Y, mx = -1, my = -1;
    private int scroll;
    private String tip;
    private final List<Runnable> clicks = new ArrayList<>();
    private final List<float[]> boxes = new ArrayList<>();

    private RemembranceScreen(JsonObject v) {
        super(Component.literal("Upgrades"));
        this.v = v;
        if (selectedClass.isEmpty() || find(selectedClass) == null) selectedClass = v.get("cls").getAsString();
    }

    /** Dev: which tab shows. */
    public static void devTab(int t) {
        tab = t;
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
        mx = mouseX / k;
        my = mouseY / k;
        tip = null;
        clicks.clear();
        boxes.clear();
        g.pose().pushPose();
        g.pose().scale(k, k, 1);
        panel(g, Math.round(width / k), Math.round(height / k), X, Y, W, H, EDGE);
        text(g, TABS[tab].toUpperCase(java.util.Locale.ROOT), X + 6, Y + 6, HOT, 1);
        amount(g, new net.minecraft.world.item.ItemStack(DelveItems.point()), String.valueOf(v.get("echoes").getAsInt()), X + W - 6, Y + 6, POINTS);
        float tx = X + 6;
        for (int i = 0; i < TABS.length; i++) {
            float w = font.width(TABS[i]) + 18;
            boolean on = tab == i, hov = over(tx, Y + 18, tx + w, Y + 32);
            fill(g, tx, Y + 18, tx + w, Y + 32, on || hov ? PLATE_HI : PLATE, 1);
            draw(g, TAB_ICONS[i], tx + 2, Y + 20, 10);
            text(g, TABS[i], tx + 14, Y + 21, on ? HOT : DIM, 1);
            int t = i;
            click(tx, Y + 18, tx + w, Y + 32, () -> {
                tab = t;
                scroll = 0;
            });
            tx += w + 2;
        }
        float top = Y + 37;
        switch (tab) {
            case 0 -> upgrades(g, top);
            case 1 -> classes(g, top);
            case 2 -> goals(g, top);
            case 3 -> found(g, top);
            default -> runs(g, top);
        }
        if (tip != null) {
            List<FormattedCharSequence> lines = font.split(Component.literal(tip), 150);
            float px = Math.min(mx + 8, width / k - 160), py = Math.min(my + 8, height / k - 8 - lines.size() * 10);
            g.pose().pushPose();
            g.pose().translate(0, 0, 400);
            fill(g, px - 3, py - 3, px + 154, py + lines.size() * 10 + 2, PLATE, .98f);
            for (int i = 0; i < lines.size(); i++) g.drawString(font, lines.get(i), (int) px, (int) py + i * 10, 0xFF000000 | ASH, false);
            g.pose().popPose();
        }
        g.pose().popPose();
    }

    // ---- Upgrades ----

    private static boolean notClass(JsonObject o) {
        return !o.get("path").getAsString().equals("Class");                          // classes are bought on the Classes tab
    }

    private void upgrades(GuiGraphics g, float top) {
        Map<String, List<JsonObject>> paths = new LinkedHashMap<>();
        JsonObject first = null, chosen = null;
        for (JsonElement e : v.getAsJsonArray("unlocks")) {
            JsonObject o = e.getAsJsonObject();
            if (!notClass(o)) continue;
            paths.computeIfAbsent(o.get("path").getAsString(), x -> new ArrayList<>()).add(o);
            if (first == null) first = o;
            if (o.get("id").getAsString().equals(selected)) chosen = o;
        }
        int rows = rowsFit();
        scroll = Math.max(0, Math.min(scroll, Math.max(0, paths.size() - rows)));
        float listR = X + W - 114;
        float y = top;
        int idx = 0;
        JsonObject hovered = null;
        for (Map.Entry<String, List<JsonObject>> p : paths.entrySet()) {
            if (idx++ < scroll) continue;
            if (y + ROW > Y + H - 6) break;
            text(g, cut(p.getKey(), 46), X + 6, y + 7, ASH, 1);
            Map<String, Float> at = new LinkedHashMap<>();
            float x = X + 56;
            for (JsonObject o : p.getValue()) {                                       // the links first, so the icons sit on top of them
                at.put(o.get("id").getAsString(), x);
                x += 24;
            }
            float lx = X + 56;
            for (JsonObject o : p.getValue()) {
                String need = o.has("needsId") ? o.get("needsId").getAsString() : "";
                Float nx = at.get(need);
                if (nx != null) fill(g, nx + 20, y + 9, lx, y + 11, o.get("state").getAsInt() > 0 ? EDGE : SEAM, 1);
                lx += 24;
            }
            for (JsonObject o : p.getValue()) {
                float nx = at.get(o.get("id").getAsString());
                int state = o.get("state").getAsInt();
                boolean hov = over(nx, y, nx + 20, y + 20), sel = o == chosen;
                fill(g, nx, y, nx + 20, y + 20, state == 2 ? 0x1E3320 : state == 1 ? PLATE_HI : PLATE, 1);
                frame(g, nx, y, 20, 20, 1, sel || hov ? GOLD : state == 2 ? GOOD : state == 1 ? EDGE : SEAM, 1);
                draw(g, o.get("icon").getAsString(), nx + 2, y + 2, 16);
                if (state == 0) fill(g, nx + 1, y + 1, nx + 19, y + 19, 0x000000, .6f);
                if (hov) hovered = o;
                String id = o.get("id").getAsString();
                click(nx, y, nx + 20, y + 20, () -> selected = id);
            }
            y += ROW;
        }
        if (paths.size() > rows) {                                                      // a scroll bar, so a long list is never cut off without a sign
            float bh = rows * ROW, th = Math.max(10, bh * rows / paths.size());
            float bt = top + (bh - th) * scroll / Math.max(1, paths.size() - rows);
            fill(g, listR - 3, top, listR, top + bh, PLATE, 1);
            fill(g, listR - 3, bt, listR, bt + th, EDGE, 1);
        }
        if (hovered != null) chosen = hovered;
        if (chosen == null) chosen = first;
        if (chosen == null) return;
        float dx = X + W - 108;
        fill(g, dx, top, X + W - 6, Y + H - 6, PLATE, 1);
        draw(g, chosen.get("icon").getAsString(), dx + 41, top + 4, 24);
        float ty = top + 31;
        for (FormattedCharSequence l : font.split(Component.literal(chosen.get("name").getAsString()), 98)) {
            g.drawString(font, l, Math.round(dx + 51 - font.width(l) / 2f), Math.round(ty), 0xFF000000 | HOT, true);
            ty += 10;
        }
        ty += 3;
        for (FormattedCharSequence l : font.split(Component.literal(chosen.get("desc").getAsString()), 98)) {
            g.drawString(font, l, Math.round(dx + 51 - font.width(l) / 2f), Math.round(ty), 0xFF000000 | ASH, true);
            ty += 10;
        }
        int state = chosen.get("state").getAsInt();
        String needs = chosen.get("needs").getAsString();
        float by = Y + H - 24;
        if (state == 2) textC(g, "Owned", dx + 51, by + 3, GOOD, 1);
        else if (state == 0 && !needs.isEmpty()) textC(g, cut("Needs " + needs, 98), dx + 51, by - 10, BAD, 1);
        if (state != 2) buyButton(g, dx + 4, by, 94, chosen.get("cost").getAsInt(), state == 1, "Buy", chosen.get("id").getAsString());
    }

    private int rowsFit() {
        return (int) ((H - 43) / ROW);
    }

    /** The purchase button shared by the tabs: the price with the Echo icon, and the word. A click sends {@code id}; the server answers with a fresh view. */
    private void buyButton(GuiGraphics g, float x, float y, float w, int cost, boolean can, String word, String id) {
        boolean hov = can && over(x, y, x + w, y + 14);
        fill(g, x, y, x + w, y + 14, hov ? EDGE : PLATE_HI, 1);
        frame(g, x, y, w, 14, 1, can ? GOLD : SEAM, 1);
        item(g, new net.minecraft.world.item.ItemStack(DelveItems.point()), x + 8, y + 2, 10);
        text(g, String.valueOf(cost), x + 21, y + 3, can ? POINTS : FAINT, 1);
        textR(g, word, x + w - 8, y + 3, can ? HOT : FAINT, 1);
        if (can) click(x, y, x + w, y + 14, () -> send(id));
    }

    private void send(String id) {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.AMETHYST_BLOCK_CHIME, 1f));
        CineNetwork.CHANNEL.sendToServer(new CineNetwork.RemembranceBuy(id));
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
        for (int i = 0; i < all.size(); i++) {                                        // the class list
            JsonObject c = all.get(i).getAsJsonObject();
            float y = top + i * rowH;
            boolean open = c.get("open").getAsBoolean(), sel = c == cur, hov = over(lx, y, lx + lw, y + rowH - 1);
            fill(g, lx, y, lx + lw, y + rowH - 1, sel ? PLATE_HI : hov ? PLATE_HI : PLATE, 1);
            frame(g, lx, y, lw, rowH - 1, 1, sel ? GOLD : SEAM, 1);
            draw(g, c.get("icon").getAsString(), lx + 2, y + 1, 14);
            text(g, cut(c.get("name").getAsString(), 64), lx + 19, y + 4, open ? (sel ? HOT : ASH) : FAINT, 1);
            if (open) textR(g, String.valueOf(c.get("rank").getAsInt()), lx + lw - 3, y + 4, c.get("points").getAsInt() > 0 ? GOOD : DIM, 1);
            else text(g, "x", lx + lw - 10, y + 4, FAINT, 1);
            String id = c.get("id").getAsString();
            click(lx, y, lx + lw, y + rowH - 1, () -> {
                selectedClass = id;
                selectedTalent = "";
            });
        }
        // the middle: rank, XP bar and the three paths
        float mxL = X + 106, mxR = X + W - 114;
        boolean open = cur.get("open").getAsBoolean();
        text(g, cur.get("name").getAsString() + (open ? "  Rank " + cur.get("rank").getAsInt() : "  (locked)"), mxL, top, HOT, 1);
        if (open) {
            int rank = cur.get("rank").getAsInt(), from = cur.get("from").getAsInt(), to = cur.get("to").getAsInt(), xp = cur.get("xp").getAsInt();
            float bw = mxR - mxL;
            fill(g, mxL, top + 11, mxL + bw, top + 15, PLATE_HI, 1);
            if (to > 0) fill(g, mxL, top + 11, mxL + bw * Math.min(1f, (xp - from) / (float) Math.max(1, to - from)), top + 15, EMBER, 1);
            else fill(g, mxL, top + 11, mxL + bw, top + 15, GOOD, 1);
            String pts = cur.get("points").getAsInt() + " points";
            textR(g, pts, mxR, top, cur.get("points").getAsInt() > 0 ? GOOD : DIM, 1);
            if (to > 0 && over(mxL, top + 9, mxR, top + 17)) tip = xp + " of " + to + " XP to rank " + (rank + 1) + ". Every run as " + cur.get("name").getAsString() + " or its variants earns XP, won or lost.";
        }
        JsonArray paths = cur.getAsJsonArray("paths");
        float colW = (mxR - mxL) / 3f, ny = top + 36;
        JsonObject hovered = null, chosen = null;
        for (int c = 0; c < paths.size(); c++) {
            JsonObject po = paths.get(c).getAsJsonObject();
            float cx = mxL + c * colW + colW / 2f;
            textC(g, cut(po.get("name").getAsString(), (int) colW - 2), cx, top + 21, ASH, 1);
            JsonArray ns = po.getAsJsonArray("nodes");
            for (int t = 0; t < ns.size(); t++) {                                      // links down the chain, then the nodes
                if (t > 0) fill(g, cx - 1, ny + (t - 1) * 36 + 22, cx + 1, ny + t * 36, ns.get(t).getAsJsonObject().get("state").getAsInt() > 0 ? EDGE : SEAM, 1);
            }
            for (int t = 0; t < ns.size(); t++) {
                JsonObject n = ns.get(t).getAsJsonObject();
                int state = n.get("state").getAsInt();
                float ty = ny + t * 36, nx = cx - 11;
                boolean hov = over(nx, ty, nx + 22, ty + 22), sel = n.get("id").getAsString().equals(selectedTalent);
                fill(g, nx, ty, nx + 22, ty + 22, state == 2 ? 0x1E3320 : state == 1 ? PLATE_HI : PLATE, 1);
                frame(g, nx, ty, 22, 22, 1, sel || hov ? GOLD : state == 2 ? GOOD : state == 1 ? EDGE : SEAM, 1);
                draw(g, n.get("icon").getAsString(), nx + 3, ty + 3, 16);
                if (state == 0) fill(g, nx + 1, ty + 1, nx + 21, ty + 21, 0x000000, .55f);
                if (state != 2) textR(g, String.valueOf(n.get("cost").getAsInt()), nx + 21, ty + 13, state == 1 ? POINTS : FAINT, 1);
                if (hov) hovered = n;
                if (sel) chosen = n;
                String id = n.get("id").getAsString();
                click(nx, ty, nx + 22, ty + 22, () -> selectedTalent = id);
            }
        }
        if (open && cur.get("spent").getAsInt() > 0 && !v.get("late").getAsBoolean()) {   // a respec gives every point back, free, at the door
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
        // the right: the talent under the mouse, or the class
        float dx = X + W - 108, dy = top;
        fill(g, dx, dy, X + W - 6, Y + H - 6, PLATE, 1);
        JsonObject show = hovered != null ? hovered : chosen;
        if (!open) {                                                                   // a locked class: what it is and what it costs
            draw(g, cur.get("icon").getAsString(), dx + 41, dy + 4, 24);
            float ty = wrapC(g, cur.get("name").getAsString(), dx + 51, dy + 31, HOT, 98) + 3;
            ty = wrapC(g, cur.get("desc").getAsString(), dx + 51, ty, ASH, 98) + 3;
            wrapC(g, "Leans " + cur.get("lean").getAsString() + ". Talents unlock with the class.", dx + 51, ty, DIM, 98);
            if (cur.has("unlock")) buyButton(g, dx + 4, Y + H - 24, 94, cur.get("cost").getAsInt(), cur.get("canBuy").getAsBoolean(), "Unlock", cur.get("unlock").getAsString());
        } else if (show != null) {
            draw(g, show.get("icon").getAsString(), dx + 41, dy + 4, 24);
            float ty = wrapC(g, show.get("name").getAsString(), dx + 51, dy + 31, HOT, 98) + 3;
            wrapC(g, show.get("desc").getAsString(), dx + 51, ty, ASH, 98);
            int state = show.get("state").getAsInt();
            float by = Y + H - 24;
            if (state == 2) textC(g, "Owned", dx + 51, by + 3, GOOD, 1);
            else {
                if (!show.get("why").getAsString().isEmpty()) wrapC(g, show.get("why").getAsString(), dx + 51, by - 22, BAD, 98);
                buyButton(g, dx + 4, by, 94, show.get("cost").getAsInt(), state == 1 && !v.get("late").getAsBoolean(), "Learn", show.get("id").getAsString());
            }
        } else {
            draw(g, cur.get("icon").getAsString(), dx + 41, dy + 4, 24);
            float ty = wrapC(g, cur.get("name").getAsString(), dx + 51, dy + 31, HOT, 98) + 3;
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
            boolean is = o.get("done").getAsBoolean();
            int have = o.get("have").getAsInt(), at = o.get("at").getAsInt();
            fill(g, X + 6, y, X + W - 6, y + 23, is ? 0x1E3320 : PLATE, 1);
            draw(g, o.get("icon").getAsString(), X + 9, y + 3, 16);
            text(g, cut(o.get("name").getAsString(), (int) W - 100), X + 30, y + 3, is ? GOOD : HOT, 1);
            fill(g, X + 30, y + 15, X + W - 54, y + 19, PLATE_HI, 1);
            fill(g, X + 30, y + 15, X + 30 + (W - 84) * have / Math.max(1, at), y + 19, is ? GOOD : EMBER, 1);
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
            if (seen) draw(g, o.get("icon").getAsString(), x + 2, y + 2, 16);
            else textC(g, "?", x + 10, y + 6, FAINT, 1);
            if (hov) tip = seen ? o.get("name").getAsString() + "\n" + o.get("desc").getAsString() : "Not found yet";
        }
    }

    private void runs(GuiGraphics g, float top) {
        JsonArray h = v.getAsJsonArray("history");
        if (h.isEmpty()) textC(g, "No runs yet", X + W / 2, top + 60, DIM, 1);
        for (int r = 0; r < Math.min(11, h.size()); r++) {
            String[] f = h.get(r).getAsString().split("\\|");
            if (f.length < 7) continue;
            float y = top + r * 15;
            fill(g, X + 6, y, X + W - 6, y + 13, PLATE, 1);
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
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double delta) {
        int rows = 0;
        if (tab == 0) {
            java.util.Set<String> paths = new java.util.LinkedHashSet<>();
            for (JsonElement e : v.getAsJsonArray("unlocks")) if (notClass(e.getAsJsonObject())) paths.add(e.getAsJsonObject().get("path").getAsString());
            rows = paths.size() - rowsFit();
        } else if (tab == 2) rows = v.getAsJsonArray("deeds").size() - goalRows();
        else if (tab == 3) rows = (v.getAsJsonArray("codex").size() + CODEX_COLS - 1) / CODEX_COLS - (int) ((H - 43) / 22);
        scroll = Math.max(0, Math.min(Math.max(0, rows), scroll - (int) Math.signum(delta)));
        return true;
    }
}
