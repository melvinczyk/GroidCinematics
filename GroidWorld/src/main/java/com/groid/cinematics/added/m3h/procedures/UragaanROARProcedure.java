package com.groid.cinematics.added.m3h.procedures;

import java.util.Comparator;
import javax.annotation.Nullable;
import com.groid.cinematics.added.m3h.M3hBoot;
import com.groid.cinematics.added.m3h.entity.UragaanEntity;
import com.groid.cinematics.added.m3h.M3hMobEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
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
public class UragaanROARProcedure {
   @SubscribeEvent
   public static void onEntitySetsAttackTarget(LivingChangeTargetEvent event) {
      if (M3hBoot.busy(event.getEntity())) return;   // GROID: one move at a time
      execute(event, event.getEntity().level(), event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ(), event.getOriginalTarget(), event.getEntity());
   }

   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, Entity sourceentity) {
      execute((Event)null, world, x, y, z, entity, sourceentity);
   }

   private static void execute(@Nullable Event event, LevelAccessor world, double x, double y, double z, Entity entity, Entity sourceentity) {
      if (entity != null && sourceentity != null) {
         if (sourceentity instanceof UragaanEntity) {
            boolean var10000;
            label170: {
               if (sourceentity instanceof UragaanEntity) {
                  UragaanEntity _datEntL1 = (UragaanEntity)sourceentity;
                  if (_datEntL1.getEntityData().get(UragaanEntity.DATA_uragaanroar)) {
                     var10000 = true;
                     break label170;
                  }
               }

               var10000 = false;
            }

            if (var10000) {
               if (sourceentity instanceof LivingEntity) {
                  LivingEntity _entity = (LivingEntity)sourceentity;
                  if (!_entity.level().isClientSide()) {
                     _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, Math.round(110 / M3hBoot.SPEED), 10, false, false));
                  }
               }

               if (sourceentity instanceof UragaanEntity) {
                  ((UragaanEntity)sourceentity).setAnimation("uragaanroar");
               }

               M3hBoot.queueServerWork(25, () -> {
                  if (world instanceof Level _level) {
                     if (!_level.isClientSide()) {
                        _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_uragroar")), SoundSource.HOSTILE, 4.0F, 0.8F);
                     } else {
                        _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_uragroar")), SoundSource.HOSTILE, 4.0F, 0.8F, false);
                     }
                  }

                  Vec3 _center0 = new Vec3(x, y, z);

                  for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center0, _center0)).inflate(10.0D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center0))).toList()) {
                     if (entityiterator instanceof LivingEntity _entity) {
                        if (!_entity.level().isClientSide()) {
                           _entity.addEffect(new MobEffectInstance((MobEffect)M3hMobEffects.TERRIFIED.get(), 35, 10, false, false));
                        }
                     }
                  }

                  if (sourceentity instanceof UragaanEntity _datEntSetL) {
                     _datEntSetL.getEntityData().set(UragaanEntity.DATA_uragroarparticles, true);
                  }

                  M3hBoot.queueServerWork(40, () -> {
                     if (sourceentity instanceof UragaanEntity _datEntSetL) {
                        _datEntSetL.getEntityData().set(UragaanEntity.DATA_uragroarparticles, false);
                     }

                  });
                  M3hBoot.queueServerWork(40, () -> {
                     if (world instanceof Level _level) {
                        if (!_level.isClientSide()) {
                           _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 4.0F, 0.8F);
                        } else {
                           _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 4.0F, 0.8F, false);
                        }
                     }

                     if (world instanceof Level _level) {
                        if (!_level.isClientSide()) {
                           _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 4.0F, 1.2F);
                        } else {
                           _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 4.0F, 1.2F, false);
                        }
                     }

                     Vec3 _center1 = new Vec3(x, y, z);

                     for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center1, _center1)).inflate(10.0D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center1))).toList()) {
                        if (entityiterator instanceof LivingEntity _entity) {
                           if (!_entity.level().isClientSide()) {
                              _entity.addEffect(new MobEffectInstance((MobEffect)M3hMobEffects.TERRIFIED.get(), 10, 10, true, false));
                           }
                        }
                     }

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
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 4.0F, 1.2F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 4.0F, 1.2F, false);
                           }
                        }

                        Vec3 _center2 = new Vec3(x, y, z);

                        for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center2, _center2)).inflate(10.0D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center2))).toList()) {
                           if (entityiterator instanceof LivingEntity _entity) {
                              if (!_entity.level().isClientSide()) {
                                 _entity.addEffect(new MobEffectInstance((MobEffect)M3hMobEffects.TERRIFIED.get(), 10, 10, true, false));
                              }
                           }
                        }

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
                                 _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 4.0F, 1.2F);
                              } else {
                                 _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 4.0F, 1.2F, false);
                              }
                           }

                           Vec3 _center3 = new Vec3(x, y, z);

                           for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center3, _center3)).inflate(10.0D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center3))).toList()) {
                              if (entityiterator instanceof LivingEntity _entity) {
                                 if (!_entity.level().isClientSide()) {
                                    _entity.addEffect(new MobEffectInstance((MobEffect)M3hMobEffects.TERRIFIED.get(), 10, 10, true, false));
                                 }
                              }
                           }

                        });
                     });
                  });
               });
               if (sourceentity instanceof UragaanEntity) {
                  UragaanEntity _datEntSetL = (UragaanEntity)sourceentity;
                  _datEntSetL.getEntityData().set(UragaanEntity.DATA_uragaanroar, false);
               }
            } else {
               label163: {
                  if (sourceentity instanceof UragaanEntity) {
                     UragaanEntity _datEntL27 = (UragaanEntity)sourceentity;
                     if (_datEntL27.getEntityData().get(UragaanEntity.DATA_uragaanWA)) {
                        var10000 = true;
                        break label163;
                     }
                  }

                  var10000 = false;
               }

               if (var10000) {
                  UragWildAssaultProcedure.execute(world, x, y, z, entity, sourceentity);
               }
            }

            label156: {
               if (sourceentity instanceof UragaanEntity) {
                  UragaanEntity _datEntL28 = (UragaanEntity)sourceentity;
                  if (_datEntL28.getEntityData().get(UragaanEntity.DATA_uragaanrage)) {
                     var10000 = true;
                     break label156;
                  }
               }

               var10000 = false;
            }

            if (var10000) {
               label149: {
                  if (sourceentity instanceof UragaanEntity) {
                     UragaanEntity _datEntL29 = (UragaanEntity)sourceentity;
                     if (_datEntL29.getEntityData().get(UragaanEntity.DATA_uragaanrageroar)) {
                        var10000 = true;
                        break label149;
                     }
                  }

                  var10000 = false;
               }

               if (var10000) {
                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)sourceentity;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, Math.round(110 / M3hBoot.SPEED), 10, false, false));
                     }
                  }

                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)sourceentity;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.HEAL, 1, 1, false, false));
                     }
                  }

                  if (sourceentity instanceof UragaanEntity) {
                     ((UragaanEntity)sourceentity).setAnimation("uragaanroar");
                  }

                  M3hBoot.queueServerWork(25, () -> {
                     if (world instanceof Level _level) {
                        if (!_level.isClientSide()) {
                           _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_uragroar")), SoundSource.HOSTILE, 4.0F, 0.8F);
                        } else {
                           _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_uragroar")), SoundSource.HOSTILE, 4.0F, 0.8F, false);
                        }
                     }

                     Vec3 _center4 = new Vec3(x, y, z);

                     for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center4, _center4)).inflate(10.0D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center4))).toList()) {
                        if (entityiterator instanceof LivingEntity _entity) {
                           if (!_entity.level().isClientSide()) {
                              _entity.addEffect(new MobEffectInstance((MobEffect)M3hMobEffects.TERRIFIED.get(), 35, 10, false, false));
                           }
                        }
                     }

                     if (sourceentity instanceof UragaanEntity _datEntSetL) {
                        _datEntSetL.getEntityData().set(UragaanEntity.DATA_uragroarparticles, true);
                     }

                     M3hBoot.queueServerWork(40, () -> {
                        if (sourceentity instanceof UragaanEntity _datEntSetL) {
                           _datEntSetL.getEntityData().set(UragaanEntity.DATA_uragroarparticles, false);
                        }

                     });
                     M3hBoot.queueServerWork(40, () -> {
                        if (world instanceof Level _level) {
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 4.0F, 0.8F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 4.0F, 0.8F, false);
                           }
                        }

                        if (world instanceof Level _level) {
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 4.0F, 1.2F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 4.0F, 1.2F, false);
                           }
                        }

                        Vec3 _center5 = new Vec3(x, y, z);

                        for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center5, _center5)).inflate(10.0D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center5))).toList()) {
                           if (entityiterator instanceof LivingEntity _entity) {
                              if (!_entity.level().isClientSide()) {
                                 _entity.addEffect(new MobEffectInstance((MobEffect)M3hMobEffects.TERRIFIED.get(), 10, 10, false, false));
                              }
                           }
                        }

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
                                 _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 4.0F, 1.2F);
                              } else {
                                 _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 4.0F, 1.2F, false);
                              }
                           }

                           Vec3 _center6 = new Vec3(x, y, z);

                           for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center6, _center6)).inflate(10.0D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center6))).toList()) {
                              if (entityiterator instanceof LivingEntity _entity) {
                                 if (!_entity.level().isClientSide()) {
                                    _entity.addEffect(new MobEffectInstance((MobEffect)M3hMobEffects.TERRIFIED.get(), 10, 10, false, false));
                                 }
                              }
                           }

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
                                    _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 4.0F, 1.2F);
                                 } else {
                                    _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 4.0F, 1.2F, false);
                                 }
                              }

                              Vec3 _center7 = new Vec3(x, y, z);

                              for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center7, _center7)).inflate(10.0D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center7))).toList()) {
                                 if (entityiterator instanceof LivingEntity _entity) {
                                    if (!_entity.level().isClientSide()) {
                                       _entity.addEffect(new MobEffectInstance((MobEffect)M3hMobEffects.TERRIFIED.get(), 10, 10, false, false));
                                    }
                                 }
                              }

                           });
                        });
                     });
                  });
                  if (sourceentity instanceof UragaanEntity) {
                     UragaanEntity _datEntSetL = (UragaanEntity)sourceentity;
                     _datEntSetL.getEntityData().set(UragaanEntity.DATA_uragaanrageroar, false);
                  }
               }
            }

            if (sourceentity.getPersistentData().getDouble("UraLeapTimer") != 0.0D && sourceentity.getPersistentData().getDouble("UraLeapTimerATK") != 0.0D) {
               sourceentity.getPersistentData().putDouble("UraLeapTimer", sourceentity.getPersistentData().getDouble("UraLeapTimer") - 1.0D);
            } else {
               label140: {
                  if (sourceentity instanceof UragaanEntity) {
                     UragaanEntity _datEntL58 = (UragaanEntity)sourceentity;
                     if (_datEntL58.getEntityData().get(UragaanEntity.DATA_uragaanroar)) {
                        var10000 = true;
                        break label140;
                     }
                  }

                  var10000 = false;
               }

               if (!var10000) {
                  label186: {
                     if (sourceentity instanceof LivingEntity) {
                        LivingEntity _livEnt59 = (LivingEntity)sourceentity;
                        if (_livEnt59.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                           break label186;
                        }
                     }

                     if (Math.random() < 0.5D || sourceentity.getPersistentData().getDouble("UraLeapTimerATK") == 0.0D) {
                        sourceentity.getPersistentData().putDouble("UraAttackTimer", 62.0D);
                        sourceentity.getPersistentData().putDouble("UraWATimer", Math.max(1.0D, Math.min(sourceentity.getPersistentData().getDouble("UraWATimer"), 500.0D)));
                        if (sourceentity instanceof UragaanEntity) {
                           ((UragaanEntity)sourceentity).setAnimation("leap");
                        }

                        if (sourceentity instanceof LivingEntity) {
                           LivingEntity _entity = (LivingEntity)sourceentity;
                           if (!_entity.level().isClientSide()) {
                              _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, Math.round(140 / M3hBoot.SPEED), 10, false, false));
                           }
                        }

                        if (sourceentity instanceof UragaanEntity) {
                           UragaanEntity _datEntSetL = (UragaanEntity)sourceentity;
                           _datEntSetL.getEntityData().set(UragaanEntity.DATA_uragaanattack, false);
                        }

                        M3hBoot.queueServerWork(30, () -> {
                           if (world instanceof Level _level) {
                              if (!_level.isClientSide()) {
                                 _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_boulderroll")), SoundSource.HOSTILE, 4.0F, 1.2F);
                              } else {
                                 _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_boulderroll")), SoundSource.HOSTILE, 4.0F, 1.2F, false);
                              }
                           }

                           if (world instanceof Level _level) {
                              if (!_level.isClientSide()) {
                                 _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_boulderroll")), SoundSource.HOSTILE, 4.0F, 0.2F);
                              } else {
                                 _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_boulderroll")), SoundSource.HOSTILE, 4.0F, 0.2F, false);
                              }
                           }

                           if (sourceentity instanceof UragaanEntity _datEntSetL) {
                              _datEntSetL.getEntityData().set(UragaanEntity.DATA_uragaanrolling, true);
                           }

                           if (sourceentity instanceof UragaanEntity _datEntSetL) {
                              _datEntSetL.getEntityData().set(UragaanEntity.DATA_uragroarparticles, true);
                           }

                           M3hBoot.queueServerWork(130, () -> {
                              if (sourceentity instanceof UragaanEntity _datEntSetL) {
                                 _datEntSetL.getEntityData().set(UragaanEntity.DATA_uragroarparticles, false);
                              }

                           });
                        });
                        M3hBoot.queueServerWork(130, () -> {
                           if (sourceentity instanceof UragaanEntity _datEntSetL) {
                              _datEntSetL.getEntityData().set(UragaanEntity.DATA_uragaanrolling, false);
                           }

                        });
                        sourceentity.getPersistentData().putDouble("UraLeapTimer", 188.0D);
                        sourceentity.getPersistentData().putDouble("UraLeapTimerATK", 1.0D);
                     }
                  }
               }
            }

            label124: {
               if (sourceentity instanceof UragaanEntity) {
                  UragaanEntity _datEntL79 = (UragaanEntity)sourceentity;
                  if (_datEntL79.getEntityData().get(UragaanEntity.DATA_uragaanrolling)) {
                     var10000 = true;
                     break label124;
                  }
               }

               var10000 = false;
            }

            if (var10000) {
               sourceentity.push(((double)sourceentity.level().clip(new ClipContext(sourceentity.getEyePosition(1.0F), sourceentity.getEyePosition(1.0F).add(sourceentity.getViewVector(1.0F).scale(10.0D)), Block.OUTLINE, Fluid.NONE, sourceentity)).getBlockPos().getX() - x) / 14.0D, 0.0D, ((double)sourceentity.level().clip(new ClipContext(sourceentity.getEyePosition(1.0F), sourceentity.getEyePosition(1.0F).add(sourceentity.getViewVector(1.0F).scale(10.0D)), Block.OUTLINE, Fluid.NONE, sourceentity)).getBlockPos().getZ() - z) / 14.0D);
               if (sourceentity.getPersistentData().getDouble("UragRollTimer") == 0.0D) {
                  sourceentity.getPersistentData().putDouble("UragRollTimer", 2.0D);
               } else {
                  sourceentity.getPersistentData().putDouble("UragRollTimer", sourceentity.getPersistentData().getDouble("UragRollTimer") - 1.0D);
               }

               Vec3 _center8 = new Vec3(x, y, z);

               for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center8, _center8)).inflate(4.5D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center8))).toList()) {
                  if (entityiterator != sourceentity && sourceentity.getPersistentData().getDouble("UragRollTimer") == 0.0D) {
                     DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_uragaan_damage"))));
                     int var10002;
                     if (sourceentity instanceof UragaanEntity) {
                        UragaanEntity _datEntI = (UragaanEntity)sourceentity;
                        var10002 = _datEntI.getEntityData().get(UragaanEntity.DATA_uragstrength);
                     } else {
                        var10002 = 0;
                     }

                     entityiterator.hurt(var10001, (float)((var10002 + 8) * M3hBoot.power(sourceentity)));
                  }
               }
            }
         }

      }
   }
}
