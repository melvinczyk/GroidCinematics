package com.groid.cinematics.added.unnamed.procedures;

import com.groid.cinematics.added.unnamed.UmCombat;
import com.groid.cinematics.added.unnamed.entity.GreatGirrosEntity;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.LevelAccessor;

public class GreatGirrosTickUpdateProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         double choose = 0.0D;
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

         if (var10000 != null && entity instanceof GreatGirrosEntity) {
            GreatGirrosEntity _datEntSetI = (GreatGirrosEntity)entity;
            SynchedEntityData var30 = _datEntSetI.getEntityData();
            EntityDataAccessor var10001 = GreatGirrosEntity.DATA_chooseSkill;
            int var10002;
            if (entity instanceof GreatGirrosEntity) {
               GreatGirrosEntity _datEntI = (GreatGirrosEntity)entity;
               var10002 = _datEntI.getEntityData().get(GreatGirrosEntity.DATA_chooseSkill);
            } else {
               var10002 = 0;
            }

            var30.set(var10001, var10002 + 1);
         }

         int var31;
         if (entity instanceof GreatGirrosEntity) {
            GreatGirrosEntity _datEntI = (GreatGirrosEntity)entity;
            var31 = _datEntI.getEntityData().get(GreatGirrosEntity.DATA_chooseSkill);
         } else {
            var31 = 0;
         }

         if (var31 == 35) {
            LivingEntity var32;
            if (entity instanceof Mob) {
               Mob _mobEnt = (Mob)entity;
               var32 = _mobEnt.getTarget();
            } else {
               var32 = null;
            }

            float var33;
            if (var32 != null) {
               LivingEntity var41;
               if (entity instanceof Mob) {
                  Mob _mobEnt = (Mob)entity;
                  var41 = _mobEnt.getTarget();
               } else {
                  var41 = null;
               }

               var33 = entity.distanceTo(var41);
            } else {
               var33 = -1.0F;
            }

            if (var33 <= 12.0F) {
               GreatGirrosChooseSkillProcedure.execute(world, x, y, z, entity);
            }
         } else {
            if (entity instanceof GreatGirrosEntity) {
               GreatGirrosEntity _datEntI = (GreatGirrosEntity)entity;
               var31 = _datEntI.getEntityData().get(GreatGirrosEntity.DATA_chooseSkill);
            } else {
               var31 = 0;
            }

            if (var31 == 125 && entity instanceof GreatGirrosEntity) {
               GreatGirrosEntity _datEntSetI = (GreatGirrosEntity)entity;
               _datEntSetI.getEntityData().set(GreatGirrosEntity.DATA_chooseSkill, 0);
            }
         }

         label157: {
            if (entity instanceof GreatGirrosEntity) {
               GreatGirrosEntity _datEntL11 = (GreatGirrosEntity)entity;
               if (_datEntL11.getEntityData().get(GreatGirrosEntity.DATA_headRamTrue)) {
                  var31 = 1;
                  break label157;
               }
            }

            var31 = 0;
         }

         if (var31 != 0) {
            GreatGirrosHeadRamHitboxProcedure.execute(world, x, y, z, entity);
         }

         if (entity.getDisplayName().getString().equals("Joly") && entity instanceof GreatGirrosEntity) {
            GreatGirrosEntity animatable = (GreatGirrosEntity)entity;
            animatable.setTexture("festive_great_girros");
         }

         label149: {
            if (entity instanceof GreatGirrosEntity) {
               GreatGirrosEntity _datEntL14 = (GreatGirrosEntity)entity;
               if (_datEntL14.getEntityData().get(GreatGirrosEntity.DATA_sleep)) {
                  var31 = 1;
                  break label149;
               }
            }

            var31 = 0;
         }

         label168: {
            if (var31 != 0) {
               LivingEntity var37;
               if (entity instanceof Mob) {
                  Mob _mobEnt = (Mob)entity;
                  var37 = _mobEnt.getTarget();
               } else {
                  var37 = null;
               }

               if (var37 != null) {
                  if (entity instanceof GreatGirrosEntity) {
                     GreatGirrosEntity _datEntSetL = (GreatGirrosEntity)entity;
                     _datEntSetL.getEntityData().set(GreatGirrosEntity.DATA_sleep, false);
                  }

                  if (entity instanceof GreatGirrosEntity) {
                     ((GreatGirrosEntity)entity).setAnimation("empty");
                  }
                  break label168;
               }
            }

            label138: {
               if (entity instanceof GreatGirrosEntity) {
                  GreatGirrosEntity _datEntL19 = (GreatGirrosEntity)entity;
                  if (_datEntL19.getEntityData().get(GreatGirrosEntity.DATA_sleep)) {
                     var31 = 1;
                     break label138;
                  }
               }

               var31 = 0;
            }

            if (var31 != 0) {
               if (entity instanceof LivingEntity) {
                  LivingEntity _entity = (LivingEntity)entity;
                  if (!_entity.level().isClientSide()) {
                     _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, UmCombat.beat(10), 19, false, false));
                  }
               }

               if (entity instanceof GreatGirrosEntity) {
                  ((GreatGirrosEntity)entity).setAnimation("animation.great_girros.sleep");
               }
            }
         }

         label133: {
            if (entity instanceof GreatGirrosEntity) {
               GreatGirrosEntity _datEntL22 = (GreatGirrosEntity)entity;
               if (_datEntL22.getEntityData().get(GreatGirrosEntity.DATA_isAlbino)) {
                  var31 = 1;
                  break label133;
               }
            }

            var31 = 0;
         }

         if (var31 != 0) {
            if (entity instanceof GreatGirrosEntity) {
               GreatGirrosEntity animatable = (GreatGirrosEntity)entity;
               animatable.setTexture("albino_great_girros");
            }
         } else {
            label126: {
               if (entity instanceof GreatGirrosEntity) {
                  GreatGirrosEntity _datEntL24 = (GreatGirrosEntity)entity;
                  if (_datEntL24.getEntityData().get(GreatGirrosEntity.DATA_isMelanistic)) {
                     var31 = 1;
                     break label126;
                  }
               }

               var31 = 0;
            }

            if ((var31 != 0) && entity instanceof GreatGirrosEntity) {
               GreatGirrosEntity animatable = (GreatGirrosEntity)entity;
               animatable.setTexture("melanistic_great_girros");
            }
         }

      }
   }
}
