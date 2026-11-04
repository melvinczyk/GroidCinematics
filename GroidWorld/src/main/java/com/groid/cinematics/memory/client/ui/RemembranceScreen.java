package com.groid.cinematics.memory.client.ui;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.groid.cinematics.core.net.CineNetwork;
import net.minecraft.Util;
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

/**
 * The Remembrance screen (docs/delve/ROGUELIKE.md §10), opened from the pedestal in a delve's entrance: the unlock tree by path (click to
 * buy), the codex of boons found (unfound ones as ???), and the last runs. Drawn on the leaderboard's 480x270 canvas with its ForgeFx look;
 * the server sends the whole view as JSON and checks every purchase.
 */
public class RemembranceScreen extends Screen {
    private static final int GW = 480, GH = 270, PX = 16, PY = 12, PW = 448, PH = 246;
    private static final String[] TABS = {"Unlocks", "Deeds", "Codex", "Past runs"};
    private static int tab;

    private final JsonObject v;
    private float k = 1, ox, oy, mx = -1, my = -1;
    private int scroll;
    private String tip;
    private final List<Runnable> clicks = new ArrayList<>();
    private final List<float[]> boxes = new ArrayList<>();

    private RemembranceScreen(JsonObject v) {
        super(Component.literal("Remembrance"));
        this.v = v;
    }

    public static void open(String json) {
        JsonObject v = JsonParser.parseString(json).getAsJsonObject();
        Minecraft.getInstance().setScreen(new RemembranceScreen(v));
    }

    @Override
    protected void init() {
        k = Math.min(1, Math.min(width / (float) GW, height / (float) GH));
        ox = (width - GW * k) / 2;
        oy = (height - GH * k) / 2;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        long now = Util.getMillis();
        mx = (mouseX - ox) / k;
        my = (mouseY - oy) / k;
        tip = null;
        clicks.clear();
        boxes.clear();
        g.fill(0, 0, width, height, 0xE0080503);
        g.pose().pushPose();
        g.pose().translate(ox, oy, 0);
        g.pose().scale(k, k, 1);
        fill(g, PX, PY, PX + PW, PY + PH, SOOT, .96f);
        bezel(g, PX - 4, PY - 4, PW + 8, PH + 8, 4, now, 1);
        text(g, "REMEMBRANCE", PX + 10, PY + 8, EMBER, 1);
        String head = v.get("echoes").getAsInt() + " Echoes   Pact " + v.get("pact").getAsInt() + " open   " + v.get("wins").getAsInt() + " of " + v.get("runs").getAsInt() + " delves cleared";
        text(g, head, PX + PW - 10 - font.width(head), PY + 8, STEEL, 1);
        for (int i = 0; i < TABS.length; i++) {
            float x = PX + 10 + i * 78, y = PY + 22;
            boolean on = tab == i, hov = over(x, y, x + 72, y + 14);
            fill(g, x, y, x + 72, y + 14, on ? PLATE_HI : PLATE, 1);
            textC(g, TABS[i], x + 36, y + 3, on ? HOT : hov ? ASH : DIM, 1);
            int t = i;
            click(x, y, x + 72, y + 14, () -> {
                tab = t;
                scroll = 0;
            });
        }
        float top = PY + 42;
        switch (tab) {
            case 0 -> unlocks(g, top);
            case 1 -> deeds(g, top);
            case 2 -> codex(g, top);
            default -> history(g, top);
        }
        if (tip != null) {
            List<FormattedCharSequence> lines = font.split(Component.literal(tip), 180);
            float tx = Math.min(mx + 8, GW - 190), ty = Math.min(my + 8, GH - 12 - lines.size() * 10);
            fill(g, tx - 3, ty - 3, tx + 186, ty + lines.size() * 10 + 2, PLATE, .97f);
            for (int i = 0; i < lines.size(); i++) g.drawString(font, lines.get(i), (int) tx, (int) ty + i * 10, ASH | 0xFF000000, false);
        }
        g.pose().popPose();
    }

