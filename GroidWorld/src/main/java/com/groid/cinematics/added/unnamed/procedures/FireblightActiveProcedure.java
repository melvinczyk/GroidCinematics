package com.groid.cinematics.added.unnamed.procedures;

import net.minecraft.world.entity.Entity;

public class FireblightActiveProcedure {
   public static void execute(Entity entity) {
      if (entity != null) {
         entity.setSecondsOnFire(1);
      }
   }
}
