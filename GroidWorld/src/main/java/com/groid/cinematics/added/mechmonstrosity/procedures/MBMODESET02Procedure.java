package com.groid.cinematics.added.mechmonstrosity.procedures;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;

public class MBMODESET02Procedure {
   public static void execute(LevelAccessor world, Entity entity) {
      if (entity != null) {
         if (entity.getPersistentData().getDouble("MODE02") >= 4.0) {
            if (entity.getPersistentData().getDouble("MODEJUMPNUM") <= 9.0) {
               if (Math.random() <= 0.5) {
                  A16SETProcedure.execute(world, entity);
               } else {
                  A01SETProcedure.execute(world, entity);
               }

               entity.getPersistentData().putDouble("MODE02", entity.getPersistentData().getDouble("MODE02") - 1.0);
            } else if (entity.getPersistentData().getDouble("MODEJUMPNUM") > 9.0 && entity.getPersistentData().getDouble("MODEJUMPNUM") <= 20.0) {
               A09SETProcedure.execute(world, entity);
               entity.getPersistentData().putDouble("MODE02", entity.getPersistentData().getDouble("MODE02") - 1.0);
            } else if (Math.random() <= 0.9) {
               A13SETProcedure.execute(world, entity);
            } else {
               WALKSETProcedure.execute(world, entity);
            }
         } else if (entity.getPersistentData().getDouble("MODE02") < 4.0 && entity.getPersistentData().getDouble("MODE02") >= 3.0) {
            if (entity.getPersistentData().getDouble("MODEJUMPNUM") <= 8.0) {
               entity.getPersistentData().putDouble("MODEA06GL", 1.0);
               entity.getPersistentData().putDouble("MODEA06HIT", 17.0);
               A06SETProcedure.execute(world, entity);
               entity.getPersistentData().putDouble("MODE02", entity.getPersistentData().getDouble("MODE02") - 1.0);
            } else if (entity.getPersistentData().getDouble("MODEJUMPNUM") > 8.0 && entity.getPersistentData().getDouble("MODEJUMPNUM") <= 20.0) {
               if (Math.random() <= 0.8) {
                  A17SETProcedure.execute(world, entity);
               } else {
                  A07Procedure.execute(world, entity);
                  entity.getPersistentData().putDouble("MODE02", entity.getPersistentData().getDouble("MODE02") - 1.0);
               }
            } else {
               A13SETProcedure.execute(world, entity);
            }
         } else if (entity.getPersistentData().getDouble("MODE02") < 3.0 && entity.getPersistentData().getDouble("MODE02") >= 2.0) {
            if (entity.getPersistentData().getDouble("MODEJUMPNUM") <= 8.0) {
               A07Procedure.execute(world, entity);
               entity.getPersistentData().putDouble("MODE02", entity.getPersistentData().getDouble("MODE02") - 0.5);
            } else if (entity.getPersistentData().getDouble("MODEJUMPNUM") > 8.0 && entity.getPersistentData().getDouble("MODEJUMPNUM") <= 20.0) {
               if (Math.random() <= 0.7) {
                  A05SETProcedure.execute(world, entity);
               } else if (Math.random() > 0.7 && Math.random() <= 0.98) {
                  A17SETProcedure.execute(world, entity);
               } else {
                  A10SETProcedure.execute(world, entity);
               }

               entity.getPersistentData().putDouble("MODE02", entity.getPersistentData().getDouble("MODE02") - 1.0);
            } else {
               if (Math.random() <= 0.8) {
                  A03SETProcedure.execute(world, entity);
               } else {
                  A13SETProcedure.execute(world, entity);
               }

               entity.getPersistentData().putDouble("MODE02", entity.getPersistentData().getDouble("MODE02") - 1.0);
            }
         } else if (entity.getPersistentData().getDouble("MODE02") < 2.0 && entity.getPersistentData().getDouble("MODE02") > 0.0) {
            if (entity.getPersistentData().getDouble("MODEJUMPNUM") <= 8.0) {
               if (Math.random() <= 0.5) {
                  A16SETProcedure.execute(world, entity);
               } else {
                  A12SETProcedure.execute(world, entity);
               }

               entity.getPersistentData().putDouble("MODE02", entity.getPersistentData().getDouble("MODE02") - 1.0);
            } else if (entity.getPersistentData().getDouble("MODEJUMPNUM") > 8.0 && entity.getPersistentData().getDouble("MODEJUMPNUM") <= 20.0) {
               if (Math.random() <= 0.5) {
                  A17SETProcedure.execute(world, entity);
               } else {
                  A09SETProcedure.execute(world, entity);
               }

               entity.getPersistentData().putDouble("MODE02", entity.getPersistentData().getDouble("MODE02") - 1.0);
            } else if (Math.random() <= 0.9) {
               A13SETProcedure.execute(world, entity);
               entity.getPersistentData().putDouble("MODE02", entity.getPersistentData().getDouble("MODE02") - 1.0);
            } else {
               A05SETProcedure.execute(world, entity);
            }
         }

      }
   }
}
