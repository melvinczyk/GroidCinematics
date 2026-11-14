package com.groid.cinematics.added.legend;

import com.groid.cinematics.added.legend.particle.HerobrineFxOptions;
import com.groid.cinematics.added.legend.particle.NaeusFxOptions;
import com.mojang.serialization.Codec;
import net.minecraft.core.particles.ParticleType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** GROID: Herobrine's and Naeus's own particles (the original's ModParticles), as {@code groidcinematics:lb_<original id>}. */
public final class LbParticles {
    static final DeferredRegister<ParticleType<?>> REGISTRY = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, "groidcinematics");
    public static final RegistryObject<ParticleType<HerobrineFxOptions>> HEROBRINE_FX = REGISTRY.register("lb_herobrine_fx", () -> new ParticleType<HerobrineFxOptions>(true, HerobrineFxOptions.DESERIALIZER) {
        public Codec<HerobrineFxOptions> codec() {
            return HerobrineFxOptions.CODEC;
        }
    });
    public static final RegistryObject<ParticleType<NaeusFxOptions>> NAEUS_FX = REGISTRY.register("lb_naeus_fx", () -> new ParticleType<NaeusFxOptions>(true, NaeusFxOptions.DESERIALIZER) {
        public Codec<NaeusFxOptions> codec() {
            return NaeusFxOptions.CODEC;
        }
    });

    private LbParticles() {}
}
