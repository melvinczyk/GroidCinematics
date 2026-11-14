package com.groid.cinematics.added.creaking.procedures;

import com.groid.cinematics.added.creaking.CkBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;

public class CreakinglocateAdditionalParticleExpiryConditionProcedure {
   public static boolean execute(LevelAccessor world, double x, double y, double z) {
      boolean find = false;
      int horizontalRadiusSquare = 1;
      int verticalRadiusSquare = 1;
      int yIterationsSquare = verticalRadiusSquare;

      for(int i = -verticalRadiusSquare; i <= yIterationsSquare; ++i) {
         for(int xi = -horizontalRadiusSquare; xi <= horizontalRadiusSquare; ++xi) {
            for(int zi = -horizontalRadiusSquare; zi <= horizontalRadiusSquare; ++zi) {
               if (world.getBlockState(BlockPos.containing(x + (double)xi, y + (double)i, z + (double)zi)).getBlock() == CkBlocks.CREAKING_HEART.get()) {
                  find = true;
               }
            }
         }
      }

      return find;
   }
}
