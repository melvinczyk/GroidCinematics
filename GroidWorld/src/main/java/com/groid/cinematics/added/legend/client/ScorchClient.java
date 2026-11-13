package com.groid.cinematics.added.legend.client;

import com.groid.cinematics.added.legend.LbEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

@EventBusSubscriber(
   modid = "groidcinematics",
   value = {Dist.CLIENT}
)
public final class ScorchClient {
   private ScorchClient() {
   }

   @SubscribeEvent
   public static void onRenderOverlay(RenderGuiOverlayEvent.Post event) {
      if (event.getOverlay().id().equals(VanillaGuiOverlay.VIGNETTE.id())) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.player != null && mc.options.getCameraType().isFirstPerson()) {
            MobEffectInstance scorch = mc.player.getEffect((MobEffect)LbEffects.SCORCH.get());
            if (scorch != null) {
               draw(event.getGuiGraphics(), scorch, (float)mc.player.tickCount + event.getPartialTick());
            }

         }
      }
   }

   private static void draw(GuiGraphics graphics, MobEffectInstance scorch, float time) {
      int width = graphics.guiWidth();
      int height = graphics.guiHeight();
      float strength = Math.min(1.0F, (float)scorch.getDuration() / 20.0F) * (0.8F + 0.2F * Mth.sin(time * 0.25F));
      int bottom = (int)((float)height * 0.32F);
      int clear = 16738842;
      int glow = argb(strength * 0.3F, 16747038);
      graphics.fillGradient(0, height - bottom, width, height - bottom / 3, clear, glow);
      graphics.fillGradient(0, height - bottom / 3, width, height, glow, argb(strength * 0.55F, 14170122));
      graphics.fillGradient(0, 0, width, (int)((float)height * 0.16F), argb(strength * 0.35F, 12070922), clear);
   }

   private static int argb(float alpha, int rgb) {
      return (int)(Mth.clamp(alpha, 0.0F, 1.0F) * 255.0F) << 24 | rgb;
   }
}
