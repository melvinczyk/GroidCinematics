package com.groid.cinematics.added.creaking.procedures;

import com.groid.cinematics.added.creaking.CkBoot;
import com.groid.cinematics.added.creaking.entity.EmberFlyEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;

public class EmberFlyOnInitialEntitySpawnProcedure {
   public static void execute(LevelAccessor world, Entity entity) {
      if (entity != null) {
         if (entity instanceof EmberFlyEntity) {
            EmberFlyEntity _datEntSetL = (EmberFlyEntity)entity;
            _datEntSetL.getEntityData().set(EmberFlyEntity.DATA_Spawned, true);
         }

         CkBoot.queueServerWork(40, () -> {
            if (entity instanceof EmberFlyEntity _datEntSetL) {
               _datEntSetL.getEntityData().set(EmberFlyEntity.DATA_Spawned, false);
            }

         });
      }
   }
}
