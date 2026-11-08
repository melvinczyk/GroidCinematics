package com.groid.cinematics.added.m3h.procedures;

import java.util.Comparator;
import javax.annotation.Nullable;
import com.groid.cinematics.added.m3h.M3hBoot;
import com.groid.cinematics.added.m3h.entity.TetsucabraEntity;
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
public class TetsucabraROARProcedure {
   @SubscribeEvent
   public static void onEntitySetsAttackTarget(LivingChangeTargetEvent event) {
      execute(event, event.getEntity().level(), event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ(), event.getOriginalTarget(), event.getEntity());
   }

   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, Entity sourceentity) {
      execute((Event)null, world, x, y, z, entity, sourceentity);
   }

   private static void execute(@Nullable Event event, LevelAccessor world, double x, double y, double z, Entity entity, Entity sourceentity) {
      if (entity != null && sourceentity != null) {
         if (sourceentity instanceof TetsucabraEntity) {
            boolean var10000;
            label138: {
               if (sourceentity instanceof TetsucabraEntity) {
                  TetsucabraEntity _datEntL1 = (TetsucabraEntity)sourceentity;
                  if (_datEntL1.getEntityData().get(TetsucabraEntity.DATA_tetsuroar)) {
                     var10000 = true;
                     break label138;
                  }
               }

               var10000 = false;
            }

            if (var10000) {
               if (sourceentity instanceof LivingEntity) {
                  LivingEntity _entity = (LivingEntity)sourceentity;
                  if (!_entity.level().isClientSide()) {
                     _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 110, 10, false, false));
                  }
               }

               if (sourceentity instanceof TetsucabraEntity) {
                  ((TetsucabraEntity)sourceentity).setAnimation("tetsucabraroar");
               }

               M3hBoot.queueServerWork(40, () -> {
                  if (world instanceof Level _level) {
                     if (!_level.isClientSide()) {
                        _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_tetsuroar")), SoundSource.HOSTILE, 4.0F, 1.0F);
                     } else {
                        _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_tetsuroar")), SoundSource.HOSTILE, 4.0F, 1.0F, false);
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

                  if (sourceentity instanceof TetsucabraEntity _datEntSetL) {
                     _datEntSetL.getEntityData().set(TetsucabraEntity.DATA_tetsuroarparticles, true);
                  }

                  M3hBoot.queueServerWork(60, () -> {
                     if (sourceentity instanceof TetsucabraEntity _datEntSetL) {
                        _datEntSetL.getEntityData().set(TetsucabraEntity.DATA_tetsuroarparticles, false);
                     }

                  });
               });
               if (sourceentity instanceof TetsucabraEntity) {
                  TetsucabraEntity _datEntSetL = (TetsucabraEntity)sourceentity;
                  _datEntSetL.getEntityData().set(TetsucabraEntity.DATA_tetsuroar, false);
               }
            } else {
               label131: {
                  if (sourceentity instanceof TetsucabraEntity) {
                     TetsucabraEntity _datEntL12 = (TetsucabraEntity)sourceentity;
                     if (_datEntL12.getEntityData().get(TetsucabraEntity.DATA_tetsuWA)) {
                        var10000 = true;
                        break label131;
                     }
                  }

                  var10000 = false;
               }

               if (var10000) {
                  TetsuWildAssaultProcedure.execute(world, x, y, z, entity, sourceentity);
               }
            }

            label124: {
               if (sourceentity instanceof TetsucabraEntity) {
                  TetsucabraEntity _datEntL13 = (TetsucabraEntity)sourceentity;
                  if (_datEntL13.getEntityData().get(TetsucabraEntity.DATA_tetsurage)) {
                     var10000 = true;
                     break label124;
                  }
               }

               var10000 = false;
            }

            if (var10000) {
               label117: {
                  if (sourceentity instanceof TetsucabraEntity) {
                     TetsucabraEntity _datEntL14 = (TetsucabraEntity)sourceentity;
                     if (_datEntL14.getEntityData().get(TetsucabraEntity.DATA_tetsurageroar)) {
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
                        _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 110, 10, false, false));
                     }
                  }

                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)sourceentity;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.HEAL, 1, 1, false, false));
                     }
                  }

                  if (sourceentity instanceof TetsucabraEntity) {
                     ((TetsucabraEntity)sourceentity).setAnimation("tetsucabraroar");
                  }

                  M3hBoot.queueServerWork(40, () -> {
                     if (world instanceof Level _level) {
                        if (!_level.isClientSide()) {
                           _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_tetsuroar")), SoundSource.HOSTILE, 4.0F, 1.0F);
                        } else {
                           _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_tetsuroar")), SoundSource.HOSTILE, 4.0F, 1.0F, false);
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

                     if (sourceentity instanceof TetsucabraEntity _datEntSetL) {
                        _datEntSetL.getEntityData().set(TetsucabraEntity.DATA_tetsuroarparticles, true);
                     }

                     M3hBoot.queueServerWork(60, () -> {
                        if (sourceentity instanceof TetsucabraEntity _datEntSetL) {
                           _datEntSetL.getEntityData().set(TetsucabraEntity.DATA_tetsuroarparticles, false);
                        }

                     });
                  });
                  if (sourceentity instanceof TetsucabraEntity) {
                     TetsucabraEntity _datEntSetL = (TetsucabraEntity)sourceentity;
                     _datEntSetL.getEntityData().set(TetsucabraEntity.DATA_tetsurageroar, false);
                  }
               }
            }

            if (sourceentity.getPersistentData().getDouble("TetsucabraLeapTimer") != 0.0D && sourceentity.getPersistentData().getDouble("TetsucabraLeapTimerATK") != 0.0D) {
               sourceentity.getPersistentData().putDouble("TetsucabraLeapTimer", sourceentity.getPersistentData().getDouble("TetsucabraLeapTimer") - 1.0D);
            } else {
               label106: {
                  if (sourceentity instanceof TetsucabraEntity) {
                     TetsucabraEntity _datEntL28 = (TetsucabraEntity)sourceentity;
                     if (_datEntL28.getEntityData().get(TetsucabraEntity.DATA_tetsuroar)) {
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

                  if (Math.random() < 0.6D || sourceentity.getPersistentData().getDouble("TetsucabraLeapTimerATK") == 0.0D) {
                     sourceentity.getPersistentData().putDouble("TetsucabraAttackTimer", 60.0D);
                     sourceentity.getPersistentData().putDouble("TetsucabraWATimer", 180.0D);
                     if (sourceentity instanceof TetsucabraEntity) {
                        TetsucabraEntity _datEntSetL = (TetsucabraEntity)sourceentity;
                        _datEntSetL.getEntityData().set(TetsucabraEntity.DATA_tetsuattack, false);
                     }

                     if (sourceentity instanceof TetsucabraEntity) {
                        ((TetsucabraEntity)sourceentity).setAnimation("leap");
                     }

                     if (sourceentity instanceof LivingEntity) {
                        LivingEntity _entity = (LivingEntity)sourceentity;
                        if (!_entity.level().isClientSide()) {
                           _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 10, false, false));
                        }
                     }

                     M3hBoot.queueServerWork(15, () -> {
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

                        sourceentity.push(((double)sourceentity.level().clip(new ClipContext(sourceentity.getEyePosition(1.0F), sourceentity.getEyePosition(1.0F).add(sourceentity.getViewVector(1.0F).scale(10.0D)), Block.OUTLINE, Fluid.NONE, sourceentity)).getBlockPos().getX() - x) / 2.0D, 1.0D, ((double)sourceentity.level().clip(new ClipContext(sourceentity.getEyePosition(1.0F), sourceentity.getEyePosition(1.0F).add(sourceentity.getViewVector(1.0F).scale(10.0D)), Block.OUTLINE, Fluid.NONE, sourceentity)).getBlockPos().getZ() - z) / 2.0D);
                        M3hBoot.queueServerWork(15, () -> {
                           sourceentity.setDeltaMovement(new Vec3(0.0D, -1.5D, 0.0D));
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

                           if (sourceentity instanceof TetsucabraEntity _datEntSetL) {
                              _datEntSetL.getEntityData().set(TetsucabraEntity.DATA_tetsuroarparticles, true);
                           }

                           M3hBoot.queueServerWork(8, () -> {
                              if (sourceentity instanceof TetsucabraEntity _datEntSetL) {
                                 _datEntSetL.getEntityData().set(TetsucabraEntity.DATA_tetsuroarparticles, false);
                              }

                           });
                        });
                     });
                     sourceentity.getPersistentData().putDouble("TetsucabraLeapTimerATK", 1.0D);
                  }

                  sourceentity.getPersistentData().putDouble("TetsucabraLeapTimer", 260.0D);
               }
            }
         }

      }
   }
}
