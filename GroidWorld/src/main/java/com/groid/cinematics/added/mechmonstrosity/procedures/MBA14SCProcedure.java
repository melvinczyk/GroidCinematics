package com.groid.cinematics.added.mechmonstrosity.procedures;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;

public class MBA14SCProcedure {
   public static void execute(Entity entity) {
      if (entity != null) {
         if (!entity.level().isClientSide) {
            entity.setMaxUpStep(2.0F);
            entity.setNoGravity(true);
            entity.getPersistentData().putDouble("MBA14SUM", Mth.nextDouble(RandomSource.create(), 1.5, 2.5));
         }

      }
   }
}
