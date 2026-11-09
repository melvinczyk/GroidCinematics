package com.groid.cinematics.added.m3h.procedures;

import net.minecraft.network.syncher.SynchedEntityData;
import java.util.Comparator;
import com.groid.cinematics.added.m3h.entity.ArzurosEntity;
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

public class ArzurosTimerProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      boolean var58;   // GROID: the decompiler left out its declaration
      boolean var57;   // GROID: the decompiler left out its declaration
      boolean var56;   // GROID: the decompiler left out its declaration
      boolean var55;   // GROID: the decompiler left out its declaration
      SynchedEntityData var54;   // GROID: the decompiler left out its declaration
      if (entity != null) {
         if (!world.isClientSide()) {
            if (entity.getPersistentData().getDouble("ArzurosAttackTimer") == 0.0D) {
               entity.getPersistentData().putDouble("ArzurosAttackTimer", 50.0D /* GROID: was 110.0 */);
            } else {
               boolean var10000;
               label300: {
                  if (entity instanceof ArzurosEntity) {
                     ArzurosEntity _datEntL3 = (ArzurosEntity)entity;
                     if (_datEntL3.getEntityData().get(ArzurosEntity.DATA_arzurosattack)) {
                        var10000 = true;
                        break label300;
                     }
                  }

                  var10000 = false;
               }

               if (!var10000) {
                  entity.getPersistentData().putDouble("ArzurosAttackTimer", entity.getPersistentData().getDouble("ArzurosAttackTimer") - 1.0D);
               }
            }

            if (entity.getPersistentData().getDouble("ArzurosAttackTimer") == 0.0D) {
               label321: {
                  if (entity instanceof LivingEntity) {
                     LivingEntity _livEnt7 = (LivingEntity)entity;
                     if (_livEnt7.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                        break label321;
                     }
                  }

                  boolean var49;
                  label291: {
                     if (entity instanceof ArzurosEntity) {
                        ArzurosEntity _datEntL8 = (ArzurosEntity)entity;
                        if (_datEntL8.getEntityData().get(ArzurosEntity.DATA_arzurosroar)) {
                           var49 = true;
                           break label291;
                        }
                     }

                     var49 = false;
                  }

                  if (!var49) {
                     label285: {
                        if (entity instanceof ArzurosEntity) {
                           ArzurosEntity _datEntL9 = (ArzurosEntity)entity;
                           if (_datEntL9.getEntityData().get(ArzurosEntity.DATA_arzurosWA)) {
                              var49 = true;
                              break label285;
                           }
                        }

                        var49 = false;
                     }

                     if (!var49 && entity instanceof ArzurosEntity) {
                        ArzurosEntity _datEntSetL = (ArzurosEntity)entity;
                        _datEntSetL.getEntityData().set(ArzurosEntity.DATA_arzurosattack, true);
                     }
                  }
               }
            }

            if (entity.getPersistentData().getDouble("ArzurosWATimer") == 0.0D) {
               entity.getPersistentData().putDouble("ArzurosWATimer", 240.0D);
            } else {
               entity.getPersistentData().putDouble("ArzurosWATimer", entity.getPersistentData().getDouble("ArzurosWATimer") - 1.0D);
            }

            if (entity.getPersistentData().getDouble("ArzurosWATimer") == 0.0D) {
               label323: {
                  if (entity instanceof LivingEntity) {
                     LivingEntity _livEnt16 = (LivingEntity)entity;
                     if (_livEnt16.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                        break label323;
                     }
                  }

                  boolean var51;
                  label271: {
                     if (entity instanceof ArzurosEntity) {
                        ArzurosEntity _datEntL17 = (ArzurosEntity)entity;
                        if (_datEntL17.getEntityData().get(ArzurosEntity.DATA_arzurosroar)) {
                           var51 = true;
                           break label271;
                        }
                     }

                     var51 = false;
                  }

                  if (!var51) {
                     label265: {
                        if (entity instanceof ArzurosEntity) {
                           ArzurosEntity _datEntL18 = (ArzurosEntity)entity;
                           if (_datEntL18.getEntityData().get(ArzurosEntity.DATA_arzurosattack)) {
                              var51 = true;
                              break label265;
                           }
                        }

                        var51 = false;
                     }

                     if (var51) {
                        if (entity instanceof ArzurosEntity) {
                           ArzurosEntity _datEntSetL = (ArzurosEntity)entity;
                           _datEntSetL.getEntityData().set(ArzurosEntity.DATA_arzurosWA, true);
                        }

                        if (entity instanceof ArzurosEntity) {
                           ArzurosEntity _datEntSetL = (ArzurosEntity)entity;
                           _datEntSetL.getEntityData().set(ArzurosEntity.DATA_arzurosattack, false);
                        }

                        entity.getPersistentData().putDouble("ArzurosAttackTimer", 50.0D /* GROID: was 110.0 */);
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
                     if (entity instanceof ArzurosEntity) {
                        ((ArzurosEntity)entity).setAnimation("sleep");
                     }
                     break label253;
                  }
               }

               if (((ArzurosEntity)entity).animationprocedure.equals("sleep") && entity instanceof ArzurosEntity) {
                  ((ArzurosEntity)entity).setAnimation("empty");
               }
            }

            float var53;
            if (entity instanceof LivingEntity) {
               LivingEntity _livEnt = (LivingEntity)entity;
               var53 = _livEnt.getHealth();
            } else {
               var53 = -1.0F;
            }

            if (var53 < 90.0F) {
               if (entity instanceof ArzurosEntity) {
                  ArzurosEntity _datEntSetL = (ArzurosEntity)entity;
                  _datEntSetL.getEntityData().set(ArzurosEntity.DATA_arzurosrage, true);
               }

               if (entity instanceof LivingEntity) {
                  LivingEntity _entity = (LivingEntity)entity;
                  if (!_entity.level().isClientSide()) {
                     _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 99999, 0, false, false));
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

               if (entity instanceof ArzurosEntity) {
                  ArzurosEntity animatable = (ArzurosEntity)entity;
                  animatable.setTexture("arzurosrageremastertexture");
               }
            } else if (entity instanceof ArzurosEntity) {
               ArzurosEntity _datEntSetL = (ArzurosEntity)entity;
               _datEntSetL.getEntityData().set(ArzurosEntity.DATA_arzurosrage, false);
            }

            if (entity instanceof LivingEntity) {
               LivingEntity _livEnt35 = (LivingEntity)entity;
               if (_livEnt35.hasEffect((MobEffect)M3hMobEffects.INFURIATED.get()) && entity instanceof ArzurosEntity) {
                  EntityDataAccessor var10001;
                  int var10002;
                  label245: {
                     ArzurosEntity _datEntSetI = (ArzurosEntity)entity;
                     var54 = _datEntSetI.getEntityData();
                     var10001 = ArzurosEntity.DATA_arzustrength;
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
                     if (entity.getPersistentData().getDouble("arzutheme") == 0.0D) {
                        entity.getPersistentData().putDouble("arzutheme", 4480.0D);
                        if (entity instanceof ArzurosEntity) {
                           ArzurosEntity _datEntSetL = (ArzurosEntity)entity;
                           _datEntSetL.getEntityData().set(ArzurosEntity.DATA_arzutheme, true);
                        }
                     } else {
                        entity.getPersistentData().putDouble("arzutheme", entity.getPersistentData().getDouble("arzutheme") - 1.0D);
                     }

                     label216: {
                        if (entity instanceof ArzurosEntity) {
                           ArzurosEntity _datEntL54 = (ArzurosEntity)entity;
                           if (_datEntL54.getEntityData().get(ArzurosEntity.DATA_arzutheme)) {
                              var56 = true;
                              break label216;
                           }
                        }

                        var56 = false;
                     }

                     if (!var56) {
                        break label315;
                     }

                     label210: {
                        if (entity instanceof ArzurosEntity) {
                           ArzurosEntity _datEntL55 = (ArzurosEntity)entity;
                           if (_datEntL55.getEntityData().get(ArzurosEntity.DATA_themeless)) {
                              var57 = true;
                              break label210;
                           }
                        }

                        var57 = false;
                     }

                     if (!var57) {
                        if (entity instanceof ArzurosEntity) {
                           ArzurosEntity _datEntSetL = (ArzurosEntity)entity;
                           _datEntSetL.getEntityData().set(ArzurosEntity.DATA_arzutheme, false);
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

               entity.getPersistentData().putDouble("arzutheme", 0.0D);
               entity.getPersistentData().putDouble("ArzurosAttackTimer", 50.0D /* GROID: was 110.0 */);
               entity.getPersistentData().putDouble("ArzurosWATimer", 240.0D);
               entity.getPersistentData().putDouble("ArzurosLeapTimer", 27.0D /* GROID: was 60.0 */);
               entity.getPersistentData().putDouble("ArzurosLeapTimerATK", 1.0D);
               if (entity instanceof LivingEntity) {
                  LivingEntity _entity = (LivingEntity)entity;
                  if (!_entity.level().isClientSide()) {
                     _entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20, 254, false, false));
                  }
               }

               label230: {
                  if (entity instanceof ArzurosEntity) {
                     ArzurosEntity _datEntL45 = (ArzurosEntity)entity;
                     if (_datEntL45.getEntityData().get(ArzurosEntity.DATA_themeless)) {
                        var55 = true;
                        break label230;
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

               if (entity instanceof ArzurosEntity) {
                  ArzurosEntity _datEntSetL = (ArzurosEntity)entity;
                  _datEntSetL.getEntityData().set(ArzurosEntity.DATA_arzutheme, true);
               }
            }

            label203: {
               if (entity instanceof ArzurosEntity) {
                  ArzurosEntity _datEntL59 = (ArzurosEntity)entity;
                  if (_datEntL59.getEntityData().get(ArzurosEntity.DATA_arzuroarparticles)) {
                     var58 = true;
                     break label203;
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
               if (_livEnt61.hasEffect((MobEffect)M3hMobEffects.THEMELESS.get()) && entity instanceof ArzurosEntity) {
                  ArzurosEntity _datEntSetL = (ArzurosEntity)entity;
                  _datEntSetL.getEntityData().set(ArzurosEntity.DATA_themeless, true);
               }
            }
         }

      }
   }
}
