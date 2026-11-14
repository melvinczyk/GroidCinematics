package com.groid.cinematics.added.creaking.procedures;

import com.groid.cinematics.added.creaking.entity.TheCruncherEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;

public class LookingconditionProcedure {
   public static boolean execute(Entity entity) {
      if (entity == null) {
         return false;
      } else {
         boolean var10000;
         label64: {
            if (entity instanceof TheCruncherEntity) {
               TheCruncherEntity _datEntL0 = (TheCruncherEntity)entity;
               if (_datEntL0.getEntityData().get(TheCruncherEntity.DATA_Targeting)) {
                  var10000 = true;
                  break label64;
               }
            }

            var10000 = false;
         }

         if (var10000) {
            return false;
         } else {
            if (entity instanceof Mob) {
               Mob _mob = (Mob)entity;
               if (_mob.isAggressive()) {
                  return false;
               }
            }

            label56: {
               if (entity instanceof TheCruncherEntity) {
                  TheCruncherEntity _datEntL2 = (TheCruncherEntity)entity;
                  if (_datEntL2.getEntityData().get(TheCruncherEntity.DATA_Locating)) {
                     var10000 = true;
                     break label56;
                  }
               }

               var10000 = false;
            }

            if (var10000) {
               return false;
            } else {
               label50: {
                  if (entity instanceof TheCruncherEntity) {
                     TheCruncherEntity _datEntL3 = (TheCruncherEntity)entity;
                     if (_datEntL3.getEntityData().get(TheCruncherEntity.DATA_Anger_Player_Locating)) {
                        var10000 = true;
                        break label50;
                     }
                  }

                  var10000 = false;
               }

               if (var10000) {
                  return false;
               } else {
                  if (entity instanceof TheCruncherEntity) {
                     TheCruncherEntity _datEntL4 = (TheCruncherEntity)entity;
                     if (_datEntL4.getEntityData().get(TheCruncherEntity.DATA_Scaring)) {
                        return false;
                     }
                  }

                  return true;
               }
            }
         }
      }
   }
}
