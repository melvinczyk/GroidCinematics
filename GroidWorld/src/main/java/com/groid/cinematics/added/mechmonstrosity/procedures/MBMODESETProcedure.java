package com.groid.cinematics.added.mechmonstrosity.procedures;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;

public class MBMODESETProcedure {
   public static void execute(LevelAccessor world, Entity entity) {
      if (entity != null) {
         if (entity.getPersistentData().getDouble("MODE01") >= 4.0) {
            if (entity.getPersistentData().getDouble("MODEJUMPNUM") <= 8.0) {
               if (Math.random() <= 0.35) {
                  A12SETProcedure.execute(world, entity);
               } else if (Math.random() > 0.35 && Math.random() <= 0.7) {
                  entity.getPersistentData().putDouble("MODEA06HIT", 6.0);
                  entity.getPersistentData().putDouble("MODEA06GL", 0.5);
                  A06SETProcedure.execute(world, entity);
               } else {
                  A01SETProcedure.execute(world, entity);
               }

               entity.getPersistentData().putDouble("MODE01", entity.getPersistentData().getDouble("MODE01") - 1.0);
            } else if (entity.getPersistentData().getDouble("MODEJUMPNUM") > 8.0 && entity.getPersistentData().getDouble("MODEJUMPNUM") <= 20.0) {
               if (Math.random() <= 0.5) {
                  A09SETProcedure.execute(world, entity);
               } else {
                  A17SETProcedure.execute(world, entity);
               }

               entity.getPersistentData().putDouble("MODE01", entity.getPersistentData().getDouble("MODE01") - 1.0);
            } else {
               if (Math.random() <= 0.9) {
                  A13SETProcedure.execute(world, entity);
               } else {
                  WALKSETProcedure.execute(world, entity);
               }

               entity.getPersistentData().putDouble("MODE01", entity.getPersistentData().getDouble("MODE01") - 1.0);
            }
         } else if (entity.getPersistentData().getDouble("MODE01") < 4.0 && entity.getPersistentData().getDouble("MODE01") >= 3.0) {
            if (entity.getPersistentData().getDouble("MODEJUMPNUM") <= 8.0) {
               if (Math.random() <= 0.35) {
                  A07Procedure.execute(world, entity);
               } else if (Math.random() > 0.35 && Math.random() <= 0.6) {
                  A02SETProcedure.execute(world, entity);
               } else {
                  A12SETProcedure.execute(world, entity);
               }

               entity.getPersistentData().putDouble("MODE01", entity.getPersistentData().getDouble("MODE01") - 1.0);
            } else if (entity.getPersistentData().getDouble("MODEJUMPNUM") > 8.0 && entity.getPersistentData().getDouble("MODEJUMPNUM") <= 20.0) {
               if (Math.random() <= 0.5) {
                  A17SETProcedure.execute(world, entity);
               } else {
                  A09SETProcedure.execute(world, entity);
               }

               entity.getPersistentData().putDouble("MODE01", entity.getPersistentData().getDouble("MODE01") - 1.0);
            } else {
               A13SETProcedure.execute(world, entity);
            }
         } else if (entity.getPersistentData().getDouble("MODE01") < 3.0 && entity.getPersistentData().getDouble("MODE01") >= 2.0) {
            if (entity.getPersistentData().getDouble("MODEJUMPNUM") <= 8.0) {
               if (Math.random() <= 0.5) {
                  A16SETProcedure.execute(world, entity);
               } else {
                  entity.getPersistentData().putDouble("MODEA06GL", 1.0);
                  entity.getPersistentData().putDouble("MODEA06HIT", (double)Mth.nextInt(RandomSource.create(), 6, 15));
                  A06SETProcedure.execute(world, entity);
               }

               entity.getPersistentData().putDouble("MODE01", entity.getPersistentData().getDouble("MODE01") - 1.0);
            } else if (entity.getPersistentData().getDouble("MODEJUMPNUM") > 8.0 && entity.getPersistentData().getDouble("MODEJUMPNUM") <= 20.0) {
               if (Math.random() <= 0.1) {
                  A07Procedure.execute(world, entity);
               } else {
                  A17SETProcedure.execute(world, entity);
               }

               entity.getPersistentData().putDouble("MODE01", entity.getPersistentData().getDouble("MODE01") - 1.0);
            } else {
               A13SETProcedure.execute(world, entity);
               entity.getPersistentData().putDouble("MODE01", entity.getPersistentData().getDouble("MODE01") - 1.0);
            }
         } else if (entity.getPersistentData().getDouble("MODE01") < 2.0 && entity.getPersistentData().getDouble("MODE01") > 0.0) {
            if (entity.getPersistentData().getDouble("MODEJUMPNUM") <= 8.0) {
               if (Math.random() <= 0.6) {
                  A04SETProcedure.execute(world, entity);
               } else {
                  A02SETProcedure.execute(world, entity);
               }

               entity.getPersistentData().putDouble("MODE01", entity.getPersistentData().getDouble("MODE01") - 1.0);
            } else if (entity.getPersistentData().getDouble("MODEJUMPNUM") > 8.0 && entity.getPersistentData().getDouble("MODEJUMPNUM") <= 20.0) {
               if (Math.random() <= 0.5) {
                  A10SETProcedure.execute(world, entity);
               } else {
                  A09SETProcedure.execute(world, entity);
               }

               entity.getPersistentData().putDouble("MODE01", entity.getPersistentData().getDouble("MODE01") - 1.0);
            } else {
               A13SETProcedure.execute(world, entity);
               entity.getPersistentData().putDouble("MODE01", entity.getPersistentData().getDouble("MODE01") - 1.0);
            }
         }

      }
   }
}
