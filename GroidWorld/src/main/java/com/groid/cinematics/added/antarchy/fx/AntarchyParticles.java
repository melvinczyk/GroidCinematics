package com.groid.cinematics.added.antarchy.fx;

import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;

/**
 * GROID: the Antarchy bosses' own particles (docs/ANTARCHY_OVERHAUL.md), accents to their modelled props. {@link #BLACK_SPARK}: a crack of black
 * lightning edged in red where the Nightmare's teeth or tail land (frames from Cursed Fate's black flash, textures/particle/antarchy/black_spark_*).
 */
public final class AntarchyParticles {
    private AntarchyParticles() {}

    public static final SimpleParticleType BLACK_SPARK = new SimpleParticleType(true) {};

    public static void init(IEventBus modBus) {
        modBus.addListener((RegisterEvent e) -> e.register(ForgeRegistries.Keys.PARTICLE_TYPES,
                h -> h.register(new ResourceLocation("groidcinematics", "antarchy_black_spark"), BLACK_SPARK)));
    }
}
