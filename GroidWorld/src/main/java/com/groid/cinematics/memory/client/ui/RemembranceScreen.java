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
 * What stays between runs: Unlocks (a tree of icons, the one under the mouse explained on the right), Goals (an icon, the goal, a bar), Found (every boon and reaction, unfound ones dark) and Runs. The
 * server sends the whole view as JSON and checks every purchase.
 */
public class RemembranceScreen extends Screen {
    private static final float W = 300, H = 196;
    private static final String[] TABS = {"Unlocks", "Goals", "Found", "Runs"};
    private static final String[] TAB_ICONS = {"point", "golden_key2", "paper", "stick3"};
    private static int tab;
    private static String selected = "";

    private final JsonObject v;
    private float k = 1, X, Y, mx = -1, my = -1;
    private int scroll;
    private String tip;
    private final List<Runnable> clicks = new ArrayList<>();
    private final List<float[]> boxes = new ArrayList<>();

    private RemembranceScreen(JsonObject v) {
        super(Component.literal("Unlocks"));
        this.v = v;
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
            case 0 -> unlocks(g, top);
            case 1 -> goals(g, top);
            case 2 -> found(g, top);
            default -> runs(g, top);
        }
        float cx = PX + PW / 2f, cy = PY + PH - 18;
        boolean closeHov = over(cx - 36, cy, cx + 36, cy + 14);
        fill(g, cx - 36, cy, cx + 36, cy + 14, closeHov ? PLATE_HI : PLATE, 1);
        textC(g, "Close", cx, cy + 3, closeHov ? HOT : ASH, 1);
        click(cx - 36, cy, cx + 36, cy + 14, this::onClose);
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

