package com.groid.cinematics.added.m3h.procedures;

import com.groid.cinematics.added.m3h.M3hCombat;
import com.groid.cinematics.added.m3h.M3hBoot;
import com.groid.cinematics.added.m3h.entity.ZamtriosEntity;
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

public class ZamWildAssaultProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, Entity sourceentity) {
      if (entity != null && sourceentity != null) {
         boolean var10000;
         label41: {
            if (sourceentity instanceof ZamtriosEntity) {
               ZamtriosEntity _datEntL0 = (ZamtriosEntity)sourceentity;
               if (_datEntL0.getEntityData().get(ZamtriosEntity.DATA_zamWA)) {
                  var10000 = true;
                  break label41;
               }
            }

            var10000 = false;
         }

         if (var10000 && sourceentity instanceof ZamtriosEntity) {
            if (sourceentity instanceof LivingEntity) {
               LivingEntity _entity = (LivingEntity)sourceentity;
               if (!_entity.level().isClientSide()) {
                  _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, M3hCombat.beat(120), 10, false, false));
               }
            }

            if (sourceentity instanceof LivingEntity) {
               LivingEntity _entity = (LivingEntity)sourceentity;
               if (!_entity.level().isClientSide()) {
                  _entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, M3hCombat.beat(120), 10, false, false));
               }
            }

            if (sourceentity instanceof ZamtriosEntity) {
               ((ZamtriosEntity)sourceentity).setAnimation("zamtrioswildassault");
            }

            M3hBoot.queueServerWork(20, () -> {
               if (world instanceof Level _level) {
                  if (!_level.isClientSide()) {
                     _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.glass.break")), SoundSource.NEUTRAL, 5.0F, -0.8F);
                  } else {
                     _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.glass.break")), SoundSource.NEUTRAL, 5.0F, -0.8F, false);
                  }
               }

               if (world instanceof Level _level) {
                  if (!_level.isClientSide()) {
                     _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.NEUTRAL, 5.0F, 1.5F);
                  } else {
                     _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.NEUTRAL, 5.0F, 1.5F, false);
                  }
               }

               if (world instanceof Level _level) {
                  if (!_level.isClientSide()) {
                     _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.NEUTRAL, 5.0F, 1.5F);
                  } else {
                     _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.NEUTRAL, 5.0F, 1.5F, false);
                  }
               }

               if (world instanceof Level _level) {
                  if (!_level.isClientSide()) {
                     _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.NEUTRAL, 5.0F, 1.5F);
                  } else {
                     _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.NEUTRAL, 5.0F, 1.5F, false);
                  }
               }

               if (world instanceof Level _level) {
                  if (!_level.isClientSide()) {
                     _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.generic.explode")), SoundSource.NEUTRAL, 5.0F, 1.5F);
                  } else {
                     _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.generic.explode")), SoundSource.NEUTRAL, 5.0F, 1.5F, false);
                  }
               }

               if (sourceentity instanceof ZamtriosEntity _datEntSetL) {
                  _datEntSetL.getEntityData().set(ZamtriosEntity.DATA_zamroarparticles, true);
               }

               M3hBoot.queueServerWork(8, () -> {
                  if (sourceentity instanceof ZamtriosEntity _datEntSetL) {
                     _datEntSetL.getEntityData().set(ZamtriosEntity.DATA_zamroarparticles, false);
                  }

               });
               M3hBoot.queueServerWork(10, () -> {
                  if (sourceentity instanceof ZamtriosEntity _datEntSetL) {
                     _datEntSetL.getEntityData().set(ZamtriosEntity.DATA_zamroarparticles, true);
                  }

                  M3hCombat.pounce(sourceentity, entity, 55);
                  if (sourceentity instanceof ServerPlayer _serverPlayer) {
                     _serverPlayer.connection.teleport(entity.getX(), entity.getY(), entity.getZ(), sourceentity.getYRot(), sourceentity.getXRot());
                  }

                  M3hBoot.queueServerWork(55, () -> {
                     if (world instanceof Level _level) {
                        if (!_level.isClientSide()) {
                           _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.generic.explode")), SoundSource.NEUTRAL, 5.0F, 1.5F);
                        } else {
                           _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.generic.explode")), SoundSource.NEUTRAL, 5.0F, 1.5F, false);
                        }
                     }

                     if (world instanceof Level _level) {
                        if (!_level.isClientSide()) {
                           _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.NEUTRAL, 5.0F, 1.5F);
                        } else {
                           _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.NEUTRAL, 5.0F, 1.5F, false);
                        }
                     }

                     if (world instanceof Level _level) {
                        if (!_level.isClientSide()) {
                           _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.NEUTRAL, 5.0F, 1.5F);
                        } else {
                           _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.NEUTRAL, 5.0F, 1.5F, false);
                        }
                     }

                     if (world instanceof Level _level) {
                        if (!_level.isClientSide()) {
                           _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.NEUTRAL, 5.0F, 1.5F);
                        } else {
                           _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.NEUTRAL, 5.0F, 1.5F, false);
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
                        Entity entityToSpawn = ((EntityType)M3hEntities.ZAM_WA_HITBOX.get()).spawn(_level, BlockPos.containing(sourceentity.getX(), sourceentity.getY(), sourceentity.getZ()), MobSpawnType.MOB_SUMMONED);
                        if (entityToSpawn != null) {
                           entityToSpawn.setYRot(world.getRandom().nextFloat() * 360.0F);
                        }
                     }

                     M3hBoot.queueServerWork(8, () -> {
                        if (sourceentity instanceof ZamtriosEntity _datEntSetL) {
                           _datEntSetL.getEntityData().set(ZamtriosEntity.DATA_zamroarparticles, false);
                        }

                     });
                  });
               });
            });
            if (sourceentity instanceof ZamtriosEntity) {
               ZamtriosEntity _datEntSetL = (ZamtriosEntity)sourceentity;
               _datEntSetL.getEntityData().set(ZamtriosEntity.DATA_zamWA, false);
            }

            sourceentity.getPersistentData().putDouble("ZamtriosLeapTimer", 153.0D /* GROID: was 340.0 */);
         }

      }
   }
}
