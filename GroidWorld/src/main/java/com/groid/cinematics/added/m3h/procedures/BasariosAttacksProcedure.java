package com.groid.cinematics.added.m3h.procedures;

import java.util.Comparator;
import javax.annotation.Nullable;
import com.groid.cinematics.added.m3h.M3hBoot;
import com.groid.cinematics.added.m3h.entity.BasariosEntity;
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
public class BasariosAttacksProcedure {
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
         if (!world.isClientSide() && sourceentity instanceof BasariosEntity) {
            boolean var10000;
            label108: {
               if (sourceentity instanceof BasariosEntity) {
                  BasariosEntity _datEntL2 = (BasariosEntity)sourceentity;
                  if (_datEntL2.getEntityData().get(BasariosEntity.DATA_basariosattack)) {
                     var10000 = true;
                     break label108;
                  }
               }

               var10000 = false;
            }

            if (var10000) {
               if (Math.random() < 0.5D) {
                  sourceentity.getPersistentData().putDouble("BasariosLeapTimerATK", 0.0D);
               } else if (Math.random() < 0.4D) {
                  if (sourceentity instanceof BasariosEntity) {
                     ((BasariosEntity)sourceentity).setAnimation("basariosattack1");
                  }

                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)sourceentity;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, Math.round(110 / M3hBoot.SPEED), 10, false, false));
                     }
                  }

                  M3hBoot.queueServerWork(30, () -> {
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

                        for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center0, _center0)).inflate(3.0D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center0))).toList()) {
                           if (!entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural"))) && entityiterator != sourceentity) {
                              DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_basar_damage"))));
                              int var10003;
                              if (sourceentity instanceof BasariosEntity) {
                                 BasariosEntity _datEntI = (BasariosEntity)sourceentity;
                                 var10003 = _datEntI.getEntityData().get(BasariosEntity.DATA_basariosstrength);
                              } else {
                                 var10003 = 0;
                              }

                              entityiterator.hurt(var10001, (float)((32 + var10003) * M3hBoot.power(sourceentity)));
                              entityiterator.setDeltaMovement(new Vec3(0.0D, 0.5D, 0.0D));
                           }
                        }

                        if (sourceentity instanceof BasariosEntity) {
                           BasariosEntity _datEntSetL = (BasariosEntity)sourceentity;
                           _datEntSetL.getEntityData().set(BasariosEntity.DATA_basaroarparticles, true);
                        }

                        M3hBoot.queueServerWork(7, () -> {
                           if (sourceentity instanceof BasariosEntity _datEntSetL) {
                              _datEntSetL.getEntityData().set(BasariosEntity.DATA_basaroarparticles, false);
                           }

                        });
                        M3hBoot.queueServerWork(50, () -> {
                           if (sourceentity.isAlive()) {
                              if (sourceentity instanceof LivingEntity) {
                                 LivingEntity _livEnt21 = (LivingEntity)sourceentity;
                                 if (_livEnt21.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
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

                              for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center1, _center1)).inflate(3.5D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center1))).toList()) {
                                 if (!entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural"))) && entityiterator != sourceentity) {
                                    DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_basar_damage"))));
                                    int var10003;
                                    if (sourceentity instanceof BasariosEntity) {
                                       BasariosEntity _datEntI = (BasariosEntity)sourceentity;
                                       var10003 = _datEntI.getEntityData().get(BasariosEntity.DATA_basariosstrength);
                                    } else {
                                       var10003 = 0;
                                    }

                                    entityiterator.hurt(var10001, (float)((35 + var10003) * M3hBoot.power(sourceentity)));
                                    if (entityiterator.getX() > 0.0D) {
                                       entityiterator.setDeltaMovement(new Vec3(-1.5D, 0.75D, 0.0D));
                                    } else {
                                       entityiterator.setDeltaMovement(new Vec3(1.5D, 0.75D, 0.0D));
                                    }
                                 }
                              }

                              if (sourceentity instanceof BasariosEntity) {
                                 BasariosEntity _datEntSetL = (BasariosEntity)sourceentity;
                                 _datEntSetL.getEntityData().set(BasariosEntity.DATA_basaroarparticles, true);
                              }

                              M3hBoot.queueServerWork(7, () -> {
                                 if (sourceentity instanceof BasariosEntity _datEntSetL) {
                                    _datEntSetL.getEntityData().set(BasariosEntity.DATA_basaroarparticles, false);
                                 }

                              });
                           }

                        });
                     }

                  });
               } else if (Math.random() < 0.4D) {
                  if (sourceentity instanceof BasariosEntity) {
                     ((BasariosEntity)sourceentity).setAnimation("basariosattack2");
                  }

                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)sourceentity;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, Math.round(120 / M3hBoot.SPEED), 10, false, false));
                     }
                  }

                  M3hBoot.queueServerWork(50, () -> {
                     if (sourceentity.isAlive()) {
                        if (sourceentity instanceof LivingEntity) {
                           LivingEntity _livEnt41 = (LivingEntity)sourceentity;
                           if (_livEnt41.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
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

                        Vec3 _center2 = new Vec3(x, y, z);

                        for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center2, _center2)).inflate(3.5D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center2))).toList()) {
                           if (!entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural"))) && entityiterator != sourceentity) {
                              DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_basar_damage"))));
                              int var10003;
                              if (sourceentity instanceof BasariosEntity) {
                                 BasariosEntity _datEntI = (BasariosEntity)sourceentity;
                                 var10003 = _datEntI.getEntityData().get(BasariosEntity.DATA_basariosstrength);
                              } else {
                                 var10003 = 0;
                              }

                              entityiterator.hurt(var10001, (float)((42 + var10003) * M3hBoot.power(sourceentity)));
                              if (entityiterator.getX() > 0.0D) {
                                 entityiterator.setDeltaMovement(new Vec3(-2.0D, 1.0D, 0.0D));
                              } else {
                                 entityiterator.setDeltaMovement(new Vec3(2.0D, 1.0D, 0.0D));
                              }
                           }
                        }

                        if (sourceentity instanceof BasariosEntity) {
                           BasariosEntity _datEntSetL = (BasariosEntity)sourceentity;
                           _datEntSetL.getEntityData().set(BasariosEntity.DATA_basaroarparticles, true);
                        }

                        M3hBoot.queueServerWork(20, () -> {
                           if (sourceentity instanceof BasariosEntity _datEntSetL) {
                              _datEntSetL.getEntityData().set(BasariosEntity.DATA_basaroarparticles, false);
                           }

                        });
                     }

                  });
               } else if (Math.random() < 0.4D) {
                  if (sourceentity instanceof BasariosEntity) {
                     ((BasariosEntity)sourceentity).setAnimation("basariosattack3");
                  }

                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)sourceentity;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, Math.round(20 / M3hBoot.SPEED), 10, false, false));
                     }
                  }

                  M3hBoot.queueServerWork(20, () -> {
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
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.warden.sonic_boom")), SoundSource.HOSTILE, 3.0F, 1.0F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.warden.sonic_boom")), SoundSource.HOSTILE, 3.0F, 1.0F, false);
                           }
                        }

                        if (world instanceof Level) {
                           Level _level = (Level)world;
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_chargebiped")), SoundSource.HOSTILE, 3.0F, 1.0F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_chargebiped")), SoundSource.HOSTILE, 3.0F, 1.0F, false);
                           }
                        }

                        if (sourceentity instanceof LivingEntity) {
                           LivingEntity _entity = (LivingEntity)sourceentity;
                           if (!_entity.level().isClientSide()) {
                              _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 70, 1, false, false));
                           }
                        }

                        Vec3 _center3 = new Vec3(x, y, z);

                        for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center3, _center3)).inflate(3.5D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center3))).toList()) {
                           if (!entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural"))) && entityiterator != sourceentity) {
                              DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_basar_damage"))));
                              int var10003;
                              if (sourceentity instanceof BasariosEntity) {
                                 BasariosEntity _datEntI = (BasariosEntity)sourceentity;
                                 var10003 = _datEntI.getEntityData().get(BasariosEntity.DATA_basariosstrength);
                              } else {
                                 var10003 = 0;
                              }

                              entityiterator.hurt(var10001, (float)((25 + var10003) * M3hBoot.power(sourceentity)));
                           }
                        }

                        if (sourceentity instanceof BasariosEntity) {
                           BasariosEntity _datEntSetL = (BasariosEntity)sourceentity;
                           _datEntSetL.getEntityData().set(BasariosEntity.DATA_basaroarparticles, true);
                        }

                        M3hBoot.queueServerWork(90, () -> {
                           if (sourceentity instanceof BasariosEntity _datEntSetL) {
                              _datEntSetL.getEntityData().set(BasariosEntity.DATA_basaroarparticles, false);
                           }

                        });
                        M3hBoot.queueServerWork(20, () -> {
                           if (sourceentity.isAlive()) {
                              if (sourceentity instanceof LivingEntity) {
                                 LivingEntity _livEnt74 = (LivingEntity)sourceentity;
                                 if (_livEnt74.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                                    return;
                                 }
                              }

                              Vec3 _center4 = new Vec3(x, y, z);

                              for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center4, _center4)).inflate(3.5D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center4))).toList()) {
                                 if (!entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural"))) && entityiterator != sourceentity) {
                                    DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_basar_damage"))));
                                    int var10003;
                                    if (sourceentity instanceof BasariosEntity) {
                                       BasariosEntity _datEntI = (BasariosEntity)sourceentity;
                                       var10003 = _datEntI.getEntityData().get(BasariosEntity.DATA_basariosstrength);
                                    } else {
                                       var10003 = 0;
                                    }

                                    entityiterator.hurt(var10001, (float)((25 + var10003) * M3hBoot.power(sourceentity)));
                                 }
                              }

                              M3hBoot.queueServerWork(20, () -> {
                                 if (sourceentity.isAlive()) {
                                    if (sourceentity instanceof LivingEntity) {
                                       LivingEntity _livEnt82 = (LivingEntity)sourceentity;
                                       if (_livEnt82.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                                          return;
                                       }
                                    }

                                    Vec3 _center5 = new Vec3(x, y, z);

                                    for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center5, _center5)).inflate(3.5D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center5))).toList()) {
                                       if (!entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural"))) && entityiterator != sourceentity) {
                                          DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_basar_damage"))));
                                          int var10003;
                                          if (sourceentity instanceof BasariosEntity) {
                                             BasariosEntity _datEntI = (BasariosEntity)sourceentity;
                                             var10003 = _datEntI.getEntityData().get(BasariosEntity.DATA_basariosstrength);
                                          } else {
                                             var10003 = 0;
                                          }

                                          entityiterator.hurt(var10001, (float)((25 + var10003) * M3hBoot.power(sourceentity)));
                                       }
                                    }

                                    M3hBoot.queueServerWork(20, () -> {
                                       if (sourceentity.isAlive()) {
                                          if (sourceentity instanceof LivingEntity) {
                                             LivingEntity _livEnt90 = (LivingEntity)sourceentity;
                                             if (_livEnt90.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                                                return;
                                             }
                                          }

                                          Vec3 _center6 = new Vec3(x, y, z);

                                          for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center6, _center6)).inflate(3.5D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center6))).toList()) {
                                             if (!entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural"))) && entityiterator != sourceentity) {
                                                DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_basar_damage"))));
                                                int var10003;
                                                if (sourceentity instanceof BasariosEntity) {
                                                   BasariosEntity _datEntI = (BasariosEntity)sourceentity;
                                                   var10003 = _datEntI.getEntityData().get(BasariosEntity.DATA_basariosstrength);
                                                } else {
                                                   var10003 = 0;
                                                }

                                                entityiterator.hurt(var10001, (float)((25 + var10003) * M3hBoot.power(sourceentity)));
                                             }
                                          }

                                          M3hBoot.queueServerWork(10, () -> {
                                             if (sourceentity.isAlive()) {
                                                if (sourceentity instanceof LivingEntity) {
                                                   LivingEntity _livEnt98 = (LivingEntity)sourceentity;
                                                   if (_livEnt98.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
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

                                                if (sourceentity instanceof LivingEntity) {
                                                   LivingEntity _entity = (LivingEntity)sourceentity;
                                                   if (!_entity.level().isClientSide()) {
                                                      _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, Math.round(30 / M3hBoot.SPEED), 10, false, false));
                                                   }
                                                }

                                                Vec3 _center7 = new Vec3(x, y, z);

                                                for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center7, _center7)).inflate(3.5D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center7))).toList()) {
                                                   if (!entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural"))) && entityiterator != sourceentity) {
                                                      DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_basar_damage"))));
                                                      int var10003;
                                                      if (sourceentity instanceof BasariosEntity) {
                                                         BasariosEntity _datEntI = (BasariosEntity)sourceentity;
                                                         var10003 = _datEntI.getEntityData().get(BasariosEntity.DATA_basariosstrength);
                                                      } else {
                                                         var10003 = 0;
                                                      }

                                                      entityiterator.hurt(var10001, (float)((30 + var10003) * M3hBoot.power(sourceentity)));
                                                      if (entityiterator.getX() > 0.0D) {
                                                         entityiterator.setDeltaMovement(new Vec3(-2.0D, 0.5D, 0.0D));
                                                      } else {
                                                         entityiterator.setDeltaMovement(new Vec3(2.0D, 0.5D, 0.0D));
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
               } else if (Math.random() < 0.5D) {
                  if (sourceentity instanceof BasariosEntity) {
                     ((BasariosEntity)sourceentity).setAnimation("basariosattack4");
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
                           LivingEntity _livEnt118 = (LivingEntity)sourceentity;
                           if (_livEnt118.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                              return;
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

                        if (world instanceof Level) {
                           Level _level = (Level)world;
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 3.0F, 1.0F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 3.0F, 1.0F, false);
                           }
                        }

                        Vec3 _center8 = new Vec3(x, y, z);

                        for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center8, _center8)).inflate(4.5D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center8))).toList()) {
                           if (!entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural"))) && entityiterator != sourceentity) {
                              DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_basar_damage"))));
                              int var10003;
                              if (sourceentity instanceof BasariosEntity) {
                                 BasariosEntity _datEntI = (BasariosEntity)sourceentity;
                                 var10003 = _datEntI.getEntityData().get(BasariosEntity.DATA_basariosstrength);
                              } else {
                                 var10003 = 0;
                              }

                              entityiterator.hurt(var10001, (float)((35 + var10003) * M3hBoot.power(sourceentity)));
                              if (entityiterator.getX() > 0.0D) {
                                 entityiterator.setDeltaMovement(new Vec3(-2.0D, 0.4D, 0.0D));
                              } else {
                                 entityiterator.setDeltaMovement(new Vec3(2.0D, 0.4D, 0.0D));
                              }
                           }
                        }
                     }

                  });
               } else if (Math.random() < 0.5D) {
                  if (sourceentity instanceof BasariosEntity) {
                     ((BasariosEntity)sourceentity).setAnimation("basariosattack5");
                  }

                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)sourceentity;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, Math.round(40 / M3hBoot.SPEED), 10, false, false));
                     }
                  }

                  M3hBoot.queueServerWork(40, () -> {
                     if (sourceentity.isAlive()) {
                        if (sourceentity instanceof LivingEntity) {
                           LivingEntity _livEnt134 = (LivingEntity)sourceentity;
                           if (_livEnt134.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                              return;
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

                        if (world instanceof Level) {
                           Level _level = (Level)world;
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 3.0F, 1.0F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 3.0F, 1.0F, false);
                           }
                        }

                        if (sourceentity instanceof LivingEntity) {
                           LivingEntity _entity = (LivingEntity)sourceentity;
                           if (!_entity.level().isClientSide()) {
                              _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 2, false, false));
                           }
                        }

                        Vec3 _center9 = new Vec3(x, y, z);

                        for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center9, _center9)).inflate(3.0D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center9))).toList()) {
                           if (!entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural"))) && entityiterator != sourceentity) {
                              DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_basar_damage"))));
                              int var10003;
                              if (sourceentity instanceof BasariosEntity) {
                                 BasariosEntity _datEntI = (BasariosEntity)sourceentity;
                                 var10003 = _datEntI.getEntityData().get(BasariosEntity.DATA_basariosstrength);
                              } else {
                                 var10003 = 0;
                              }

                              entityiterator.hurt(var10001, (float)((25 + var10003) * M3hBoot.power(sourceentity)));
                              entityiterator.setDeltaMovement(new Vec3(0.0D, 1.0D, 0.0D));
                           }
                        }

                        if (sourceentity instanceof BasariosEntity) {
                           BasariosEntity _datEntSetL = (BasariosEntity)sourceentity;
                           _datEntSetL.getEntityData().set(BasariosEntity.DATA_basaroarparticles, true);
                        }

                        M3hBoot.queueServerWork(7, () -> {
                           if (sourceentity instanceof BasariosEntity _datEntSetL) {
                              _datEntSetL.getEntityData().set(BasariosEntity.DATA_basaroarparticles, false);
                           }

                        });
                        M3hBoot.queueServerWork(20, () -> {
                           if (sourceentity.isAlive()) {
                              if (sourceentity instanceof LivingEntity) {
                                 LivingEntity _livEnt149 = (LivingEntity)sourceentity;
                                 if (_livEnt149.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                                    return;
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

                              if (world instanceof Level) {
                                 Level _level = (Level)world;
                                 if (!_level.isClientSide()) {
                                    _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 3.0F, 1.0F);
                                 } else {
                                    _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 3.0F, 1.0F, false);
                                 }
                              }

                              Vec3 _center10 = new Vec3(x, y, z);

                              for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center10, _center10)).inflate(3.0D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center10))).toList()) {
                                 if (!entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural"))) && entityiterator != sourceentity) {
                                    DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_basar_damage"))));
                                    int var10003;
                                    if (sourceentity instanceof BasariosEntity) {
                                       BasariosEntity _datEntI = (BasariosEntity)sourceentity;
                                       var10003 = _datEntI.getEntityData().get(BasariosEntity.DATA_basariosstrength);
                                    } else {
                                       var10003 = 0;
                                    }

                                    entityiterator.hurt(var10001, (float)((25 + var10003) * M3hBoot.power(sourceentity)));
                                    entityiterator.setDeltaMovement(new Vec3(0.0D, 1.0D, 0.0D));
                                 }
                              }

                              if (sourceentity instanceof BasariosEntity) {
                                 BasariosEntity _datEntSetL = (BasariosEntity)sourceentity;
                                 _datEntSetL.getEntityData().set(BasariosEntity.DATA_basaroarparticles, true);
                              }

                              M3hBoot.queueServerWork(7, () -> {
                                 if (sourceentity instanceof BasariosEntity _datEntSetL) {
                                    _datEntSetL.getEntityData().set(BasariosEntity.DATA_basaroarparticles, false);
                                 }

                              });
                              M3hBoot.queueServerWork(20, () -> {
                                 if (sourceentity.isAlive()) {
                                    if (sourceentity instanceof LivingEntity) {
                                       LivingEntity _livEnt163 = (LivingEntity)sourceentity;
                                       if (_livEnt163.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                                          return;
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

                                    if (world instanceof Level) {
                                       Level _level = (Level)world;
                                       if (!_level.isClientSide()) {
                                          _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 3.0F, 1.0F);
                                       } else {
                                          _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 3.0F, 1.0F, false);
                                       }
                                    }

                                    Vec3 _center11 = new Vec3(x, y, z);

                                    for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center11, _center11)).inflate(3.0D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center11))).toList()) {
                                       if (!entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural"))) && entityiterator != sourceentity) {
                                          DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_basar_damage"))));
                                          int var10003;
                                          if (sourceentity instanceof BasariosEntity) {
                                             BasariosEntity _datEntI = (BasariosEntity)sourceentity;
                                             var10003 = _datEntI.getEntityData().get(BasariosEntity.DATA_basariosstrength);
                                          } else {
                                             var10003 = 0;
                                          }

                                          entityiterator.hurt(var10001, (float)((25 + var10003) * M3hBoot.power(sourceentity)));
                                          entityiterator.setDeltaMovement(new Vec3(0.0D, 1.0D, 0.0D));
                                       }
                                    }

                                    if (sourceentity instanceof BasariosEntity) {
                                       BasariosEntity _datEntSetL = (BasariosEntity)sourceentity;
                                       _datEntSetL.getEntityData().set(BasariosEntity.DATA_basaroarparticles, true);
                                    }

                                    M3hBoot.queueServerWork(7, () -> {
                                       if (sourceentity instanceof BasariosEntity _datEntSetL) {
                                          _datEntSetL.getEntityData().set(BasariosEntity.DATA_basaroarparticles, false);
                                       }

                                    });
                                    M3hBoot.queueServerWork(20, () -> {
                                       if (sourceentity.isAlive()) {
                                          label57: {
                                             if (sourceentity instanceof LivingEntity) {
                                                LivingEntity _livEnt177 = (LivingEntity)sourceentity;
                                                if (_livEnt177.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                                                   break label57;
                                                }
                                             }

                                             if (sourceentity instanceof LivingEntity) {
                                                LivingEntity _entity = (LivingEntity)sourceentity;
                                                if (!_entity.level().isClientSide()) {
                                                   _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, Math.round(20 / M3hBoot.SPEED), 10, false, false));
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

                                             if (world instanceof Level) {
                                                Level _level = (Level)world;
                                                if (!_level.isClientSide()) {
                                                   _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 3.0F, 1.0F);
                                                } else {
                                                   _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 3.0F, 1.0F, false);
                                                }
                                             }

                                             Vec3 _center12 = new Vec3(x, y, z);

                                             for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center12, _center12)).inflate(3.0D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center12))).toList()) {
                                                if (!entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural"))) && entityiterator != sourceentity) {
                                                   DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_basar_damage"))));
                                                   int var10003;
                                                   if (sourceentity instanceof BasariosEntity) {
                                                      BasariosEntity _datEntI = (BasariosEntity)sourceentity;
                                                      var10003 = _datEntI.getEntityData().get(BasariosEntity.DATA_basariosstrength);
                                                   } else {
                                                      var10003 = 0;
                                                   }

                                                   entityiterator.hurt(var10001, (float)((25 + var10003) * M3hBoot.power(sourceentity)));
                                                   entityiterator.setDeltaMovement(new Vec3(0.0D, 1.0D, 0.0D));
                                                }
                                             }
                                          }
                                       }

                                       if (sourceentity instanceof BasariosEntity _datEntSetL) {
                                          _datEntSetL.getEntityData().set(BasariosEntity.DATA_basaroarparticles, true);
                                       }

                                       M3hBoot.queueServerWork(7, () -> {
                                          if (sourceentity instanceof BasariosEntity _datEntSetL) {
                                             _datEntSetL.getEntityData().set(BasariosEntity.DATA_basaroarparticles, false);
                                          }

                                       });
                                    });
                                 }

                              });
                           }

                        });
                     }

                  });
               } else if (Math.random() < 1.0D) {
                  if (sourceentity instanceof BasariosEntity) {
                     ((BasariosEntity)sourceentity).setAnimation("basariosattack6");
                  }

                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)sourceentity;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, Math.round(100 / M3hBoot.SPEED), 10, false, false));
                     }
                  }

                  M3hBoot.queueServerWork(50, () -> {
                     if (sourceentity.isAlive()) {
                        if (sourceentity instanceof LivingEntity) {
                           LivingEntity _livEnt198 = (LivingEntity)sourceentity;
                           if (_livEnt198.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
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
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 3.0F, -0.8F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 3.0F, -0.8F, false);
                           }
                        }

                        if (world instanceof Level) {
                           Level _level = (Level)world;
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 3.0F, -0.8F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 3.0F, -0.8F, false);
                           }
                        }

                        if (world instanceof Level) {
                           Level _level = (Level)world;
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 3.0F, -0.8F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 3.0F, -0.8F, false);
                           }
                        }

                        Vec3 _center13 = new Vec3(x, y, z);

                        for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center13, _center13)).inflate(4.5D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center13))).toList()) {
                           if (!entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural"))) && entityiterator != sourceentity) {
                              DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_basar_damage"))));
                              int var10003;
                              if (sourceentity instanceof BasariosEntity) {
                                 BasariosEntity _datEntI = (BasariosEntity)sourceentity;
                                 var10003 = _datEntI.getEntityData().get(BasariosEntity.DATA_basariosstrength);
                              } else {
                                 var10003 = 0;
                              }

                              entityiterator.hurt(var10001, (float)((42 + var10003) * M3hBoot.power(sourceentity)));
                              if (entityiterator.getX() > 0.0D) {
                                 entityiterator.setDeltaMovement(new Vec3(-3.0D, 1.0D, 0.0D));
                              } else {
                                 entityiterator.setDeltaMovement(new Vec3(3.0D, 1.0D, 0.0D));
                              }
                           }
                        }
                     }

                  });
               }

               if (sourceentity instanceof BasariosEntity) {
                  BasariosEntity _datEntSetL = (BasariosEntity)sourceentity;
                  _datEntSetL.getEntityData().set(BasariosEntity.DATA_basariosattack, false);
               }

               sourceentity.getPersistentData().putDouble("BasariosProjectileTimer", 62.0D);
               sourceentity.getPersistentData().putDouble("BasariosWATimer", Math.max(1.0D, Math.min(sourceentity.getPersistentData().getDouble("BasariosWATimer"), 250.0D)));
            }

            sourceentity.getPersistentData().putDouble("BasariosLeapTimer", 25.0D);
         }

      }
   }
}
