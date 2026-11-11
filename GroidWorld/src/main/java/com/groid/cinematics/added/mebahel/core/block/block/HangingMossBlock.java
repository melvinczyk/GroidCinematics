package com.groid.cinematics.added.mebahel.core.block.block;

import com.groid.cinematics.added.mebahel.core.block.ModBlocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.util.RandomSource;

public class HangingMossBlock extends GrowingPlantHeadBlock {
   public HangingMossBlock(BlockBehaviour.Properties settings) {
      super(settings, Direction.DOWN, Block.box(1.0D, 0.0D, 1.0D, 15.0D, 16.0D, 15.0D), false, 0.01D);
   }

   protected int getBlocksToGrowWhenBonemealed(RandomSource random) {
      return 1;
   }

   protected boolean canGrowInto(BlockState state) {
      return state.isAir();
   }

   protected Block getBodyBlock() {
      return ModBlocks.HANGING_MOSS_PLANT;
   }

   public boolean isValidBonemealTarget(LevelReader world, BlockPos pos, BlockState state, boolean isClient) {
      return false;
   }
}
