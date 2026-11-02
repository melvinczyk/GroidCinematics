package com.groid.cinematics.added.abyssal.client.gui;

import com.groid.cinematics.added.abyssal.config.AbyssalConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentContents;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.client.event.CustomizeGuiOverlayEvent;

public final class AbyssalBossHud {
    private static final String BOSS_NAME_KEY = "entity.groidcinematics.abyssal_corrupter";
    private static final ResourceLocation BACKGROUND_TEXTURE = new ResourceLocation("groidcinematics", "textures/abyssal/gui/boss_bar_background.png");
    private static final ResourceLocation CORE_TEXTURE = new ResourceLocation("groidcinematics", "textures/abyssal/gui/boss_bar_core.png");
    private static final ResourceLocation PROGRESS_TEXTURE = new ResourceLocation("groidcinematics", "textures/abyssal/gui/boss_bar_progress.png");
    private static final ResourceLocation FLOW_TEXTURE = new ResourceLocation("groidcinematics", "textures/abyssal/gui/boss_bar_flow.png");
    private static final int FRAME_WIDTH = 214;
    private static final int FRAME_HEIGHT = 24;
    private static final int BAR_X_OFFSET = 16;
    private static final int BAR_Y_OFFSET = 15;
    private static final int BAR_WIDTH = 182;
    private static final int BAR_HEIGHT = 5;
    private static final int CORE_X_OFFSET = 97;
    private static final int CORE_Y_OFFSET = 1;
    private static final int CORE_WIDTH = 20;
    private static final int CORE_HEIGHT = 12;
    private static final int FLOW_TILE_WIDTH = 48;
    private static final int TITLE_COLOR = 14279390;
    private static final int TITLE_SHADOW = 725012;

    private AbyssalBossHud() {
    }

    public static void render(CustomizeGuiOverlayEvent.BossEventProgress event) {
        LerpingBossEvent bossEvent = event.getBossEvent();
        if (!AbyssalBossHud.isAbyssalBoss(bossEvent)) {
            return;
        }
        event.setCanceled(true);
        event.setIncrement(20);
        GuiGraphics guiGraphics = event.getGuiGraphics();
        int maxX = Math.max(4, guiGraphics.guiWidth() - 214 - 4);
        int frameX = Mth.clamp((int)(event.getX() - 16), (int)4, (int)maxX);
        int frameY = Math.max(0, event.getY() - 15);
        AbyssalBossHud.renderBar(guiGraphics, bossEvent, frameX, frameY, event.getY(), AbyssalBossHud.getAnimationTime(event));
    }

    private static void renderBar(GuiGraphics guiGraphics, LerpingBossEvent bossEvent, int frameX, int frameY, int vanillaBarY, float animTime) {
        int barX = frameX + 16;
        int barY = frameY + 15;
        float progress = Mth.clamp((float)bossEvent.getProgress(), (float)0.0f, (float)1.0f);
        int progressWidth = Mth.floor((float)(progress * 182.0f));
        float danger = 1.0f - progress;
        boolean phaseTwo = progress <= 0.6f && (Boolean)AbyssalConfig.CLIENT.phaseTwoHudTint.get() != false;
        float pulse = 0.52f + 0.48f * (float)Math.sin(animTime * (0.11f + danger * 0.05f));
        int coreX = frameX + 97;
        int coreY = frameY + 1 + Mth.floor((float)((float)Math.sin(animTime * 0.07f) * (0.7f + danger * 0.35f)));
        guiGraphics.blit(BACKGROUND_TEXTURE, frameX, frameY, 0.0f, 0.0f, 214, 24, 214, 24);
        AbyssalBossHud.renderBarBreath(guiGraphics, barX, barY, pulse, danger);
        if (phaseTwo) {
            AbyssalBossHud.renderPhaseTwoFrame(guiGraphics, frameX, frameY, pulse, danger);
        }
        if (progressWidth > 0) {
            guiGraphics.blit(PROGRESS_TEXTURE, barX, barY, progressWidth, 5, 0.0f, 0.0f, progressWidth, 5, 182, 5);
            AbyssalBossHud.renderFlow(guiGraphics, barX, barY, progressWidth, animTime, danger);
            AbyssalBossHud.renderCorruptionTint(guiGraphics, barX, barY, progressWidth, pulse, danger);
            if (phaseTwo) {
                AbyssalBossHud.renderPhaseTwoBlood(guiGraphics, barX, barY, progressWidth, pulse);
            }
            AbyssalBossHud.renderFrontEdge(guiGraphics, barX + progressWidth - 1, barY, pulse, danger);
        }
        AbyssalBossHud.renderCoreAura(guiGraphics, coreX + 10, coreY + 6, pulse, danger);
        guiGraphics.blit(CORE_TEXTURE, coreX, coreY, 0.0f, 0.0f, 20, 12, 20, 12);
        if (phaseTwo) {
            guiGraphics.fill(coreX + 7, coreY + 3, coreX + 13, coreY + 10, AbyssalBossHud.argb(22 + Mth.floor((float)(18.0f * pulse)), 188, 34, 58));
        }
        int titleX = frameX + 107;
        int titleY = Math.max(1, vanillaBarY - 9);
        int titleColor = phaseTwo ? 15974592 : 14279390;
        guiGraphics.drawCenteredString(Minecraft.getInstance().font, bossEvent.getName(), titleX, titleY + 1, 725012);
        guiGraphics.drawCenteredString(Minecraft.getInstance().font, bossEvent.getName(), titleX, titleY, titleColor);
    }

