package com.groid.cinematics.added.unnamed.procedures;

import com.groid.cinematics.added.unnamed.UmCombat;
import com.groid.cinematics.added.unnamed.entity.GreatJagrasEntity;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.LevelAccessor;

public class GreatJagrasTickUpdateProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         double choose = 0.0D;
         if (entity.getDisplayName().getString().equals("Kaiju") && entity instanceof GreatJagrasEntity) {
            GreatJagrasEntity animatable = (GreatJagrasEntity)entity;
            animatable.setTexture("kaiju_great_jagras");
         }

         LivingEntity var10000;
         if (entity instanceof Mob) {
            Mob _mobEnt = (Mob)entity;
            var10000 = _mobEnt.getTarget();
         } else {
            var10000 = null;
         }

         if (var10000 != null && entity instanceof GreatJagrasEntity) {
            GreatJagrasEntity _datEntSetI = (GreatJagrasEntity)entity;
            SynchedEntityData var25 = _datEntSetI.getEntityData();
            EntityDataAccessor var10001 = GreatJagrasEntity.DATA_chooseSkill;
            int var10002;
            if (entity instanceof GreatJagrasEntity) {
               GreatJagrasEntity _datEntI = (GreatJagrasEntity)entity;
               var10002 = _datEntI.getEntityData().get(GreatJagrasEntity.DATA_chooseSkill);
            } else {
               var10002 = 0;
            }

            var25.set(var10001, var10002 + 1);
         }

         if (entity.isInWater() && entity instanceof LivingEntity) {
            LivingEntity _entity = (LivingEntity)entity;
            if (!_entity.level().isClientSide()) {
               _entity.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 20, 2, false, false));
            }
         }

         int var26;
         if (entity instanceof GreatJagrasEntity) {
            GreatJagrasEntity _datEntI = (GreatJagrasEntity)entity;
            var26 = _datEntI.getEntityData().get(GreatJagrasEntity.DATA_chooseSkill);
         } else {
            var26 = 0;
         }

         if (var26 == 35) {
            LivingEntity var27;
            if (entity instanceof Mob) {
               Mob _mobEnt = (Mob)entity;
               var27 = _mobEnt.getTarget();
            } else {
               var27 = null;
            }

            float var28;
            if (var27 != null) {
               LivingEntity var33;
               if (entity instanceof Mob) {
                  Mob _mobEnt = (Mob)entity;
                  var33 = _mobEnt.getTarget();
               } else {
                  var33 = null;
               }

               var28 = entity.distanceTo(var33);
            } else {
               var28 = -1.0F;
            }

            if (var28 <= 6.0F) {
               GreatJagrasChooseSkillProcedure.execute(world, x, y, z, entity);
            }
         } else {
            if (entity instanceof GreatJagrasEntity) {
               GreatJagrasEntity _datEntI = (GreatJagrasEntity)entity;
               var26 = _datEntI.getEntityData().get(GreatJagrasEntity.DATA_chooseSkill);
            } else {
               var26 = 0;
            }

            if (var26 == 125 && entity instanceof GreatJagrasEntity) {
               GreatJagrasEntity _datEntSetI = (GreatJagrasEntity)entity;
               _datEntSetI.getEntityData().set(GreatJagrasEntity.DATA_chooseSkill, 0);
            }
         }

         label114: {
            if (entity instanceof GreatJagrasEntity) {
               GreatJagrasEntity _datEntL13 = (GreatJagrasEntity)entity;
               if (_datEntL13.getEntityData().get(GreatJagrasEntity.DATA_sleep)) {
                  var26 = 1;
                  break label114;
               }
            }

            var26 = 0;
         }

         if (var26 != 0) {
            LivingEntity var31;
            if (entity instanceof Mob) {
               Mob _mobEnt = (Mob)entity;
               var31 = _mobEnt.getTarget();
            } else {
               var31 = null;
            }

            if (var31 != null) {
               if (entity instanceof GreatJagrasEntity) {
                  GreatJagrasEntity _datEntSetL = (GreatJagrasEntity)entity;
                  _datEntSetL.getEntityData().set(GreatJagrasEntity.DATA_sleep, false);
               }

               if (entity instanceof GreatJagrasEntity) {
                  ((GreatJagrasEntity)entity).setAnimation("empty");
               }

               return;
            }
         }

         label103: {
            if (entity instanceof GreatJagrasEntity) {
               GreatJagrasEntity _datEntL18 = (GreatJagrasEntity)entity;
               if (_datEntL18.getEntityData().get(GreatJagrasEntity.DATA_sleep)) {
                  var26 = 1;
                  break label103;
               }
            }

            var26 = 0;
         }

         if (var26 != 0) {
            if (entity instanceof LivingEntity) {
               LivingEntity _entity = (LivingEntity)entity;
               if (!_entity.level().isClientSide()) {
                  _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, UmCombat.beat(10), 19, false, false));
               }
            }

            if (entity instanceof GreatJagrasEntity) {
               ((GreatJagrasEntity)entity).setAnimation("animation.great_jagras.sleep");
            }
         }

      }
   }
}
