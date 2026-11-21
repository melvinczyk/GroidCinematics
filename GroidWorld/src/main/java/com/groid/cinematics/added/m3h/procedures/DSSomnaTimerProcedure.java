package com.groid.cinematics.added.m3h.procedures;

import net.minecraft.network.syncher.SynchedEntityData;
import java.util.Comparator;
import com.groid.cinematics.added.m3h.entity.DeepSeaSomnacanthEntity;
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

public class DSSomnaTimerProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      boolean var58;   // GROID: the decompiler left out its declaration
      boolean var57;   // GROID: the decompiler left out its declaration
      boolean var56;   // GROID: the decompiler left out its declaration
      boolean var55;   // GROID: the decompiler left out its declaration
      SynchedEntityData var54;   // GROID: the decompiler left out its declaration
      if (entity != null) {
         if (!world.isClientSide()) {
            if (entity.getPersistentData().getDouble("DSSAttackTimer") == 0.0D) {
               entity.getPersistentData().putDouble("DSSAttackTimer", 65.0D /* GROID: was 145.0 */);
            } else {
               boolean var10000;
               label303: {
                  if (entity instanceof DeepSeaSomnacanthEntity) {
                     DeepSeaSomnacanthEntity _datEntL3 = (DeepSeaSomnacanthEntity)entity;
                     if (_datEntL3.getEntityData().get(DeepSeaSomnacanthEntity.DATA_somnaattacks)) {
                        var10000 = true;
                        break label303;
                     }
                  }

                  var10000 = false;
               }

               if (!var10000) {
                  entity.getPersistentData().putDouble("DSSAttackTimer", entity.getPersistentData().getDouble("DSSAttackTimer") - 1.0D);
               }
            }

            if (entity.getPersistentData().getDouble("DSSAttackTimer") == 0.0D) {
               label323: {
                  if (entity instanceof LivingEntity) {
                     LivingEntity _livEnt7 = (LivingEntity)entity;
                     if (_livEnt7.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                        break label323;
                     }
                  }

                  boolean var49;
                  label294: {
                     if (entity instanceof DeepSeaSomnacanthEntity) {
                        DeepSeaSomnacanthEntity _datEntL8 = (DeepSeaSomnacanthEntity)entity;
                        if (_datEntL8.getEntityData().get(DeepSeaSomnacanthEntity.DATA_somnaroar)) {
                           var49 = true;
                           break label294;
                        }
                     }

                     var49 = false;
                  }

                  if (!var49) {
                     label288: {
                        if (entity instanceof DeepSeaSomnacanthEntity) {
                           DeepSeaSomnacanthEntity _datEntL9 = (DeepSeaSomnacanthEntity)entity;
                           if (_datEntL9.getEntityData().get(DeepSeaSomnacanthEntity.DATA_somnaWA)) {
                              var49 = true;
                              break label288;
                           }
                        }

                        var49 = false;
                     }

                     if (!var49 && entity instanceof DeepSeaSomnacanthEntity) {
                        DeepSeaSomnacanthEntity _datEntSetL = (DeepSeaSomnacanthEntity)entity;
                        _datEntSetL.getEntityData().set(DeepSeaSomnacanthEntity.DATA_somnaattacks, true);
                     }
                  }
               }
            }

            if (entity.getPersistentData().getDouble("DSSWATimer") == 0.0D) {
               entity.getPersistentData().putDouble("DSSWATimer", 340.0D);
            } else {
               entity.getPersistentData().putDouble("DSSWATimer", entity.getPersistentData().getDouble("DSSWATimer") - 1.0D);
            }

            if (entity.getPersistentData().getDouble("DSSWATimer") == 0.0D) {
               label325: {
                  if (entity instanceof LivingEntity) {
                     LivingEntity _livEnt16 = (LivingEntity)entity;
                     if (_livEnt16.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                        break label325;
                     }
                  }

                  boolean var51;
                  label274: {
                     if (entity instanceof DeepSeaSomnacanthEntity) {
                        DeepSeaSomnacanthEntity _datEntL17 = (DeepSeaSomnacanthEntity)entity;
                        if (_datEntL17.getEntityData().get(DeepSeaSomnacanthEntity.DATA_somnaroar)) {
                           var51 = true;
                           break label274;
                        }
                     }

                     var51 = false;
                  }

                  if (!var51) {
                     label268: {
                        if (entity instanceof DeepSeaSomnacanthEntity) {
                           DeepSeaSomnacanthEntity _datEntL18 = (DeepSeaSomnacanthEntity)entity;
                           if (_datEntL18.getEntityData().get(DeepSeaSomnacanthEntity.DATA_somnaattacks)) {
                              var51 = true;
                              break label268;
                           }
                        }

                        var51 = false;
                     }

                     if (var51) {
                        if (entity instanceof DeepSeaSomnacanthEntity) {
                           DeepSeaSomnacanthEntity _datEntSetL = (DeepSeaSomnacanthEntity)entity;
                           _datEntSetL.getEntityData().set(DeepSeaSomnacanthEntity.DATA_somnaWA, true);
                        }

                        if (entity instanceof DeepSeaSomnacanthEntity) {
                           DeepSeaSomnacanthEntity _datEntSetL = (DeepSeaSomnacanthEntity)entity;
                           _datEntSetL.getEntityData().set(DeepSeaSomnacanthEntity.DATA_somnaattacks, false);
                        }

                        entity.getPersistentData().putDouble("DSSWATimer", 145.0D);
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

            label254: {
               if (entity instanceof LivingEntity) {
                  LivingEntity _livEnt25 = (LivingEntity)entity;
                  if (_livEnt25.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                     entity.setDeltaMovement(new Vec3(0.0D, 0.0D, 0.0D));
                     if (entity instanceof DeepSeaSomnacanthEntity) {
                        ((DeepSeaSomnacanthEntity)entity).setAnimation("sleep");
                     }
                     break label254;
                  }
               }

               if (((DeepSeaSomnacanthEntity)entity).animationprocedure.equals("sleep") && entity instanceof DeepSeaSomnacanthEntity) {
                  ((DeepSeaSomnacanthEntity)entity).setAnimation("empty");
               }
            }

            float var53;
            if (entity instanceof LivingEntity) {
               LivingEntity _livEnt = (LivingEntity)entity;
               var53 = _livEnt.getHealth();
            } else {
               var53 = -1.0F;
            }

            if (var53 < 160.0F) {
               if (entity instanceof DeepSeaSomnacanthEntity) {
                  DeepSeaSomnacanthEntity _datEntSetL = (DeepSeaSomnacanthEntity)entity;
                  _datEntSetL.getEntityData().set(DeepSeaSomnacanthEntity.DATA_somnarage, true);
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
                     _entity.addEffect(new MobEffectInstance((MobEffect)M3hMobEffects.INFURIATED.get(), 99999, 0, false, false));
                  }
               }

               if (entity instanceof DeepSeaSomnacanthEntity) {
                  DeepSeaSomnacanthEntity animatable = (DeepSeaSomnacanthEntity)entity;
                  animatable.setTexture("somnacanthrageremastertexture");
               }
            } else if (entity instanceof DeepSeaSomnacanthEntity) {
               DeepSeaSomnacanthEntity _datEntSetL = (DeepSeaSomnacanthEntity)entity;
               _datEntSetL.getEntityData().set(DeepSeaSomnacanthEntity.DATA_somnarage, false);
            }

            if (entity instanceof LivingEntity) {
               LivingEntity _livEnt37 = (LivingEntity)entity;
               if (_livEnt37.hasEffect((MobEffect)M3hMobEffects.INFURIATED.get()) && entity instanceof DeepSeaSomnacanthEntity) {
                  EntityDataAccessor var10001;
                  int var10002;
                  label246: {
                     DeepSeaSomnacanthEntity _datEntSetI = (DeepSeaSomnacanthEntity)entity;
                     var54 = _datEntSetI.getEntityData();
                     var10001 = DeepSeaSomnacanthEntity.DATA_somnastrength;
                     if (entity instanceof LivingEntity) {
                        LivingEntity _livEnt = (LivingEntity)entity;
                        if (_livEnt.hasEffect((MobEffect)M3hMobEffects.INFURIATED.get())) {
                           var10002 = _livEnt.getEffect((MobEffect)M3hMobEffects.INFURIATED.get()).getAmplifier();
                           break label246;
                        }
                     }

                     var10002 = 0;
                  }

                  var54.set(var10001, var10002 + 3);
               }
            }

            label318: {
               if (entity instanceof Mob) {
                  Mob _mobEnt40 = (Mob)entity;
                  if (_mobEnt40.isAggressive()) {
                     if (entity.getPersistentData().getDouble("dstheme") == 0.0D) {
                        entity.getPersistentData().putDouble("dstheme", 3680.0D);
                        if (entity instanceof DeepSeaSomnacanthEntity) {
                           DeepSeaSomnacanthEntity _datEntSetL = (DeepSeaSomnacanthEntity)entity;
                           _datEntSetL.getEntityData().set(DeepSeaSomnacanthEntity.DATA_somnatheme, true);
                        }
                     } else {
                        entity.getPersistentData().putDouble("dstheme", entity.getPersistentData().getDouble("dstheme") - 1.0D);
                     }

                     label222: {
                        if (entity instanceof DeepSeaSomnacanthEntity) {
                           DeepSeaSomnacanthEntity _datEntL56 = (DeepSeaSomnacanthEntity)entity;
                           if (_datEntL56.getEntityData().get(DeepSeaSomnacanthEntity.DATA_somnatheme)) {
                              var56 = true;
                              break label222;
                           }
                        }

                        var56 = false;
                     }

                     if (!var56) {
                        break label318;
                     }

                     label216: {
                        if (entity instanceof DeepSeaSomnacanthEntity) {
                           DeepSeaSomnacanthEntity _datEntL57 = (DeepSeaSomnacanthEntity)entity;
                           if (_datEntL57.getEntityData().get(DeepSeaSomnacanthEntity.DATA_themeless)) {
                              var57 = true;
                              break label216;
                           }
                        }

                        var57 = false;
                     }

                     if (!var57) {
                        if (entity instanceof DeepSeaSomnacanthEntity) {
                           DeepSeaSomnacanthEntity _datEntSetL = (DeepSeaSomnacanthEntity)entity;
                           _datEntSetL.getEntityData().set(DeepSeaSomnacanthEntity.DATA_somnatheme, false);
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
                     break label318;
                  }
               }

               entity.getPersistentData().putDouble("dstheme", 0.0D);
               entity.getPersistentData().putDouble("DSSAttackTimer", 65.0D /* GROID: was 145.0 */);
               entity.getPersistentData().putDouble("DSSLeapTimer", 27.0D /* GROID: was 60.0 */);
               entity.getPersistentData().putDouble("DSSLeapTimerATK", 1.0D);
               entity.getPersistentData().putDouble("DSSWATimer", 340.0D);
               if (entity instanceof LivingEntity) {
                  LivingEntity _entity = (LivingEntity)entity;
                  if (!_entity.level().isClientSide()) {
                     _entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20, 254, false, false));
                  }
               }

               if (entity instanceof DeepSeaSomnacanthEntity) {
                  DeepSeaSomnacanthEntity _datEntSetL = (DeepSeaSomnacanthEntity)entity;
                  _datEntSetL.getEntityData().set(DeepSeaSomnacanthEntity.DATA_somnatheme, true);
               }

               label230: {
                  if (entity instanceof DeepSeaSomnacanthEntity) {
                     DeepSeaSomnacanthEntity _datEntL48 = (DeepSeaSomnacanthEntity)entity;
                     if (_datEntL48.getEntityData().get(DeepSeaSomnacanthEntity.DATA_themeless)) {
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
            }

            if (entity instanceof LivingEntity) {
               LivingEntity _livEnt61 = (LivingEntity)entity;
               if (_livEnt61.hasEffect((MobEffect)M3hMobEffects.THEMELESS.get()) && entity instanceof DeepSeaSomnacanthEntity) {
                  DeepSeaSomnacanthEntity _datEntSetL = (DeepSeaSomnacanthEntity)entity;
                  _datEntSetL.getEntityData().set(DeepSeaSomnacanthEntity.DATA_themeless, true);
               }
            }

            label202: {
               if (entity instanceof DeepSeaSomnacanthEntity) {
                  DeepSeaSomnacanthEntity _datEntL63 = (DeepSeaSomnacanthEntity)entity;
                  if (_datEntL63.getEntityData().get(DeepSeaSomnacanthEntity.DATA_somnaroarparticles)) {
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
                     _level.sendParticles(ParticleTypes.BUBBLE_COLUMN_UP, x, y, z, 3, 0.6D, 0.6D, 0.6D, 1.0D);
                  }
               }
            }
         }

      }
   }
}
