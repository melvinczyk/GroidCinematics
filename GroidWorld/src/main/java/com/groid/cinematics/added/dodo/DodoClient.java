package com.groid.cinematics.added.dodo;

import com.groid.cinematics.added.dodo.client.model.CMModelLayers;
import com.groid.cinematics.added.dodo.client.particle.RingParticle;
import com.groid.cinematics.added.dodo.client.render.entity.Cm_Falling_Block_Renderer;
import com.groid.cinematics.added.dodo.client.render.entity.Dead_Horn_Renderer;
import com.groid.cinematics.added.dodo.client.render.entity.RendererNull;
import com.groid.cinematics.added.dodo.init.ModEntities;
import com.groid.cinematics.added.dodo.init.ModParticle;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;

/** GROID: the Dead Horn's client side (the original's ClientProxy and ClientEvent, cut to it): renderers, layer, ring particle, its rider. */
public final class DodoClient {
   private DodoClient() {}

   /** Riders the Dead Horn draws itself (DeadRiderLayer): their own renderer is skipped. */
   private static final Set<UUID> BLOCKED = new HashSet<>();

   static void init(IEventBus modBus) {
      modBus.addListener((EntityRenderersEvent.RegisterRenderers e) -> {
         e.registerEntityRenderer(ModEntities.DEAD_HORN.get(), Dead_Horn_Renderer::new);
         e.registerEntityRenderer(ModEntities.CM_FALLING_BLOCK.get(), Cm_Falling_Block_Renderer::new);
         e.registerEntityRenderer(ModEntities.SCREEN_SHAKE.get(), RendererNull::new);
         e.registerEntityRenderer(ModEntities.WITHERBREATH.get(), RendererNull::new);
      });
      modBus.addListener(CMModelLayers::register);
      modBus.addListener((RegisterParticleProvidersEvent e) -> e.registerSpriteSet(ModParticle.RING.get(), RingParticle.RingFactory::new));
      MinecraftForge.EVENT_BUS.addListener((RenderLivingEvent.Pre<?, ?> e) -> {
         if (BLOCKED.contains(e.getEntity().getUUID())) {
            e.setCanceled(true);
         }
      });
   }

   public static void blockRenderingEntity(UUID id) {
      BLOCKED.add(id);
   }

   public static void releaseRenderingEntity(UUID id) {
      BLOCKED.remove(id);
   }
}
