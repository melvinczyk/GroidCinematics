// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.client.fx;

import com.groid.cinematics.openhand.paimon.wop.client.fx.movement.PaimonArenaAuroraVfxClient;
import com.groid.cinematics.openhand.paimon.wop.client.fx.movement.PaimonArenaRisingOrbsVfxClient;
import com.groid.cinematics.openhand.paimon.wop.client.fx.movement.PaimonAwakeningVfxClient;
import com.groid.cinematics.openhand.paimon.wop.client.fx.movement.PaimonTeleportCubeVfxClient;
import com.groid.cinematics.openhand.paimon.wop.client.fx.moves.BlackSunCollapseVfxClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent.Stage;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;

// GROID: registered by WopBoot (only with GeckoLib), not by this annotation
public final class PaimonAmbientVfxEvents {
   private static ClientLevel lastWorld;

   private PaimonAmbientVfxEvents() {
   }

   @SubscribeEvent
   public static void clientTick(TickEvent.ClientTickEvent event) {
      if (event.phase == Phase.END) {
         ClientLevel world = Minecraft.getInstance().level;
         if (world != lastWorld) {
            lastWorld = world;
            clearAll();
         }

         if (world != null) {
            PaimonAwakeningVfxClient.tick();
            PaimonArenaRisingOrbsVfxClient.tick();
            PaimonArenaAuroraVfxClient.tick();
            BlackSunCollapseVfxClient.tick();
         }
      }
   }

   @SubscribeEvent
   public static void render(RenderLevelStageEvent event) {
      if (event.getStage() == Stage.AFTER_PARTICLES) {
         PaimonAwakeningVfxClient.render(event);
         PaimonArenaRisingOrbsVfxClient.render(event);
         PaimonArenaAuroraVfxClient.render(event);
         BlackSunCollapseVfxClient.renderPersistent(event);
      }
   }

   public static void clearAll() {
      PaimonTeleportCubeVfxClient.clear();
      PaimonAwakeningVfxClient.clear();
      PaimonArenaRisingOrbsVfxClient.clear();
      PaimonArenaAuroraVfxClient.clear();
      BlackSunCollapseVfxClient.clear();
   }
}
