package com.groid.cinematics.added.mechmonstrosity.procedures;

import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
import com.groid.cinematics.added.mechmonstrosity.entity.MechMonstrosityEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class MBTICKProcedure {
   public static void execute(LevelAccessor world, Entity entity) {
      if (entity != null) {
         entity.noCulling = true;
         if (!entity.level().isClientSide) {
            LivingEntity var10000;
            if (entity instanceof Mob) {
               Mob _mobEnt = (Mob)entity;
               var10000 = _mobEnt.getTarget();
            } else {
               var10000 = null;
            }

            if (var10000 != null) {
               if (entity.getPersistentData().getDouble("MBTICK") == 2.0) {
                  entity.getPersistentData().putBoolean("MBTICKTF", true);
                  Vec3 _center = new Vec3(entity.getX(), entity.getY(), entity.getZ());
                  List _entfound = (List)world.getEntitiesOfClass(Entity.class, (new AABB(_center, _center)).inflate(100.0), (e) -> {
                     return true;
                  }).stream().sorted(Comparator.comparingDouble((_entcnd) -> {
                     return _entcnd.distanceToSqr(_center);
                  })).collect(Collectors.toList());
                  Iterator var5 = _entfound.iterator();

                  label55:
                  while(true) {
                     do {
                        Entity entityiterator;
                        do {
                           if (!var5.hasNext()) {
                              break label55;
                           }

                           entityiterator = (Entity)var5.next();
                        } while(entityiterator instanceof MechMonstrosityEntity);

                        if (entity instanceof Mob) {
                           Mob _mobEnt = (Mob)entity;
                           var10000 = _mobEnt.getTarget();
                        } else {
                           var10000 = null;
                        }

                        if (var10000 == entityiterator) {
                           break;
                        }

                        if (entityiterator instanceof Mob) {
                           Mob _mobEnt = (Mob)entityiterator;
                           var10000 = _mobEnt.getTarget();
                        } else {
                           var10000 = null;
                        }
                     } while(var10000 != entity);

                     if (entity.getPersistentData().getBoolean("MBTICKTF")) {
                        entity.getPersistentData().putBoolean("MBTICKTF", false);
                        MBMODEProcedure.execute(world, entity);
                     }
                  }
               } else if (entity.getPersistentData().getDouble("MBTICK") >= 120.0) {
                  entity.getPersistentData().putDouble("MBTICK", 0.0);
               }

               entity.getPersistentData().putDouble("MBTICK", entity.getPersistentData().getDouble("MBTICK") + 1.0);
            }

            MBWALKProcedure.execute(world, entity);
            A02HIT02Procedure.execute(world, entity);
            A02HITProcedure.execute(world, entity);
            A041Procedure.execute(world, entity);
            MBA08TFProcedure.execute(world, entity);
            MBHPProcedure.execute(entity);
            MBATAGProcedure.execute(world, entity);
            A14Procedure.execute(world, entity);
         }

      }
   }
}
