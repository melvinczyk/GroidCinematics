package com.groid.cinematics.memory.client.ui;

import com.groid.cinematics.core.net.CineNetwork;
import com.groid.cinematics.memory.delve.DelveItems;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;

import static com.groid.cinematics.board.client.ForgeFx.*;

/**
 * A delve's HUD, top left, kept small: the room set and floor; Fragments and the clock; the floor's fight rooms as pips against the quota that opens the way (a mark at the quota); where you
 * are and how many foes are left; a mutator when there is one. Every left-hand text is cut to what its line leaves free, so nothing overlaps whatever a room set or a goal is called.
 */
public final class DelveHud {
    private static final int X = 4, Y = 4, W = 132, PAD = 4, LINE = 11;
    private static final int OPEN = 0xFFD24A, FIGHT = 0xFF8A6A;
    private static final long SCROLL_REST = 1500;
    private static CineNetwork.DelveHud s;
    private static CineNetwork.DelveClock clock;
    private static long popAt;
    private static int lastFragments, popValue;

    private DelveHud() {}

    /** From the server: the numbers, or (inactive) take it down. */
    public static void set(CineNetwork.DelveHud m) {
        com.groid.cinematics.memory.client.DelveAmbience.update(m.active(), m.setId(), m.fighting());
        if (!m.active()) {
            s = null;
            clock = null;
            return;
        }
        if (s != null && m.fragments() > lastFragments) {
            popAt = Util.getMillis();
            popValue = m.fragments() - lastFragments;
        }
        lastFragments = m.fragments();
        s = m;
    }

    /** From the server: the time left. */
    public static void clock(CineNetwork.DelveClock m) {
        clock = m;
    }

    public static boolean active() {
        return s != null;
    }

    public static void register(RegisterGuiOverlaysEvent e) {
        e.registerAbove(VanillaGuiOverlay.HOTBAR.id(), "delve_hud", (gui, g, partial, w, h) -> draw(g));
    }

    /** How far a name {@code over} pixels too long has scrolled at {@code ms}: it rests at each end, and slides there and back at 25 pixels a second. Pure. */
    static int scrollOffset(int over, long ms) {
        if (over <= 0) return 0;
        long slide = over * 40L, cycle = 2 * (SCROLL_REST + slide), t = ms % cycle;
        if (t < SCROLL_REST) return 0;
        if (t < SCROLL_REST + slide) return (int) ((t - SCROLL_REST) / 40);
        if (t < 2 * SCROLL_REST + slide) return over;
        return over - (int) ((t - 2 * SCROLL_REST - slide) / 40);
    }

    /** {@code name} in {@code w} pixels: still when it fits, scrolling inside its own clip when it does not. */
    private static void scrolling(GuiGraphics g, String name, int x, int y, int w, int col) {
        int over = font().width(name) - w;
        if (over <= 0) {
            text(g, name, x, y, col, 1);
            return;
        }
        g.enableScissor(x, y - 1, x + w, y + 10);
        text(g, name, x - scrollOffset(over, Util.getMillis()), y, col, 1);
        g.disableScissor();
    }

    private static void draw(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (s == null || mc.player == null || mc.options.hideGui || mc.screen instanceof PickScreen) return;
        int inner = W - PAD * 2, x = X + PAD, right = X + W - PAD;
        int h = PAD + LINE * 2 + 8 + LINE + (s.mutator().isEmpty() ? 0 : LINE) + PAD - 2;
        fill(g, X, Y, X + W, Y + h, SOOT, .82f);
        frame(g, X, Y, W, h, 1, s.open() ? OPEN : EDGE, 1);
        int y = Y + PAD;

        // the room set, the floor
        String fl = s.floor() + "/" + s.floors();
        textR(g, fl, right, y, ASH, 1);
        scrolling(g, s.theme(), x, y, inner - font().width(fl) - 6, HOT);
        y += LINE;

        // Fragments, the clock
        g.pose().pushPose();
        g.pose().translate(x, y - 1, 0);
        g.pose().scale(.625f, .625f, 1);
        g.renderItem(DelveItems.fragment(1), 0, 0);
        g.pose().popPose();
        String n = String.valueOf(s.fragments());
        text(g, n, x + 12, y, SPARK, 1);
        long pa = Util.getMillis() - popAt;
        if (popValue > 0 && pa < 900) text(g, "+" + popValue, x + 15 + font().width(n), y, 0xFFE070, 1 - pa / 900f);
        if (clock != null) {
            int left = clock.secondsLeft();
            textR(g, String.format("%d:%02d", left / 60, left % 60), right, y, left < 300 ? FIGHT : DIM, 1);
        }
        y += LINE;

        // the floor's fight rooms against the quota that opens the way
        int fights = Math.max(1, s.fights());
        float gap = 1, pw = (inner - gap * (fights - 1)) / fights;
        for (int i = 0; i < fights; i++) {
            float px = x + i * (pw + gap);
            fill(g, px, y, px + pw, y + 4, i < s.done() ? (s.open() ? OPEN : EMBER) : PLATE_HI, 1);
        }
        if (!s.open() && s.quota() > 0 && s.quota() < fights) {
            float fx = x + s.quota() * (pw + gap) - gap;
            fill(g, fx - .5f, y - 1, fx + .5f, y + 5, OPEN, 1);
        }
        y += 7;

        // where you are, and what is left of it
        String tail = s.fighting() && s.foes() > 0 ? s.foes() + (s.foes() == 1 ? " foe" : " foes") : s.open() ? "Way open" : s.done() + "/" + s.quota();
        int tailCol = s.fighting() && s.foes() > 0 ? FIGHT : s.open() ? OPEN : DIM;
        textR(g, tail, right, y, tailCol, 1);
        String where = s.room().isEmpty() ? "-" : s.room();
        text(g, cut(where, inner - font().width(tail) - 6), x, y, s.fighting() ? FIGHT : STEEL, 1);
        y += LINE;
        if (!s.mutator().isEmpty()) text(g, cut(s.mutator(), inner), x, y, 0xB560FF, 1);
    }
}
