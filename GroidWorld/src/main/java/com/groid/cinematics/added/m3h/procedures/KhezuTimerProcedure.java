package com.groid.cinematics.added.m3h.procedures;

import net.minecraft.network.syncher.SynchedEntityData;
import java.util.Comparator;
import com.groid.cinematics.added.m3h.entity.KhezuEntity;
import com.groid.cinematics.added.m3h.M3hMobEffects;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

public class KhezuTimerProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      boolean var69;   // GROID: the decompiler left out its declaration
      boolean var68;   // GROID: the decompiler left out its declaration
      boolean var67;   // GROID: the decompiler left out its declaration
      boolean var66;   // GROID: the decompiler left out its declaration
      SynchedEntityData var65;   // GROID: the decompiler left out its declaration
      if (entity != null) {
         if (!world.isClientSide()) {
            if (entity.getPersistentData().getDouble("KhezuAttackTimer") == 0.0D) {
               entity.getPersistentData().putDouble("KhezuAttackTimer", 50.0D /* GROID: was 110.0 */);
            } else {
               boolean var10000;
               label367: {
                  if (entity instanceof KhezuEntity) {
                     KhezuEntity _datEntL3 = (KhezuEntity)entity;
                     if (_datEntL3.getEntityData().get(KhezuEntity.DATA_khezuattack)) {
                        var10000 = true;
                        break label367;
                     }
                  }

                  var10000 = false;
               }

               if (!var10000) {
                  entity.getPersistentData().putDouble("KhezuAttackTimer", entity.getPersistentData().getDouble("KhezuAttackTimer") - 1.0D);
               }
            }

            if (entity.getPersistentData().getDouble("KhezuAttackTimer") == 0.0D) {
               label389: {
                  if (entity instanceof LivingEntity) {
                     LivingEntity _livEnt7 = (LivingEntity)entity;
                     if (_livEnt7.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                        break label389;
                     }
                  }

                  boolean var56;
                  label358: {
                     if (entity instanceof KhezuEntity) {
                        KhezuEntity _datEntL8 = (KhezuEntity)entity;
                        if (_datEntL8.getEntityData().get(KhezuEntity.DATA_khezuroar)) {
                           var56 = true;
                           break label358;
                        }
                     }

                     var56 = false;
                  }

                  if (!var56) {
                     label352: {
                        if (entity instanceof KhezuEntity) {
                           KhezuEntity _datEntL9 = (KhezuEntity)entity;
                           if (_datEntL9.getEntityData().get(KhezuEntity.DATA_khezuWA)) {
                              var56 = true;
                              break label352;
                           }
                        }

                        var56 = false;
                     }

                     if (!var56) {
                        label346: {
                           if (entity instanceof KhezuEntity) {
                              KhezuEntity _datEntL10 = (KhezuEntity)entity;
                              if (_datEntL10.getEntityData().get(KhezuEntity.DATA_khezuprojectiletimer)) {
                                 var56 = true;
                                 break label346;
                              }
                           }

                           var56 = false;
                        }

                        if (!var56 && entity instanceof KhezuEntity) {
                           KhezuEntity _datEntSetL = (KhezuEntity)entity;
                           _datEntSetL.getEntityData().set(KhezuEntity.DATA_khezuattack, true);
                        }
                     }
                  }
               }
            }

            if (entity.getPersistentData().getDouble("KhezuWATimer") == 0.0D) {
               entity.getPersistentData().putDouble("KhezuWATimer", 360.0D);
            } else {
               entity.getPersistentData().putDouble("KhezuWATimer", entity.getPersistentData().getDouble("KhezuWATimer") - 1.0D);
            }

            if (entity.getPersistentData().getDouble("KhezuWATimer") == 0.0D) {
               label392: {
                  if (entity instanceof LivingEntity) {
                     LivingEntity _livEnt17 = (LivingEntity)entity;
                     if (_livEnt17.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                        break label392;
                     }
                  }

                  boolean var59;
                  label331: {
                     if (entity instanceof KhezuEntity) {
                        KhezuEntity _datEntL18 = (KhezuEntity)entity;
                        if (_datEntL18.getEntityData().get(KhezuEntity.DATA_khezuroar)) {
                           var59 = true;
                           break label331;
                        }
                     }

                     var59 = false;
                  }

                  if (!var59) {
                     label325: {
                        if (entity instanceof KhezuEntity) {
                           KhezuEntity _datEntL19 = (KhezuEntity)entity;
                           if (_datEntL19.getEntityData().get(KhezuEntity.DATA_khezuattack)) {
                              var59 = true;
                              break label325;
                           }
                        }

                        var59 = false;
                     }

                     if (var59) {
                        label319: {
                           if (entity instanceof KhezuEntity) {
                              KhezuEntity _datEntL20 = (KhezuEntity)entity;
                              if (_datEntL20.getEntityData().get(KhezuEntity.DATA_khezuprojectiletimer)) {
                                 var59 = true;
                                 break label319;
                              }
                           }

                           var59 = false;
                        }

                        if (!var59) {
                           if (entity instanceof KhezuEntity) {
                              KhezuEntity _datEntSetL = (KhezuEntity)entity;
                              _datEntSetL.getEntityData().set(KhezuEntity.DATA_khezuWA, true);
                           }

                           if (entity instanceof KhezuEntity) {
                              KhezuEntity _datEntSetL = (KhezuEntity)entity;
                              _datEntSetL.getEntityData().set(KhezuEntity.DATA_khezuattack, false);
                           }

                           if (entity instanceof KhezuEntity) {
                              KhezuEntity _datEntSetL = (KhezuEntity)entity;
                              _datEntSetL.getEntityData().set(KhezuEntity.DATA_khezuprojectiletimer, false);
                           }

                           entity.getPersistentData().putDouble("KhezuAttackTimer", 50.0D /* GROID: was 110.0 */);
                           entity.getPersistentData().putDouble("KhezuProjectileTimer", 200.0D);
                        }
                     }
                  }
               }
            }

            if (entity.getPersistentData().getDouble("KhezuProjectileTimer") == 0.0D) {
               entity.getPersistentData().putDouble("KhezuProjectileTimer", 200.0D);
            } else {
               entity.getPersistentData().putDouble("KhezuProjectileTimer", entity.getPersistentData().getDouble("KhezuProjectileTimer") - 1.0D);
            }

            if (entity.getPersistentData().getDouble("KhezuProjectileTimer") == 0.0D) {
               label395: {
                  if (entity instanceof LivingEntity) {
                     LivingEntity _livEnt31 = (LivingEntity)entity;
                     if (_livEnt31.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                        break label395;
                     }
                  }

                  boolean var62;
                  label304: {
                     if (entity instanceof KhezuEntity) {
                        KhezuEntity _datEntL32 = (KhezuEntity)entity;
                        if (_datEntL32.getEntityData().get(KhezuEntity.DATA_khezuWA)) {
                           var62 = true;
                           break label304;
                        }
                     }

                     var62 = false;
                  }

                  if (!var62) {
                     label298: {
                        if (entity instanceof KhezuEntity) {
                           KhezuEntity _datEntL33 = (KhezuEntity)entity;
                           if (_datEntL33.getEntityData().get(KhezuEntity.DATA_khezuroar)) {
                              var62 = true;
                              break label298;
                           }
                        }

                        var62 = false;
                     }

                     if (!var62 && entity instanceof KhezuEntity) {
                        KhezuEntity _datEntSetL = (KhezuEntity)entity;
                        _datEntSetL.getEntityData().set(KhezuEntity.DATA_khezuprojectiletimer, true);
                     }
                  }
               }
            }

            if (entity instanceof LivingEntity) {
               LivingEntity _entity = (LivingEntity)entity;
               if (!_entity.level().isClientSide()) {
                  _entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 99999, 1, false, false));
               }
            }

            label286: {
               if (entity instanceof LivingEntity) {
                  LivingEntity _livEnt36 = (LivingEntity)entity;
                  if (_livEnt36.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                     entity.setDeltaMovement(new Vec3(0.0D, 0.0D, 0.0D));
                     if (entity instanceof KhezuEntity) {
                        ((KhezuEntity)entity).setAnimation("sleep");
                     }
                     break label286;
                  }
               }

               if (((KhezuEntity)entity).animationprocedure.equals("sleep") && entity instanceof KhezuEntity) {
                  ((KhezuEntity)entity).setAnimation("empty");
               }
            }

            float var64;
            if (entity instanceof LivingEntity) {
               LivingEntity _livEnt = (LivingEntity)entity;
               var64 = _livEnt.getHealth();
            } else {
               var64 = -1.0F;
            }

            if (var64 < 100.0F) {
               if (entity instanceof KhezuEntity) {
                  KhezuEntity _datEntSetL = (KhezuEntity)entity;
                  _datEntSetL.getEntityData().set(KhezuEntity.DATA_khezurage, true);
               }

               if (entity instanceof LivingEntity) {
                  LivingEntity _entity = (LivingEntity)entity;
                  if (!_entity.level().isClientSide()) {
                     _entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 99999, 2, false, false));
                  }
               }

               if (entity instanceof LivingEntity) {
                  LivingEntity _entity = (LivingEntity)entity;
                  if (!_entity.level().isClientSide()) {
                     _entity.addEffect(new MobEffectInstance((MobEffect)M3hMobEffects.INFURIATED.get(), 99999, 0, false, false));
                  }
               }

               if (entity instanceof KhezuEntity) {
                  KhezuEntity animatable = (KhezuEntity)entity;
                  animatable.setTexture("khezurageremastertexture");
               }
            } else if (entity instanceof KhezuEntity) {
               KhezuEntity _datEntSetL = (KhezuEntity)entity;
               _datEntSetL.getEntityData().set(KhezuEntity.DATA_khezurage, false);
            }

            if (entity instanceof LivingEntity) {
               LivingEntity _livEnt47 = (LivingEntity)entity;
               if (_livEnt47.hasEffect((MobEffect)M3hMobEffects.INFURIATED.get()) && entity instanceof KhezuEntity) {
                  EntityDataAccessor var10001;
                  int var10002;
                  label278: {
                     KhezuEntity _datEntSetI = (KhezuEntity)entity;
                     var65 = _datEntSetI.getEntityData();
                     var10001 = KhezuEntity.DATA_khezustrength;
                     if (entity instanceof LivingEntity) {
                        LivingEntity _livEnt = (LivingEntity)entity;
                        if (_livEnt.hasEffect((MobEffect)M3hMobEffects.INFURIATED.get())) {
                           var10002 = _livEnt.getEffect((MobEffect)M3hMobEffects.INFURIATED.get()).getAmplifier();
                           break label278;
                        }
                     }

                     var10002 = 0;
                  }

                  var65.set(var10001, var10002 + 3);
               }
            }

            label383: {
               if (entity instanceof Mob) {
                  Mob _mobEnt50 = (Mob)entity;
                  if (_mobEnt50.isAggressive()) {
                     if (entity.getPersistentData().getDouble("khezutheme") == 0.0D) {
                        entity.getPersistentData().putDouble("khezutheme", 7820.0D);
                        if (entity instanceof KhezuEntity) {
                           KhezuEntity _datEntSetL = (KhezuEntity)entity;
                           _datEntSetL.getEntityData().set(KhezuEntity.DATA_khezutheme, true);
                        }
                     } else {
                        entity.getPersistentData().putDouble("khezutheme", entity.getPersistentData().getDouble("khezutheme") - 1.0D);
                     }

                     label254: {
                        if (entity instanceof KhezuEntity) {
                           KhezuEntity _datEntL67 = (KhezuEntity)entity;
                           if (_datEntL67.getEntityData().get(KhezuEntity.DATA_khezutheme)) {
                              var67 = true;
                              break label254;
                           }
                        }

                        var67 = false;
                     }

                     if (!var67) {
                        break label383;
                     }

                     label248: {
                        if (entity instanceof KhezuEntity) {
                           KhezuEntity _datEntL68 = (KhezuEntity)entity;
                           if (_datEntL68.getEntityData().get(KhezuEntity.DATA_themeless)) {
                              var68 = true;
                              break label248;
                           }
                        }

                        var68 = false;
                     }

                     if (!var68) {
                        if (entity instanceof KhezuEntity) {
                           KhezuEntity _datEntSetL = (KhezuEntity)entity;
                           _datEntSetL.getEntityData().set(KhezuEntity.DATA_khezutheme, false);
                        }

                        if (!world.isClientSide() && world instanceof Level) {
                           Level _level = (Level)world;
                           if (!_level.isClientSide()) {
   // GROID: boss theme not ported
                           } else {
   // GROID: boss theme not ported
                           }
                        }
                     }
                     break label383;
                  }
               }

               entity.getPersistentData().putDouble("khezutheme", 0.0D);
               entity.getPersistentData().putDouble("KhezuAttackTimer", 50.0D /* GROID: was 110.0 */);
               entity.getPersistentData().putDouble("KhezuProjectileTimer", 200.0D);
               entity.getPersistentData().putDouble("KhezuWATimer", 360.0D);
               entity.getPersistentData().putDouble("KhezuLeapTimer", 90.0D /* GROID: was 200.0 */);
               entity.getPersistentData().putDouble("KhezuLeapTimerATK", 1.0D);
               if (entity instanceof LivingEntity) {
                  LivingEntity _entity = (LivingEntity)entity;
                  if (!_entity.level().isClientSide()) {
                     _entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20, 254, false, false));
                  }
               }

               if (entity instanceof KhezuEntity) {
                  KhezuEntity _datEntSetL = (KhezuEntity)entity;
                  _datEntSetL.getEntityData().set(KhezuEntity.DATA_khezutheme, true);
               }

               label262: {
                  if (entity instanceof KhezuEntity) {
                     KhezuEntity _datEntL59 = (KhezuEntity)entity;
                     if (_datEntL59.getEntityData().get(KhezuEntity.DATA_themeless)) {
                        var66 = true;
                        break label262;
                     }
                  }

                  var66 = false;
               }

               if (!var66) {
                  Vec3 _center = new Vec3(x, y, z);

                  for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center, _center)).inflate(25.0D), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center))).toList()) {
                     if (world instanceof ServerLevel) {
                        ServerLevel _level = (ServerLevel)world;
   // GROID: boss theme not ported
                     }
                  }
               }
            }

            label235: {
               if (entity instanceof KhezuEntity) {
                  KhezuEntity _datEntL72 = (KhezuEntity)entity;
                  if (_datEntL72.getEntityData().get(KhezuEntity.DATA_khezuroarparticles)) {
                     var69 = true;
                     break label235;
                  }
               }

               var69 = false;
            }

            if (var69) {
               for(int index0 = 0; index0 < 6; ++index0) {
                  if (world instanceof ServerLevel) {
                     ServerLevel _level = (ServerLevel)world;
                     _level.sendParticles(ParticleTypes.SPIT, x, y, z, 3, 0.6D, 0.6D, 0.6D, 1.0D);
                  }

                  if (world instanceof ServerLevel) {
                     ServerLevel _level = (ServerLevel)world;
                     _level.sendParticles(ParticleTypes.ELECTRIC_SPARK, x, y, z, 1, 1.0D, 1.0D, 1.0D, 1.0D);
                  }
               }
            }

            if (entity instanceof LivingEntity) {
               LivingEntity _livEnt75 = (LivingEntity)entity;
               if (_livEnt75.hasEffect((MobEffect)M3hMobEffects.THEMELESS.get()) && entity instanceof KhezuEntity) {
                  KhezuEntity _datEntSetL = (KhezuEntity)entity;
                  _datEntSetL.getEntityData().set(KhezuEntity.DATA_themeless, true);
               }
            }
         }

      }
   }
}
