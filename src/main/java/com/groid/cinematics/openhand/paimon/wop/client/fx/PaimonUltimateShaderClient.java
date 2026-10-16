// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.client.fx;

import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.TickEvent.Phase;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;

// GROID: registered by WopBoot (only with GeckoLib), not by this annotation
public final class PaimonUltimateShaderClient {
   private static final ResourceLocation EDICT = new ResourceLocation("groidcinematics", "shaders/post/paimon_monochrome_edict.json");
   private static final ResourceLocation LAST_GARDEN = new ResourceLocation("groidcinematics", "shaders/post/paimon_last_garden.json");
   private static PaimonUltimateShaderClient.Mode mode = PaimonUltimateShaderClient.Mode.NONE;
   private static UUID owner;
   private static int ticks;
   private static boolean loaded;
   private static boolean failed;

   private PaimonUltimateShaderClient() {
   }

   public static void activate(UUID boss, PaimonUltimateShaderClient.Mode wanted, int duration) {
      if (wanted != PaimonUltimateShaderClient.Mode.NONE && duration > 0) {
         if (owner == null || !owner.equals(boss) || mode != wanted) {
            disable(Minecraft.getInstance());
            owner = boss;
            mode = wanted;
            failed = false;
         }

         ticks = Math.max(ticks, duration);
      }
   }

   public static void stopOwner(UUID boss) {
      if (owner != null && owner.equals(boss)) {
         clear();
      }

   }

   @SubscribeEvent
   public static void tick(TickEvent.ClientTickEvent event) {
      if (event.phase == Phase.END) {
         Minecraft mc = Minecraft.getInstance();
         if (mc.level != null && mc.player != null) {
            if (ticks > 0 && mode != PaimonUltimateShaderClient.Mode.NONE) {
               --ticks;
               if (!loaded && !failed) {
                  enable(mc);
               }

            } else {
               disable(mc);
               owner = null;
               mode = PaimonUltimateShaderClient.Mode.NONE;
               ticks = 0;
               failed = false;
            }
         } else {
            clear();
         }
      }
   }

   private static void enable(Minecraft mc) {
      ResourceLocation post = mode == PaimonUltimateShaderClient.Mode.LAST_GARDEN ? LAST_GARDEN : EDICT;
      String programName = mode == PaimonUltimateShaderClient.Mode.LAST_GARDEN ? "paimon_last_garden" : "paimon_monochrome_edict";
      ResourceLocation program = new ResourceLocation("groidcinematics", "shaders/program/" + programName + ".json");
      ResourceLocation fragment = new ResourceLocation("groidcinematics", "shaders/program/" + programName + ".fsh");
      if (!mc.getResourceManager().getResource(post).isEmpty() && !mc.getResourceManager().getResource(program).isEmpty() && !mc.getResourceManager().getResource(fragment).isEmpty()) {
         try {
            if (mc.gameRenderer.currentEffect() != null) {
               mc.gameRenderer.shutdownEffect();
            }

            mc.gameRenderer.loadEffect(post);
            loaded = mc.gameRenderer.currentEffect() != null;
            if (!loaded) {
               failed = true;
            }
         } catch (Throwable var6) {
            loaded = false;
            failed = true;
         }

      } else {
         failed = true;
      }
   }

   private static void disable(Minecraft mc) {
      if (loaded) {
         try {
            mc.gameRenderer.shutdownEffect();
         } catch (Throwable var2) {
         }

         loaded = false;
      }
   }

   public static void clear() {
      disable(Minecraft.getInstance());
      mode = PaimonUltimateShaderClient.Mode.NONE;
      owner = null;
      ticks = 0;
      failed = false;
   }

   public static enum Mode {
      NONE,
      EDICT,
      LAST_GARDEN;

      // $FF: synthetic method
      private static PaimonUltimateShaderClient.Mode[] $values() {
         return new PaimonUltimateShaderClient.Mode[]{NONE, EDICT, LAST_GARDEN};
      }
   }
}
