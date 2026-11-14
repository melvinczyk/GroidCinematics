package com.groid.cinematics.added.creaking.procedures;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public class BossHitentityOnEntityTickUpdateProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z) {
      int horizontalRadiusSquare = 1;
      int verticalRadiusSquare = 1;
      int yIterationsSquare = verticalRadiusSquare;

      for(int i = -verticalRadiusSquare; i <= yIterationsSquare; ++i) {
         for(int xi = -horizontalRadiusSquare; xi <= horizontalRadiusSquare; ++xi) {
            for(int zi = -horizontalRadiusSquare; zi <= horizontalRadiusSquare; ++zi) {
               world.setBlock(BlockPos.containing(x + (double)xi, y + (double)i, z + (double)zi), Blocks.AIR.defaultBlockState(), 3);
               if (Math.random() < 0.1D) {
                  world.levelEvent(2001, BlockPos.containing(x + (double)xi, y + (double)i, z + (double)zi), Block.getId(world.getBlockState(BlockPos.containing(x + (double)xi, y + (double)i, z + (double)zi))));
               }
            }
         }
      }

   }
}
