package com.groid.cinematics.added.mechmonstrosity.procedures;

import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
import com.groid.cinematics.added.mechmonstrosity.entity.MechMonstrosityEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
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
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

public class A043Procedure {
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
            entity.getPersistentData().putBoolean("MBA04TF", true);
            Vec3 _center = new Vec3(DX, entity.getY() + (double)entity.getBbHeight() * 0.5, DZ);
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

               if (!(entityiterator instanceof MechMonstrosityEntity) && entityiterator instanceof LivingEntity) {
                  if (entity.getPersistentData().getBoolean("MBA04TF")) {
                     entity.getPersistentData().putBoolean("MBA04TF", false);
                     Level _level;
                     if (Math.random() <= 0.5) {
                        if (world instanceof Level) {
                           _level = (Level)world;
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(entity.getX(), entity.getY(), entity.getZ()), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.dragon_fireball.explode")), SoundSource.NEUTRAL, 3.0F, 1.0F);
                           } else {
                              _level.playLocalSound(entity.getX(), entity.getY(), entity.getZ(), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.dragon_fireball.explode")), SoundSource.NEUTRAL, 3.0F, 1.0F, false);
                           }
                        }
                     } else if (world instanceof Level) {
                        _level = (Level)world;
                        if (!_level.isClientSide()) {
                           _level.playSound((Player)null, BlockPos.containing(entity.getX(), entity.getY(), entity.getZ()), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.dragon_fireball.explode")), SoundSource.NEUTRAL, 3.0F, 1.0F);
                        } else {
                           _level.playLocalSound(entity.getX(), entity.getY(), entity.getZ(), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.dragon_fireball.explode")), SoundSource.NEUTRAL, 3.0F, 1.0F, false);
                        }
                     }
                  }

                  ServerLevel _level;
                  if (world instanceof ServerLevel) {
                     _level = (ServerLevel)world;
                     _level.sendParticles(ParticleTypes.CLOUD, entityiterator.getX(), entityiterator.getY() + (double)entityiterator.getBbHeight() * 0.5, entityiterator.getZ(), 20, 0.05, 0.05, 0.05, 0.1);
                  }

                  if (world instanceof ServerLevel) {
                     _level = (ServerLevel)world;
                     _level.sendParticles(ParticleTypes.LARGE_SMOKE, entityiterator.getX(), entityiterator.getY() + (double)entityiterator.getBbHeight() * 0.5, entityiterator.getZ(), 20, 0.05, 0.05, 0.05, 0.1);
                  }

                  if (world instanceof ServerLevel) {
                     _level = (ServerLevel)world;
                     _level.sendParticles(ParticleTypes.LAVA, entityiterator.getX(), entityiterator.getY() + (double)entityiterator.getBbHeight() * 0.5, entityiterator.getZ(), 2, 0.5, 0.5, 0.5, 0.3);
                  }

                  if (entityiterator instanceof Mob) {
                     entityiterator.getPersistentData().putDouble("MBENTITYHIT03", 60.0);
                  } else {
                     entityiterator.getPersistentData().putDouble("MBENTITYHIT03", 5.0);
                  }

                  entityiterator.setDeltaMovement(new Vec3(entity.getLookAngle().x * 1.3, entity.getDeltaMovement().y() + 0.5, entity.getLookAngle().z * 1.3));
                  entityiterator.hurt(entity.damageSources().mobAttack((LivingEntity)entity), (float)(((LivingEntity)entity).getAttribute(Attributes.ATTACK_DAMAGE).getBaseValue() * 1.0 * entity.getPersistentData().getDouble("MBATAGAA")));
                  LivingEntity _entGetArmor;
                  ItemStack var10000;
                  if (entityiterator instanceof LivingEntity) {
                     _entGetArmor = (LivingEntity)entityiterator;
                     var10000 = _entGetArmor.getItemBySlot(EquipmentSlot.FEET);
                  } else {
                     var10000 = ItemStack.EMPTY;
                  }

                  ItemStack _ist = var10000;
                  if (_ist.hurt(Mth.nextInt(RandomSource.create(), 1, 5), RandomSource.create(), (ServerPlayer)null)) {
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
                  if (_ist.hurt(Mth.nextInt(RandomSource.create(), 1, 5), RandomSource.create(), (ServerPlayer)null)) {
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
                  if (_ist.hurt(Mth.nextInt(RandomSource.create(), 1, 5), RandomSource.create(), (ServerPlayer)null)) {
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
                  if (_ist.hurt(Mth.nextInt(RandomSource.create(), 1, 5), RandomSource.create(), (ServerPlayer)null)) {
                     _ist.shrink(1);
                     _ist.setDamageValue(0);
                  }
               }
            }
         }
      }
   }
}