    private void unlocks(GuiGraphics g, float top) {
        Map<String, List<JsonObject>> paths = new LinkedHashMap<>();
        for (JsonElement e : v.getAsJsonArray("unlocks")) {
            JsonObject o = e.getAsJsonObject();
            paths.computeIfAbsent(o.get("path").getAsString(), x -> new ArrayList<>()).add(o);
        }
        int n = Math.max(1, paths.size());
        float cw = (PW - 20f) / n;
        int c = 0;
        for (Map.Entry<String, List<JsonObject>> p : paths.entrySet()) {
            float x = PX + 10 + c * cw;
            textC(g, p.getKey(), x + cw / 2, top, EMBER, 1);
            float y = top + 14;
            for (JsonObject o : p.getValue()) {
                int state = o.get("state").getAsInt();
                float x1 = x + cw - 4, y1 = y + 30;
                boolean hov = over(x, y, x1, y1);
                fill(g, x, y, x1, y1, state == 2 ? 0x1E3320 : state == 1 ? (hov ? PLATE_HI : PLATE) : 0x150F0C, 1);
                int col = state == 2 ? 0x8FE08F : state == 1 ? HOT : FAINT;
                small(g, o.get("name").getAsString(), x + 3, y + 3, col, cw - 10);
                small(g, state == 2 ? "Remembered" : o.get("cost").getAsInt() + " Echoes", x + 3, y + 18, state == 2 ? 0x8FE08F : state == 1 ? SPARK : FAINT, cw - 10);
                if (hov) {
                    String needs = o.get("needs").getAsString();
                    tip = o.get("name").getAsString() + "\n" + o.get("desc").getAsString() + (needs.isEmpty() ? "" : "\nNeeds: " + needs)
                            + (state == 1 ? "\nClick to remember it." : state == 0 ? "\nNot yet within reach." : "");
                }
                if (state == 1) click(x, y, x1, y1, () -> {
                    Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.AMETHYST_BLOCK_CHIME, 1f));
                    CineNetwork.CHANNEL.sendToServer(new CineNetwork.RemembranceBuy(o.get("id").getAsString()));
                });
                y += 34;
            }
            c++;
        }
    }

    private void deeds(GuiGraphics g, float top) {
        JsonArray dd = v.getAsJsonArray("deeds");
        int done = 0;
        for (JsonElement e : dd) if (e.getAsJsonObject().get("done").getAsBoolean()) done++;
        text(g, done + " of " + dd.size() + " deeds done. Scroll for more.", PX + 10, top, DIM, 1);
        int cols = 3, rows = 7;
        float cw = (PW - 20f) / cols;
        int first = scroll * cols;
        for (int i = first; i < Math.min(dd.size(), first + cols * rows); i++) {
            JsonObject o = dd.get(i).getAsJsonObject();
            int r = (i - first) / cols, col = (i - first) % cols;
            float x = PX + 10 + col * cw, y = top + 14 + r * 26;
            boolean is = o.get("done").getAsBoolean(), hov = over(x, y, x + cw - 4, y + 23);
            fill(g, x, y, x + cw - 4, y + 23, is ? 0x1E3320 : hov ? PLATE_HI : PLATE, 1);
            small(g, o.get("name").getAsString(), x + 3, y + 2, is ? 0x8FE08F : HOT, cw - 10);
            int have = o.get("have").getAsInt(), at = o.get("at").getAsInt();
            small(g, is ? "Done" : have + " / " + at, x + 3, y + 12, is ? 0x8FE08F : ASH, cw - 10);
            if (hov) tip = o.get("name").getAsString() + "\n" + o.get("desc").getAsString();
        }
    }

    private void codex(GuiGraphics g, float top) {
        JsonArray cx = v.getAsJsonArray("codex");
        int found = 0;
        for (JsonElement e : cx) if (!e.getAsJsonObject().get("name").getAsString().equals("???")) found++;
        text(g, found + " of " + cx.size() + " found: boons, relics, reactions. Scroll for more.", PX + 10, top, DIM, 1);
        int cols = 4, rows = 9;
        float cw = (PW - 20f) / cols;
        int first = scroll * cols;
        for (int i = first; i < Math.min(cx.size(), first + cols * rows); i++) {
            JsonObject o = cx.get(i).getAsJsonObject();
            int r = (i - first) / cols, col = (i - first) % cols;
            float x = PX + 10 + col * cw, y = top + 14 + r * 20;
            boolean seen = !o.get("name").getAsString().equals("???");
            boolean hov = over(x, y, x + cw - 4, y + 17);
            fill(g, x, y, x + cw - 4, y + 17, hov ? PLATE_HI : PLATE, 1);
            small(g, o.get("name").getAsString(), x + 3, y + 2, seen ? rarity(o.get("rarity").getAsString()) : FAINT, cw - 10);
            small(g, o.get("family").getAsString(), x + 3, y + 10, FAINT, cw - 10);
            if (hov && seen) tip = o.get("name").getAsString() + " (" + o.get("rarity").getAsString() + ", " + o.get("family").getAsString() + ")\n" + o.get("desc").getAsString();
            else if (hov) tip = "Not found yet. " + o.get("rarity").getAsString() + ", " + o.get("family").getAsString() + ".";
        }
    }

    private void history(GuiGraphics g, float top) {
        JsonArray h = v.getAsJsonArray("history");
        if (h.isEmpty()) {
            text(g, "No delve has ended yet.", PX + 10, top, DIM, 1);
            return;
        }
        String[] cols = {"Set", "Class", "Pact", "End", "Floor", "Spoils", "Echoes", "Boons"};
        float[] at = {0, 120, 190, 225, 275, 315, 360, 405};
        for (int i = 0; i < cols.length; i++) text(g, cols[i], PX + 10 + at[i], top, EMBER, 1);
        for (int r = 0; r < h.size(); r++) {
            String[] f = h.get(r).getAsString().split("\\|");
            float y = top + 14 + r * 14;
            if (r % 2 == 0) fill(g, PX + 6, y - 2, PX + PW - 6, y + 11, PLATE, 1);
            for (int i = 0; i < Math.min(f.length, cols.length); i++) {
                String s = i == 3 ? (f[i].equals("WON") ? "Cleared" : f[i].equals("WOKE") ? "Woke" : "Lost") : f[i];
                int col = i == 3 ? (f[i].equals("WON") ? 0x8FE08F : f[i].equals("WOKE") ? SPARK : 0xD06050) : ASH;
                small(g, s, PX + 10 + at[i], y, col, (i + 1 < at.length ? at[i + 1] - at[i] : 40) - 4);
            }
        }
    }

    private static int rarity(String r) {
        return switch (r) {
            case "rare" -> 0x55FFFF;
            case "epic" -> 0xFF55FF;
            case "legendary" -> 0xFFAA00;
            default -> 0xE0E0E0;
        };
    }

    /** Text cut to {@code w} (an ellipsis when it does not fit). */
    private void small(GuiGraphics g, String s, float x, float y, int col, float w) {
        if (font.width(s) > w) {
            while (s.length() > 1 && font.width(s + "..") > w) s = s.substring(0, s.length() - 1);
            s = s + "..";
        }
        text(g, s, x, y, col, 1);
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
        float cx = (float) ((x - ox) / k), cy = (float) ((y - oy) / k);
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
    public boolean mouseScrolled(double x, double y, double delta) {
        if (tab == 2) {
            int rows = (v.getAsJsonArray("codex").size() + 3) / 4;
            scroll = Math.max(0, Math.min(Math.max(0, rows - 9), scroll - (int) Math.signum(delta)));
            return true;
        }
        if (tab == 1) {
            int rows = (v.getAsJsonArray("deeds").size() + 2) / 3;
            scroll = Math.max(0, Math.min(Math.max(0, rows - 7), scroll - (int) Math.signum(delta)));
            return true;
        }
        return super.mouseScrolled(x, y, delta);
    }
}
