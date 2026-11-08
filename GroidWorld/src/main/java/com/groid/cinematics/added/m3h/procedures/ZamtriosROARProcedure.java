package com.groid.cinematics.added.m3h.procedures;

import java.util.Comparator;
import javax.annotation.Nullable;
import com.groid.cinematics.added.m3h.M3hBoot;
import com.groid.cinematics.added.m3h.entity.ZamtriosEntity;
import com.groid.cinematics.added.m3h.M3hMobEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.registries.ForgeRegistries;

@EventBusSubscriber
public class ZamtriosROARProcedure {
   @SubscribeEvent
   public static void onEntitySetsAttackTarget(LivingChangeTargetEvent event) {
      execute(event, event.getEntity().level(), event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ(), event.getOriginalTarget(), event.getEntity());
   }

   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, Entity sourceentity) {
      execute((Event)null, world, x, y, z, entity, sourceentity);
   }

   private static void execute(@Nullable Event event, LevelAccessor world, double x, double y, double z, Entity entity, Entity sourceentity) {
      if (entity != null && sourceentity != null) {
         if (sourceentity instanceof ZamtriosEntity) {
            boolean var10000;
            label173: {
               if (sourceentity instanceof ZamtriosEntity) {
                  ZamtriosEntity _datEntL1 = (ZamtriosEntity)sourceentity;
                  if (_datEntL1.getEntityData().get(ZamtriosEntity.DATA_zamroar)) {
                     var10000 = true;
                     break label173;
                  }
               }

               var10000 = false;
            }

            if (var10000) {
               if (sourceentity instanceof LivingEntity) {
                  LivingEntity _entity = (LivingEntity)sourceentity;
                  if (!_entity.level().isClientSide()) {
                     _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 65, 10, false, false));
                  }
               }

               if (sourceentity instanceof ZamtriosEntity) {
                  ((ZamtriosEntity)sourceentity).setAnimation("zamtriosroar");
               }

               M3hBoot.queueServerWork(20, () -> {
                  if (world instanceof Level _level) {
                     if (!_level.isClientSide()) {
                        _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_zamroar")), SoundSource.HOSTILE, 4.0F, 0.8F);
                     } else {
                        _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_zamroar")), SoundSource.HOSTILE, 4.0F, 0.8F, false);
                     }
                  }

                  Vec3 _center0 = new Vec3(x, y, z);

                  for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center0, _center0)).inflate(10.0D), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center0))).toList()) {
                     if (entityiterator instanceof LivingEntity _entity) {
                        if (!_entity.level().isClientSide()) {
                           _entity.addEffect(new MobEffectInstance((MobEffect)M3hMobEffects.TERRIFIED.get(), 40, 10, false, false));
                        }
                     }
                  }

                  if (sourceentity instanceof ZamtriosEntity _datEntSetL) {
                     _datEntSetL.getEntityData().set(ZamtriosEntity.DATA_zamroarparticles, true);
                  }

                  M3hBoot.queueServerWork(60, () -> {
                     if (sourceentity instanceof ZamtriosEntity _datEntSetL) {
                        _datEntSetL.getEntityData().set(ZamtriosEntity.DATA_zamroarparticles, false);
                     }

                  });
               });
               if (sourceentity instanceof ZamtriosEntity) {
                  ZamtriosEntity _datEntSetL = (ZamtriosEntity)sourceentity;
                  _datEntSetL.getEntityData().set(ZamtriosEntity.DATA_zamroar, false);
               }
            } else {
               label166: {
                  if (sourceentity instanceof ZamtriosEntity) {
                     ZamtriosEntity _datEntL12 = (ZamtriosEntity)sourceentity;
                     if (_datEntL12.getEntityData().get(ZamtriosEntity.DATA_zamWA)) {
                        var10000 = true;
                        break label166;
                     }
                  }

                  var10000 = false;
               }

               if (var10000) {
                  ZamWildAssaultProcedure.execute(world, x, y, z, entity, sourceentity);
               }
            }

            label159: {
               if (sourceentity instanceof ZamtriosEntity) {
                  ZamtriosEntity _datEntL13 = (ZamtriosEntity)sourceentity;
                  if (_datEntL13.getEntityData().get(ZamtriosEntity.DATA_zamrage)) {
                     var10000 = true;
                     break label159;
                  }
               }

               var10000 = false;
            }

            if (var10000) {
               label152: {
                  if (sourceentity instanceof ZamtriosEntity) {
                     ZamtriosEntity _datEntL14 = (ZamtriosEntity)sourceentity;
                     if (_datEntL14.getEntityData().get(ZamtriosEntity.DATA_zamrageroar)) {
                        var10000 = true;
                        break label152;
                     }
                  }

                  var10000 = false;
               }

               if (var10000) {
                  for(int index0 = 0; index0 < 10; ++index0) {
                     if (world instanceof ServerLevel) {
                        ServerLevel _level = (ServerLevel)world;
                        _level.sendParticles(ParticleTypes.END_ROD, x, y, z, 12, 1.0D, 1.0D, 1.0D, 1.0D);
                     }

                     if (world instanceof Level) {
                        Level _level = (Level)world;
                        if (!_level.isClientSide()) {
                           _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 4.0F, 2.5F);
                        } else {
                           _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 4.0F, 2.5F, false);
                        }
                     }

                     if (world instanceof Level) {
                        Level _level = (Level)world;
                        if (!_level.isClientSide()) {
                           _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 4.0F, 2.5F);
                        } else {
                           _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 4.0F, 2.5F, false);
                        }
                     }

                     if (world instanceof Level) {
                        Level _level = (Level)world;
                        if (!_level.isClientSide()) {
                           _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 4.0F, 2.5F);
                        } else {
                           _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 4.0F, 2.5F, false);
                        }
                     }
                  }

                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)sourceentity;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 65, 10, false, false));
                     }
                  }

                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)sourceentity;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.HEAL, 1, 1, false, false));
                     }
                  }

                  if (sourceentity instanceof ZamtriosEntity) {
                     ((ZamtriosEntity)sourceentity).setAnimation("zamtriosroar");
                  }

                  M3hBoot.queueServerWork(20, () -> {
                     if (world instanceof Level _level) {
                        if (!_level.isClientSide()) {
                           _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_zamroar")), SoundSource.HOSTILE, 4.0F, 0.8F);
                        } else {
                           _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_zamroar")), SoundSource.HOSTILE, 4.0F, 0.8F, false);
                        }
                     }

                     Vec3 _center1 = new Vec3(x, y, z);

                     for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center1, _center1)).inflate(10.0D), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center1))).toList()) {
                        if (entityiterator instanceof LivingEntity _entity) {
                           if (!_entity.level().isClientSide()) {
                              _entity.addEffect(new MobEffectInstance((MobEffect)M3hMobEffects.TERRIFIED.get(), 40, 10, false, false));
                           }
                        }
                     }

                     if (sourceentity instanceof ZamtriosEntity _datEntSetL) {
                        _datEntSetL.getEntityData().set(ZamtriosEntity.DATA_zamroarparticles, true);
                     }

                     M3hBoot.queueServerWork(60, () -> {
                        if (sourceentity instanceof ZamtriosEntity _datEntSetL) {
                           _datEntSetL.getEntityData().set(ZamtriosEntity.DATA_zamroarparticles, false);
                        }

                     });
                  });
                  if (sourceentity instanceof ZamtriosEntity) {
                     ZamtriosEntity _datEntSetL = (ZamtriosEntity)sourceentity;
                     _datEntSetL.getEntityData().set(ZamtriosEntity.DATA_zamrageroar, false);
                  }
               }
            }

            if (sourceentity.getPersistentData().getDouble("ZamtriosLeapTimer") != 0.0D && sourceentity.getPersistentData().getDouble("ZamtriosLeapTimerATK") != 0.0D) {
               sourceentity.getPersistentData().putDouble("ZamtriosLeapTimer", sourceentity.getPersistentData().getDouble("ZamtriosLeapTimer") - 1.0D);
            } else {
               label133: {
                  if (sourceentity instanceof ZamtriosEntity) {
                     ZamtriosEntity _datEntL32 = (ZamtriosEntity)sourceentity;
                     if (_datEntL32.getEntityData().get(ZamtriosEntity.DATA_zamroar)) {
                        var10000 = true;
                        break label133;
                     }
                  }

                  var10000 = false;
               }

               if (!var10000) {
                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _livEnt33 = (LivingEntity)sourceentity;
                     if (_livEnt33.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                        return;
                     }
                  }

                  if (Math.random() < 0.6D || sourceentity.getPersistentData().getDouble("ZamtriosLeapTimerATK") == 0.0D) {
                     sourceentity.getPersistentData().putDouble("ZamtriosWATimer", 120.0D);
                     sourceentity.getPersistentData().putDouble("ZamtriosAttackTimer", 60.0D);
                     if (sourceentity instanceof LivingEntity) {
                        LivingEntity _entity = (LivingEntity)sourceentity;
                        if (!_entity.level().isClientSide()) {
                           _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 10, false, false));
                        }
                     }

                     if (sourceentity instanceof ZamtriosEntity) {
                        ((ZamtriosEntity)sourceentity).setAnimation("leap");
                     }

                     if (sourceentity instanceof ZamtriosEntity) {
                        ZamtriosEntity _datEntSetL = (ZamtriosEntity)sourceentity;
                        _datEntSetL.getEntityData().set(ZamtriosEntity.DATA_zamattacks, false);
                     }

                     M3hBoot.queueServerWork(15, () -> {
                        if (world instanceof Level _level) {
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 4.0F, 0.8F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 4.0F, 0.8F, false);
                           }
                        }

                        if (world instanceof Level _level) {
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 4.0F, 0.8F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 4.0F, 0.8F, false);
                           }
                        }

                        sourceentity.push(((double)sourceentity.level().clip(new ClipContext(sourceentity.getEyePosition(1.0F), sourceentity.getEyePosition(1.0F).add(sourceentity.getViewVector(1.0F).scale(10.0D)), Block.OUTLINE, Fluid.NONE, sourceentity)).getBlockPos().getX() - x) / 2.0D, 1.0D, ((double)sourceentity.level().clip(new ClipContext(sourceentity.getEyePosition(1.0F), sourceentity.getEyePosition(1.0F).add(sourceentity.getViewVector(1.0F).scale(10.0D)), Block.OUTLINE, Fluid.NONE, sourceentity)).getBlockPos().getZ() - z) / 2.0D);
                        M3hBoot.queueServerWork(15, () -> {
                           if (world instanceof Level _level) {
                              if (!_level.isClientSide()) {
                                 _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 4.0F, 0.8F);
                              } else {
                                 _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 4.0F, 0.8F, false);
                              }
                           }

                           if (world instanceof Level _level) {
                              if (!_level.isClientSide()) {
                                 _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 4.0F, 0.8F);
                              } else {
                                 _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 4.0F, 0.8F, false);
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
                        });
                     });
                     sourceentity.getPersistentData().putDouble("ZamtriosLeapTimerATK", 1.0D);
                  }

                  sourceentity.getPersistentData().putDouble("ZamtriosLeapTimer", 200.0D);
               }
            }
         }

      }
   }
}
