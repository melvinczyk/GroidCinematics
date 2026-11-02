package com.groid.cinematics.added.mechmonstrosity.procedures;

import com.groid.cinematics.added.mechmonstrosity.MechmonstrosityMod;
import com.groid.cinematics.added.mechmonstrosity.init.MechmonstrosityModAttributes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.level.LevelAccessor;

public class A08SETProcedure {
   public static void execute(LevelAccessor world, Entity entity) {
      if (entity != null) {
         if (entity.isAlive()) {
            if (entity instanceof Mob) {
               Mob _entity = (Mob)entity;
               _entity.getNavigation().stop();
            }

            MechmonstrosityMod.queueServerWork(1, () -> {
               MBLOOKProcedure.execute(world, entity);
            });
            MechmonstrosityMod.queueServerWork(5, () -> {
               entity.getPersistentData().putDouble("MBWALK", 1.0);
               ((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MECHMONSTROSITYDATA.get()).setBaseValue(8.0);
               ((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MMM.get()).setBaseValue(8.0);
            });
            MechmonstrosityMod.queueServerWork(7, () -> {
               ((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MECHMONSTROSITYDATA.get()).setBaseValue(8.0);
            });
            MechmonstrosityMod.queueServerWork(8, () -> {
               ((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MECHMONSTROSITYDATA.get()).setBaseValue(0.0);
            });
            MechmonstrosityMod.queueServerWork(10, () -> {
               ((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MECHMONSTROSITYDATA.get()).setBaseValue(0.0);
            });
            MechmonstrosityMod.queueServerWork(35, () -> {
               if (((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MMM.get()).getBaseValue() == 8.0) {
                  ((LivingEntity)entity).getAttribute((Attribute)MechmonstrosityModAttributes.MMM.get()).setBaseValue(9.0);
                  entity.getPersistentData().putDouble("MBWALK", 0.0);
               }

            });
         }

      }
   }
}
