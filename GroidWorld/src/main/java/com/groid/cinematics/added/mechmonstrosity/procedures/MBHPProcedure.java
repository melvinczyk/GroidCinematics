package com.groid.cinematics.added.mechmonstrosity.procedures;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

public class MBHPProcedure {
   public static void execute(Entity entity) {
      if (entity != null) {
         LivingEntity _livEnt;
         if (entity.getPersistentData().getDouble("MBHPTICK") >= 35.0) {
            entity.getPersistentData().putDouble("MBHPTICK", 0.0);
            CompoundTag var10000 = entity.getPersistentData();
            double var10002;
            if (entity instanceof LivingEntity) {
               _livEnt = (LivingEntity)entity;
               var10002 = (double)_livEnt.getHealth();
            } else {
               var10002 = -1.0;
            }

            var10000.putDouble("MBHP", var10002);
         }

         float var4;
         if (entity instanceof LivingEntity) {
            _livEnt = (LivingEntity)entity;
            var4 = _livEnt.getHealth();
         } else {
            var4 = -1.0F;
         }

         if ((double)var4 < entity.getPersistentData().getDouble("MBHP") - 20.0) {
            if (entity instanceof LivingEntity) {
               LivingEntity _livEnt2 = (LivingEntity)entity;
               var4 = _livEnt2.getHealth();
            } else {
               var4 = -1.0F;
            }

            if (var4 >= 1.0F && entity instanceof LivingEntity) {
               LivingEntity _entity = (LivingEntity)entity;
               _entity.setHealth((float)(entity.getPersistentData().getDouble("MBHP") - 20.0));
            }
         }

         entity.getPersistentData().putDouble("MBHPTICK", entity.getPersistentData().getDouble("MBHPTICK") + 1.0);
      }
   }
}
