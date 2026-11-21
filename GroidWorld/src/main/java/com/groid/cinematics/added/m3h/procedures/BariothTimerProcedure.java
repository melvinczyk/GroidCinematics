package com.groid.cinematics.added.m3h.procedures;

import net.minecraft.network.syncher.SynchedEntityData;
import java.util.Comparator;
import com.groid.cinematics.added.m3h.entity.BariothEntity;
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
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

public class BariothTimerProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      boolean var84;   // GROID: the decompiler left out its declaration
      boolean var83;   // GROID: the decompiler left out its declaration
      boolean var82;   // GROID: the decompiler left out its declaration
      boolean var81;   // GROID: the decompiler left out its declaration
      SynchedEntityData var80;   // GROID: the decompiler left out its declaration
      boolean var79;   // GROID: the decompiler left out its declaration
      boolean var78;   // GROID: the decompiler left out its declaration
      boolean var77;   // GROID: the decompiler left out its declaration
      if (entity != null) {
         if (!world.isClientSide()) {
            if (entity.getPersistentData().getDouble("BariothAttackTimer") == 0.0D) {
               entity.getPersistentData().putDouble("BariothAttackTimer", 58.0D /* GROID: was 130.0 */);
            } else {
               boolean var10000;
               label468: {
                  if (entity instanceof BariothEntity) {
                     BariothEntity _datEntL3 = (BariothEntity)entity;
                     if (_datEntL3.getEntityData().get(BariothEntity.DATA_bariothattack)) {
                        var10000 = true;
                        break label468;
                     }
                  }

                  var10000 = false;
               }

               if (!var10000) {
                  entity.getPersistentData().putDouble("BariothAttackTimer", entity.getPersistentData().getDouble("BariothAttackTimer") - 1.0D);
               }
            }

            if (entity.getPersistentData().getDouble("BariothAttackTimer") == 0.0D) {
               label491: {
                  if (entity instanceof LivingEntity) {
                     LivingEntity _livEnt7 = (LivingEntity)entity;
                     if (_livEnt7.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                        break label491;
                     }
                  }

                  boolean var65;
                  label459: {
                     if (entity instanceof BariothEntity) {
                        BariothEntity _datEntL8 = (BariothEntity)entity;
                        if (_datEntL8.getEntityData().get(BariothEntity.DATA_bariothroar)) {
                           var65 = true;
                           break label459;
                        }
                     }

                     var65 = false;
                  }

                  if (!var65) {
                     label453: {
                        if (entity instanceof BariothEntity) {
                           BariothEntity _datEntL9 = (BariothEntity)entity;
                           if (_datEntL9.getEntityData().get(BariothEntity.DATA_bariothWA)) {
                              var65 = true;
                              break label453;
                           }
                        }

                        var65 = false;
                     }

                     if (!var65) {
                        label447: {
                           if (entity instanceof BariothEntity) {
                              BariothEntity _datEntL10 = (BariothEntity)entity;
                              if (_datEntL10.getEntityData().get(BariothEntity.DATA_bariothprojectiletimer)) {
                                 var65 = true;
                                 break label447;
                              }
                           }

                           var65 = false;
                        }

                        if (!var65 && entity instanceof BariothEntity) {
                           BariothEntity _datEntSetL = (BariothEntity)entity;
                           _datEntSetL.getEntityData().set(BariothEntity.DATA_bariothattack, true);
                        }
                     }
                  }
               }
            }

            if (entity.getPersistentData().getDouble("BariothWATimer") == 0.0D) {
               entity.getPersistentData().putDouble("BariothWATimer", 320.0D);
            } else {
               entity.getPersistentData().putDouble("BariothWATimer", entity.getPersistentData().getDouble("BariothWATimer") - 1.0D);
            }

            if (entity.getPersistentData().getDouble("BariothWATimer") == 0.0D) {
               label494: {
                  if (entity instanceof LivingEntity) {
                     LivingEntity _livEnt17 = (LivingEntity)entity;
                     if (_livEnt17.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                        break label494;
                     }
                  }

                  boolean var68;
                  label432: {
                     if (entity instanceof BariothEntity) {
                        BariothEntity _datEntL18 = (BariothEntity)entity;
                        if (_datEntL18.getEntityData().get(BariothEntity.DATA_bariothroar)) {
                           var68 = true;
                           break label432;
                        }
                     }

                     var68 = false;
                  }

                  if (!var68) {
                     label426: {
                        if (entity instanceof BariothEntity) {
                           BariothEntity _datEntL19 = (BariothEntity)entity;
                           if (_datEntL19.getEntityData().get(BariothEntity.DATA_bariothattack)) {
                              var68 = true;
                              break label426;
                           }
                        }

                        var68 = false;
                     }

                     if (var68) {
                        label420: {
                           if (entity instanceof BariothEntity) {
                              BariothEntity _datEntL20 = (BariothEntity)entity;
                              if (_datEntL20.getEntityData().get(BariothEntity.DATA_bariothprojectiletimer)) {
                                 var68 = true;
                                 break label420;
                              }
                           }

                           var68 = false;
                        }

                        if (!var68) {
                           label414: {
                              if (entity instanceof BariothEntity) {
                                 BariothEntity _datEntL21 = (BariothEntity)entity;
                                 if (_datEntL21.getEntityData().get(BariothEntity.DATA_bariothflying)) {
                                    var68 = true;
                                    break label414;
                                 }
                              }

                              var68 = false;
                           }

                           if (!var68) {
                              if (entity instanceof BariothEntity) {
                                 BariothEntity _datEntSetL = (BariothEntity)entity;
                                 _datEntSetL.getEntityData().set(BariothEntity.DATA_bariothWA, true);
                              }

                              if (entity instanceof BariothEntity) {
                                 BariothEntity _datEntSetL = (BariothEntity)entity;
                                 _datEntSetL.getEntityData().set(BariothEntity.DATA_bariothattack, false);
                              }

                              if (entity instanceof BariothEntity) {
                                 BariothEntity _datEntSetL = (BariothEntity)entity;
                                 _datEntSetL.getEntityData().set(BariothEntity.DATA_bariothprojectiletimer, false);
                              }

                              entity.getPersistentData().putDouble("BariothAttackTimer", 58.0D /* GROID: was 130.0 */);
                              entity.getPersistentData().putDouble("BariothProjectileTimer", 170.0D);
                           }
                        }
                     }
                  }
               }
            }

            if (entity.getPersistentData().getDouble("BariothProjectileTimer") == 0.0D) {
               entity.getPersistentData().putDouble("BariothProjectileTimer", 170.0D);
            } else {
               entity.getPersistentData().putDouble("BariothProjectileTimer", entity.getPersistentData().getDouble("BariothProjectileTimer") - 1.0D);
            }

            if (entity.getPersistentData().getDouble("BariothProjectileTimer") == 0.0D) {
               label498: {
                  if (entity instanceof LivingEntity) {
                     LivingEntity _livEnt32 = (LivingEntity)entity;
                     if (_livEnt32.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                        break label498;
                     }
                  }

                  boolean var72;
                  label398: {
                     if (entity instanceof BariothEntity) {
                        BariothEntity _datEntL33 = (BariothEntity)entity;
                        if (_datEntL33.getEntityData().get(BariothEntity.DATA_bariothroar)) {
                           var72 = true;
                           break label398;
                        }
                     }

                     var72 = false;
                  }

                  if (!var72) {
                     label392: {
                        if (entity instanceof BariothEntity) {
                           BariothEntity _datEntL34 = (BariothEntity)entity;
                           if (_datEntL34.getEntityData().get(BariothEntity.DATA_bariothWA)) {
                              var72 = true;
                              break label392;
                           }
                        }

                        var72 = false;
                     }

                     if (!var72) {
                        label386: {
                           if (entity instanceof BariothEntity) {
                              BariothEntity _datEntL35 = (BariothEntity)entity;
                              if (_datEntL35.getEntityData().get(BariothEntity.DATA_bariothflying)) {
                                 var72 = true;
                                 break label386;
                              }
                           }

                           var72 = false;
                        }

                        if (!var72) {
                           label380: {
                              if (entity instanceof BariothEntity) {
                                 BariothEntity _datEntL36 = (BariothEntity)entity;
                                 if (_datEntL36.getEntityData().get(BariothEntity.DATA_bariothattack)) {
                                    var72 = true;
                                    break label380;
                                 }
                              }

                              var72 = false;
                           }

                           if (!var72 && entity instanceof BariothEntity) {
                              BariothEntity _datEntSetL = (BariothEntity)entity;
                              _datEntSetL.getEntityData().set(BariothEntity.DATA_bariothprojectiletimer, true);
                           }
                        }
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

            label366: {
               if (entity instanceof LivingEntity) {
                  LivingEntity _livEnt39 = (LivingEntity)entity;
                  if (_livEnt39.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                     entity.setDeltaMovement(new Vec3(0.0D, -1.0D, 0.0D));
                     if (entity instanceof BariothEntity) {
                        ((BariothEntity)entity).setAnimation("sleep");
                     }

                     if (entity instanceof BariothEntity) {
                        BariothEntity _datEntSetL = (BariothEntity)entity;
                        _datEntSetL.getEntityData().set(BariothEntity.DATA_bariothflying, false);
                     }

                     if (entity instanceof BariothEntity) {
                        BariothEntity _datEntSetL = (BariothEntity)entity;
                        _datEntSetL.getEntityData().set(BariothEntity.DATA_bariothflyinganim, false);
                     }
                     break label366;
                  }
               }

               if (((BariothEntity)entity).animationprocedure.equals("sleep") && entity instanceof BariothEntity) {
                  ((BariothEntity)entity).setAnimation("empty");
               }
            }

            float var76;
            if (entity instanceof LivingEntity) {
               LivingEntity _livEnt = (LivingEntity)entity;
               var76 = _livEnt.getHealth();
            } else {
               var76 = -1.0F;
            }

            if (var76 < 295.0F) {
               if (entity instanceof BariothEntity) {
                  BariothEntity _datEntSetL = (BariothEntity)entity;
                  _datEntSetL.getEntityData().set(BariothEntity.DATA_bariothrage, true);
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
                     _entity.addEffect(new MobEffectInstance((MobEffect)M3hMobEffects.INFURIATED.get(), 99999, 2, false, false));
                  }
               }

               if (entity instanceof BariothEntity) {
                  BariothEntity animatable = (BariothEntity)entity;
                  animatable.setTexture("bariothrageremastertexture");
               }
            } else if (entity instanceof BariothEntity) {
               BariothEntity _datEntSetL = (BariothEntity)entity;
               _datEntSetL.getEntityData().set(BariothEntity.DATA_bariothrage, false);
            }

            label360: {
               if (entity instanceof BariothEntity) {
                  BariothEntity _datEntL52 = (BariothEntity)entity;
                  if (_datEntL52.getEntityData().get(BariothEntity.DATA_bariothflying)) {
                     var77 = true;
                     break label360;
                  }
               }

               var77 = false;
            }

            if (var77) {
               if (entity instanceof LivingEntity) {
                  LivingEntity _entity = (LivingEntity)entity;
                  if (!_entity.level().isClientSide()) {
                     _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 10, 2, false, false));
                  }
               }

               if (entity.getY() < (double)(world.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, (int)x, (int)z) + 5) && entity instanceof LivingEntity) {
                  LivingEntity _entity = (LivingEntity)entity;
                  if (!_entity.level().isClientSide()) {
                     _entity.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 5, 1, true, false));
                  }
               }

               label350: {
                  if (entity instanceof BariothEntity) {
                     BariothEntity _datEntL57 = (BariothEntity)entity;
                     if (_datEntL57.getEntityData().get(BariothEntity.DATA_bariothflyinganim)) {
                        var78 = true;
                        break label350;
                     }
                  }

                  var78 = false;
               }

               if (var78 && entity instanceof BariothEntity) {
                  ((BariothEntity)entity).setAnimation("fly");
               }

               entity.getPersistentData().putDouble("BariothLeapTimer", 27.0D /* GROID: was 60.0 */);
            }

            label343: {
               if (entity instanceof BariothEntity) {
                  BariothEntity _datEntL60 = (BariothEntity)entity;
                  if (_datEntL60.getEntityData().get(BariothEntity.DATA_bariothflyinganim)) {
                     var79 = true;
                     break label343;
                  }
               }

               var79 = false;
            }

            if (!var79 && ((BariothEntity)entity).animationprocedure.equals("fly") && entity instanceof BariothEntity) {
               ((BariothEntity)entity).setAnimation("empty");
            }

            if (entity instanceof LivingEntity) {
               LivingEntity _livEnt63 = (LivingEntity)entity;
               if (_livEnt63.hasEffect((MobEffect)M3hMobEffects.INFURIATED.get()) && entity instanceof BariothEntity) {
                  EntityDataAccessor var10001;
                  int var10002;
                  label335: {
                     BariothEntity _datEntSetI = (BariothEntity)entity;
                     var80 = _datEntSetI.getEntityData();
                     var10001 = BariothEntity.DATA_bariothstrength;
                     if (entity instanceof LivingEntity) {
                        LivingEntity _livEnt = (LivingEntity)entity;
                        if (_livEnt.hasEffect((MobEffect)M3hMobEffects.INFURIATED.get())) {
                           var10002 = _livEnt.getEffect((MobEffect)M3hMobEffects.INFURIATED.get()).getAmplifier();
                           break label335;
                        }
                     }

                     var10002 = 0;
                  }

                  var80.set(var10001, var10002 + 5);
               }
            }

            label486: {
               if (entity instanceof Mob) {
                  Mob _mobEnt66 = (Mob)entity;
                  if (_mobEnt66.isAggressive()) {
                     if (entity.getPersistentData().getDouble("baritheme") == 0.0D) {
                        entity.getPersistentData().putDouble("baritheme", 7360.0D);
                        if (entity instanceof BariothEntity) {
                           BariothEntity _datEntSetL = (BariothEntity)entity;
                           _datEntSetL.getEntityData().set(BariothEntity.DATA_baritheme, true);
                        }
                     } else {
                        entity.getPersistentData().putDouble("baritheme", entity.getPersistentData().getDouble("baritheme") - 1.0D);
                     }

                     label311: {
                        if (entity instanceof BariothEntity) {
                           BariothEntity _datEntL83 = (BariothEntity)entity;
                           if (_datEntL83.getEntityData().get(BariothEntity.DATA_themeless)) {
                              var82 = true;
                              break label311;
                           }
                        }

                        var82 = false;
                     }

                     if (var82) {
                        break label486;
                     }

                     label305: {
                        if (entity instanceof BariothEntity) {
                           BariothEntity _datEntL84 = (BariothEntity)entity;
                           if (_datEntL84.getEntityData().get(BariothEntity.DATA_baritheme)) {
                              var83 = true;
                              break label305;
                           }
                        }

                        var83 = false;
                     }

                     if (var83) {
                        if (entity instanceof BariothEntity) {
                           BariothEntity _datEntSetL = (BariothEntity)entity;
                           _datEntSetL.getEntityData().set(BariothEntity.DATA_baritheme, false);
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
                     break label486;
                  }
               }

               entity.getPersistentData().putDouble("baritheme", 0.0D);
               entity.getPersistentData().putDouble("BariothAttackTimer", 58.0D /* GROID: was 130.0 */);
               entity.getPersistentData().putDouble("BariothProjectileTimer", 170.0D);
               entity.getPersistentData().putDouble("BariothWATimer", 320.0D);
               entity.getPersistentData().putDouble("BariothLeapTimer", 27.0D /* GROID: was 60.0 */);
               entity.getPersistentData().putDouble("BariothLeapTimerATK", 1.0D);
               if (entity instanceof LivingEntity) {
                  LivingEntity _entity = (LivingEntity)entity;
                  if (!_entity.level().isClientSide()) {
                     _entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20, 254, false, false));
                  }
               }

               if (entity instanceof BariothEntity) {
                  BariothEntity _datEntSetL = (BariothEntity)entity;
                  _datEntSetL.getEntityData().set(BariothEntity.DATA_baritheme, true);
               }

               label319: {
                  if (entity instanceof BariothEntity) {
                     BariothEntity _datEntL75 = (BariothEntity)entity;
                     if (_datEntL75.getEntityData().get(BariothEntity.DATA_themeless)) {
                        var81 = true;
                        break label319;
                     }
                  }

                  var81 = false;
               }

               if (!var81) {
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
               LivingEntity _livEnt88 = (LivingEntity)entity;
               if (_livEnt88.hasEffect((MobEffect)M3hMobEffects.THEMELESS.get()) && entity instanceof BariothEntity) {
                  BariothEntity _datEntSetL = (BariothEntity)entity;
                  _datEntSetL.getEntityData().set(BariothEntity.DATA_themeless, true);
               }
            }

            label291: {
               if (entity instanceof BariothEntity) {
                  BariothEntity _datEntL90 = (BariothEntity)entity;
                  if (_datEntL90.getEntityData().get(BariothEntity.DATA_bariroarparticles)) {
                     var84 = true;
                     break label291;
                  }
               }

               var84 = false;
            }

            if (var84) {
               for(int index0 = 0; index0 < 6; ++index0) {
                  if (world instanceof ServerLevel) {
                     ServerLevel _level = (ServerLevel)world;
                     _level.sendParticles(ParticleTypes.SPIT, x, y, z, 4, 0.6D, 0.6D, 0.6D, 1.0D);
                  }
               }
            }
         }

      }
   }
}