    private void unlocks(GuiGraphics g, float top) {
        Map<String, List<JsonObject>> paths = new LinkedHashMap<>();
        JsonObject first = null, chosen = null;
        for (JsonElement e : v.getAsJsonArray("unlocks")) {
            JsonObject o = e.getAsJsonObject();
            paths.computeIfAbsent(o.get("path").getAsString(), x -> new ArrayList<>()).add(o);
            if (first == null) first = o;
            if (o.get("id").getAsString().equals(selected)) chosen = o;
        }
        float y = top;
        for (Map.Entry<String, List<JsonObject>> p : paths.entrySet()) {
            text(g, p.getKey(), X + 6, y + 5, ASH, 1);
            float x = X + 48;
            for (JsonObject o : p.getValue()) {
                int state = o.get("state").getAsInt();
                boolean hov = over(x, y, x + 20, y + 20), sel = o == chosen;
                fill(g, x, y, x + 20, y + 20, state == 2 ? 0x1E3320 : state == 1 ? PLATE_HI : PLATE, 1);
                frame(g, x, y, 20, 20, 1, sel || hov ? GOLD : state == 2 ? GOOD : state == 1 ? EDGE : SEAM, 1);
                draw(g, o.get("icon").getAsString(), x + 2, y + 2, 16);
                if (state == 0) fill(g, x + 1, y + 1, x + 19, y + 19, 0x000000, .6f);
                if (hov) chosen = o;
                String id = o.get("id").getAsString();
                click(x, y, x + 20, y + 20, () -> selected = id);
                x += 22;
            }
            y += 22;
        }
        if (chosen == null) chosen = first;
        if (chosen == null) return;
        float dx = X + W - 94;
        fill(g, dx, top, X + W - 6, Y + H - 6, PLATE, 1);
        draw(g, chosen.get("icon").getAsString(), dx + 32, top + 4, 24);
        float ty = top + 31;
        for (FormattedCharSequence l : font.split(Component.literal(chosen.get("name").getAsString()), 84)) {
            g.drawString(font, l, Math.round(dx + 44 - font.width(l) / 2f), Math.round(ty), 0xFF000000 | HOT, true);
            ty += 10;
        }
        ty += 3;
        for (FormattedCharSequence l : font.split(Component.literal(chosen.get("desc").getAsString()), 84)) {
            g.drawString(font, l, Math.round(dx + 44 - font.width(l) / 2f), Math.round(ty), 0xFF000000 | ASH, true);
            ty += 10;
        }
        int state = chosen.get("state").getAsInt();
        String needs = chosen.get("needs").getAsString();
        float by = Y + H - 24;
        if (state == 2) textC(g, "Owned", dx + 44, by + 3, GOOD, 1);
        else if (state == 0 && !needs.isEmpty()) textC(g, cut("Needs " + needs, 84), dx + 44, by - 8, BAD, 1);
        if (state != 2) {
            boolean can = state == 1, hov = can && over(dx + 4, by, dx + 84, by + 14);
            fill(g, dx + 4, by, dx + 84, by + 14, hov ? EDGE : PLATE_HI, 1);
            frame(g, dx + 4, by, 80, 14, 1, can ? GOLD : SEAM, 1);
            item(g, new net.minecraft.world.item.ItemStack(DelveItems.point()), dx + 12, by + 2, 10);
            text(g, String.valueOf(chosen.get("cost").getAsInt()), dx + 25, by + 3, can ? POINTS : FAINT, 1);
            text(g, "Buy", dx + 58, by + 3, can ? HOT : FAINT, 1);
            if (can) {
                String id = chosen.get("id").getAsString();
                click(dx + 4, by, dx + 84, by + 14, () -> {
                    selected = id;
                    Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.AMETHYST_BLOCK_CHIME, 1f));
                    CineNetwork.CHANNEL.sendToServer(new CineNetwork.RemembranceBuy(id));
                });
            }
        }
    }

    private void goals(GuiGraphics g, float top) {
        JsonArray dd = v.getAsJsonArray("deeds");
        int done = 0;
        for (JsonElement e : dd) if (e.getAsJsonObject().get("done").getAsBoolean()) done++;
        textR(g, done + "/" + dd.size(), X + W - 40, Y + 6, STEEL, 1);
        for (int i = scroll, r = 0; i < dd.size() && r < 6; i++, r++) {
            JsonObject o = dd.get(i).getAsJsonObject();
            float y = top + r * 25;
            boolean is = o.get("done").getAsBoolean();
            int have = o.get("have").getAsInt(), at = o.get("at").getAsInt();
            fill(g, X + 6, y, X + W - 6, y + 23, is ? 0x1E3320 : PLATE, 1);
            draw(g, o.get("icon").getAsString(), X + 9, y + 3, 16);
            text(g, cut(o.get("name").getAsString(), (int) W - 90), X + 30, y + 3, is ? GOOD : HOT, 1);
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
        int cols = 13, rows = 7, first = scroll * cols;
        for (int i = first; i < Math.min(cx.size(), first + cols * rows); i++) {
            JsonObject o = cx.get(i).getAsJsonObject();
            float x = X + 6 + ((i - first) % cols) * 22, y = top + ((i - first) / cols) * 22;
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
        for (int r = 0; r < Math.min(10, h.size()); r++) {
            String[] f = h.get(r).getAsString().split("\\|");
            if (f.length < 7) continue;
            float y = top + r * 15;
            fill(g, X + 6, y, X + W - 6, y + 13, PLATE, 1);
            boolean won = f[3].equals("WON"), woke = f[3].equals("WOKE");
            text(g, won ? "Cleared" : woke ? "Left" : "Died", X + 9, y + 3, won ? GOOD : woke ? SPARK : BAD, 1);
            text(g, cut(f[0].replace("The ", ""), 110), X + 54, y + 3, ASH, 1);
            text(g, cut(f[1], 56), X + 168, y + 3, DIM, 1);
            text(g, "D" + f[2], X + 226, y + 3, STEEL, 1);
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
        int rows = tab == 1 ? v.getAsJsonArray("deeds").size() - 6 : tab == 2 ? v.getAsJsonArray("codex").size() / 13 - 6 : 0;
        scroll = Math.max(0, Math.min(Math.max(0, rows), scroll - (int) Math.signum(delta)));
        return true;
    }
}
