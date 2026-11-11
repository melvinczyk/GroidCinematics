package com.groid.cinematics.added.mebahel.dwarven.particle;

import com.groid.cinematics.added.mebahel.MebahelBoot;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;

/** GROID: groidcinematics:mb_&lt;original id&gt;. */
public class ModParticles {
   public static final SimpleParticleType STEAM_PARTICLE = new SimpleParticleType(false);

   public static void register(MebahelBoot.Reg<ParticleType<?>> r) {
      r.add("steam_particle", STEAM_PARTICLE);
   }
}
