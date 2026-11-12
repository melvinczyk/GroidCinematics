package com.groid.cinematics.added.cftd;

import com.groid.cinematics.added.cftd.client.particle.*;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** GROID: the Call From The Depth particles the bosses draw, as {@code groidcinematics:cf_<original id>}. */
public final class CfParticles {
    static final DeferredRegister<ParticleType<?>> REGISTRY = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, "groidcinematics");
    public static final RegistryObject<SimpleParticleType> SOULFRAME = REGISTRY.register("cf_soulframe", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> SOUL_FLAME_LOW = REGISTRY.register("cf_soul_flame_low", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> VENOMDROPS = REGISTRY.register("cf_venomdrops", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> DESPAIRDROPS = REGISTRY.register("cf_despairdrops", () -> new SimpleParticleType(false));
    public static final RegistryObject<SimpleParticleType> ENERGYSWORD = REGISTRY.register("cf_energysword", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> SCREAMING = REGISTRY.register("cf_screaming", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> VENOMSHIELD = REGISTRY.register("cf_venomshield", () -> new SimpleParticleType(true));
    public static final RegistryObject<SimpleParticleType> DESPAIRSHIELD = REGISTRY.register("cf_despairshield", () -> new SimpleParticleType(true));

    private CfParticles() {}

    static void providers(RegisterParticleProvidersEvent e) {
        e.registerSpriteSet(SOULFRAME.get(), SoulframeParticle::provider);
        e.registerSpriteSet(SOUL_FLAME_LOW.get(), SoulFlameLowParticle::provider);
        e.registerSpriteSet(VENOMDROPS.get(), VenomdropsParticle::provider);
        e.registerSpriteSet(DESPAIRDROPS.get(), DespairdropsParticle::provider);
        e.registerSpriteSet(ENERGYSWORD.get(), EnergyswordParticle::provider);
        e.registerSpriteSet(SCREAMING.get(), ScreamingParticle::provider);
        e.registerSpriteSet(VENOMSHIELD.get(), VenomshieldParticle::provider);
        e.registerSpriteSet(DESPAIRSHIELD.get(), DespairshieldParticle::provider);
    }
}
