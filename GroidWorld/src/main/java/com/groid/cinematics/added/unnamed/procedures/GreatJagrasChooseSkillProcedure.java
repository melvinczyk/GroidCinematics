package com.groid.cinematics.added.unnamed.procedures;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;

public class GreatJagrasChooseSkillProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         double skillChoose = 0.0D;
         skillChoose = (double)Mth.nextInt(RandomSource.create(), 1, 3);
         if (skillChoose == 1.0D) {
            GreatJagrasSkillHandswipeProcedure.execute(world, x, y, z, entity);
         } else if (skillChoose == 2.0D) {
            GreatJagrasSkillBloatProcedure.execute(world, x, y, z, entity);
         } else if (skillChoose == 3.0D) {
            GreatJagrasSkillTailslamProcedure.execute(world, x, y, z, entity);
         }

      }
   }
}
