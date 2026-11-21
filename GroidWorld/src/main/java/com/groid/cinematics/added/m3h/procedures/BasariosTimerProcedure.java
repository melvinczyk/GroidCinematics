package com.groid.cinematics.added.m3h.procedures;

import net.minecraft.network.syncher.SynchedEntityData;
import java.util.Comparator;
import com.groid.cinematics.added.m3h.entity.BasariosEntity;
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

public class BasariosTimerProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      boolean var69;   // GROID: the decompiler left out its declaration
      boolean var68;   // GROID: the decompiler left out its declaration
      boolean var67;   // GROID: the decompiler left out its declaration
      boolean var66;   // GROID: the decompiler left out its declaration
      SynchedEntityData var65;   // GROID: the decompiler left out its declaration
      if (entity != null) {
         if (!world.isClientSide()) {
            if (entity.getPersistentData().getDouble("BasariosAttackTimer") == 0.0D) {
               entity.getPersistentData().putDouble("BasariosAttackTimer", 68.0D /* GROID: was 150.0 */);
            } else {
               boolean var10000;
               label366: {
                  if (entity instanceof BasariosEntity) {
                     BasariosEntity _datEntL3 = (BasariosEntity)entity;
                     if (_datEntL3.getEntityData().get(BasariosEntity.DATA_basariosattack)) {
                        var10000 = true;
                        break label366;
                     }
                  }

                  var10000 = false;
               }

               if (!var10000) {
                  entity.getPersistentData().putDouble("BasariosAttackTimer", entity.getPersistentData().getDouble("BasariosAttackTimer") - 1.0D);
               }
            }

            if (entity.getPersistentData().getDouble("BasariosAttackTimer") == 0.0D) {
               label387: {
                  if (entity instanceof LivingEntity) {
                     LivingEntity _livEnt7 = (LivingEntity)entity;
                     if (_livEnt7.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                        break label387;
                     }
                  }

                  boolean var56;
                  label357: {
                     if (entity instanceof BasariosEntity) {
                        BasariosEntity _datEntL8 = (BasariosEntity)entity;
                        if (_datEntL8.getEntityData().get(BasariosEntity.DATA_basariosroar)) {
                           var56 = true;
                           break label357;
                        }
                     }

                     var56 = false;
                  }

                  if (!var56) {
                     label351: {
                        if (entity instanceof BasariosEntity) {
                           BasariosEntity _datEntL9 = (BasariosEntity)entity;
                           if (_datEntL9.getEntityData().get(BasariosEntity.DATA_basariosWA)) {
                              var56 = true;
                              break label351;
                           }
                        }

                        var56 = false;
                     }

                     if (!var56) {
                        label345: {
                           if (entity instanceof BasariosEntity) {
                              BasariosEntity _datEntL10 = (BasariosEntity)entity;
                              if (_datEntL10.getEntityData().get(BasariosEntity.DATA_basariosprojectiletimer)) {
                                 var56 = true;
                                 break label345;
                              }
                           }

                           var56 = false;
                        }

                        if (!var56 && entity instanceof BasariosEntity) {
                           BasariosEntity _datEntSetL = (BasariosEntity)entity;
                           _datEntSetL.getEntityData().set(BasariosEntity.DATA_basariosattack, true);
                        }
                     }
                  }
               }
            }

            if (entity.getPersistentData().getDouble("BasariosWATimer") == 0.0D) {
               entity.getPersistentData().putDouble("BasariosWATimer", 360.0D);
            } else {
               entity.getPersistentData().putDouble("BasariosWATimer", entity.getPersistentData().getDouble("BasariosWATimer") - 1.0D);
            }

            if (entity.getPersistentData().getDouble("BasariosWATimer") == 0.0D) {
               label390: {
                  if (entity instanceof LivingEntity) {
                     LivingEntity _livEnt17 = (LivingEntity)entity;
                     if (_livEnt17.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                        break label390;
                     }
                  }

                  boolean var59;
                  label330: {
                     if (entity instanceof BasariosEntity) {
                        BasariosEntity _datEntL18 = (BasariosEntity)entity;
                        if (_datEntL18.getEntityData().get(BasariosEntity.DATA_basariosroar)) {
                           var59 = true;
                           break label330;
                        }
                     }

                     var59 = false;
                  }

                  if (!var59) {
                     label324: {
                        if (entity instanceof BasariosEntity) {
                           BasariosEntity _datEntL19 = (BasariosEntity)entity;
                           if (_datEntL19.getEntityData().get(BasariosEntity.DATA_basariosattack)) {
                              var59 = true;
                              break label324;
                           }
                        }

                        var59 = false;
                     }

                     if (var59) {
                        label318: {
                           if (entity instanceof BasariosEntity) {
                              BasariosEntity _datEntL20 = (BasariosEntity)entity;
                              if (_datEntL20.getEntityData().get(BasariosEntity.DATA_basariosprojectiletimer)) {
                                 var59 = true;
                                 break label318;
                              }
                           }

                           var59 = false;
                        }

                        if (!var59) {
                           if (entity instanceof BasariosEntity) {
                              BasariosEntity _datEntSetL = (BasariosEntity)entity;
                              _datEntSetL.getEntityData().set(BasariosEntity.DATA_basariosWA, true);
                           }

                           if (entity instanceof BasariosEntity) {
                              BasariosEntity _datEntSetL = (BasariosEntity)entity;
                              _datEntSetL.getEntityData().set(BasariosEntity.DATA_basariosattack, false);
                           }

                           if (entity instanceof BasariosEntity) {
                              BasariosEntity _datEntSetL = (BasariosEntity)entity;
                              _datEntSetL.getEntityData().set(BasariosEntity.DATA_basariosprojectiletimer, false);
                           }

                           entity.getPersistentData().putDouble("BasariosAttackTimer", 68.0D /* GROID: was 150.0 */);
                           entity.getPersistentData().putDouble("BasariosProjectileTimer", 200.0D);
                        }
                     }
                  }
               }
            }

            if (entity.getPersistentData().getDouble("BasariosProjectileTimer") == 0.0D) {
               entity.getPersistentData().putDouble("BasariosProjectileTimer", 200.0D);
            } else {
               entity.getPersistentData().putDouble("BasariosProjectileTimer", entity.getPersistentData().getDouble("BasariosProjectileTimer") - 1.0D);
            }

            if (entity.getPersistentData().getDouble("BasariosProjectileTimer") == 0.0D) {
               label393: {
                  if (entity instanceof LivingEntity) {
                     LivingEntity _livEnt31 = (LivingEntity)entity;
                     if (_livEnt31.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                        break label393;
                     }
                  }

                  boolean var62;
                  label303: {
                     if (entity instanceof BasariosEntity) {
                        BasariosEntity _datEntL32 = (BasariosEntity)entity;
                        if (_datEntL32.getEntityData().get(BasariosEntity.DATA_basariosroar)) {
                           var62 = true;
                           break label303;
                        }
                     }

                     var62 = false;
                  }

                  if (!var62) {
                     label297: {
                        if (entity instanceof BasariosEntity) {
                           BasariosEntity _datEntL33 = (BasariosEntity)entity;
                           if (_datEntL33.getEntityData().get(BasariosEntity.DATA_basariosWA)) {
                              var62 = true;
                              break label297;
                           }
                        }

                        var62 = false;
                     }

                     if (!var62 && entity instanceof BasariosEntity) {
                        BasariosEntity _datEntSetL = (BasariosEntity)entity;
                        _datEntSetL.getEntityData().set(BasariosEntity.DATA_basariosprojectiletimer, true);
                     }
                  }
               }
            }

            if (entity instanceof LivingEntity) {
               LivingEntity _entity = (LivingEntity)entity;
               if (!_entity.level().isClientSide()) {
                  _entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 99999, 2, false, false));
               }
            }

            label285: {
               if (entity instanceof LivingEntity) {
                  LivingEntity _livEnt36 = (LivingEntity)entity;
                  if (_livEnt36.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                     entity.setDeltaMovement(new Vec3(0.0D, 0.0D, 0.0D));
                     if (entity instanceof BasariosEntity) {
                        ((BasariosEntity)entity).setAnimation("sleep");
                     }
                     break label285;
                  }
               }

               if (((BasariosEntity)entity).animationprocedure.equals("sleep") && entity instanceof BasariosEntity) {
                  ((BasariosEntity)entity).setAnimation("empty");
               }
            }

            float var64;
            if (entity instanceof LivingEntity) {
               LivingEntity _livEnt = (LivingEntity)entity;
               var64 = _livEnt.getHealth();
            } else {
               var64 = -1.0F;
            }

            if (var64 < 280.0F) {
               if (entity instanceof BasariosEntity) {
                  BasariosEntity _datEntSetL = (BasariosEntity)entity;
                  _datEntSetL.getEntityData().set(BasariosEntity.DATA_basariosrage, true);
               }

               if (entity instanceof LivingEntity) {
                  LivingEntity _entity = (LivingEntity)entity;
                  if (!_entity.level().isClientSide()) {
                     _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 99999, 1, false, false));
                  }
               }

               if (entity instanceof LivingEntity) {
                  LivingEntity _entity = (LivingEntity)entity;
                  if (!_entity.level().isClientSide()) {
                     _entity.addEffect(new MobEffectInstance((MobEffect)M3hMobEffects.INFURIATED.get(), 99999, 1, false, false));
                  }
               }

               if (entity instanceof BasariosEntity) {
                  BasariosEntity animatable = (BasariosEntity)entity;
                  animatable.setTexture("basariosrageremastertexture");
               }
            } else if (entity instanceof BasariosEntity) {
               BasariosEntity _datEntSetL = (BasariosEntity)entity;
               _datEntSetL.getEntityData().set(BasariosEntity.DATA_basariosrage, false);
            }

            if (entity instanceof LivingEntity) {
               LivingEntity _livEnt47 = (LivingEntity)entity;
               if (_livEnt47.hasEffect((MobEffect)M3hMobEffects.INFURIATED.get()) && entity instanceof BasariosEntity) {
                  EntityDataAccessor var10001;
                  int var10002;
                  label277: {
                     BasariosEntity _datEntSetI = (BasariosEntity)entity;
                     var65 = _datEntSetI.getEntityData();
                     var10001 = BasariosEntity.DATA_basariosstrength;
                     if (entity instanceof LivingEntity) {
                        LivingEntity _livEnt = (LivingEntity)entity;
                        if (_livEnt.hasEffect((MobEffect)M3hMobEffects.INFURIATED.get())) {
                           var10002 = _livEnt.getEffect((MobEffect)M3hMobEffects.INFURIATED.get()).getAmplifier();
                           break label277;
                        }
                     }

                     var10002 = 0;
                  }

                  var65.set(var10001, var10002 + 5);
               }
            }

            label382: {
               if (entity instanceof Mob) {
                  Mob _mobEnt50 = (Mob)entity;
                  if (_mobEnt50.isAggressive()) {
                     if (entity.getPersistentData().getDouble("basartheme") == 0.0D) {
                        entity.getPersistentData().putDouble("basartheme", 4180.0D);
                        if (entity instanceof BasariosEntity) {
                           BasariosEntity _datEntSetL = (BasariosEntity)entity;
                           _datEntSetL.getEntityData().set(BasariosEntity.DATA_basartheme, true);
                        }
                     } else {
                        entity.getPersistentData().putDouble("basartheme", entity.getPersistentData().getDouble("basartheme") - 1.0D);
                     }

                     label253: {
                        if (entity instanceof BasariosEntity) {
                           BasariosEntity _datEntL67 = (BasariosEntity)entity;
                           if (_datEntL67.getEntityData().get(BasariosEntity.DATA_basartheme)) {
                              var67 = true;
                              break label253;
                           }
                        }

                        var67 = false;
                     }

                     if (!var67) {
                        break label382;
                     }

                     label247: {
                        if (entity instanceof BasariosEntity) {
                           BasariosEntity _datEntL68 = (BasariosEntity)entity;
                           if (_datEntL68.getEntityData().get(BasariosEntity.DATA_themeless)) {
                              var68 = true;
                              break label247;
                           }
                        }

                        var68 = false;
                     }

                     if (!var68) {
                        if (entity instanceof BasariosEntity) {
                           BasariosEntity _datEntSetL = (BasariosEntity)entity;
                           _datEntSetL.getEntityData().set(BasariosEntity.DATA_basartheme, false);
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
                     break label382;
                  }
               }

               entity.getPersistentData().putDouble("basartheme", 0.0D);
               entity.getPersistentData().putDouble("BasariosAttackTimer", 68.0D /* GROID: was 150.0 */);
               entity.getPersistentData().putDouble("BasariosProjectileTimer", 200.0D);
               entity.getPersistentData().putDouble("BasariosWATimer", 360.0D);
               entity.getPersistentData().putDouble("BasariosLeapTimer", 27.0D /* GROID: was 60.0 */);
               entity.getPersistentData().putDouble("BasariosLeapTimerATK", 1.0D);
               if (entity instanceof LivingEntity) {
                  LivingEntity _entity = (LivingEntity)entity;
                  if (!_entity.level().isClientSide()) {
                     _entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20, 254, false, false));
                  }
               }

               if (entity instanceof BasariosEntity) {
                  BasariosEntity _datEntSetL = (BasariosEntity)entity;
                  _datEntSetL.getEntityData().set(BasariosEntity.DATA_basartheme, true);
               }

               label261: {
                  if (entity instanceof BasariosEntity) {
                     BasariosEntity _datEntL59 = (BasariosEntity)entity;
                     if (_datEntL59.getEntityData().get(BasariosEntity.DATA_themeless)) {
                        var66 = true;
                        break label261;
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

            if (entity instanceof LivingEntity) {
               LivingEntity _livEnt72 = (LivingEntity)entity;
               if (_livEnt72.hasEffect((MobEffect)M3hMobEffects.THEMELESS.get()) && entity instanceof BasariosEntity) {
                  BasariosEntity _datEntSetL = (BasariosEntity)entity;
                  _datEntSetL.getEntityData().set(BasariosEntity.DATA_themeless, true);
               }
            }

            label233: {
               if (entity instanceof BasariosEntity) {
                  BasariosEntity _datEntL74 = (BasariosEntity)entity;
                  if (_datEntL74.getEntityData().get(BasariosEntity.DATA_basaroarparticles)) {
                     var69 = true;
                     break label233;
                  }
               }

               var69 = false;
            }

            if (var69) {
               for(int index0 = 0; index0 < 8; ++index0) {
                  if (world instanceof ServerLevel) {
                     ServerLevel _level = (ServerLevel)world;
                     _level.sendParticles(ParticleTypes.SPIT, x, y, z, 4, 0.6D, 0.6D, 0.6D, 1.0D);
                  }

                  if (world instanceof ServerLevel) {
                     ServerLevel _level = (ServerLevel)world;
                     _level.sendParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, x, y, z, 4, 0.6D, 0.0D, 0.6D, 1.0D);
                  }
               }
            }
         }

      }
   }
}
