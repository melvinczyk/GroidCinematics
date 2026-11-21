package com.groid.cinematics.added.creaking.procedures;

import com.groid.cinematics.added.creaking.CkBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

public class RottenPaleLogEntityWalksOnTheBlockProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         if (entity instanceof LivingEntity && world.isEmptyBlock(BlockPos.containing(x, y - 1.0D, z)) && world.isEmptyBlock(BlockPos.containing(x, y - 2.0D, z)) && Math.random() < 0.01D) {
            world.setBlock(BlockPos.containing(x, y, z), Blocks.AIR.defaultBlockState(), 3);
            int horizontalRadiusSquare = 3;
            int verticalRadiusSquare = 2;
            int yIterationsSquare = verticalRadiusSquare;

            for(int i = -verticalRadiusSquare; i <= yIterationsSquare; ++i) {
               for(int xi = -horizontalRadiusSquare; xi <= horizontalRadiusSquare; ++xi) {
                  for(int zi = -horizontalRadiusSquare; zi <= horizontalRadiusSquare; ++zi) {
                     if (world.getBlockState(BlockPos.containing(x + (double)xi, y + (double)i, z + (double)zi)).getBlock() == CkBlocks.ROTTEN_PALE_LOG.get()) {
                        world.setBlock(BlockPos.containing(x + (double)xi, y + (double)i, z + (double)zi), Blocks.AIR.defaultBlockState(), 3);
                        world.levelEvent(2001, BlockPos.containing(x + (double)xi, y + (double)i, z + (double)zi), Block.getId(((Block)CkBlocks.ROTTEN_PALE_LOG.get()).defaultBlockState()));
                     }
                  }
               }
            }
         }

      }
   }
}
