package com.groid.cinematics.added.mebahel.core.block.block;

import com.groid.cinematics.added.mebahel.core.block.ModBlocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.GrowingPlantBodyBlock;
import net.minecraft.world.level.block.GrowingPlantHeadBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class HangingMossPlantBlock extends GrowingPlantBodyBlock {
   public HangingMossPlantBlock(BlockBehaviour.Properties settings) {
      super(settings, Direction.DOWN, Block.box(1.0D, 0.0D, 1.0D, 15.0D, 16.0D, 15.0D), false);
   }

   protected GrowingPlantHeadBlock getHeadBlock() {
      return (GrowingPlantHeadBlock)ModBlocks.HANGING_MOSS;
   }

   public boolean isValidBonemealTarget(LevelReader world, BlockPos pos, BlockState state, boolean isClient) {
      return false;
   }
}
