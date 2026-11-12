package com.groid.cinematics.added.m3h.procedures;

import java.util.Comparator;
import javax.annotation.Nullable;
import com.groid.cinematics.added.m3h.M3hBoot;
import com.groid.cinematics.added.m3h.entity.BariothEntity;
import com.groid.cinematics.added.m3h.entity.TornadoEntity;
import com.groid.cinematics.added.m3h.entity.WindBallEntity;
import com.groid.cinematics.added.m3h.M3hEntities;
import com.groid.cinematics.added.m3h.M3hMobEffects;
import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor;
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
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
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
public class BariothAttacksProcedure {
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
         if (!world.isClientSide() && sourceentity instanceof BariothEntity) {
            boolean var10000;
            label148: {
               if (sourceentity instanceof BariothEntity) {
                  BariothEntity _datEntL2 = (BariothEntity)sourceentity;
                  if (_datEntL2.getEntityData().get(BariothEntity.DATA_bariothattack)) {
                     var10000 = true;
                     break label148;
                  }
               }

               var10000 = false;
            }

            label157: {
               if (var10000) {
                  label140: {
                     if (sourceentity instanceof BariothEntity) {
                        BariothEntity _datEntL3 = (BariothEntity)sourceentity;
                        if (_datEntL3.getEntityData().get(BariothEntity.DATA_bariothflying)) {
                           var10000 = true;
                           break label140;
                        }
                     }

                     var10000 = false;
                  }

                  if (!var10000) {
                     if (Math.random() < 0.3D) {
                        sourceentity.getPersistentData().putDouble("BariothLeapTimerATK", 0.0D);
                     } else if (Math.random() < 0.4D) {
                        if (sourceentity instanceof BariothEntity) {
                           ((BariothEntity)sourceentity).setAnimation("bariothattack1");
                        }

                        if (sourceentity instanceof LivingEntity) {
                           LivingEntity _entity = (LivingEntity)sourceentity;
                           if (!_entity.level().isClientSide()) {
                              _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, Math.round(110 / M3hBoot.SPEED), 10, false, false));
                           }
                        }

                        M3hBoot.queueServerWork(55, () -> {
                           if (sourceentity.isAlive()) {
                              if (sourceentity instanceof LivingEntity) {
                                 LivingEntity _livEnt8 = (LivingEntity)sourceentity;
                                 if (_livEnt8.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                                    return;
                                 }
                              }

                              if (world instanceof Level) {
                                 Level _level = (Level)world;
                                 if (!_level.isClientSide()) {
                                    _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, 0.8F);
                                 } else {
                                    _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, 0.8F, false);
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

                              Vec3 _center0 = new Vec3(x, y, z);

                              for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center0, _center0)).inflate(3.5D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center0))).toList()) {
                                 if (!entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural"))) && !(entityiterator instanceof TornadoEntity) && entityiterator != sourceentity) {
                                    DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_bari_damage"))));
                                    int var10003;
                                    if (sourceentity instanceof BariothEntity) {
                                       BariothEntity _datEntI = (BariothEntity)sourceentity;
                                       var10003 = _datEntI.getEntityData().get(BariothEntity.DATA_bariothstrength);
                                    } else {
                                       var10003 = 0;
                                    }

                                    entityiterator.hurt(var10001, (float)((34 + var10003) * M3hBoot.power(sourceentity)));
                                    entityiterator.setDeltaMovement(new Vec3(0.0D, 0.5D, 0.0D));
                                 }
                              }

                              M3hBoot.queueServerWork(25, () -> {
                                 if (sourceentity.isAlive()) {
                                    if (sourceentity instanceof LivingEntity) {
                                       LivingEntity _livEnt20 = (LivingEntity)sourceentity;
                                       if (_livEnt20.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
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
                                          _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, 0.8F);
                                       } else {
                                          _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, 0.8F, false);
                                       }
                                    }

                                    Vec3 _center1 = new Vec3(x, y, z);

                                    for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center1, _center1)).inflate(4.0D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center1))).toList()) {
                                       if (!entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural"))) && !(entityiterator instanceof TornadoEntity) && entityiterator != sourceentity) {
                                          DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_bari_damage"))));
                                          int var10003;
                                          if (sourceentity instanceof BariothEntity) {
                                             BariothEntity _datEntI = (BariothEntity)sourceentity;
                                             var10003 = _datEntI.getEntityData().get(BariothEntity.DATA_bariothstrength);
                                          } else {
                                             var10003 = 0;
                                          }

                                          entityiterator.hurt(var10001, (float)((37 + var10003) * M3hBoot.power(sourceentity)));
                                          if (entityiterator.getX() > 0.0D) {
                                             entityiterator.setDeltaMovement(new Vec3(-1.5D, 1.0D, 0.0D));
                                          } else {
                                             entityiterator.setDeltaMovement(new Vec3(1.5D, 1.0D, 0.0D));
                                          }
                                       }
                                    }

                                    if (sourceentity instanceof BariothEntity) {
                                       BariothEntity _datEntSetL = (BariothEntity)sourceentity;
                                       _datEntSetL.getEntityData().set(BariothEntity.DATA_bariroarparticles, true);
                                    }

                                    M3hBoot.queueServerWork(7, () -> {
                                       if (sourceentity instanceof BariothEntity _datEntSetL) {
                                          _datEntSetL.getEntityData().set(BariothEntity.DATA_bariroarparticles, false);
                                       }

                                    });
                                 }

                              });
                           }

                        });
                     } else if (Math.random() < 0.4D) {
                        if (sourceentity instanceof BariothEntity) {
                           ((BariothEntity)sourceentity).setAnimation("bariothattack2");
                        }

                        if (sourceentity instanceof LivingEntity) {
                           LivingEntity _entity = (LivingEntity)sourceentity;
                           if (!_entity.level().isClientSide()) {
                              _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, Math.round(80 / M3hBoot.SPEED), 10, false, false));
                           }
                        }

                        M3hBoot.queueServerWork(15, () -> {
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
                                    _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, 1.2F);
                                 } else {
                                    _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, 1.2F, false);
                                 }
                              }

                              if (world instanceof Level) {
                                 Level _level = (Level)world;
                                 if (!_level.isClientSide()) {
                                    _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, 0.8F);
                                 } else {
                                    _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, 0.8F, false);
                                 }
                              }

                              Vec3 _center2 = new Vec3(x, y, z);

                              for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center2, _center2)).inflate(3.5D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center2))).toList()) {
                                 if (!entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural"))) && !(entityiterator instanceof TornadoEntity) && entityiterator != sourceentity) {
                                    DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_bari_damage"))));
                                    int var10003;
                                    if (sourceentity instanceof BariothEntity) {
                                       BariothEntity _datEntI = (BariothEntity)sourceentity;
                                       var10003 = _datEntI.getEntityData().get(BariothEntity.DATA_bariothstrength);
                                    } else {
                                       var10003 = 0;
                                    }

                                    entityiterator.hurt(var10001, (float)((30 + var10003) * M3hBoot.power(sourceentity)));
                                 }
                              }

                              M3hBoot.queueServerWork(25, () -> {
                                 if (sourceentity.isAlive()) {
                                    if (sourceentity instanceof LivingEntity) {
                                       LivingEntity _livEnt52 = (LivingEntity)sourceentity;
                                       if (_livEnt52.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                                          return;
                                       }
                                    }

                                    if (world instanceof Level) {
                                       Level _level = (Level)world;
                                       if (!_level.isClientSide()) {
                                          _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.evoker_fangs.attack")), SoundSource.HOSTILE, 3.0F, 1.0F);
                                       } else {
                                          _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.evoker_fangs.attack")), SoundSource.HOSTILE, 3.0F, 1.0F, false);
                                       }
                                    }

                                    if (world instanceof Level) {
                                       Level _level = (Level)world;
                                       if (!_level.isClientSide()) {
                                          _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.player.attack.crit")), SoundSource.HOSTILE, 3.0F, 1.2F);
                                       } else {
                                          _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.player.attack.crit")), SoundSource.HOSTILE, 3.0F, 1.2F, false);
                                       }
                                    }

                                    Vec3 _center3 = new Vec3(x, y, z);

                                    for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center3, _center3)).inflate(3.5D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center3))).toList()) {
                                       if (!entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural"))) && !(entityiterator instanceof TornadoEntity) && entityiterator != sourceentity) {
                                          DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_bari_damage"))));
                                          int var10003;
                                          if (sourceentity instanceof BariothEntity) {
                                             BariothEntity _datEntI = (BariothEntity)sourceentity;
                                             var10003 = _datEntI.getEntityData().get(BariothEntity.DATA_bariothstrength);
                                          } else {
                                             var10003 = 0;
                                          }

                                          entityiterator.hurt(var10001, (float)((32 + var10003) * M3hBoot.power(sourceentity)));
                                          if (entityiterator instanceof LivingEntity) {
                                             LivingEntity _entity = (LivingEntity)entityiterator;
                                             if (!_entity.level().isClientSide()) {
                                                _entity.addEffect(new MobEffectInstance((MobEffect)M3hMobEffects.BLEEDING.get(), 80, 1, false, false));
                                             }
                                          }
                                       }
                                    }

                                    M3hBoot.queueServerWork(20, () -> {
                                       if (sourceentity.isAlive()) {
                                          if (sourceentity instanceof LivingEntity) {
                                             LivingEntity _livEnt64 = (LivingEntity)sourceentity;
                                             if (_livEnt64.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                                                return;
                                             }
                                          }

                                          if (world instanceof Level) {
                                             Level _level = (Level)world;
                                             if (!_level.isClientSide()) {
                                                _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.evoker_fangs.attack")), SoundSource.HOSTILE, 3.0F, 1.0F);
                                             } else {
                                                _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.evoker_fangs.attack")), SoundSource.HOSTILE, 3.0F, 1.0F, false);
                                             }
                                          }

                                          if (world instanceof Level) {
                                             Level _level = (Level)world;
                                             if (!_level.isClientSide()) {
                                                _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.player.attack.crit")), SoundSource.HOSTILE, 3.0F, 1.2F);
                                             } else {
                                                _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.player.attack.crit")), SoundSource.HOSTILE, 3.0F, 1.2F, false);
                                             }
                                          }

                                          Vec3 _center4 = new Vec3(x, y, z);

                                          for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center4, _center4)).inflate(3.5D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center4))).toList()) {
                                             if (!entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural"))) && !(entityiterator instanceof TornadoEntity) && entityiterator != sourceentity) {
                                                DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_bari_damage"))));
                                                int var10003;
                                                if (sourceentity instanceof BariothEntity) {
                                                   BariothEntity _datEntI = (BariothEntity)sourceentity;
                                                   var10003 = _datEntI.getEntityData().get(BariothEntity.DATA_bariothstrength);
                                                } else {
                                                   var10003 = 0;
                                                }

                                                entityiterator.hurt(var10001, (float)((40 + var10003) * M3hBoot.power(sourceentity)));
                                                if (entityiterator instanceof LivingEntity) {
                                                   LivingEntity _entity = (LivingEntity)entityiterator;
                                                   if (!_entity.level().isClientSide()) {
                                                      _entity.addEffect(new MobEffectInstance((MobEffect)M3hMobEffects.BLEEDING.get(), 80, 2, false, false));
                                                   }
                                                }
                                             }
                                          }
                                       }

                                    });
                                 }

                              });
                           }

                        });
                     } else if (Math.random() < 1.0D) {
                        if (sourceentity instanceof BariothEntity) {
                           ((BariothEntity)sourceentity).setAnimation("bariothattack3");
                        }

                        if (sourceentity instanceof LivingEntity) {
                           LivingEntity _entity = (LivingEntity)sourceentity;
                           if (!_entity.level().isClientSide()) {
                              _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, Math.round(85 / M3hBoot.SPEED), 10, false, false));
                           }
                        }

                        M3hBoot.queueServerWork(65, () -> {
                           if (sourceentity.isAlive()) {
                              if (sourceentity instanceof LivingEntity) {
                                 LivingEntity _livEnt81 = (LivingEntity)sourceentity;
                                 if (_livEnt81.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                                    return;
                                 }
                              }

                              if (world instanceof Level) {
                                 Level _level = (Level)world;
                                 if (!_level.isClientSide()) {
                                    _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.warden.sonic_boom")), SoundSource.HOSTILE, 3.0F, 0.8F);
                                 } else {
                                    _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.warden.sonic_boom")), SoundSource.HOSTILE, 3.0F, 0.8F, false);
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

                              Vec3 _center5 = new Vec3(x, y, z);

                              for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center5, _center5)).inflate(4.5D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center5))).toList()) {
                                 if (!entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural"))) && !(entityiterator instanceof TornadoEntity) && entityiterator != sourceentity) {
                                    DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_bari_damage"))));
                                    int var10003;
                                    if (sourceentity instanceof BariothEntity) {
                                       BariothEntity _datEntI = (BariothEntity)sourceentity;
                                       var10003 = _datEntI.getEntityData().get(BariothEntity.DATA_bariothstrength);
                                    } else {
                                       var10003 = 0;
                                    }

                                    entityiterator.hurt(var10001, (float)((45 + var10003) * M3hBoot.power(sourceentity)));
                                    if (entityiterator.getX() > 0.0D) {
                                       entityiterator.setDeltaMovement(new Vec3(-1.5D, 1.5D, 0.0D));
                                    } else {
                                       entityiterator.setDeltaMovement(new Vec3(1.5D, 1.5D, 0.0D));
                                    }
                                 }
                              }

                              M3hBoot.queueServerWork(15, () -> {
                                 if (sourceentity instanceof BariothEntity _datEntSetL) {
                                    _datEntSetL.getEntityData().set(BariothEntity.DATA_bariothflying, true);
                                 }

                                 if (sourceentity instanceof BariothEntity _datEntSetL) {
                                    _datEntSetL.getEntityData().set(BariothEntity.DATA_bariothflyinganim, true);
                                 }

                              });
                              if (sourceentity instanceof BariothEntity) {
                                 BariothEntity _datEntSetL = (BariothEntity)sourceentity;
                                 _datEntSetL.getEntityData().set(BariothEntity.DATA_bariroarparticles, true);
                              }

                              M3hBoot.queueServerWork(10, () -> {
                                 if (sourceentity instanceof BariothEntity _datEntSetL) {
                                    _datEntSetL.getEntityData().set(BariothEntity.DATA_bariroarparticles, false);
                                 }

                              });
                           }

                        });
                     }

                     if (sourceentity instanceof BariothEntity) {
                        BariothEntity _datEntSetL = (BariothEntity)sourceentity;
                        _datEntSetL.getEntityData().set(BariothEntity.DATA_bariothattack, false);
                     }

                     sourceentity.getPersistentData().putDouble("BariothProjectileTimer", 53.0D);
                     sourceentity.getPersistentData().putDouble("BariothWATimer", Math.max(1.0D, Math.min(sourceentity.getPersistentData().getDouble("BariothWATimer"), 220.0D)));
                     break label157;
                  }
               }

               label135: {
                  if (sourceentity instanceof BariothEntity) {
                     BariothEntity _datEntL105 = (BariothEntity)sourceentity;
                     if (_datEntL105.getEntityData().get(BariothEntity.DATA_bariothattack)) {
                        var10000 = true;
                        break label135;
                     }
                  }

                  var10000 = false;
               }

               if (var10000) {
                  label129: {
                     if (sourceentity instanceof BariothEntity) {
                        BariothEntity _datEntL106 = (BariothEntity)sourceentity;
                        if (_datEntL106.getEntityData().get(BariothEntity.DATA_bariothflying)) {
                           var10000 = true;
                           break label129;
                        }
                     }

                     var10000 = false;
                  }

                  if (var10000) {
                     if (Math.random() < 0.5D) {
                        if (sourceentity instanceof BariothEntity) {
                           BariothEntity _datEntSetL = (BariothEntity)sourceentity;
                           _datEntSetL.getEntityData().set(BariothEntity.DATA_bariothflyinganim, false);
                        }

                        if (sourceentity instanceof BariothEntity) {
                           ((BariothEntity)sourceentity).setAnimation("bariothattack4");
                        }

                        M3hBoot.queueServerWork(40, () -> {
                           if (sourceentity.isAlive()) {
                              if (sourceentity instanceof LivingEntity) {
                                 LivingEntity _livEnt110 = (LivingEntity)sourceentity;
                                 if (_livEnt110.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                                    return;
                                 }
                              }

                              if (world instanceof Level) {
                                 Level _level = (Level)world;
                                 if (!_level.isClientSide()) {
                                    _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, 0.8F);
                                 } else {
                                    _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, 0.8F, false);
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
                                    _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 3.0F, 1.2F);
                                 } else {
                                    _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 3.0F, 1.2F, false);
                                 }
                              }

                              if (world instanceof Level) {
                                 Level _level = (Level)world;
                                 if (!_level.isClientSide()) {
                                    _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 3.0F, 1.2F);
                                 } else {
                                    _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 3.0F, 1.2F, false);
                                 }
                              }

                              Vec3 _center6 = new Vec3(x, y - 5.0D, z);

                              for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center6, _center6)).inflate(4.0D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center6))).toList()) {
                                 if (!entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural"))) && !(entityiterator instanceof TornadoEntity) && entityiterator != sourceentity) {
                                    DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_bari_damage"))));
                                    int var10003;
                                    if (sourceentity instanceof BariothEntity) {
                                       BariothEntity _datEntI = (BariothEntity)sourceentity;
                                       var10003 = _datEntI.getEntityData().get(BariothEntity.DATA_bariothstrength);
                                    } else {
                                       var10003 = 0;
                                    }

                                    entityiterator.hurt(var10001, (float)((39 + var10003) * M3hBoot.power(sourceentity)));
                                    if (entityiterator.getX() > 0.0D) {
                                       entityiterator.setDeltaMovement(new Vec3(-1.5D, 1.5D, 0.0D));
                                    } else {
                                       entityiterator.setDeltaMovement(new Vec3(1.5D, 1.5D, 0.0D));
                                    }
                                 }
                              }

                              M3hBoot.queueServerWork(50, () -> {
                                 if (sourceentity instanceof BariothEntity _datEntSetL) {
                                    _datEntSetL.getEntityData().set(BariothEntity.DATA_bariothflyinganim, true);
                                 }

                              });
                           }

                        });
                     } else if (Math.random() < 0.5D) {
                        if (sourceentity instanceof BariothEntity) {
                           BariothEntity _datEntSetL = (BariothEntity)sourceentity;
                           _datEntSetL.getEntityData().set(BariothEntity.DATA_bariothflyinganim, false);
                        }

                        if (sourceentity instanceof BariothEntity) {
                           ((BariothEntity)sourceentity).setAnimation("bariothattack6");
                        }

                        M3hBoot.queueServerWork(25, () -> {
                           if (sourceentity.isAlive()) {
                              if (sourceentity instanceof LivingEntity) {
                                 LivingEntity _livEnt131 = (LivingEntity)sourceentity;
                                 if (_livEnt131.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                                    return;
                                 }
                              }

                              if (world instanceof Level) {
                                 Level _level = (Level)world;
                                 if (!_level.isClientSide()) {
                                    _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 3.0F, 1.2F);
                                 } else {
                                    _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 3.0F, 1.2F, false);
                                 }
                              }

                              if (world instanceof Level) {
                                 Level _level = (Level)world;
                                 if (!_level.isClientSide()) {
                                    _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 3.0F, 1.2F);
                                 } else {
                                    _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 3.0F, 1.2F, false);
                                 }
                              }

                              if (world instanceof Level) {
                                 Level _level = (Level)world;
                                 if (!_level.isClientSide()) {
                                    _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 3.0F, 1.2F);
                                 } else {
                                    _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 3.0F, 1.2F, false);
                                 }
                              }

                              if (world instanceof Level) {
                                 Level _level = (Level)world;
                                 if (!_level.isClientSide()) {
                                    _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 3.0F, 1.2F);
                                 } else {
                                    _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_fwoosh")), SoundSource.HOSTILE, 3.0F, 1.2F, false);
                                 }
                              }

                              sourceentity.lookAt(Anchor.EYES, new Vec3(entity.getX(), entity.getY(), entity.getZ()));
                              Level projectileLevel = sourceentity.level();
                              if (!projectileLevel.isClientSide()) {
                                 Projectile _entityToSpawn = ((new Object() {
                                    public Projectile getArrow(Level level, float damage, int knockback) {
                                       AbstractArrow entityToSpawn = new WindBallEntity((EntityType)M3hEntities.WIND_BALL.get(), level);
                                       entityToSpawn.setBaseDamage((double)damage * M3hBoot.power(sourceentity));
                                       entityToSpawn.setKnockback(knockback);
                                       entityToSpawn.setSilent(true);
                                       entityToSpawn.setCritArrow(true);
                                       return entityToSpawn;
                                    }
                                 })).getArrow(projectileLevel, 15.0F, 1);
                                 _entityToSpawn.setPos(sourceentity.getX(), sourceentity.getEyeY() - 0.1D, sourceentity.getZ());
                                 _entityToSpawn.shoot(sourceentity.getLookAngle().x, sourceentity.getLookAngle().y, sourceentity.getLookAngle().z, 1.0F, 0.0F);
                                 projectileLevel.addFreshEntity(_entityToSpawn);
                              }

                              M3hBoot.queueServerWork(35, () -> {
                                 if (sourceentity instanceof BariothEntity _datEntSetL) {
                                    _datEntSetL.getEntityData().set(BariothEntity.DATA_bariothflyinganim, true);
                                 }

                              });
                           }

                        });
                     } else if (Math.random() < 1.0D) {
                        if (sourceentity instanceof BariothEntity) {
                           ((BariothEntity)sourceentity).setAnimation("bariothattack5");
                        }

                        if (sourceentity instanceof BariothEntity) {
                           BariothEntity _datEntSetL = (BariothEntity)sourceentity;
                           _datEntSetL.getEntityData().set(BariothEntity.DATA_bariothflyinganim, false);
                        }

                        if (sourceentity instanceof BariothEntity) {
                           BariothEntity _datEntSetL = (BariothEntity)sourceentity;
                           _datEntSetL.getEntityData().set(BariothEntity.DATA_bariothflying, false);
                        }

                        sourceentity.setDeltaMovement(new Vec3(0.0D, -1.0D, 0.0D));
                        M3hBoot.queueServerWork(40, () -> {
                           if (sourceentity.isAlive()) {
                              label76: {
                                 if (sourceentity instanceof LivingEntity) {
                                    LivingEntity _livEnt150 = (LivingEntity)sourceentity;
                                    if (_livEnt150.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                                       break label76;
                                    }
                                 }

                                 if (sourceentity instanceof LivingEntity) {
                                    LivingEntity _entity = (LivingEntity)sourceentity;
                                    if (!_entity.level().isClientSide()) {
                                       _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, Math.round(50 / M3hBoot.SPEED), 10, false, false));
                                    }
                                 }

                                 if (world instanceof Level) {
                                    Level _level = (Level)world;
                                    if (!_level.isClientSide()) {
                                       _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.warden.sonic_boom")), SoundSource.HOSTILE, 3.0F, 0.8F);
                                    } else {
                                       _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.warden.sonic_boom")), SoundSource.HOSTILE, 3.0F, 0.8F, false);
                                    }
                                 }

                                 if (world instanceof Level) {
                                    Level _level = (Level)world;
                                    if (!_level.isClientSide()) {
                                       _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 3.0F, -0.5F);
                                    } else {
                                       _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 3.0F, -0.5F, false);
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
                                       _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 3.0F, 1.0F);
                                    } else {
                                       _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_smash")), SoundSource.HOSTILE, 3.0F, 1.0F, false);
                                    }
                                 }

                                 Vec3 _center7 = new Vec3(x, y, z);

                                 for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center7, _center7)).inflate(4.5D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center7))).toList()) {
                                    if (!entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural"))) && !(entityiterator instanceof TornadoEntity) && entityiterator != sourceentity) {
                                       DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_bari_damage"))));
                                       int var10003;
                                       if (sourceentity instanceof BariothEntity) {
                                          BariothEntity _datEntI = (BariothEntity)sourceentity;
                                          var10003 = _datEntI.getEntityData().get(BariothEntity.DATA_bariothstrength);
                                       } else {
                                          var10003 = 0;
                                       }

                                       entityiterator.hurt(var10001, (float)((50 + var10003) * M3hBoot.power(sourceentity)));
                                       if (entityiterator.getX() > 0.0D) {
                                          entityiterator.setDeltaMovement(new Vec3(-2.0D, 1.5D, 0.0D));
                                       } else {
                                          entityiterator.setDeltaMovement(new Vec3(2.0D, 1.5D, 0.0D));
                                       }
                                    }
                                 }
                              }
                           }

                           if (sourceentity instanceof BariothEntity _datEntSetL) {
                              _datEntSetL.getEntityData().set(BariothEntity.DATA_bariroarparticles, true);
                           }

                           M3hBoot.queueServerWork(10, () -> {
                              if (sourceentity instanceof BariothEntity _datEntSetL) {
                                 _datEntSetL.getEntityData().set(BariothEntity.DATA_bariroarparticles, false);
                              }

                           });
                        });
                     }

                     if (sourceentity instanceof BariothEntity) {
                        BariothEntity _datEntSetL = (BariothEntity)sourceentity;
                        _datEntSetL.getEntityData().set(BariothEntity.DATA_bariothattack, false);
                     }

                     sourceentity.getPersistentData().putDouble("BariothProjectileTimer", 53.0D);
                     sourceentity.getPersistentData().putDouble("BariothWATimer", Math.max(1.0D, Math.min(sourceentity.getPersistentData().getDouble("BariothWATimer"), 220.0D)));
                  }
               }
            }

            sourceentity.getPersistentData().putDouble("BariothLeapTimer", 19.0D);
         }

      }
   }
}
