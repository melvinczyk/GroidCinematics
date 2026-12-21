package com.groid.cine.client;

import net.minecraft.client.gui.GuiGraphics;

/**
 * A shot's grade, drawn over the frame from a script's {@code hud} (BBS2 keys post filters per shot with envelopes; these are the cheap
 * ones a GUI pass can do): a vignette (the edges darkened, the eye pulled in) and a wash of colour (warm for a memory, cold for dread).
 * {@code strength} 0..1, from an {@link com.groid.cine.perform.Envelope} so a grade eases in for one shot and out again.
 */
public final class Grade {
    private Grade() {}

    /** The edges darkened toward {@code color} (0xRRGGBB), {@code strength} 0..1 (~0.35 a mood, ~0.7 tunnel vision). */
    public static void vignette(GuiGraphics g, int w, int h, float strength, int color) {
        if (strength <= 0.004F) return;
        int rgb = color & 0xFFFFFF, bands = 12;
        float s = Math.min(1F, strength);
        // soft bands in from each edge, the outermost darkest (quadratic falloff)
        for (int i = 0; i < bands; i++) {
            float k = 1F - i / (float) bands;
            int a = (int) (k * k * s * 120) << 24 | rgb;
            int bx = (int) (w * 0.22F * (i + 1) / bands), by = (int) (h * 0.22F * (i + 1) / bands);
            int px = (int) (w * 0.22F * i / bands), py = (int) (h * 0.22F * i / bands);
            g.fill(px, py, w - px, by, a);
            g.fill(px, h - by, w - px, h - py, a);
            g.fill(px, by, bx, h - by, a);
            g.fill(w - bx, by, w - px, h - by, a);
        }
    }

    /** A wash of {@code color} over the whole frame, {@code strength} 0..1 (~0.12 a tint you feel more than see). */
    public static void wash(GuiGraphics g, int w, int h, float strength, int color) {
        if (strength <= 0.004F) return;
        g.fill(0, 0, w, h, (int) (Math.min(1F, strength) * 255) << 24 | (color & 0xFFFFFF));
    }
}
