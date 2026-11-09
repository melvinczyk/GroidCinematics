package com.groid.cinematics.added.m3h.procedures;

import net.minecraft.network.syncher.SynchedEntityData;
import java.util.Comparator;
import com.groid.cinematics.added.m3h.entity.ZamtriosEntity;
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

public class ZamtriosTimerProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      boolean var58;   // GROID: the decompiler left out its declaration
      boolean var57;   // GROID: the decompiler left out its declaration
      boolean var56;   // GROID: the decompiler left out its declaration
      boolean var55;   // GROID: the decompiler left out its declaration
      SynchedEntityData var54;   // GROID: the decompiler left out its declaration
      if (entity != null) {
         if (!world.isClientSide()) {
            if (entity.getPersistentData().getDouble("ZamtriosAttackTimer") == 0.0D) {
               entity.getPersistentData().putDouble("ZamtriosAttackTimer", 45.0D /* GROID: was 100.0 */);
            } else {
               boolean var10000;
               label299: {
                  if (entity instanceof ZamtriosEntity) {
                     ZamtriosEntity _datEntL3 = (ZamtriosEntity)entity;
                     if (_datEntL3.getEntityData().get(ZamtriosEntity.DATA_zamattacks)) {
                        var10000 = true;
                        break label299;
                     }
                  }

                  var10000 = false;
               }

               if (!var10000) {
                  entity.getPersistentData().putDouble("ZamtriosAttackTimer", entity.getPersistentData().getDouble("ZamtriosAttackTimer") - 1.0D);
               }
            }

            if (entity.getPersistentData().getDouble("ZamtriosAttackTimer") == 0.0D) {
               label319: {
                  if (entity instanceof LivingEntity) {
                     LivingEntity _livEnt7 = (LivingEntity)entity;
                     if (_livEnt7.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                        break label319;
                     }
                  }

                  boolean var49;
                  label290: {
                     if (entity instanceof ZamtriosEntity) {
                        ZamtriosEntity _datEntL8 = (ZamtriosEntity)entity;
                        if (_datEntL8.getEntityData().get(ZamtriosEntity.DATA_zamroar)) {
                           var49 = true;
                           break label290;
                        }
                     }

                     var49 = false;
                  }

                  if (!var49) {
                     label284: {
                        if (entity instanceof ZamtriosEntity) {
                           ZamtriosEntity _datEntL9 = (ZamtriosEntity)entity;
                           if (_datEntL9.getEntityData().get(ZamtriosEntity.DATA_zamWA)) {
                              var49 = true;
                              break label284;
                           }
                        }

                        var49 = false;
                     }

                     if (!var49 && entity instanceof ZamtriosEntity) {
                        ZamtriosEntity _datEntSetL = (ZamtriosEntity)entity;
                        _datEntSetL.getEntityData().set(ZamtriosEntity.DATA_zamattacks, true);
                     }
                  }
               }
            }

            if (entity.getPersistentData().getDouble("ZamtriosWATimer") == 0.0D) {
               entity.getPersistentData().putDouble("ZamtriosWATimer", 220.0D);
            } else {
               entity.getPersistentData().putDouble("ZamtriosWATimer", entity.getPersistentData().getDouble("ZamtriosWATimer") - 1.0D);
            }

            if (entity.getPersistentData().getDouble("ZamtriosWATimer") == 0.0D) {
               label321: {
                  if (entity instanceof LivingEntity) {
                     LivingEntity _livEnt16 = (LivingEntity)entity;
                     if (_livEnt16.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                        break label321;
                     }
                  }

                  boolean var51;
                  label270: {
                     if (entity instanceof ZamtriosEntity) {
                        ZamtriosEntity _datEntL17 = (ZamtriosEntity)entity;
                        if (_datEntL17.getEntityData().get(ZamtriosEntity.DATA_zamroar)) {
                           var51 = true;
                           break label270;
                        }
                     }

                     var51 = false;
                  }

                  if (!var51) {
                     label264: {
                        if (entity instanceof ZamtriosEntity) {
                           ZamtriosEntity _datEntL18 = (ZamtriosEntity)entity;
                           if (_datEntL18.getEntityData().get(ZamtriosEntity.DATA_zamattacks)) {
                              var51 = true;
                              break label264;
                           }
                        }

                        var51 = false;
                     }

                     if (var51) {
                        if (entity instanceof ZamtriosEntity) {
                           ZamtriosEntity _datEntSetL = (ZamtriosEntity)entity;
                           _datEntSetL.getEntityData().set(ZamtriosEntity.DATA_zamWA, true);
                        }

                        if (entity instanceof ZamtriosEntity) {
                           ZamtriosEntity _datEntSetL = (ZamtriosEntity)entity;
                           _datEntSetL.getEntityData().set(ZamtriosEntity.DATA_zamattacks, false);
                        }

                        entity.getPersistentData().putDouble("ZamtriosAttackTimer", 45.0D /* GROID: was 100.0 */);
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

            label252: {
               if (entity instanceof LivingEntity) {
                  LivingEntity _livEnt23 = (LivingEntity)entity;
                  if (_livEnt23.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                     entity.setDeltaMovement(new Vec3(0.0D, 0.0D, 0.0D));
                     if (entity instanceof ZamtriosEntity) {
                        ((ZamtriosEntity)entity).setAnimation("sleep");
                     }
                     break label252;
                  }
               }

               if (((ZamtriosEntity)entity).animationprocedure.equals("sleep") && entity instanceof ZamtriosEntity) {
                  ((ZamtriosEntity)entity).setAnimation("empty");
               }
            }

            float var53;
            if (entity instanceof LivingEntity) {
               LivingEntity _livEnt = (LivingEntity)entity;
               var53 = _livEnt.getHealth();
            } else {
               var53 = -1.0F;
            }

            if (var53 < 225.0F) {
               if (entity instanceof ZamtriosEntity) {
                  ZamtriosEntity _datEntSetL = (ZamtriosEntity)entity;
                  _datEntSetL.getEntityData().set(ZamtriosEntity.DATA_zamrage, true);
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
                     _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 99999, 1, false, false));
                  }
               }

               if (entity instanceof LivingEntity) {
                  LivingEntity _entity = (LivingEntity)entity;
                  if (!_entity.level().isClientSide()) {
                     _entity.addEffect(new MobEffectInstance((MobEffect)M3hMobEffects.INFURIATED.get(), 99999, 1, false, false));
                  }
               }

               if (entity instanceof ZamtriosEntity) {
                  ZamtriosEntity animatable = (ZamtriosEntity)entity;
                  animatable.setTexture("zamtriosrageremastertexture");
               }
            } else if (entity instanceof ZamtriosEntity) {
               ZamtriosEntity _datEntSetL = (ZamtriosEntity)entity;
               _datEntSetL.getEntityData().set(ZamtriosEntity.DATA_zamrage, false);
            }

            if (entity instanceof LivingEntity) {
               LivingEntity _livEnt35 = (LivingEntity)entity;
               if (_livEnt35.hasEffect((MobEffect)M3hMobEffects.INFURIATED.get()) && entity instanceof ZamtriosEntity) {
                  EntityDataAccessor var10001;
                  int var10002;
                  label244: {
                     ZamtriosEntity _datEntSetI = (ZamtriosEntity)entity;
                     var54 = _datEntSetI.getEntityData();
                     var10001 = ZamtriosEntity.DATA_zamstrength;
                     if (entity instanceof LivingEntity) {
                        LivingEntity _livEnt = (LivingEntity)entity;
                        if (_livEnt.hasEffect((MobEffect)M3hMobEffects.INFURIATED.get())) {
                           var10002 = _livEnt.getEffect((MobEffect)M3hMobEffects.INFURIATED.get()).getAmplifier();
                           break label244;
                        }
                     }

                     var10002 = 0;
                  }

                  var54.set(var10001, var10002 + 3);
               }
            }

            label314: {
               if (entity instanceof Mob) {
                  Mob _mobEnt38 = (Mob)entity;
                  if (_mobEnt38.isAggressive()) {
                     if (entity.getPersistentData().getDouble("zamtheme") == 0.0D) {
                        entity.getPersistentData().putDouble("zamtheme", 7360.0D);
                        if (entity instanceof ZamtriosEntity) {
                           ZamtriosEntity _datEntSetL = (ZamtriosEntity)entity;
                           _datEntSetL.getEntityData().set(ZamtriosEntity.DATA_zamtheme, true);
                        }
                     } else {
                        entity.getPersistentData().putDouble("zamtheme", entity.getPersistentData().getDouble("zamtheme") - 1.0D);
                     }

                     label220: {
                        if (entity instanceof ZamtriosEntity) {
                           ZamtriosEntity _datEntL53 = (ZamtriosEntity)entity;
                           if (_datEntL53.getEntityData().get(ZamtriosEntity.DATA_themeless)) {
                              var56 = true;
                              break label220;
                           }
                        }

                        var56 = false;
                     }

                     if (var56) {
                        break label314;
                     }

                     label214: {
                        if (entity instanceof ZamtriosEntity) {
                           ZamtriosEntity _datEntL54 = (ZamtriosEntity)entity;
                           if (_datEntL54.getEntityData().get(ZamtriosEntity.DATA_zamtheme)) {
                              var57 = true;
                              break label214;
                           }
                        }

                        var57 = false;
                     }

                     if (var57) {
                        if (entity instanceof ZamtriosEntity) {
                           ZamtriosEntity _datEntSetL = (ZamtriosEntity)entity;
                           _datEntSetL.getEntityData().set(ZamtriosEntity.DATA_zamtheme, false);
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
                     break label314;
                  }
               }

               entity.getPersistentData().putDouble("zamtheme", 0.0D);
               entity.getPersistentData().putDouble("ZamtriosAttackTimer", 45.0D /* GROID: was 100.0 */);
               entity.getPersistentData().putDouble("ZamtriosLeapTimer", 27.0D /* GROID: was 60.0 */);
               entity.getPersistentData().putDouble("ZamtriosLeapTimerATK", 1.0D);   // GROID: missing in the original (its siblings all reset it): its first leap overwrote its roar
               entity.getPersistentData().putDouble("ZamtriosWATimer", 220.0D);
               if (entity instanceof LivingEntity) {
                  LivingEntity _entity = (LivingEntity)entity;
                  if (!_entity.level().isClientSide()) {
                     _entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20, 254, false, false));
                  }
               }

               if (entity instanceof ZamtriosEntity) {
                  ZamtriosEntity _datEntSetL = (ZamtriosEntity)entity;
                  _datEntSetL.getEntityData().set(ZamtriosEntity.DATA_zamtheme, true);
               }

               label228: {
                  if (entity instanceof ZamtriosEntity) {
                     ZamtriosEntity _datEntL45 = (ZamtriosEntity)entity;
                     if (_datEntL45.getEntityData().get(ZamtriosEntity.DATA_themeless)) {
                        var55 = true;
                        break label228;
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
               LivingEntity _livEnt58 = (LivingEntity)entity;
               if (_livEnt58.hasEffect((MobEffect)M3hMobEffects.THEMELESS.get()) && entity instanceof ZamtriosEntity) {
                  ZamtriosEntity _datEntSetL = (ZamtriosEntity)entity;
                  _datEntSetL.getEntityData().set(ZamtriosEntity.DATA_themeless, true);
               }
            }

            label200: {
               if (entity instanceof ZamtriosEntity) {
                  ZamtriosEntity _datEntL60 = (ZamtriosEntity)entity;
                  if (_datEntL60.getEntityData().get(ZamtriosEntity.DATA_zamroarparticles)) {
                     var58 = true;
                     break label200;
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
         }

      }
   }
}
