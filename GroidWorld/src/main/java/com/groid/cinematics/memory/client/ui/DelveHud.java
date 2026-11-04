package com.groid.cinematics.memory.client.ui;

import com.groid.cinematics.core.net.CineNetwork;
import com.groid.cinematics.memory.delve.DelveItems;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;

import static com.groid.cinematics.board.client.ForgeFx.*;

/**
 * A delve's HUD, top left, in the forge theme: the room set and floor, the Fragments you carry (counting up, a +N popping off when you gain some), the floor's fight rooms as
 * pips against the quota that opens the way (a flag marks the quota, the way opening flashes), and below it where you are, how many foes are left, and what you carry.
 */
public final class DelveHud {
    private static final int X = 6, Y = 6, W = 150;
    private static CineNetwork.DelveHud s;
    private static CineNetwork.DelveVerbs v;
    private static long shownAt, goneAt, popAt, openAt;
    private static float shownFragments;
    private static int lastFragments, popValue;
    private static boolean lastOpen;

    private DelveHud() {}

    /** From the server: the numbers, or (inactive) take it down. */
    public static void set(CineNetwork.DelveHud m) {
        long now = Util.getMillis();
        if (!m.active()) {
            if (s != null) goneAt = now;
            s = null;
            return;
        }
        if (s == null) {
            shownAt = now;
            shownFragments = lastFragments = m.fragments();
            lastOpen = m.open();
        } else {
            if (m.fragments() > lastFragments) {
                popAt = now;
                popValue = m.fragments() - lastFragments;
            }
            if (m.open() && !lastOpen) openAt = now;
            lastOpen = m.open();
            lastFragments = m.fragments();
        }
        s = m;
    }

    /** From the server: how the verbs stand. */
    public static void verbs(CineNetwork.DelveVerbs m) {
        v = m;
    }

    public static boolean active() {
        return s != null;
    }

    public static void register(RegisterGuiOverlaysEvent e) {
        e.registerAbove(VanillaGuiOverlay.HOTBAR.id(), "delve_hud", (gui, g, partial, w, h) -> draw(g));
    }

    private static void draw(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (s == null || mc.player == null || mc.options.hideGui || mc.screen instanceof PickScreen) return;
        long now = Util.getMillis();
        float slide = easeOutBack(clamp01((now - shownAt) / 450f));
        shownFragments += (s.fragments() - shownFragments) * 0.25f;
        if (Math.abs(s.fragments() - shownFragments) < 0.5f) shownFragments = s.fragments();
        int h = 82 + (s.mutator().isEmpty() ? 0 : 11);
        g.pose().pushPose();
        g.pose().translate((slide - 1) * (W + X + 10), 0, 0);
        float pulse = .75f + .25f * Mth.sin(now / 1400f * Mth.TWO_PI);
        // the plate: soot iron, a rarity-coloured seam down the left, the way-open glow when it opens
        glow(g, X, Y, W, h, s.open() ? 0xFFD24A : EMBER, (s.open() ? .55f : .3f) * pulse);
        fill(g, X, Y, X + W, Y + h, SOOT, .86f);
        scale(g, X, Y, W, h, 71, .8f);
        frame(g, X, Y, W, h, 1, s.open() ? 0xFFD24A : EDGE, 1);
        fill(g, X, Y + 2, X + 2, Y + h - 2, s.fighting() ? 0xD6401A : EMBER, 1);
        long since = now - openAt;
        if (since < 700) strike(g, X, Y, W, h, since);

        // the room set and floor
        text(g, cut(s.theme(), 92), X + 8, Y + 6, HOT, 1);
        String fl = "Floor " + s.floor() + "/" + s.floors();
        int fw = font().width(fl) + 8;
        fill(g, X + W - fw - 5, Y + 4, X + W - 5, Y + 15, EMBER, .22f);
        frame(g, X + W - fw - 5, Y + 4, fw, 11, 1, EMBER, .8f);
        text(g, fl, X + W - fw - 1, Y + 6, ASH, 1);
        line(g, X + 8, Y + 19, X + W - 8, Y + 19, SEAM, 1);

        // the Fragments
        halo(g, X + 17, Y + 33, 14, SPARK, .35f);
        g.pose().pushPose();
        g.pose().translate(X + 8, Y + 25, 0);
        g.pose().scale(1.0f, 1.0f, 1);
        g.renderItem(DelveItems.fragment(1), 0, 0);
        g.pose().popPose();
        String n = String.valueOf(Math.round(shownFragments));
        float k = 1.7f, wob = clamp01(1 - (now - popAt) / 400f);
        big(g, n, X + 30, Y + 25 - 2 * wob, k + .25f * wob, wob > 0 ? HOT : SPARK, 1);
        text(g, "Fragments", X + 30 + font().width(n) * k + 5, Y + 31, DIM, 1);
        long pa = now - popAt;
        if (popValue > 0 && pa < 1100) textR(g, "+" + popValue, X + W - 8, Y + 25 - pa / 90f, 0xFFE070, 1 - pa / 1100f);

        // the floor's fight rooms against the quota that opens the way
        int fights = Math.max(1, s.fights());
        text(g, "Rooms", X + 8, Y + 47, DIM, 1);
        String rooms = s.done() + "/" + s.fights();
        textR(g, s.open() ? "Way open" : rooms + "  (" + s.quota() + " opens the way)", X + W - 8, Y + 47, s.open() ? 0xFFD24A : ASH, 1);
        float bx = X + 8, by = Y + 58, bw = W - 16, gap = 2, pw = (bw - gap * (fights - 1)) / fights;
        for (int i = 0; i < fights; i++) {
            float px = bx + i * (pw + gap);
            boolean done = i < s.done(), inQuota = i < s.quota();
            fill(g, px, by, px + pw, by + 6, done ? lerp(EMBER, 0xFFD24A, s.open() ? 1 : 0) : PLATE_HI, 1);
            if (!done && inQuota) frame(g, px, by, pw, 6, 1, EDGE, .9f);
            if (done) fill(g, px, by, px + pw, by + 2, HOT, .45f);
        }
        if (!s.open() && s.quota() > 0 && s.quota() < fights) {                                              // the flag where the quota is met
            float fx = bx + s.quota() * (pw + gap) - gap / 2f;
            line(g, fx, by - 3, fx, by + 9, 0xFFD24A, .9f);
        }

        // where you are, and what is left of it
        int y = Y + 70;
        String where = s.room().isEmpty() ? "-" : s.room();
        text(g, cut(where, 80), X + 8, y, s.fighting() ? 0xFF8A6A : STEEL, 1);
        if (s.fighting() && s.foes() > 0) {
            String foes = s.foes() + (s.foes() == 1 ? " foe" : " foes");
            fill(g, X + W - font().width(foes) - 13, y - 2, X + W - 5, y + 9, 0xD6401A, .25f);
            textR(g, foes, X + W - 8, y, 0xFF8A6A, 1);
        } else if (s.boons() > 0 || s.curses() > 0) {
            String c = s.boons() + " boons" + (s.curses() > 0 ? "  " + s.curses() + " curse" + (s.curses() > 1 ? "s" : "") : "");
            textR(g, c, X + W - 8, y, s.curses() > 0 ? 0xE06F5F : DIM, 1);
        }
        if (!s.mutator().isEmpty()) text(g, s.mutator(), X + 8, y + 11, 0xB560FF, 1);
        g.pose().popPose();
        drawVerbs(g, mc);
    }

