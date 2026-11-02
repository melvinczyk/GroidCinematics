package com.groid.cinematics.added.mechmonstrosity.procedures;

import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class MBHIT03Procedure {
   public static void execute(LevelAccessor world, Entity entity) {
      if (entity != null) {
         Entity TAGS = null;
         double mjdis = 0.0;
         double dis = 0.0;
         double DX = 0.0;
         double DZ = 0.0;
         double rh = 0.0;
         if (!entity.level().isClientSide) {
            Vec3 _center = new Vec3(entity.getX(), entity.getY() + (double)entity.getBbHeight() * 0.6, entity.getZ());
            List _entfound = (List)world.getEntitiesOfClass(Entity.class, (new AABB(_center, _center)).inflate(5.0), (e) -> {
               return true;
            }).stream().sorted(Comparator.comparingDouble((_entcnd) -> {
               return _entcnd.distanceToSqr(_center);
            })).collect(Collectors.toList());
            Iterator var15 = _entfound.iterator();

            while(var15.hasNext()) {
               Entity entityiterator = (Entity)var15.next();
               if (entityiterator instanceof Arrow && !(entityiterator instanceof Arrow)) {
                  entityiterator.setDeltaMovement(new Vec3(entity.getLookAngle().x * 0.9, entity.getDeltaMovement().y(), entity.getLookAngle().z * 0.9));
               }
            }
         }

      }
   }
}
