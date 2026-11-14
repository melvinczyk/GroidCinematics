package com.groid.cinematics.added.ember.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.BlockState;

/**
 * GROID (by hand, never overwritten by the port): the Ice Sentinel arena's teleport pads, as blocks only. In the original they carried the player between
 * the arena's floor and its high platforms, but only with the vault's "In contact with the arcane" advancement and never while a hostile was near
 * (Cryosteleportguard): during the boss fight they were always jammed, so in a memory they are the glowing pads they look like.
 */
public class ISTPBlockBlock extends Block {
   public ISTPBlockBlock() {
      super(Properties.of().sound(SoundType.BONE_BLOCK).strength(20.0F, 30.0F).lightLevel((s) -> 15).hasPostProcess((bs, br, bp) -> true).emissiveRendering((bs, br, bp) -> true));
   }

   public int getLightBlock(BlockState state, BlockGetter worldIn, BlockPos pos) {
      return 15;
   }
}
