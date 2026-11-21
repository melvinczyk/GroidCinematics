package com.groid.cinematics.added.unnamed.procedures;

import com.groid.cinematics.added.unnamed.UmCombat;
import com.groid.cinematics.added.unnamed.entity.AnjanathEntity;
import com.groid.cinematics.added.unnamed.UmMobEffects;
import com.groid.cinematics.added.unnamed.UmParticles;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.LevelAccessor;

public class AnjanathTickUpdateProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      boolean var58;   // GROID: the decompiler left out its declaration
      boolean var57;   // GROID: the decompiler left out its declaration
      boolean var56;   // GROID: the decompiler left out its declaration
      boolean var55;   // GROID: the decompiler left out its declaration
      boolean var53;   // GROID: the decompiler left out its declaration
      if (entity != null) {
         boolean var10000;
         label325: {
            double choose = 0.0D;
            if (entity instanceof AnjanathEntity) {
               AnjanathEntity _datEntL0 = (AnjanathEntity)entity;
               if (_datEntL0.getEntityData().get(AnjanathEntity.DATA_isTempered)) {
                  var10000 = true;
                  break label325;
               }
            }

            var10000 = false;
         }

         if (var10000) {
            if (world instanceof ServerLevel) {
               ServerLevel _level = (ServerLevel)world;
               _level.sendParticles((SimpleParticleType)UmParticles.TEMPERED_SMOKE.get(), x, y, z, 15, 2.25D, 0.1D, 2.25D, 0.0D);
            }

            if (entity instanceof LivingEntity) {
               LivingEntity _entity = (LivingEntity)entity;
               if (!_entity.level().isClientSide()) {
                  _entity.addEffect(new MobEffectInstance((MobEffect)UmMobEffects.TEMPER_STATE.get(), 10, 3));
               }
            }
         }

         LivingEntity var48;
         if (entity instanceof Mob) {
            Mob _mobEnt = (Mob)entity;
            var48 = _mobEnt.getTarget();
         } else {
            var48 = null;
         }

         if (var48 != null && entity instanceof AnjanathEntity) {
            AnjanathEntity _datEntSetI = (AnjanathEntity)entity;
            SynchedEntityData var49 = _datEntSetI.getEntityData();
            EntityDataAccessor var10001 = AnjanathEntity.DATA_chooseSkill;
            int var10002;
            if (entity instanceof AnjanathEntity) {
               AnjanathEntity _datEntI = (AnjanathEntity)entity;
               var10002 = _datEntI.getEntityData().get(AnjanathEntity.DATA_chooseSkill);
            } else {
               var10002 = 0;
            }

            var49.set(var10001, var10002 + 1);
         }

         if (entity.isInWater() && entity instanceof LivingEntity) {
            LivingEntity _entity = (LivingEntity)entity;
            if (!_entity.level().isClientSide()) {
               _entity.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 20, 2, false, false));
            }
         }

         int var50;
         if (entity instanceof AnjanathEntity) {
            AnjanathEntity _datEntI = (AnjanathEntity)entity;
            var50 = _datEntI.getEntityData().get(AnjanathEntity.DATA_chooseSkill);
         } else {
            var50 = 0;
         }

         if (var50 == 35) {
            LivingEntity var51;
            if (entity instanceof Mob) {
               Mob _mobEnt = (Mob)entity;
               var51 = _mobEnt.getTarget();
            } else {
               var51 = null;
            }

            float var52;
            if (var51 != null) {
               LivingEntity var70;
               if (entity instanceof Mob) {
                  Mob _mobEnt = (Mob)entity;
                  var70 = _mobEnt.getTarget();
               } else {
                  var70 = null;
               }

               var52 = entity.distanceTo(var70);
            } else {
               var52 = -1.0F;
            }

            if (var52 <= 8.0F) {
               label330: {
                  label310: {
                     if (entity instanceof AnjanathEntity) {
                        AnjanathEntity _datEntL12 = (AnjanathEntity)entity;
                        if (_datEntL12.getEntityData().get(AnjanathEntity.DATA_enragedIsTrue)) {
                           var53 = true;
                           break label310;
                        }
                     }

                     var53 = false;
                  }

                  if (!var53) {
                     if (entity instanceof LivingEntity) {
                        LivingEntity _livEnt = (LivingEntity)entity;
                        var52 = _livEnt.getHealth();
                     } else {
                        var52 = -1.0F;
                     }

                     if (var52 < 250.0F) {
                        AnjanathRoarProcedure.execute(world, x, y, z, entity);
                        break label330;
                     }
                  }

                  label300: {
                     if (entity instanceof AnjanathEntity) {
                        AnjanathEntity _datEntL14 = (AnjanathEntity)entity;
                        if (_datEntL14.getEntityData().get(AnjanathEntity.DATA_enragedIsTrue)) {
                           var55 = true;
                           break label300;
                        }
                     }

                     var55 = false;
                  }

                  if (!var55) {
                     label293: {
                        if (entity instanceof AnjanathEntity) {
                           AnjanathEntity _datEntL15 = (AnjanathEntity)entity;
                           if (_datEntL15.getEntityData().get(AnjanathEntity.DATA_midSkill)) {
                              var56 = true;
                              break label293;
                           }
                        }

                        var56 = false;
                     }

                     if (!var56) {
                        AnjanathChooseRandomSkillProcedure.execute(world, x, y, z, entity);
                        break label330;
                     }
                  }

                  label286: {
                     if (entity instanceof AnjanathEntity) {
                        AnjanathEntity _datEntL16 = (AnjanathEntity)entity;
                        if (_datEntL16.getEntityData().get(AnjanathEntity.DATA_enragedIsTrue)) {
                           var57 = true;
                           break label286;
                        }
                     }

                     var57 = false;
                  }

                  if (var57) {
                     label280: {
                        if (entity instanceof AnjanathEntity) {
                           AnjanathEntity _datEntL17 = (AnjanathEntity)entity;
                           if (_datEntL17.getEntityData().get(AnjanathEntity.DATA_midSkill)) {
                              var58 = true;
                              break label280;
                           }
                        }

                        var58 = false;
                     }

                     if (!var58) {
                        AnjanathChooseRandomSkillProcedure.execute(world, x, y, z, entity);
                     }
                  }
               }
            }
         } else {
            if (entity instanceof AnjanathEntity) {
               AnjanathEntity _datEntI = (AnjanathEntity)entity;
               var50 = _datEntI.getEntityData().get(AnjanathEntity.DATA_chooseSkill);
            } else {
               var50 = 0;
            }

            if (var50 == 100 && entity instanceof AnjanathEntity) {
               AnjanathEntity _datEntSetI = (AnjanathEntity)entity;
               _datEntSetI.getEntityData().set(AnjanathEntity.DATA_chooseSkill, 0);
            }
         }

         label275: {
            if (entity instanceof AnjanathEntity) {
               AnjanathEntity _datEntL20 = (AnjanathEntity)entity;
               if (_datEntL20.getEntityData().get(AnjanathEntity.DATA_jawEat)) {
                  var50 = 1;
                  break label275;
               }
            }

            var50 = 0;
         }

         if (var50 != 0) {
            AnjanathJawEatHitboxProcedure.execute(world, x, y, z, entity);
         }

         label269: {
            if (entity instanceof AnjanathEntity) {
               AnjanathEntity _datEntL21 = (AnjanathEntity)entity;
               if (_datEntL21.getEntityData().get(AnjanathEntity.DATA_fireBreath)) {
                  var50 = 1;
                  break label269;
               }
            }

            var50 = 0;
         }

         if (var50 != 0) {
            AnjanathFireBreathHitboxProcedure.execute(world, x, y, z, entity);
         }

         label263: {
            if (entity instanceof AnjanathEntity) {
               AnjanathEntity _datEntL22 = (AnjanathEntity)entity;
               if (_datEntL22.getEntityData().get(AnjanathEntity.DATA_enragedIsTrue)) {
                  var50 = 1;
                  break label263;
               }
            }

            var50 = 0;
         }

         if (var50 != 0) {
            if (entity instanceof LivingEntity) {
               LivingEntity _entity = (LivingEntity)entity;
               if (!_entity.level().isClientSide()) {
                  _entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 10, 1, false, false));
               }
            }

            if (entity instanceof LivingEntity) {
               LivingEntity _entity = (LivingEntity)entity;
               if (!_entity.level().isClientSide()) {
                  _entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 10, 1, false, false));
               }
            }
         }

         if (entity.getDisplayName().getString().equals("Rudolph")) {
            if (entity instanceof AnjanathEntity) {
               AnjanathEntity animatable = (AnjanathEntity)entity;
               animatable.setTexture("festive_anjanath");
            }
         } else if (entity.getDisplayName().getString().equals("Prehistoric") && entity instanceof AnjanathEntity) {
            AnjanathEntity animatable = (AnjanathEntity)entity;
            animatable.setTexture("prehistoric_anjanath");
         }

         label255: {
            if (entity instanceof AnjanathEntity) {
               AnjanathEntity _datEntL29 = (AnjanathEntity)entity;
               if (_datEntL29.getEntityData().get(AnjanathEntity.DATA_isAlbino)) {
                  var50 = 1;
                  break label255;
               }
            }

            var50 = 0;
         }

         if (var50 != 0) {
            label237: {
               if (entity instanceof AnjanathEntity) {
                  AnjanathEntity _datEntL30 = (AnjanathEntity)entity;
                  if (_datEntL30.getEntityData().get(AnjanathEntity.DATA_enragedIsTrue)) {
                     var50 = 1;
                     break label237;
                  }
               }

               var50 = 0;
            }

            if (var50 != 0) {
               if (entity instanceof AnjanathEntity) {
                  AnjanathEntity animatable = (AnjanathEntity)entity;
                  animatable.setTexture("albino_anjanath");
               }
            } else if (entity instanceof AnjanathEntity) {
               AnjanathEntity animatable = (AnjanathEntity)entity;
               animatable.setTexture("albino_anjanath_no_nostril");
            }
         } else {
            label248: {
               if (entity instanceof AnjanathEntity) {
                  AnjanathEntity _datEntL33 = (AnjanathEntity)entity;
                  if (_datEntL33.getEntityData().get(AnjanathEntity.DATA_isMelanistic)) {
                     var50 = 1;
                     break label248;
                  }
               }

               var50 = 0;
            }

            if (var50 != 0) {
               label242: {
                  if (entity instanceof AnjanathEntity) {
                     AnjanathEntity _datEntL34 = (AnjanathEntity)entity;
                     if (_datEntL34.getEntityData().get(AnjanathEntity.DATA_enragedIsTrue)) {
                        var50 = 1;
                        break label242;
                     }
                  }

                  var50 = 0;
               }

               if (var50 != 0) {
                  if (entity instanceof AnjanathEntity) {
                     AnjanathEntity animatable = (AnjanathEntity)entity;
                     animatable.setTexture("melanistic_anjanath");
                  }
               } else if (entity instanceof AnjanathEntity) {
                  AnjanathEntity animatable = (AnjanathEntity)entity;
                  animatable.setTexture("melanistic_anjanath_no_nostril");
               }
            }
         }

         label232: {
            if (entity instanceof AnjanathEntity) {
               AnjanathEntity _datEntL37 = (AnjanathEntity)entity;
               if (_datEntL37.getEntityData().get(AnjanathEntity.DATA_sleep)) {
                  var50 = 1;
                  break label232;
               }
            }

            var50 = 0;
         }

         if (var50 != 0) {
            LivingEntity var68;
            if (entity instanceof Mob) {
               Mob _mobEnt = (Mob)entity;
               var68 = _mobEnt.getTarget();
            } else {
               var68 = null;
            }

            if (var68 != null) {
               if (entity instanceof AnjanathEntity) {
                  ((AnjanathEntity)entity).setAnimation("empty");
               }

               if (entity instanceof AnjanathEntity) {
                  AnjanathEntity _datEntSetL = (AnjanathEntity)entity;
                  _datEntSetL.getEntityData().set(AnjanathEntity.DATA_sleep, false);
               }

               return;
            }
         }

         label221: {
            if (entity instanceof AnjanathEntity) {
               AnjanathEntity _datEntL42 = (AnjanathEntity)entity;
               if (_datEntL42.getEntityData().get(AnjanathEntity.DATA_sleep)) {
                  var50 = 1;
                  break label221;
               }
            }

            var50 = 0;
         }

         if (var50 != 0) {
            if (entity instanceof LivingEntity) {
               LivingEntity _entity = (LivingEntity)entity;
               if (!_entity.level().isClientSide()) {
                  _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, UmCombat.beat(10), 19, false, false));
               }
            }

            if (entity instanceof AnjanathEntity) {
               ((AnjanathEntity)entity).setAnimation("animation.anjanath.sleep");
            }
         }

      }
   }
}
