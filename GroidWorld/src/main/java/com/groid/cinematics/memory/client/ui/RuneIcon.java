package com.groid.cinematics.memory.client.ui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;

import static com.groid.cinematics.board.client.ForgeFx.*;

/**
 * Carved rune plates for the upgrade screens: the delve's own stone (textures/gui/delve/rune_normal1-3) with a rune cut into it and lit in a colour, so every talent and every
 * unlock has an icon of its own that is never used anywhere else. The rune is built from a stave and carved branches (the same system as the boon icons, tools/icons/delve_runes.js);
 * the key (a talent or unlock id) picks the stone and the branches, the colour says what family it belongs to. Pictograms (a heart, a burst, a wing, a shield) are the same plate
 * with a simple picture cut in, for the four ranked lines.
 */
final class RuneIcon {
    private RuneIcon() {}

    private static final int[][][] STAVE = {
            {{3, 0}, {3, 1}, {3, 2}, {3, 3}, {3, 4}, {3, 5}, {3, 6}, {3, 7}, {3, 8}},
            {{3, 0}, {3, 1}, {3, 2}, {3, 3}, {3, 4}, {3, 5}, {3, 6}},
            {{3, 2}, {3, 3}, {3, 4}, {3, 5}, {3, 6}, {3, 7}, {3, 8}},
            {{2, 1}, {2, 2}, {2, 3}, {2, 4}, {2, 5}, {2, 6}, {2, 7}, {4, 1}, {4, 2}, {4, 3}, {4, 4}, {4, 5}, {4, 6}, {4, 7}, {3, 4}}};
    private static final int[][][] TOP = {
            {}, {{4, 0}, {5, 1}}, {{2, 0}, {1, 1}}, {{2, 1}, {4, 1}}, {{1, 0}, {2, 0}, {4, 0}, {5, 0}}, {{4, 0}, {5, 0}, {5, 1}}, {{2, 0}, {4, 0}, {1, 1}, {5, 1}}, {{3, -1}}};
    private static final int[][][] MID = {
            {}, {{4, 3}, {5, 4}}, {{2, 4}, {1, 3}}, {{2, 3}, {1, 4}, {4, 4}, {5, 3}}, {{4, 4}, {5, 4}, {6, 4}}, {{0, 4}, {1, 4}, {2, 4}, {4, 4}, {5, 4}, {6, 4}},
            {{4, 3}, {5, 3}, {5, 4}, {5, 5}}, {{2, 3}, {1, 4}, {2, 5}}, {{4, 3}, {5, 4}, {4, 5}}, {{1, 3}, {1, 4}, {1, 5}, {2, 4}}, {{5, 3}, {5, 4}, {5, 5}, {4, 4}}, {{2, 5}, {1, 6}, {4, 3}, {5, 2}}};
    private static final int[][][] BOT = {
            {}, {{4, 8}, {5, 7}}, {{2, 8}, {1, 7}}, {{2, 7}, {4, 7}}, {{1, 8}, {2, 8}, {4, 8}, {5, 8}}, {{4, 7}, {5, 8}}, {{2, 7}, {1, 8}, {4, 7}, {5, 8}}, {{4, 8}, {5, 8}, {6, 8}}, {{0, 8}, {1, 8}, {2, 8}}};

    /** Four pictograms for the ranked lines (a heart, crossed blades, double chevrons and a shield), 9 wide. */
    static final String[] HEART = {"..##.##..", ".#######.", "#########", "#########", ".#######.", "..#####..", "...###...", "....#...."};
    static final String[] BURST = {"##.....##", ".##...##.", "..##.##..", "...###...", "...###...", "..##.##..", ".##...##.", "##.....##"};
    static final String[] WING = {"#...#....", ".#...#...", "..#...#..", "...#...#.", "..#...#..", ".#...#...", "#...#...."};
    static final String[] SHIELD = {"#########", "#########", "#########", "#########", ".#######.", ".#######.", "..#####..", "...###...", "....#...."};

    private static int mix(String key) {
        int h = key.hashCode() * 0x9E3779B1;
        return h ^ (h >>> 15);
    }

    /** The rune of {@code key}: the cut pixels, 0,0 at its top left. */
    static List<int[]> glyph(String key) {
        int h = mix(key) & 0x7FFFFFFF;
        int[][][][] sets = {STAVE, TOP, MID, BOT};
        int[] pick = {h % STAVE.length, 1 + (h >> 4) % (TOP.length - 1), 1 + (h >> 9) % (MID.length - 1), (h >> 15) % BOT.length};
        List<int[]> px = new ArrayList<>();
        int minx = 99, miny = 99;
        for (int s = 0; s < 4; s++) for (int[] p : sets[s][pick[s]]) {
            boolean dup = false;
            for (int[] q : px) if (q[0] == p[0] && q[1] == p[1]) dup = true;
            if (!dup) px.add(new int[]{p[0], p[1]});
            minx = Math.min(minx, p[0]);
            miny = Math.min(miny, p[1]);
        }
        for (int[] p : px) {
            p[0] -= minx;
            p[1] -= miny;
        }
        return px;
    }

    private static List<int[]> picto(String[] rows) {
        List<int[]> px = new ArrayList<>();
        for (int y = 0; y < rows.length; y++) for (int x = 0; x < rows[y].length(); x++) if (rows[y].charAt(x) == '#') px.add(new int[]{x, y});
        return px;
    }

    /** A rune plate of {@code key} lit in {@code rgb}; {@code lit} 0 (dead) to 1 (burning); {@code now} drives the shimmer. */
    static void draw(GuiGraphics g, String key, int rgb, float x, float y, float size, long now, float lit) {
        plate(g, stone(key), glyph(key), rgb, x, y, size, now, lit);
    }

    /** A plate with one of the pictograms cut into it. */
    static void drawPicto(GuiGraphics g, String stone, String[] rows, int rgb, float x, float y, float size, long now, float lit) {
        plate(g, stone(stone), picto(rows), rgb, x, y, size, now, lit);
    }

    private static String stone(String key) {
        return "rune_normal" + (1 + ((mix(key) >>> 3) & 0x7FFFFFFF) % 3);
    }

    private static void plate(GuiGraphics g, String stone, List<int[]> px, int rgb, float x, float y, float size, long now, float lit) {
        DelveUi.draw(g, stone, x, y, size);
        float s = size / 16f;
        int w = 0, h = 0;
        for (int[] p : px) {
            w = Math.max(w, p[0] + 1);
            h = Math.max(h, p[1] + 1);
        }
        float ox = x + Math.round(8 - w / 2f) * s, oy = y + Math.round(8.4f - h / 2f) * s;
        fill(g, x + 3 * s, y + 3 * s, x + 13 * s, y + 13 * s, 0x000000, .22f * lit + .12f);                            // the recess the rune is cut into
        float pulse = .5f + .5f * Mth.sin(now / 420f + (rgb & 0xFF) * .05f);
        int base = lerp(rgb, 0x303038, 1 - lit), top = lerp(base, 0xFFFFFF, .35f + .3f * pulse * lit);
        for (int[] p : px) {
            boolean upFree = true, downFree = true;
            for (int[] q : px) {
                if (q[0] == p[0] && q[1] == p[1] - 1) upFree = false;
                if (q[0] == p[0] && q[1] == p[1] + 1) downFree = false;
            }
            float px0 = ox + p[0] * s, py0 = oy + p[1] * s;
            if (downFree) fill(g, px0, py0 + s, px0 + s, py0 + 2 * s, 0x000000, .55f);
            fill(g, px0, py0, px0 + s, py0 + s, upFree ? top : base, 1);
        }
    }
}
