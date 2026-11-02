package com.groid.cinematics.added.mechmonstrosity.procedures;

import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
import com.groid.cinematics.added.mechmonstrosity.entity.MechMonstrosityEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class A041Procedure {
   public static void execute(LevelAccessor world, Entity entity) {
      if (entity != null) {
         double DX = 0.0;
         double DZ = 0.0;
         double dis = 0.0;
         double DY = 0.0;
         if (entity.isAlive()) {
            dis = 4.5;
            DX = entity.getX() + entity.getLookAngle().x * dis;
            DZ = entity.getZ() + entity.getLookAngle().z * dis;
            Vec3 _center = new Vec3(DX, entity.getY() + (double)entity.getBbHeight() * 0.7, DZ);
            List _entfound = (List)world.getEntitiesOfClass(Entity.class, (new AABB(_center, _center)).inflate(50.0), (e) -> {
               return true;
            }).stream().sorted(Comparator.comparingDouble((_entcnd) -> {
               return _entcnd.distanceToSqr(_center);
            })).collect(Collectors.toList());
            Iterator var12 = _entfound.iterator();

            while(true) {
               Entity entityiterator;
               do {
                  if (!var12.hasNext()) {
                     return;
                  }

                  entityiterator = (Entity)var12.next();
               } while((entityiterator instanceof ServerPlayer || entityiterator instanceof Player) && ((new Object() {
                  public boolean checkGamemode(Entity _ent) {
                     if (_ent instanceof ServerPlayer _serverPlayer) {
                        return _serverPlayer.gameMode.getGameModeForPlayer() == GameType.CREATIVE;
                     } else if (_ent.level().isClientSide() && _ent instanceof Player _player) {
                        return Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()) != null && Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()).getGameMode() == GameType.CREATIVE;
                     } else {
                        return false;
                     }
                  }
               }).checkGamemode(entityiterator) || (new Object() {
                  public boolean checkGamemode(Entity _ent) {
                     if (_ent instanceof ServerPlayer _serverPlayer) {
                        return _serverPlayer.gameMode.getGameModeForPlayer() == GameType.SPECTATOR;
                     } else if (_ent.level().isClientSide() && _ent instanceof Player _player) {
                        return Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()) != null && Minecraft.getInstance().getConnection().getPlayerInfo(_player.getGameProfile().getId()).getGameMode() == GameType.SPECTATOR;
                     } else {
                        return false;
                     }
                  }
               }).checkGamemode(entityiterator)));

               if (!(entityiterator instanceof MechMonstrosityEntity) && entityiterator instanceof LivingEntity && entityiterator.getPersistentData().getDouble("MBA04HIT") > 0.0) {
                  entityiterator.teleportTo(DX + 2.7 * Math.cos(Math.toRadians((double)entity.getYRot())), entity.getY() + (double)entity.getBbHeight() * 0.8, DZ + 2.7 * Math.sin(Math.toRadians((double)entity.getYRot())));
                  if (entityiterator instanceof ServerPlayer) {
                     ServerPlayer _serverPlayer = (ServerPlayer)entityiterator;
                     _serverPlayer.connection.teleport(DX + 2.7 * Math.cos(Math.toRadians((double)entity.getYRot())), entity.getY() + (double)entity.getBbHeight() * 0.8, DZ + 2.7 * Math.sin(Math.toRadians((double)entity.getYRot())), entityiterator.getYRot(), entityiterator.getXRot());
                  }

                  entityiterator.setDeltaMovement(new Vec3(0.0, 0.0, 0.0));
                  entityiterator.makeStuckInBlock(Blocks.AIR.defaultBlockState(), new Vec3(0.25, 0.05, 0.25));
               }
            }
         }
      }
   }
}
