package com.groid.cinematics.added.m3h.procedures;

import net.minecraft.network.syncher.SynchedEntityData;
import java.util.Comparator;
import com.groid.cinematics.added.m3h.entity.UragaanEntity;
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

public class UragaanTimerProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      boolean var59;   // GROID: the decompiler left out its declaration
      boolean var58;   // GROID: the decompiler left out its declaration
      boolean var57;   // GROID: the decompiler left out its declaration
      boolean var56;   // GROID: the decompiler left out its declaration
      SynchedEntityData var55;   // GROID: the decompiler left out its declaration
      if (entity != null) {
         if (!world.isClientSide()) {
            if (entity.getPersistentData().getDouble("UraAttackTimer") == 0.0D) {
               entity.getPersistentData().putDouble("UraAttackTimer", 52.0D /* GROID: was 115.0 */);
            } else {
               boolean var10000;
               label303: {
                  if (entity instanceof UragaanEntity) {
                     UragaanEntity _datEntL3 = (UragaanEntity)entity;
                     if (_datEntL3.getEntityData().get(UragaanEntity.DATA_uragaanattack)) {
                        var10000 = true;
                        break label303;
                     }
                  }

                  var10000 = false;
               }

               if (!var10000) {
                  entity.getPersistentData().putDouble("UraAttackTimer", entity.getPersistentData().getDouble("UraAttackTimer") - 1.0D);
               }
            }

            if (entity.getPersistentData().getDouble("UraAttackTimer") == 0.0D) {
               label323: {
                  if (entity instanceof LivingEntity) {
                     LivingEntity _livEnt7 = (LivingEntity)entity;
                     if (_livEnt7.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                        break label323;
                     }
                  }

                  boolean var50;
                  label294: {
                     if (entity instanceof UragaanEntity) {
                        UragaanEntity _datEntL8 = (UragaanEntity)entity;
                        if (_datEntL8.getEntityData().get(UragaanEntity.DATA_uragaanroar)) {
                           var50 = true;
                           break label294;
                        }
                     }

                     var50 = false;
                  }

                  if (!var50) {
                     label288: {
                        if (entity instanceof UragaanEntity) {
                           UragaanEntity _datEntL9 = (UragaanEntity)entity;
                           if (_datEntL9.getEntityData().get(UragaanEntity.DATA_uragaanWA)) {
                              var50 = true;
                              break label288;
                           }
                        }

                        var50 = false;
                     }

                     if (!var50 && entity instanceof UragaanEntity) {
                        UragaanEntity _datEntSetL = (UragaanEntity)entity;
                        _datEntSetL.getEntityData().set(UragaanEntity.DATA_uragaanattack, true);
                     }
                  }
               }
            }

            if (entity.getPersistentData().getDouble("UraWATimer") == 0.0D) {
               entity.getPersistentData().putDouble("UraWATimer", 300.0D);
            } else {
               entity.getPersistentData().putDouble("UraWATimer", entity.getPersistentData().getDouble("UraWATimer") - 1.0D);
            }

            if (entity.getPersistentData().getDouble("UraWATimer") == 0.0D) {
               label325: {
                  if (entity instanceof LivingEntity) {
                     LivingEntity _livEnt16 = (LivingEntity)entity;
                     if (_livEnt16.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                        break label325;
                     }
                  }

                  boolean var52;
                  label274: {
                     if (entity instanceof UragaanEntity) {
                        UragaanEntity _datEntL17 = (UragaanEntity)entity;
                        if (_datEntL17.getEntityData().get(UragaanEntity.DATA_uragaanroar)) {
                           var52 = true;
                           break label274;
                        }
                     }

                     var52 = false;
                  }

                  if (!var52) {
                     label268: {
                        if (entity instanceof UragaanEntity) {
                           UragaanEntity _datEntL18 = (UragaanEntity)entity;
                           if (_datEntL18.getEntityData().get(UragaanEntity.DATA_uragaanattack)) {
                              var52 = true;
                              break label268;
                           }
                        }

                        var52 = false;
                     }

                     if (var52) {
                        if (entity instanceof UragaanEntity) {
                           UragaanEntity _datEntSetL = (UragaanEntity)entity;
                           _datEntSetL.getEntityData().set(UragaanEntity.DATA_uragaanWA, true);
                        }

                        if (entity instanceof UragaanEntity) {
                           UragaanEntity _datEntSetL = (UragaanEntity)entity;
                           _datEntSetL.getEntityData().set(UragaanEntity.DATA_uragaanattack, false);
                        }

                        entity.getPersistentData().putDouble("UraAttackTimer", 52.0D /* GROID: was 115.0 */);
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

            label256: {
               if (entity instanceof LivingEntity) {
                  LivingEntity _livEnt23 = (LivingEntity)entity;
                  if (_livEnt23.hasEffect((MobEffect)M3hMobEffects.STUN.get())) {
                     entity.setDeltaMovement(new Vec3(0.0D, 0.0D, 0.0D));
                     if (entity instanceof UragaanEntity) {
                        ((UragaanEntity)entity).setAnimation("sleep");
                     }
                     break label256;
                  }
               }

               if (((UragaanEntity)entity).animationprocedure.equals("sleep") && entity instanceof UragaanEntity) {
                  ((UragaanEntity)entity).setAnimation("empty");
               }
            }

            float var54;
            if (entity instanceof LivingEntity) {
               LivingEntity _livEnt = (LivingEntity)entity;
               var54 = _livEnt.getHealth();
            } else {
               var54 = -1.0F;
            }

            if (var54 < 210.0F) {
               if (entity instanceof UragaanEntity) {
                  UragaanEntity _datEntSetL = (UragaanEntity)entity;
                  _datEntSetL.getEntityData().set(UragaanEntity.DATA_uragaanrage, true);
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
                     _entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 99999, 2, false, false));
                  }
               }

               if (entity instanceof LivingEntity) {
                  LivingEntity _entity = (LivingEntity)entity;
                  if (!_entity.level().isClientSide()) {
                     _entity.addEffect(new MobEffectInstance((MobEffect)M3hMobEffects.INFURIATED.get(), 99999, 1, false, false));
                  }
               }

               if (entity instanceof UragaanEntity) {
                  UragaanEntity animatable = (UragaanEntity)entity;
                  animatable.setTexture("uragaanrageremastertexture");
               }
            } else if (entity instanceof UragaanEntity) {
               UragaanEntity _datEntSetL = (UragaanEntity)entity;
               _datEntSetL.getEntityData().set(UragaanEntity.DATA_uragaanrage, false);
            }

            if (entity instanceof LivingEntity) {
               LivingEntity _livEnt35 = (LivingEntity)entity;
               if (_livEnt35.hasEffect((MobEffect)M3hMobEffects.INFURIATED.get()) && entity instanceof UragaanEntity) {
                  EntityDataAccessor var10001;
                  int var10002;
                  label248: {
                     UragaanEntity _datEntSetI = (UragaanEntity)entity;
                     var55 = _datEntSetI.getEntityData();
                     var10001 = UragaanEntity.DATA_uragstrength;
                     if (entity instanceof LivingEntity) {
                        LivingEntity _livEnt = (LivingEntity)entity;
                        if (_livEnt.hasEffect((MobEffect)M3hMobEffects.INFURIATED.get())) {
                           var10002 = _livEnt.getEffect((MobEffect)M3hMobEffects.INFURIATED.get()).getAmplifier();
                           break label248;
                        }
                     }

                     var10002 = 0;
                  }

                  var55.set(var10001, var10002 + 3);
               }
            }

            label318: {
               if (entity instanceof Mob) {
                  Mob _mobEnt38 = (Mob)entity;
                  if (_mobEnt38.isAggressive()) {
                     if (entity.getPersistentData().getDouble("uragtheme") == 0.0D) {
                        entity.getPersistentData().putDouble("uragtheme", 4180.0D);
                        if (entity instanceof UragaanEntity) {
                           UragaanEntity _datEntSetL = (UragaanEntity)entity;
                           _datEntSetL.getEntityData().set(UragaanEntity.DATA_uragtheme, true);
                        }
                     } else {
                        entity.getPersistentData().putDouble("uragtheme", entity.getPersistentData().getDouble("uragtheme") - 1.0D);
                     }

                     label224: {
                        if (entity instanceof UragaanEntity) {
                           UragaanEntity _datEntL54 = (UragaanEntity)entity;
                           if (_datEntL54.getEntityData().get(UragaanEntity.DATA_themeless)) {
                              var57 = true;
                              break label224;
                           }
                        }

                        var57 = false;
                     }

                     if (var57) {
                        break label318;
                     }

                     label218: {
                        if (entity instanceof UragaanEntity) {
                           UragaanEntity _datEntL55 = (UragaanEntity)entity;
                           if (_datEntL55.getEntityData().get(UragaanEntity.DATA_uragtheme)) {
                              var58 = true;
                              break label218;
                           }
                        }

                        var58 = false;
                     }

                     if (var58) {
                        if (entity instanceof UragaanEntity) {
                           UragaanEntity _datEntSetL = (UragaanEntity)entity;
                           _datEntSetL.getEntityData().set(UragaanEntity.DATA_uragtheme, false);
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

               entity.getPersistentData().putDouble("uragtheme", 0.0D);
               entity.getPersistentData().putDouble("UraAttackTimer", 52.0D /* GROID: was 115.0 */);
               entity.getPersistentData().putDouble("UraLeapTimer", 68.0D /* GROID: was 150.0 */);
               entity.getPersistentData().putDouble("UraLeapTimerATK", 1.0D);
               entity.getPersistentData().putDouble("UraWATimer", 300.0D);
               if (entity instanceof LivingEntity) {
                  LivingEntity _entity = (LivingEntity)entity;
                  if (!_entity.level().isClientSide()) {
                     _entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20, 254, false, false));
                  }
               }

               if (entity instanceof UragaanEntity) {
                  UragaanEntity _datEntSetL = (UragaanEntity)entity;
                  _datEntSetL.getEntityData().set(UragaanEntity.DATA_uragtheme, true);
               }

               label232: {
                  if (entity instanceof UragaanEntity) {
                     UragaanEntity _datEntL46 = (UragaanEntity)entity;
                     if (_datEntL46.getEntityData().get(UragaanEntity.DATA_themeless)) {
                        var56 = true;
                        break label232;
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
               if (_livEnt59.hasEffect((MobEffect)M3hMobEffects.THEMELESS.get()) && entity instanceof UragaanEntity) {
                  UragaanEntity _datEntSetL = (UragaanEntity)entity;
                  _datEntSetL.getEntityData().set(UragaanEntity.DATA_themeless, true);
               }
            }

            label204: {
               if (entity instanceof UragaanEntity) {
                  UragaanEntity _datEntL61 = (UragaanEntity)entity;
                  if (_datEntL61.getEntityData().get(UragaanEntity.DATA_uragroarparticles)) {
                     var59 = true;
                     break label204;
                  }
               }

               var59 = false;
            }

            if (var59) {
               for(int index0 = 0; index0 < 8; ++index0) {
                  if (world instanceof ServerLevel) {
                     ServerLevel _level = (ServerLevel)world;
                     _level.sendParticles(ParticleTypes.SPIT, x, y, z, 4, 0.6D, 0.6D, 0.6D, 1.0D);
                  }

                  if (world instanceof ServerLevel) {
                     ServerLevel _level = (ServerLevel)world;
                     _level.sendParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, x, y, z, 4, 1.0D, 1.0D, 1.0D, 1.0D);
                  }
               }
            }
         }

      }
   }
}
