package com.groid.cinematics.added.cftd.procedures;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.LevelAccessor;

public class Spawn2OTProcedure {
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
            Spawn2StateProcedure.execute(entity);
         }

         if (entity.getPersistentData().getString("State").equals("Jaw")) {
            Spawn2jawattackProcedure.execute(world, x, y, z, entity);
            if (entity.getPersistentData().getDouble("Patience") == 100.0D) {
               entity.getPersistentData().putDouble("IA", 0.0D);
               entity.getPersistentData().putDouble("Patience", 0.0D);
               entity.setSprinting(false);
               entity.getPersistentData().putBoolean("OnBattle", false);
            }
         }

         if (entity.getPersistentData().getString("State").equals("Right")) {
            Spawn2rightProcedure.execute(world, x, y, z, entity);
            if (entity.getPersistentData().getDouble("Patience") == 100.0D) {
               entity.getPersistentData().putDouble("IA", 0.0D);
               entity.getPersistentData().putDouble("Patience", 0.0D);
               entity.setSprinting(false);
               entity.getPersistentData().putBoolean("OnBattle", false);
            }
         }

         if (entity.getPersistentData().getString("State").equals("Left")) {
            Spawn2LeftProcedure.execute(world, x, y, z, entity);
            if (entity.getPersistentData().getDouble("Patience") == 100.0D) {
               entity.getPersistentData().putDouble("IA", 0.0D);
               entity.getPersistentData().putDouble("Patience", 0.0D);
               entity.setSprinting(false);
               entity.getPersistentData().putBoolean("OnBattle", false);
            }
         }

         if (entity.getPersistentData().getString("State").equals("Stomp1")) {
            Spawn2stomp1Procedure.execute(world, x, y, z, entity);
            if (entity.getPersistentData().getDouble("Patience") == 100.0D) {
               entity.getPersistentData().putDouble("IA", 0.0D);
               entity.getPersistentData().putDouble("Patience", 0.0D);
               entity.setSprinting(false);
               entity.getPersistentData().putBoolean("OnBattle", false);
            }
         }

         if (entity.getPersistentData().getString("State").equals("Stomp2")) {
            Spawn2Stomp2Procedure.execute(world, x, y, z, entity);
            if (entity.getPersistentData().getDouble("Patience") == 140.0D) {
               entity.getPersistentData().putDouble("IA", 0.0D);
               entity.getPersistentData().putDouble("Patience", 0.0D);
               entity.setSprinting(false);
               entity.getPersistentData().putBoolean("OnBattle", false);
            }
         }

         if (entity.getPersistentData().getString("State").equals("Roar")) {
            Spawn2RoarProcedure.execute(world, x, y, z, entity);
            if (entity.getPersistentData().getDouble("Patience") == 100.0D) {
               entity.getPersistentData().putDouble("IA", 0.0D);
               entity.getPersistentData().putDouble("Patience", 0.0D);
               entity.setSprinting(false);
               entity.getPersistentData().putBoolean("OnBattle", false);
            }
         }

         if (entity.getPersistentData().getString("State").equals("Summon")) {
            Spawn2summonProcedure.execute(world, x, y, z, entity);
            if (entity.getPersistentData().getDouble("Patience") == 100.0D) {
               entity.getPersistentData().putDouble("IA", 0.0D);
               entity.getPersistentData().putDouble("Patience", 0.0D);
               entity.setSprinting(false);
               entity.getPersistentData().putBoolean("OnBattle", false);
            }
         }

         if (entity.getPersistentData().getString("State").equals("dash")) {
            Spawn2jawdashProcedure.execute(world, x, y, z, entity);
            if (entity.getPersistentData().getDouble("Patience") == 100.0D) {
               entity.getPersistentData().putDouble("IA", 0.0D);
               entity.getPersistentData().putDouble("Patience", 0.0D);
               entity.setSprinting(false);
               entity.getPersistentData().putBoolean("OnBattle", false);
            }
         }

         if (entity.getPersistentData().getString("State").equals("low")) {
            Spawn2LowattackProcedure.execute(world, x, y, z, entity);
            if (entity.getPersistentData().getDouble("Patience") == 520.0D) {
               entity.getPersistentData().putDouble("IA", 0.0D);
               entity.getPersistentData().putDouble("Patience", 0.0D);
               entity.setSprinting(false);
               entity.getPersistentData().putBoolean("OnBattle", false);
            }
         }

         if (!entity.isAlive()) {
            entity.getPersistentData().putDouble("IA", 0.0D);
            entity.getPersistentData().putDouble("Patience", 0.0D);
            entity.setSprinting(false);
            entity.getPersistentData().putBoolean("OnBattle", false);
         }

      }
   }
}
