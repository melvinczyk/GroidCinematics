package com.groid.cinematics.added.m3h.procedures;

import com.groid.cinematics.added.m3h.M3hCombat;
import java.util.Comparator;
import javax.annotation.Nullable;
import com.groid.cinematics.added.m3h.M3hBoot;
import com.groid.cinematics.added.m3h.entity.BlangongaEntity;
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
public class BlangongaROARProcedure {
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
         if (sourceentity instanceof BlangongaEntity) {
            boolean var10000;
            label138: {
               if (sourceentity instanceof BlangongaEntity) {
                  BlangongaEntity _datEntL1 = (BlangongaEntity)sourceentity;
                  if (_datEntL1.getEntityData().get(BlangongaEntity.DATA_blangoroar)) {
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
                     _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, M3hCombat.beat(80), 10, false, false));
                  }
               }

               if (sourceentity instanceof BlangongaEntity) {
                  ((BlangongaEntity)sourceentity).setAnimation("blangongaroar");
               }

               M3hBoot.queueServerWork(40, () -> {
                  if (world instanceof Level _level) {
                     if (!_level.isClientSide()) {
                        _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_blangoroar")), SoundSource.HOSTILE, 4.0F, 0.8F);
                     } else {
                        _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_blangoroar")), SoundSource.HOSTILE, 4.0F, 0.8F, false);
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

                  if (sourceentity instanceof BlangongaEntity _datEntSetL) {
                     _datEntSetL.getEntityData().set(BlangongaEntity.DATA_blangoroarparticles, true);
                  }

                  M3hBoot.queueServerWork(50, () -> {
                     if (sourceentity instanceof BlangongaEntity _datEntSetL) {
                        _datEntSetL.getEntityData().set(BlangongaEntity.DATA_blangoroarparticles, false);
                     }

                  });
               });
               if (sourceentity instanceof BlangongaEntity) {
                  BlangongaEntity _datEntSetL = (BlangongaEntity)sourceentity;
                  _datEntSetL.getEntityData().set(BlangongaEntity.DATA_blangoroar, false);
               }
            } else {
               label131: {
                  if (sourceentity instanceof BlangongaEntity) {
                     BlangongaEntity _datEntL12 = (BlangongaEntity)sourceentity;
                     if (_datEntL12.getEntityData().get(BlangongaEntity.DATA_blangoWA)) {
                        var10000 = true;
                        break label131;
                     }
                  }

                  var10000 = false;
               }

               if (var10000) {
                  BlangoWildAssaultProcedure.execute(world, x, y, z, entity, sourceentity);
               }
            }

            label124: {
               if (sourceentity instanceof BlangongaEntity) {
                  BlangongaEntity _datEntL13 = (BlangongaEntity)sourceentity;
                  if (_datEntL13.getEntityData().get(BlangongaEntity.DATA_blangorage)) {
                     var10000 = true;
                     break label124;
                  }
               }

               var10000 = false;
            }

            if (var10000) {
               label117: {
                  if (sourceentity instanceof BlangongaEntity) {
                     BlangongaEntity _datEntL14 = (BlangongaEntity)sourceentity;
                     if (_datEntL14.getEntityData().get(BlangongaEntity.DATA_blangorageroar)) {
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
                        _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, M3hCombat.beat(80), 10, false, false));
                     }
                  }

                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)sourceentity;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.HEAL, 1, 1, false, false));
                     }
                  }

                  if (sourceentity instanceof BlangongaEntity) {
                     ((BlangongaEntity)sourceentity).setAnimation("blangongaroar");
                  }

                  M3hBoot.queueServerWork(40, () -> {
                     if (world instanceof Level _level) {
                        if (!_level.isClientSide()) {
                           _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_blangoroar")), SoundSource.HOSTILE, 4.0F, 0.8F);
                        } else {
                           _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_blangoroar")), SoundSource.HOSTILE, 4.0F, 0.8F, false);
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

                     if (sourceentity instanceof BlangongaEntity _datEntSetL) {
                        _datEntSetL.getEntityData().set(BlangongaEntity.DATA_blangoroarparticles, true);
                     }

                     M3hBoot.queueServerWork(50, () -> {
                        if (sourceentity instanceof BlangongaEntity _datEntSetL) {
                           _datEntSetL.getEntityData().set(BlangongaEntity.DATA_blangoroarparticles, false);
                        }

                     });
                  });
                  if (sourceentity instanceof BlangongaEntity) {
                     BlangongaEntity _datEntSetL = (BlangongaEntity)sourceentity;
                     _datEntSetL.getEntityData().set(BlangongaEntity.DATA_blangorageroar, false);
                  }
               }
            }

            if (sourceentity.getPersistentData().getDouble("BlangongaLeapTimer") != 0.0D && sourceentity.getPersistentData().getDouble("BlangongaLeapTimerATK") != 0.0D) {
               sourceentity.getPersistentData().putDouble("BlangongaLeapTimer", sourceentity.getPersistentData().getDouble("BlangongaLeapTimer") - 1.0D);
            } else {
               label106: {
                  if (sourceentity instanceof BlangongaEntity) {
                     BlangongaEntity _datEntL28 = (BlangongaEntity)sourceentity;
                     if (_datEntL28.getEntityData().get(BlangongaEntity.DATA_blangoroar)) {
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

                  if (Math.random() < 0.6D || sourceentity.getPersistentData().getDouble("BlangongaLeapTimerATK") == 0.0D) {
                     sourceentity.getPersistentData().putDouble("BlangongAttackTimer", 27.0D /* GROID: was 60.0 */);
                     /* GROID: BlangongaWATimer is no longer put back here */
                     if (sourceentity instanceof LivingEntity) {
                        LivingEntity _entity = (LivingEntity)sourceentity;
                        if (!_entity.level().isClientSide()) {
                           _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, M3hCombat.beat(40), 10, false, false));
                        }
                     }

                     if (sourceentity instanceof BlangongaEntity) {
                        ((BlangongaEntity)sourceentity).setAnimation("leap");
                     }

                     if (sourceentity instanceof BlangongaEntity) {
                        BlangongaEntity _datEntSetL = (BlangongaEntity)sourceentity;
                        _datEntSetL.getEntityData().set(BlangongaEntity.DATA_blangoattack, false);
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

                        sourceentity.push(((double)sourceentity.level().clip(new ClipContext(sourceentity.getEyePosition(1.0F), sourceentity.getEyePosition(1.0F).add(sourceentity.getViewVector(1.0F).scale(10.0D)), Block.OUTLINE, Fluid.NONE, sourceentity)).getBlockPos().getX() - x) / 2.0D, 0.8D, ((double)sourceentity.level().clip(new ClipContext(sourceentity.getEyePosition(1.0F), sourceentity.getEyePosition(1.0F).add(sourceentity.getViewVector(1.0F).scale(5.0D)), Block.OUTLINE, Fluid.NONE, sourceentity)).getBlockPos().getZ() - z) / 2.0D);
                        M3hBoot.queueServerWork(10, () -> {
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

                           sourceentity.setDeltaMovement(new Vec3(0.0D, -1.0D, 0.0D));
                           if (sourceentity instanceof BlangongaEntity _datEntSetL) {
                              _datEntSetL.getEntityData().set(BlangongaEntity.DATA_blangoroarparticles, true);
                           }

                           M3hBoot.queueServerWork(8, () -> {
                              if (sourceentity instanceof BlangongaEntity _datEntSetL) {
                                 _datEntSetL.getEntityData().set(BlangongaEntity.DATA_blangoroarparticles, false);
                              }

                           });
                        });
                     });
                     sourceentity.getPersistentData().putDouble("BlangongaLeapTimerATK", 1.0D);
                  }

                  sourceentity.getPersistentData().putDouble("BlangongaLeapTimer", 90.0D /* GROID: was 200.0 */);
               }
            }
         }

      }
   }
}
