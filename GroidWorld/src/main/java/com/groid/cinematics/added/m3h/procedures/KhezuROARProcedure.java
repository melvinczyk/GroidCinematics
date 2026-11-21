package com.groid.cinematics.added.m3h.procedures;

import com.groid.cinematics.added.m3h.M3hCombat;
import java.util.Comparator;
import javax.annotation.Nullable;
import com.groid.cinematics.added.m3h.M3hBoot;
import com.groid.cinematics.added.m3h.entity.KhezuEntity;
import com.groid.cinematics.added.m3h.M3hMobEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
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
public class KhezuROARProcedure {
   @SubscribeEvent
   public static void onEntitySetsAttackTarget(LivingChangeTargetEvent event) {
      execute(event, event.getEntity().level(), event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ(), event.getOriginalTarget(), event.getEntity());
   }

   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, Entity sourceentity) {
      execute((Event)null, world, x, y, z, entity, sourceentity);
   }

   private static void execute(@Nullable Event event, LevelAccessor world, double x, double y, double z, Entity entity, Entity sourceentity) {
      if (entity != null && sourceentity != null) {
         if (M3hCombat.busy(sourceentity)) return;   // GROID: not over a move still playing
         if (sourceentity instanceof KhezuEntity) {
            boolean var10000;
            label162: {
               if (sourceentity instanceof KhezuEntity) {
                  KhezuEntity _datEntL1 = (KhezuEntity)sourceentity;
                  if (_datEntL1.getEntityData().get(KhezuEntity.DATA_khezuroar)) {
                     var10000 = true;
                     break label162;
                  }
               }

               var10000 = false;
            }

            if (var10000) {
               if (sourceentity instanceof LivingEntity) {
                  LivingEntity _entity = (LivingEntity)sourceentity;
                  if (!_entity.level().isClientSide()) {
                     _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, M3hCombat.beat(80), 10, false, false));
                  }
               }

               if (sourceentity instanceof KhezuEntity) {
                  ((KhezuEntity)sourceentity).setAnimation("khezuroar");
               }

               M3hBoot.queueServerWork(30, () -> {
                  if (world instanceof Level _level) {
                     if (!_level.isClientSide()) {
                        _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_khezuroar")), SoundSource.HOSTILE, 4.0F, 0.9F);
                     } else {
                        _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_khezuroar")), SoundSource.HOSTILE, 4.0F, 0.9F, false);
                     }
                  }

                  Vec3 _center0 = new Vec3(x, y, z);

                  for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center0, _center0)).inflate(10.0D), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center0))).toList()) {
                     if (entityiterator instanceof LivingEntity _entity) {
                        if (!_entity.level().isClientSide()) {
                           _entity.addEffect(new MobEffectInstance((MobEffect)M3hMobEffects.TERRIFIED.get(), 50, 1, false, false));
                        }
                     }

                     if (entityiterator instanceof LivingEntity _entity) {
                        if (!_entity.level().isClientSide()) {
                           _entity.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 50, 1, false, false));
                        }
                     }

                     if (entityiterator instanceof LivingEntity _entity) {
                        if (!_entity.level().isClientSide()) {
                           _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 1, false, false));
                        }
                     }
                  }

                  if (sourceentity instanceof KhezuEntity _datEntSetL) {
                     _datEntSetL.getEntityData().set(KhezuEntity.DATA_khezuroarparticles, true);
                  }

                  M3hBoot.queueServerWork(50, () -> {
                     if (sourceentity instanceof KhezuEntity _datEntSetL) {
                        _datEntSetL.getEntityData().set(KhezuEntity.DATA_khezuroarparticles, false);
                     }

                  });
               });
               if (sourceentity instanceof KhezuEntity) {
                  KhezuEntity _datEntSetL = (KhezuEntity)sourceentity;
                  _datEntSetL.getEntityData().set(KhezuEntity.DATA_khezuroar, false);
               }
            } else {
               label155: {
                  if (sourceentity instanceof KhezuEntity) {
                     KhezuEntity _datEntL14 = (KhezuEntity)sourceentity;
                     if (_datEntL14.getEntityData().get(KhezuEntity.DATA_khezuprojectiletimer)) {
                        var10000 = true;
                        break label155;
                     }
                  }

                  var10000 = false;
               }

               if (var10000) {
                  label148: {
                     if (sourceentity instanceof KhezuEntity) {
                        KhezuEntity _datEntL15 = (KhezuEntity)sourceentity;
                        if (_datEntL15.getEntityData().get(KhezuEntity.DATA_khezuroar)) {
                           var10000 = true;
                           break label148;
                        }
                     }

                     var10000 = false;
                  }

                  if (!var10000) {
                     KhezuShockballProcedure.execute(world, x, y, z, entity, sourceentity);
                  }
               }

               label143: {
                  if (sourceentity instanceof KhezuEntity) {
                     KhezuEntity _datEntL16 = (KhezuEntity)sourceentity;
                     if (_datEntL16.getEntityData().get(KhezuEntity.DATA_khezuWA)) {
                        var10000 = true;
                        break label143;
                     }
                  }

                  var10000 = false;
               }

               if (var10000) {
                  KhezuWildAssaultProcedure.execute(world, x, y, z, entity, sourceentity);
               }
            }

            label136: {
               if (sourceentity instanceof KhezuEntity) {
                  KhezuEntity _datEntL17 = (KhezuEntity)sourceentity;
                  if (_datEntL17.getEntityData().get(KhezuEntity.DATA_khezurage)) {
                     var10000 = true;
                     break label136;
                  }
               }

               var10000 = false;
            }

            if (var10000) {
               label129: {
                  if (sourceentity instanceof KhezuEntity) {
                     KhezuEntity _datEntL18 = (KhezuEntity)sourceentity;
                     if (_datEntL18.getEntityData().get(KhezuEntity.DATA_khezurageroar)) {
                        var10000 = true;
                        break label129;
                     }
                  }

                  var10000 = false;
               }

               if (var10000) {
                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)sourceentity;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, M3hCombat.beat(80), 10, false, false));
                     }
                  }

                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)sourceentity;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.HEAL, 1, 1, false, false));
                     }
                  }

                  if (sourceentity instanceof KhezuEntity) {
                     ((KhezuEntity)sourceentity).setAnimation("khezuroar");
                  }

                  M3hBoot.queueServerWork(30, () -> {
                     if (world instanceof Level _level) {
                        if (!_level.isClientSide()) {
                           _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_khezuroar")), SoundSource.HOSTILE, 4.0F, 0.9F);
                        } else {
                           _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_khezuroar")), SoundSource.HOSTILE, 4.0F, 0.9F, false);
                        }
                     }

                     Vec3 _center1 = new Vec3(x, y, z);

                     for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center1, _center1)).inflate(10.0D), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center1))).toList()) {
                        if (entityiterator instanceof LivingEntity _entity) {
                           if (!_entity.level().isClientSide()) {
                              _entity.addEffect(new MobEffectInstance((MobEffect)M3hMobEffects.TERRIFIED.get(), 50, 1, false, false));
                           }
                        }

                        if (entityiterator instanceof LivingEntity _entity) {
                           if (!_entity.level().isClientSide()) {
                              _entity.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 50, 1, false, false));
                           }
                        }

                        if (entityiterator instanceof LivingEntity _entity) {
                           if (!_entity.level().isClientSide()) {
                              _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 1, false, false));
                           }
                        }
                     }

                     if (sourceentity instanceof KhezuEntity _datEntSetL) {
                        _datEntSetL.getEntityData().set(KhezuEntity.DATA_khezuroarparticles, true);
                     }

                     M3hBoot.queueServerWork(50, () -> {
                        if (sourceentity instanceof KhezuEntity _datEntSetL) {
                           _datEntSetL.getEntityData().set(KhezuEntity.DATA_khezuroarparticles, false);
                        }

                     });
                  });
                  if (sourceentity instanceof KhezuEntity) {
                     KhezuEntity _datEntSetL = (KhezuEntity)sourceentity;
                     _datEntSetL.getEntityData().set(KhezuEntity.DATA_khezurageroar, false);
                  }
               }
            }

            if (sourceentity.getPersistentData().getDouble("KhezuLeapTimer") != 0.0D && sourceentity.getPersistentData().getDouble("KhezuLeapTimerATK") != 0.0D) {
               sourceentity.getPersistentData().putDouble("KhezuLeapTimer", sourceentity.getPersistentData().getDouble("KhezuLeapTimer") - 1.0D);
            } else {
               label118: {
                  if (sourceentity instanceof KhezuEntity) {
                     KhezuEntity _datEntL34 = (KhezuEntity)sourceentity;
                     if (_datEntL34.getEntityData().get(KhezuEntity.DATA_khezuroar)) {
                        var10000 = true;
                        break label118;
                     }
                  }

                  var10000 = false;
               }

               if (!var10000) {
                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _livEnt35 = (LivingEntity)sourceentity;
                     if (_livEnt35.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                        return;
                     }
                  }

                  if (Math.random() < 0.6D || sourceentity.getPersistentData().getDouble("KhezuLeapTimerATK") == 0.0D) {
                     sourceentity.getPersistentData().putDouble("KhezuAttackTimer", 27.0D /* GROID: was 60.0 */);
                     /* GROID: KhezuProjectileTimer is no longer put back here */
                     /* GROID: KhezuWATimer is no longer put back here */
                     if (sourceentity instanceof KhezuEntity) {
                        KhezuEntity _datEntSetL = (KhezuEntity)sourceentity;
                        _datEntSetL.getEntityData().set(KhezuEntity.DATA_khezuattack, false);
                     }

                     if (sourceentity instanceof LivingEntity) {
                        LivingEntity _entity = (LivingEntity)sourceentity;
                        if (!_entity.level().isClientSide()) {
                           _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, M3hCombat.beat(40), 10, false, false));
                        }
                     }

                     if (sourceentity instanceof KhezuEntity) {
                        ((KhezuEntity)sourceentity).setAnimation("leap");
                     }

                     M3hBoot.queueServerWork(15, () -> {
                        if (world instanceof Level _level) {
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 4.0F, 0.9F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 4.0F, 0.9F, false);
                           }
                        }

                        if (world instanceof Level _level) {
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 4.0F, 0.9F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 4.0F, 0.9F, false);
                           }
                        }

                        M3hCombat.leap(sourceentity, 0.8);
                        M3hBoot.queueServerWork(15, () -> {
                           if (world instanceof Level _level) {
                              if (!_level.isClientSide()) {
                                 _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 4.0F, 0.9F);
                              } else {
                                 _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 4.0F, 0.9F, false);
                              }
                           }

                           if (world instanceof Level _level) {
                              if (!_level.isClientSide()) {
                                 _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 4.0F, 0.9F);
                              } else {
                                 _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 4.0F, 0.9F, false);
                              }
                           }

                           sourceentity.setDeltaMovement(new Vec3(0.0D, -1.0D, 0.0D));
                           if (sourceentity instanceof KhezuEntity _datEntSetL) {
                              _datEntSetL.getEntityData().set(KhezuEntity.DATA_khezuroarparticles, true);
                           }

                           M3hBoot.queueServerWork(8, () -> {
                              if (sourceentity instanceof KhezuEntity _datEntSetL) {
                                 _datEntSetL.getEntityData().set(KhezuEntity.DATA_khezuroarparticles, false);
                              }

                           });
                        });
                     });
                     sourceentity.getPersistentData().putDouble("KhezuLeapTimerATK", 1.0D);
                  }

                  sourceentity.getPersistentData().putDouble("KhezuLeapTimer", 180.0D /* GROID: was 400.0 */);
               }
            }
         }

      }
   }
}
