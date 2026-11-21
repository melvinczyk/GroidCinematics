package com.groid.cinematics.added.cftd.procedures;

import com.groid.cinematics.added.cftd.CfBoot;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;

public class ShOTProcedure {
   public static void execute(LevelAccessor world, Entity entity) {
      if (entity != null) {
         CfBoot.queueServerWork(160, () -> {
            if (!entity.level().isClientSide()) {
               entity.discard();
            }

         });
      }
   }
}
