package com.groid.cinematics.added.m3h.procedures;

import net.minecraft.network.syncher.SynchedEntityData;
import java.util.Comparator;
import com.groid.cinematics.added.m3h.entity.BlangongaEntity;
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

public class BlangongaTimerProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      boolean var58;   // GROID: the decompiler left out its declaration
      boolean var57;   // GROID: the decompiler left out its declaration
      boolean var56;   // GROID: the decompiler left out its declaration
      boolean var55;   // GROID: the decompiler left out its declaration
      SynchedEntityData var54;   // GROID: the decompiler left out its declaration
      if (entity != null) {
         if (!world.isClientSide()) {
            if (entity.getPersistentData().getDouble("BlangongaAttackTimer") == 0.0D) {
               entity.getPersistentData().putDouble("BlangongaAttackTimer", 38.0D /* GROID: was 85.0 */);
            } else {
               boolean var10000;
               label300: {
                  if (entity instanceof BlangongaEntity) {
                     BlangongaEntity _datEntL3 = (BlangongaEntity)entity;
                     if (_datEntL3.getEntityData().get(BlangongaEntity.DATA_blangoattack)) {
                        var10000 = true;
                        break label300;
                     }
                  }

                  var10000 = false;
               }

               if (!var10000) {
                  entity.getPersistentData().putDouble("BlangongaAttackTimer", entity.getPersistentData().getDouble("BlangongaAttackTimer") - 1.0D);
               }
            }

            if (entity.getPersistentData().getDouble("BlangongaAttackTimer") == 0.0D) {
               label321: {
                  if (entity instanceof LivingEntity) {
                     LivingEntity _livEnt7 = (LivingEntity)entity;
                     if (_livEnt7.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                        break label321;
                     }
                  }

                  boolean var49;
                  label291: {
                     if (entity instanceof BlangongaEntity) {
                        BlangongaEntity _datEntL8 = (BlangongaEntity)entity;
                        if (_datEntL8.getEntityData().get(BlangongaEntity.DATA_blangoroar)) {
                           var49 = true;
                           break label291;
                        }
                     }

                     var49 = false;
                  }

                  if (!var49) {
                     label285: {
                        if (entity instanceof BlangongaEntity) {
                           BlangongaEntity _datEntL9 = (BlangongaEntity)entity;
                           if (_datEntL9.getEntityData().get(BlangongaEntity.DATA_blangoWA)) {
                              var49 = true;
                              break label285;
                           }
                        }

                        var49 = false;
                     }

                     if (!var49 && entity instanceof BlangongaEntity) {
                        BlangongaEntity _datEntSetL = (BlangongaEntity)entity;
                        _datEntSetL.getEntityData().set(BlangongaEntity.DATA_blangoattack, true);
                     }
                  }
               }
            }

            if (entity.getPersistentData().getDouble("BlangongaWATimer") == 0.0D) {
               entity.getPersistentData().putDouble("BlangongaWATimer", 265.0D);
            } else {
               entity.getPersistentData().putDouble("BlangongaWATimer", entity.getPersistentData().getDouble("BlangongaWATimer") - 1.0D);
            }

            if (entity.getPersistentData().getDouble("BlangongaWATimer") == 0.0D) {
               label323: {
                  if (entity instanceof LivingEntity) {
                     LivingEntity _livEnt16 = (LivingEntity)entity;
                     if (_livEnt16.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                        break label323;
                     }
                  }

                  boolean var51;
                  label271: {
                     if (entity instanceof BlangongaEntity) {
                        BlangongaEntity _datEntL17 = (BlangongaEntity)entity;
                        if (_datEntL17.getEntityData().get(BlangongaEntity.DATA_blangoroar)) {
                           var51 = true;
                           break label271;
                        }
                     }

                     var51 = false;
                  }

                  if (!var51) {
                     label265: {
                        if (entity instanceof BlangongaEntity) {
                           BlangongaEntity _datEntL18 = (BlangongaEntity)entity;
                           if (_datEntL18.getEntityData().get(BlangongaEntity.DATA_blangoattack)) {
                              var51 = true;
                              break label265;
                           }
                        }

                        var51 = false;
                     }

                     if (var51) {
                        if (entity instanceof BlangongaEntity) {
                           BlangongaEntity _datEntSetL = (BlangongaEntity)entity;
                           _datEntSetL.getEntityData().set(BlangongaEntity.DATA_blangoWA, true);
                        }

                        if (entity instanceof BlangongaEntity) {
                           BlangongaEntity _datEntSetL = (BlangongaEntity)entity;
                           _datEntSetL.getEntityData().set(BlangongaEntity.DATA_blangoattack, false);
                        }

                        entity.getPersistentData().putDouble("BlangongaAttackTimer", 38.0D /* GROID: was 85.0 */);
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

            label253: {
               if (entity instanceof LivingEntity) {
                  LivingEntity _livEnt23 = (LivingEntity)entity;
                  if (_livEnt23.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                     entity.setDeltaMovement(new Vec3(0.0D, 0.0D, 0.0D));
                     if (entity instanceof BlangongaEntity) {
                        ((BlangongaEntity)entity).setAnimation("sleep");
                     }
                     break label253;
                  }
               }

               if (((BlangongaEntity)entity).animationprocedure.equals("sleep") && entity instanceof BlangongaEntity) {
                  ((BlangongaEntity)entity).setAnimation("empty");
               }
            }

            float var53;
            if (entity instanceof LivingEntity) {
               LivingEntity _livEnt = (LivingEntity)entity;
               var53 = _livEnt.getHealth();
            } else {
               var53 = -1.0F;
            }

            if (var53 < 175.0F) {
               if (entity instanceof BlangongaEntity) {
                  BlangongaEntity _datEntSetL = (BlangongaEntity)entity;
                  _datEntSetL.getEntityData().set(BlangongaEntity.DATA_blangorage, true);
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
                     _entity.addEffect(new MobEffectInstance((MobEffect)M3hMobEffects.INFURIATED.get(), 99999, 0, false, false));
                  }
               }

               if (entity instanceof LivingEntity) {
                  LivingEntity _entity = (LivingEntity)entity;
                  if (!_entity.level().isClientSide()) {
                     _entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 99999, 2, false, false));
                  }
               }

               if (entity instanceof BlangongaEntity) {
                  BlangongaEntity animatable = (BlangongaEntity)entity;
                  animatable.setTexture("blangongarageremastertexture");
               }
            } else if (entity instanceof BlangongaEntity) {
               BlangongaEntity _datEntSetL = (BlangongaEntity)entity;
               _datEntSetL.getEntityData().set(BlangongaEntity.DATA_blangorage, false);
            }

            if (entity instanceof LivingEntity) {
               LivingEntity _livEnt35 = (LivingEntity)entity;
               if (_livEnt35.hasEffect((MobEffect)M3hMobEffects.INFURIATED.get()) && entity instanceof BlangongaEntity) {
                  EntityDataAccessor var10001;
                  int var10002;
                  label245: {
                     BlangongaEntity _datEntSetI = (BlangongaEntity)entity;
                     var54 = _datEntSetI.getEntityData();
                     var10001 = BlangongaEntity.DATA_blangstrength;
                     if (entity instanceof LivingEntity) {
                        LivingEntity _livEnt = (LivingEntity)entity;
                        if (_livEnt.hasEffect((MobEffect)M3hMobEffects.INFURIATED.get())) {
                           var10002 = _livEnt.getEffect((MobEffect)M3hMobEffects.INFURIATED.get()).getAmplifier();
                           break label245;
                        }
                     }

                     var10002 = 0;
                  }

                  var54.set(var10001, var10002 + 3);
               }
            }

            label315: {
               if (entity instanceof Mob) {
                  Mob _mobEnt38 = (Mob)entity;
                  if (_mobEnt38.isAggressive()) {
                     if (entity.getPersistentData().getDouble("blangtheme") == 0.0D) {
                        entity.getPersistentData().putDouble("blangtheme", 7360.0D);
                        if (entity instanceof BlangongaEntity) {
                           BlangongaEntity _datEntSetL = (BlangongaEntity)entity;
                           _datEntSetL.getEntityData().set(BlangongaEntity.DATA_blangtheme, true);
                        }
                     } else {
                        entity.getPersistentData().putDouble("blangtheme", entity.getPersistentData().getDouble("blangtheme") - 1.0D);
                     }

                     label221: {
                        if (entity instanceof BlangongaEntity) {
                           BlangongaEntity _datEntL54 = (BlangongaEntity)entity;
                           if (_datEntL54.getEntityData().get(BlangongaEntity.DATA_blangtheme)) {
                              var56 = true;
                              break label221;
                           }
                        }

                        var56 = false;
                     }

                     if (!var56) {
                        break label315;
                     }

                     label215: {
                        if (entity instanceof BlangongaEntity) {
                           BlangongaEntity _datEntL55 = (BlangongaEntity)entity;
                           if (_datEntL55.getEntityData().get(BlangongaEntity.DATA_themeless)) {
                              var57 = true;
                              break label215;
                           }
                        }

                        var57 = false;
                     }

                     if (!var57) {
                        if (entity instanceof BlangongaEntity) {
                           BlangongaEntity _datEntSetL = (BlangongaEntity)entity;
                           _datEntSetL.getEntityData().set(BlangongaEntity.DATA_blangtheme, false);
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
                     break label315;
                  }
               }

               entity.getPersistentData().putDouble("blangtheme", 0.0D);
               entity.getPersistentData().putDouble("BlangongaAttackTimer", 38.0D /* GROID: was 85.0 */);
               entity.getPersistentData().putDouble("BlangongaLeapTimer", 27.0D /* GROID: was 60.0 */);
               entity.getPersistentData().putDouble("BlangongaLeapTimerATK", 1.0D);
               entity.getPersistentData().putDouble("BlangongaWATimer", 265.0D);
               if (entity instanceof LivingEntity) {
                  LivingEntity _entity = (LivingEntity)entity;
                  if (!_entity.level().isClientSide()) {
                     _entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20, 254, false, false));
                  }
               }

               if (entity instanceof BlangongaEntity) {
                  BlangongaEntity _datEntSetL = (BlangongaEntity)entity;
                  _datEntSetL.getEntityData().set(BlangongaEntity.DATA_blangtheme, true);
               }

               label229: {
                  if (entity instanceof BlangongaEntity) {
                     BlangongaEntity _datEntL46 = (BlangongaEntity)entity;
                     if (_datEntL46.getEntityData().get(BlangongaEntity.DATA_themeless)) {
                        var55 = true;
                        break label229;
                     }
                  }

                  var55 = false;
               }

               if (!var55) {
                  Vec3 _center = new Vec3(x, y, z);

                  for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center, _center)).inflate(25.0D), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center))).toList()) {
                     if (world instanceof ServerLevel) {
                        ServerLevel _level = (ServerLevel)world;
   // GROID: boss theme not ported
                     }
                  }
               }
            }

            label202: {
               if (entity instanceof BlangongaEntity) {
                  BlangongaEntity _datEntL59 = (BlangongaEntity)entity;
                  if (_datEntL59.getEntityData().get(BlangongaEntity.DATA_blangoroarparticles)) {
                     var58 = true;
                     break label202;
                  }
               }

               var58 = false;
            }

            if (var58) {
               for(int index0 = 0; index0 < 6; ++index0) {
                  if (world instanceof ServerLevel) {
                     ServerLevel _level = (ServerLevel)world;
                     _level.sendParticles(ParticleTypes.SPIT, x, y, z, 3, 0.6D, 0.6D, 0.6D, 1.0D);
                  }
               }
            }

            if (entity instanceof LivingEntity) {
               LivingEntity _livEnt61 = (LivingEntity)entity;
               if (_livEnt61.hasEffect((MobEffect)M3hMobEffects.THEMELESS.get()) && entity instanceof BlangongaEntity) {
                  BlangongaEntity _datEntSetL = (BlangongaEntity)entity;
                  _datEntSetL.getEntityData().set(BlangongaEntity.DATA_themeless, true);
               }
            }
         }

      }
   }
}
