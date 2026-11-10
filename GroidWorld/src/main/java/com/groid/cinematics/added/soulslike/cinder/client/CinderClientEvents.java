package com.groid.cinematics.added.soulslike.cinder.client;

import com.groid.cinematics.added.soulslike.cinder.CinderRegistry;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;

public final class CinderClientEvents {
   @SubscribeEvent
   public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
      event.registerEntityRenderer((EntityType)CinderRegistry.SOUL_OF_CINDER.get(), OriginalBossRenderer::new);
      event.registerEntityRenderer((EntityType)CinderRegistry.MELKOR.get(), OriginalBossRenderer::new);
      event.registerEntityRenderer((EntityType)CinderRegistry.LOTHRIC.get(), LothricRenderer::new);
      event.registerEntityRenderer((EntityType)CinderRegistry.ABYSS_WATCHER.get(), OriginalBossRenderer::new);
      event.registerEntityRenderer((EntityType)CinderRegistry.RIG.get(), AjRigRenderer::new);
   }
}
