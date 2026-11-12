package com.groid.cinematics.added.cftd.procedures;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.LevelAccessor;

public class MarbleOTProcedure {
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
            MarbleStateProcedure.execute(entity);
         }

         if (entity.getPersistentData().getString("State").equals("buff")) {
            MarblebuffProcedure.execute(world, x, y, z, entity);
            if (entity.getPersistentData().getDouble("Patience") == 60.0D) {
               entity.getPersistentData().putDouble("IA", 0.0D);
               entity.getPersistentData().putDouble("Patience", 0.0D);
               entity.setSprinting(false);
               entity.getPersistentData().putBoolean("OnBattle", false);
            }
         }

         if (entity.getPersistentData().getString("State").equals("attack")) {
            MarbleattackProcedure.execute(world, x, y, z, entity);
            if (entity.getPersistentData().getDouble("Patience") == 70.0D) {
               entity.getPersistentData().putDouble("IA", 0.0D);
               entity.getPersistentData().putDouble("Patience", 0.0D);
               entity.setSprinting(false);
               entity.getPersistentData().putBoolean("OnBattle", false);
            }
         }

         if (entity.getPersistentData().getString("State").equals("attack2")) {
            Marbleattack2Procedure.execute(world, x, y, z, entity);
            if (entity.getPersistentData().getDouble("Patience") == 140.0D) {
               entity.getPersistentData().putDouble("IA", 0.0D);
               entity.getPersistentData().putDouble("Patience", 0.0D);
               entity.setSprinting(false);
               entity.getPersistentData().putBoolean("OnBattle", false);
            }
         }

         if (entity.getPersistentData().getString("State").equals("attack3")) {
            Marbleattack3Procedure.execute(world, x, y, z, entity);
            if (entity.getPersistentData().getDouble("Patience") == 60.0D) {
               entity.getPersistentData().putDouble("IA", 0.0D);
               entity.getPersistentData().putDouble("Patience", 0.0D);
               entity.setSprinting(false);
               entity.getPersistentData().putBoolean("OnBattle", false);
            }
         }

         if (entity.getPersistentData().getString("State").equals("stomp")) {
            MarblestompProcedure.execute(world, x, y, z, entity);
            if (entity.getPersistentData().getDouble("Patience") == 90.0D) {
               entity.getPersistentData().putDouble("IA", 0.0D);
               entity.getPersistentData().putDouble("Patience", 0.0D);
               entity.setSprinting(false);
               entity.getPersistentData().putBoolean("OnBattle", false);
            }
         }

         if (entity.getPersistentData().getString("State").equals("square_venom")) {
            MarblesquarevenomProcedure.execute(world, x, y, z, entity);
            if (entity.getPersistentData().getDouble("Patience") == 240.0D) {
               entity.getPersistentData().putDouble("IA", 0.0D);
               entity.getPersistentData().putDouble("Patience", 0.0D);
               entity.setSprinting(false);
               entity.getPersistentData().putBoolean("OnBattle", false);
            }
         }

         if (entity.getPersistentData().getString("State").equals("square_despair")) {
            MarblesquarerepairProcedure.execute(world, x, y, z, entity);
            if (entity.getPersistentData().getDouble("Patience") == 240.0D) {
               entity.getPersistentData().putDouble("IA", 0.0D);
               entity.getPersistentData().putDouble("Patience", 0.0D);
               entity.setSprinting(false);
               entity.getPersistentData().putBoolean("OnBattle", false);
            }
         }

         if (entity.getPersistentData().getString("State").equals("dash")) {
            MarbledashProcedure.execute(world, x, y, z, entity);
            if (entity.getPersistentData().getDouble("Patience") == 70.0D) {
               entity.getPersistentData().putDouble("IA", 0.0D);
               entity.getPersistentData().putDouble("Patience", 0.0D);
               entity.setSprinting(false);
               entity.getPersistentData().putBoolean("OnBattle", false);
            }
         }

         if (entity.getPersistentData().getString("State").equals("left_attack")) {
            MarbleleftProcedure.execute(world, x, y, z, entity);
            if (entity.getPersistentData().getDouble("Patience") == 70.0D) {
               entity.getPersistentData().putDouble("IA", 0.0D);
               entity.getPersistentData().putDouble("Patience", 0.0D);
               entity.setSprinting(false);
               entity.getPersistentData().putBoolean("OnBattle", false);
            }
         }

         if (entity.getPersistentData().getString("State").equals("rage")) {
            MarblerageProcedure.execute(world, x, y, z, entity);
            if (entity.getPersistentData().getDouble("Patience") == 60.0D) {
               entity.getPersistentData().putDouble("IA", 0.0D);
               entity.getPersistentData().putDouble("Patience", 0.0D);
               entity.setSprinting(false);
               entity.getPersistentData().putBoolean("OnBattle", false);
            }
         }

         if (entity.getPersistentData().getString("State").equals("combo")) {
            MarblecomboProcedure.execute(world, x, y, z, entity);
            if (entity.getPersistentData().getDouble("Patience") == 140.0D) {
               entity.getPersistentData().putDouble("IA", 0.0D);
               entity.getPersistentData().putDouble("Patience", 0.0D);
               entity.setSprinting(false);
               entity.getPersistentData().putBoolean("OnBattle", false);
            }
         }

      }
   }
}
