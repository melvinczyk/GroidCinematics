package com.groid.cinematics.memory.client.ui;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

import java.util.ArrayList;
import java.util.List;

import static com.groid.cinematics.board.client.ForgeFx.*;

/**
 * What a delve tells you about itself (docs/delve/OVERHAUL.md section 5), in the forge theme, the server sending the whole view as JSON: page 0 the Build screen (everything you hold, what it
 * counts for), page 1 the run summary (what you earned and, on a loss, what brought you down).
 */
public class DelveBookScreen extends Screen {
    private static final int GW = 480, GH = 270, PX = 16, PY = 12, PW = 448, PH = 246;
    private final int page;
    private final JsonObject v;
    private float k = 1, ox, oy, mx = -1, my = -1;
    private int scroll;
    private String tip;

    private DelveBookScreen(int page, JsonObject v) {
        super(Component.literal(page == 0 ? "Your build" : "The memory ends"));
        this.page = page;
        this.v = v;
    }

    public static void open(int page, String json) {
        Minecraft.getInstance().setScreen(new DelveBookScreen(page, JsonParser.parseString(json).getAsJsonObject()));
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
        g.fill(0, 0, width, height, 0xE0080503);
        g.pose().pushPose();
        g.pose().translate(ox, oy, 0);
        g.pose().scale(k, k, 1);
        fill(g, PX, PY, PX + PW, PY + PH, SOOT, .96f);
        bezel(g, PX - 4, PY - 4, PW + 8, PH + 8, 4, now, 1);
        if (page == 0) buildPage(g);
        else summaryPage(g);
        text(g, "Esc to close", PX + PW - 10 - font.width("Esc to close"), PY + PH - 14, FAINT, 1);
        if (tip != null) {
            List<FormattedCharSequence> lines = font.split(Component.literal(tip), 180);
            float tx = Math.min(mx + 8, GW - 190), ty = Math.min(my + 8, GH - 12 - lines.size() * 10);
            fill(g, tx - 3, ty - 3, tx + 186, ty + lines.size() * 10 + 2, PLATE, .97f);
            for (int i = 0; i < lines.size(); i++) g.drawString(font, lines.get(i), (int) tx, (int) ty + i * 10, ASH | 0xFF000000, false);
        }
        g.pose().popPose();
    }

    private void buildPage(GuiGraphics g) {
        text(g, "YOUR BUILD: " + s("cls"), PX + 10, PY + 8, EMBER, 1);
        String head = "Pact " + v.get("pact").getAsInt() + "   A blow is worth " + v.get("blow").getAsFloat();
        text(g, head, PX + PW - 10 - font.width(head), PY + 8, STEEL, 1);
        float y = PY + 22;
        y = wrapped(g, s("art"), PX + 10, y, 0xFFD24A, PW - 20);
        y = wrapped(g, s("oath"), PX + 10, y, 0x7FD0E8, PW - 20);
        y = wrapped(g, s("facet"), PX + 10, y, 0xB560FF, PW - 20);
        y += 3;
        JsonArray b = v.getAsJsonArray("build");
        List<JsonObject> relics = new ArrayList<>(), boons = new ArrayList<>();
        for (JsonElement e : b) (e.getAsJsonObject().get("family").getAsString().equals("Relic") ? relics : boons).add(e.getAsJsonObject());
        text(g, "Relics " + relics.size() + "/" + v.get("slots").getAsInt(), PX + 10, y, EMBER, 1);
        float ry = y + 12;
        for (JsonObject o : relics) ry = row(g, o, PX + 10, ry, 210);
        text(g, "Boons " + boons.size(), PX + 230, y, EMBER, 1);
        float by = y + 12;
        for (int i = scroll; i < boons.size(); i++) {
            if (by > PY + PH - 44) break;
            by = row(g, boons.get(i), PX + 230, by, 208);
        }
        float low = PY + PH - 40;
        JsonObject tags = v.getAsJsonObject("tags");
        StringBuilder t = new StringBuilder("Counts: ");
        for (var e : tags.entrySet()) t.append(e.getKey()).append(" ").append(e.getValue().getAsInt()).append("  ");
        text(g, cut(t.toString(), PW - 20), PX + 10, low, ASH, 1);
        StringBuilder r = new StringBuilder("Reactions found: ");
        JsonArray re = v.getAsJsonArray("reactions");
        if (re.isEmpty()) r.append("none yet. Burning, chilled, poisoned, Shock and Bleed react when two meet.");
        for (JsonElement e : re) r.append(e.getAsString()).append("  ");
        text(g, cut(r.toString(), PW - 20), PX + 10, low + 11, STEEL, 1);
        JsonArray cu = v.getAsJsonArray("curses");
        if (!cu.isEmpty()) text(g, cut("Curses: " + cu.get(0).getAsString() + (cu.size() > 1 ? " and " + (cu.size() - 1) + " more" : ""), PW - 110), PX + 10, low + 22, 0xE06F5F, 1);
    }

