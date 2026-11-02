package com.groid.cinematics.added.soulslike.melkor.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.groid.cinematics.added.soulslike.melkor.entity.MelkorEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

public final class MelkorTimeSkipOverlay {
    private static final ResourceLocation FRAME_1 = com.groid.cinematics.added.soulslike.SoulsLikeBoot.res("textures/gui/timeskip/frame_1.png");
    private static final ResourceLocation FRAME_2 = com.groid.cinematics.added.soulslike.SoulsLikeBoot.res("textures/gui/timeskip/frame_2.png");
    private static final double RANGE = 100.0;
    private static final int FLASH_TICKS = 2;
    private static int flashTicks;

    private MelkorTimeSkipOverlay() {
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (flashTicks > 0) {
            --flashTicks;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            return;
        }
        for (Entity entity : mc.level.entitiesForRendering()) {
            MelkorEntity boss;
            if (!(entity instanceof MelkorEntity) || !(boss = (MelkorEntity)entity).consumeSkipFlash() || !((double)boss.distanceTo((Entity)mc.player) <= 100.0)) continue;
            flashTicks = 2;
        }
    }

    @SubscribeEvent
    public static void onRenderOverlay(RenderGuiOverlayEvent.Post event) {
        if (flashTicks <= 0) {
            return;
        }
        GuiGraphics graphics = event.getGuiGraphics();
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        graphics.blit(flashTicks > 1 ? FRAME_1 : FRAME_2, 0, 0, 0, 0.0f, 0.0f, width, height, width, height);
        RenderSystem.disableBlend();
    }
}

