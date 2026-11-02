package com.groid.cinematics.added.mechmonstrosity.procedures;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;

public class MBMODESET03Procedure {
   public static void execute(LevelAccessor world, Entity entity) {
      if (entity != null) {
         if (entity.getPersistentData().getDouble("MODE03") >= 4.0) {
            if (entity.getPersistentData().getDouble("MODEJUMPNUM") <= 8.0) {
               if (Math.random() <= 0.5) {
                  A05SETProcedure.execute(world, entity);
               } else {
                  A07Procedure.execute(world, entity);
               }

               entity.getPersistentData().putDouble("MODE03", entity.getPersistentData().getDouble("MODE03") - 1.0);
            } else if (entity.getPersistentData().getDouble("MODEJUMPNUM") > 8.0 && entity.getPersistentData().getDouble("MODEJUMPNUM") <= 20.0) {
               if (Math.random() <= 0.5) {
                  A05SETProcedure.execute(world, entity);
               } else {
                  A07Procedure.execute(world, entity);
               }

               entity.getPersistentData().putDouble("MODE03", entity.getPersistentData().getDouble("MODE03") - 1.0);
            } else {
               A13SETProcedure.execute(world, entity);
               entity.getPersistentData().putDouble("MODE03", entity.getPersistentData().getDouble("MODE03") - 1.0);
            }
         } else if (entity.getPersistentData().getDouble("MODE03") < 4.0 && entity.getPersistentData().getDouble("MODE03") >= 3.0) {
            if (entity.getPersistentData().getDouble("MODEJUMPNUM") <= 8.0) {
               if (Math.random() <= 0.5) {
                  A02SETProcedure.execute(world, entity);
               } else {
                  A04SETProcedure.execute(world, entity);
               }

               entity.getPersistentData().putDouble("MODE03", entity.getPersistentData().getDouble("MODE03") - 1.0);
            } else if (entity.getPersistentData().getDouble("MODEJUMPNUM") > 8.0 && entity.getPersistentData().getDouble("MODEJUMPNUM") <= 20.0) {
               if (Math.random() <= 0.5) {
                  A09SETProcedure.execute(world, entity);
                  entity.getPersistentData().putDouble("MODE03", entity.getPersistentData().getDouble("MODE03") - 1.0);
               } else {
                  A17SETProcedure.execute(world, entity);
               }
            } else {
               A13SETProcedure.execute(world, entity);
               entity.getPersistentData().putDouble("MODE03", entity.getPersistentData().getDouble("MODE03") - 1.0);
            }
         } else if (entity.getPersistentData().getDouble("MODE03") < 3.0 && entity.getPersistentData().getDouble("MODE03") >= 2.0) {
            if (entity.getPersistentData().getDouble("MODEJUMPNUM") <= 8.0) {
               if (Math.random() <= 0.5) {
                  entity.getPersistentData().putDouble("MODEA06HIT", 8.0);
                  entity.getPersistentData().putDouble("MODEA06GL", 1.0);
                  A06SETProcedure.execute(world, entity);
               } else {
                  A01SETProcedure.execute(world, entity);
               }

               entity.getPersistentData().putDouble("MODE03", entity.getPersistentData().getDouble("MODE03") - 1.0);
            } else if (entity.getPersistentData().getDouble("MODEJUMPNUM") > 8.0 && entity.getPersistentData().getDouble("MODEJUMPNUM") <= 20.0) {
               if (Math.random() <= 0.5) {
                  A09SETProcedure.execute(world, entity);
               } else {
                  A10SETProcedure.execute(world, entity);
               }

               entity.getPersistentData().putDouble("MODE03", entity.getPersistentData().getDouble("MODE03") - 1.0);
            } else {
               A13SETProcedure.execute(world, entity);
               entity.getPersistentData().putDouble("MODE03", entity.getPersistentData().getDouble("MODE03") - 1.0);
            }
         } else if (entity.getPersistentData().getDouble("MODE03") < 2.0 && entity.getPersistentData().getDouble("MODE03") > 0.0) {
            if (entity.getPersistentData().getDouble("MODEJUMPNUM") <= 8.0) {
               if (Math.random() <= 0.5) {
                  A04SETProcedure.execute(world, entity);
               } else {
                  A16SETProcedure.execute(world, entity);
               }

               entity.getPersistentData().putDouble("MODE03", entity.getPersistentData().getDouble("MODE03") - 1.0);
            } else if (entity.getPersistentData().getDouble("MODEJUMPNUM") > 8.0 && entity.getPersistentData().getDouble("MODEJUMPNUM") <= 21.0) {
               if (Math.random() <= 0.5) {
                  A17SETProcedure.execute(world, entity);
               } else {
                  A10SETProcedure.execute(world, entity);
               }

               entity.getPersistentData().putDouble("MODE03", entity.getPersistentData().getDouble("MODE03") - 1.0);
            } else {
               if (Math.random() <= 0.9) {
                  A13SETProcedure.execute(world, entity);
               } else {
                  WALKSETProcedure.execute(world, entity);
               }

               entity.getPersistentData().putDouble("MODE03", entity.getPersistentData().getDouble("MODE03") - 1.0);
            }
         }

      }
   }
}
