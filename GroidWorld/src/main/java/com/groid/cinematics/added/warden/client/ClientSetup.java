package com.groid.cinematics.added.warden.client;

import com.groid.cinematics.added.warden.client.model.SculkSpikeModel;
import com.groid.cinematics.added.warden.client.particle.SoulWispParticle;
import com.groid.cinematics.added.warden.client.render.AbyssalWardenRenderer;
import com.groid.cinematics.added.warden.client.render.FxRenderer;
import com.groid.cinematics.added.warden.client.render.SculkSpawnRenderer;
import com.groid.cinematics.added.warden.client.render.SculkSpikeRenderer;
import com.groid.cinematics.added.warden.client.render.ShriekerTotemRenderer;
import com.groid.cinematics.added.warden.registry.WREntities;
import com.groid.cinematics.added.warden.registry.WRParticles;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber.Bus;

public final class ClientSetup {
   @SubscribeEvent
   public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
      event.registerLayerDefinition(WRModelLayers.SCULK_SPIKE, SculkSpikeModel::createBodyLayer);
   }

   @SubscribeEvent
   public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
      event.registerEntityRenderer((EntityType)WREntities.ABYSSAL_WARDEN.get(), AbyssalWardenRenderer::new);
      event.registerEntityRenderer((EntityType)WREntities.SCULK_SPAWN.get(), SculkSpawnRenderer::new);
      event.registerEntityRenderer((EntityType)WREntities.SCULK_SPIKE.get(), SculkSpikeRenderer::new);
      event.registerEntityRenderer((EntityType)WREntities.SONIC_WAVE.get(), (ctx) -> new FxRenderer(ctx, "sonic_wave", true));
      event.registerEntityRenderer((EntityType)WREntities.ECHO_PULSE.get(), (ctx) -> new FxRenderer(ctx, "echo_pulse", true));
      event.registerEntityRenderer((EntityType)WREntities.LEAP_MARKER.get(), (ctx) -> new FxRenderer(ctx, "leap_marker", true));
      event.registerEntityRenderer((EntityType)WREntities.SOUL_ORB.get(), (ctx) -> new FxRenderer(ctx, "soul_orb", true));
      event.registerEntityRenderer((EntityType)WREntities.SHOCKWAVE.get(), (ctx) -> new FxRenderer(ctx, "shockwave", false));
      event.registerEntityRenderer((EntityType)WREntities.SCULK_MOUND.get(), (ctx) -> new FxRenderer(ctx, "sculk_mound", false));
      event.registerEntityRenderer((EntityType)WREntities.SCULK_HAND.get(), (ctx) -> new FxRenderer(ctx, "sculk_hand", false));
      event.registerEntityRenderer((EntityType)WREntities.SHRIEKER_TOTEM.get(), ShriekerTotemRenderer::new);
   }

   @SubscribeEvent
   public static void registerParticles(RegisterParticleProvidersEvent event) {
      event.registerSpriteSet((ParticleType)WRParticles.SOUL_WISP.get(), SoulWispParticle.Provider::new);
   }

   private ClientSetup() {
   }
}
