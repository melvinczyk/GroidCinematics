package com.groid.cinematics.added.unnamed.procedures;

import com.groid.cinematics.added.unnamed.UmCombat;
import com.groid.cinematics.added.unnamed.entity.RathalosEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.LevelAccessor;

public class RathalosTickUpdateProcedure {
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

         if (var10000 != null && entity instanceof RathalosEntity) {
            RathalosEntity _datEntSetI = (RathalosEntity)entity;
            SynchedEntityData var28 = _datEntSetI.getEntityData();
            EntityDataAccessor var10001 = RathalosEntity.DATA_chooseSkill;
            int var10002;
            if (entity instanceof RathalosEntity) {
               RathalosEntity _datEntI = (RathalosEntity)entity;
               var10002 = _datEntI.getEntityData().get(RathalosEntity.DATA_chooseSkill);
            } else {
               var10002 = 0;
            }

            var28.set(var10001, var10002 + 1);
         }

         int var29;
         if (entity instanceof RathalosEntity) {
            RathalosEntity _datEntI = (RathalosEntity)entity;
            var29 = _datEntI.getEntityData().get(RathalosEntity.DATA_chooseSkill);
         } else {
            var29 = 0;
         }

         if (var29 == 75) {
            RathalosChooseRandomSkillProcedure.execute(world, x, y, z, entity);
         } else {
            if (entity instanceof RathalosEntity) {
               RathalosEntity _datEntI = (RathalosEntity)entity;
               var29 = _datEntI.getEntityData().get(RathalosEntity.DATA_chooseSkill);
            } else {
               var29 = 0;
            }

            if (var29 == 135 && entity instanceof RathalosEntity) {
               RathalosEntity _datEntSetI = (RathalosEntity)entity;
               _datEntSetI.getEntityData().set(RathalosEntity.DATA_chooseSkill, 0);
            }
         }

         label177: {
            if (entity instanceof RathalosEntity) {
               RathalosEntity _datEntL9 = (RathalosEntity)entity;
               if (_datEntL9.getEntityData().get(RathalosEntity.DATA_isAirStrike)) {
                  var29 = 1;
                  break label177;
               }
            }

            var29 = 0;
         }

         if (var29 != 0) {
            RathalosSkillAirStrikeHitboxProcedure.execute(world, x, y, z, entity);
         }

         label171: {
            if (entity instanceof RathalosEntity) {
               RathalosEntity _datEntL10 = (RathalosEntity)entity;
               if (_datEntL10.getEntityData().get(RathalosEntity.DATA_isAirCharge)) {
                  var29 = 1;
                  break label171;
               }
            }

            var29 = 0;
         }

         if (var29 != 0) {
            RathalosSkillAirChargeHitboxProcedure.execute(world, x, y, z, entity);
         }

         label165: {
            if (entity instanceof RathalosEntity) {
               RathalosEntity _datEntL11 = (RathalosEntity)entity;
               if (_datEntL11.getEntityData().get(RathalosEntity.DATA_isAirSlam)) {
                  var29 = 1;
                  break label165;
               }
            }

            var29 = 0;
         }

         if (var29 != 0) {
            RathalosSkillAirSlamHitboxProcedure.execute(world, x, y, z, entity);
         }

         label159: {
            if (entity instanceof RathalosEntity) {
               RathalosEntity _datEntL12 = (RathalosEntity)entity;
               if (_datEntL12.getEntityData().get(RathalosEntity.DATA_onAir)) {
                  var29 = 1;
                  break label159;
               }
            }

            var29 = 0;
         }

         if ((var29 != 0) && world.getBlockState(BlockPos.containing(x, y - 1.0D, z)).canOcclude() && world.getBlockState(BlockPos.containing(x, y - 2.0D, z)).canOcclude()) {
            entity.push(0.0D, 0.25D, 0.0D);
         }

         label153: {
            if (entity instanceof RathalosEntity) {
               RathalosEntity _datEntL16 = (RathalosEntity)entity;
               if (_datEntL16.getEntityData().get(RathalosEntity.DATA_sleep)) {
                  var29 = 1;
                  break label153;
               }
            }

            var29 = 0;
         }

         label187: {
            if (var29 != 0) {
               LivingEntity var36;
               if (entity instanceof Mob) {
                  Mob _mobEnt = (Mob)entity;
                  var36 = _mobEnt.getTarget();
               } else {
                  var36 = null;
               }

               if (var36 != null) {
                  if (entity instanceof RathalosEntity) {
                     RathalosEntity _datEntSetL = (RathalosEntity)entity;
                     _datEntSetL.getEntityData().set(RathalosEntity.DATA_sleep, false);
                  }

                  if (entity instanceof RathalosEntity) {
                     ((RathalosEntity)entity).setAnimation("empty");
                  }
                  break label187;
               }
            }

            label142: {
               if (entity instanceof RathalosEntity) {
                  RathalosEntity _datEntL21 = (RathalosEntity)entity;
                  if (_datEntL21.getEntityData().get(RathalosEntity.DATA_sleep)) {
                     var29 = 1;
                     break label142;
                  }
               }

               var29 = 0;
            }

            if (var29 != 0) {
               if (entity instanceof LivingEntity) {
                  LivingEntity _entity = (LivingEntity)entity;
                  if (!_entity.level().isClientSide()) {
                     _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, UmCombat.beat(10), 19, false, false));
                  }
               }

               if (entity instanceof RathalosEntity) {
                  ((RathalosEntity)entity).setAnimation("animation.rathalos.sleep");
               }
            }
         }

         label137: {
            if (entity instanceof RathalosEntity) {
               RathalosEntity _datEntL24 = (RathalosEntity)entity;
               if (_datEntL24.getEntityData().get(RathalosEntity.DATA_isAlbino)) {
                  var29 = 1;
                  break label137;
               }
            }

            var29 = 0;
         }

         if (var29 != 0) {
            if (entity instanceof RathalosEntity) {
               RathalosEntity animatable = (RathalosEntity)entity;
               animatable.setTexture("albino_rathalos");
            }
         } else {
            label130: {
               if (entity instanceof RathalosEntity) {
                  RathalosEntity _datEntL26 = (RathalosEntity)entity;
                  if (_datEntL26.getEntityData().get(RathalosEntity.DATA_isMelanistic)) {
                     var29 = 1;
                     break label130;
                  }
               }

               var29 = 0;
            }

            if ((var29 != 0) && entity instanceof RathalosEntity) {
               RathalosEntity animatable = (RathalosEntity)entity;
               animatable.setTexture("melanistic_rathalos");
            }
         }

      }
   }
}
