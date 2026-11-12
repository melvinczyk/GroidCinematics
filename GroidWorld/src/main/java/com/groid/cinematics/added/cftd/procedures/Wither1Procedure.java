package com.groid.cinematics.added.cftd.procedures;

import com.groid.cinematics.added.cftd.CfBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;

public class Wither1Procedure {
   public static void execute(LevelAccessor world, double x, double y, double z) {
      int horizontalRadiusHemiTop = 3;
      int verticalRadiusHemiTop = 1;
      int yIterationsHemiTop = verticalRadiusHemiTop;

      for(int i = 0; i < yIterationsHemiTop; ++i) {
         if (i != verticalRadiusHemiTop) {
            for(int xi = -horizontalRadiusHemiTop; xi <= horizontalRadiusHemiTop; ++xi) {
               for(int zi = -horizontalRadiusHemiTop; zi <= horizontalRadiusHemiTop; ++zi) {
                  double distanceSq = (double)(xi * xi) / (double)(horizontalRadiusHemiTop * horizontalRadiusHemiTop) + (double)(i * i) / (double)(verticalRadiusHemiTop * verticalRadiusHemiTop) + (double)(zi * zi) / (double)(horizontalRadiusHemiTop * horizontalRadiusHemiTop);
                  if (distanceSq <= 1.0D) {
                     world.setBlock(BlockPos.containing(x + (double)xi, y, z + (double)zi), ((Block)CfBlocks.WITHERFLAME.get()).defaultBlockState(), 3);
                     if (world instanceof ServerLevel) {
                        ServerLevel _level = (ServerLevel)world;
                        ((net.minecraft.server.level.ServerLevel)_level).sendParticles(ParticleTypes.SCULK_SOUL, x + (double)xi, y, z + (double)zi, 20, 3.0D, 0.0D, 3.0D, 0.01D);
                     }
                  }
               }
            }
         }
      }

   }
}
