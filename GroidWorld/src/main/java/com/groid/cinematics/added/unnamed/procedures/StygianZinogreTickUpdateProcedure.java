package com.groid.cinematics.added.unnamed.procedures;

import com.groid.cinematics.added.unnamed.UmCombat;
import com.groid.cinematics.added.unnamed.entity.StygianZinogreEntity;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.LevelAccessor;

public class StygianZinogreTickUpdateProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         double choose = 0.0D;
         double enrageChances = 0.0D;
         if (entity.isInWater() && entity instanceof LivingEntity) {
            LivingEntity _entity = (LivingEntity)entity;
            if (!_entity.level().isClientSide()) {
               _entity.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 20, 2, false, false));
            }
         }

         LivingEntity var10000;
         if (entity instanceof Mob) {
            Mob _mobEnt = (Mob)entity;
            var10000 = _mobEnt.getTarget();
         } else {
            var10000 = null;
         }

         if (var10000 != null && entity instanceof StygianZinogreEntity) {
            StygianZinogreEntity _datEntSetI = (StygianZinogreEntity)entity;
            SynchedEntityData var39 = _datEntSetI.getEntityData();
            EntityDataAccessor var10001 = StygianZinogreEntity.DATA_chooseSkill;
            int var10002;
            if (entity instanceof StygianZinogreEntity) {
               StygianZinogreEntity _datEntI = (StygianZinogreEntity)entity;
               var10002 = _datEntI.getEntityData().get(StygianZinogreEntity.DATA_chooseSkill);
            } else {
               var10002 = 0;
            }

            var39.set(var10001, var10002 + 1);
         }

         int var40;
         if (entity instanceof StygianZinogreEntity) {
            StygianZinogreEntity _datEntI = (StygianZinogreEntity)entity;
            var40 = _datEntI.getEntityData().get(StygianZinogreEntity.DATA_enragedDuration);
         } else {
            var40 = 0;
         }

         if (var40 <= 0) {
            if (entity instanceof StygianZinogreEntity) {
               StygianZinogreEntity _datEntSetL = (StygianZinogreEntity)entity;
               _datEntSetL.getEntityData().set(StygianZinogreEntity.DATA_enragedIsTrue, false);
            }

            if (entity instanceof StygianZinogreEntity) {
               StygianZinogreEntity _datEntSetL = (StygianZinogreEntity)entity;
               _datEntSetL.getEntityData().set(StygianZinogreEntity.DATA_isEnraged, false);
            }
         } else {
            if (entity instanceof StygianZinogreEntity) {
               StygianZinogreEntity _datEntI = (StygianZinogreEntity)entity;
               var40 = _datEntI.getEntityData().get(StygianZinogreEntity.DATA_enragedDuration);
            } else {
               var40 = 0;
            }

            if (var40 > 0) {
               if (entity instanceof StygianZinogreEntity) {
                  StygianZinogreEntity _datEntSetL = (StygianZinogreEntity)entity;
                  _datEntSetL.getEntityData().set(StygianZinogreEntity.DATA_enragedIsTrue, true);
               }

               if (entity instanceof StygianZinogreEntity) {
                  StygianZinogreEntity _datEntSetL = (StygianZinogreEntity)entity;
                  _datEntSetL.getEntityData().set(StygianZinogreEntity.DATA_isEnraged, true);
               }

               if (entity instanceof StygianZinogreEntity) {
                  StygianZinogreEntity _datEntSetI = (StygianZinogreEntity)entity;
                  SynchedEntityData var42 = _datEntSetI.getEntityData();
                  EntityDataAccessor var52 = StygianZinogreEntity.DATA_enragedDuration;
                  int var54;
                  if (entity instanceof StygianZinogreEntity) {
                     StygianZinogreEntity _datEntI = (StygianZinogreEntity)entity;
                     var54 = _datEntI.getEntityData().get(StygianZinogreEntity.DATA_enragedDuration);
                  } else {
                     var54 = 0;
                  }

                  var42.set(var52, var54 - 1);
               }
            }
         }

         if (entity instanceof StygianZinogreEntity) {
            StygianZinogreEntity _datEntI = (StygianZinogreEntity)entity;
            var40 = _datEntI.getEntityData().get(StygianZinogreEntity.DATA_chooseSkill);
         } else {
            var40 = 0;
         }

         if (var40 == 35) {
            label186: {
               if (entity instanceof StygianZinogreEntity) {
                  StygianZinogreEntity _datEntL15 = (StygianZinogreEntity)entity;
                  if (_datEntL15.getEntityData().get(StygianZinogreEntity.DATA_midSkill)) {
                     var40 = 1;
                     break label186;
                  }
               }

               var40 = 0;
            }

            if ((var40 == 0)) {
               LivingEntity var45;
               if (entity instanceof Mob) {
                  Mob _mobEnt = (Mob)entity;
                  var45 = _mobEnt.getTarget();
               } else {
                  var45 = null;
               }

               float var46;
               if (var45 != null) {
                  LivingEntity var53;
                  if (entity instanceof Mob) {
                     Mob _mobEnt = (Mob)entity;
                     var53 = _mobEnt.getTarget();
                  } else {
                     var53 = null;
                  }

                  var46 = entity.distanceTo(var53);
               } else {
                  var46 = -1.0F;
               }

               if (var46 <= 8.0F) {
                  StygianZinogreChooseRandomSkillProcedure.execute(world, x, y, z, entity);
               }
            }
         } else {
            if (entity instanceof StygianZinogreEntity) {
               StygianZinogreEntity _datEntI = (StygianZinogreEntity)entity;
               var40 = _datEntI.getEntityData().get(StygianZinogreEntity.DATA_chooseSkill);
            } else {
               var40 = 0;
            }

            if (var40 == 100 && entity instanceof StygianZinogreEntity) {
               StygianZinogreEntity _datEntSetI = (StygianZinogreEntity)entity;
               _datEntSetI.getEntityData().set(StygianZinogreEntity.DATA_chooseSkill, 0);
            }
         }

         label181: {
            if (entity instanceof StygianZinogreEntity) {
               StygianZinogreEntity _datEntL20 = (StygianZinogreEntity)entity;
               if (_datEntL20.getEntityData().get(StygianZinogreEntity.DATA_enragedIsTrue)) {
                  var40 = 1;
                  break label181;
               }
            }

            var40 = 0;
         }

         if (var40 != 0) {
            if (entity instanceof LivingEntity) {
               LivingEntity _entity = (LivingEntity)entity;
               if (!_entity.level().isClientSide()) {
                  _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 10, 0, false, false));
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

         label175: {
            if (entity instanceof StygianZinogreEntity) {
               StygianZinogreEntity _datEntL24 = (StygianZinogreEntity)entity;
               if (_datEntL24.getEntityData().get(StygianZinogreEntity.DATA_sleep)) {
                  var40 = 1;
                  break label175;
               }
            }

            var40 = 0;
         }

         if (var40 != 0) {
            LivingEntity var50;
            if (entity instanceof Mob) {
               Mob _mobEnt = (Mob)entity;
               var50 = _mobEnt.getTarget();
            } else {
               var50 = null;
            }

            if (var50 != null) {
               if (entity instanceof StygianZinogreEntity) {
                  ((StygianZinogreEntity)entity).setAnimation("empty");
               }

               if (entity instanceof StygianZinogreEntity) {
                  StygianZinogreEntity _datEntSetL = (StygianZinogreEntity)entity;
                  _datEntSetL.getEntityData().set(StygianZinogreEntity.DATA_sleep, false);
               }

               return;
            }
         }

         label164: {
            if (entity instanceof StygianZinogreEntity) {
               StygianZinogreEntity _datEntL29 = (StygianZinogreEntity)entity;
               if (_datEntL29.getEntityData().get(StygianZinogreEntity.DATA_sleep)) {
                  var40 = 1;
                  break label164;
               }
            }

            var40 = 0;
         }

         if (var40 != 0) {
            if (entity instanceof LivingEntity) {
               LivingEntity _entity = (LivingEntity)entity;
               if (!_entity.level().isClientSide()) {
                  _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, UmCombat.beat(10), 19, false, false));
               }
            }

            if (entity instanceof StygianZinogreEntity) {
               ((StygianZinogreEntity)entity).setAnimation("animation.zinogre.sleep");
            }
         }

      }
   }
}
