package com.groid.cinematics.added.m3h.procedures;

import java.util.Comparator;
import javax.annotation.Nullable;
import com.groid.cinematics.added.m3h.M3hBoot;
import com.groid.cinematics.added.m3h.entity.NargacugaEntity;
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
public class NargacugaAttacksProcedure {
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
         if (!world.isClientSide() && sourceentity instanceof NargacugaEntity) {
            boolean var10000;
            label95: {
               if (sourceentity instanceof NargacugaEntity) {
                  NargacugaEntity _datEntL2 = (NargacugaEntity)sourceentity;
                  if (_datEntL2.getEntityData().get(NargacugaEntity.DATA_nargaattack)) {
                     var10000 = true;
                     break label95;
                  }
               }

               var10000 = false;
            }

            if (var10000) {
               if (Math.random() < 0.3D) {
                  sourceentity.getPersistentData().putDouble("NargacugaLeapTimerATK", 0.0D);
               } else if (Math.random() < 0.5D) {
                  if (sourceentity instanceof NargacugaEntity) {
                     ((NargacugaEntity)sourceentity).setAnimation("nargaattack1");
                  }

                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)sourceentity;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, Math.round(60 / M3hBoot.SPEED), 10, false, false));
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
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, 1.0F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, 1.0F, false);
                           }
                        }

                        if (world instanceof Level) {
                           Level _level = (Level)world;
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, -0.5F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, -0.5F, false);
                           }
                        }

                        Vec3 _center0 = new Vec3(x, y, z);

                        for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center0, _center0)).inflate(5.0D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center0))).toList()) {
                           if (!entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural"))) && entityiterator != sourceentity) {
                              DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_narga_damage"))));
                              int var10003;
                              if (sourceentity instanceof NargacugaEntity) {
                                 NargacugaEntity _datEntI = (NargacugaEntity)sourceentity;
                                 var10003 = _datEntI.getEntityData().get(NargacugaEntity.DATA_nargastrength);
                              } else {
                                 var10003 = 0;
                              }

                              entityiterator.hurt(var10001, (float)((17 + var10003) * M3hBoot.power(sourceentity)));
                              if (entityiterator instanceof LivingEntity) {
                                 LivingEntity _entity = (LivingEntity)entityiterator;
                                 if (!_entity.level().isClientSide()) {
                                    _entity.addEffect(new MobEffectInstance((MobEffect)M3hMobEffects.BLEEDING.get(), 60, 2, false, true));
                                 }
                              }

                              if (entityiterator.getX() > 0.0D) {
                                 entityiterator.setDeltaMovement(new Vec3(-0.5D, 0.5D, 0.0D));
                              } else {
                                 entityiterator.setDeltaMovement(new Vec3(0.5D, 0.5D, 0.0D));
                              }
                           }
                        }
                     }

                  });
               } else if (Math.random() < 0.5D) {
                  if (sourceentity instanceof NargacugaEntity) {
                     ((NargacugaEntity)sourceentity).setAnimation("nargaattack2");
                  }

                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)sourceentity;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, Math.round(80 / M3hBoot.SPEED), 10, false, false));
                     }
                  }

                  M3hBoot.queueServerWork(42, () -> {
                     if (sourceentity.isAlive()) {
                        if (sourceentity instanceof LivingEntity) {
                           LivingEntity _livEnt24 = (LivingEntity)sourceentity;
                           if (_livEnt24.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                              return;
                           }
                        }

                        if (world instanceof Level) {
                           Level _level = (Level)world;
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, 1.0F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, 1.0F, false);
                           }
                        }

                        if (world instanceof Level) {
                           Level _level = (Level)world;
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, -0.5F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, -0.5F, false);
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

                        for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center1, _center1)).inflate(5.0D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center1))).toList()) {
                           if (!entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural"))) && entityiterator != sourceentity) {
                              DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_narga_damage"))));
                              int var10003;
                              if (sourceentity instanceof NargacugaEntity) {
                                 NargacugaEntity _datEntI = (NargacugaEntity)sourceentity;
                                 var10003 = _datEntI.getEntityData().get(NargacugaEntity.DATA_nargastrength);
                              } else {
                                 var10003 = 0;
                              }

                              entityiterator.hurt(var10001, (float)((30 + var10003) * M3hBoot.power(sourceentity)));
                              if (entityiterator instanceof LivingEntity) {
                                 LivingEntity _entity = (LivingEntity)entityiterator;
                                 if (!_entity.level().isClientSide()) {
                                    _entity.addEffect(new MobEffectInstance((MobEffect)M3hMobEffects.BLEEDING.get(), 60, 2, false, true));
                                 }
                              }

                              if (entityiterator.getX() > 0.0D) {
                                 entityiterator.setDeltaMovement(new Vec3(-1.0D, 0.5D, 0.0D));
                              } else {
                                 entityiterator.setDeltaMovement(new Vec3(1.0D, 0.5D, 0.0D));
                              }
                           }
                        }
                     }

                  });
               } else if (Math.random() < 0.5D) {
                  if (sourceentity instanceof NargacugaEntity) {
                     ((NargacugaEntity)sourceentity).setAnimation("nargaattack3");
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
                           LivingEntity _livEnt42 = (LivingEntity)sourceentity;
                           if (_livEnt42.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                              return;
                           }
                        }

                        if (world instanceof Level) {
                           Level _level = (Level)world;
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 3.0F, -0.6F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 3.0F, -0.6F, false);
                           }
                        }

                        if (world instanceof Level) {
                           Level _level = (Level)world;
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 3.0F, 0.0F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 3.0F, 0.0F, false);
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

                        Vec3 _center2 = new Vec3(x, y, z);

                        for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center2, _center2)).inflate(4.5D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center2))).toList()) {
                           if (!entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural"))) && entityiterator != sourceentity) {
                              DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_narga_damage"))));
                              int var10003;
                              if (sourceentity instanceof NargacugaEntity) {
                                 NargacugaEntity _datEntI = (NargacugaEntity)sourceentity;
                                 var10003 = _datEntI.getEntityData().get(NargacugaEntity.DATA_nargastrength);
                              } else {
                                 var10003 = 0;
                              }

                              entityiterator.hurt(var10001, (float)((24 + var10003) * M3hBoot.power(sourceentity)));
                              if (entityiterator instanceof LivingEntity) {
                                 LivingEntity _entity = (LivingEntity)entityiterator;
                                 if (!_entity.level().isClientSide()) {
                                    _entity.addEffect(new MobEffectInstance((MobEffect)M3hMobEffects.BLEEDING.get(), 60, 3, false, true));
                                 }
                              }

                              entityiterator.setDeltaMovement(new Vec3(0.0D, 1.2D, 0.0D));
                           }
                        }

                        if (sourceentity instanceof NargacugaEntity) {
                           NargacugaEntity _datEntSetL = (NargacugaEntity)sourceentity;
                           _datEntSetL.getEntityData().set(NargacugaEntity.DATA_nargaroarparticles, true);
                        }

                        M3hBoot.queueServerWork(5, () -> {
                           if (sourceentity instanceof NargacugaEntity _datEntSetL) {
                              _datEntSetL.getEntityData().set(NargacugaEntity.DATA_nargaroarparticles, false);
                           }

                        });
                     }

                  });
               } else if (Math.random() < 0.5D) {
                  if (sourceentity instanceof NargacugaEntity) {
                     ((NargacugaEntity)sourceentity).setAnimation("nargaattack4");
                  }

                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)sourceentity;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, Math.round(70 / M3hBoot.SPEED), 10, false, false));
                     }
                  }

                  M3hBoot.queueServerWork(35, () -> {
                     if (sourceentity.isAlive()) {
                        if (sourceentity instanceof LivingEntity) {
                           LivingEntity _livEnt61 = (LivingEntity)sourceentity;
                           if (_livEnt61.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                              return;
                           }
                        }

                        if (world instanceof Level) {
                           Level _level = (Level)world;
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.firework_rocket.shoot")), SoundSource.HOSTILE, 3.0F, -0.6F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.firework_rocket.shoot")), SoundSource.HOSTILE, 3.0F, -0.6F, false);
                           }
                        }

                        if (world instanceof Level) {
                           Level _level = (Level)world;
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 3.0F, -0.6F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 3.0F, -0.6F, false);
                           }
                        }

                        if (world instanceof Level) {
                           Level _level = (Level)world;
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 3.0F, 1.0F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 3.0F, 1.0F, false);
                           }
                        }

                        M3hBoot.queueServerWork(3, () -> {
                           if (world instanceof Level _level) {
                              if (!_level.isClientSide()) {
                                 _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, -0.6F);
                              } else {
                                 _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, -0.6F, false);
                              }
                           }

                           if (world instanceof Level _level) {
                              if (!_level.isClientSide()) {
                                 _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, 1.0F);
                              } else {
                                 _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, 1.0F, false);
                              }
                           }

                           Vec3 _center3 = new Vec3(x, y, z);

                           for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center3, _center3)).inflate(4.5D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center3))).toList()) {
                              if (!entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural"))) && entityiterator != sourceentity) {
                                 DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_narga_damage"))));
                                 int var10003;
                                 if (sourceentity instanceof NargacugaEntity) {
                                    NargacugaEntity _datEntI = (NargacugaEntity)sourceentity;
                                    var10003 = _datEntI.getEntityData().get(NargacugaEntity.DATA_nargastrength);
                                 } else {
                                    var10003 = 0;
                                 }

                                 entityiterator.hurt(var10001, (float)((24 + var10003) * M3hBoot.power(sourceentity)));
                                 if (entityiterator instanceof LivingEntity) {
                                    LivingEntity _entity = (LivingEntity)entityiterator;
                                    if (!_entity.level().isClientSide()) {
                                       _entity.addEffect(new MobEffectInstance((MobEffect)M3hMobEffects.BLEEDING.get(), 100, 2, false, true));
                                    }
                                 }

                                 if (entityiterator.getX() > 0.0D) {
                                    entityiterator.setDeltaMovement(new Vec3(-1.0D, 0.5D, 0.0D));
                                 } else {
                                    entityiterator.setDeltaMovement(new Vec3(1.0D, 0.5D, 0.0D));
                                 }
                              }
                           }

                           if (sourceentity instanceof NargacugaEntity _datEntSetL) {
                              _datEntSetL.getEntityData().set(NargacugaEntity.DATA_nargaroarparticles, true);
                           }

                           M3hBoot.queueServerWork(5, () -> {
                              if (sourceentity instanceof NargacugaEntity _datEntSetL) {
                                 _datEntSetL.getEntityData().set(NargacugaEntity.DATA_nargaroarparticles, false);
                              }

                           });
                        });
                     }

                  });
               } else if (Math.random() < 1.0D) {
                  if (sourceentity instanceof NargacugaEntity) {
                     ((NargacugaEntity)sourceentity).setAnimation("nargaattack5");
                  }

                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)sourceentity;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, Math.round(90 / M3hBoot.SPEED), 10, false, false));
                     }
                  }

                  M3hBoot.queueServerWork(27, () -> {
                     if (sourceentity.isAlive()) {
                        if (sourceentity instanceof LivingEntity) {
                           LivingEntity _livEnt85 = (LivingEntity)sourceentity;
                           if (_livEnt85.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                              return;
                           }
                        }

                        if (world instanceof Level) {
                           Level _level = (Level)world;
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 3.0F, -0.6F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 3.0F, -0.6F, false);
                           }
                        }

                        if (world instanceof Level) {
                           Level _level = (Level)world;
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 3.0F, -0.6F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 3.0F, -0.6F, false);
                           }
                        }

                        if (world instanceof Level) {
                           Level _level = (Level)world;
                           if (!_level.isClientSide()) {
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, 1.0F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, 1.0F, false);
                           }
                        }

                        Vec3 _center4 = new Vec3(x, y, z);

                        for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center4, _center4)).inflate(4.5D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center4))).toList()) {
                           if (!entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural"))) && entityiterator != sourceentity) {
                              DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_narga_damage"))));
                              int var10003;
                              if (sourceentity instanceof NargacugaEntity) {
                                 NargacugaEntity _datEntI = (NargacugaEntity)sourceentity;
                                 var10003 = _datEntI.getEntityData().get(NargacugaEntity.DATA_nargastrength);
                              } else {
                                 var10003 = 0;
                              }

                              entityiterator.hurt(var10001, (float)((20 + var10003) * M3hBoot.power(sourceentity)));
                           }
                        }

                        M3hBoot.queueServerWork(18, () -> {
                           if (sourceentity.isAlive()) {
                              if (sourceentity instanceof LivingEntity) {
                                 LivingEntity _livEnt96 = (LivingEntity)sourceentity;
                                 if (_livEnt96.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                                    return;
                                 }
                              }

                              if (world instanceof Level) {
                                 Level _level = (Level)world;
                                 if (!_level.isClientSide()) {
                                    _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 3.0F, -0.6F);
                                 } else {
                                    _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 3.0F, -0.6F, false);
                                 }
                              }

                              if (world instanceof Level) {
                                 Level _level = (Level)world;
                                 if (!_level.isClientSide()) {
                                    _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 3.0F, -0.6F);
                                 } else {
                                    _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 3.0F, -0.6F, false);
                                 }
                              }

                              if (world instanceof Level) {
                                 Level _level = (Level)world;
                                 if (!_level.isClientSide()) {
                                    _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, 1.0F);
                                 } else {
                                    _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, 1.0F, false);
                                 }
                              }

                              Vec3 _center5 = new Vec3(x, y, z);

                              for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center5, _center5)).inflate(4.5D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center5))).toList()) {
                                 if (!entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural"))) && entityiterator != sourceentity) {
                                    DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_narga_damage"))));
                                    int var10003;
                                    if (sourceentity instanceof NargacugaEntity) {
                                       NargacugaEntity _datEntI = (NargacugaEntity)sourceentity;
                                       var10003 = _datEntI.getEntityData().get(NargacugaEntity.DATA_nargastrength);
                                    } else {
                                       var10003 = 0;
                                    }

                                    entityiterator.hurt(var10001, (float)((20 + var10003) * M3hBoot.power(sourceentity)));
                                 }
                              }

                              M3hBoot.queueServerWork(26, () -> {
                                 if (sourceentity.isAlive()) {
                                    if (sourceentity instanceof LivingEntity) {
                                       LivingEntity _livEnt107 = (LivingEntity)sourceentity;
                                       if (_livEnt107.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                                          return;
                                       }
                                    }

                                    if (world instanceof Level) {
                                       Level _level = (Level)world;
                                       if (!_level.isClientSide()) {
                                          _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 3.0F, -0.6F);
                                       } else {
                                          _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 3.0F, -0.6F, false);
                                       }
                                    }

                                    if (world instanceof Level) {
                                       Level _level = (Level)world;
                                       if (!_level.isClientSide()) {
                                          _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 3.0F, -0.6F);
                                       } else {
                                          _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 3.0F, -0.6F, false);
                                       }
                                    }

                                    if (world instanceof Level) {
                                       Level _level = (Level)world;
                                       if (!_level.isClientSide()) {
                                          _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, 1.0F);
                                       } else {
                                          _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, 1.0F, false);
                                       }
                                    }

                                    if (world instanceof Level) {
                                       Level _level = (Level)world;
                                       if (!_level.isClientSide()) {
                                          _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 3.0F, 0.5F);
                                       } else {
                                          _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 3.0F, 0.5F, false);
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

                                    Vec3 _center6 = new Vec3(x, y, z);

                                    for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center6, _center6)).inflate(4.5D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center6))).toList()) {
                                       if (!entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural"))) && entityiterator != sourceentity) {
                                          DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_narga_damage"))));
                                          int var10003;
                                          if (sourceentity instanceof NargacugaEntity) {
                                             NargacugaEntity _datEntI = (NargacugaEntity)sourceentity;
                                             var10003 = _datEntI.getEntityData().get(NargacugaEntity.DATA_nargastrength);
                                          } else {
                                             var10003 = 0;
                                          }

                                          entityiterator.hurt(var10001, (float)((30 + var10003) * M3hBoot.power(sourceentity)));
                                          entityiterator.setDeltaMovement(new Vec3(0.0D, 1.5D, 0.0D));
                                          if (entityiterator instanceof LivingEntity) {
                                             LivingEntity _entity = (LivingEntity)entityiterator;
                                             if (!_entity.level().isClientSide()) {
                                                _entity.addEffect(new MobEffectInstance((MobEffect)M3hMobEffects.BLEEDING.get(), 100, 3, false, true));
                                             }
                                          }
                                       }
                                    }

                                    if (sourceentity instanceof NargacugaEntity) {
                                       NargacugaEntity _datEntSetL = (NargacugaEntity)sourceentity;
                                       _datEntSetL.getEntityData().set(NargacugaEntity.DATA_nargaroarparticles, true);
                                    }

                                    M3hBoot.queueServerWork(5, () -> {
                                       if (sourceentity instanceof NargacugaEntity _datEntSetL) {
                                          _datEntSetL.getEntityData().set(NargacugaEntity.DATA_nargaroarparticles, false);
                                       }

                                    });
                                 }

                              });
                           }

                        });
                     }

                  });
               }

               if (sourceentity instanceof NargacugaEntity) {
                  NargacugaEntity _datEntSetL = (NargacugaEntity)sourceentity;
                  _datEntSetL.getEntityData().set(NargacugaEntity.DATA_nargaattack, false);
               }

               sourceentity.getPersistentData().putDouble("NargacugaWATimer", Math.max(1.0D, Math.min(sourceentity.getPersistentData().getDouble("NargacugaWATimer"), 150.0D)));
            }

            sourceentity.getPersistentData().putDouble("NargacugaLeapTimer", 19.0D);
         }

      }
   }
}
