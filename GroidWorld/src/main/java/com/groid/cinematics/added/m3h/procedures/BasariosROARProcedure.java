package com.groid.cinematics.added.m3h.procedures;

import com.groid.cinematics.added.m3h.M3hCombat;
import java.util.Comparator;
import javax.annotation.Nullable;
import com.groid.cinematics.added.m3h.M3hBoot;
import com.groid.cinematics.added.m3h.entity.BasariosEntity;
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
public class BasariosROARProcedure {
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
         if (sourceentity instanceof BasariosEntity) {
            boolean var10000;
            label162: {
               if (sourceentity instanceof BasariosEntity) {
                  BasariosEntity _datEntL1 = (BasariosEntity)sourceentity;
                  if (_datEntL1.getEntityData().get(BasariosEntity.DATA_basariosroar)) {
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
                     _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, M3hCombat.beat(100), 10, false, false));
                  }
               }

               if (sourceentity instanceof BasariosEntity) {
                  ((BasariosEntity)sourceentity).setAnimation("basariosroar");
               }

               M3hBoot.queueServerWork(30, () -> {
                  if (world instanceof Level _level) {
                     if (!_level.isClientSide()) {
                        _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_basaroar")), SoundSource.HOSTILE, 4.0F, 1.4F);
                     } else {
                        _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_basaroar")), SoundSource.HOSTILE, 4.0F, 1.4F, false);
                     }
                  }

                  Vec3 _center0 = new Vec3(x, y, z);

                  for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, com.groid.cinematics.added.beast.BeastDamage.area(sourceentity, _center0, 10.0D, null), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center0))).toList()) {
                     if (entityiterator instanceof LivingEntity _entity) {
                        if (!_entity.level().isClientSide()) {
                           _entity.addEffect(new MobEffectInstance((MobEffect)M3hMobEffects.TERRIFIED.get(), 60, 10, false, false));
                        }
                     }
                  }

                  if (sourceentity instanceof BasariosEntity _datEntSetL) {
                     _datEntSetL.getEntityData().set(BasariosEntity.DATA_basaroarparticles, true);
                  }

                  M3hBoot.queueServerWork(60, () -> {
                     if (sourceentity instanceof BasariosEntity _datEntSetL) {
                        _datEntSetL.getEntityData().set(BasariosEntity.DATA_basaroarparticles, false);
                     }

                  });
               });
               if (sourceentity instanceof BasariosEntity) {
                  BasariosEntity _datEntSetL = (BasariosEntity)sourceentity;
                  _datEntSetL.getEntityData().set(BasariosEntity.DATA_basariosroar, false);
               }
            } else {
               label176: {
                  label155: {
                     if (sourceentity instanceof BasariosEntity) {
                        BasariosEntity _datEntL12 = (BasariosEntity)sourceentity;
                        if (_datEntL12.getEntityData().get(BasariosEntity.DATA_basariosprojectiletimer)) {
                           var10000 = true;
                           break label155;
                        }
                     }

                     var10000 = false;
                  }

                  if (var10000) {
                     label148: {
                        if (sourceentity instanceof BasariosEntity) {
                           BasariosEntity _datEntL13 = (BasariosEntity)sourceentity;
                           if (_datEntL13.getEntityData().get(BasariosEntity.DATA_basariosroar)) {
                              var10000 = true;
                              break label148;
                           }
                        }

                        var10000 = false;
                     }

                     if (!var10000) {
                        BasariosFireballProcedure.execute(world, x, y, z, entity, sourceentity);
                        break label176;
                     }
                  }

                  label143: {
                     if (sourceentity instanceof BasariosEntity) {
                        BasariosEntity _datEntL14 = (BasariosEntity)sourceentity;
                        if (_datEntL14.getEntityData().get(BasariosEntity.DATA_basariosWA)) {
                           var10000 = true;
                           break label143;
                        }
                     }

                     var10000 = false;
                  }

                  if (var10000) {
                     BasarWildAssaultProcedure.execute(world, x, y, z, entity, sourceentity);
                  }
               }
            }

            label135: {
               if (sourceentity instanceof BasariosEntity) {
                  BasariosEntity _datEntL15 = (BasariosEntity)sourceentity;
                  if (_datEntL15.getEntityData().get(BasariosEntity.DATA_basariosrage)) {
                     var10000 = true;
                     break label135;
                  }
               }

               var10000 = false;
            }

            if (var10000) {
               label128: {
                  if (sourceentity instanceof BasariosEntity) {
                     BasariosEntity _datEntL16 = (BasariosEntity)sourceentity;
                     if (_datEntL16.getEntityData().get(BasariosEntity.DATA_basariosrageroar)) {
                        var10000 = true;
                        break label128;
                     }
                  }

                  var10000 = false;
               }

               if (var10000) {
                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)sourceentity;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, M3hCombat.beat(100), 10, false, false));
                     }
                  }

                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)sourceentity;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.HEAL, 3, 1, false, false));
                     }
                  }

                  if (sourceentity instanceof BasariosEntity) {
                     ((BasariosEntity)sourceentity).setAnimation("basariosroar");
                  }

                  M3hBoot.queueServerWork(30, () -> {
                     if (world instanceof Level _level) {
                        if (!_level.isClientSide()) {
                           _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_basaroar")), SoundSource.HOSTILE, 4.0F, 1.4F);
                        } else {
                           _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_basaroar")), SoundSource.HOSTILE, 4.0F, 1.4F, false);
                        }
                     }

                     Vec3 _center1 = new Vec3(x, y, z);

                     for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, com.groid.cinematics.added.beast.BeastDamage.area(sourceentity, _center1, 10.0D, null), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center1))).toList()) {
                        if (entityiterator instanceof LivingEntity _entity) {
                           if (!_entity.level().isClientSide()) {
                              _entity.addEffect(new MobEffectInstance((MobEffect)M3hMobEffects.TERRIFIED.get(), 60, 10, false, false));
                           }
                        }
                     }

                     if (sourceentity instanceof BasariosEntity _datEntSetL) {
                        _datEntSetL.getEntityData().set(BasariosEntity.DATA_basaroarparticles, true);
                     }

                     M3hBoot.queueServerWork(60, () -> {
                        if (sourceentity instanceof BasariosEntity _datEntSetL) {
                           _datEntSetL.getEntityData().set(BasariosEntity.DATA_basaroarparticles, false);
                        }

                     });
                  });
                  if (sourceentity instanceof BasariosEntity) {
                     BasariosEntity _datEntSetL = (BasariosEntity)sourceentity;
                     _datEntSetL.getEntityData().set(BasariosEntity.DATA_basariosrageroar, false);
                  }
               }
            }

            if (sourceentity.getPersistentData().getDouble("BasariosLeapTimer") != 0.0D && sourceentity.getPersistentData().getDouble("BasariosLeapTimerATK") != 0.0D) {
               sourceentity.getPersistentData().putDouble("BasariosLeapTimer", sourceentity.getPersistentData().getDouble("BasariosLeapTimer") - 1.0D);
            } else {
               label117: {
                  if (sourceentity instanceof BasariosEntity) {
                     BasariosEntity _datEntL30 = (BasariosEntity)sourceentity;
                     if (_datEntL30.getEntityData().get(BasariosEntity.DATA_basariosroar)) {
                        var10000 = true;
                        break label117;
                     }
                  }

                  var10000 = false;
               }

               if (!var10000) {
                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _livEnt31 = (LivingEntity)sourceentity;
                     if (_livEnt31.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                        return;
                     }
                  }

                  if (Math.random() < 0.6D || sourceentity.getPersistentData().getDouble("BasariosLeapTimerATK") == 0.0D) {
                     /* GROID: BasariosWATimer is no longer put back here */
                     sourceentity.getPersistentData().putDouble("BasariosAttackTimer", 36.0D /* GROID: was 80.0 */);
                     /* GROID: BasariosProjectileTimer is no longer put back here */
                     if (sourceentity instanceof LivingEntity) {
                        LivingEntity _entity = (LivingEntity)sourceentity;
                        if (!_entity.level().isClientSide()) {
                           _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, M3hCombat.beat(80), 10, false, false));
                        }
                     }

                     if (sourceentity instanceof BasariosEntity) {
                        ((BasariosEntity)sourceentity).setAnimation("leap");
                     }

                     if (sourceentity instanceof BasariosEntity) {
                        BasariosEntity _datEntSetL = (BasariosEntity)sourceentity;
                        _datEntSetL.getEntityData().set(BasariosEntity.DATA_basariosattack, false);
                     }

                     M3hBoot.queueServerWork(25, () -> {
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

                        if (sourceentity instanceof BasariosEntity _datEntSetL) {
                           _datEntSetL.getEntityData().set(BasariosEntity.DATA_basaroarparticles, true);
                        }

                        M3hBoot.queueServerWork(5, () -> {
                           if (sourceentity instanceof BasariosEntity _datEntSetL) {
                              _datEntSetL.getEntityData().set(BasariosEntity.DATA_basaroarparticles, false);
                           }

                           M3hCombat.leap(sourceentity, 1.0);
                        });
                        M3hBoot.queueServerWork(15, () -> {
                           if (sourceentity instanceof BasariosEntity _datEntSetL) {
                              _datEntSetL.getEntityData().set(BasariosEntity.DATA_basaroarparticles, true);
                           }

                           sourceentity.setDeltaMovement(new Vec3(0.0D, -1.0D, 0.0D));
                           M3hBoot.queueServerWork(10, () -> {
                              if (sourceentity instanceof BasariosEntity _datEntSetL) {
                                 _datEntSetL.getEntityData().set(BasariosEntity.DATA_basaroarparticles, false);
                              }

                           });
                        });
                     });
                     sourceentity.getPersistentData().putDouble("BasariosLeapTimerATK", 1.0D);
                  }

                  sourceentity.getPersistentData().putDouble("BasariosLeapTimer", 135.0D /* GROID: was 300.0 */);
               }
            }
         }

      }
   }
}
