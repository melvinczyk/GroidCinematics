package com.groid.cinematics.added.m3h.procedures;

import com.groid.cinematics.added.m3h.M3hCombat;
import java.util.Comparator;
import javax.annotation.Nullable;
import com.groid.cinematics.added.m3h.M3hBoot;
import com.groid.cinematics.added.m3h.entity.PlesiothEntity;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.registries.ForgeRegistries;

@EventBusSubscriber
public class PlesiothROARProcedure {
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
         if (sourceentity instanceof PlesiothEntity) {
            boolean var10000;
            label90: {
               if (sourceentity instanceof PlesiothEntity) {
                  PlesiothEntity _datEntL1 = (PlesiothEntity)sourceentity;
                  if (_datEntL1.getEntityData().get(PlesiothEntity.DATA_plesroar)) {
                     var10000 = true;
                     break label90;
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

               if (sourceentity instanceof PlesiothEntity) {
                  ((PlesiothEntity)sourceentity).setAnimation("plesiothroar");
               }

               M3hBoot.queueServerWork(40, () -> {
                  if (world instanceof Level _level) {
                     if (!_level.isClientSide()) {
                        _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_plesiroar")), SoundSource.HOSTILE, 4.0F, 0.6F);
                     } else {
                        _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_plesiroar")), SoundSource.HOSTILE, 4.0F, 0.6F, false);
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

                  if (sourceentity instanceof PlesiothEntity _datEntSetL) {
                     _datEntSetL.getEntityData().set(PlesiothEntity.DATA_plesiroarparticles, true);
                  }

                  M3hBoot.queueServerWork(35, () -> {
                     if (sourceentity instanceof PlesiothEntity _datEntSetL) {
                        _datEntSetL.getEntityData().set(PlesiothEntity.DATA_plesiroarparticles, false);
                     }

                  });
               });
               if (sourceentity instanceof PlesiothEntity) {
                  PlesiothEntity _datEntSetL = (PlesiothEntity)sourceentity;
                  _datEntSetL.getEntityData().set(PlesiothEntity.DATA_plesroar, false);
               }
            } else {
               label83: {
                  if (sourceentity instanceof PlesiothEntity) {
                     PlesiothEntity _datEntL12 = (PlesiothEntity)sourceentity;
                     if (_datEntL12.getEntityData().get(PlesiothEntity.DATA_plesWA)) {
                        var10000 = true;
                        break label83;
                     }
                  }

                  var10000 = false;
               }

               if (var10000) {   // GROID: the original waited for the target to be under water
                  PlesWildAssaultProcedure.execute(world, x, y, z, entity, sourceentity);
               }
            }

            label76: {
               if (sourceentity instanceof PlesiothEntity) {
                  PlesiothEntity _datEntL14 = (PlesiothEntity)sourceentity;
                  if (_datEntL14.getEntityData().get(PlesiothEntity.DATA_plesrage)) {
                     var10000 = true;
                     break label76;
                  }
               }

               var10000 = false;
            }

            if (var10000) {
               label70: {
                  if (sourceentity instanceof PlesiothEntity) {
                     PlesiothEntity _datEntL15 = (PlesiothEntity)sourceentity;
                     if (_datEntL15.getEntityData().get(PlesiothEntity.DATA_plesrageroar)) {
                        var10000 = true;
                        break label70;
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

                  if (sourceentity instanceof PlesiothEntity) {
                     ((PlesiothEntity)sourceentity).setAnimation("plesiothroar");
                  }

                  M3hBoot.queueServerWork(40, () -> {
                     if (world instanceof Level _level) {
                        if (!_level.isClientSide()) {
                           _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_plesiroar")), SoundSource.HOSTILE, 4.0F, 0.6F);
                        } else {
                           _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_plesiroar")), SoundSource.HOSTILE, 4.0F, 0.6F, false);
                        }
                     }

                     Vec3 _center1 = new Vec3(x, y, z);

                     for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, com.groid.cinematics.added.beast.BeastDamage.area(sourceentity, _center1, 10.0D, null), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center1))).toList()) {
                        if (entityiterator instanceof LivingEntity _entity) {
                           if (!_entity.level().isClientSide()) {
                              _entity.addEffect(new MobEffectInstance((MobEffect)M3hMobEffects.TERRIFIED.get(), 35, 10, false, false));
                           }
                        }
                     }

                     if (sourceentity instanceof PlesiothEntity _datEntSetL) {
                        _datEntSetL.getEntityData().set(PlesiothEntity.DATA_plesiroarparticles, true);
                     }

                     M3hBoot.queueServerWork(35, () -> {
                        if (sourceentity instanceof PlesiothEntity _datEntSetL) {
                           _datEntSetL.getEntityData().set(PlesiothEntity.DATA_plesiroarparticles, false);
                        }

                     });
                  });
                  if (sourceentity instanceof PlesiothEntity) {
                     PlesiothEntity _datEntSetL = (PlesiothEntity)sourceentity;
                     _datEntSetL.getEntityData().set(PlesiothEntity.DATA_plesrageroar, false);
                  }
               }
            }
         }

      }
   }
}
