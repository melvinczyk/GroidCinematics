package com.groid.cinematics.added.cftd.procedures;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;

public class MarbleStateProcedure {
   public static void execute(Entity entity) {
      if (entity != null) {
         double StateSelector = 0.0D;
         entity.getPersistentData().putString("PreviousPreviousState", entity.getPersistentData().getString("PreviousState"));
         entity.getPersistentData().putString("PreviousState", entity.getPersistentData().getString("State"));
         entity.getPersistentData().putDouble("IA", 0.0D);
         StateSelector = (double)Mth.nextInt(RandomSource.create(), 0, 10);
         if (StateSelector == 0.0D) {
            entity.getPersistentData().putString("State", "buff");
         }

         if (StateSelector == 1.0D) {
            entity.getPersistentData().putString("State", "attack");
         }

         if (StateSelector == 2.0D) {
            entity.getPersistentData().putString("State", "attack2");
         }

         if (StateSelector == 3.0D) {
            entity.getPersistentData().putString("State", "attack3");
         }

         if (StateSelector == 4.0D) {
            entity.getPersistentData().putString("State", "stomp");
         }

         if (StateSelector == 5.0D) {
            entity.getPersistentData().putString("State", "square_venom");
         }

         if (StateSelector == 6.0D) {
            entity.getPersistentData().putString("State", "dash");
         }

         if (StateSelector == 7.0D) {
            entity.getPersistentData().putString("State", "left_attack");
         }

         if (StateSelector == 8.0D) {
            entity.getPersistentData().putString("State", "square_despair");
         }

         if (StateSelector == 9.0D) {
            entity.getPersistentData().putString("State", "rage");
         }

         if (StateSelector == 10.0D) {
            entity.getPersistentData().putString("State", "combo");
         }

         if (entity.getPersistentData().getString("State").equals(entity.getPersistentData().getString("PreviousState")) || entity.getPersistentData().getString("State").equals(entity.getPersistentData().getString("PreviousPreviousState"))) {
            execute(entity);
         }

      }
   }
}
