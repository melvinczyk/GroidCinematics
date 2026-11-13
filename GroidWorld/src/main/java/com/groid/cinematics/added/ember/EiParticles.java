package com.groid.cinematics.added.ember;

import com.groid.cinematics.added.ember.client.particle.*;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** GROID: the Ember and Icicle particles the two bosses and their casts draw, as {@code groidcinematics:ei_<original id>}. */
public final class EiParticles {
    static final DeferredRegister<ParticleType<?>> REGISTRY = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, "groidcinematics");
    public static final RegistryObject<SimpleParticleType> AGRO_FIRE_PARTICLE = REGISTRY.register("ei_agro_fire_particle", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> ANCIENT_FLAME_PARTICLESP = REGISTRY.register("ei_ancient_flame_particlesp", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> CRYO_PARTICLE = REGISTRY.register("ei_cryo_particle", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> EMBERPARTICLE = REGISTRY.register("ei_emberparticle", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> EXPLOSIONDIFERENTPARTICLE = REGISTRY.register("ei_explosiondiferentparticle", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> SHIELDIMPACT_FG = REGISTRY.register("ei_shieldimpact_fg", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> SHIELD_FGA = REGISTRY.register("ei_shield_fga", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> WHOOSH_FG_PARTICLE = REGISTRY.register("ei_whoosh_fg_particle", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> AGRO_ICE_PARTICLE = REGISTRY.register("ei_agro_ice_particle", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> CRYO_ENERGY_PARTICLE = REGISTRY.register("ei_cryo_energy_particle", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> ICEEXPLOMPARTICLEBIG = REGISTRY.register("ei_iceexplomparticlebig", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> ICEEXPLOMPARTICLESMALL = REGISTRY.register("ei_iceexplomparticlesmall", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> STEAM_PARTICLE = REGISTRY.register("ei_steam_particle", () -> new SimpleParticleType(true));

    private EiParticles() {}

    static void providers(RegisterParticleProvidersEvent e) {
        e.registerSpriteSet(AGRO_FIRE_PARTICLE.get(), AgroFireParticleParticle::provider);
        e.registerSpriteSet(ANCIENT_FLAME_PARTICLESP.get(), AncientFlameParticlespParticle::provider);
        e.registerSpriteSet(CRYO_PARTICLE.get(), CryoParticleParticle::provider);
        e.registerSpriteSet(EMBERPARTICLE.get(), EmberparticleParticle::provider);
        e.registerSpriteSet(EXPLOSIONDIFERENTPARTICLE.get(), ExplosiondiferentparticleParticle::provider);
        e.registerSpriteSet(SHIELDIMPACT_FG.get(), ShieldimpactFGParticle::provider);
        e.registerSpriteSet(SHIELD_FGA.get(), ShieldFGAParticle::provider);
        e.registerSpriteSet(WHOOSH_FG_PARTICLE.get(), WhooshFGParticleParticle::provider);
        e.registerSpriteSet(AGRO_ICE_PARTICLE.get(), AgroIceParticleParticle::provider);
        e.registerSpriteSet(CRYO_ENERGY_PARTICLE.get(), CryoEnergyParticleParticle::provider);
        e.registerSpriteSet(ICEEXPLOMPARTICLEBIG.get(), IceexplomparticlebigParticle::provider);
        e.registerSpriteSet(ICEEXPLOMPARTICLESMALL.get(), IceexplomparticlesmallParticle::provider);
        e.registerSpriteSet(STEAM_PARTICLE.get(), SteamParticleParticle::provider);
    }
}
