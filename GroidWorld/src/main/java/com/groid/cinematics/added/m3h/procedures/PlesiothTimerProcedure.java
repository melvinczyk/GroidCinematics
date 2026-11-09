package com.groid.cinematics.added.m3h.procedures;

import net.minecraft.network.syncher.SynchedEntityData;
import java.util.Comparator;
import com.groid.cinematics.added.m3h.entity.PlesiothEntity;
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

public class PlesiothTimerProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      boolean var59;   // GROID: the decompiler left out its declaration
      boolean var58;   // GROID: the decompiler left out its declaration
      boolean var57;   // GROID: the decompiler left out its declaration
      boolean var56;   // GROID: the decompiler left out its declaration
      SynchedEntityData var55;   // GROID: the decompiler left out its declaration
      if (entity != null) {
         if (!world.isClientSide()) {
            if (entity.getPersistentData().getDouble("PlesiothAttackTimer") == 0.0D) {
               entity.getPersistentData().putDouble("PlesiothAttackTimer", 68.0D /* GROID: was 150.0 */);
            } else {
               boolean var10000;
               label307: {
                  if (entity instanceof PlesiothEntity) {
                     PlesiothEntity _datEntL3 = (PlesiothEntity)entity;
                     if (_datEntL3.getEntityData().get(PlesiothEntity.DATA_plesattacks)) {
                        var10000 = true;
                        break label307;
                     }
                  }

                  var10000 = false;
               }

               if (!var10000) {
                  entity.getPersistentData().putDouble("PlesiothAttackTimer", entity.getPersistentData().getDouble("PlesiothAttackTimer") - 1.0D);
               }
            }

            if (entity.getPersistentData().getDouble("PlesiothAttackTimer") == 0.0D) {
               label327: {
                  if (entity instanceof LivingEntity) {
                     LivingEntity _livEnt7 = (LivingEntity)entity;
                     if (_livEnt7.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                        break label327;
                     }
                  }

                  boolean var50;
                  label298: {
                     if (entity instanceof PlesiothEntity) {
                        PlesiothEntity _datEntL8 = (PlesiothEntity)entity;
                        if (_datEntL8.getEntityData().get(PlesiothEntity.DATA_plesroar)) {
                           var50 = true;
                           break label298;
                        }
                     }

                     var50 = false;
                  }

                  if (!var50) {
                     label292: {
                        if (entity instanceof PlesiothEntity) {
                           PlesiothEntity _datEntL9 = (PlesiothEntity)entity;
                           if (_datEntL9.getEntityData().get(PlesiothEntity.DATA_plesWA)) {
                              var50 = true;
                              break label292;
                           }
                        }

                        var50 = false;
                     }

                     if (!var50 && entity instanceof PlesiothEntity) {
                        PlesiothEntity _datEntSetL = (PlesiothEntity)entity;
                        _datEntSetL.getEntityData().set(PlesiothEntity.DATA_plesattacks, true);
                     }
                  }
               }
            }

            if (entity.getPersistentData().getDouble("PlesiothWATimer") == 0.0D) {
               entity.getPersistentData().putDouble("PlesiothWATimer", 500.0D);
            } else {
               entity.getPersistentData().putDouble("PlesiothWATimer", entity.getPersistentData().getDouble("PlesiothWATimer") - 1.0D);
            }

            if (entity.getPersistentData().getDouble("PlesiothWATimer") == 0.0D) {
               label329: {
                  if (entity instanceof LivingEntity) {
                     LivingEntity _livEnt16 = (LivingEntity)entity;
                     if (_livEnt16.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                        break label329;
                     }
                  }

                  boolean var52;
                  label278: {
                     if (entity instanceof PlesiothEntity) {
                        PlesiothEntity _datEntL17 = (PlesiothEntity)entity;
                        if (_datEntL17.getEntityData().get(PlesiothEntity.DATA_plesroar)) {
                           var52 = true;
                           break label278;
                        }
                     }

                     var52 = false;
                  }

                  if (!var52) {
                     label272: {
                        if (entity instanceof PlesiothEntity) {
                           PlesiothEntity _datEntL18 = (PlesiothEntity)entity;
                           if (_datEntL18.getEntityData().get(PlesiothEntity.DATA_plesattacks)) {
                              var52 = true;
                              break label272;
                           }
                        }

                        var52 = false;
                     }

                     if (var52) {
                        if (entity instanceof PlesiothEntity) {
                           PlesiothEntity _datEntSetL = (PlesiothEntity)entity;
                           _datEntSetL.getEntityData().set(PlesiothEntity.DATA_plesWA, true);
                        }

                        if (entity instanceof PlesiothEntity) {
                           PlesiothEntity _datEntSetL = (PlesiothEntity)entity;
                           _datEntSetL.getEntityData().set(PlesiothEntity.DATA_plesattacks, false);
                        }

                        entity.getPersistentData().putDouble("PlesiothAttackTimer", 68.0D /* GROID: was 150.0 */);
                     }
                  }
               }
            }

            if (!entity.isUnderWater()) {
               entity.push(0.0D, -1.0D, 0.0D);
            }

            if (entity instanceof LivingEntity) {
               LivingEntity _entity = (LivingEntity)entity;
               if (!_entity.level().isClientSide()) {
                  _entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 99999, 1, false, false));
               }
            }

            label258: {
               if (entity instanceof LivingEntity) {
                  LivingEntity _livEnt25 = (LivingEntity)entity;
                  if (_livEnt25.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                     entity.setDeltaMovement(new Vec3(0.0D, 0.0D, 0.0D));
                     if (entity instanceof PlesiothEntity) {
                        ((PlesiothEntity)entity).setAnimation("sleep");
                     }
                     break label258;
                  }
               }

               if (((PlesiothEntity)entity).animationprocedure.equals("sleep") && entity instanceof PlesiothEntity) {
                  ((PlesiothEntity)entity).setAnimation("empty");
               }
            }

            float var54;
            if (entity instanceof LivingEntity) {
               LivingEntity _livEnt = (LivingEntity)entity;
               var54 = _livEnt.getHealth();
            } else {
               var54 = -1.0F;
            }

            if (var54 < 265.0F) {
               if (entity instanceof PlesiothEntity) {
                  PlesiothEntity _datEntSetL = (PlesiothEntity)entity;
                  _datEntSetL.getEntityData().set(PlesiothEntity.DATA_plesrage, true);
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
                     _entity.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 99999, 1, false, false));
                  }
               }

               if (entity instanceof LivingEntity) {
                  LivingEntity _entity = (LivingEntity)entity;
                  if (!_entity.level().isClientSide()) {
                     _entity.addEffect(new MobEffectInstance((MobEffect)M3hMobEffects.INFURIATED.get(), 99999, 1, false, false));
                  }
               }

               if (entity instanceof PlesiothEntity) {
                  PlesiothEntity animatable = (PlesiothEntity)entity;
                  animatable.setTexture("plesiothrageremastertexture");
               }
            } else if (entity instanceof PlesiothEntity) {
               PlesiothEntity _datEntSetL = (PlesiothEntity)entity;
               _datEntSetL.getEntityData().set(PlesiothEntity.DATA_plesrage, false);
            }

            if (entity instanceof LivingEntity) {
               LivingEntity _livEnt37 = (LivingEntity)entity;
               if (_livEnt37.hasEffect((MobEffect)M3hMobEffects.INFURIATED.get()) && entity instanceof PlesiothEntity) {
                  EntityDataAccessor var10001;
                  int var10002;
                  label250: {
                     PlesiothEntity _datEntSetI = (PlesiothEntity)entity;
                     var55 = _datEntSetI.getEntityData();
                     var10001 = PlesiothEntity.DATA_plesistrength;
                     if (entity instanceof LivingEntity) {
                        LivingEntity _livEnt = (LivingEntity)entity;
                        if (_livEnt.hasEffect((MobEffect)M3hMobEffects.INFURIATED.get())) {
                           var10002 = _livEnt.getEffect((MobEffect)M3hMobEffects.INFURIATED.get()).getAmplifier();
                           break label250;
                        }
                     }

                     var10002 = 0;
                  }

                  var55.set(var10001, var10002 + 3);
               }
            }

            label322: {
               if (entity instanceof Mob) {
                  Mob _mobEnt40 = (Mob)entity;
                  if (_mobEnt40.isAggressive()) {
                     if (entity.getPersistentData().getDouble("plestheme") == 0.0D) {
                        entity.getPersistentData().putDouble("plestheme", 3680.0D);
                        if (entity instanceof PlesiothEntity) {
                           PlesiothEntity _datEntSetL = (PlesiothEntity)entity;
                           _datEntSetL.getEntityData().set(PlesiothEntity.DATA_plesitheme, true);
                        }
                     } else {
                        entity.getPersistentData().putDouble("plestheme", entity.getPersistentData().getDouble("plestheme") - 1.0D);
                     }

                     label226: {
                        if (entity instanceof PlesiothEntity) {
                           PlesiothEntity _datEntL54 = (PlesiothEntity)entity;
                           if (_datEntL54.getEntityData().get(PlesiothEntity.DATA_themeless)) {
                              var57 = true;
                              break label226;
                           }
                        }

                        var57 = false;
                     }

                     if (var57) {
                        break label322;
                     }

                     label220: {
                        if (entity instanceof PlesiothEntity) {
                           PlesiothEntity _datEntL55 = (PlesiothEntity)entity;
                           if (_datEntL55.getEntityData().get(PlesiothEntity.DATA_plesitheme)) {
                              var58 = true;
                              break label220;
                           }
                        }

                        var58 = false;
                     }

                     if (var58) {
                        if (entity instanceof PlesiothEntity) {
                           PlesiothEntity _datEntSetL = (PlesiothEntity)entity;
                           _datEntSetL.getEntityData().set(PlesiothEntity.DATA_plesitheme, false);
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
                     break label322;
                  }
               }

               entity.getPersistentData().putDouble("plestheme", 0.0D);
               entity.getPersistentData().putDouble("PlesiothAttackTimer", 68.0D /* GROID: was 150.0 */);
               entity.getPersistentData().putDouble("PlesiothWATimer", 500.0D);
               if (entity instanceof LivingEntity) {
                  LivingEntity _entity = (LivingEntity)entity;
                  if (!_entity.level().isClientSide()) {
                     _entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20, 254, false, false));
                  }
               }

               if (entity instanceof PlesiothEntity) {
                  PlesiothEntity _datEntSetL = (PlesiothEntity)entity;
                  _datEntSetL.getEntityData().set(PlesiothEntity.DATA_plesitheme, true);
               }

               label234: {
                  if (entity instanceof PlesiothEntity) {
                     PlesiothEntity _datEntL46 = (PlesiothEntity)entity;
                     if (_datEntL46.getEntityData().get(PlesiothEntity.DATA_themeless)) {
                        var56 = true;
                        break label234;
                     }
                  }

                  var56 = false;
               }

               if (!var56) {
                  Vec3 _center = new Vec3(x, y, z);

                  for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center, _center)).inflate(25.0D), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center))).toList()) {
                     if (world instanceof ServerLevel) {
                        ServerLevel _level = (ServerLevel)world;
   // GROID: boss theme not ported
                     }
                  }
               }
            }

            if (entity instanceof LivingEntity) {
               LivingEntity _livEnt59 = (LivingEntity)entity;
               if (_livEnt59.hasEffect((MobEffect)M3hMobEffects.THEMELESS.get()) && entity instanceof PlesiothEntity) {
                  PlesiothEntity _datEntSetL = (PlesiothEntity)entity;
                  _datEntSetL.getEntityData().set(PlesiothEntity.DATA_themeless, true);
               }
            }

            label206: {
               if (entity instanceof PlesiothEntity) {
                  PlesiothEntity _datEntL61 = (PlesiothEntity)entity;
                  if (_datEntL61.getEntityData().get(PlesiothEntity.DATA_plesiroarparticles)) {
                     var59 = true;
                     break label206;
                  }
               }

               var59 = false;
            }

            if (var59) {
               for(int index0 = 0; index0 < 8; ++index0) {
                  if (world instanceof ServerLevel) {
                     ServerLevel _level = (ServerLevel)world;
                     _level.sendParticles(ParticleTypes.BUBBLE_COLUMN_UP, x, y, z, 5, 1.5D, 1.5D, 1.5D, 1.0D);
                  }

                  if (world instanceof ServerLevel) {
                     ServerLevel _level = (ServerLevel)world;
                     _level.sendParticles(ParticleTypes.BUBBLE_POP, x, y, z, 3, 1.5D, 1.5D, 1.5D, 1.0D);
                  }
               }
            }
         }

      }
   }
}
