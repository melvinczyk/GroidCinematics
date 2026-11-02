package com.groid.cinematics.added.devourer.client.overlay;

import com.mojang.blaze3d.systems.RenderSystem;
import com.groid.cinematics.added.devourer.DogConfig;
import com.groid.cinematics.added.devourer.registry.ModEffects;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

public final class CosmicFlameHudOverlay
implements IGuiOverlay {
    public static final CosmicFlameHudOverlay INSTANCE = new CosmicFlameHudOverlay();
    private static final ResourceLocation TEXTURE = new ResourceLocation("groidcinematics", "textures/devourer/gui/cosmic_flame_hud.png");
    private static final int TEX_W = 384;
    private static final int FRAME_H = 64;
    private static final int FRAMES = 30;
    private static final int TEX_H = 1920;
    private static final float FPS = 30.0f;

    private CosmicFlameHudOverlay() {
    }

    public void render(ForgeGui gui, GuiGraphics graphics, float partialTick, int screenWidth, int screenHeight) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui) {
            return;
        }
        MobEffectInstance effect = minecraft.player.getEffect((MobEffect)ModEffects.COSMIC_FLAME.get());
        if (effect == null) {
            return;
        }
        float time = (float)Util.getMillis() / 1000.0f;
        float remaining = Mth.clamp((float)((float)effect.getDuration() / 20.0f), (float)0.25f, (float)1.0f);
        float amplifier = 1.0f + (float)effect.getAmplifier() * 0.2f;
        float beat = CosmicFlameHudOverlay.damageBeat(effect.getDuration());
        float strength = Mth.clamp((float)((0.68f + beat * 0.32f) * remaining), (float)0.0f, (float)1.0f);
        float alpha = Mth.clamp((float)strength, (float)0.0f, (float)1.0f);
        int frame = (int)(time * 30.0f) % 30;
        int bandHeight = (int)((float)screenHeight * (0.26f + 0.04f * beat) * amplifier);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor((float)1.0f, (float)1.0f, (float)1.0f, (float)alpha);
        graphics.blit(TEXTURE, 0, screenHeight - bandHeight, screenWidth, bandHeight, 0.0f, (float)(frame * 64), 384, 64, 384, 1920);
        RenderSystem.setShaderColor((float)1.0f, (float)1.0f, (float)1.0f, (float)1.0f);
        RenderSystem.disableBlend();
    }

    private static float damageBeat(int duration) {
        int interval = Math.max(1, (Integer)DogConfig.COMMON.cosmicFlameProcIntervalTicks.get());
        int since = Math.floorMod(duration, interval);
        return (float)Math.pow(1.0f - (float)since / (float)interval, 2.2f);
    }
}

