// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.client;

import com.groid.cinematics.openhand.paimon.wop.client.fx.PaimonArenaClient;
import com.groid.cinematics.openhand.paimon.wop.client.fx.PaimonCameraShakeClient;
import com.groid.cinematics.openhand.paimon.wop.client.fx.PaimonVfxClient;
import com.groid.cinematics.openhand.paimon.wop.client.ui.PaimonDialogueClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

// GROID: registered by WopBoot (only with GeckoLib), not by this annotation
public final class PaimonClientEvents {
   private static ClientLevel world;

   private PaimonClientEvents() {
   }

   public static void ensureWorld() {
      ClientLevel next = Minecraft.getInstance().level;
      if (world != next) {
         world = next;
         PaimonVfxClient.clear();
         PaimonArenaClient.clear();
         PaimonCameraShakeClient.clear();
         PaimonDialogueClient.clear();
         PaimonClientClock.reset();
      }

   }

   @SubscribeEvent
   public static void tick(TickEvent.ClientTickEvent event) {
      if (event.phase == Phase.END) {
         ensureWorld();
         PaimonClientClock.now();
         PaimonArenaClient.tick();
         com.groid.cinematics.openhand.paimon.client.PaimonMusic.tick();   // GROID: his fight music
      }
   }

   @SubscribeEvent
   public static void world(RenderLevelStageEvent event) {
      ensureWorld();
      PaimonArenaClient.render(event);
      PaimonVfxClient.render(event);
   }

   @SubscribeEvent
   public static void camera(ViewportEvent.ComputeCameraAngles event) {
      PaimonCameraShakeClient.camera(event);
   }

   @SubscribeEvent
   public static void fog(ViewportEvent.ComputeFogColor event) {
      PaimonArenaClient.fog(event);
   }

   @SubscribeEvent
   public static void gui(RenderGuiEvent.Post event) {
      PaimonArenaClient.overlay(event.getGuiGraphics());
   }
}
