package com.groid.cinematics.added.cftd.procedures;

import com.groid.cinematics.added.cftd.CfBoot;
import com.groid.cinematics.added.cftd.CfParticles;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;

public class ShelterdespairPriObnovlieniiTikaSushchnostiProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         int horizontalRadiusHemiTop = 1;
         int verticalRadiusHemiTop = 10;
         int yIterationsHemiTop = verticalRadiusHemiTop;

         for(int i = 0; i < yIterationsHemiTop; ++i) {
            if (i != verticalRadiusHemiTop) {
               for(int xi = -horizontalRadiusHemiTop; xi <= horizontalRadiusHemiTop; ++xi) {
                  for(int zi = -horizontalRadiusHemiTop; zi <= horizontalRadiusHemiTop; ++zi) {
                     double distanceSq = (double)(xi * xi) / (double)(horizontalRadiusHemiTop * horizontalRadiusHemiTop) + (double)(i * i) / (double)(verticalRadiusHemiTop * verticalRadiusHemiTop) + (double)(zi * zi) / (double)(horizontalRadiusHemiTop * horizontalRadiusHemiTop);
                     if (distanceSq <= 1.0D && world instanceof ServerLevel) {
                        ServerLevel _level = (ServerLevel)world;
                        ((net.minecraft.server.level.ServerLevel)_level).sendParticles((SimpleParticleType)CfParticles.DESPAIRSHIELD.get(), x + (double)xi, y, z + (double)zi, 15, 1.0D, 1.0D, 1.0D, 0.01D);
                     }
                  }
               }
            }
         }

         CfBoot.queueServerWork(160, () -> {
            if (!entity.level().isClientSide()) {
               entity.discard();
            }

         });
      }
   }
}
