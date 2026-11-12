package com.groid.cinematics.added.m3h.procedures;

import java.util.Comparator;
import javax.annotation.Nullable;
import com.groid.cinematics.added.m3h.M3hBoot;
import com.groid.cinematics.added.m3h.entity.RhenokaikaEntity;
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
public class RhenokaikaAttacksProcedure {
   @SubscribeEvent
   public static void onEntityAttacked(LivingAttackEvent event) {
      if (event != null && event.getEntity() != null) {
         execute(event, event.getEntity().level(), event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ(), event.getSource().getEntity());
      }

   }

   public static void execute(LevelAccessor world, double x, double y, double z, Entity sourceentity) {
      execute((Event)null, world, x, y, z, sourceentity);
   }

   private static void execute(@Nullable Event event, LevelAccessor world, double x, double y, double z, Entity sourceentity) {
      if (sourceentity != null) {
         if (!world.isClientSide() && sourceentity instanceof RhenokaikaEntity) {
            boolean var10000;
            label82: {
               if (sourceentity instanceof RhenokaikaEntity) {
                  RhenokaikaEntity _datEntL2 = (RhenokaikaEntity)sourceentity;
                  if (_datEntL2.getEntityData().get(RhenokaikaEntity.DATA_rhenoattack)) {
                     var10000 = true;
                     break label82;
                  }
               }

               var10000 = false;
            }

            if (var10000) {
               if (Math.random() < 0.3D) {
                  sourceentity.getPersistentData().putDouble("RhenoLeapTimerATK", 0.0D);
               } else if (Math.random() < 0.5D) {
                  if (sourceentity instanceof RhenokaikaEntity) {
                     ((RhenokaikaEntity)sourceentity).setAnimation("rhenokaikaattack1");
                  }

                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)sourceentity;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, Math.round(90 / M3hBoot.SPEED), 10, false, false));
                     }
                  }

