package com.groid.cinematics.added.m3h.procedures;

import com.groid.cinematics.added.m3h.M3hCombat;
import java.util.Comparator;
import javax.annotation.Nullable;
import com.groid.cinematics.added.m3h.M3hBoot;
import com.groid.cinematics.added.m3h.entity.DeepSeaSomnacanthEntity;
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
public class DSSomnaROARProcedure {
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
         if (sourceentity instanceof DeepSeaSomnacanthEntity) {
            boolean var10000;
            label140: {
               if (sourceentity instanceof DeepSeaSomnacanthEntity) {
                  DeepSeaSomnacanthEntity _datEntL1 = (DeepSeaSomnacanthEntity)sourceentity;
                  if (_datEntL1.getEntityData().get(DeepSeaSomnacanthEntity.DATA_somnaroar)) {
                     var10000 = true;
                     break label140;
                  }
               }

               var10000 = false;
            }

            if (var10000) {
               if (sourceentity instanceof LivingEntity) {
                  LivingEntity _entity = (LivingEntity)sourceentity;
                  if (!_entity.level().isClientSide()) {
                     _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, M3hCombat.beat(90), 10, false, false));
                  }
               }

               if (sourceentity instanceof DeepSeaSomnacanthEntity) {
                  ((DeepSeaSomnacanthEntity)sourceentity).setAnimation("DSsomnaroar");
               }

