package com.groid.cinematics.added.unnamed.procedures;

import com.groid.cinematics.added.unnamed.UmCombat;
import com.groid.cinematics.added.unnamed.entity.ZinogreEntity;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.LevelAccessor;

public class ZinogreTickUpdateProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         double choose = 0.0D;
         double enrageChances = 0.0D;
         LivingEntity var10000;
         if (entity instanceof Mob) {
            Mob _mobEnt = (Mob)entity;
            var10000 = _mobEnt.getTarget();
         } else {
            var10000 = null;
         }

         if (var10000 != null && entity instanceof ZinogreEntity) {
            ZinogreEntity _datEntSetI = (ZinogreEntity)entity;
            SynchedEntityData var40 = _datEntSetI.getEntityData();
            EntityDataAccessor var10001 = ZinogreEntity.DATA_chooseSkill;
            int var10002;
            if (entity instanceof ZinogreEntity) {
               ZinogreEntity _datEntI = (ZinogreEntity)entity;
               var10002 = _datEntI.getEntityData().get(ZinogreEntity.DATA_chooseSkill);
            } else {
               var10002 = 0;
            }

            var40.set(var10001, var10002 + 1);
         }

         if (entity.isInWater() && entity instanceof LivingEntity) {
            LivingEntity _entity = (LivingEntity)entity;
            if (!_entity.level().isClientSide()) {
               _entity.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 20, 2, false, false));
            }
         }

         int var41;
         if (entity instanceof ZinogreEntity) {
            ZinogreEntity _datEntI = (ZinogreEntity)entity;
            var41 = _datEntI.getEntityData().get(ZinogreEntity.DATA_enragedDuration);
         } else {
            var41 = 0;
         }

         if (var41 <= 0) {
            if (entity instanceof ZinogreEntity) {
               ZinogreEntity _datEntSetL = (ZinogreEntity)entity;
               _datEntSetL.getEntityData().set(ZinogreEntity.DATA_enragedIsTrue, false);
            }

            if (entity instanceof ZinogreEntity) {
               ZinogreEntity _datEntSetL = (ZinogreEntity)entity;
               _datEntSetL.getEntityData().set(ZinogreEntity.DATA_isEnraged, false);
            }

            if (entity instanceof ZinogreEntity) {
               ZinogreEntity animatable = (ZinogreEntity)entity;
               animatable.setTexture("zinogre");
            }
         } else {
            if (entity instanceof ZinogreEntity) {
               ZinogreEntity _datEntI = (ZinogreEntity)entity;
               var41 = _datEntI.getEntityData().get(ZinogreEntity.DATA_enragedDuration);
            } else {
               var41 = 0;
            }

            if (var41 > 0) {
               if (entity instanceof ZinogreEntity) {
                  ZinogreEntity _datEntSetL = (ZinogreEntity)entity;
                  _datEntSetL.getEntityData().set(ZinogreEntity.DATA_enragedIsTrue, true);
               }

               if (entity instanceof ZinogreEntity) {
                  ZinogreEntity _datEntSetL = (ZinogreEntity)entity;
                  _datEntSetL.getEntityData().set(ZinogreEntity.DATA_isEnraged, true);
               }

               if (entity instanceof ZinogreEntity) {
                  ZinogreEntity _datEntSetI = (ZinogreEntity)entity;
                  SynchedEntityData var43 = _datEntSetI.getEntityData();
                  EntityDataAccessor var53 = ZinogreEntity.DATA_enragedDuration;
                  int var55;
                  if (entity instanceof ZinogreEntity) {
                     ZinogreEntity _datEntI = (ZinogreEntity)entity;
                     var55 = _datEntI.getEntityData().get(ZinogreEntity.DATA_enragedDuration);
                  } else {
                     var55 = 0;
                  }

                  var43.set(var53, var55 - 1);
               }
            }
         }

         if (entity instanceof ZinogreEntity) {
            ZinogreEntity _datEntI = (ZinogreEntity)entity;
            var41 = _datEntI.getEntityData().get(ZinogreEntity.DATA_chooseSkill);
         } else {
            var41 = 0;
         }

         if (var41 == 35) {
            label190: {
               if (entity instanceof ZinogreEntity) {
                  ZinogreEntity _datEntL16 = (ZinogreEntity)entity;
                  if (_datEntL16.getEntityData().get(ZinogreEntity.DATA_midSkill)) {
                     var41 = 1;
                     break label190;
                  }
               }

               var41 = 0;
            }

            if ((var41 == 0)) {
               LivingEntity var46;
               if (entity instanceof Mob) {
                  Mob _mobEnt = (Mob)entity;
                  var46 = _mobEnt.getTarget();
               } else {
                  var46 = null;
               }

               float var47;
               if (var46 != null) {
                  LivingEntity var54;
                  if (entity instanceof Mob) {
                     Mob _mobEnt = (Mob)entity;
                     var54 = _mobEnt.getTarget();
                  } else {
                     var54 = null;
                  }

                  var47 = entity.distanceTo(var54);
               } else {
                  var47 = -1.0F;
               }

               if (var47 <= 9.0F) {
                  ZinogreChooseRandomSkillProcedure.execute(world, x, y, z, entity);
               }
            }
         } else {
            if (entity instanceof ZinogreEntity) {
               ZinogreEntity _datEntI = (ZinogreEntity)entity;
               var41 = _datEntI.getEntityData().get(ZinogreEntity.DATA_chooseSkill);
            } else {
               var41 = 0;
            }

            if (var41 == 100 && entity instanceof ZinogreEntity) {
               ZinogreEntity _datEntSetI = (ZinogreEntity)entity;
               _datEntSetI.getEntityData().set(ZinogreEntity.DATA_chooseSkill, 0);
            }
         }

         label185: {
            if (entity instanceof ZinogreEntity) {
               ZinogreEntity _datEntL21 = (ZinogreEntity)entity;
               if (_datEntL21.getEntityData().get(ZinogreEntity.DATA_enragedIsTrue)) {
                  var41 = 1;
                  break label185;
               }
            }

            var41 = 0;
         }

         if (var41 != 0) {
            if (entity instanceof LivingEntity) {
               LivingEntity _entity = (LivingEntity)entity;
               if (!_entity.level().isClientSide()) {
                  _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 10, 1, false, false));
               }
            }

            if (entity instanceof LivingEntity) {
               LivingEntity _entity = (LivingEntity)entity;
               if (!_entity.level().isClientSide()) {
                  _entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 10, 1, false, false));
               }
            }

            if (entity instanceof LivingEntity) {
               LivingEntity _entity = (LivingEntity)entity;
               if (!_entity.level().isClientSide()) {
                  _entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 10, 0, false, false));
               }
            }
         }

         label179: {
            if (entity instanceof ZinogreEntity) {
               ZinogreEntity _datEntL25 = (ZinogreEntity)entity;
               if (_datEntL25.getEntityData().get(ZinogreEntity.DATA_sleep)) {
                  var41 = 1;
                  break label179;
               }
            }

            var41 = 0;
         }

         if (var41 != 0) {
            LivingEntity var51;
            if (entity instanceof Mob) {
               Mob _mobEnt = (Mob)entity;
               var51 = _mobEnt.getTarget();
            } else {
               var51 = null;
            }

            if (var51 != null) {
               if (entity instanceof ZinogreEntity) {
                  ZinogreEntity _datEntSetL = (ZinogreEntity)entity;
                  _datEntSetL.getEntityData().set(ZinogreEntity.DATA_sleep, false);
               }

               if (entity instanceof ZinogreEntity) {
                  ((ZinogreEntity)entity).setAnimation("empty");
               }

               return;
            }
         }

         label168: {
            if (entity instanceof ZinogreEntity) {
               ZinogreEntity _datEntL30 = (ZinogreEntity)entity;
               if (_datEntL30.getEntityData().get(ZinogreEntity.DATA_sleep)) {
                  var41 = 1;
                  break label168;
               }
            }

            var41 = 0;
         }

         if (var41 != 0) {
            if (entity instanceof LivingEntity) {
               LivingEntity _entity = (LivingEntity)entity;
               if (!_entity.level().isClientSide()) {
                  _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, UmCombat.beat(10), 19, false, false));
               }
            }

            if (entity instanceof ZinogreEntity) {
               ((ZinogreEntity)entity).setAnimation("animation.zinogre.sleep");
            }
         }

      }
   }
}
