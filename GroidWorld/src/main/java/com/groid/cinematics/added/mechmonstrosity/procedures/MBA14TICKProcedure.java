package com.groid.cinematics.added.mechmonstrosity.procedures;

import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
import com.groid.cinematics.added.mechmonstrosity.entity.MBA14Entity;
import com.groid.cinematics.added.mechmonstrosity.entity.MechMonstrosityEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class MBA14TICKProcedure {
   public static void execute(LevelAccessor world, Entity entity) {
      if (entity != null) {
         double DX = 0.0;
         double DZ = 0.0;
         double dis = 0.0;
         entity.noCulling = true;
         if (!entity.level().isClientSide) {
            entity.setDeltaMovement(new Vec3(entity.getLookAngle().x * entity.getPersistentData().getDouble("MBA14SUM"), 0.0, entity.getLookAngle().z * entity.getPersistentData().getDouble("MBA14SUM")));
            dis = 1.0;
            DX = entity.getX() + entity.getLookAngle().x * dis;
            DZ = entity.getZ() + entity.getLookAngle().z * dis;
            if (world.getBlockState(BlockPos.containing(DX, entity.getY() + (double)entity.getBbHeight() * 0.7, DZ)).getBlock() != Blocks.AIR && world.getBlockState(BlockPos.containing(DX, entity.getY() + (double)entity.getBbHeight() * 0.2, DZ)).getBlock() != Blocks.AIR && world.getFluidState(BlockPos.containing(DX, entity.getY() + (double)entity.getBbHeight() * 0.5, DZ)).createLegacyBlock().getBlock() == Blocks.AIR && world.getFluidState(BlockPos.containing(DX, entity.getY() + (double)entity.getBbHeight() * 0.2, DZ)).createLegacyBlock().getBlock() == Blocks.AIR) {
               entity.setYRot(entity.getYRot() - (float)Mth.nextInt(RandomSource.create(), 130, 230));
               entity.setXRot(0.0F);
               entity.setYBodyRot(entity.getYRot());
               entity.setYHeadRot(entity.getYRot());
               entity.yRotO = entity.getYRot();
               entity.xRotO = entity.getXRot();
               if (entity instanceof LivingEntity) {
                  LivingEntity _entity = (LivingEntity)entity;
                  _entity.yBodyRotO = _entity.getYRot();
                  _entity.yHeadRotO = _entity.getYRot();
               }
            }

            dis = -2.0;
            DX = entity.getX() + entity.getLookAngle().x * dis;
            DZ = entity.getZ() + entity.getLookAngle().z * dis;
            Vec3 _center = new Vec3(entity.getX(), entity.getY(), entity.getZ());
            List _entfound = (List)world.getEntitiesOfClass(Entity.class, (new AABB(_center, _center)).inflate(0.75), (e) -> {
               return true;
            }).stream().sorted(Comparator.comparingDouble((_entcnd) -> {
               return _entcnd.distanceToSqr(_center);
            })).collect(Collectors.toList());
            Iterator var10 = _entfound.iterator();

            while(true) {
               Entity entityiterator;
               do {
                  if (!var10.hasNext()) {
                     entity.getPersistentData().putDouble("MBA14TICK", entity.getPersistentData().getDouble("MBA14TICK") + 1.0);
                     if (entity.getPersistentData().getDouble("MBA14TICK") >= 75.0) {
                        if (!entity.level().isClientSide()) {
                           entity.discard();
                        }

                        entity.hurt(entity.damageSources().fellOutOfWorld(), 10000.0F);
                     }

                     return;
                  }

                  entityiterator = (Entity)var10.next();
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

               if (!(entityiterator instanceof MechMonstrosityEntity) && !(entityiterator instanceof MBA14Entity) && entityiterator instanceof LivingEntity) {
                  entityiterator.hurt(entityiterator.damageSources().generic(), 2.0F);
                  entityiterator.setDeltaMovement(new Vec3((double)Mth.nextInt(RandomSource.create(), 0, 0), entityiterator.getDeltaMovement().y() - (double)Mth.nextInt(RandomSource.create(), 1, 5), (double)Mth.nextInt(RandomSource.create(), 0, 0)));
               }
            }
         }
      }
   }
}
