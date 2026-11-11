package com.groid.cinematics.added.mebahel.dwarven.particle;

import com.groid.cinematics.added.mebahel.dwarven.MebahelCreaturesDwarven;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;

public class ModParticles {
   public static final SimpleParticleType STEAM_PARTICLE = FabricParticleTypes.simple();

   public static void registerParticles() {
      Registry.register(BuiltInRegistries.PARTICLE_TYPE, new ResourceLocation("mebahelcreaturesdwarven", "steam_particle"), STEAM_PARTICLE);
      MebahelCreaturesDwarven.LOGGER.info("Registering particles for com.groid.cinematics.added.mebahel.dwarven.");
   }
}
