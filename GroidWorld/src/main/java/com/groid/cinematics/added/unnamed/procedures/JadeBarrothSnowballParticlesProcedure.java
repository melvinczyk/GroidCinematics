package com.groid.cinematics.added.unnamed.procedures;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelAccessor;

public class JadeBarrothSnowballParticlesProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z) {
      if (world instanceof ServerLevel _level) {
         _level.sendParticles(ParticleTypes.ITEM_SNOWBALL, x, y, z, 3, 0.0D, 0.0D, 0.0D, 0.04D);
      }

   }
}
