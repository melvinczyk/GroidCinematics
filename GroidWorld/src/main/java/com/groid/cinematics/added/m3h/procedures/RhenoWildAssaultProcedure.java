package com.groid.cinematics.added.m3h.procedures;

import com.groid.cinematics.added.m3h.M3hCombat;
import com.groid.cinematics.added.m3h.M3hBoot;
import com.groid.cinematics.added.m3h.entity.RhenokaikaEntity;
import com.groid.cinematics.added.m3h.M3hEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.registries.ForgeRegistries;

public class RhenoWildAssaultProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, Entity sourceentity) {
      if (entity != null && sourceentity != null) {
         boolean var10000;
         label41: {
            if (sourceentity instanceof RhenokaikaEntity) {
               RhenokaikaEntity _datEntL0 = (RhenokaikaEntity)sourceentity;
               if (_datEntL0.getEntityData().get(RhenokaikaEntity.DATA_rhenoWA)) {
                  var10000 = true;
                  break label41;
               }
            }

            var10000 = false;
         }

         if (var10000 && sourceentity instanceof RhenokaikaEntity) {
            if (sourceentity instanceof LivingEntity) {
               LivingEntity _entity = (LivingEntity)sourceentity;
               if (!_entity.level().isClientSide()) {
                  _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, M3hCombat.beat(100), 10, false, false));
               }
            }

            if (sourceentity instanceof LivingEntity) {
               LivingEntity _entity = (LivingEntity)sourceentity;
               if (!_entity.level().isClientSide()) {
                  _entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, M3hCombat.beat(100), 10, false, false));
               }
            }

            if (sourceentity instanceof RhenokaikaEntity) {
               ((RhenokaikaEntity)sourceentity).setAnimation("rhenokaikawildassault");
            }

            M3hBoot.queueServerWork(15, () -> {
               if (world instanceof Level _level) {
                  if (!_level.isClientSide()) {
                     _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.NEUTRAL, 5.0F, -0.8F);
                  } else {
                     _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.NEUTRAL, 5.0F, -0.8F, false);
                  }
               }

               if (world instanceof Level _level) {
                  if (!_level.isClientSide()) {
                     _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.NEUTRAL, 5.0F, -0.8F);
                  } else {
                     _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.NEUTRAL, 5.0F, -0.8F, false);
                  }
               }

               M3hBoot.queueServerWork(15, () -> {
                  M3hCombat.pounce(sourceentity, entity);
                  if (sourceentity instanceof ServerPlayer _serverPlayer) {
                     _serverPlayer.connection.teleport(entity.getX(), entity.getY(), entity.getZ(), sourceentity.getYRot(), sourceentity.getXRot());
                  }

                  if (world instanceof Level _level) {
                     if (!_level.isClientSide()) {
                        _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_chargequad")), SoundSource.NEUTRAL, 5.0F, 1.0F);
                     } else {
                        _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_chargequad")), SoundSource.NEUTRAL, 5.0F, 1.0F, false);
                     }
                  }

                  M3hBoot.queueServerWork(15, () -> {
                     if (world instanceof Level _level) {
                        if (!_level.isClientSide()) {
                           _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.NEUTRAL, 5.0F, -0.8F);
                        } else {
                           _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.NEUTRAL, 5.0F, -0.8F, false);
                        }
                     }

                     if (world instanceof Level _level) {
                        if (!_level.isClientSide()) {
                           _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.NEUTRAL, 5.0F, -0.8F);
                        } else {
                           _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.NEUTRAL, 5.0F, -0.8F, false);
                        }
                     }

                     if (sourceentity instanceof RhenokaikaEntity _datEntSetL) {
                        _datEntSetL.getEntityData().set(RhenokaikaEntity.DATA_rhenoroarpartices, true);
                     }

                     M3hBoot.queueServerWork(8, () -> {
                        if (sourceentity instanceof RhenokaikaEntity _datEntSetL) {
                           _datEntSetL.getEntityData().set(RhenokaikaEntity.DATA_rhenoroarpartices, false);
                        }

                     });
                     M3hBoot.queueServerWork(45, () -> {
                        if (world instanceof Level _level) {
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.NEUTRAL, 5.0F, -0.8F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.NEUTRAL, 5.0F, -0.8F, false);
                           }
                        }

                        if (world instanceof Level _level) {
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.NEUTRAL, 5.0F, 1.0F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.NEUTRAL, 5.0F, 1.0F, false);
                           }
                        }

                        if (world instanceof Level _level) {
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.NEUTRAL, 5.0F, 1.0F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.NEUTRAL, 5.0F, 1.0F, false);
                           }
                        }

                        if (world instanceof Level _level) {
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.warden.sonic_boom")), SoundSource.NEUTRAL, 5.0F, 1.3F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.warden.sonic_boom")), SoundSource.NEUTRAL, 5.0F, 1.3F, false);
                           }
                        }

                        if (world instanceof ServerLevel _level) {
                           Entity entityToSpawn = ((EntityType)M3hEntities.RHENO_WA_HITBOX.get()).spawn(_level, BlockPos.containing(sourceentity.getX(), sourceentity.getY(), sourceentity.getZ()), MobSpawnType.MOB_SUMMONED);
                           if (entityToSpawn != null) {
                              entityToSpawn.setYRot(world.getRandom().nextFloat() * 360.0F);
                           }
                        }

                        if (sourceentity instanceof RhenokaikaEntity _datEntSetL) {
                           _datEntSetL.getEntityData().set(RhenokaikaEntity.DATA_rhenoroarpartices, true);
                        }

                        M3hBoot.queueServerWork(10, () -> {
                           if (sourceentity instanceof RhenokaikaEntity _datEntSetL) {
                              _datEntSetL.getEntityData().set(RhenokaikaEntity.DATA_rhenoroarpartices, false);
                           }

                        });
                     });
                  });
               });
            });
            if (sourceentity instanceof RhenokaikaEntity) {
               RhenokaikaEntity _datEntSetL = (RhenokaikaEntity)sourceentity;
               _datEntSetL.getEntityData().set(RhenokaikaEntity.DATA_rhenoWA, false);
            }

            sourceentity.getPersistentData().putDouble("RhenoLeapTimer", 144.0D /* GROID: was 320.0 */);
         }

      }
   }
}
