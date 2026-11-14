package com.groid.cinematics.added.creaking.procedures;

import com.groid.cinematics.added.creaking.CkBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;

public class PaleVinesOnTickUpdateProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z) {
      if (CkBlocks.PALE_VINES_DOWN.get() == world.getBlockState(BlockPos.containing(x, y, z)).getBlock() && Math.random() < 0.1D && world.isEmptyBlock(BlockPos.containing(x, y - 1.0D, z))) {
         world.setBlock(BlockPos.containing(x, y - 1.0D, z), ((Block)CkBlocks.PALE_VINES_DOWN.get()).defaultBlockState(), 3);
         world.setBlock(BlockPos.containing(x, y, z), ((Block)CkBlocks.PALE_VINES.get()).defaultBlockState(), 3);
      }

      if (CkBlocks.HANGINGPALEFLOVERSDOWN.get() == world.getBlockState(BlockPos.containing(x, y, z)).getBlock() && Math.random() < 0.1D && world.isEmptyBlock(BlockPos.containing(x, y - 1.0D, z))) {
         world.setBlock(BlockPos.containing(x, y - 1.0D, z), ((Block)CkBlocks.HANGINGPALEFLOVERSDOWN.get()).defaultBlockState(), 3);
         world.setBlock(BlockPos.containing(x, y, z), ((Block)CkBlocks.HANGINGFLOVERS.get()).defaultBlockState(), 3);
      }

   }
}
