package com.groid.cinematics.compat.roaring.kaizo;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** The snowstorm that blows over the arena once the Knight has changed. */
public final class KaizoParticles {
    private static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, GroidCinematics.MOD_ID);
    public static final RegistryObject<SimpleParticleType> BLIZZARD = PARTICLES.register("kaizo_blizzard", () -> new SimpleParticleType(true));

    private KaizoParticles() {}

    public static void register(IEventBus bus) {
        PARTICLES.register(bus);
    }
}
