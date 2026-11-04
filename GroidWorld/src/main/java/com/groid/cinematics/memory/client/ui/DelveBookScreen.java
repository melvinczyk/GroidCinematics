package com.groid.cinematics.memory.client.ui;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.groid.cinematics.memory.delve.DelveItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

import static com.groid.cinematics.board.client.ForgeFx.*;
import static com.groid.cinematics.memory.client.ui.DelveUi.*;

/** Page 0: your run, what you wear and hold. Page 1: how it ended, what you keep, as item icons. The server sends the view as JSON. */
public class DelveBookScreen extends Screen {
    private final int page;
    private final JsonObject v;
    private final List<ItemStack> stacks = new ArrayList<>();
    private float k = 1, X, Y, W, H, mx = -1, my = -1;
    private int scroll;
    private ItemStack tipItem = ItemStack.EMPTY;
    private String tip;

    private DelveBookScreen(int page, JsonObject v) {
        super(Component.literal(page == 0 ? "Your run" : "Run over"));
        this.page = page;
        this.v = v;
        for (JsonElement e : v.getAsJsonArray(page == 0 ? "worn" : "items")) stacks.add(parse(e.getAsString()));
    }

    public static void open(int page, String json) {
        Minecraft.getInstance().setScreen(new DelveBookScreen(page, JsonParser.parseString(json).getAsJsonObject()));
    }

    @Override
    protected void init() {
        boolean won = !s("end").equals("LOST");
        W = page == 0 ? 300 : won ? 226 : 200;
        H = page == 0 ? 172 : won ? 108 : 92;
        if (page == 1 && !v.getAsJsonArray("deeds").isEmpty()) H += 12 * Math.min(3, v.getAsJsonArray("deeds").size());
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
        tipItem = ItemStack.EMPTY;
        g.pose().pushPose();
        g.pose().scale(k, k, 1);
        String end = s("end");
        panel(g, Math.round(width / k), Math.round(height / k), X, Y, W, H, page == 0 ? EDGE : end.equals("WON") ? GOOD : end.equals("WOKE") ? SPARK : BAD);
        if (page == 0) run(g);
        else ended(g);
        g.pose().popPose();
        if (!tipItem.isEmpty()) g.renderTooltip(font, tipItem, mouseX, mouseY);
        else if (tip != null) g.renderComponentTooltip(font, List.of(Component.literal(tip)), mouseX, mouseY);
    }

    private void run(GuiGraphics g) {
        text(g, "YOUR RUN", X + 6, Y + 6, HOT, 1);
        textR(g, s("cls") + "  Difficulty " + v.get("pact").getAsInt(), X + W - 6, Y + 6, STEEL, 1);
        float x = X + 6, y = Y + 20;
        for (ItemStack r : stacks) {
            if (x + 24 > X + W - 6) break;
            fill(g, x, y, x + 24, y + 24, PLATE, 1);
            frame(g, x, y, 24, 24, 1, BLUE, 1);
            item(g, r, x + 2, y + 2, 20);
            if (over(x, y, x + 24, y + 24)) tipItem = r;
            x += 26;
        }
        if (stacks.isEmpty()) text(g, "No relics", X + 6, y + 8, FAINT, 1);
        List<JsonObject> rows = new ArrayList<>();
        for (JsonElement e : v.getAsJsonArray("build")) rows.add(e.getAsJsonObject());
        for (JsonElement e : v.getAsJsonArray("curses")) rows.add(e.getAsJsonObject());
        float top = Y + 48;
        int first = scroll * 2;
        for (int i = first; i < Math.min(rows.size(), first + 8); i++) {
            JsonObject o = rows.get(i);
            float cx = X + 6 + ((i - first) % 2) * 146, cy = top + ((i - first) / 2) * 25;
            String fam = o.get("family").getAsString().toLowerCase(java.util.Locale.ROOT);
            boolean curse = fam.equals("curse");
            fill(g, cx, cy, cx + 142, cy + 23, PLATE, 1);
            item(g, icon("groidcinematics:rune_" + fam), cx + 2, cy + 3, 16);
            int n = o.get("n").getAsInt();
            text(g, cut(o.get("name").getAsString() + (n > 1 ? " x" + n : ""), 118), cx + 21, cy + 2, curse ? BAD : rarity(o.get("rarity").getAsString()), 1);
            text(g, cut(o.get("desc").getAsString(), 118), cx + 21, cy + 12, ASH, 1);
            if (over(cx, cy, cx + 142, cy + 23)) tip = o.get("desc").getAsString();
        }
        float cx = X + 6, by = Y + H - 16;
        JsonObject tags = v.getAsJsonObject("tags");
        for (var e : tags.entrySet()) {
            String t = e.getKey() + " " + e.getValue().getAsInt();
            int w = font.width(t) + 6, c = tagColor(e.getKey());
            if (cx + w > X + W - 6) break;
            fill(g, cx, by - 1, cx + w, by + 10, c, .22f);
            text(g, t, cx + 3, by, c, 1);
            cx += w + 3;
        }
    }