    /** Bottom left: dash, Art, flask with their keys; the clock and the relic slots above them. */
    private static void drawVerbs(GuiGraphics g, Minecraft mc) {
        if (v == null) return;
        int h = mc.getWindow().getGuiScaledHeight(), x = 6, y = h - 40, w = 120;
        fill(g, x, y - 12, x + w, y + 34, SOOT, .78f);
        frame(g, x, y - 12, w, 46, 1, EDGE, .9f);
        int m = v.secondsLeft() / 60, sec = v.secondsLeft() % 60;
        text(g, String.format("%d:%02d", m, sec), x + 4, y - 10, v.secondsLeft() < 300 ? 0xFF8A6A : ASH, 1);
        textR(g, "Relics " + v.relics() + "/" + v.slots(), x + w - 4, y - 10, STEEL, 1);
        chip(g, x + 4, y, w - 8, com.groid.cinematics.memory.client.DelveKeys.DASH.getTranslatedKeyMessage().getString(), "Dash " + v.dashes() + "/" + v.dashMax(), v.dashes() > 0 ? 100 : v.dashPct(), 0x7FD0E8);
        chip(g, x + 4, y + 11, w - 8, com.groid.cinematics.memory.client.DelveKeys.ART.getTranslatedKeyMessage().getString(), v.artSecs() > 0 ? v.art() + " " + v.artSecs() + "s" : v.art(), v.artPct(), 0xFFD24A);
        chip(g, x + 4, y + 22, w - 8, com.groid.cinematics.memory.client.DelveKeys.FLASK.getTranslatedKeyMessage().getString(), "Flask " + v.flasks() + "/" + v.flaskMax(), v.flaskMax() <= 0 ? 0 : v.flasks() * 100 / v.flaskMax(), 0x8FE08F);
    }

    private static void chip(GuiGraphics g, float x, float y, float w, String key, String label, int pct, int color) {
        fill(g, x, y, x + w, y + 10, PLATE, 1);
        fill(g, x, y, x + w * Mth.clamp(pct, 0, 100) / 100f, y + 10, color, pct >= 100 ? .35f : .18f);
        text(g, cut(key, 30), x + 2, y + 1, pct >= 100 ? HOT : DIM, 1);
        text(g, cut(label, (int) (w - 36)), x + 34, y + 1, pct >= 100 ? ASH : DIM, 1);
    }
}
