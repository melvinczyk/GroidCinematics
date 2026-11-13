package com.groid.cinematics.added.ember.client.screens;

import com.mojang.blaze3d.platform.GlStateManager.DestFactor;
import com.mojang.blaze3d.platform.GlStateManager.SourceFactor;
import com.mojang.blaze3d.systems.RenderSystem;
import com.groid.cinematics.added.ember.EiMobEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber({Dist.CLIENT})
public class CryoEffectOverlayOverlay {
   private static float currentAlpha = 0.0F;

   @SubscribeEvent(
      priority = EventPriority.HIGH
   )
   public static void eventHandler(RenderGuiEvent.Pre event) {
      Player entity = Minecraft.getInstance().player;
      if (entity != null) {
         int w = event.getWindow().getGuiScaledWidth();
         int h = event.getWindow().getGuiScaledHeight();
         boolean hasCryo = false;
         int duration = 0;
         MobEffectInstance effectInstance = entity.getEffect((MobEffect)EiMobEffects.CRYO_EFFECT.get());
         if (effectInstance != null) {
            hasCryo = true;
            duration = effectInstance.getDuration();
         }

         if (hasCryo) {
            if (duration <= 20) {
               currentAlpha = (float)duration / 20.0F;
            } else {
               currentAlpha = Math.min(1.0F, currentAlpha + 0.05F);
            }
         } else {
            currentAlpha = 0.0F;
         }

         if (!(currentAlpha <= 0.01F)) {
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            RenderSystem.enableBlend();
            RenderSystem.setShader(GameRenderer::getPositionTexShader);
            RenderSystem.blendFuncSeparate(SourceFactor.SRC_ALPHA, DestFactor.ONE_MINUS_SRC_ALPHA, SourceFactor.ONE, DestFactor.ZERO);
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, currentAlpha);
            event.getGuiGraphics().blit(new ResourceLocation("ember_and_icicle:textures/screens/cryoscreeneffect.png"), 0, 0, 0.0F, 0.0F, w, h, w, h);
            RenderSystem.depthMask(true);
            RenderSystem.defaultBlendFunc();
            RenderSystem.enableDepthTest();
            RenderSystem.disableBlend();
            RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         }
      }
   }
}
