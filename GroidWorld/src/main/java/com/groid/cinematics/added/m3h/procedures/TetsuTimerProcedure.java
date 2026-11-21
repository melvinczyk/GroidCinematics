package com.groid.cinematics.added.m3h.procedures;

import net.minecraft.network.syncher.SynchedEntityData;
import java.util.Comparator;
import com.groid.cinematics.added.m3h.entity.TetsucabraEntity;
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

public class TetsuTimerProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      boolean var59;   // GROID: the decompiler left out its declaration
      boolean var58;   // GROID: the decompiler left out its declaration
      boolean var57;   // GROID: the decompiler left out its declaration
      boolean var56;   // GROID: the decompiler left out its declaration
      SynchedEntityData var55;   // GROID: the decompiler left out its declaration
      if (entity != null) {
         if (!world.isClientSide()) {
            if (entity.getPersistentData().getDouble("TetsucabraAttackTimer") == 0.0D) {
               entity.getPersistentData().putDouble("TetsucabraAttackTimer", 50.0D /* GROID: was 110.0 */);
            } else {
               boolean var10000;
               label304: {
                  if (entity instanceof TetsucabraEntity) {
                     TetsucabraEntity _datEntL3 = (TetsucabraEntity)entity;
                     if (_datEntL3.getEntityData().get(TetsucabraEntity.DATA_tetsuattack)) {
                        var10000 = true;
                        break label304;
                     }
                  }

                  var10000 = false;
               }

               if (!var10000) {
                  entity.getPersistentData().putDouble("TetsucabraAttackTimer", entity.getPersistentData().getDouble("TetsucabraAttackTimer") - 1.0D);
               }
            }

            if (entity.getPersistentData().getDouble("TetsucabraAttackTimer") == 0.0D) {
               label325: {
                  if (entity instanceof LivingEntity) {
                     LivingEntity _livEnt7 = (LivingEntity)entity;
                     if (_livEnt7.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                        break label325;
                     }
                  }

                  boolean var50;
                  label295: {
                     if (entity instanceof TetsucabraEntity) {
                        TetsucabraEntity _datEntL8 = (TetsucabraEntity)entity;
                        if (_datEntL8.getEntityData().get(TetsucabraEntity.DATA_tetsuroar)) {
                           var50 = true;
                           break label295;
                        }
                     }

                     var50 = false;
                  }

                  if (!var50) {
                     label289: {
                        if (entity instanceof TetsucabraEntity) {
                           TetsucabraEntity _datEntL9 = (TetsucabraEntity)entity;
                           if (_datEntL9.getEntityData().get(TetsucabraEntity.DATA_tetsuWA)) {
                              var50 = true;
                              break label289;
                           }
                        }

                        var50 = false;
                     }

                     if (!var50 && entity instanceof TetsucabraEntity) {
                        TetsucabraEntity _datEntSetL = (TetsucabraEntity)entity;
                        _datEntSetL.getEntityData().set(TetsucabraEntity.DATA_tetsuattack, true);
                     }
                  }
               }
            }

            if (entity.getPersistentData().getDouble("TetsucabraWATimer") == 0.0D) {
               entity.getPersistentData().putDouble("TetsucabraWATimer", 240.0D);
            } else {
               entity.getPersistentData().putDouble("TetsucabraWATimer", entity.getPersistentData().getDouble("TetsucabraWATimer") - 1.0D);
            }

            if (entity.getPersistentData().getDouble("TetsucabraWATimer") == 0.0D) {
               label327: {
                  if (entity instanceof LivingEntity) {
                     LivingEntity _livEnt16 = (LivingEntity)entity;
                     if (_livEnt16.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                        break label327;
                     }
                  }

                  boolean var52;
                  label275: {
                     if (entity instanceof TetsucabraEntity) {
                        TetsucabraEntity _datEntL17 = (TetsucabraEntity)entity;
                        if (_datEntL17.getEntityData().get(TetsucabraEntity.DATA_tetsuroar)) {
                           var52 = true;
                           break label275;
                        }
                     }

                     var52 = false;
                  }

                  if (!var52) {
                     label269: {
                        if (entity instanceof TetsucabraEntity) {
                           TetsucabraEntity _datEntL18 = (TetsucabraEntity)entity;
                           if (_datEntL18.getEntityData().get(TetsucabraEntity.DATA_tetsuattack)) {
                              var52 = true;
                              break label269;
                           }
                        }

                        var52 = false;
                     }

                     if (var52) {
                        if (entity instanceof TetsucabraEntity) {
                           TetsucabraEntity _datEntSetL = (TetsucabraEntity)entity;
                           _datEntSetL.getEntityData().set(TetsucabraEntity.DATA_tetsuWA, true);
                        }

                        if (entity instanceof TetsucabraEntity) {
                           TetsucabraEntity _datEntSetL = (TetsucabraEntity)entity;
                           _datEntSetL.getEntityData().set(TetsucabraEntity.DATA_tetsuattack, false);
                        }

                        entity.getPersistentData().putDouble("TetsucabraAttackTimer", 50.0D /* GROID: was 110.0 */);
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

            label257: {
               if (entity instanceof LivingEntity) {
                  LivingEntity _livEnt23 = (LivingEntity)entity;
                  if (_livEnt23.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                     entity.setDeltaMovement(new Vec3(0.0D, 0.0D, 0.0D));
                     if (entity instanceof TetsucabraEntity) {
                        ((TetsucabraEntity)entity).setAnimation("sleep");
                     }
                     break label257;
                  }
               }

               if (((TetsucabraEntity)entity).animationprocedure.equals("sleep") && entity instanceof TetsucabraEntity) {
                  ((TetsucabraEntity)entity).setAnimation("empty");
               }
            }

            float var54;
            if (entity instanceof LivingEntity) {
               LivingEntity _livEnt = (LivingEntity)entity;
               var54 = _livEnt.getHealth();
            } else {
               var54 = -1.0F;
            }

            if (var54 < 125.0F) {
               if (entity instanceof TetsucabraEntity) {
                  TetsucabraEntity _datEntSetL = (TetsucabraEntity)entity;
                  _datEntSetL.getEntityData().set(TetsucabraEntity.DATA_tetsurage, true);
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

               if (entity instanceof LivingEntity) {
                  LivingEntity _entity = (LivingEntity)entity;
                  if (!_entity.level().isClientSide()) {
                     _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 99999, 1, false, false));
                  }
               }

               if (entity instanceof TetsucabraEntity) {
                  TetsucabraEntity animatable = (TetsucabraEntity)entity;
                  animatable.setTexture("tetsucabrarageremastertexture");
               }
            } else if (entity instanceof TetsucabraEntity) {
               TetsucabraEntity _datEntSetL = (TetsucabraEntity)entity;
               _datEntSetL.getEntityData().set(TetsucabraEntity.DATA_tetsurage, false);
            }

            if (entity instanceof LivingEntity) {
               LivingEntity _livEnt35 = (LivingEntity)entity;
               if (_livEnt35.hasEffect((MobEffect)M3hMobEffects.INFURIATED.get()) && entity instanceof TetsucabraEntity) {
                  EntityDataAccessor var10001;
                  int var10002;
                  label249: {
                     TetsucabraEntity _datEntSetI = (TetsucabraEntity)entity;
                     var55 = _datEntSetI.getEntityData();
                     var10001 = TetsucabraEntity.DATA_tetsustrength;
                     if (entity instanceof LivingEntity) {
                        LivingEntity _livEnt = (LivingEntity)entity;
                        if (_livEnt.hasEffect((MobEffect)M3hMobEffects.INFURIATED.get())) {
                           var10002 = _livEnt.getEffect((MobEffect)M3hMobEffects.INFURIATED.get()).getAmplifier();
                           break label249;
                        }
                     }

                     var10002 = 0;
                  }

                  var55.set(var10001, var10002 + 3);
               }
            }

            label319: {
               if (entity instanceof Mob) {
                  Mob _mobEnt38 = (Mob)entity;
                  if (_mobEnt38.isAggressive()) {
                     if (entity.getPersistentData().getDouble("tetsutheme") == 0.0D) {
                        entity.getPersistentData().putDouble("tetsutheme", 4380.0D);
                        if (entity instanceof TetsucabraEntity) {
                           TetsucabraEntity _datEntSetL = (TetsucabraEntity)entity;
                           _datEntSetL.getEntityData().set(TetsucabraEntity.DATA_tetsutheme, true);
                        }
                     } else {
                        entity.getPersistentData().putDouble("tetsutheme", entity.getPersistentData().getDouble("tetsutheme") - 1.0D);
                     }

                     label225: {
                        if (entity instanceof TetsucabraEntity) {
                           TetsucabraEntity _datEntL54 = (TetsucabraEntity)entity;
                           if (_datEntL54.getEntityData().get(TetsucabraEntity.DATA_tetsutheme)) {
                              var57 = true;
                              break label225;
                           }
                        }

                        var57 = false;
                     }

                     if (!var57) {
                        break label319;
                     }

                     label219: {
                        if (entity instanceof TetsucabraEntity) {
                           TetsucabraEntity _datEntL55 = (TetsucabraEntity)entity;
                           if (_datEntL55.getEntityData().get(TetsucabraEntity.DATA_themeless)) {
                              var58 = true;
                              break label219;
                           }
                        }

                        var58 = false;
                     }

                     if (!var58) {
                        if (entity instanceof TetsucabraEntity) {
                           TetsucabraEntity _datEntSetL = (TetsucabraEntity)entity;
                           _datEntSetL.getEntityData().set(TetsucabraEntity.DATA_tetsutheme, false);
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
                     break label319;
                  }
               }

               entity.getPersistentData().putDouble("tetsutheme", 0.0D);
               entity.getPersistentData().putDouble("TetsucabraAttackTimer", 50.0D /* GROID: was 110.0 */);
               entity.getPersistentData().putDouble("TetsucabraWATimer", 240.0D);
               entity.getPersistentData().putDouble("TetsucabraLeapTimer", 90.0D /* GROID: was 200.0 */);
               entity.getPersistentData().putDouble("TetsucabraLeapTimerATK", 1.0D);
               if (entity instanceof LivingEntity) {
                  LivingEntity _entity = (LivingEntity)entity;
                  if (!_entity.level().isClientSide()) {
                     _entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20, 254, false, false));
                  }
               }

               if (entity instanceof TetsucabraEntity) {
                  TetsucabraEntity _datEntSetL = (TetsucabraEntity)entity;
                  _datEntSetL.getEntityData().set(TetsucabraEntity.DATA_tetsutheme, true);
               }

               label233: {
                  if (entity instanceof TetsucabraEntity) {
                     TetsucabraEntity _datEntL46 = (TetsucabraEntity)entity;
                     if (_datEntL46.getEntityData().get(TetsucabraEntity.DATA_themeless)) {
                        var56 = true;
                        break label233;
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

            label206: {
               if (entity instanceof TetsucabraEntity) {
                  TetsucabraEntity _datEntL59 = (TetsucabraEntity)entity;
                  if (_datEntL59.getEntityData().get(TetsucabraEntity.DATA_tetsuroarparticles)) {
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
                     _level.sendParticles(ParticleTypes.SPIT, x, y, z, 3, 0.8D, 0.8D, 0.8D, 1.0D);
                  }

                  if (world instanceof ServerLevel) {
                     ServerLevel _level = (ServerLevel)world;
                     _level.sendParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, x, y, z, 3, 0.8D, 0.0D, 0.8D, 1.0D);
                  }
               }
            }

            if (entity instanceof LivingEntity) {
               LivingEntity _livEnt62 = (LivingEntity)entity;
               if (_livEnt62.hasEffect((MobEffect)M3hMobEffects.THEMELESS.get()) && entity instanceof TetsucabraEntity) {
                  TetsucabraEntity _datEntSetL = (TetsucabraEntity)entity;
                  _datEntSetL.getEntityData().set(TetsucabraEntity.DATA_themeless, true);
               }
            }
         }

      }
   }
}
