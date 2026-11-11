package com.groid.cinematics.added.unnamed.procedures;

import com.groid.cinematics.added.unnamed.entity.StygianZinogreEntity;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.LevelAccessor;

public class StygianZinogreChooseRandomSkillProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      boolean var16;   // GROID: the decompiler left out its declaration
      if (entity != null) {
         double skillChoose = 0.0D;
         double Chance = 0.0D;
         skillChoose = (double)Mth.nextInt(RandomSource.create(), 1, 4);
         float var10000;
         if (entity instanceof LivingEntity) {
            LivingEntity _livEnt = (LivingEntity)entity;
            var10000 = _livEnt.getHealth();
         } else {
            var10000 = -1.0F;
         }

         if (var10000 <= 300.0F) {
            label35: {
               if (entity instanceof StygianZinogreEntity) {
                  StygianZinogreEntity _datEntL2 = (StygianZinogreEntity)entity;
                  if (_datEntL2.getEntityData().get(StygianZinogreEntity.DATA_enragedIsTrue)) {
                     var16 = true;
                     break label35;
                  }
               }

               var16 = false;
            }

            if (!var16) {
               Chance = (double)Mth.nextInt(RandomSource.create(), 1, 4);
               if (Chance == 2.0D) {
                  StygianZinogreSkillRoarProcedure.execute(world, x, y, z, entity);
               } else {
                  execute(world, x, y, z, entity);
               }

               return;
            }
         }

         if (skillChoose == 1.0D) {
            StygianZinogreSkillBiteProcedure.execute(world, x, y, z, entity);
         } else if (skillChoose == 2.0D) {
            StygianZinogreSkillGroundSmashProcedure.execute(world, x, y, z, entity);
         } else if (skillChoose == 3.0D) {
            StygianZinogreSkillSlashProcedure.execute(world, x, y, z, entity);
         }

      }
   }
}
