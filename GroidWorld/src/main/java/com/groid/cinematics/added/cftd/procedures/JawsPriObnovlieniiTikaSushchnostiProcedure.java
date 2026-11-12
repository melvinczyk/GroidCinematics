package com.groid.cinematics.added.cftd.procedures;

import com.groid.cinematics.added.cftd.CfBoot;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;

public class JawsPriObnovlieniiTikaSushchnostiProcedure {
   public static void execute(LevelAccessor world, Entity entity) {
      if (entity != null) {
         CfBoot.queueServerWork(35, () -> {
            if (!entity.level().isClientSide()) {
               entity.discard();
            }

         });
      }
   }
}
