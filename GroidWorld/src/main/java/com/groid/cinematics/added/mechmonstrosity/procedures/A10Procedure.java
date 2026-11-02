package com.groid.cinematics.added.mechmonstrosity.procedures;

import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Collectors;
import com.groid.cinematics.added.mechmonstrosity.entity.MechMonstrosityEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

public class A10Procedure {
   public static void execute(LevelAccessor world, Entity entity) {
      if (entity != null) {
         double DX = 0.0;
         double DZ = 0.0;
         double dis = 0.0;
         double DY = 0.0;
         if (entity.isAlive()) {
            Level _level;
            if (world instanceof Level) {
               _level = (Level)world;
               if (!_level.isClientSide()) {
                  _level.playSound((Player)null, BlockPos.containing(entity.getX(), entity.getY(), entity.getZ()), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.dragon_fireball.explode")), SoundSource.NEUTRAL, 3.0F, 1.0F);
               } else {
                  _level.playLocalSound(entity.getX(), entity.getY(), entity.getZ(), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.dragon_fireball.explode")), SoundSource.NEUTRAL, 3.0F, 1.0F, false);
               }
            }

            if (world instanceof Level) {
               _level = (Level)world;
               if (!_level.isClientSide()) {
                  _level.playSound((Player)null, BlockPos.containing(entity.getX(), entity.getY(), entity.getZ()), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:mech_a10hit")), SoundSource.NEUTRAL, 3.0F, 1.0F);
               } else {
                  _level.playLocalSound(entity.getX(), entity.getY(), entity.getZ(), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:mech_a10hit")), SoundSource.NEUTRAL, 3.0F, 1.0F, false);
               }
            }

            if (world instanceof Level) {
               _level = (Level)world;
               if (!_level.isClientSide()) {
                  _level.playSound((Player)null, BlockPos.containing(entity.getX(), entity.getY(), entity.getZ()), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:mech_a10hit02")), SoundSource.NEUTRAL, 3.0F, 1.0F);
               } else {
                  _level.playLocalSound(entity.getX(), entity.getY(), entity.getZ(), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:mech_a10hit02")), SoundSource.NEUTRAL, 3.0F, 1.0F, false);
               }
            }

            if (world instanceof Level) {
               _level = (Level)world;
               if (!_level.isClientSide()) {
                  _level.playSound((Player)null, BlockPos.containing(entity.getX(), entity.getY(), entity.getZ()), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:mech_a11hit02")), SoundSource.NEUTRAL, 3.0F, 1.0F);
               } else {
                  _level.playLocalSound(entity.getX(), entity.getY(), entity.getZ(), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:mech_a11hit02")), SoundSource.NEUTRAL, 3.0F, 1.0F, false);
               }
            }

            dis = 1.0;
            DX = entity.getX() + entity.getLookAngle().x * dis;
            DZ = entity.getZ() + entity.getLookAngle().z * dis;
            Vec3 _center = new Vec3(DX, entity.getY() + (double)entity.getBbHeight() * 0.6, DZ);
            List _entfound = (List)world.getEntitiesOfClass(Entity.class, (new AABB(_center, _center)).inflate(24.0), (e) -> {
               return true;
            }).stream().sorted(Comparator.comparingDouble((_entcnd) -> {
               return _entcnd.distanceToSqr(_center);
            })).collect(Collectors.toList());
            Iterator var12 = _entfound.iterator();

            while(true) {
               Entity entityiterator;
               do {
                  do {
                     do {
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
                     } while(entityiterator instanceof MechMonstrosityEntity);
                  } while(!(entityiterator instanceof LivingEntity));

                  if (entityiterator.onGround()) {
                     entityiterator.hurt(entity.damageSources().mobAttack((LivingEntity)entity), (float)(((LivingEntity)entity).getAttribute(Attributes.ATTACK_DAMAGE).getBaseValue() * 1.7 * entity.getPersistentData().getDouble("MBATAGAA")));
                     entityiterator.setDeltaMovement(new Vec3(entityiterator.getLookAngle().x * -0.8, entityiterator.getDeltaMovement().y() + 1.5, entityiterator.getLookAngle().z * -0.8));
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
               } while(!(entityiterator instanceof ServerPlayer) && !(entityiterator instanceof Player));

               if (entity.level().isClientSide) {
                  entity.getPersistentData().putDouble("MBA10HIT", 7.0);
               } else {
                  entity.getPersistentData().putDouble("MBA10HIT", 7.0);
               }
            }
         }
      }
   }
}
