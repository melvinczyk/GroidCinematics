package com.groid.cinematics.added.mebahel.draugr.particle;

import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import com.groid.cinematics.added.mebahel.draugr.MebahelCreaturesDraugr;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;

public class ModParticles {
   public static final SimpleParticleType SNOWFLAKE_PARTICLE = FabricParticleTypes.simple();
   public static final SimpleParticleType SNOWFLAKE_HAND_PARTICLE = FabricParticleTypes.simple();
   public static final SimpleParticleType FLAME_ATRONACH_HAND_PARTICLE = FabricParticleTypes.simple();
   public static final SimpleParticleType GROUND_FLAME_PARTICLE = FabricParticleTypes.simple();

   public static void registerParticles() {
      Registry.register(BuiltInRegistries.PARTICLE_TYPE, new ResourceLocation("mebahelcreaturesdraugr", "snowflake_particle"), SNOWFLAKE_PARTICLE);
      Registry.register(BuiltInRegistries.PARTICLE_TYPE, new ResourceLocation("mebahelcreaturesdraugr", "snowflake_hand_particle"), SNOWFLAKE_HAND_PARTICLE);
      Registry.register(BuiltInRegistries.PARTICLE_TYPE, new ResourceLocation("mebahelcreaturesdraugr", "flame_atronach_particle"), FLAME_ATRONACH_HAND_PARTICLE);
      Registry.register(BuiltInRegistries.PARTICLE_TYPE, new ResourceLocation("mebahelcreaturesdraugr", "ground_flame_particle"), GROUND_FLAME_PARTICLE);
      MebahelCreaturesDraugr.LOGGER.info("[Mebahel's Creatures - Draugr] Registering particles for mebahelcreaturesdraugr.");
   }
}
