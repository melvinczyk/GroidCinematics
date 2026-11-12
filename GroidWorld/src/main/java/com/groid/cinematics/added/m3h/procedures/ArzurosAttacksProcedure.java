package com.groid.cinematics.added.m3h.procedures;

import java.util.Comparator;
import javax.annotation.Nullable;
import com.groid.cinematics.added.m3h.M3hBoot;
import com.groid.cinematics.added.m3h.entity.ArzurosEntity;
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
public class ArzurosAttacksProcedure {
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
         if (!world.isClientSide() && sourceentity instanceof ArzurosEntity) {
            boolean var10000;
            label69: {
               if (sourceentity instanceof ArzurosEntity) {
                  ArzurosEntity _datEntL2 = (ArzurosEntity)sourceentity;
                  if (_datEntL2.getEntityData().get(ArzurosEntity.DATA_arzurosattack)) {
                     var10000 = true;
                     break label69;
                  }
               }

               var10000 = false;
            }

            if (var10000) {
               if (Math.random() < 0.5D) {
                  sourceentity.getPersistentData().putDouble("ArzurosLeapTimerATK", 0.0D);
               } else if (Math.random() < 0.4D) {
                  if (sourceentity instanceof ArzurosEntity) {
                     ((ArzurosEntity)sourceentity).setAnimation("arzurosattack1");
                  }

                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)sourceentity;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, Math.round(80 / M3hBoot.SPEED), 10, false, false));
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
                              _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, 1.0F);
                           } else {
                              _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, 1.0F, false);
                           }
                        }

                        Vec3 _center0 = new Vec3(x, y, z);

                        for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center0, _center0)).inflate(3.0D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center0))).toList()) {
                           if (!entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural"))) && entityiterator != sourceentity) {
                              DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_arzu_damage"))));
                              int var10003;
                              if (sourceentity instanceof ArzurosEntity) {
                                 ArzurosEntity _datEntI = (ArzurosEntity)sourceentity;
                                 var10003 = _datEntI.getEntityData().get(ArzurosEntity.DATA_arzustrength);
                              } else {
                                 var10003 = 0;
                              }

                              entityiterator.hurt(var10001, (float)((10 + var10003) * M3hBoot.power(sourceentity)));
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
                  if (sourceentity instanceof ArzurosEntity) {
                     ((ArzurosEntity)sourceentity).setAnimation("arzurosattack2");
                  }

                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)sourceentity;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, Math.round(80 / M3hBoot.SPEED), 10, false, false));
                     }
                  }

                  M3hBoot.queueServerWork(40, () -> {
                     if (sourceentity.isAlive()) {
                        if (sourceentity instanceof LivingEntity) {
                           LivingEntity _livEnt22 = (LivingEntity)sourceentity;
                           if (_livEnt22.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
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

                        Vec3 _center1 = new Vec3(x, y, z);

                        for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center1, _center1)).inflate(2.5D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center1))).toList()) {
                           if (!entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural"))) && entityiterator != sourceentity) {
                              DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_arzu_damage"))));
                              int var10003;
                              if (sourceentity instanceof ArzurosEntity) {
                                 ArzurosEntity _datEntI = (ArzurosEntity)sourceentity;
                                 var10003 = _datEntI.getEntityData().get(ArzurosEntity.DATA_arzustrength);
                              } else {
                                 var10003 = 0;
                              }

                              entityiterator.hurt(var10001, (float)((6 + var10003) * M3hBoot.power(sourceentity)));
                              if (entityiterator instanceof LivingEntity) {
                                 LivingEntity _entity = (LivingEntity)entityiterator;
                                 if (!_entity.level().isClientSide()) {
                                    _entity.addEffect(new MobEffectInstance((MobEffect)M3hMobEffects.BLEEDING.get(), 80, 0, false, false));
                                 }
                              }
                           }
                        }

                        M3hBoot.queueServerWork(10, () -> {
                           if (world instanceof Level _level) {
                              if (!_level.isClientSide()) {
                                 _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, 1.0F);
                              } else {
                                 _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, 1.0F, false);
                              }
                           }

                           Vec3 _center2 = new Vec3(x, y, z);

                           for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center2, _center2)).inflate(2.5D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center2))).toList()) {
                              if (!entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural"))) && entityiterator != sourceentity) {
                                 DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_arzu_damage"))));
                                 int var10003;
                                 if (sourceentity instanceof ArzurosEntity) {
                                    ArzurosEntity _datEntI = (ArzurosEntity)sourceentity;
                                    var10003 = _datEntI.getEntityData().get(ArzurosEntity.DATA_arzustrength);
                                 } else {
                                    var10003 = 0;
                                 }

                                 entityiterator.hurt(var10001, (float)((8 + var10003) * M3hBoot.power(sourceentity)));
                                 if (entityiterator instanceof LivingEntity) {
                                    LivingEntity _entity = (LivingEntity)entityiterator;
                                    if (!_entity.level().isClientSide()) {
                                       _entity.addEffect(new MobEffectInstance((MobEffect)M3hMobEffects.BLEEDING.get(), 80, 0, false, false));
                                    }
                                 }
                              }
                           }

                           M3hBoot.queueServerWork(10, () -> {
                              if (world instanceof Level _level) {
                                 if (!_level.isClientSide()) {
                                    _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, 1.0F);
                                 } else {
                                    _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 3.0F, 1.0F, false);
                                 }
                              }

                              Vec3 _center3 = new Vec3(x, y, z);

                              for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center3, _center3)).inflate(2.5D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center3))).toList()) {
                                 if (!entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural"))) && entityiterator != sourceentity) {
                                    DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_arzu_damage"))));
                                    int var10003;
                                    if (sourceentity instanceof ArzurosEntity) {
                                       ArzurosEntity _datEntI = (ArzurosEntity)sourceentity;
                                       var10003 = _datEntI.getEntityData().get(ArzurosEntity.DATA_arzustrength);
                                    } else {
                                       var10003 = 0;
                                    }

                                    entityiterator.hurt(var10001, (float)((12 + var10003) * M3hBoot.power(sourceentity)));
                                    if (entityiterator instanceof LivingEntity) {
                                       LivingEntity _entity = (LivingEntity)entityiterator;
                                       if (!_entity.level().isClientSide()) {
                                          _entity.addEffect(new MobEffectInstance((MobEffect)M3hMobEffects.BLEEDING.get(), 80, 0, false, false));
                                       }
                                    }

                                    if (entityiterator.getX() > 0.0D) {
                                       entityiterator.setDeltaMovement(new Vec3(-1.2D, 0.5D, 0.0D));
                                    } else {
                                       entityiterator.setDeltaMovement(new Vec3(1.2D, 0.5D, 0.0D));
                                    }
                                 }
                              }

                           });
                        });
                     }

                  });
               } else if (Math.random() < 1.0D) {
                  if (sourceentity instanceof ArzurosEntity) {
                     ((ArzurosEntity)sourceentity).setAnimation("arzurosattack3");
                  }

                  if (sourceentity instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)sourceentity;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, Math.round(80 / M3hBoot.SPEED), 10, false, false));
                     }
                  }

                  M3hBoot.queueServerWork(40, () -> {
                     if (world instanceof Level _level) {
                        if (!_level.isClientSide()) {
                           _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.polar_bear.warning")), SoundSource.HOSTILE, 4.0F, 0.5F);
                        } else {
                           _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.polar_bear.warning")), SoundSource.HOSTILE, 4.0F, 0.5F, false);
                        }
                     }

                     M3hBoot.queueServerWork(20, () -> {
                        if (sourceentity.isAlive()) {
                           if (sourceentity instanceof LivingEntity) {
                              LivingEntity _livEnt57 = (LivingEntity)sourceentity;
                              if (_livEnt57.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                                 return;
                              }
                           }

                           if (world instanceof Level) {
                              Level _level = (Level)world;
                              if (!_level.isClientSide()) {
                                 _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 4.0F, -1.0F);
                              } else {
                                 _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 4.0F, -1.0F, false);
                              }
                           }

                           if (world instanceof Level) {
                              Level _level = (Level)world;
                              if (!_level.isClientSide()) {
                                 _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 4.0F, 1.0F);
                              } else {
                                 _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:m3h_scratch")), SoundSource.HOSTILE, 4.0F, 1.0F, false);
                              }
                           }

                           Vec3 _center4 = new Vec3(x, y, z);

                           for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center4, _center4)).inflate(2.5D * M3hBoot.SCALE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center4))).toList()) {
                              if (!entityiterator.getType().is(TagKey.create(Registries.ENTITY_TYPE, new ResourceLocation("groidcinematics:m3h_wildmhmonstersnatural"))) && entityiterator != sourceentity) {
                                 DamageSource var10001 = new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation("groidcinematics:m3h_arzu_damage"))));
                                 int var10003;
                                 if (sourceentity instanceof ArzurosEntity) {
                                    ArzurosEntity _datEntI = (ArzurosEntity)sourceentity;
                                    var10003 = _datEntI.getEntityData().get(ArzurosEntity.DATA_arzustrength);
                                 } else {
                                    var10003 = 0;
                                 }

                                 entityiterator.hurt(var10001, (float)((15 + var10003) * M3hBoot.power(sourceentity)));
                                 if (entityiterator instanceof LivingEntity) {
                                    LivingEntity _entity = (LivingEntity)entityiterator;
                                    if (!_entity.level().isClientSide()) {
                                       _entity.addEffect(new MobEffectInstance((MobEffect)M3hMobEffects.GUARD_CRUSH.get(), 140, 0, false, false));
                                    }
                                 }

                                 if (entityiterator.getX() > 0.0D) {
                                    entityiterator.setDeltaMovement(new Vec3(-1.3D, 1.0D, 0.0D));
                                 } else {
                                    entityiterator.setDeltaMovement(new Vec3(1.3D, 1.0D, 0.0D));
                                 }
                              }
                           }
                        }

                     });
                  });
               }

               if (sourceentity instanceof ArzurosEntity) {
                  ArzurosEntity _datEntSetL = (ArzurosEntity)sourceentity;
                  _datEntSetL.getEntityData().set(ArzurosEntity.DATA_arzurosattack, false);
               }

               sourceentity.getPersistentData().putDouble("ArzurosWATimer", Math.max(1.0D, Math.min(sourceentity.getPersistentData().getDouble("ArzurosWATimer"), 240.0D)));
            }

            sourceentity.getPersistentData().putDouble("ArzurosLeapTimer", 25.0D);
         }

      }
   }
}
