package com.groid.cinematics.added.mechmonstrosity.procedures;

import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
import com.groid.cinematics.added.mechmonstrosity.entity.MBA05Entity;
import com.groid.cinematics.added.mechmonstrosity.entity.MechMonstrosityEntity;
import com.groid.cinematics.added.mechmonstrosity.entity.RocketEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class A131Procedure {
   public static void execute(LevelAccessor world, Entity entity) {
      if (entity != null) {
         double dis = 0.0;
         entity.getPersistentData().putBoolean("MBJUMP", true);
         Vec3 _center = new Vec3(entity.getX(), entity.getY(), entity.getZ());
         List _entfound = (List)world.getEntitiesOfClass(Entity.class, (new AABB(_center, _center)).inflate(55.0), (e) -> {
            return true;
         }).stream().sorted(Comparator.comparingDouble((_entcnd) -> {
            return _entcnd.distanceToSqr(_center);
         })).collect(Collectors.toList());
         Iterator var6 = _entfound.iterator();

         while(true) {
            Entity entityiterator;
            while(true) {
               if (!var6.hasNext()) {
                  return;
               }

               entityiterator = (Entity)var6.next();
               if (!(entityiterator instanceof ServerPlayer) && !(entityiterator instanceof Player) || !(new Object() {
                  public boolean checkGamemode(Entity _ent) {
                     if (_ent instanceof ServerPlayer _serverPlayer) {
                        return _serverPlayer.gameMode.getGameModeForPlayer() == GameType.CREATIVE;
                     } else if (_ent.level().isClientSide() && _ent instanceof Player _player) {
                        return Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()) != null && Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()).getGameMode() == GameType.CREATIVE;
                     } else {
                        return false;
                     }
                  }
               }).checkGamemode(entityiterator) && !(new Object() {
                  public boolean checkGamemode(Entity _ent) {
                     if (_ent instanceof ServerPlayer _serverPlayer) {
                        return _serverPlayer.gameMode.getGameModeForPlayer() == GameType.SPECTATOR;
                     } else if (_ent.level().isClientSide() && _ent instanceof Player _player) {
                        return Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()) != null && Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()).getGameMode() == GameType.SPECTATOR;
                     } else {
                        return false;
                     }
                  }
               }).checkGamemode(entityiterator)) {
                  break;
               }

               if (!(entityiterator instanceof MechMonstrosityEntity) && !(entityiterator instanceof RocketEntity) && !(entityiterator instanceof MBA05Entity)) {
                  LivingEntity var10000;
                  if (entity instanceof Mob) {
                     Mob _mobEnt = (Mob)entity;
                     var10000 = _mobEnt.getTarget();
                  } else {
                     var10000 = null;
                  }

                  if (var10000 == entityiterator) {
                     break;
                  }
               }
            }

            if (entity.getPersistentData().getBoolean("MBJUMP")) {
               entity.getPersistentData().putBoolean("MBJUMP", false);
               dis = Math.sqrt(Math.pow(entityiterator.getX() - entity.getX(), 2.0) + Math.pow(entityiterator.getY() - entity.getY(), 2.0) + Math.pow(entityiterator.getZ() - entity.getZ(), 2.0));
               entity.setDeltaMovement(new Vec3((entityiterator.getX() - entity.getX()) / dis / 2.0, (entityiterator.getY() + (double)entityiterator.getBbHeight() * 0.4 - entity.getY()) / dis / 2.0, (entityiterator.getZ() - entity.getZ()) / dis / 2.0));
            }
         }
      }
   }
}
