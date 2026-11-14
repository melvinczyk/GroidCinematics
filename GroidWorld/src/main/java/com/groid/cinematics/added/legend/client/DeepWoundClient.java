package com.groid.cinematics.added.legend.client;

import com.groid.cinematics.added.legend.LbEffects;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;

public final class DeepWoundClient {
   private static final ResourceLocation CRACK = new ResourceLocation("groidcinematics", "textures/lb/gui/deep_wound_heart.png");

   private DeepWoundClient() {
   }

   public static void crackHeart(GuiGraphics graphics, int x, int y, boolean half) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null && mc.player.hasEffect((MobEffect)LbEffects.DEEP_WOUND.get())) {
         RenderSystem.enableBlend();
         graphics.blit(CRACK, x, y, 0.0F, 0.0F, half ? 5 : 9, 9, 9, 9);
         RenderSystem.disableBlend();
      }
   }
}