    private float row(GuiGraphics g, JsonObject o, float x, float y, float w) {
        boolean hov = mx >= x && mx < x + w && my >= y && my < y + 11;
        if (hov) {
            fill(g, x - 1, y - 1, x + w, y + 10, PLATE_HI, 1);
            tip = o.get("name").getAsString() + " (" + o.get("rarity").getAsString() + ", " + o.get("family").getAsString() + ")\n" + o.get("desc").getAsString();
        }
        int n = o.get("n").getAsInt();
        text(g, cut(o.get("name").getAsString() + (n > 1 ? " x" + n : ""), (int) (w - 4)), x, y, rarity(o.get("rarity").getAsString()), 1);
        return y + 11;
    }

    private float wrapped(GuiGraphics g, String s, float x, float y, int col, float w) {
        if (s.isEmpty()) return y;
        text(g, cut(s, (int) w), x, y, col, 1);
        if (font.width(s) > w && mx >= x && mx < x + w && my >= y && my < y + 10) tip = s;
        return y + 11;
    }

    private void summaryPage(GuiGraphics g) {
        String end = s("end");
        boolean won = end.equals("WON"), woke = end.equals("WOKE");
        text(g, won ? "THE MEMORY IS CLEARED" : woke ? "YOU WOKE" : "THE MEMORY BREAKS", PX + 10, PY + 8, won ? 0x8FE08F : woke ? SPARK : 0xE06F5F, 1);
        String head = s("set") + "   " + s("cls") + "   Pact " + v.get("pact").getAsInt() + (s("facet").isEmpty() ? "" : "   " + s("facet"));
        text(g, cut(head, 270), PX + PW - 10 - Math.min(270, font.width(head)), PY + 8, STEEL, 1);
        float y = PY + 24;
        if (!s("killer").isEmpty()) {
            text(g, "Brought down by: " + s("killer"), PX + 10, y, 0xFF8A6A, 1);
            y += 12;
        }
        text(g, "Reached floor " + v.get("floor").getAsInt() + "   Elites " + v.get("elites").getAsInt() + "   Nemeses " + v.get("nemeses").getAsInt() + "   Bounties " + v.get("bounties").getAsInt()
                + "   Reactions " + v.get("reactions").getAsInt() + "   Evolved " + v.get("evolved").getAsInt(), PX + 10, y, ASH, 1);
        y += 14;
        float top = y;
        text(g, "Spoils " + v.get("spoils").getAsInt() + ":", PX + 10, y, EMBER, 1);
        y += 12;
        JsonArray items = v.getAsJsonArray("items");
        if (items.isEmpty()) {
            text(g, won || woke ? "Nothing of this memory's is installed." : "An unfinished memory pays no materials.", PX + 10, y, DIM, 1);
            y += 11;
        }
        for (JsonElement e : items) {
            if (y > PY + PH - 50) break;
            text(g, cut(e.getAsString(), 200), PX + 10, y, ASH, 1);
            y += 11;
        }
        float y2 = top;
        text(g, "Echoes +" + v.get("echoes").getAsInt(), PX + 230, y2, 0xB560FF, 1);
        y2 += 12;
        if (v.get("carried").getAsInt() > 0) {
            text(g, v.get("carried").getAsInt() + " Fragments wait for your next delve.", PX + 230, y2, SPARK, 1);
            y2 += 12;
        }
        JsonArray deeds = v.getAsJsonArray("deeds");
        if (!deeds.isEmpty()) {
            text(g, "Deeds:", PX + 230, y2, EMBER, 1);
            y2 += 12;
            for (JsonElement e : deeds) {
                text(g, cut(e.getAsString(), 210), PX + 230, y2, 0x7FD0E8, 1);
                y2 += 11;
            }
        }
        y2 += 4;
        text(g, "You held:", PX + 230, y2, EMBER, 1);
        y2 += 12;
        for (JsonElement e : v.getAsJsonArray("build")) {
            if (y2 > PY + PH - 24) break;
            y2 = row(g, e.getAsJsonObject(), PX + 230, y2, 208);
        }
    }

    private String s(String key) {
        return v.has(key) ? v.get(key).getAsString() : "";
    }

    private static int rarity(String r) {
        return switch (r) {
            case "rare" -> 0x55FFFF;
            case "epic" -> 0xFF55FF;
            case "legendary" -> 0xFFAA00;
            default -> 0xE0E0E0;
        };
    }

    @Override
    public boolean mouseScrolled(double x, double y, double delta) {
        scroll = Math.max(0, scroll - (int) Math.signum(delta));
        return true;
    }
}
