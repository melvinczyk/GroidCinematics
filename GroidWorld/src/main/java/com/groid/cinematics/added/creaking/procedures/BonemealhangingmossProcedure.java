package com.groid.cinematics.added.creaking.procedures;

import com.groid.cinematics.added.creaking.CkBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;

public class BonemealhangingmossProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z) {
      if (world.getBlockState(BlockPos.containing(x, y, z)).getBlock() == CkBlocks.PALE_VINES_DOWN.get()) {
         if (world.isEmptyBlock(BlockPos.containing(x, y - 1.0D, z))) {
            world.setBlock(BlockPos.containing(x, y, z), ((Block)CkBlocks.PALE_VINES.get()).defaultBlockState(), 3);
            world.setBlock(BlockPos.containing(x, y - 1.0D, z), ((Block)CkBlocks.PALE_VINES_DOWN.get()).defaultBlockState(), 3);
         }

         if (Math.random() < 0.6D) {
            if (world.isEmptyBlock(BlockPos.containing(x, y - 2.0D, z))) {
               world.setBlock(BlockPos.containing(x, y - 1.0D, z), ((Block)CkBlocks.PALE_VINES.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(x, y - 2.0D, z), ((Block)CkBlocks.PALE_VINES_DOWN.get()).defaultBlockState(), 3);
            }

            if (Math.random() < 0.3D && world.isEmptyBlock(BlockPos.containing(x, y - 3.0D, z))) {
               world.setBlock(BlockPos.containing(x, y - 2.0D, z), ((Block)CkBlocks.PALE_VINES.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(x, y - 3.0D, z), ((Block)CkBlocks.PALE_VINES_DOWN.get()).defaultBlockState(), 3);
            }
         }
      }

      if (world.getBlockState(BlockPos.containing(x, y, z)).getBlock() == CkBlocks.HANGINGPALEFLOVERSDOWN.get()) {
         if (world.isEmptyBlock(BlockPos.containing(x, y - 1.0D, z))) {
            world.setBlock(BlockPos.containing(x, y, z), ((Block)CkBlocks.HANGINGFLOVERS.get()).defaultBlockState(), 3);
            world.setBlock(BlockPos.containing(x, y - 1.0D, z), ((Block)CkBlocks.HANGINGPALEFLOVERSDOWN.get()).defaultBlockState(), 3);
         }

         if (Math.random() < 0.6D) {
            if (world.isEmptyBlock(BlockPos.containing(x, y - 2.0D, z))) {
               world.setBlock(BlockPos.containing(x, y - 1.0D, z), ((Block)CkBlocks.HANGINGFLOVERS.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(x, y - 2.0D, z), ((Block)CkBlocks.HANGINGPALEFLOVERSDOWN.get()).defaultBlockState(), 3);
            }

            if (Math.random() < 0.3D && world.isEmptyBlock(BlockPos.containing(x, y - 3.0D, z))) {
               world.setBlock(BlockPos.containing(x, y - 2.0D, z), ((Block)CkBlocks.HANGINGFLOVERS.get()).defaultBlockState(), 3);
               world.setBlock(BlockPos.containing(x, y - 3.0D, z), ((Block)CkBlocks.HANGINGPALEFLOVERSDOWN.get()).defaultBlockState(), 3);
            }
         }
      }

   }
}
