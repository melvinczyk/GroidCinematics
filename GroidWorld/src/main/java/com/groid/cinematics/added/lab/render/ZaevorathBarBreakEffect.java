/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.RenderSystem
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.resources.ResourceLocation
 */
package com.groid.cinematics.added.lab.render;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Random;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

public class ZaevorathBarBreakEffect {
    private static final int SHAKE_DURATION = 15;
    private static final int GLITCH_TRANSITION_DURATION = 25;
    private static final int IMPACT_BURST_TICKS = 4;
    private static int shakeTicks = 0;
    private static int glitchTransitionTicks = 0;
    private static int shakeOffsetX = 0;
    private static int shakeOffsetY = 0;
    private static boolean inTransition = false;
    private static boolean cachedShowLunaThisFrame = false;
    private static boolean hasGlitchSlice = false;
    private static int glitchSliceY = 0;
    private static int glitchSliceShiftX = 0;
    private static int glitchSliceHeight = 0;
    private static boolean hasSecondSlice = false;
    private static int glitchSlice2Y = 0;
    private static int glitchSlice2ShiftX = 0;
    private static int glitchSlice2Height = 0;
    private static final Random RANDOM = new Random();

    public static void triggerBreak() {
        shakeTicks = 15;
        glitchTransitionTicks = 25;
        inTransition = true;
    }

    public static void tick() {
        if (shakeTicks > 0) {
            if (--shakeTicks >= 11) {
                int burstMag = 14 + RANDOM.nextInt(9);
                shakeOffsetX = (RANDOM.nextBoolean() ? 1 : -1) * burstMag;
                shakeOffsetY = (RANDOM.nextBoolean() ? 1 : -1) * (4 + RANDOM.nextInt(6));
            } else {
                float rawProgress = (float)shakeTicks / 11.0f;
                float curve = rawProgress * rawProgress;
                int maxOffset = (int)(13.0f * curve) + 1;
                shakeOffsetX = RANDOM.nextInt(maxOffset * 2 + 1) - maxOffset;
                shakeOffsetY = RANDOM.nextInt(maxOffset * 2 + 1) - maxOffset;
            }
        } else {
            shakeOffsetX = 0;
            shakeOffsetY = 0;
        }
        if (glitchTransitionTicks > 0) {
            float progress;
            float lunaChance = (progress = (float)(--glitchTransitionTicks) / 25.0f) > 0.5f ? (RANDOM.nextBoolean() ? 1.0f : 0.0f) : (progress > 0.2f ? 0.85f : progress * 4.25f);
            boolean bl = cachedShowLunaThisFrame = RANDOM.nextFloat() < lunaChance;
            if (progress > 0.3f && RANDOM.nextFloat() < 0.8f) {
                hasGlitchSlice = true;
                glitchSliceY = RANDOM.nextInt(20);
                glitchSliceShiftX = RANDOM.nextInt(22) - 11;
                glitchSliceHeight = 3 + RANDOM.nextInt(7);
            } else {
                hasGlitchSlice = false;
            }
            if (progress > 0.35f && RANDOM.nextFloat() < 0.6f) {
                hasSecondSlice = true;
                glitchSlice2Y = RANDOM.nextInt(20);
                glitchSlice2ShiftX = RANDOM.nextInt(16) - 8;
                glitchSlice2Height = 2 + RANDOM.nextInt(5);
            } else {
                hasSecondSlice = false;
            }
            if (glitchTransitionTicks == 0) {
                inTransition = false;
                cachedShowLunaThisFrame = false;
                hasGlitchSlice = false;
                hasSecondSlice = false;
            }
        } else {
            cachedShowLunaThisFrame = false;
            hasGlitchSlice = false;
            hasSecondSlice = false;
        }
    }

    public static boolean isShaking() {
        return shakeTicks > 0;
    }

    public static boolean isInTransition() {
        return inTransition;
    }

    public static boolean showLunaThisFrame() {
        return cachedShowLunaThisFrame;
    }

    public static int getShakeX() {
        return shakeOffsetX;
    }

    public static int getShakeY() {
        return shakeOffsetY;
    }

    public static boolean hasGlitchSlice() {
        return hasGlitchSlice;
    }

    public static int getGlitchSliceY() {
        return glitchSliceY;
    }

    public static int getGlitchSliceShiftX() {
        return glitchSliceShiftX;
    }

    public static int getGlitchSliceHeight() {
        return glitchSliceHeight;
    }

    public static boolean hasSecondSlice() {
        return hasSecondSlice;
    }

    public static int getGlitchSlice2Y() {
        return glitchSlice2Y;
    }

    public static int getGlitchSlice2ShiftX() {
        return glitchSlice2ShiftX;
    }

    public static int getGlitchSlice2Height() {
        return glitchSlice2Height;
    }

    public static void applyGlitchSliceOnBar(GuiGraphics guiGraphics, ResourceLocation tex, int barX, int barY, int totalWidth, int barHeight, int texU, int texFillV, int texW, int texH) {
        if (!ZaevorathBarBreakEffect.isInTransition()) {
            return;
        }
        if (ZaevorathBarBreakEffect.isShaking()) {
            int echoShift = ZaevorathBarBreakEffect.getShakeX() > 0 ? -7 : 7;
            RenderSystem.setShaderColor((float)1.0f, (float)1.0f, (float)1.0f, (float)0.35f);
            guiGraphics.blit(tex, barX + echoShift, barY, (float)texU, (float)texFillV, totalWidth, barHeight, texW, texH);
            RenderSystem.setShaderColor((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        }
        if (ZaevorathBarBreakEffect.hasGlitchSlice()) {
            ZaevorathBarBreakEffect.renderBarSlice(guiGraphics, tex, barX, barY, totalWidth, barHeight, texU, texFillV, texW, texH, ZaevorathBarBreakEffect.getGlitchSliceY(), ZaevorathBarBreakEffect.getGlitchSliceShiftX(), ZaevorathBarBreakEffect.getGlitchSliceHeight());
        }
        if (ZaevorathBarBreakEffect.hasSecondSlice()) {
            ZaevorathBarBreakEffect.renderBarSlice(guiGraphics, tex, barX, barY, totalWidth, barHeight, texU, texFillV, texW, texH, ZaevorathBarBreakEffect.getGlitchSlice2Y(), ZaevorathBarBreakEffect.getGlitchSlice2ShiftX(), ZaevorathBarBreakEffect.getGlitchSlice2Height());
        }
    }

    public static void renderBarSlice(GuiGraphics guiGraphics, ResourceLocation tex, int barX, int barY, int totalWidth, int barHeight, int texU, int texFillV, int texW, int texH, int sliceY, int sliceShiftX, int sliceH) {
        int scissorTop = barY + sliceY;
        int scissorBot = scissorTop + sliceH;
        if (scissorTop >= scissorBot) {
            return;
        }
        RenderSystem.enableScissor((int)0, (int)(guiGraphics.guiHeight() - scissorBot), (int)guiGraphics.guiWidth(), (int)(guiGraphics.guiHeight() - scissorTop));
        guiGraphics.blit(tex, barX + sliceShiftX, barY, (float)texU, (float)texFillV, totalWidth, barHeight, texW, texH);
        RenderSystem.disableScissor();
    }
}