               M3hBoot.queueServerWork(40, () -> {
                  if (world instanceof Level _level) {
                     if (!_level.isClientSide()) {
                        _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_dssroar")), SoundSource.HOSTILE, 4.0F, 1.0F);
                     } else {
                        _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_dssroar")), SoundSource.HOSTILE, 4.0F, 1.0F, false);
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

                  if (sourceentity instanceof DeepSeaSomnacanthEntity _datEntSetL) {
                     _datEntSetL.getEntityData().set(DeepSeaSomnacanthEntity.DATA_somnaroarparticles, true);
                  }

                  M3hBoot.queueServerWork(50, () -> {
                     if (sourceentity instanceof DeepSeaSomnacanthEntity _datEntSetL) {
                        _datEntSetL.getEntityData().set(DeepSeaSomnacanthEntity.DATA_somnaroarparticles, false);
                     }

                  });
               });
               if (sourceentity instanceof DeepSeaSomnacanthEntity) {
                  DeepSeaSomnacanthEntity _datEntSetL = (DeepSeaSomnacanthEntity)sourceentity;
                  _datEntSetL.getEntityData().set(DeepSeaSomnacanthEntity.DATA_somnaroar, false);
               }
            } else {
               label133: {
                  if (sourceentity instanceof DeepSeaSomnacanthEntity) {
                     DeepSeaSomnacanthEntity _datEntL12 = (DeepSeaSomnacanthEntity)sourceentity;
                     if (_datEntL12.getEntityData().get(DeepSeaSomnacanthEntity.DATA_somnaWA)) {
                        var10000 = true;
                        break label133;
                     }
                  }

                  var10000 = false;
               }

               if (var10000 && entity.isUnderWater()) {
                  SomnaWildAssaultProcedure.execute(world, x, y, z, entity, sourceentity);
               }
            }

            label126: {
               if (sourceentity instanceof DeepSeaSomnacanthEntity) {
                  DeepSeaSomnacanthEntity _datEntL14 = (DeepSeaSomnacanthEntity)sourceentity;
                  if (_datEntL14.getEntityData().get(DeepSeaSomnacanthEntity.DATA_somnarage)) {
                     var10000 = true;
                     break label126;
                  }
               }

               var10000 = false;
            }

            if (var10000) {
               label119: {
                  if (sourceentity instanceof DeepSeaSomnacanthEntity) {
                     DeepSeaSomnacanthEntity _datEntL15 = (DeepSeaSomnacanthEntity)sourceentity;
                     if (_datEntL15.getEntityData().get(DeepSeaSomnacanthEntity.DATA_somnarageroar)) {
                        var10000 = true;
                        break label119;
                     }
                  }

                  var10000 = false;
               }

               if (var10000) {
                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)sourceentity;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, M3hCombat.beat(90), 10, false, false));
                     }
                  }

                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)sourceentity;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.HEAL, 1, 1, false, false));
                     }
                  }

                  if (sourceentity instanceof DeepSeaSomnacanthEntity) {
                     ((DeepSeaSomnacanthEntity)sourceentity).setAnimation("DSsomnaroar");
                  }

                  M3hBoot.queueServerWork(40, () -> {
                     if (world instanceof Level _level) {
                        if (!_level.isClientSide()) {
                           _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_dssroar")), SoundSource.HOSTILE, 4.0F, 1.0F);
                        } else {
                           _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_dssroar")), SoundSource.HOSTILE, 4.0F, 1.0F, false);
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

                     if (sourceentity instanceof DeepSeaSomnacanthEntity _datEntSetL) {
                        _datEntSetL.getEntityData().set(DeepSeaSomnacanthEntity.DATA_somnaroarparticles, true);
                     }

                     M3hBoot.queueServerWork(50, () -> {
                        if (sourceentity instanceof DeepSeaSomnacanthEntity _datEntSetL) {
                           _datEntSetL.getEntityData().set(DeepSeaSomnacanthEntity.DATA_somnaroarparticles, false);
                        }

                     });
                  });
                  if (sourceentity instanceof DeepSeaSomnacanthEntity) {
                     DeepSeaSomnacanthEntity _datEntSetL = (DeepSeaSomnacanthEntity)sourceentity;
                     _datEntSetL.getEntityData().set(DeepSeaSomnacanthEntity.DATA_somnarageroar, false);
                  }
               }
            }

            if (sourceentity.getPersistentData().getDouble("DSSomnaLeapTimer") != 0.0D && sourceentity.getPersistentData().getDouble("DSSomnaLeapTimerATK") != 0.0D) {
               sourceentity.getPersistentData().putDouble("DSSomnaLeapTimer", sourceentity.getPersistentData().getDouble("DSSomnaLeapTimer") - 1.0D);
            } else {
               label108: {
                  if (sourceentity instanceof DeepSeaSomnacanthEntity) {
                     DeepSeaSomnacanthEntity _datEntL29 = (DeepSeaSomnacanthEntity)sourceentity;
                     if (_datEntL29.getEntityData().get(DeepSeaSomnacanthEntity.DATA_somnaroar)) {
                        var10000 = true;
                        break label108;
                     }
                  }

                  var10000 = false;
               }

               if (!var10000) {
                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _livEnt30 = (LivingEntity)sourceentity;
                     if (_livEnt30.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                        return;
                     }
                  }

                  if (Math.random() < 0.5D || sourceentity.getPersistentData().getDouble("DSSomnaLeapTimerATK") == 0.0D) {
                     sourceentity.getPersistentData().putDouble("DSSAttackTimer", 65.0D /* GROID: was 145.0 */);
                     /* GROID: DSSWATimer is no longer put back here */
                     if (sourceentity instanceof DeepSeaSomnacanthEntity) {
                        DeepSeaSomnacanthEntity _datEntSetL = (DeepSeaSomnacanthEntity)sourceentity;
                        _datEntSetL.getEntityData().set(DeepSeaSomnacanthEntity.DATA_somnaattacks, false);
                     }

                     if (sourceentity instanceof LivingEntity) {
                        LivingEntity _entity = (LivingEntity)sourceentity;
                        if (!_entity.level().isClientSide()) {
                           _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, M3hCombat.beat(40), 10, false, false));
                        }
                     }

                     if (sourceentity instanceof DeepSeaSomnacanthEntity) {
                        ((DeepSeaSomnacanthEntity)sourceentity).setAnimation("leap");
                     }

                     M3hBoot.queueServerWork(15, () -> {
                        if (world instanceof Level _level) {
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.player.splash.high_speed")), SoundSource.HOSTILE, 4.0F, 1.0F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.player.splash.high_speed")), SoundSource.HOSTILE, 4.0F, 1.0F, false);
                           }
                        }

                        if (world instanceof Level _level) {
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.player.splash.high_speed")), SoundSource.HOSTILE, 4.0F, -1.0F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.player.splash.high_speed")), SoundSource.HOSTILE, 4.0F, -1.0F, false);
                           }
                        }

                        sourceentity.push(((double)sourceentity.level().clip(new ClipContext(sourceentity.getEyePosition(1.0F), sourceentity.getEyePosition(1.0F).add(sourceentity.getViewVector(1.0F).scale(5.0D)), Block.OUTLINE, Fluid.NONE, sourceentity)).getBlockPos().getX() - x) / 2.0D, 1.0D, ((double)sourceentity.level().clip(new ClipContext(sourceentity.getEyePosition(1.0F), sourceentity.getEyePosition(1.0F).add(sourceentity.getViewVector(1.0F).scale(5.0D)), Block.OUTLINE, Fluid.NONE, sourceentity)).getBlockPos().getZ() - z) / 2.0D);
                        if (sourceentity instanceof DeepSeaSomnacanthEntity _datEntSetL) {
                           _datEntSetL.getEntityData().set(DeepSeaSomnacanthEntity.DATA_somnaroarparticles, true);
                        }

                        M3hBoot.queueServerWork(10, () -> {
                           if (sourceentity instanceof DeepSeaSomnacanthEntity _datEntSetL) {
                              _datEntSetL.getEntityData().set(DeepSeaSomnacanthEntity.DATA_somnaroarparticles, false);
                           }

                        });
                     });
                     sourceentity.getPersistentData().putDouble("DSSomnaLeapTimerATK", 1.0D);
                  }

                  sourceentity.getPersistentData().putDouble("DSSomnaLeapTimer", 207.0D /* GROID: was 460.0 */);
               }
            }
         }

      }
   }
}
