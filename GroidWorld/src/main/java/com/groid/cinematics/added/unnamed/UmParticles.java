package com.groid.cinematics.added.unnamed;

import com.groid.cinematics.added.unnamed.client.particle.*;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** GROID: the Unnamed Monster particles the monsters draw (hits, flame, mud, the tempered smoke), as {@code groidcinematics:um_<original id>}. */
public final class UmParticles {
    static final DeferredRegister<ParticleType<?>> REGISTRY = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, "groidcinematics");
    public static final RegistryObject<SimpleParticleType> CIRCLE_HIT = REGISTRY.register("um_circle_hit", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> SPIKE_HIT = REGISTRY.register("um_spike_hit", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> PARALYSIS_HIT = REGISTRY.register("um_paralysis_hit", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> MUD_PARTICLE = REGISTRY.register("um_mud_particle", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> DRAGON_FLAME = REGISTRY.register("um_dragon_flame", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> TEMPERED_SMOKE = REGISTRY.register("um_tempered_smoke", () -> new SimpleParticleType(true));

    private UmParticles() {}

    static void providers(RegisterParticleProvidersEvent e) {
        e.registerSpriteSet(CIRCLE_HIT.get(), CircleHitParticle::provider);
        e.registerSpriteSet(SPIKE_HIT.get(), SpikeHitParticle::provider);
        e.registerSpriteSet(PARALYSIS_HIT.get(), ParalysisHitParticle::provider);
        e.registerSpriteSet(MUD_PARTICLE.get(), MudParticleParticle::provider);
        e.registerSpriteSet(DRAGON_FLAME.get(), DragonFlameParticle::provider);
        e.registerSpriteSet(TEMPERED_SMOKE.get(), TemperedSmokeParticle::provider);
    }
}
