package com.groid.cinematics.added.unnamed.procedures;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;

public class JadeBarrothChooseRandomSkillProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         double skillChoose = 0.0D;
         skillChoose = (double)Mth.nextInt(RandomSource.create(), 1, 5);
         if (skillChoose == 1.0D) {
            JadeBarrothHeadSlamProcedure.execute(world, x, y, z, entity);
         } else if (skillChoose == 2.0D) {
            JadeBarrothPersecutionProcedure.execute(world, x, y, z, entity);
         } else if (skillChoose == 3.0D) {
            JadeBarrothUppercutBiteProcedure.execute(world, x, y, z, entity);
         } else if (skillChoose == 4.0D) {
            JadeBarrothSkillTailSlamProcedure.execute(world, x, y, z, entity);
         } else if (skillChoose == 5.0D) {
            JadeBarrothSkillSnowthrowProcedure.execute(world, x, y, z, entity);
         }

      }
   }
}
