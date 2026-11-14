package com.groid.cinematics.added.creaking;

import com.groid.cinematics.added.creaking.client.particle.*;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** GROID: The Creaking Forest's particles, as {@code groidcinematics:ck_<original id>}. */
public final class CkParticles {
    static final DeferredRegister<ParticleType<?>> REGISTRY = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, "groidcinematics");
    public static final RegistryObject<SimpleParticleType> CREAKINGLOCATE = REGISTRY.register("ck_creakinglocate", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> CREAKING_HEART_LOCATE = REGISTRY.register("ck_creaking_heart_locate", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> CREKING_BREAK = REGISTRY.register("ck_creking_break", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> CREAKING_HEART_BREAK = REGISTRY.register("ck_creaking_heart_break", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> EYE = REGISTRY.register("ck_eye", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> PALE_LEAVE = REGISTRY.register("ck_pale_leave", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> BLOCKOFKEEPINGPARTICLES = REGISTRY.register("ck_blockofkeepingparticles", () -> new SimpleParticleType(false));

    private CkParticles() {}

    static void providers(RegisterParticleProvidersEvent e) {
        e.registerSpriteSet(CREAKINGLOCATE.get(), CreakinglocateParticle::provider);
        e.registerSpriteSet(CREAKING_HEART_LOCATE.get(), CreakingHeartLocateParticle::provider);
        e.registerSpriteSet(CREKING_BREAK.get(), CrekingBreakParticle::provider);
        e.registerSpriteSet(CREAKING_HEART_BREAK.get(), CreakingHeartBreakParticle::provider);
        e.registerSpriteSet(EYE.get(), EyeParticle::provider);
        e.registerSpriteSet(PALE_LEAVE.get(), PaleLeaveParticle::provider);
        e.registerSpriteSet(BLOCKOFKEEPINGPARTICLES.get(), BlockofkeepingparticlesParticle::provider);
    }
}
