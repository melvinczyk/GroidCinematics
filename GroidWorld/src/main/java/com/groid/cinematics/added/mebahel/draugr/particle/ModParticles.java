package com.groid.cinematics.added.mebahel.draugr.particle;

import com.groid.cinematics.added.mebahel.MebahelBoot;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;

/** GROID: groidcinematics:mb_&lt;original id&gt;. */
public class ModParticles {
   public static final SimpleParticleType SNOWFLAKE_PARTICLE = new SimpleParticleType(false);
   public static final SimpleParticleType SNOWFLAKE_HAND_PARTICLE = new SimpleParticleType(false);
   public static final SimpleParticleType FLAME_ATRONACH_HAND_PARTICLE = new SimpleParticleType(false);
   public static final SimpleParticleType GROUND_FLAME_PARTICLE = new SimpleParticleType(false);

   public static void register(MebahelBoot.Reg<ParticleType<?>> r) {
      r.add("snowflake_particle", SNOWFLAKE_PARTICLE);
      r.add("snowflake_hand_particle", SNOWFLAKE_HAND_PARTICLE);
      r.add("flame_atronach_particle", FLAME_ATRONACH_HAND_PARTICLE);
      r.add("ground_flame_particle", GROUND_FLAME_PARTICLE);
   }
}
