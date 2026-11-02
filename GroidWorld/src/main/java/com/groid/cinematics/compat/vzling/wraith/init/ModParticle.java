package com.groid.cinematics.compat.vzling.wraith.init;

import com.groid.cinematics.compat.vzling.wraith.client.particle.lib.SlashTrailParticleOptions;
import com.mojang.serialization.Codec;
import net.minecraft.core.particles.ParticleType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** GROID: their ModParticle cut to the slash trail his weapon leaves. */
public final class ModParticle {
    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES = DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, "groidcinematics");
    public static final RegistryObject<ParticleType<SlashTrailParticleOptions>> SLASH_TRAIL = PARTICLE_TYPES.register("wraith_slash_trail", () -> new ParticleType<SlashTrailParticleOptions>(false, SlashTrailParticleOptions.DESERIALIZER) {
        public Codec<SlashTrailParticleOptions> codec() {
            return SlashTrailParticleOptions.CODEC;
        }
    });

    private ModParticle() {}
}
