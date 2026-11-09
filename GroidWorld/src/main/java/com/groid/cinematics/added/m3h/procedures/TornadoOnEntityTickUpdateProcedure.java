package com.groid.cinematics.added.m3h.procedures;

import com.groid.cinematics.added.m3h.M3hBoot;
import java.util.Comparator;
import com.groid.cinematics.added.m3h.entity.BariothEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class TornadoOnEntityTickUpdateProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         Vec3 _center = new Vec3(x, y, z);

         for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center, _center)).inflate(2.0D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center))).toList()) {
            if (entityiterator != entity && !(entityiterator instanceof BariothEntity)) {
               entityiterator.push(entity.getX() - entityiterator.getX(), 0.0D, entity.getZ() - entityiterator.getZ());
            }
         }

      }
   }
}
