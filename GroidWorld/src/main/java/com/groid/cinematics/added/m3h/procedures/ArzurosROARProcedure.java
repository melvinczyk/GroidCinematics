package com.groid.cinematics.added.m3h.procedures;

import java.util.Comparator;
import javax.annotation.Nullable;
import com.groid.cinematics.added.m3h.M3hBoot;
import com.groid.cinematics.added.m3h.entity.ArzurosEntity;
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
public class ArzurosROARProcedure {
   @SubscribeEvent
   public static void onEntitySetsAttackTarget(LivingChangeTargetEvent event) {
      execute(event, event.getEntity().level(), event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ(), event.getOriginalTarget(), event.getEntity());
   }

   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, Entity sourceentity) {
      execute((Event)null, world, x, y, z, entity, sourceentity);
   }

   private static void execute(@Nullable Event event, LevelAccessor world, double x, double y, double z, Entity entity, Entity sourceentity) {
      if (entity != null && sourceentity != null) {
         if (sourceentity instanceof ArzurosEntity) {
            boolean var10000;
            label138: {
               if (sourceentity instanceof ArzurosEntity) {
                  ArzurosEntity _datEntL1 = (ArzurosEntity)sourceentity;
                  if (_datEntL1.getEntityData().get(ArzurosEntity.DATA_arzurosroar)) {
                     var10000 = true;
                     break label138;
                  }
               }

               var10000 = false;
            }

            if (var10000) {
               if (sourceentity instanceof ArzurosEntity) {
                  ((ArzurosEntity)sourceentity).setAnimation("arzurosroar");
               }

               if (sourceentity instanceof LivingEntity) {
                  LivingEntity _entity = (LivingEntity)sourceentity;
                  if (!_entity.level().isClientSide()) {
                     _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 10, false, false));
                  }
               }

               M3hBoot.queueServerWork(40, () -> {
                  if (world instanceof Level _level) {
                     if (!_level.isClientSide()) {
                        _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_arzuroar")), SoundSource.HOSTILE, 4.0F, 0.9F);
                     } else {
                        _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_arzuroar")), SoundSource.HOSTILE, 4.0F, 0.9F, false);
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

                  if (sourceentity instanceof ArzurosEntity _datEntSetL) {
                     _datEntSetL.getEntityData().set(ArzurosEntity.DATA_arzuroarparticles, true);
                  }

                  M3hBoot.queueServerWork(40, () -> {
                     if (sourceentity instanceof ArzurosEntity _datEntSetL) {
                        _datEntSetL.getEntityData().set(ArzurosEntity.DATA_arzuroarparticles, false);
                     }

                  });
               });
               if (sourceentity instanceof ArzurosEntity) {
                  ArzurosEntity _datEntSetL = (ArzurosEntity)sourceentity;
                  _datEntSetL.getEntityData().set(ArzurosEntity.DATA_arzurosroar, false);
               }
            } else {
               label131: {
                  if (sourceentity instanceof ArzurosEntity) {
                     ArzurosEntity _datEntL12 = (ArzurosEntity)sourceentity;
                     if (_datEntL12.getEntityData().get(ArzurosEntity.DATA_arzurosWA)) {
                        var10000 = true;
                        break label131;
                     }
                  }

                  var10000 = false;
               }

               if (var10000) {
                  ArzurosWildAssaultProcedure.execute(world, x, y, z, entity, sourceentity);
               }
            }

            label124: {
               if (sourceentity instanceof ArzurosEntity) {
                  ArzurosEntity _datEntL13 = (ArzurosEntity)sourceentity;
                  if (_datEntL13.getEntityData().get(ArzurosEntity.DATA_arzurosrage)) {
                     var10000 = true;
                     break label124;
                  }
               }

               var10000 = false;
            }

            if (var10000) {
               label117: {
                  if (sourceentity instanceof ArzurosEntity) {
                     ArzurosEntity _datEntL14 = (ArzurosEntity)sourceentity;
                     if (_datEntL14.getEntityData().get(ArzurosEntity.DATA_arzurosrageroar)) {
                        var10000 = true;
                        break label117;
                     }
                  }

                  var10000 = false;
               }

               if (var10000) {
                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)sourceentity;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.HEAL, 1, 1, false, false));
                     }
                  }

                  if (sourceentity instanceof ArzurosEntity) {
                     ((ArzurosEntity)sourceentity).setAnimation("arzurosroar");
                  }

                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)sourceentity;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 10, false, false));
                     }
                  }

                  M3hBoot.queueServerWork(40, () -> {
                     if (world instanceof Level _level) {
                        if (!_level.isClientSide()) {
                           _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_arzuroar")), SoundSource.HOSTILE, 4.0F, 0.9F);
                        } else {
                           _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_arzuroar")), SoundSource.HOSTILE, 4.0F, 0.9F, false);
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

                     if (sourceentity instanceof ArzurosEntity _datEntSetL) {
                        _datEntSetL.getEntityData().set(ArzurosEntity.DATA_arzuroarparticles, true);
                     }

                     M3hBoot.queueServerWork(40, () -> {
                        if (sourceentity instanceof ArzurosEntity _datEntSetL) {
                           _datEntSetL.getEntityData().set(ArzurosEntity.DATA_arzuroarparticles, false);
                        }

                     });
                  });
                  if (sourceentity instanceof ArzurosEntity) {
                     ArzurosEntity _datEntSetL = (ArzurosEntity)sourceentity;
                     _datEntSetL.getEntityData().set(ArzurosEntity.DATA_arzurosrageroar, false);
                  }
               }
            }

            if (sourceentity.getPersistentData().getDouble("ArzurosLeapTimerATK") != 0.0D && sourceentity.getPersistentData().getDouble("ArzurosLeapTimer") != 0.0D) {
               sourceentity.getPersistentData().putDouble("ArzurosLeapTimer", sourceentity.getPersistentData().getDouble("ArzurosLeapTimer") - 1.0D);
            } else {
               label106: {
                  if (sourceentity instanceof ArzurosEntity) {
                     ArzurosEntity _datEntL28 = (ArzurosEntity)sourceentity;
                     if (_datEntL28.getEntityData().get(ArzurosEntity.DATA_arzurosroar)) {
                        var10000 = true;
                        break label106;
                     }
                  }

                  var10000 = false;
               }

               if (!var10000) {
                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _livEnt29 = (LivingEntity)sourceentity;
                     if (_livEnt29.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                        return;
                     }
                  }

                  if (sourceentity.getPersistentData().getDouble("ArzurosLeapTimerATK") == 0.0D || Math.random() < 0.6D) {
                     sourceentity.getPersistentData().putDouble("ArzurosAttackTimer", 60.0D);
                     sourceentity.getPersistentData().putDouble("ArzurosWATimer", 120.0D);
                     if (sourceentity instanceof ArzurosEntity) {
                        ArzurosEntity _datEntSetL = (ArzurosEntity)sourceentity;
                        _datEntSetL.getEntityData().set(ArzurosEntity.DATA_arzurosattack, false);
                     }

                     if (sourceentity instanceof ArzurosEntity) {
                        ((ArzurosEntity)sourceentity).setAnimation("leap");
                     }

                     if (sourceentity instanceof LivingEntity) {
                        LivingEntity _entity = (LivingEntity)sourceentity;
                        if (!_entity.level().isClientSide()) {
                           _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 10, false, false));
                        }
                     }

                     M3hBoot.queueServerWork(20, () -> {
                        if (world instanceof Level _level) {
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 4.0F, 1.0F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 4.0F, 1.0F, false);
                           }
                        }

                        if (world instanceof Level _level) {
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 4.0F, 1.0F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 4.0F, 1.0F, false);
                           }
                        }

                        sourceentity.push(((double)sourceentity.level().clip(new ClipContext(sourceentity.getEyePosition(1.0F), sourceentity.getEyePosition(1.0F).add(sourceentity.getViewVector(1.0F).scale(10.0D)), Block.OUTLINE, Fluid.NONE, sourceentity)).getBlockPos().getX() - x) / 2.0D, 0.8D, ((double)sourceentity.level().clip(new ClipContext(sourceentity.getEyePosition(1.0F), sourceentity.getEyePosition(1.0F).add(sourceentity.getViewVector(1.0F).scale(10.0D)), Block.OUTLINE, Fluid.NONE, sourceentity)).getBlockPos().getZ() - z) / 2.0D);
                        M3hBoot.queueServerWork(10, () -> {
                           if (world instanceof Level _level) {
                              if (!_level.isClientSide()) {
                                 _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 4.0F, 1.0F);
                              } else {
                                 _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 4.0F, 1.0F, false);
                              }
                           }

                           if (world instanceof Level _level) {
                              if (!_level.isClientSide()) {
                                 _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 4.0F, 1.0F);
                              } else {
                                 _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 4.0F, 1.0F, false);
                              }
                           }

                           if (sourceentity instanceof ArzurosEntity _datEntSetL) {
                              _datEntSetL.getEntityData().set(ArzurosEntity.DATA_arzuroarparticles, true);
                           }

                           sourceentity.setDeltaMovement(new Vec3(0.0D, -1.0D, 0.0D));
                           M3hBoot.queueServerWork(8, () -> {
                              if (sourceentity instanceof ArzurosEntity _datEntSetL) {
                                 _datEntSetL.getEntityData().set(ArzurosEntity.DATA_arzuroarparticles, false);
                              }

                           });
                        });
                     });
                     sourceentity.getPersistentData().putDouble("ArzurosLeapTimerATK", 1.0D);
                  }

                  sourceentity.getPersistentData().putDouble("ArzurosLeapTimer", 400.0D);
               }
            }
         }

      }
   }
}
