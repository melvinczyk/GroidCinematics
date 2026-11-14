package com.groid.cinematics.added.creaking.procedures;

import com.groid.cinematics.added.creaking.entity.EmberFlyEntity;
import net.minecraft.world.entity.Entity;

public class AttackingconditionProcedure {
   public static boolean execute(Entity entity) {
      if (entity == null) {
         return false;
      } else {
         if (entity instanceof EmberFlyEntity) {
            EmberFlyEntity _datEntL0 = (EmberFlyEntity)entity;
            if (_datEntL0.getEntityData().get(EmberFlyEntity.DATA_Friendli)) {
               return false;
            }
         }

         return true;
      }
   }
}
