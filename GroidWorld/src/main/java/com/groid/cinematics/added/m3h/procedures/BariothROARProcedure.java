package com.groid.cinematics.added.m3h.procedures;

import com.groid.cinematics.added.m3h.M3hCombat;
import java.util.Comparator;
import javax.annotation.Nullable;
import com.groid.cinematics.added.m3h.M3hBoot;
import com.groid.cinematics.added.m3h.entity.BariothEntity;
import com.groid.cinematics.added.m3h.M3hMobEffects;
import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor;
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
public class BariothROARProcedure {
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
            fly(sourceentity, x, z);   // GROID 0.269: but a lunge in the air keeps going (its Slowness 10 tripped the guard: Uragaan's roll bug)
            return;
         }
         if (sourceentity instanceof BariothEntity) {
            boolean var10000;
            label211: {
               sourceentity.lookAt(Anchor.EYES, new Vec3(entity.getX(), entity.getY() + 2.0D, entity.getZ()));
               if (sourceentity instanceof BariothEntity) {
                  BariothEntity _datEntL5 = (BariothEntity)sourceentity;
                  if (_datEntL5.getEntityData().get(BariothEntity.DATA_bariothroar)) {
                     var10000 = true;
                     break label211;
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

               if (sourceentity instanceof BariothEntity) {
                  ((BariothEntity)sourceentity).setAnimation("bariothroar");
               }

               M3hBoot.queueServerWork(25, () -> {
                  if (world instanceof Level _level) {
                     if (!_level.isClientSide()) {
                        _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_bariroar")), SoundSource.HOSTILE, 4.0F, 1.0F);
                     } else {
                        _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_bariroar")), SoundSource.HOSTILE, 4.0F, 1.0F, false);
                     }
                  }

                  Vec3 _center0 = new Vec3(x, y, z);

                  for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, com.groid.cinematics.added.beast.BeastDamage.area(sourceentity, _center0, 10.0D, null), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center0))).toList()) {
                     if (entityiterator instanceof LivingEntity _entity) {
                        if (!_entity.level().isClientSide()) {
                           _entity.addEffect(new MobEffectInstance((MobEffect)M3hMobEffects.TERRIFIED.get(), 50, 10, false, false));
                        }
                     }
                  }

                  if (sourceentity instanceof BariothEntity _datEntSetL) {
                     _datEntSetL.getEntityData().set(BariothEntity.DATA_bariroarparticles, true);
                  }

                  M3hBoot.queueServerWork(50, () -> {
                     if (sourceentity instanceof BariothEntity _datEntSetL) {
                        _datEntSetL.getEntityData().set(BariothEntity.DATA_bariroarparticles, false);
                     }

                  });
               });
               if (sourceentity instanceof BariothEntity) {
                  BariothEntity _datEntSetL = (BariothEntity)sourceentity;
                  _datEntSetL.getEntityData().set(BariothEntity.DATA_bariothroar, false);
               }
            } else {
               label204: {
                  if (sourceentity instanceof BariothEntity) {
                     BariothEntity _datEntL16 = (BariothEntity)sourceentity;
                     if (_datEntL16.getEntityData().get(BariothEntity.DATA_bariothWA)) {
                        var10000 = true;
                        break label204;
                     }
                  }

                  var10000 = false;
               }

               if (var10000) {
                  BariWildAssaultProcedure.execute(world, x, y, z, entity, sourceentity);
               } else {
                  label226: {
                     label198: {
                        if (sourceentity instanceof BariothEntity) {
                           BariothEntity _datEntL17 = (BariothEntity)sourceentity;
                           if (_datEntL17.getEntityData().get(BariothEntity.DATA_bariothprojectiletimer)) {
                              var10000 = true;
                              break label198;
                           }
                        }

                        var10000 = false;
                     }

                     if (var10000) {
                        label191: {
                           if (sourceentity instanceof BariothEntity) {
                              BariothEntity _datEntL18 = (BariothEntity)sourceentity;
                              if (_datEntL18.getEntityData().get(BariothEntity.DATA_bariothroar)) {
                                 var10000 = true;
                                 break label191;
                              }
                           }

                           var10000 = false;
                        }

                        if (!var10000) {
                           label185: {
                              if (sourceentity instanceof BariothEntity) {
                                 BariothEntity _datEntL19 = (BariothEntity)sourceentity;
                                 if (_datEntL19.getEntityData().get(BariothEntity.DATA_bariothflying)) {
                                    var10000 = true;
                                    break label185;
                                 }
                              }

                              var10000 = false;
                           }

                           if (!var10000) {
                              BariothFireballProcedure.execute(world, x, y, z, entity, sourceentity);
                              break label226;
                           }
                        }
                     }

                     label180: {
                        if (sourceentity instanceof BariothEntity) {
                           BariothEntity _datEntL20 = (BariothEntity)sourceentity;
                           if (_datEntL20.getEntityData().get(BariothEntity.DATA_bariothattack)) {
                              var10000 = true;
                              break label180;
                           }
                        }

                        var10000 = false;
                     }

                     if (var10000) {
                        label174: {
                           if (sourceentity instanceof BariothEntity) {
                              BariothEntity _datEntL21 = (BariothEntity)sourceentity;
                              if (_datEntL21.getEntityData().get(BariothEntity.DATA_bariothflying)) {
                                 var10000 = true;
                                 break label174;
                              }
                           }

                           var10000 = false;
                        }

                        if (var10000) {
                           BariothAttacksProcedure.execute(world, x, y, z, entity, sourceentity);
                        }
                     }
                  }
               }
            }

            label164: {
               if (sourceentity instanceof BariothEntity) {
                  BariothEntity _datEntL22 = (BariothEntity)sourceentity;
                  if (_datEntL22.getEntityData().get(BariothEntity.DATA_bariothrage)) {
                     var10000 = true;
                     break label164;
                  }
               }

               var10000 = false;
            }

            if (var10000) {
               label157: {
                  if (sourceentity instanceof BariothEntity) {
                     BariothEntity _datEntL23 = (BariothEntity)sourceentity;
                     if (_datEntL23.getEntityData().get(BariothEntity.DATA_bariothrageroar)) {
                        var10000 = true;
                        break label157;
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
                        _entity.addEffect(new MobEffectInstance(MobEffects.HEAL, 3, 1, false, false));
                     }
                  }

                  if (sourceentity instanceof BariothEntity) {
                     ((BariothEntity)sourceentity).setAnimation("bariothroar");
                  }

                  M3hBoot.queueServerWork(25, () -> {
                     if (world instanceof Level _level) {
                        if (!_level.isClientSide()) {
                           _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_bariroar")), SoundSource.HOSTILE, 4.0F, 1.0F);
                        } else {
                           _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_bariroar")), SoundSource.HOSTILE, 4.0F, 1.0F, false);
                        }
                     }

                     Vec3 _center1 = new Vec3(x, y, z);

                     for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, com.groid.cinematics.added.beast.BeastDamage.area(sourceentity, _center1, 10.0D, null), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center1))).toList()) {
                        if (entityiterator instanceof LivingEntity _entity) {
                           if (!_entity.level().isClientSide()) {
                              _entity.addEffect(new MobEffectInstance((MobEffect)M3hMobEffects.TERRIFIED.get(), 50, 10, false, false));
                           }
                        }
                     }

                     if (sourceentity instanceof BariothEntity _datEntSetL) {
                        _datEntSetL.getEntityData().set(BariothEntity.DATA_bariroarparticles, true);
                     }

                     M3hBoot.queueServerWork(50, () -> {
                        if (sourceentity instanceof BariothEntity _datEntSetL) {
                           _datEntSetL.getEntityData().set(BariothEntity.DATA_bariroarparticles, false);
                        }

                     });
                  });
                  if (sourceentity instanceof BariothEntity) {
                     BariothEntity _datEntSetL = (BariothEntity)sourceentity;
                     _datEntSetL.getEntityData().set(BariothEntity.DATA_bariothrageroar, false);
                  }
               }
            }

            fly(sourceentity, x, z);   // GROID 0.269: the flying lunge's push (also run while busy: see fly)

            if (sourceentity.getPersistentData().getDouble("BariothLeapTimer") != 0.0D && sourceentity.getPersistentData().getDouble("BariothLeapTimerATK") != 0.0D) {
               sourceentity.getPersistentData().putDouble("BariothLeapTimer", sourceentity.getPersistentData().getDouble("BariothLeapTimer") - 1.0D);
            } else {
               label140: {
                  if (sourceentity instanceof BariothEntity) {
                     BariothEntity _datEntL41 = (BariothEntity)sourceentity;
                     if (_datEntL41.getEntityData().get(BariothEntity.DATA_bariothroar)) {
                        var10000 = true;
                        break label140;
                     }
                  }

                  var10000 = false;
               }

               if (!var10000) {
                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _livEnt42 = (LivingEntity)sourceentity;
                     if (_livEnt42.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                        return;
                     }
                  }

                  if (!com.groid.cinematics.added.m3h.BariothMoves.OWNS_FIGHT && (Math.random() < 0.6D || sourceentity.getPersistentData().getDouble("BariothLeapTimerATK") == 0.0D)) {   // GROID 0.258: its own leap (Ice Pounce) replaces this one
                     sourceentity.getPersistentData().putDouble("BariothAttackTimer", 27.0D /* GROID: was 60.0 */);
                     /* GROID: BariothProjectileTimer is no longer put back here */
                     /* GROID: BariothWATimer is no longer put back here */
                     if (sourceentity instanceof LivingEntity) {
                        LivingEntity _entity = (LivingEntity)sourceentity;
                        if (!_entity.level().isClientSide()) {
                           _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, M3hCombat.beat(40), 10, false, false));
                        }
                     }

                     if (sourceentity instanceof BariothEntity) {
                        ((BariothEntity)sourceentity).setAnimation("leap");
                     }

                     if (sourceentity instanceof BariothEntity) {
                        BariothEntity _datEntSetL = (BariothEntity)sourceentity;
                        _datEntSetL.getEntityData().set(BariothEntity.DATA_bariothattack, false);
                     }

                     M3hBoot.queueServerWork(15, () -> {
                        if (sourceentity instanceof BariothEntity _datEntSetL) {
                           _datEntSetL.getEntityData().set(BariothEntity.DATA_bariroarparticles, true);
                        }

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

                        M3hCombat.leap(sourceentity, 0.8);
                        M3hBoot.queueServerWork(15, () -> {
                           if (sourceentity instanceof BariothEntity _datEntSetL) {
                              _datEntSetL.getEntityData().set(BariothEntity.DATA_bariroarparticles, false);
                           }

                           sourceentity.setDeltaMovement(new Vec3(0.0D, -1.0D, 0.0D));
                        });
                     });
                     sourceentity.getPersistentData().putDouble("BariothLeapTimerATK", 1.0D);
                  }

                  sourceentity.getPersistentData().putDouble("BariothLeapTimer", 135.0D /* GROID: was 300.0 */);
               }
            }
         }

      }
   }

   public static void fly(Entity sourceentity, double x, double z) {
      if (sourceentity.level().isClientSide() || sourceentity.getPersistentData().getInt("GroidMotionTick") == sourceentity.tickCount + 1) return;   // GROID 0.269: once a tick, server only
      sourceentity.getPersistentData().putInt("GroidMotionTick", sourceentity.tickCount + 1);
      boolean var10000;
      label150: {
         if (sourceentity instanceof BariothEntity) {
            BariothEntity _datEntL35 = (BariothEntity)sourceentity;
            if (_datEntL35.getEntityData().get(BariothEntity.DATA_bariothflying)) {
               var10000 = true;
               break label150;
            }
         }

         var10000 = false;
      }

      if (var10000) {
         sourceentity.push(((double)sourceentity.level().clip(new ClipContext(sourceentity.getEyePosition(1.0F), sourceentity.getEyePosition(1.0F).add(sourceentity.getViewVector(1.0F).scale(10.0D)), Block.OUTLINE, Fluid.NONE, sourceentity)).getBlockPos().getX() - x) / 256.0D, 0.0D, ((double)sourceentity.level().clip(new ClipContext(sourceentity.getEyePosition(1.0F), sourceentity.getEyePosition(1.0F).add(sourceentity.getViewVector(1.0F).scale(10.0D)), Block.OUTLINE, Fluid.NONE, sourceentity)).getBlockPos().getZ() - z) / 256.0D);
      }
   }
}
