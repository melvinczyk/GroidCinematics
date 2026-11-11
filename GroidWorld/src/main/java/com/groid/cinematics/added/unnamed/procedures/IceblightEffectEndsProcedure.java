package com.groid.cinematics.added.unnamed.procedures;

import net.minecraft.world.entity.Entity;

public class IceblightEffectEndsProcedure {
   public static void execute(Entity entity) {
      if (entity != null) {
         entity.setTicksFrozen(0);
      }
   }
}