    private static void renderBarBreath(GuiGraphics guiGraphics, int barX, int barY, float pulse, float danger) {
        int topLine = AbyssalBossHud.argb(8 + Mth.floor((float)(10.0f * pulse)), 60, 112, 104);
        int topAccent = AbyssalBossHud.argb(16 + Mth.floor((float)(18.0f * pulse)), 104, 162, 150);
        int bottomLine = AbyssalBossHud.argb(10 + Mth.floor((float)(14.0f * danger)), 82, 34, 56);
        guiGraphics.fill(barX + 12, barY - 2, barX + 182 - 12, barY - 1, topLine);
        guiGraphics.fill(barX + 30, barY - 3, barX + 42, barY - 2, topAccent);
        guiGraphics.fill(barX + 182 - 42, barY - 3, barX + 182 - 30, barY - 2, topAccent);
        guiGraphics.fill(barX + 24, barY + 5 + 1, barX + 182 - 24, barY + 5 + 2, bottomLine);
    }

    private static void renderFlow(GuiGraphics guiGraphics, int barX, int barY, int progressWidth, float animTime, float danger) {
        int scroll = Mth.floor((float)(animTime * (0.85f + danger * 1.2f))) % 48;
        guiGraphics.enableScissor(barX, barY, barX + progressWidth, barY + 5);
        guiGraphics.setColor(0.7f, 0.84f, 0.81f, 0.18f + 0.1f * danger);
        for (int drawX = barX - scroll; drawX < barX + progressWidth; drawX += 48) {
            guiGraphics.blit(FLOW_TEXTURE, drawX, barY, 48, 5, 0.0f, 0.0f, 48, 5, 48, 5);
        }
        guiGraphics.setColor(1.0f, 1.0f, 1.0f, 1.0f);
        guiGraphics.disableScissor();
    }

    private static void renderCorruptionTint(GuiGraphics guiGraphics, int barX, int barY, int progressWidth, float pulse, float danger) {
        if (progressWidth <= 2) {
            return;
        }
        int upperColor = AbyssalBossHud.argb(10 + Mth.floor((float)(12.0f * pulse)), AbyssalBossHud.lerp(38, 66, danger), AbyssalBossHud.lerp(102, 72, danger), AbyssalBossHud.lerp(94, 82, danger));
        int lowerColor = AbyssalBossHud.argb(14 + Mth.floor((float)(18.0f * danger)), AbyssalBossHud.lerp(52, 104, danger), AbyssalBossHud.lerp(20, 24, danger), AbyssalBossHud.lerp(34, 56, danger));
        guiGraphics.fill(barX + 1, barY + 1, barX + progressWidth - 1, barY + 2, upperColor);
        guiGraphics.fill(barX + 1, barY + 5 - 1, barX + progressWidth - 1, barY + 5, lowerColor);
        int corruption = AbyssalBossHud.argb(18 + Mth.floor((float)(18.0f * danger)), 164, 72, 92);
        for (int x = barX + 6; x < barX + progressWidth - 2; x += 24) {
            guiGraphics.fill(x, barY + 2, x + 1, barY + 3, corruption);
        }
    }

