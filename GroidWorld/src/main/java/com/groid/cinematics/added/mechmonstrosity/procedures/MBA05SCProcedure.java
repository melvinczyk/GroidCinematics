package com.groid.cinematics.added.mechmonstrosity.procedures;

import net.minecraft.world.entity.Entity;

public class MBA05SCProcedure {
   public static void execute(Entity entity) {
      if (entity != null) {
         if (!entity.level().isClientSide) {
            entity.setMaxUpStep(2.0F);
         }

      }
   }
}
