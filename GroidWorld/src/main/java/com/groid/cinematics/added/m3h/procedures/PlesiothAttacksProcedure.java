package com.groid.cinematics.added.m3h.procedures;

import java.util.Comparator;
import javax.annotation.Nullable;
import com.groid.cinematics.added.m3h.M3hBoot;
import com.groid.cinematics.added.m3h.entity.PlesiothEntity;
import com.groid.cinematics.added.m3h.M3hMobEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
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
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.registries.ForgeRegistries;

@EventBusSubscriber
public class PlesiothAttacksProcedure {
   @SubscribeEvent
   public static void onEntityAttacked(LivingAttackEvent event) {
      if (event != null && event.getEntity() != null) {
         execute(event, event.getEntity().level(), event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ(), event.getEntity(), event.getSource().getEntity());
      }

   }

   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, Entity sourceentity) {
      execute((Event)null, world, x, y, z, entity, sourceentity);
   }

   private static void execute(@Nullable Event event, LevelAccessor world, double x, double y, double z, Entity entity, Entity sourceentity) {
      if (entity != null && sourceentity != null) {
         if (!world.isClientSide() && sourceentity instanceof PlesiothEntity) {
            boolean var10000;
            label103: {
               if (sourceentity instanceof PlesiothEntity) {
                  PlesiothEntity _datEntL2 = (PlesiothEntity)sourceentity;
                  if (_datEntL2.getEntityData().get(PlesiothEntity.DATA_plesattacks)) {
                     var10000 = true;
                     break label103;
                  }
               }

               var10000 = false;
            }

            if (var10000) {
               if (Math.random() < 0.4D) {
                  if (sourceentity instanceof PlesiothEntity) {
                     ((PlesiothEntity)sourceentity).setAnimation("plesiothattack1");
                  }

                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)sourceentity;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, Math.round(65 / M3hBoot.SPEED), 10, false, false));
                     }
                  }

                  M3hBoot.queueServerWork(35, () -> {
                     if (sourceentity.isAlive()) {
                        if (sourceentity instanceof LivingEntity) {
                           LivingEntity _livEnt6 = (LivingEntity)sourceentity;
                           if (_livEnt6.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                              return;
                           }
                        }

                        if (world instanceof Level) {
                           Level _level = (Level)world;
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.warden.sonic_boom")), SoundSource.HOSTILE, 3.0F, 1.0F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.warden.sonic_boom")), SoundSource.HOSTILE, 3.0F, 1.0F, false);
                           }
                        }

                        if (world instanceof Level) {
                           Level _level = (Level)world;
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.player.splash.high_speed")), SoundSource.HOSTILE, 3.0F, 1.0F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.player.splash.high_speed")), SoundSource.HOSTILE, 3.0F, 1.0F, false);
                           }
                        }

                        Vec3 _center0 = new Vec3(x, y, z);

                        for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center0, _center0)).inflate(6.5D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center0))).toList()) {
                           if (entityiterator != sourceentity && !entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural")))) {
                              DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_ples_damage"))));
                              int var10003;
                              if (sourceentity instanceof PlesiothEntity) {
                                 PlesiothEntity _datEntI = (PlesiothEntity)sourceentity;
                                 var10003 = _datEntI.getEntityData().get(PlesiothEntity.DATA_plesistrength);
                              } else {
                                 var10003 = 0;
                              }

                              entityiterator.hurt(var10001, (float)((36 + var10003) * M3hBoot.power(sourceentity)));
                              if (Math.random() < 0.3D && entityiterator instanceof LivingEntity) {
                                 LivingEntity _entity = (LivingEntity)entityiterator;
                                 if (!_entity.level().isClientSide()) {
                                    _entity.addEffect(new MobEffectInstance((MobEffect)M3hMobEffects.STUN.get(), 70, 2, false, false));
                                 }
                              }

                              if (entityiterator.getX() > 0.0D) {
                                 entityiterator.setDeltaMovement(new Vec3(-1.0D, 0.0D, 0.0D));
                              } else {
                                 entityiterator.setDeltaMovement(new Vec3(1.0D, 0.0D, 0.0D));
                              }
                           }
                        }

                        if (sourceentity instanceof PlesiothEntity) {
                           PlesiothEntity _datEntSetL = (PlesiothEntity)sourceentity;
                           _datEntSetL.getEntityData().set(PlesiothEntity.DATA_plesiroarparticles, true);
                        }

                        M3hBoot.queueServerWork(5, () -> {
                           if (sourceentity instanceof PlesiothEntity _datEntSetL) {
                              _datEntSetL.getEntityData().set(PlesiothEntity.DATA_plesiroarparticles, false);
                           }

                        });
                     }

                  });
               } else if (Math.random() < 0.4D) {
                  if (sourceentity instanceof PlesiothEntity) {
                     ((PlesiothEntity)sourceentity).setAnimation("plesiothattack2");
                  }

                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)sourceentity;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, Math.round(95 / M3hBoot.SPEED), 10, false, false));
                     }
                  }

                  M3hBoot.queueServerWork(30, () -> {
                     if (sourceentity.isAlive()) {
                        if (sourceentity instanceof LivingEntity) {
                           LivingEntity _livEnt26 = (LivingEntity)sourceentity;
                           if (_livEnt26.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                              return;
                           }
                        }

                        if (world instanceof Level) {
                           Level _level = (Level)world;
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.player.splash.high_speed")), SoundSource.HOSTILE, 3.0F, -2.0F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.player.splash.high_speed")), SoundSource.HOSTILE, 3.0F, -2.0F, false);
                           }
                        }

                        if (world instanceof Level) {
                           Level _level = (Level)world;
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.warden.sonic_boom")), SoundSource.HOSTILE, 3.0F, 1.5F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.warden.sonic_boom")), SoundSource.HOSTILE, 3.0F, 1.5F, false);
                           }
                        }

                        Vec3 _center1 = new Vec3(x, y, z);

                        for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center1, _center1)).inflate(4.5D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center1))).toList()) {
                           if (entityiterator != sourceentity && !entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural")))) {
                              DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_ples_damage"))));
                              int var10003;
                              if (sourceentity instanceof PlesiothEntity) {
                                 PlesiothEntity _datEntI = (PlesiothEntity)sourceentity;
                                 var10003 = _datEntI.getEntityData().get(PlesiothEntity.DATA_plesistrength);
                              } else {
                                 var10003 = 0;
                              }

                              entityiterator.hurt(var10001, (float)((10 + var10003) * M3hBoot.power(sourceentity)));
                              entityiterator.setDeltaMovement(new Vec3(0.0D, 1.0D, 0.0D));
                           }
                        }

                        if (sourceentity instanceof PlesiothEntity) {
                           PlesiothEntity _datEntSetL = (PlesiothEntity)sourceentity;
                           _datEntSetL.getEntityData().set(PlesiothEntity.DATA_plesiroarparticles, true);
                        }

                        M3hBoot.queueServerWork(10, () -> {
                           if (sourceentity instanceof PlesiothEntity _datEntSetL) {
                              _datEntSetL.getEntityData().set(PlesiothEntity.DATA_plesiroarparticles, false);
                           }

                        });
                        M3hBoot.queueServerWork(30, () -> {
                           if (sourceentity.isAlive()) {
                              if (sourceentity instanceof LivingEntity) {
                                 LivingEntity _livEnt40 = (LivingEntity)sourceentity;
                                 if (_livEnt40.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                                    return;
                                 }
                              }

                              if (world instanceof Level) {
                                 Level _level = (Level)world;
                                 if (!_level.isClientSide()) {
                                    _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 3.0F, -2.0F);
                                 } else {
                                    _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 3.0F, -2.0F, false);
                                 }
                              }

                              if (world instanceof Level) {
                                 Level _level = (Level)world;
                                 if (!_level.isClientSide()) {
                                    _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 3.0F, -2.0F);
                                 } else {
                                    _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 3.0F, -2.0F, false);
                                 }
                              }

                              if (world instanceof Level) {
                                 Level _level = (Level)world;
                                 if (!_level.isClientSide()) {
                                    _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.player.splash.high_speed")), SoundSource.HOSTILE, 5.0F, 1.0F);
                                 } else {
                                    _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.player.splash.high_speed")), SoundSource.HOSTILE, 5.0F, 1.0F, false);
                                 }
                              }

                              if (world instanceof Level) {
                                 Level _level = (Level)world;
                                 if (!_level.isClientSide()) {
                                    _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.warden.sonic_boom")), SoundSource.HOSTILE, 3.0F, 1.5F);
                                 } else {
                                    _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.warden.sonic_boom")), SoundSource.HOSTILE, 3.0F, 1.5F, false);
                                 }
                              }

                              Vec3 _center2 = new Vec3(x, y, z);

                              for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center2, _center2)).inflate(6.0D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center2))).toList()) {
                                 if (entityiterator != sourceentity && !entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural")))) {
                                    DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_ples_damage"))));
                                    int var10003;
                                    if (sourceentity instanceof PlesiothEntity) {
                                       PlesiothEntity _datEntI = (PlesiothEntity)sourceentity;
                                       var10003 = _datEntI.getEntityData().get(PlesiothEntity.DATA_plesistrength);
                                    } else {
                                       var10003 = 0;
                                    }

                                    entityiterator.hurt(var10001, (float)((55 + var10003) * M3hBoot.power(sourceentity)));
                                    entity.setDeltaMovement(new Vec3(0.0D, 3.0D, 0.0D));
                                 }
                              }

                              if (sourceentity instanceof PlesiothEntity) {
                                 PlesiothEntity _datEntSetL = (PlesiothEntity)sourceentity;
                                 _datEntSetL.getEntityData().set(PlesiothEntity.DATA_plesiroarparticles, true);
                              }

                              M3hBoot.queueServerWork(10, () -> {
                                 if (sourceentity instanceof PlesiothEntity _datEntSetL) {
                                    _datEntSetL.getEntityData().set(PlesiothEntity.DATA_plesiroarparticles, false);
                                 }

                              });
                           }

                        });
                     }

                  });
               } else if (Math.random() < 0.4D) {
                  if (sourceentity instanceof PlesiothEntity) {
                     ((PlesiothEntity)sourceentity).setAnimation("plesiothattack3");
                  }

                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)sourceentity;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, Math.round(65 / M3hBoot.SPEED), 10, false, false));
                     }
                  }

                  M3hBoot.queueServerWork(35, () -> {
                     if (sourceentity.isAlive()) {
                        if (sourceentity instanceof LivingEntity) {
                           LivingEntity _livEnt60 = (LivingEntity)sourceentity;
                           if (_livEnt60.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                              return;
                           }
                        }

                        if (world instanceof Level) {
                           Level _level = (Level)world;
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, -0.6F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, -0.6F, false);
                           }
                        }

                        if (world instanceof Level) {
                           Level _level = (Level)world;
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, -0.6F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, -0.6F, false);
                           }
                        }

                        if (world instanceof Level) {
                           Level _level = (Level)world;
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.player.splash.high_speed")), SoundSource.HOSTILE, 3.0F, -0.6F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.player.splash.high_speed")), SoundSource.HOSTILE, 3.0F, -0.6F, false);
                           }
                        }

                        Vec3 _center3 = new Vec3(x, y, z);

                        for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center3, _center3)).inflate(4.0D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center3))).toList()) {
                           if (entityiterator != sourceentity && !entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural")))) {
                              DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_ples_damage"))));
                              int var10003;
                              if (sourceentity instanceof PlesiothEntity) {
                                 PlesiothEntity _datEntI = (PlesiothEntity)sourceentity;
                                 var10003 = _datEntI.getEntityData().get(PlesiothEntity.DATA_plesistrength);
                              } else {
                                 var10003 = 0;
                              }

                              entityiterator.hurt(var10001, (float)((35 + var10003) * M3hBoot.power(sourceentity)));
                              if (entityiterator.getX() > 0.0D) {
                                 entityiterator.setDeltaMovement(new Vec3(-2.0D, 1.2D, 0.0D));
                              } else {
                                 entityiterator.setDeltaMovement(new Vec3(2.0D, 1.2D, 0.0D));
                              }
                           }
                        }
                     }

                  });
               } else if (Math.random() < 0.5D) {
                  if (sourceentity instanceof PlesiothEntity) {
                     ((PlesiothEntity)sourceentity).setAnimation("plesiothattack4");
                  }

                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)sourceentity;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, Math.round(70 / M3hBoot.SPEED), 10, false, false));
                     }
                  }

                  M3hBoot.queueServerWork(25, () -> {
                     if (sourceentity.isAlive()) {
                        if (sourceentity instanceof LivingEntity) {
                           LivingEntity _livEnt77 = (LivingEntity)sourceentity;
                           if (_livEnt77.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                              return;
                           }
                        }

                        if (world instanceof Level) {
                           Level _level = (Level)world;
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, 1.2F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, 1.2F, false);
                           }
                        }

                        if (world instanceof Level) {
                           Level _level = (Level)world;
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, 1.2F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, 1.2F, false);
                           }
                        }

                        Vec3 _center4 = new Vec3(x, y, z);

                        for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center4, _center4)).inflate(5.0D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center4))).toList()) {
                           if (entityiterator != sourceentity && !entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural")))) {
                              DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_ples_damage"))));
                              int var10003;
                              if (sourceentity instanceof PlesiothEntity) {
                                 PlesiothEntity _datEntI = (PlesiothEntity)sourceentity;
                                 var10003 = _datEntI.getEntityData().get(PlesiothEntity.DATA_plesistrength);
                              } else {
                                 var10003 = 0;
                              }

                              entityiterator.hurt(var10001, (float)((30 + var10003) * M3hBoot.power(sourceentity)));
                              if (entityiterator.getX() > 0.0D) {
                                 entityiterator.setDeltaMovement(new Vec3(-2.0D, 0.0D, 0.0D));
                              } else {
                                 entityiterator.setDeltaMovement(new Vec3(2.0D, 0.0D, 0.0D));
                              }
                           }
                        }
                     }

                  });
               } else if (Math.random() < 0.5D) {
                  if (sourceentity instanceof PlesiothEntity) {
                     ((PlesiothEntity)sourceentity).setAnimation("plesiothattack5");
                  }

                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)sourceentity;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, Math.round(100 / M3hBoot.SPEED), 10, false, false));
                     }
                  }

                  M3hBoot.queueServerWork(25, () -> {
                     if (sourceentity.isAlive()) {
                        if (sourceentity instanceof LivingEntity) {
                           LivingEntity _livEnt93 = (LivingEntity)sourceentity;
                           if (_livEnt93.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                              return;
                           }
                        }

                        if (world instanceof Level) {
                           Level _level = (Level)world;
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, 1.2F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, 1.2F, false);
                           }
                        }

                        Vec3 _center5 = new Vec3(x, y, z);

                        for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center5, _center5)).inflate(5.0D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center5))).toList()) {
                           if (entityiterator != sourceentity && !entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural")))) {
                              DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_ples_damage"))));
                              int var10003;
                              if (sourceentity instanceof PlesiothEntity) {
                                 PlesiothEntity _datEntI = (PlesiothEntity)sourceentity;
                                 var10003 = _datEntI.getEntityData().get(PlesiothEntity.DATA_plesistrength);
                              } else {
                                 var10003 = 0;
                              }

                              entityiterator.hurt(var10001, (float)((30 + var10003) * M3hBoot.power(sourceentity)));
                           }
                        }

                        M3hBoot.queueServerWork(45, () -> {
                           if (sourceentity.isAlive()) {
                              if (sourceentity instanceof LivingEntity) {
                                 LivingEntity _livEnt102 = (LivingEntity)sourceentity;
                                 if (_livEnt102.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                                    return;
                                 }
                              }

                              if (world instanceof Level) {
                                 Level _level = (Level)world;
                                 if (!_level.isClientSide()) {
                                    _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.player.splash.high_speed")), SoundSource.HOSTILE, 5.0F, 1.0F);
                                 } else {
                                    _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.player.splash.high_speed")), SoundSource.HOSTILE, 5.0F, 1.0F, false);
                                 }
                              }

                              if (world instanceof Level) {
                                 Level _level = (Level)world;
                                 if (!_level.isClientSide()) {
                                    _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, 1.2F);
                                 } else {
                                    _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, 1.2F, false);
                                 }
                              }

                              Vec3 _center6 = new Vec3(x, y, z);

                              for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center6, _center6)).inflate(5.5D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center6))).toList()) {
                                 if (entityiterator != sourceentity && !entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural")))) {
                                    DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_ples_damage"))));
                                    int var10003;
                                    if (sourceentity instanceof PlesiothEntity) {
                                       PlesiothEntity _datEntI = (PlesiothEntity)sourceentity;
                                       var10003 = _datEntI.getEntityData().get(PlesiothEntity.DATA_plesistrength);
                                    } else {
                                       var10003 = 0;
                                    }

                                    entityiterator.hurt(var10001, (float)((30 + var10003) * M3hBoot.power(sourceentity)));
                                    if (entityiterator.getX() > 0.0D) {
                                       entityiterator.setDeltaMovement(new Vec3(-2.0D, 0.0D, 0.0D));
                                    } else {
                                       entityiterator.setDeltaMovement(new Vec3(2.0D, 0.0D, 0.0D));
                                    }
                                 }
                              }
                           }

                        });
                     }

                  });
               } else if (Math.random() < 1.0D) {
                  if (sourceentity instanceof PlesiothEntity) {
                     ((PlesiothEntity)sourceentity).setAnimation("plesiothattack6");
                  }

                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)sourceentity;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, Math.round(100 / M3hBoot.SPEED), 10, false, false));
                     }
                  }

                  M3hBoot.queueServerWork(55, () -> {
                     if (sourceentity.isAlive()) {
                        if (sourceentity instanceof LivingEntity) {
                           LivingEntity _livEnt119 = (LivingEntity)sourceentity;
                           if (_livEnt119.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                              return;
                           }
                        }

                        if (world instanceof Level) {
                           Level _level = (Level)world;
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.warden.sonic_boom")), SoundSource.HOSTILE, 3.0F, 1.2F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.warden.sonic_boom")), SoundSource.HOSTILE, 3.0F, 1.2F, false);
                           }
                        }

                        if (world instanceof Level) {
                           Level _level = (Level)world;
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.player.splash.high_speed")), SoundSource.HOSTILE, 3.0F, -0.8F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.player.splash.high_speed")), SoundSource.HOSTILE, 3.0F, -0.8F, false);
                           }
                        }

                        Vec3 _center7 = new Vec3(x, y, z);

                        for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center7, _center7)).inflate(5.0D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center7))).toList()) {
                           if (entityiterator != sourceentity && !entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural")))) {
                              DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_ples_damage"))));
                              int var10003;
                              if (sourceentity instanceof PlesiothEntity) {
                                 PlesiothEntity _datEntI = (PlesiothEntity)sourceentity;
                                 var10003 = _datEntI.getEntityData().get(PlesiothEntity.DATA_plesistrength);
                              } else {
                                 var10003 = 0;
                              }

                              entityiterator.hurt(var10001, (float)((100 + var10003) * M3hBoot.power(sourceentity)));
                              if (entityiterator.getX() > 0.0D) {
                                 entityiterator.setDeltaMovement(new Vec3(-3.0D, 0.0D, 0.0D));
                              } else {
                                 entityiterator.setDeltaMovement(new Vec3(3.0D, 0.0D, 0.0D));
                              }
                           }
                        }

                        if (sourceentity instanceof PlesiothEntity) {
                           PlesiothEntity _datEntSetL = (PlesiothEntity)sourceentity;
                           _datEntSetL.getEntityData().set(PlesiothEntity.DATA_plesiroarparticles, true);
                        }

                        M3hBoot.queueServerWork(10, () -> {
                           if (sourceentity instanceof PlesiothEntity _datEntSetL) {
                              _datEntSetL.getEntityData().set(PlesiothEntity.DATA_plesiroarparticles, false);
                           }

                        });
                     }

                  });
               }

               if (sourceentity instanceof PlesiothEntity) {
                  PlesiothEntity _datEntSetL = (PlesiothEntity)sourceentity;
                  _datEntSetL.getEntityData().set(PlesiothEntity.DATA_plesattacks, false);
               }

               sourceentity.getPersistentData().putDouble("PlesiothWATimer", Math.max(1.0D, Math.min(sourceentity.getPersistentData().getDouble("PlesiothWATimer"), 500.0D)));
            }
         }

      }
   }
}
