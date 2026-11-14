package com.groid.cinematics.added.creaking.procedures;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;

public class PaleglowmushroomBlockValidPlacementConditionProcedure {
   public static boolean execute(LevelAccessor world, double x, double y, double z) {
      if (world.isEmptyBlock(BlockPos.containing(x, y - 1.0D, z))) {
         return world.getBlockState(BlockPos.containing(x, y, z - 1.0D)).canOcclude() || world.getBlockState(BlockPos.containing(x, y, z + 1.0D)).canOcclude() || world.getBlockState(BlockPos.containing(x + 1.0D, y, z)).canOcclude() || world.getBlockState(BlockPos.containing(x - 1.0D, y, z)).canOcclude();
      } else {
         return true;
      }
   }
}
