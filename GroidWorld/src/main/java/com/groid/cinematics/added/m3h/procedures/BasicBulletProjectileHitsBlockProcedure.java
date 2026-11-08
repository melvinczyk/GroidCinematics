package com.groid.cinematics.added.m3h.procedures;

import net.minecraft.world.entity.Entity;

public class BasicBulletProjectileHitsBlockProcedure {
   public static void execute(Entity immediatesourceentity) {
      if (immediatesourceentity != null) {
         if (!immediatesourceentity.level().isClientSide()) {
            immediatesourceentity.discard();
         }

      }
   }
}
