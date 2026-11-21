package com.groid.cinematics.added.unnamed.procedures;

import net.minecraft.world.entity.Entity;

public class IceblightActiveProcedure {
   public static void execute(Entity entity) {
      if (entity != null) {
         entity.setTicksFrozen(entity.getTicksFrozen() + 15);
      }
   }
}
