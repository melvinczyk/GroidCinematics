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

public class MBMODEProcedure {
   public static void execute(LevelAccessor world, Entity entity) {
      if (entity != null) {
         double Skills = 0.0;
         entity.getPersistentData().putDouble("MODEJUMPNUM", 2.0);
         entity.getPersistentData().putBoolean("MBMODETF", true);
         Vec3 _center = new Vec3(entity.getX(), entity.getY(), entity.getZ());
         List _entfound = (List)world.getEntitiesOfClass(Entity.class, (new AABB(_center, _center)).inflate(100.0), (e) -> {
            return true;
         }).stream().sorted(Comparator.comparingDouble((_entcnd) -> {
            return _entcnd.distanceToSqr(_center);
         })).collect(Collectors.toList());
         Iterator var6 = _entfound.iterator();

         while(var6.hasNext()) {
            Entity entityiterator = (Entity)var6.next();
            LivingEntity var10000;
            if (entity instanceof Mob) {
               Mob _mobEnt = (Mob)entity;
               var10000 = _mobEnt.getTarget();
            } else {
               var10000 = null;
            }

            if (var10000 == entityiterator && !(entityiterator instanceof MechMonstrosityEntity) && entity.getPersistentData().getBoolean("MBMODETF")) {
               entity.getPersistentData().putBoolean("MBMODETF", false);
               entity.getPersistentData().putDouble("MODEJUMPNUM", (new Vec3(entity.getX(), entity.getY(), entity.getZ())).distanceTo(new Vec3(entityiterator.getX(), entityiterator.getY(), entityiterator.getZ())));
            }
         }

         if (entity.getPersistentData().getDouble("MODE01") <= 0.0 && entity.getPersistentData().getDouble("MODE02") <= 0.0 && entity.getPersistentData().getDouble("MODE03") <= 0.0) {
            if (Math.random() <= 0.35) {
               entity.getPersistentData().putDouble("MODE03", 4.0);
            } else if (Math.random() > 0.35 && Math.random() <= 0.7) {
               entity.getPersistentData().putDouble("MODE02", 4.0);
            } else {
               entity.getPersistentData().putDouble("MODE01", 4.0);
            }
         }

         if (entity.getPersistentData().getDouble("MODE01") > 0.0) {
            MBMODESETProcedure.execute(world, entity);
         }

         if (entity.getPersistentData().getDouble("MODE02") > 0.0) {
            MBMODESET02Procedure.execute(world, entity);
         }

         if (entity.getPersistentData().getDouble("MODE03") > 0.0) {
            MBMODESET03Procedure.execute(world, entity);
         }

      }
   }
}
