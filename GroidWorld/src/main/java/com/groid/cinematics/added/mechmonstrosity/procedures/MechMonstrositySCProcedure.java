package com.groid.cinematics.added.mechmonstrosity.procedures;

import net.minecraft.world.entity.Entity;

public class MechMonstrositySCProcedure {
   public static void execute(Entity entity) {
      if (entity != null) {
         entity.setMaxUpStep(3.0F);
         entity.getPersistentData().putDouble("MBATAGAA", 1.0);
         entity.getPersistentData().putDouble("MODEA06HIT", 12.0);
         entity.getPersistentData().putDouble("MODEA06GL", 0.5);
      }
   }
}
