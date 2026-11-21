package com.groid.cinematics.added.cftd.procedures;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.LevelAccessor;

public class SpawnOTProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         LivingEntity var10000;
         if (entity instanceof Mob) {
            Mob _mobEnt = (Mob)entity;
            var10000 = _mobEnt.getTarget();
         } else {
            var10000 = null;
         }

         if (var10000 != null) {
            entity.getPersistentData().putDouble("IA", entity.getPersistentData().getDouble("IA") + 1.0D);
         } else {
            entity.getPersistentData().putString("State", "Idle");
            entity.getPersistentData().putDouble("IA", 0.0D);
         }

         if (entity.getPersistentData().getString("State").equals("Idle") && entity.getPersistentData().getDouble("IA") == 20.0D) {
            SpawnStateProcedure.execute(entity);
         }

         if (entity.getPersistentData().getString("State").equals("Jaw")) {
            SpawnjawattackProcedure.execute(world, x, y, z, entity);
            if (entity.getPersistentData().getDouble("Patience") == 60.0D) {
               entity.getPersistentData().putDouble("IA", 0.0D);
               entity.getPersistentData().putDouble("Patience", 0.0D);
               entity.setSprinting(false);
               entity.getPersistentData().putBoolean("OnBattle", false);
            }
         }

         if (entity.getPersistentData().getString("State").equals("Right")) {
            SpawnrightProcedure.execute(world, x, y, z, entity);
            if (entity.getPersistentData().getDouble("Patience") == 60.0D) {
               entity.getPersistentData().putDouble("IA", 0.0D);
               entity.getPersistentData().putDouble("Patience", 0.0D);
               entity.setSprinting(false);
               entity.getPersistentData().putBoolean("OnBattle", false);
            }
         }

         if (entity.getPersistentData().getString("State").equals("Left")) {
            SpawnleftProcedure.execute(world, x, y, z, entity);
            if (entity.getPersistentData().getDouble("Patience") == 80.0D) {
               entity.getPersistentData().putDouble("IA", 0.0D);
               entity.getPersistentData().putDouble("Patience", 0.0D);
               entity.setSprinting(false);
               entity.getPersistentData().putBoolean("OnBattle", false);
            }
         }

         if (entity.getPersistentData().getString("State").equals("Stomp")) {
            SpawnstompProcedure.execute(world, x, y, z, entity);
            if (entity.getPersistentData().getDouble("Patience") == 100.0D) {
               entity.getPersistentData().putDouble("IA", 0.0D);
               entity.getPersistentData().putDouble("Patience", 0.0D);
               entity.setSprinting(false);
               entity.getPersistentData().putBoolean("OnBattle", false);
            }
         }

         if (entity.getPersistentData().getString("State").equals("Roar")) {
            SpawnroarProcedure.execute(world, x, y, z, entity);
            if (entity.getPersistentData().getDouble("Patience") == 120.0D) {
               entity.getPersistentData().putDouble("IA", 0.0D);
               entity.getPersistentData().putDouble("Patience", 0.0D);
               entity.setSprinting(false);
               entity.getPersistentData().putBoolean("OnBattle", false);
            }
         }

         if (entity.getPersistentData().getString("State").equals("Summon")) {
            SpawnsummonProcedure.execute(world, x, y, z, entity);
            if (entity.getPersistentData().getDouble("Patience") == 120.0D) {
               entity.getPersistentData().putDouble("IA", 0.0D);
               entity.getPersistentData().putDouble("Patience", 0.0D);
               entity.setSprinting(false);
               entity.getPersistentData().putBoolean("OnBattle", false);
            }
         }

         if (entity.getPersistentData().getString("State").equals("dash")) {
            SpawnjawdashProcedure.execute(world, x, y, z, entity);
            if (entity.getPersistentData().getDouble("Patience") == 100.0D) {
               entity.getPersistentData().putDouble("IA", 0.0D);
               entity.getPersistentData().putDouble("Patience", 0.0D);
               entity.setSprinting(false);
               entity.getPersistentData().putBoolean("OnBattle", false);
            }
         }

      }
   }
}
