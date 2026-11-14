package com.groid.cinematics.added.creaking.procedures;

import com.groid.cinematics.added.creaking.entity.EmberFlyEntity;
import net.minecraft.world.entity.Entity;

public class TargetingconditionsProcedure {
   public static boolean execute(Entity entity) {
      if (entity == null) {
         return false;
      } else {
         boolean var10000;
         label32: {
            if (entity instanceof EmberFlyEntity) {
               EmberFlyEntity _datEntL0 = (EmberFlyEntity)entity;
               if (_datEntL0.getEntityData().get(EmberFlyEntity.DATA_Item_Holding)) {
                  var10000 = true;
                  break label32;
               }
            }

            var10000 = false;
         }

         if (var10000) {
            return false;
         } else {
            if (entity instanceof EmberFlyEntity) {
               EmberFlyEntity _datEntL1 = (EmberFlyEntity)entity;
               if (_datEntL1.getEntityData().get(EmberFlyEntity.DATA_Friendli)) {
                  return false;
               }
            }

            return true;
         }
      }
   }
}
