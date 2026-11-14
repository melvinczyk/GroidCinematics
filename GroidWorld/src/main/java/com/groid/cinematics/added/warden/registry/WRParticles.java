package com.groid.cinematics.added.warden.registry;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class WRParticles {
   public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, "groidcinematics");
   public static final RegistryObject<SimpleParticleType> SOUL_WISP = PARTICLE_TYPES.register("wr_soul_wisp", () -> new SimpleParticleType(false));

   private WRParticles() {
   }
}
