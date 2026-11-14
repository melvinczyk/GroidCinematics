/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.systems.RenderSystem
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.effect.MobEffectInstance
 */
package com.groid.cinematics.added.bestiary.beasts.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.groid.cinematics.added.bestiary.beasts.Beasts;
import com.groid.cinematics.added.bestiary.v21.DeltaTracker;
import com.groid.cinematics.added.bestiary.v21.V;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffectInstance;

public final class InkOverlay {
    private static final ResourceLocation TEX = new ResourceLocation("bestiary", "textures/misc/ink_overlay.png");

    private InkOverlay() {
    }

    static void fall(GuiGraphics g, DeltaTracker dt) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        MobEffectInstance f = mc.player.getEffect(V.effect(Beasts.FALL));
        if (f == null) {
            return;
        }
        float left = ((float)f.getDuration() - dt.getGameTimeDeltaPartialTick(false)) / 36.0f;
        int a = (int)(Math.min(1.0f, left) * Math.min(1.0f, (1.0f - left) * 8.0f) * 150.0f);
        if (a <= 0) {
            return;
        }
        int w = g.guiWidth();
        int h = g.guiHeight();
        for (int i = 1; i <= 12; ++i) {
            int bw = w * i / 48;
            int bh = h * i / 48;
            int c = a / 12 << 24 | 0xFFE8B0;
            g.fill(0, 0, w, bh, c);
            g.fill(0, h - bh, w, h, c);
            g.fill(0, bh, bw, h - bh, c);
            g.fill(w - bw, bh, w, h - bh, c);
        }
        g.fill(0, 0, w, h, a / 3 << 24 | 0xFFF4D8);
    }

    static void render(GuiGraphics g, DeltaTracker dt) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return;
        }
        MobEffectInstance ink = mc.player.getEffect(V.effect(Beasts.INKED));
        if (ink == null) {
            return;
        }
        float left = (float)ink.getDuration() - dt.getGameTimeDeltaPartialTick(false);
        float alpha = Math.min(1.0f, left / 30.0f) * (0.4f + 0.38f * Math.min(1.0f, left / 120.0f));
        int w = g.guiWidth();
        int h = g.guiHeight();
        int run = (int)((1.0f - Math.min(1.0f, left / 200.0f)) * (float)h * 0.12f);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask((boolean)false);
        g.setColor(1.0f, 1.0f, 1.0f, alpha);
        g.blit(TEX, 0, run, w, h, 0.0f, 0.0f, 160, 90, 160, 90);
        if (run > 0) {
            g.blit(TEX, 0, run - h, w, h, 0.0f, 0.0f, 160, 90, 160, 90);
        }
        g.setColor(1.0f, 1.0f, 1.0f, 1.0f);
        RenderSystem.depthMask((boolean)true);
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }
}

