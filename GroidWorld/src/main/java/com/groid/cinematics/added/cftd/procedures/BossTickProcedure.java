package com.groid.cinematics.added.cftd.procedures;

import com.groid.cinematics.added.cftd.entity.AgonysoulEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LevelAccessor;

public class BossTickProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         double StateSelector = 0.0D;
         float var10000;
         if (entity instanceof LivingEntity) {
            LivingEntity _livEnt = (LivingEntity)entity;
            var10000 = _livEnt.getHealth();
         } else {
            var10000 = -1.0F;
         }

         float var10001;
         if (entity instanceof LivingEntity) {
            LivingEntity _livEnt = (LivingEntity)entity;
            var10001 = _livEnt.getMaxHealth();
         } else {
            var10001 = -1.0F;
         }

         if (var10000 > var10001 / 2.0F) {
            BossOT1PhaseProcedure.execute(world, x, y, z, entity);
         } else {
            if (entity instanceof LivingEntity) {
               LivingEntity _livEnt = (LivingEntity)entity;
               var10000 = _livEnt.getHealth();
            } else {
               var10000 = -1.0F;
            }

            if (entity instanceof LivingEntity) {
               LivingEntity _livEnt = (LivingEntity)entity;
               var10001 = _livEnt.getMaxHealth();
            } else {
               var10001 = -1.0F;
            }

            if (var10000 < var10001 / 2.0F) {
               BossOT1PhaseProcedure.execute(world, x, y, z, entity);
               if (entity instanceof AgonysoulEntity) {
                  AgonysoulEntity animatable = (AgonysoulEntity)entity;
                  animatable.setTexture("bs2");
               }
            }
         }

      }
   }
}
