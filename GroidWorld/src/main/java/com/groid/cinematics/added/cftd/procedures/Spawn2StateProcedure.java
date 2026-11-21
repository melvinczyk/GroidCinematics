package com.groid.cinematics.added.cftd.procedures;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;

public class Spawn2StateProcedure {
   public static void execute(Entity entity) {
      if (entity != null) {
         double StateSelector = 0.0D;
         entity.getPersistentData().putString("PreviousPreviousState", entity.getPersistentData().getString("PreviousState"));
         entity.getPersistentData().putString("PreviousState", entity.getPersistentData().getString("State"));
         entity.getPersistentData().putDouble("IA", 0.0D);
         StateSelector = (double)Mth.nextInt(RandomSource.create(), 0, 9);
         if (StateSelector == 0.0D) {
            entity.getPersistentData().putString("State", "Jaw");
         }

         if (StateSelector == 1.0D) {
            entity.getPersistentData().putString("State", "Right");
         }

         if (StateSelector == 2.0D) {
            entity.getPersistentData().putString("State", "Left");
         }

         if (StateSelector == 3.0D) {
            entity.getPersistentData().putString("State", "Stomp1");
         }

         if (StateSelector == 4.0D) {
            entity.getPersistentData().putString("State", "Roar");
         }

         if (StateSelector == 5.0D) {
            entity.getPersistentData().putString("State", "Summon");
         }

         if (StateSelector == 6.0D) {
            entity.getPersistentData().putString("State", "dash");
         }

         if (StateSelector == 8.0D) {
            entity.getPersistentData().putString("State", "Stomp2");
         }

         if (StateSelector == 9.0D) {
            entity.getPersistentData().putString("State", "low");
         }

         if (entity.getPersistentData().getString("State").equals(entity.getPersistentData().getString("PreviousState")) || entity.getPersistentData().getString("State").equals(entity.getPersistentData().getString("PreviousPreviousState"))) {
            execute(entity);
         }

      }
   }
}
