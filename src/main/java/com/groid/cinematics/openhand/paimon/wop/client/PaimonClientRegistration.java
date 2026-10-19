// Ported 1:1 from "Cult of Azazel: Wrath of Paimon" by wal_bos (MIT, see NOTICE-paimon.txt); decompiled and remapped to official names. Changes are marked GROID.
package com.groid.cinematics.openhand.paimon.wop.client;

import com.groid.cinematics.openhand.paimon.wop.PaimonContent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;

// GROID: registered by WopBoot (only with GeckoLib), not by this annotation
public final class PaimonClientRegistration {
   private PaimonClientRegistration() {
   }

   @SubscribeEvent
   public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
      event.registerEntityRenderer(PaimonContent.paimon(), PaimonRenderer::new);
      event.registerEntityRenderer(PaimonContent.paimonEcho(), (c) -> new PaimonRenderer(c, new PaimonModel("paimon_echo")));
   }
}
