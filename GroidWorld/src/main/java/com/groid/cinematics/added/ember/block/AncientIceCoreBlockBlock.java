package com.groid.cinematics.added.ember.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

public class AncientIceCoreBlockBlock extends Block {
   public AncientIceCoreBlockBlock() {
      super(Properties.of().sound(SoundType.STONE).strength(15.0F, 16.0F).lightLevel((s) -> 5).requiresCorrectToolForDrops().friction(0.8F).hasPostProcess((bs, br, bp) -> true).emissiveRendering((bs, br, bp) -> true));
   }

   public int getLightBlock(BlockState state, BlockGetter worldIn, BlockPos pos) {
      return 15;
   }
}
