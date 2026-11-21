package com.groid.cinematics.added.cftd.procedures;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;

public class StateProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         double StateSelector = 0.0D;
         entity.getPersistentData().putString("PreviousPreviousState", entity.getPersistentData().getString("PreviousState"));
         entity.getPersistentData().putString("PreviousState", entity.getPersistentData().getString("State"));
         entity.getPersistentData().putDouble("IA", 0.0D);
         StateSelector = (double)Mth.nextInt(RandomSource.create(), 0, 9);
         if (StateSelector == 0.0D) {
            entity.getPersistentData().putString("State", "Stomp");
         }

         if (StateSelector == 1.0D) {
            entity.getPersistentData().putString("State", "Strike");
         }

         if (StateSelector == 2.0D) {
            entity.getPersistentData().putString("State", "Roar");
         }

         if (StateSelector == 3.0D) {
            entity.getPersistentData().putString("State", "Regen");
         }

         if (StateSelector == 4.0D) {
            entity.getPersistentData().putString("State", "Flames");
         }

         if (StateSelector == 5.0D) {
            entity.getPersistentData().putString("State", "Jump");
         }

         if (StateSelector == 6.0D) {
            entity.getPersistentData().putString("State", "WitherJump");
         }

         if (StateSelector == 7.0D) {
            entity.getPersistentData().putString("State", "Witherflames");
         }

         if (StateSelector == 8.0D) {
            entity.getPersistentData().putString("State", "Short");
         }

         if (StateSelector == 9.0D) {
            entity.getPersistentData().putString("State", "Wither_stomp");
         }

         if (entity.getPersistentData().getString("State").equals(entity.getPersistentData().getString("PreviousState")) || entity.getPersistentData().getString("State").equals(entity.getPersistentData().getString("PreviousPreviousState"))) {
            execute(world, x, y, z, entity);
         }

      }
   }
}