    private static void renderFrontEdge(GuiGraphics guiGraphics, int edgeX, int barY, float pulse, float danger) {
        int outer = AbyssalBossHud.argb(34 + Mth.floor((float)(30.0f * pulse)), AbyssalBossHud.lerp(108, 184, danger), AbyssalBossHud.lerp(146, 86, danger), AbyssalBossHud.lerp(138, 94, danger));
        int inner = AbyssalBossHud.argb(52 + Mth.floor((float)(34.0f * pulse)), AbyssalBossHud.lerp(170, 228, danger), AbyssalBossHud.lerp(188, 124, danger), AbyssalBossHud.lerp(178, 138, danger));
        guiGraphics.fill(edgeX - 1, barY - 1, edgeX + 2, barY + 5 + 1, outer);
        guiGraphics.fill(edgeX, barY, edgeX + 1, barY + 5, inner);
    }

    private static void renderPhaseTwoFrame(GuiGraphics guiGraphics, int frameX, int frameY, float pulse, float danger) {
        int vein = AbyssalBossHud.argb(16 + Mth.floor((float)(18.0f * pulse)), 168, 24, 48);
        int shadow = AbyssalBossHud.argb(18 + Mth.floor((float)(12.0f * danger)), 30, 4, 9);
        for (int x = frameX + 26; x < frameX + 214 - 24; x += 32) {
            guiGraphics.fill(x, frameY + 5, x + 2, frameY + 8, vein);
            guiGraphics.fill(x + 2, frameY + 8, x + 4, frameY + 10, shadow);
            guiGraphics.fill(x + 4, frameY + 10, x + 5, frameY + 14, vein);
        }
        guiGraphics.fill(frameX + 12, frameY + 24 - 3, frameX + 214 - 12, frameY + 24 - 2, shadow);
    }

    private static void renderPhaseTwoBlood(GuiGraphics guiGraphics, int barX, int barY, int progressWidth, float pulse) {
        int red = AbyssalBossHud.argb(22 + Mth.floor((float)(20.0f * pulse)), 196, 38, 58);
        int darkRed = AbyssalBossHud.argb(28 + Mth.floor((float)(16.0f * pulse)), 76, 8, 18);
        for (int x = barX + 10; x < barX + progressWidth - 4; x += 18) {
            guiGraphics.fill(x, barY, x + 2, barY + 5, red);
            guiGraphics.fill(x + 2, barY + 2, x + 5, barY + 5, darkRed);
        }
    }

    private static void renderCoreAura(GuiGraphics guiGraphics, int centerX, int centerY, float pulse, float danger) {
        int outer = AbyssalBossHud.argb(10 + Mth.floor((float)(12.0f * pulse)), AbyssalBossHud.lerp(32, 88, danger), AbyssalBossHud.lerp(56, 48, danger), AbyssalBossHud.lerp(70, 74, danger));
        int inner = AbyssalBossHud.argb(18 + Mth.floor((float)(16.0f * pulse)), AbyssalBossHud.lerp(86, 154, danger), AbyssalBossHud.lerp(92, 78, danger), AbyssalBossHud.lerp(96, 106, danger));
        guiGraphics.fill(centerX - 6, centerY - 2, centerX + 6, centerY + 3, outer);
        guiGraphics.fill(centerX - 3, centerY - 1, centerX + 3, centerY + 2, inner);
    }

    private static float getAnimationTime(CustomizeGuiOverlayEvent.BossEventProgress event) {
        Minecraft minecraft = Minecraft.getInstance();
        float partialTick = event.getPartialTick();
        if (minecraft.player != null) {
            return (float)minecraft.player.tickCount + partialTick;
        }
        if (minecraft.level != null) {
            return (float)minecraft.level.getGameTime() + partialTick;
        }
        return partialTick;
    }

    private static int lerp(int from, int to, float delta) {
        return Mth.floor((float)((float)from + (float)(to - from) * Mth.clamp((float)delta, (float)0.0f, (float)1.0f)));
    }

    private static int argb(int alpha, int red, int green, int blue) {
        return Mth.clamp((int)alpha, (int)0, (int)255) << 24 | Mth.clamp((int)red, (int)0, (int)255) << 16 | Mth.clamp((int)green, (int)0, (int)255) << 8 | Mth.clamp((int)blue, (int)0, (int)255);
    }

    private static boolean isAbyssalBoss(LerpingBossEvent bossEvent) {
        ComponentContents componentContents = bossEvent.getName().getContents();
        if (componentContents instanceof TranslatableContents) {
            TranslatableContents translatable = (TranslatableContents)componentContents;
            return BOSS_NAME_KEY.equals(translatable.getKey());
        }
        return bossEvent.getName().getString().equals(Component.translatable((String)BOSS_NAME_KEY).getString());
    }
}

