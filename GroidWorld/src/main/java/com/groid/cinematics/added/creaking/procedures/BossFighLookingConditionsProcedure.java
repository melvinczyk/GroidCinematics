package com.groid.cinematics.added.creaking.procedures;

import com.groid.cinematics.added.creaking.entity.CreakingBossfightEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;

public class BossFighLookingConditionsProcedure {
   public static boolean execute(Entity entity) {
      if (entity == null) {
         return false;
      } else {
         boolean var10000;
         label64: {
            if (entity instanceof CreakingBossfightEntity) {
               CreakingBossfightEntity _datEntL0 = (CreakingBossfightEntity)entity;
               if (_datEntL0.getEntityData().get(CreakingBossfightEntity.DATA_Locating)) {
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
               if (false /* GROID: was _mob.isAggressive(), which its own melee goal sets */) {
                  return false;
               }
            }

            label56: {
               if (entity instanceof CreakingBossfightEntity) {
                  CreakingBossfightEntity _datEntL2 = (CreakingBossfightEntity)entity;
                  if (_datEntL2.getEntityData().get(CreakingBossfightEntity.DATA_Spawning)) {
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
                  if (entity instanceof CreakingBossfightEntity) {
                     CreakingBossfightEntity _datEntL3 = (CreakingBossfightEntity)entity;
                     if (_datEntL3.getEntityData().get(CreakingBossfightEntity.DATA_Death)) {
                        var10000 = true;
                        break label50;
                     }
                  }

                  var10000 = false;
               }

               if (var10000) {
                  return false;
               } else {
                  if (entity instanceof CreakingBossfightEntity) {
                     CreakingBossfightEntity _datEntL4 = (CreakingBossfightEntity)entity;
                     if (_datEntL4.getEntityData().get(CreakingBossfightEntity.DATA_Attacking)) {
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
