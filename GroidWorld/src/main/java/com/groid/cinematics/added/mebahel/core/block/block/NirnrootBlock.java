package com.groid.cinematics.added.mebahel.core.block.block;

import java.util.function.Consumer;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.util.RandomSource;

public class NirnrootBlock extends BushBlock {
   private static Consumer<BlockPos> clientSoundStarter = (pos) -> {
   };
   private static Consumer<BlockPos> clientSoundStopper = (pos) -> {
   };

   public NirnrootBlock(BlockBehaviour.Properties settings) {
      super(settings);
   }

   protected boolean mayPlaceOn(BlockState floor, BlockGetter world, BlockPos pos) {
      Block block = floor.getBlock();
      return block == Blocks.GRASS_BLOCK || block == Blocks.DIRT || block == Blocks.COARSE_DIRT || block == Blocks.PODZOL || block == Blocks.ROOTED_DIRT || block == Blocks.MOSS_BLOCK || block == Blocks.MUD;
   }

   public void onPlace(BlockState state, Level world, BlockPos pos, BlockState oldState, boolean notify) {
      super.onPlace(state, world, pos, oldState, notify);
      if (world.isClientSide && !state.is(oldState.getBlock())) {
         clientSoundStarter.accept(pos.immutable());
      }

   }

   public void onRemove(BlockState state, Level world, BlockPos pos, BlockState newState, boolean moved) {
      if (world.isClientSide && !state.is(newState.getBlock())) {
         clientSoundStopper.accept(pos.immutable());
      }

      super.onRemove(state, world, pos, newState, moved);
   }

   public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
      clientSoundStarter.accept(pos.immutable());
   }

   public static void setClientSoundCallbacks(Consumer<BlockPos> starter, Consumer<BlockPos> stopper) {
      clientSoundStarter = starter;
      clientSoundStopper = stopper;
   }
}
