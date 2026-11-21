package com.groid.cinematics.added.mechmonstrosity.procedures;

import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
import com.groid.cinematics.added.mechmonstrosity.entity.MBA05Entity;
import com.groid.cinematics.added.mechmonstrosity.entity.MechMonstrosityEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class MBA05TICKProcedure {
   public static void execute(LevelAccessor world, Entity entity) {
      if (entity != null) {
         double DX = 0.0;
         double DZ = 0.0;
         double dis = 0.0;
         double mjdis = 0.0;
         entity.noCulling = true;
         if (!entity.level().isClientSide && entity.isAlive()) {
            dis = 1.0;
            DX = entity.getX() + entity.getLookAngle().x * dis;
            DZ = entity.getZ() + entity.getLookAngle().z * dis;
            if (world.getBlockState(BlockPos.containing(DX, entity.getY() + (double)entity.getBbHeight() * 0.7, DZ)).getBlock() != Blocks.AIR && world.getBlockState(BlockPos.containing(DX, entity.getY() + (double)entity.getBbHeight() * 0.2, DZ)).getBlock() != Blocks.AIR && world.getFluidState(BlockPos.containing(DX, entity.getY() + (double)entity.getBbHeight() * 0.5, DZ)).createLegacyBlock().getBlock() == Blocks.AIR && world.getFluidState(BlockPos.containing(DX, entity.getY() + (double)entity.getBbHeight() * 0.2, DZ)).createLegacyBlock().getBlock() == Blocks.AIR && !entity.level().isClientSide()) {
               entity.discard();
            }

            entity.setDeltaMovement(new Vec3(entity.getLookAngle().x * 1.8, 0.0, entity.getLookAngle().z * 1.8));
            dis = -2.0;
            DX = entity.getX() + entity.getLookAngle().x * dis;
            DZ = entity.getZ() + entity.getLookAngle().z * dis;
            if (world instanceof ServerLevel) {
               ServerLevel _level = (ServerLevel)world;
               _level.sendParticles(ParticleTypes.END_ROD, DX, entity.getY() + (double)entity.getBbHeight() * 0.7, DZ, 3, 0.2, 0.2, 0.2, 0.02);
            }

            Vec3 _center = new Vec3(entity.getX(), entity.getY(), entity.getZ());
            List _entfound = (List)world.getEntitiesOfClass(Entity.class, (new AABB(_center, _center)).inflate(2.5), (e) -> {
               return true;
            }).stream().sorted(Comparator.comparingDouble((_entcnd) -> {
               return _entcnd.distanceToSqr(_center);
            })).collect(Collectors.toList());
            Iterator var12 = _entfound.iterator();

            while(true) {
               Entity entityiterator;
               do {
                  if (!var12.hasNext()) {
                     entity.getPersistentData().putDouble("MBA05TICK", entity.getPersistentData().getDouble("MBA05TICK") + 1.0);
                     if (entity.getPersistentData().getDouble("MBA05TICK") >= 50.0) {
                        if (!entity.level().isClientSide()) {
                           entity.discard();
                        }

                        entity.hurt(entity.damageSources().fellOutOfWorld(), 10000.0F);
                     }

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

               if (!(entityiterator instanceof MechMonstrosityEntity) && !(entityiterator instanceof MBA05Entity) && entityiterator instanceof LivingEntity) {
                  dis = -0.5;
                  DX = entity.getX() + entity.getLookAngle().x * dis;
                  DZ = entity.getZ() + entity.getLookAngle().z * dis;
                  if (entity.getPersistentData().getDouble("MBA05TICK") <= 10.0) {
                     entityiterator.teleportTo(DX, entityiterator.getY(), DZ);
                     if (entityiterator instanceof ServerPlayer) {
                        ServerPlayer _serverPlayer = (ServerPlayer)entityiterator;
                        _serverPlayer.connection.teleport(DX, entityiterator.getY(), DZ, entityiterator.getYRot(), entityiterator.getXRot());
                     }
                  }

                  if (entityiterator instanceof Mob) {
                     entityiterator.hurt(entityiterator.damageSources().generic(), 15.0F);
                  } else {
                     entityiterator.hurt(entityiterator.damageSources().generic(), (float)Mth.nextInt(RandomSource.create(), 3, 8));
                  }

                  ItemStack var10000;
                  LivingEntity _entGetArmor;
                  if (entityiterator instanceof LivingEntity) {
                     _entGetArmor = (LivingEntity)entityiterator;
                     var10000 = _entGetArmor.getItemBySlot(EquipmentSlot.FEET);
                  } else {
                     var10000 = ItemStack.EMPTY;
                  }

                  ItemStack _ist = var10000;
                  if (_ist.hurt(1, RandomSource.create(), (ServerPlayer)null)) {
                     _ist.shrink(1);
                     _ist.setDamageValue(0);
                  }

                  if (entityiterator instanceof LivingEntity) {
                     _entGetArmor = (LivingEntity)entityiterator;
                     var10000 = _entGetArmor.getItemBySlot(EquipmentSlot.LEGS);
                  } else {
                     var10000 = ItemStack.EMPTY;
                  }

                  _ist = var10000;
                  if (_ist.hurt(1, RandomSource.create(), (ServerPlayer)null)) {
                     _ist.shrink(1);
                     _ist.setDamageValue(0);
                  }

                  if (entityiterator instanceof LivingEntity) {
                     _entGetArmor = (LivingEntity)entityiterator;
                     var10000 = _entGetArmor.getItemBySlot(EquipmentSlot.CHEST);
                  } else {
                     var10000 = ItemStack.EMPTY;
                  }

                  _ist = var10000;
                  if (_ist.hurt(1, RandomSource.create(), (ServerPlayer)null)) {
                     _ist.shrink(1);
                     _ist.setDamageValue(0);
                  }

                  if (entityiterator instanceof LivingEntity) {
                     _entGetArmor = (LivingEntity)entityiterator;
                     var10000 = _entGetArmor.getItemBySlot(EquipmentSlot.HEAD);
                  } else {
                     var10000 = ItemStack.EMPTY;
                  }

                  _ist = var10000;
                  if (_ist.hurt(1, RandomSource.create(), (ServerPlayer)null)) {
                     _ist.shrink(1);
                     _ist.setDamageValue(0);
                  }
               }
            }
         }
      }
   }
}
