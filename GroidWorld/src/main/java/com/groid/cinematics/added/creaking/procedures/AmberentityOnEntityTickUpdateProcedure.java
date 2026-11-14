package com.groid.cinematics.added.creaking.procedures;

import com.groid.cinematics.added.creaking.CkBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;

public class AmberentityOnEntityTickUpdateProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         if (world.getBlockState(BlockPos.containing(x, y, z)).getBlock() != CkBlocks.AMBER_IN_WOOD.get() && !entity.level().isClientSide()) {
            entity.discard();
         }

      }
   }
}
