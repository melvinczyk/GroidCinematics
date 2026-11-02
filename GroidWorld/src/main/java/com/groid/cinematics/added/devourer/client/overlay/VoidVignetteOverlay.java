package com.groid.cinematics.added.devourer.client.overlay;

import com.groid.cinematics.added.devourer.DogConfig;
import com.groid.cinematics.added.devourer.client.atmosphere.DogAtmosphere;
import com.groid.cinematics.added.devourer.client.sound.DogMusicAnalysis;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

public final class VoidVignetteOverlay
implements IGuiOverlay {
    public static final VoidVignetteOverlay INSTANCE = new VoidVignetteOverlay();
    private static final float BASE_ALPHA = 0.36f;
    private static final float BREATH_DEPTH = 0.08f;
    private static final float BEAT_DEPTH = 0.09f;
    private static final float BEAT_REACH = 0.12f;
    private static final float BREATH_PERIOD_SECONDS = 3.4f;
    private static final float LASER_BOOST = 0.45f;
    private static final float LASER_PULSE = 0.06f;
    private static final float ENRAGE_BOOST = 0.08f;
    private static final float SWAP_KICK = 0.3f;
    private static final float EDGE_FRACTION = 0.28f;
    private static final int SIDE_STRIPS = 8;

    private VoidVignetteOverlay() {
    }

    public void render(ForgeGui gui, GuiGraphics graphics, float partialTick, int screenWidth, int screenHeight) {
        int stripAlpha;
        float punch;
        if (!((Boolean)DogConfig.CLIENT.voidVignetteEnabled.get()).booleanValue()) {
            return;
        }
        float intensity = DogAtmosphere.getIntensity() * ((Double)DogConfig.CLIENT.voidVignetteIntensity.get()).floatValue();
        if (intensity <= 0.0f) {
            return;
        }
        float time = (float)Util.getMillis() / 1000.0f;
        boolean phase2 = DogAtmosphere.isPhaseTwo();
        float period = phase2 ? 2.2f : 3.4f;
        float breath = DogMusicAnalysis.breath(DogMusicAnalysis.Band.TREBLE, period) * 2.0f - 1.0f;
        float strength = 0.36f + 0.08f * breath + 0.09f * (punch = DogMusicAnalysis.punch(DogMusicAnalysis.Band.TREBLE, period)) + (phase2 ? 0.1f : 0.0f) + (DogAtmosphere.isLaserPhase() ? 0.45f + 0.06f * (float)Math.sin(time * 5.0f) : 0.0f) + (DogAtmosphere.isEnraged() ? 0.08f : 0.0f) + DogAtmosphere.getSwapFlash() * 0.3f;
        int alpha = (int)(Mth.clamp((float)(strength * intensity), (float)0.0f, (float)0.92f) * 255.0f);
        if (alpha < 4) {
            return;
        }
        int tint = DogAtmosphere.getNebulaColor();
        int rgb = (tint >> 16 & 0xFF) / 5 << 16 | (tint >> 8 & 0xFF) / 5 << 8 | (tint & 0xFF) / 5;
        if (phase2) {
            rgb = DogAtmosphere.blendRgb(rgb, 1180170, 0.5f);
            if (DogAtmosphere.getBossHealthFraction() < 0.3f) {
                rgb = DogAtmosphere.blendRgb(rgb, 3803144, 0.5f);
            }
        }
        float reach = 0.28f * (phase2 ? 1.25f + 0.04f * breath : 1.0f) * (1.0f + 0.12f * punch);
        int edge = (int)((float)Math.min(screenWidth, screenHeight) * reach);
        int solid = alpha << 24 | rgb;
        int clear = rgb;
        graphics.fillGradient(0, 0, screenWidth, edge, solid, clear);
        graphics.fillGradient(0, screenHeight - edge, screenWidth, screenHeight, clear, solid);
        int stripWidth = Math.max(1, edge / 8);
        for (int i = 0; i < 8 && (stripAlpha = (int)((float)alpha * (1.0f - ((float)i + 0.5f) / 8.0f))) >= 4; ++i) {
            int color = stripAlpha << 24 | rgb;
            graphics.fill(i * stripWidth, 0, (i + 1) * stripWidth, screenHeight, color);
            graphics.fill(screenWidth - (i + 1) * stripWidth, 0, screenWidth - i * stripWidth, screenHeight, color);
        }
    }
}

