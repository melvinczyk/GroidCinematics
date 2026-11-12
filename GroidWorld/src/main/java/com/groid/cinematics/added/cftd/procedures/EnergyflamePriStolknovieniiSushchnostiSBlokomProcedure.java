package com.groid.cinematics.added.cftd.procedures;

import net.minecraft.world.entity.Entity;

public class EnergyflamePriStolknovieniiSushchnostiSBlokomProcedure {
   public static void execute(Entity entity) {
      if (entity != null) {
         entity.setSecondsOnFire(5);
      }
   }
}
