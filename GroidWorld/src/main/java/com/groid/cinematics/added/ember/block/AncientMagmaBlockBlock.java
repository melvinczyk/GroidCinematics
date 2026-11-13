package com.groid.cinematics.added.ember.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class AncientMagmaBlockBlock extends Block {
   public AncientMagmaBlockBlock() {
      super(Properties.of().sound(SoundType.DEEPSLATE_TILES).strength(8.5F, 20.0F).requiresCorrectToolForDrops());
   }

   public int getLightBlock(BlockState state, BlockGetter worldIn, BlockPos pos) {
      return 15;
   }
}
