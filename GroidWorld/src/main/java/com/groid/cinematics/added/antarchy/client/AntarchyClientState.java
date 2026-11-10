package com.groid.cinematics.added.antarchy.client;

import com.groid.cinematics.added.antarchy.lib.shake.client.CameraShake;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/** GROID: the client side of the ported mobs' packets: the King's judgment flash (KingJudgmentFlashClientState and its HUD) and the beetle's impact shake. */
public final class AntarchyClientState {
   private static int flashTicks;
   private static int flashDuration;
   private static int shakeTicks;

   private AntarchyClientState() {
   }

   public static void flash(int ticks) {
      int duration = Math.max(0, ticks);
      if (duration >= flashTicks) {
         flashTicks = duration;
         flashDuration = duration;
      }
   }

   public static void impactShake(int ticks) {
      shakeTicks = Math.max(shakeTicks, ticks);
   }

   public static void tick() {
      if (flashTicks > 0) --flashTicks;
      if (shakeTicks > 0) --shakeTicks;
   }

   static {
      CameraShake.addStrengthSource(cameraPos -> (float)shakeTicks / 25.0F * 2.0F);
   }

   public static void init() {
   }

   public static void renderFlash(GuiGraphics g) {
      if (flashTicks <= 0 || flashDuration <= 0) return;
      float remaining = (float)flashTicks / (float)flashDuration;
      int alpha = Math.round(Math.min(0.92F, 0.92F * remaining * remaining) * 255.0F);
      if (alpha > 0) g.fill(0, 0, g.guiWidth(), g.guiHeight(), alpha << 24 | 0xFFFFFF);
   }

   public static void clear() {
      flashTicks = flashDuration = shakeTicks = 0;
      if (Minecraft.getInstance().level == null) CameraShake.clear();
   }
}
