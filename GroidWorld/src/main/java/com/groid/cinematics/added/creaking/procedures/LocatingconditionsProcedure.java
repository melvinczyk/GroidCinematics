package com.groid.cinematics.added.creaking.procedures;

import com.groid.cinematics.added.creaking.entity.TheCruncherEntity;
import net.minecraft.world.entity.Entity;

public class LocatingconditionsProcedure {
   public static boolean execute(Entity entity) {
      if (entity == null) {
         return false;
      } else {
         boolean var10000;
         label32: {
            if (entity instanceof TheCruncherEntity) {
               TheCruncherEntity _datEntL0 = (TheCruncherEntity)entity;
               if (_datEntL0.getEntityData().get(TheCruncherEntity.DATA_Locating)) {
                  var10000 = true;
                  break label32;
               }
            }

            var10000 = false;
         }

         if (!var10000) {
            return true;
         } else {
            if (entity instanceof TheCruncherEntity) {
               TheCruncherEntity _datEntL1 = (TheCruncherEntity)entity;
               if (_datEntL1.getEntityData().get(TheCruncherEntity.DATA_Anger_Player_Locating)) {
                  return false;
               }
            }

            return true;
         }
      }
   }
}
