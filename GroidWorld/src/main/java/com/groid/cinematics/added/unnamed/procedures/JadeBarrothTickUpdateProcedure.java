package com.groid.cinematics.added.unnamed.procedures;

import com.groid.cinematics.added.unnamed.UmCombat;
import com.groid.cinematics.added.unnamed.entity.JadeBarrothEntity;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.LevelAccessor;

public class JadeBarrothTickUpdateProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         if (entity.isInWater() && entity instanceof LivingEntity) {
            LivingEntity _entity = (LivingEntity)entity;
            if (!_entity.level().isClientSide()) {
               _entity.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 20, 0, false, false));
            }
         }

         LivingEntity var10000;
         if (entity instanceof Mob) {
            Mob _mobEnt = (Mob)entity;
            var10000 = _mobEnt.getTarget();
         } else {
            var10000 = null;
         }

         if (var10000 != null && entity instanceof JadeBarrothEntity) {
            JadeBarrothEntity _datEntSetI = (JadeBarrothEntity)entity;
            SynchedEntityData var23 = _datEntSetI.getEntityData();
            EntityDataAccessor var10001 = JadeBarrothEntity.DATA_chooseSkill;
            int var10002;
            if (entity instanceof JadeBarrothEntity) {
               JadeBarrothEntity _datEntI = (JadeBarrothEntity)entity;
               var10002 = _datEntI.getEntityData().get(JadeBarrothEntity.DATA_chooseSkill);
            } else {
               var10002 = 0;
            }

            var23.set(var10001, var10002 + 1);
         }

         int var24;
         if (entity instanceof JadeBarrothEntity) {
            JadeBarrothEntity _datEntI = (JadeBarrothEntity)entity;
            var24 = _datEntI.getEntityData().get(JadeBarrothEntity.DATA_chooseSkill);
         } else {
            var24 = 0;
         }

         if (var24 == 75) {
            LivingEntity var25;
            if (entity instanceof Mob) {
               Mob _mobEnt = (Mob)entity;
               var25 = _mobEnt.getTarget();
            } else {
               var25 = null;
            }

            float var26;
            if (var25 != null) {
               LivingEntity var32;
               if (entity instanceof Mob) {
                  Mob _mobEnt = (Mob)entity;
                  var32 = _mobEnt.getTarget();
               } else {
                  var32 = null;
               }

               var26 = entity.distanceTo(var32);
            } else {
               var26 = -1.0F;
            }

            if (var26 <= 7.0F) {
               JadeBarrothChooseRandomSkillProcedure.execute(world, x, y, z, entity);
            }
         } else {
            if (entity instanceof JadeBarrothEntity) {
               JadeBarrothEntity _datEntI = (JadeBarrothEntity)entity;
               var24 = _datEntI.getEntityData().get(JadeBarrothEntity.DATA_chooseSkill);
            } else {
               var24 = 0;
            }

            if (var24 == 135 && entity instanceof JadeBarrothEntity) {
               JadeBarrothEntity _datEntSetI = (JadeBarrothEntity)entity;
               _datEntSetI.getEntityData().set(JadeBarrothEntity.DATA_chooseSkill, 0);
            }
         }

         label122: {
            if (entity instanceof JadeBarrothEntity) {
               JadeBarrothEntity _datEntL11 = (JadeBarrothEntity)entity;
               if (_datEntL11.getEntityData().get(JadeBarrothEntity.DATA_persecutionIsTrue)) {
                  var24 = 1;
                  break label122;
               }
            }

            var24 = 0;
         }

         if (var24 != 0) {
            JadeBarrothPersecutionHitboxProcedure.execute(world, x, y, z, entity);
         }

         label116: {
            if (entity instanceof JadeBarrothEntity) {
               JadeBarrothEntity _datEntL12 = (JadeBarrothEntity)entity;
               if (_datEntL12.getEntityData().get(JadeBarrothEntity.DATA_sleep)) {
                  var24 = 1;
                  break label116;
               }
            }

            var24 = 0;
         }

         if (var24 != 0) {
            LivingEntity var30;
            if (entity instanceof Mob) {
               Mob _mobEnt = (Mob)entity;
               var30 = _mobEnt.getTarget();
            } else {
               var30 = null;
            }

            if (var30 != null) {
               if (entity instanceof JadeBarrothEntity) {
                  ((JadeBarrothEntity)entity).setAnimation("empty");
               }

               if (entity instanceof JadeBarrothEntity) {
                  JadeBarrothEntity _datEntSetL = (JadeBarrothEntity)entity;
                  _datEntSetL.getEntityData().set(JadeBarrothEntity.DATA_sleep, false);
               }

               return;
            }
         }

         label105: {
            if (entity instanceof JadeBarrothEntity) {
               JadeBarrothEntity _datEntL17 = (JadeBarrothEntity)entity;
               if (_datEntL17.getEntityData().get(JadeBarrothEntity.DATA_sleep)) {
                  var24 = 1;
                  break label105;
               }
            }

            var24 = 0;
         }

         if (var24 != 0) {
            if (entity instanceof LivingEntity) {
               LivingEntity _entity = (LivingEntity)entity;
               if (!_entity.level().isClientSide()) {
                  _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, UmCombat.beat(10), 19, false, false));
               }
            }

            if (entity instanceof JadeBarrothEntity) {
               ((JadeBarrothEntity)entity).setAnimation("animation.barroth.sleep");
            }
         }

      }
   }
}
