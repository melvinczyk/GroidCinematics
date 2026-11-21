package com.groid.cinematics.added.m3h.procedures;

import com.groid.cinematics.added.m3h.M3hBoot;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;

public class StrongFireballWhileProjectileFlyingTickProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity immediatesourceentity) {
      if (immediatesourceentity != null) {
         immediatesourceentity.setNoGravity(true);
         M3hBoot.queueServerWork(160, () -> {
            if (!immediatesourceentity.level().isClientSide()) {
               immediatesourceentity.discard();
            }

         });

         for(int index0 = 0; index0 < 5; ++index0) {
            if (world instanceof ServerLevel) {
               ServerLevel _level = (ServerLevel)world;
               _level.sendParticles(ParticleTypes.FLAME, x, y, z, 6, 0.1D, 0.1D, 0.1D, 0.1D);
            }

            if (world instanceof ServerLevel) {
               ServerLevel _level = (ServerLevel)world;
               _level.sendParticles(ParticleTypes.SMOKE, x, y, z, 6, 0.2D, 0.2D, 0.2D, 0.1D);
            }
         }

      }
   }
}
