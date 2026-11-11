package com.groid.cinematics.added.dodo.init;

import com.groid.cinematics.added.dodo.client.particle.RingParticle;
import com.mojang.serialization.Codec;
import net.minecraft.core.particles.ParticleType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** GROID: the ring the Dead Horn's stomps send out, as groidcinematics:dodo_ring. */
public class ModParticle {
   public static final DeferredRegister<ParticleType<?>> PARTICLE = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, "groidcinematics");
   public static final RegistryObject<ParticleType<RingParticle.RingData>> RING = PARTICLE.register("dodo_ring", () -> new ParticleType<RingParticle.RingData>(false, RingParticle.RingData.DESERIALIZER) {
      public Codec<RingParticle.RingData> codec() {
         return RingParticle.RingData.CODEC(ModParticle.RING.get());
      }
   });
}