                  M3hBoot.queueServerWork(60, () -> {
                     if (sourceentity.isAlive()) {
                        if (sourceentity instanceof LivingEntity) {
                           LivingEntity _livEnt7 = (LivingEntity)sourceentity;
                           if (_livEnt7.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                              return;
                           }
                        }

                        if (world instanceof Level) {
                           Level _level = (Level)world;
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 3.0F, 1.0F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 3.0F, 1.0F, false);
                           }
                        }

                        if (world instanceof Level) {
                           Level _level = (Level)world;
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 3.0F, -1.0F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 3.0F, -1.0F, false);
                           }
                        }

                        Vec3 _center0 = new Vec3(x, y, z);

                        for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center0, _center0)).inflate(4.5D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center0))).toList()) {
                           if (entityiterator != sourceentity && !entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural")))) {
                              DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_rhenokaika_damage"))));
                              int var10003;
                              if (sourceentity instanceof RhenokaikaEntity) {
                                 RhenokaikaEntity _datEntI = (RhenokaikaEntity)sourceentity;
                                 var10003 = _datEntI.getEntityData().get(RhenokaikaEntity.DATA_rhenostrength);
                              } else {
                                 var10003 = 0;
                              }

                              entityiterator.hurt(var10001, (float)((22 + var10003) * M3hBoot.power(sourceentity)));
                              if (entityiterator.getX() > 0.0D) {
                                 entityiterator.setDeltaMovement(new Vec3(-1.2D, 0.5D, 0.0D));
                              } else {
                                 entityiterator.setDeltaMovement(new Vec3(1.2D, 0.5D, 0.0D));
                              }
                           }
                        }
                     }

                  });
               } else if (Math.random() < 0.5D) {
                  if (sourceentity instanceof RhenokaikaEntity) {
                     ((RhenokaikaEntity)sourceentity).setAnimation("rhenokaikaattack2");
                  }

                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)sourceentity;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, Math.round(80 / M3hBoot.SPEED), 10, false, false));
                     }
                  }

                  M3hBoot.queueServerWork(50, () -> {
                     if (sourceentity.isAlive()) {
                        if (sourceentity instanceof LivingEntity) {
                           LivingEntity _livEnt23 = (LivingEntity)sourceentity;
                           if (_livEnt23.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                              return;
                           }
                        }

                        if (world instanceof Level) {
                           Level _level = (Level)world;
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 3.0F, 1.0F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 3.0F, 1.0F, false);
                           }
                        }

                        if (world instanceof Level) {
                           Level _level = (Level)world;
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 3.0F, -1.0F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 3.0F, -1.0F, false);
                           }
                        }

                        Vec3 _center1 = new Vec3(x, y, z);

                        for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center1, _center1)).inflate(2.5D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center1))).toList()) {
                           if (entityiterator != sourceentity && !entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural")))) {
                              DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_rhenokaika_damage"))));
                              int var10003;
                              if (sourceentity instanceof RhenokaikaEntity) {
                                 RhenokaikaEntity _datEntI = (RhenokaikaEntity)sourceentity;
                                 var10003 = _datEntI.getEntityData().get(RhenokaikaEntity.DATA_rhenostrength);
                              } else {
                                 var10003 = 0;
                              }

                              entityiterator.hurt(var10001, (float)((24 + var10003) * M3hBoot.power(sourceentity)));
                              entityiterator.setDeltaMovement(new Vec3(0.0D, 1.0D, 0.0D));
                           }
                        }

                        if (sourceentity instanceof RhenokaikaEntity) {
                           RhenokaikaEntity _datEntSetL = (RhenokaikaEntity)sourceentity;
                           _datEntSetL.getEntityData().set(RhenokaikaEntity.DATA_rhenoroarpartices, true);
                        }

                        M3hBoot.queueServerWork(5, () -> {
                           if (sourceentity instanceof RhenokaikaEntity _datEntSetL) {
                              _datEntSetL.getEntityData().set(RhenokaikaEntity.DATA_rhenoroarpartices, false);
                           }

                        });
                     }

                  });
               } else if (Math.random() < 0.5D) {
                  if (sourceentity instanceof RhenokaikaEntity) {
                     ((RhenokaikaEntity)sourceentity).setAnimation("rhenokaikaattack3");
                  }

                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)sourceentity;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, Math.round(90 / M3hBoot.SPEED), 10, false, false));
                     }
                  }

                  M3hBoot.queueServerWork(50, () -> {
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
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 3.0F, -0.5F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 3.0F, -0.5F, false);
                           }
                        }

                        if (world instanceof Level) {
                           Level _level = (Level)world;
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.warden.sonic_boom")), SoundSource.NEUTRAL, 3.0F, 1.2F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.warden.sonic_boom")), SoundSource.NEUTRAL, 3.0F, 1.2F, false);
                           }
                        }

                        Vec3 _center2 = new Vec3(x, y, z);

                        for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center2, _center2)).inflate(3.0D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center2))).toList()) {
                           if (entityiterator != sourceentity && !entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural")))) {
                              DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_rhenokaika_damage"))));
                              int var10003;
                              if (sourceentity instanceof RhenokaikaEntity) {
                                 RhenokaikaEntity _datEntI = (RhenokaikaEntity)sourceentity;
                                 var10003 = _datEntI.getEntityData().get(RhenokaikaEntity.DATA_rhenostrength);
                              } else {
                                 var10003 = 0;
                              }

                              entityiterator.hurt(var10001, (float)((25 + var10003) * M3hBoot.power(sourceentity)));
                              if (entityiterator.getX() > 0.0D) {
                                 entityiterator.setDeltaMovement(new Vec3(-1.2D, 1.2D, 0.0D));
                              } else {
                                 entityiterator.setDeltaMovement(new Vec3(1.2D, 1.2D, 0.0D));
                              }
                           }
                        }

                        if (sourceentity instanceof RhenokaikaEntity) {
                           RhenokaikaEntity _datEntSetL = (RhenokaikaEntity)sourceentity;
                           _datEntSetL.getEntityData().set(RhenokaikaEntity.DATA_rhenoroarpartices, true);
                        }

                        M3hBoot.queueServerWork(7, () -> {
                           if (sourceentity instanceof RhenokaikaEntity _datEntSetL) {
                              _datEntSetL.getEntityData().set(RhenokaikaEntity.DATA_rhenoroarpartices, false);
                           }

                        });
                     }

                  });
               } else if (Math.random() < 1.0D) {
                  if (sourceentity instanceof RhenokaikaEntity) {
                     ((RhenokaikaEntity)sourceentity).setAnimation("rhenokaikaattack4");
                  }

                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)sourceentity;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, Math.round(27 / M3hBoot.SPEED), 10, false, false));
                     }
                  }

                  M3hBoot.queueServerWork(30, () -> {
                     if (sourceentity.isAlive()) {
                        if (sourceentity instanceof LivingEntity) {
                           LivingEntity _livEnt59 = (LivingEntity)sourceentity;
                           if (_livEnt59.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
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
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_chargequad")), SoundSource.HOSTILE, 3.0F, 1.0F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_chargequad")), SoundSource.HOSTILE, 3.0F, 1.0F, false);
                           }
                        }

                        if (sourceentity instanceof LivingEntity) {
                           LivingEntity _entity = (LivingEntity)sourceentity;
                           if (!_entity.level().isClientSide()) {
                              _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 55, 10, false, false));
                           }
                        }

                        Vec3 _center3 = new Vec3(x, y, z);

                        for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center3, _center3)).inflate(3.0D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center3))).toList()) {
                           if (entityiterator != sourceentity && !entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural")))) {
                              DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_rhenokaika_damage"))));
                              int var10003;
                              if (sourceentity instanceof RhenokaikaEntity) {
                                 RhenokaikaEntity _datEntI = (RhenokaikaEntity)sourceentity;
                                 var10003 = _datEntI.getEntityData().get(RhenokaikaEntity.DATA_rhenostrength);
                              } else {
                                 var10003 = 0;
                              }

                              entityiterator.hurt(var10001, (float)((25 + var10003) * M3hBoot.power(sourceentity)));
                           }
                        }

                        if (sourceentity instanceof RhenokaikaEntity) {
                           RhenokaikaEntity _datEntSetL = (RhenokaikaEntity)sourceentity;
                           _datEntSetL.getEntityData().set(RhenokaikaEntity.DATA_rhenoroarpartices, true);
                        }

                        M3hBoot.queueServerWork(70, () -> {
                           if (sourceentity instanceof RhenokaikaEntity _datEntSetL) {
                              _datEntSetL.getEntityData().set(RhenokaikaEntity.DATA_rhenoroarpartices, false);
                           }

                        });
                        M3hBoot.queueServerWork(10, () -> {
                           if (sourceentity.isAlive()) {
                              if (sourceentity instanceof LivingEntity) {
                                 LivingEntity _livEnt73 = (LivingEntity)sourceentity;
                                 if (_livEnt73.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                                    return;
                                 }
                              }

                              Vec3 _center4 = new Vec3(x, y, z);

                              for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center4, _center4)).inflate(3.0D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center4))).toList()) {
                                 if (entityiterator != sourceentity && !entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural")))) {
                                    DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_rhenokaika_damage"))));
                                    int var10003;
                                    if (sourceentity instanceof RhenokaikaEntity) {
                                       RhenokaikaEntity _datEntI = (RhenokaikaEntity)sourceentity;
                                       var10003 = _datEntI.getEntityData().get(RhenokaikaEntity.DATA_rhenostrength);
                                    } else {
                                       var10003 = 0;
                                    }

                                    entityiterator.hurt(var10001, (float)((25 + var10003) * M3hBoot.power(sourceentity)));
                                 }
                              }

                              M3hBoot.queueServerWork(10, () -> {
                                 if (sourceentity.isAlive()) {
                                    if (sourceentity instanceof LivingEntity) {
                                       LivingEntity _livEnt81 = (LivingEntity)sourceentity;
                                       if (_livEnt81.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                                          return;
                                       }
                                    }

                                    Vec3 _center5 = new Vec3(x, y, z);

                                    for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center5, _center5)).inflate(3.0D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center5))).toList()) {
                                       if (entityiterator != sourceentity && !entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural")))) {
                                          DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_rhenokaika_damage"))));
                                          int var10003;
                                          if (sourceentity instanceof RhenokaikaEntity) {
                                             RhenokaikaEntity _datEntI = (RhenokaikaEntity)sourceentity;
                                             var10003 = _datEntI.getEntityData().get(RhenokaikaEntity.DATA_rhenostrength);
                                          } else {
                                             var10003 = 0;
                                          }

                                          entityiterator.hurt(var10001, (float)((25 + var10003) * M3hBoot.power(sourceentity)));
                                       }
                                    }

                                    M3hBoot.queueServerWork(10, () -> {
                                       if (sourceentity.isAlive()) {
                                          if (sourceentity instanceof LivingEntity) {
                                             LivingEntity _livEnt89 = (LivingEntity)sourceentity;
                                             if (_livEnt89.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                                                return;
                                             }
                                          }

                                          Vec3 _center6 = new Vec3(x, y, z);

                                          for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center6, _center6)).inflate(3.0D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center6))).toList()) {
                                             if (entityiterator != sourceentity && !entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural")))) {
                                                DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_rhenokaika_damage"))));
                                                int var10003;
                                                if (sourceentity instanceof RhenokaikaEntity) {
                                                   RhenokaikaEntity _datEntI = (RhenokaikaEntity)sourceentity;
                                                   var10003 = _datEntI.getEntityData().get(RhenokaikaEntity.DATA_rhenostrength);
                                                } else {
                                                   var10003 = 0;
                                                }

                                                entityiterator.hurt(var10001, (float)((25 + var10003) * M3hBoot.power(sourceentity)));
                                             }
                                          }

                                          M3hBoot.queueServerWork(10, () -> {
                                             if (sourceentity.isAlive()) {
                                                if (sourceentity instanceof LivingEntity) {
                                                   LivingEntity _livEnt97 = (LivingEntity)sourceentity;
                                                   if (_livEnt97.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                                                      return;
                                                   }
                                                }

                                                Vec3 _center7 = new Vec3(x, y, z);

                                                for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center7, _center7)).inflate(3.0D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center7))).toList()) {
                                                   if (entityiterator != sourceentity && !entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural")))) {
                                                      DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_rhenokaika_damage"))));
                                                      int var10003;
                                                      if (sourceentity instanceof RhenokaikaEntity) {
                                                         RhenokaikaEntity _datEntI = (RhenokaikaEntity)sourceentity;
                                                         var10003 = _datEntI.getEntityData().get(RhenokaikaEntity.DATA_rhenostrength);
                                                      } else {
                                                         var10003 = 0;
                                                      }

                                                      entityiterator.hurt(var10001, (float)((25 + var10003) * M3hBoot.power(sourceentity)));
                                                   }
                                                }

                                                M3hBoot.queueServerWork(10, () -> {
                                                   if (sourceentity.isAlive()) {
                                                      if (sourceentity instanceof LivingEntity) {
                                                         LivingEntity _livEnt105 = (LivingEntity)sourceentity;
                                                         if (_livEnt105.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                                                            return;
                                                         }
                                                      }

                                                      Vec3 _center8 = new Vec3(x, y, z);

                                                      for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center8, _center8)).inflate(3.0D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center8))).toList()) {
                                                         if (entityiterator != sourceentity && !entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural")))) {
                                                            DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_rhenokaika_damage"))));
                                                            int var10003;
                                                            if (sourceentity instanceof RhenokaikaEntity) {
                                                               RhenokaikaEntity _datEntI = (RhenokaikaEntity)sourceentity;
                                                               var10003 = _datEntI.getEntityData().get(RhenokaikaEntity.DATA_rhenostrength);
                                                            } else {
                                                               var10003 = 0;
                                                            }

                                                            entityiterator.hurt(var10001, (float)((25 + var10003) * M3hBoot.power(sourceentity)));
                                                         }
                                                      }

                                                      M3hBoot.queueServerWork(10, () -> {
                                                         if (sourceentity.isAlive()) {
                                                            if (sourceentity instanceof LivingEntity) {
                                                               LivingEntity _livEnt113 = (LivingEntity)sourceentity;
                                                               if (_livEnt113.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                                                                  return;
                                                               }
                                                            }

                                                            Vec3 _center9 = new Vec3(x, y, z);

                                                            for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center9, _center9)).inflate(3.0D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center9))).toList()) {
                                                               if (entityiterator != sourceentity && !entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural")))) {
                                                                  DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_rhenokaika_damage"))));
                                                                  int var10003;
                                                                  if (sourceentity instanceof RhenokaikaEntity) {
                                                                     RhenokaikaEntity _datEntI = (RhenokaikaEntity)sourceentity;
                                                                     var10003 = _datEntI.getEntityData().get(RhenokaikaEntity.DATA_rhenostrength);
                                                                  } else {
                                                                     var10003 = 0;
                                                                  }

                                                                  entityiterator.hurt(var10001, (float)((25 + var10003) * M3hBoot.power(sourceentity)));
                                                               }
                                                            }

                                                            M3hBoot.queueServerWork(10, () -> {
                                                               if (sourceentity.isAlive()) {
                                                                  if (sourceentity instanceof LivingEntity) {
                                                                     LivingEntity _livEnt121 = (LivingEntity)sourceentity;
                                                                     if (_livEnt121.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                                                                        return;
                                                                     }
                                                                  }

                                                                  Vec3 _center10 = new Vec3(x, y, z);

                                                                  for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center10, _center10)).inflate(3.0D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center10))).toList()) {
                                                                     if (entityiterator != sourceentity && !entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural")))) {
                                                                        DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_rhenokaika_damage"))));
                                                                        int var10003;
                                                                        if (sourceentity instanceof RhenokaikaEntity) {
                                                                           RhenokaikaEntity _datEntI = (RhenokaikaEntity)sourceentity;
                                                                           var10003 = _datEntI.getEntityData().get(RhenokaikaEntity.DATA_rhenostrength);
                                                                        } else {
                                                                           var10003 = 0;
                                                                        }

                                                                        entityiterator.hurt(var10001, (float)((25 + var10003) * M3hBoot.power(sourceentity)));
                                                                        if (entityiterator.getX() > 0.0D) {
                                                                           entityiterator.setDeltaMovement(new Vec3(-1.2D, 1.2D, 0.0D));
                                                                        } else {
                                                                           entityiterator.setDeltaMovement(new Vec3(1.2D, 1.2D, 0.0D));
                                                                        }
                                                                     }
                                                                  }
                                                               }

                                                            });
                                                         }

                                                      });
                                                   }

                                                });
                                             }

                                          });
                                       }

                                    });
                                 }

                              });
                           }

                        });
                     }

                  });
               }

               if (sourceentity instanceof RhenokaikaEntity) {
                  RhenokaikaEntity _datEntSetL = (RhenokaikaEntity)sourceentity;
                  _datEntSetL.getEntityData().set(RhenokaikaEntity.DATA_rhenoattack, false);
               }

               sourceentity.getPersistentData().putDouble("RhenoWATimer", Math.max(1.0D, Math.min(sourceentity.getPersistentData().getDouble("RhenoWATimer"), 160.0D)));
            }

            sourceentity.getPersistentData().putDouble("RhenoLeapTimer", 19.0D);
         }

      }
   }
}
