package com.groid.cinematics.added.cftd.procedures;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.LevelAccessor;

public class BossOT1PhaseProcedure {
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
            StateProcedure.execute(world, x, y, z, entity);
         }

         if (entity.getPersistentData().getString("State").equals("Stomp")) {
            BossStompProcedure.execute(world, x, y, z, entity);
            if (entity.getPersistentData().getDouble("Patience") == 80.0D) {
               entity.getPersistentData().putDouble("IA", 0.0D);
               entity.getPersistentData().putDouble("Patience", 0.0D);
               entity.setSprinting(false);
               entity.getPersistentData().putBoolean("OnBattle", false);
            }
         }

         if (entity.getPersistentData().getString("State").equals("Strike")) {
            BossStrikeProcedure.execute(world, x, y, z, entity);
            if (entity.getPersistentData().getDouble("Patience") == 100.0D) {
               entity.getPersistentData().putDouble("IA", 0.0D);
               entity.getPersistentData().putDouble("Patience", 0.0D);
               entity.setSprinting(false);
               entity.getPersistentData().putBoolean("OnBattle", false);
            }
         }

         if (entity.getPersistentData().getString("State").equals("Roar")) {
            BossRoarProcedure.execute(world, x, y, z, entity);
            if (entity.getPersistentData().getDouble("Patience") == 110.0D) {
               entity.getPersistentData().putDouble("IA", 0.0D);
               entity.getPersistentData().putDouble("Patience", 0.0D);
               entity.setSprinting(false);
               entity.getPersistentData().putBoolean("OnBattle", false);
            }
         }

         if (entity.getPersistentData().getString("State").equals("Regen")) {
            BossRegenProcedure.execute(world, x, y, z, entity);
            if (entity.getPersistentData().getDouble("Patience") == 110.0D) {
               entity.getPersistentData().putDouble("IA", 0.0D);
               entity.getPersistentData().putDouble("Patience", 0.0D);
               entity.setSprinting(false);
               entity.getPersistentData().putBoolean("OnBattle", false);
            }
         }

         if (entity.getPersistentData().getString("State").equals("Flames")) {
            BossflamesProcedure.execute(world, x, y, z, entity);
            if (entity.getPersistentData().getDouble("Patience") == 100.0D) {
               entity.getPersistentData().putDouble("IA", 0.0D);
               entity.getPersistentData().putDouble("Patience", 0.0D);
               entity.setSprinting(false);
               entity.getPersistentData().putBoolean("OnBattle", false);
            }
         }

         if (entity.getPersistentData().getString("State").equals("Jump")) {
            BossJumpProcedure.execute(world, x, y, z, entity);
            if (entity.getPersistentData().getDouble("Patience") == 100.0D) {
               entity.getPersistentData().putDouble("IA", 0.0D);
               entity.getPersistentData().putDouble("Patience", 0.0D);
               entity.setSprinting(false);
               entity.getPersistentData().putBoolean("OnBattle", false);
            }
         }

         if (entity.getPersistentData().getString("State").equals("Witherflames")) {
            WitherFlamesProcedure.execute(world, x, y, z, entity);
            if (entity.getPersistentData().getDouble("Patience") == 100.0D) {
               entity.getPersistentData().putDouble("IA", 0.0D);
               entity.getPersistentData().putDouble("Patience", 0.0D);
               entity.setSprinting(false);
               entity.getPersistentData().putBoolean("OnBattle", false);
            }
         }

         if (entity.getPersistentData().getString("State").equals("WitherJump")) {
            BossJump2Procedure.execute(world, x, y, z, entity);
            if (entity.getPersistentData().getDouble("Patience") == 100.0D) {
               entity.getPersistentData().putDouble("IA", 0.0D);
               entity.getPersistentData().putDouble("Patience", 0.0D);
               entity.setSprinting(false);
               entity.getPersistentData().putBoolean("OnBattle", false);
            }
         }

         if (entity.getPersistentData().getString("State").equals("Short")) {
            WitherroarProcedure.execute(world, x, y, z, entity);
            if (entity.getPersistentData().getDouble("Patience") == 100.0D) {
               entity.getPersistentData().putDouble("IA", 0.0D);
               entity.getPersistentData().putDouble("Patience", 0.0D);
               entity.setSprinting(false);
               entity.getPersistentData().putBoolean("OnBattle", false);
            }
         }

         if (entity.getPersistentData().getString("State").equals("Wither_stomp")) {
            WitherStompProcedure.execute(world, x, y, z, entity);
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
