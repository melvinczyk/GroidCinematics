package com.groid.cinematics.added.unnamed.procedures;

import com.groid.cinematics.added.unnamed.UmCombat;
import com.groid.cinematics.added.unnamed.entity.BarrothEntity;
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

public class BarrothTickUpdateProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         boolean var10000;
         label196: {
            if (entity instanceof BarrothEntity) {
               BarrothEntity _datEntL0 = (BarrothEntity)entity;
               if (_datEntL0.getEntityData().get(BarrothEntity.DATA_isTempered)) {
                  var10000 = true;
                  break label196;
               }
            }

            var10000 = false;
         }

         if (var10000) {
            if (world instanceof ServerLevel) {
               ServerLevel _level = (ServerLevel)world;
               _level.sendParticles((SimpleParticleType)UmParticles.TEMPERED_SMOKE.get(), x, y, z, 15, 1.35D, 0.1D, 1.35D, 0.0D);
            }

            if (entity instanceof LivingEntity) {
               LivingEntity _entity = (LivingEntity)entity;
               if (!_entity.level().isClientSide()) {
                  _entity.addEffect(new MobEffectInstance((MobEffect)UmMobEffects.TEMPER_STATE.get(), 10, 4));
               }
            }
         }

         LivingEntity var33;
         if (entity instanceof Mob) {
            Mob _mobEnt = (Mob)entity;
            var33 = _mobEnt.getTarget();
         } else {
            var33 = null;
         }

         if (var33 != null && entity instanceof BarrothEntity) {
            BarrothEntity _datEntSetI = (BarrothEntity)entity;
            SynchedEntityData var34 = _datEntSetI.getEntityData();
            EntityDataAccessor var10001 = BarrothEntity.DATA_chooseSkill;
            int var10002;
            if (entity instanceof BarrothEntity) {
               BarrothEntity _datEntI = (BarrothEntity)entity;
               var10002 = _datEntI.getEntityData().get(BarrothEntity.DATA_chooseSkill);
            } else {
               var10002 = 0;
            }

            var34.set(var10001, var10002 + 1);
         }

         if (entity.isInWater() && entity instanceof LivingEntity) {
            LivingEntity _entity = (LivingEntity)entity;
            if (!_entity.level().isClientSide()) {
               _entity.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 20, 0, false, false));
            }
         }

         int var35;
         if (entity instanceof BarrothEntity) {
            BarrothEntity _datEntI = (BarrothEntity)entity;
            var35 = _datEntI.getEntityData().get(BarrothEntity.DATA_chooseSkill);
         } else {
            var35 = 0;
         }

         if (var35 == 75) {
            LivingEntity var36;
            if (entity instanceof Mob) {
               Mob _mobEnt = (Mob)entity;
               var36 = _mobEnt.getTarget();
            } else {
               var36 = null;
            }

            float var37;
            if (var36 != null) {
               LivingEntity var45;
               if (entity instanceof Mob) {
                  Mob _mobEnt = (Mob)entity;
                  var45 = _mobEnt.getTarget();
               } else {
                  var45 = null;
               }

               var37 = entity.distanceTo(var45);
            } else {
               var37 = -1.0F;
            }

            if (var37 <= 6.0F) {
               BarrothChooseRandomSkillProcedure.execute(world, x, y, z, entity);
            }
         } else {
            if (entity instanceof BarrothEntity) {
               BarrothEntity _datEntI = (BarrothEntity)entity;
               var35 = _datEntI.getEntityData().get(BarrothEntity.DATA_chooseSkill);
            } else {
               var35 = 0;
            }

            if (var35 == 135 && entity instanceof BarrothEntity) {
               BarrothEntity _datEntSetI = (BarrothEntity)entity;
               _datEntSetI.getEntityData().set(BarrothEntity.DATA_chooseSkill, 0);
            }
         }

         label185: {
            if (entity instanceof BarrothEntity) {
               BarrothEntity _datEntL14 = (BarrothEntity)entity;
               if (_datEntL14.getEntityData().get(BarrothEntity.DATA_persecutionIsTrue)) {
                  var35 = 1;
                  break label185;
               }
            }

            var35 = 0;
         }

         if (var35 != 0) {
            BarrothSkillPersecutionHitboxProcedure.execute(world, x, y, z, entity);
         }

         label179: {
            if (entity instanceof BarrothEntity) {
               BarrothEntity _datEntL15 = (BarrothEntity)entity;
               if (_datEntL15.getEntityData().get(BarrothEntity.DATA_sleep)) {
                  var35 = 1;
                  break label179;
               }
            }

            var35 = 0;
         }

         label201: {
            if (var35 != 0) {
               LivingEntity var41;
               if (entity instanceof Mob) {
                  Mob _mobEnt = (Mob)entity;
                  var41 = _mobEnt.getTarget();
               } else {
                  var41 = null;
               }

               if (var41 != null) {
                  if (entity instanceof BarrothEntity) {
                     BarrothEntity _datEntSetL = (BarrothEntity)entity;
                     _datEntSetL.getEntityData().set(BarrothEntity.DATA_sleep, false);
                  }

                  if (entity instanceof BarrothEntity) {
                     ((BarrothEntity)entity).setAnimation("empty");
                  }
                  break label201;
               }
            }

            label168: {
               if (entity instanceof BarrothEntity) {
                  BarrothEntity _datEntL20 = (BarrothEntity)entity;
                  if (_datEntL20.getEntityData().get(BarrothEntity.DATA_sleep)) {
                     var35 = 1;
                     break label168;
                  }
               }

               var35 = 0;
            }

            if (var35 != 0) {
               if (entity instanceof LivingEntity) {
                  LivingEntity _entity = (LivingEntity)entity;
                  if (!_entity.level().isClientSide()) {
                     _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, UmCombat.beat(10), 19, false, false));
                  }
               }

               if (entity instanceof BarrothEntity) {
                  ((BarrothEntity)entity).setAnimation("animation.barroth.sleep");
               }
            }
         }

         label163: {
            if (entity instanceof BarrothEntity) {
               BarrothEntity _datEntL23 = (BarrothEntity)entity;
               if (_datEntL23.getEntityData().get(BarrothEntity.DATA_isAlbino)) {
                  var35 = 1;
                  break label163;
               }
            }

            var35 = 0;
         }

         if (var35 != 0) {
            if (entity instanceof BarrothEntity) {
               BarrothEntity animatable = (BarrothEntity)entity;
               animatable.setTexture("albino_barroth");
            }
         } else {
            label156: {
               if (entity instanceof BarrothEntity) {
                  BarrothEntity _datEntL25 = (BarrothEntity)entity;
                  if (_datEntL25.getEntityData().get(BarrothEntity.DATA_isMelanistic)) {
                     var35 = 1;
                     break label156;
                  }
               }

               var35 = 0;
            }

            if ((var35 != 0) && entity instanceof BarrothEntity) {
               BarrothEntity animatable = (BarrothEntity)entity;
               animatable.setTexture("melanistic_barroth");
            }
         }

         if (entity.getDisplayName().getString().equals("DEV")) {
            if (entity instanceof BarrothEntity) {
               BarrothEntity animatable = (BarrothEntity)entity;
               animatable.setTexture("dev_barroth");
            }
         } else if (entity.getDisplayName().getString().equals("Cluster")) {
            if (entity instanceof BarrothEntity) {
               BarrothEntity animatable = (BarrothEntity)entity;
               animatable.setTexture("amethyst_shell_barroth");
            }
         } else if (entity.getDisplayName().getString().equals("Brilliant") && entity instanceof BarrothEntity) {
            BarrothEntity animatable = (BarrothEntity)entity;
            animatable.setTexture("gold_barroth");
         }

      }
   }
}
