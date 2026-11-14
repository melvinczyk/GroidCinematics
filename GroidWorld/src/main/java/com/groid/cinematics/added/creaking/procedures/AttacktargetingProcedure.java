package com.groid.cinematics.added.creaking.procedures;

import com.groid.cinematics.added.creaking.entity.TheCruncherEntity;
import net.minecraft.world.entity.Entity;

public class AttacktargetingProcedure {
   public static boolean execute(Entity entity) {
      if (entity == null) {
         return false;
      } else {
         if (entity instanceof TheCruncherEntity) {
            TheCruncherEntity _datEntL0 = (TheCruncherEntity)entity;
            if (_datEntL0.getEntityData().get(TheCruncherEntity.DATA_Atrtack_Targeting)) {
               return true;
            }
         }

         return false;
      }
   }
}
