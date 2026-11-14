package com.groid.cinematics.added.warden.client;

import com.groid.cinematics.added.warden.WRConfig;
import com.groid.cinematics.added.warden.entity.AbyssalWarden;
import com.groid.cinematics.added.warden.registry.WREffects;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

public final class ClientFightEffects {
   private static float shakeStrength;
   private static int shakeTime;
   private static int shakeKick;
   private static AbyssalWarden nearbyBoss;
   private static float dazeLevel;
   private static float dazePrev;
   private static final ResourceLocation DAZE = new ResourceLocation("groidcinematics", "textures/misc/wr/sculk_daze.png");

   private static float daze(float partialTick) {
      return Mth.lerp(partialTick, dazePrev, dazeLevel);
   }

   public static void addScreenShake(float strength, int durationTicks) {
      if (shakeTime <= 0 || strength >= shakeStrength) {
         shakeKick = 3;
      }

      shakeStrength = Math.max(shakeStrength, strength);
      shakeTime = Math.max(shakeTime, durationTicks);
   }

   @SubscribeEvent
   public static void onClientTick(TickEvent.ClientTickEvent event) {
      if (event.phase == Phase.END) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.level != null && mc.player != null) {
            if (!mc.isPaused()) {
               if (shakeKick > 0) {
                  --shakeKick;
               }

               if (shakeTime > 0 && --shakeTime == 0) {
                  shakeStrength = 0.0F;
               }

               if (mc.player.tickCount % 10 == 0) {
                  scanForBoss(mc);
               }

               MobEffectInstance daze = mc.player.getEffect((MobEffect)WREffects.SCULK_DAZE.get());
               float target = daze == null ? 0.0F : Math.min(1.0F, (float)daze.getDuration() / 30.0F);
               dazePrev = dazeLevel;
               dazeLevel += Mth.clamp(target - dazeLevel, -0.05F, 0.07F);
            }

         } else {
            nearbyBoss = null;
            shakeTime = 0;
            shakeStrength = 0.0F;
         }
      }
   }

   private static void scanForBoss(Minecraft mc) {
      List<AbyssalWarden> bosses = mc.level.getEntitiesOfClass(AbyssalWarden.class, (new AABB(mc.player.blockPosition())).inflate(48.0D), (b) -> b.isAlive() && !b.isDeadOrDying());
      nearbyBoss = (AbyssalWarden)bosses.stream().min(Comparator.comparingDouble((b) -> b.distanceToSqr(mc.player))).orElse(null);

   }

   @SubscribeEvent
   public static void onComputeCameraAngles(ViewportEvent.ComputeCameraAngles event) {
      if (shakeTime > 0 && WRConfig.enableScreenShake.get()) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.player != null) {
            float time = (float)mc.player.tickCount + (float)event.getPartialTick();
            float envelope = Math.min(1.0F, (float)shakeTime / 8.0F);
            float intensity = 3.0F * shakeStrength * envelope * (float)((Double)WRConfig.screenShakeIntensity.get()).doubleValue();
            float kick = shakeKick > 0 ? (float)shakeKick * shakeStrength * 2.5F : 0.0F;
            event.setPitch(event.getPitch() + Mth.sin(time * 3.1F) * intensity + kick);
            event.setYaw(event.getYaw() + Mth.cos(time * 2.6F) * intensity);
            event.setRoll(event.getRoll() + Mth.sin(time * 3.7F) * intensity * 0.6F);
         }
      }
   }

   @SubscribeEvent
   public static void onRenderFog(ViewportEvent.RenderFog event) {
      float d = daze((float)event.getPartialTick());
      boolean boss = nearbyBoss != null && WRConfig.enableFogEffect.get();
      if (boss || !(d < 0.01F)) {
         event.scaleFarPlaneDistance((boss ? 0.6F : 1.0F) * (1.0F - 0.45F * d));
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onRenderGui(RenderGuiEvent.Post event) {
      float d = daze(event.getPartialTick());
      if (!(d < 0.01F)) {
         GuiGraphics g = event.getGuiGraphics();
         int w = g.guiWidth();
         int h = g.guiHeight();
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         g.setColor(1.0F, 1.0F, 1.0F, 0.85F * d);
         g.blit(DAZE, 0, 0, 0, 0.0F, 0.0F, w, h, w, h);
         g.setColor(1.0F, 1.0F, 1.0F, 1.0F);
         RenderSystem.disableBlend();
      }
   }

   private ClientFightEffects() {
   }
}
