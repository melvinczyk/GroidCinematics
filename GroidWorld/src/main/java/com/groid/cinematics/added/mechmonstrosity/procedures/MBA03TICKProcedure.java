package com.groid.cinematics.added.mechmonstrosity.procedures;

import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
import com.groid.cinematics.added.mechmonstrosity.entity.MechMonstrosityEntity;
import com.groid.cinematics.added.mechmonstrosity.init.MechmonstrosityModParticleTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

public class MBA03TICKProcedure {
   public static void execute(LevelAccessor world, Entity entity, Entity immediatesourceentity) {
      if (entity != null && immediatesourceentity != null) {
         double DX = 0.0;
         double DY = 0.0;
         double DZ = 0.0;
         double dis = 0.0;
         double mjdis = 0.0;
         immediatesourceentity.noCulling = true;
         if (!immediatesourceentity.level().isClientSide) {
            immediatesourceentity.clearFire();
            immediatesourceentity.setNoGravity(true);
            dis = -1.0;
            DX = immediatesourceentity.getX() + immediatesourceentity.getLookAngle().x * dis;
            DY = immediatesourceentity.getY() + immediatesourceentity.getLookAngle().y * dis;
            DZ = immediatesourceentity.getZ() + immediatesourceentity.getLookAngle().z * dis;
            ServerLevel _level;
            if (world instanceof ServerLevel) {
               _level = (ServerLevel)world;
               _level.sendParticles((SimpleParticleType)MechmonstrosityModParticleTypes.A_03FIRE.get(), DX, immediatesourceentity.getY() + (double)immediatesourceentity.getBbHeight() * 0.2, DZ, 1, 0.02, 0.02, 0.02, 0.02);
            }

            List _entfound;
            Iterator var15;
            Entity entityiterator;
            Vec3 _center;
            if (immediatesourceentity.getPersistentData().getDouble("MBA03TICK") >= (double)Mth.nextInt(RandomSource.create(), 40, 60)) {
               if (!immediatesourceentity.level().isClientSide()) {
                  immediatesourceentity.discard();
               }

               if (world instanceof ServerLevel) {
                  _level = (ServerLevel)world;
                  _level.sendParticles(ParticleTypes.LARGE_SMOKE, immediatesourceentity.getX(), immediatesourceentity.getY() + 0.5, immediatesourceentity.getZ(), 6, 0.1, 0.1, 0.1, 0.05);
               }

               if (world instanceof ServerLevel) {
                  _level = (ServerLevel)world;
                  _level.sendParticles(ParticleTypes.LAVA, immediatesourceentity.getX(), immediatesourceentity.getY() + 0.5, immediatesourceentity.getZ(), 6, 0.5, 0.5, 0.5, 0.3);
               }

               if (world instanceof Level) {
                  Level _level2 = (Level)world;
                  if (!_level2.isClientSide()) {
                     _level2.playSound((Player)null, BlockPos.containing(immediatesourceentity.getX(), immediatesourceentity.getY(), immediatesourceentity.getZ()), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.generic.explode")), SoundSource.NEUTRAL, 2.0F, 1.0F);
                  } else {
                     _level2.playLocalSound(immediatesourceentity.getX(), immediatesourceentity.getY(), immediatesourceentity.getZ(), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.generic.explode")), SoundSource.NEUTRAL, 2.0F, 1.0F, false);
                  }
               }

               _center = new Vec3(immediatesourceentity.getX(), immediatesourceentity.getY(), immediatesourceentity.getZ());
               final Vec3 _centerF = _center;
               _entfound = (List)world.getEntitiesOfClass(Entity.class, (new AABB(_center, _center)).inflate(2.0), (e) -> {
                  return true;
               }).stream().sorted(Comparator.comparingDouble((_entcnd) -> {
                  return _entcnd.distanceToSqr(_centerF);
               })).collect(Collectors.toList());
               var15 = _entfound.iterator();

               label141:
               while(true) {
                  do {
                     if (!var15.hasNext()) {
                        break label141;
                     }

                     entityiterator = (Entity)var15.next();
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

                  if (!(entityiterator instanceof MechMonstrosityEntity) && entityiterator instanceof LivingEntity) {
                     entityiterator.setDeltaMovement(new Vec3(0.0, entityiterator.getDeltaMovement().y() - (double)Mth.nextInt(RandomSource.create(), 7, 10), 0.0));
                     ItemStack var10000;
                     LivingEntity _entGetArmor;
                     if (entityiterator instanceof LivingEntity) {
                        _entGetArmor = (LivingEntity)entityiterator;
                        var10000 = _entGetArmor.getItemBySlot(EquipmentSlot.FEET);
                     } else {
                        var10000 = ItemStack.EMPTY;
                     }

                     ItemStack _ist = var10000;
                     if (_ist.hurt(Mth.nextInt(RandomSource.create(), 1, 2), RandomSource.create(), (ServerPlayer)null)) {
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
                     if (_ist.hurt(Mth.nextInt(RandomSource.create(), 1, 2), RandomSource.create(), (ServerPlayer)null)) {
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
                     if (_ist.hurt(Mth.nextInt(RandomSource.create(), 1, 2), RandomSource.create(), (ServerPlayer)null)) {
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
                     if (_ist.hurt(Mth.nextInt(RandomSource.create(), 1, 2), RandomSource.create(), (ServerPlayer)null)) {
                        _ist.shrink(1);
                        _ist.setDamageValue(0);
                     }

                     entityiterator.hurt(entity.damageSources().explosion(immediatesourceentity, entity), (float)((double)Mth.nextInt(RandomSource.create(), 7, 10) * entity.getPersistentData().getDouble("MBATAGAA")));
                  }
               }
            }

            if (immediatesourceentity.getPersistentData().getDouble("MBA03TICK") >= 3.0 && immediatesourceentity.getPersistentData().getDouble("MBA03TICK") <= 7.0) {
               immediatesourceentity.getPersistentData().putBoolean("MBA03TICKTF", true);
               _center = new Vec3(immediatesourceentity.getX(), immediatesourceentity.getY(), immediatesourceentity.getZ());
               final Vec3 _centerF = _center;
               _entfound = (List)world.getEntitiesOfClass(Entity.class, (new AABB(_center, _center)).inflate(20.0), (e) -> {
                  return true;
               }).stream().sorted(Comparator.comparingDouble((_entcnd) -> {
                  return _entcnd.distanceToSqr(_centerF);
               })).collect(Collectors.toList());
               var15 = _entfound.iterator();

               label124:
               while(true) {
                  do {
                     if (!var15.hasNext()) {
                        break label124;
                     }

                     entityiterator = (Entity)var15.next();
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

                  if (!(entityiterator instanceof MechMonstrosityEntity) && entityiterator instanceof LivingEntity && entityiterator.getPersistentData().getDouble("MBTarget") >= 1.0 && immediatesourceentity.getPersistentData().getBoolean("MBA03TICKTF")) {
                     immediatesourceentity.getPersistentData().putBoolean("MBA03TICKTF", false);
                     if (!entityiterator.onGround()) {
                        mjdis = Math.sqrt(Math.pow(entityiterator.getX() - immediatesourceentity.getX(), 2.0) + Math.pow(entityiterator.getY() - immediatesourceentity.getY(), 2.0) + Math.pow(entityiterator.getZ() - immediatesourceentity.getZ(), 2.0));
                        immediatesourceentity.setDeltaMovement(new Vec3((entityiterator.getX() - immediatesourceentity.getX()) / mjdis / 2.0, (entityiterator.getY() + (double)entityiterator.getBbHeight() * 0.5 - immediatesourceentity.getY()) / mjdis / 2.0, (entityiterator.getZ() - immediatesourceentity.getZ()) / mjdis / 2.0));
                     } else if (Math.random() <= 0.005) {
                        mjdis = Math.sqrt(Math.pow(entityiterator.getX() - immediatesourceentity.getX(), 2.0) + Math.pow(entityiterator.getY() - immediatesourceentity.getY(), 2.0) + Math.pow(entityiterator.getZ() - immediatesourceentity.getZ(), 2.0));
                        immediatesourceentity.setDeltaMovement(new Vec3((entityiterator.getX() - immediatesourceentity.getX()) / mjdis / 2.0, (entityiterator.getY() + (double)entityiterator.getBbHeight() * 0.5 - immediatesourceentity.getY()) / mjdis / 2.0, (entityiterator.getZ() - immediatesourceentity.getZ()) / mjdis / 2.0));
                     }
                  }
               }
            }

            if (immediatesourceentity.getPersistentData().getDouble("MBA03TICK") >= 60.0) {
               immediatesourceentity.setNoGravity(false);
            }

            immediatesourceentity.getPersistentData().putDouble("MBA03TICK", immediatesourceentity.getPersistentData().getDouble("MBA03TICK") + 1.0);
         }

      }
   }
}
