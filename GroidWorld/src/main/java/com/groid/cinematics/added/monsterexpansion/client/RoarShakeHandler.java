package com.groid.cinematics.added.monsterexpansion.client;

import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.Phase;

public class RoarShakeHandler {
   private static int shakeTicks = 0;
   private static int shakeDuration = 0;
   private static float shakeIntensity = 0.0F;
   private static ShakeEasing shakeEasing = ShakeEasing.CONSTANT;

   public RoarShakeHandler() {
   }

   public static void startShake(int duration, float intensity, ShakeEasing easing) {
      shakeDuration = duration;
      shakeTicks = duration;
      shakeIntensity = intensity;
      shakeEasing = easing;
   }

   public static void startShake(int duration, float intensity) {
      startShake(duration, intensity, ShakeEasing.CONSTANT);
   }

   public static void onClientTick(TickEvent.ClientTickEvent event) {
      if (event.phase == Phase.END && shakeTicks > 0) {
         --shakeTicks;
      }

   }

   public static void onRenderCamera(ViewportEvent.ComputeCameraAngles event) {
      if (shakeTicks > 0 && shakeDuration > 0) {
         float progress = 1.0F - (float)shakeTicks / (float)shakeDuration;
         float effectiveIntensity = shakeIntensity * shakeEasing.apply(progress);
         float shakeX = (float)(Math.random() - 0.5D) * effectiveIntensity;
         float shakeY = (float)(Math.random() - 0.5D) * effectiveIntensity;
         float shakeZ = (float)(Math.random() - 0.5D) * effectiveIntensity;
         event.setPitch(event.getPitch() + shakeX);
         event.setYaw(event.getYaw() + shakeY);
         event.setRoll(event.getRoll() + shakeZ);
      }

   }
}
