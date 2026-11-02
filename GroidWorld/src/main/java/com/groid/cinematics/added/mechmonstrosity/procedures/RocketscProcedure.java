package com.groid.cinematics.added.mechmonstrosity.procedures;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;

public class RocketscProcedure {
   public static void execute(Entity entity) {
      if (entity != null) {
         if (!entity.level().isClientSide) {
            entity.getPersistentData().putDouble("ROCKETy", Mth.nextDouble(RandomSource.create(), -0.75, -1.0));
         }

      }
   }
}
