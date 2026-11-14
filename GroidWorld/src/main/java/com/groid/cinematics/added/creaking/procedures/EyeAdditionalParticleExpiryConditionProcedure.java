package com.groid.cinematics.added.creaking.procedures;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;

public class EyeAdditionalParticleExpiryConditionProcedure {
   public static boolean execute(LevelAccessor world, double x, double y, double z) {
      return !world.isEmptyBlock(BlockPos.containing(x, y, z));
   }
}