    private static int tagColor(String t) {
        return switch (t) {
            case "fire" -> 0xFF7A1F;
            case "ice" -> 0x7FD0E8;
            case "crit" -> 0xFFD24A;
            case "fast" -> 0x9FC6D8;
            case "heavy" -> 0xD6401A;
            case "sustain" -> 0x5FD35F;
            case "storm" -> 0xB560FF;
            case "bleed" -> 0xE070A0;
            case "guard" -> 0x6FE0A0;
            default -> DIM;
        };
    }

    private void ended(GuiGraphics g) {
        String end = s("end");
        boolean won = end.equals("WON"), woke = end.equals("WOKE");
        float cx = X + W / 2;
        bigTitle(g, won ? "CLEARED" : woke ? "YOU LEFT" : s("killer").equals("Time ran out") ? "TIME'S UP" : "YOU DIED", cx, Y + 7, won ? GOOD : woke ? SPARK : BAD);
        float y = Y + 30;
        ItemStack point = new ItemStack(DelveItems.point()), frag = DelveItems.fragment(5);
        if (won || woke) {
            int n = Math.min(stacks.size(), 5);
            float x = cx - (n * 40 + (n - 1) * 4) / 2f;
            for (int i = 0; i < n; i++) {
                ItemStack s = stacks.get(i);
                fill(g, x, y, x + 40, y + 32, PLATE, 1);
                item(g, s, x + 10, y + 2, 20);
                textC(g, String.valueOf(s.getCount()), x + 20, y + 22, ASH, 1);
                if (over(x, y, x + 40, y + 32)) tipItem = s;
                x += 44;
            }
            if (n > 0) y += 38;
            item(g, point, X + 16, y - 3, 16);
            text(g, "+" + v.get("echoes").getAsInt(), X + 36, y + 1, POINTS, 1);
            String next = s("next");
            if (!next.isEmpty()) {
                item(g, icon("deep_aether:medal_of_honor"), X + 78, y - 3, 16);
                text(g, cut(next, (int) W - 104), X + 98, y + 1, HOT, 1);
            }
            y += 16;
        } else {
            if (!s("killer").equals("Time ran out")) textC(g, cut(s("killer"), (int) W - 10), cx, y, RED, 1);
            y += 15;
            fill(g, X + 20, y, X + W - 20, y + 24, PLATE, 1);
            item(g, point, X + 30, y + 4, 16);
            text(g, "+" + v.get("echoes").getAsInt(), X + 50, y + 8, POINTS, 1);
            if (v.get("carried").getAsInt() > 0) {
                item(g, frag, X + 100, y + 4, 16);
                text(g, "+" + v.get("carried").getAsInt(), X + 120, y + 8, SPARK, 1);
            }
            y += 29;
        }
        JsonArray deeds = v.getAsJsonArray("deeds");
        for (int i = 0; i < Math.min(3, deeds.size()); i++) {
            item(g, icon("deep_aether:medal_of_honor"), X + 16, y - 1, 10);
            text(g, cut(deeds.get(i).getAsString(), (int) W - 40), X + 30, y, BLUE, 1);
            y += 12;
        }
    }

    private boolean over(float x0, float y0, float x1, float y1) {
        return mx >= x0 && mx < x1 && my >= y0 && my < y1;
    }

    private String s(String key) {
        return v.has(key) ? v.get(key).getAsString() : "";
    }

    @Override
    public boolean mouseScrolled(double x, double y, double delta) {
        int rows = page == 0 ? (v.getAsJsonArray("build").size() + v.getAsJsonArray("curses").size() + 1) / 2 - 4 : 0;
        scroll = Math.max(0, Math.min(Math.max(0, rows), scroll - (int) Math.signum(delta)));
        return true;
    }
}
