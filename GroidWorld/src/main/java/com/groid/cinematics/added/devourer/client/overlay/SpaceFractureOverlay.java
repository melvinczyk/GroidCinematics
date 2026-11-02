package com.groid.cinematics.added.devourer.client.overlay;

import com.groid.cinematics.added.devourer.client.render.Phase2TransitionEffects;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

public final class SpaceFractureOverlay
implements IGuiOverlay {
    public static final SpaceFractureOverlay INSTANCE = new SpaceFractureOverlay();
    private static final long FLASH_HOLD_MS = 120L;
    private static final long FLASH_FADE_MS = 900L;
    private static final float FLASH_PEAK_ALPHA = 0.92f;
    private static final float EDGE_PULSE_ALPHA = 0.1f;
    private static final float EDGE_PULSE_PERIOD_SECONDS = 2.2f;
    private static final float EDGE_FRACTION = 0.12f;
    private static volatile long flashStartMillis = 0L;

    private SpaceFractureOverlay() {
    }

    public static void flash() {
        flashStartMillis = Util.getMillis();
    }

    public void render(ForgeGui gui, GuiGraphics graphics, float partialTick, int screenWidth, int screenHeight) {
        this.renderEdgePulse(graphics, screenWidth, screenHeight);
        this.renderFlash(graphics, screenWidth, screenHeight);
    }

    private void renderEdgePulse(GuiGraphics graphics, int screenWidth, int screenHeight) {
        float grip = Phase2TransitionEffects.ambientIntensity();
        if (grip <= 0.0f) {
            return;
        }
        float time = (float)Util.getMillis() / 1000.0f;
        float pulse = 0.5f + 0.5f * (float)Math.sin((double)time * 2.8559932595432795);
        int alpha = (int)(25.5f * grip * (0.4f + 0.6f * pulse));
        if (alpha < 4) {
            return;
        }
        int edge = (int)((float)Math.min(screenWidth, screenHeight) * 0.12f);
        int color = alpha << 24 | 0x7A22E0;
        graphics.fillGradient(0, 0, screenWidth, edge, color, 0);
        graphics.fillGradient(0, screenHeight - edge, screenWidth, screenHeight, 0, color);
    }

    private void renderFlash(GuiGraphics graphics, int screenWidth, int screenHeight) {
        int alpha;
        long start = flashStartMillis;
        if (start == 0L) {
            return;
        }
        long since = Util.getMillis() - start;
        if (since < 0L || since > 1020L) {
            return;
        }
        float strength = since <= 120L ? 1.0f : 1.0f - (float)(since - 120L) / 900.0f;
        if ((alpha = (int)(234.6f * Mth.clamp((float)(strength *= strength), (float)0.0f, (float)1.0f))) < 4) {
            return;
        }
        graphics.fill(0, 0, screenWidth, screenHeight, alpha << 24 | 0xF4EBFF);
    }
}

