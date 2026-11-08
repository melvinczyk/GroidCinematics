package com.groid.cinematics.added.m3h;

import com.groid.cinematics.added.m3h.client.particle.StunParticleParticle;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** GROID: the M3H particle the monsters use (the stun's stars), as {@code groidcinematics:m3h_stun_particle}. */
public final class M3hParticles {
    static final DeferredRegister<ParticleType<?>> REGISTRY = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, "groidcinematics");
    public static final RegistryObject<SimpleParticleType> STUN_PARTICLE = REGISTRY.register("m3h_stun_particle", () -> new SimpleParticleType(true));

    private M3hParticles() {}

    static void providers(RegisterParticleProvidersEvent e) {
        e.registerSpriteSet(STUN_PARTICLE.get(), StunParticleParticle::provider);
    }
}
