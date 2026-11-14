package com.groid.cinematics.added.creaking.procedures;

import com.groid.cinematics.added.creaking.entity.CreakingbossEntity;
import com.groid.cinematics.added.creaking.entity.TheCruncherEntity;
import net.minecraft.world.entity.Entity;

public class WalkingconditioProcedure {
   public static boolean execute(Entity entity) {
      if (entity == null) {
         return false;
      } else {
         boolean var10000;
         label58: {
            if (entity instanceof CreakingbossEntity) {
               CreakingbossEntity _datEntL0 = (CreakingbossEntity)entity;
               if (_datEntL0.getEntityData().get(CreakingbossEntity.DATA_Anger_Player_Locating)) {
                  var10000 = true;
                  break label58;
               }
            }

            var10000 = false;
         }

         if (var10000) {
            return false;
         } else {
            label52: {
               if (entity instanceof TheCruncherEntity) {
                  TheCruncherEntity _datEntL1 = (TheCruncherEntity)entity;
                  if (_datEntL1.getEntityData().get(TheCruncherEntity.DATA_Locating)) {
                     var10000 = true;
                     break label52;
                  }
               }

               var10000 = false;
            }

            if (var10000) {
               return false;
            } else {
               label46: {
                  if (entity instanceof TheCruncherEntity) {
                     TheCruncherEntity _datEntL2 = (TheCruncherEntity)entity;
                     if (_datEntL2.getEntityData().get(TheCruncherEntity.DATA_Targeting)) {
                        var10000 = true;
                        break label46;
                     }
                  }

                  var10000 = false;
               }

               if (var10000) {
                  return false;
               } else {
                  if (entity instanceof TheCruncherEntity) {
                     TheCruncherEntity _datEntL3 = (TheCruncherEntity)entity;
                     if (_datEntL3.getEntityData().get(TheCruncherEntity.DATA_Nerves_Damage)) {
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
