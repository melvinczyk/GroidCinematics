package com.groid.cinematics.added.creaking.procedures;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;

public class CreakingNervesBlockValidPlacementConditionProcedure {
   public static boolean execute(LevelAccessor world, double x, double y, double z) {
      return world.getBlockFloorHeight(BlockPos.containing(x, y - 1.0D, z)) > 0.0D;
   }
}
