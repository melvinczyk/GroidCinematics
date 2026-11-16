package com.groid.cinematics.added.m3h.procedures;

import com.groid.cinematics.added.m3h.M3hCombat;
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
      execute(event, event.getEntity().level(), event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ(), event.getOriginalTarget(), event.getEntity());
   }

   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, Entity sourceentity) {
      execute((Event)null, world, x, y, z, entity, sourceentity);
   }

   private static void execute(@Nullable Event event, LevelAccessor world, double x, double y, double z, Entity entity, Entity sourceentity) {
      if (entity != null && sourceentity != null) {
         if (M3hCombat.busy(sourceentity)) {   // GROID: not over a move still playing
            roll(world, x, y, z, sourceentity);   // GROID 0.269: but the roll keeps rolling: it slows itself (Slowness 10) to stop its legs' AI, so the
            return;                               // guard cut its per-tick push and Uragaan rolled in place (owner, 2026-11-15)
         }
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
                     _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, M3hCombat.beat(110), 10, false, false));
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

                  for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, com.groid.cinematics.added.beast.BeastDamage.area(sourceentity, _center0, 10.0D, null), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center0))).toList()) {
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

                     for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, com.groid.cinematics.added.beast.BeastDamage.area(sourceentity, _center1, 10.0D, null), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center1))).toList()) {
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

                        for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, com.groid.cinematics.added.beast.BeastDamage.area(sourceentity, _center2, 10.0D, null), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center2))).toList()) {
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

                           for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, com.groid.cinematics.added.beast.BeastDamage.area(sourceentity, _center3, 10.0D, null), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center3))).toList()) {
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
                        _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, M3hCombat.beat(110), 10, false, false));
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

                     for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, com.groid.cinematics.added.beast.BeastDamage.area(sourceentity, _center4, 10.0D, null), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center4))).toList()) {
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

                        for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, com.groid.cinematics.added.beast.BeastDamage.area(sourceentity, _center5, 10.0D, null), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center5))).toList()) {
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

                           for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, com.groid.cinematics.added.beast.BeastDamage.area(sourceentity, _center6, 10.0D, null), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center6))).toList()) {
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

                              for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, com.groid.cinematics.added.beast.BeastDamage.area(sourceentity, _center7, 10.0D, null), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center7))).toList()) {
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
                        sourceentity.getPersistentData().putDouble("UraAttackTimer", 90.0D /* GROID: was 200.0 */);
                        /* GROID: UraWATimer is no longer put back here */
                        if (sourceentity instanceof UragaanEntity) {
                           ((UragaanEntity)sourceentity).setAnimation("leap");
                        }

                        if (sourceentity instanceof LivingEntity) {
                           LivingEntity _entity = (LivingEntity)sourceentity;
                           if (!_entity.level().isClientSide()) {
                              _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, M3hCombat.beat(140), 10, false, false));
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
                        sourceentity.getPersistentData().putDouble("UraLeapTimer", 270.0D /* GROID: was 600.0 */);
                        sourceentity.getPersistentData().putDouble("UraLeapTimerATK", 1.0D);
                     }
                  }
               }
            }

            roll(world, x, y, z, sourceentity);   // GROID 0.269: the roll's push and hits (also run while busy: see roll)
         }

      }
   }

   /** The mod's own roll, per tick while {@code uragaanrolling}: pushed toward where it faces, hitting what it rolls over every 5 ticks. */
   public static void roll(LevelAccessor world, double x, double y, double z, Entity sourceentity) {
      if (sourceentity.level().isClientSide() || sourceentity.getPersistentData().getInt("GroidMotionTick") == sourceentity.tickCount + 1) return;   // GROID 0.269: once a tick, server only
      sourceentity.getPersistentData().putInt("GroidMotionTick", sourceentity.tickCount + 1);
      // the push: 1/35 of the way to a point 10 blocks ahead each tick (was 1/14, from a target event that fired now and then; every tick that
      // ran to ~30 b/s): a ~12-13 b/s boulder roll
      boolean var10000;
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
         sourceentity.push(((double)sourceentity.level().clip(new ClipContext(sourceentity.getEyePosition(1.0F), sourceentity.getEyePosition(1.0F).add(sourceentity.getViewVector(1.0F).scale(10.0D)), Block.OUTLINE, Fluid.NONE, sourceentity)).getBlockPos().getX() - x) / 35.0D, 0.0D, ((double)sourceentity.level().clip(new ClipContext(sourceentity.getEyePosition(1.0F), sourceentity.getEyePosition(1.0F).add(sourceentity.getViewVector(1.0F).scale(10.0D)), Block.OUTLINE, Fluid.NONE, sourceentity)).getBlockPos().getZ() - z) / 35.0D);
         if (sourceentity.getPersistentData().getDouble("UragRollTimer") == 0.0D) {
            sourceentity.getPersistentData().putDouble("UragRollTimer", 5.0D);
         } else {
            sourceentity.getPersistentData().putDouble("UragRollTimer", sourceentity.getPersistentData().getDouble("UragRollTimer") - 1.0D);
         }

         Vec3 _center8 = new Vec3(x, y, z);

         for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, com.groid.cinematics.added.beast.BeastDamage.area(sourceentity, _center8, 4.5D, null), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center8))).toList()) {
            if (entityiterator != sourceentity && sourceentity.getPersistentData().getDouble("UragRollTimer") == 0.0D) {
               DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_uragaan_damage"))));
               int var10002;
               if (sourceentity instanceof UragaanEntity) {
                  UragaanEntity _datEntI = (UragaanEntity)sourceentity;
                  var10002 = _datEntI.getEntityData().get(UragaanEntity.DATA_uragstrength);
               } else {
                  var10002 = 0;
               }

               com.groid.cinematics.added.beast.BeastDamage.hurt(entityiterator, var10001, sourceentity, com.groid.cinematics.added.beast.BeastDamage.Move.SLAM, var10002);   // GROID: was 8 + strength flat
            }
         }
      }
   }
}
