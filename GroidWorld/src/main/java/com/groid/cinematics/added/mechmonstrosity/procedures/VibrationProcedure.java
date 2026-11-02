package com.groid.cinematics.added.mechmonstrosity.procedures;

import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
import com.groid.cinematics.added.mechmonstrosity.MechmonstrosityMod;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class VibrationProcedure {
   public static void execute(LevelAccessor world, Entity entity) {
      if (entity != null) {
         double dis = 0.0;
         if (entity.isAlive()) {
            Vec3 _center = new Vec3(entity.getX(), entity.getY(), entity.getZ());
            List _entfound = (List)world.getEntitiesOfClass(Entity.class, (new AABB(_center, _center)).inflate(100.0), (e) -> {
               return true;
            }).stream().sorted(Comparator.comparingDouble((_entcnd) -> {
               return _entcnd.distanceToSqr(_center);
            })).collect(Collectors.toList());
            Iterator var6 = _entfound.iterator();

            while(true) {
               Entity entityiterator;
               do {
                  if (!var6.hasNext()) {
                     return;
                  }

                  entityiterator = (Entity)var6.next();
               } while(!(entityiterator instanceof Player) && !(entityiterator instanceof ServerPlayer));

               dis = 1.0;

               for(int index0 = 0; index0 < 8; ++index0) {
                  final Entity f_entityiterator = entityiterator;
                  MechmonstrosityMod.queueServerWork((int)dis, () -> {
                     ServerPlayer _serverPlayer;
                     if (f_entityiterator.getPersistentData().getBoolean("MB_set")) {
                        f_entityiterator.teleportTo(f_entityiterator.getX(), f_entityiterator.getY() + Mth.nextDouble(RandomSource.create(), 0.4, 0.75), f_entityiterator.getZ());
                        if (f_entityiterator instanceof ServerPlayer) {
                           _serverPlayer = (ServerPlayer)f_entityiterator;
                           _serverPlayer.connection.teleport(f_entityiterator.getX(), f_entityiterator.getY() + Mth.nextDouble(RandomSource.create(), 0.4, 0.75), f_entityiterator.getZ(), f_entityiterator.getYRot(), f_entityiterator.getXRot());
                        }

                        f_entityiterator.getPersistentData().putBoolean("MB_set", false);
                     } else {
                        f_entityiterator.teleportTo(f_entityiterator.getX(), f_entityiterator.getY() - Mth.nextDouble(RandomSource.create(), 0.4, 0.5), f_entityiterator.getZ());
                        if (f_entityiterator instanceof ServerPlayer) {
                           _serverPlayer = (ServerPlayer)f_entityiterator;
                           _serverPlayer.connection.teleport(f_entityiterator.getX(), f_entityiterator.getY() - Mth.nextDouble(RandomSource.create(), 0.4, 0.5), f_entityiterator.getZ(), f_entityiterator.getYRot(), f_entityiterator.getXRot());
                        }

                        f_entityiterator.getPersistentData().putBoolean("MB_set", true);
                     }

                  });
                  ++dis;
               }
            }
         }
      }
   }
}
