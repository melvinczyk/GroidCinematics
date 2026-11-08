package com.groid.cinematics.added.m3h.procedures;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;

public class AggroProcedureProcedure {
   public static void execute(Entity entity, Entity sourceentity) {
      if (entity != null && sourceentity != null) {
         if (sourceentity instanceof LivingEntity && entity instanceof Mob) {
            Mob _entity = (Mob)entity;
            if (sourceentity instanceof LivingEntity) {
               LivingEntity _ent = (LivingEntity)sourceentity;
               _entity.setTarget(_ent);
            }
         }

      }
   }
}
