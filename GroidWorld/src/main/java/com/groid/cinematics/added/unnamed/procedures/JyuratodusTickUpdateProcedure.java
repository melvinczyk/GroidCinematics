package com.groid.cinematics.added.unnamed.procedures;

import com.groid.cinematics.added.unnamed.UmCombat;
import com.groid.cinematics.added.unnamed.entity.JyuratodusEntity;
import com.groid.cinematics.added.unnamed.UmMobEffects;
import com.groid.cinematics.added.unnamed.UmParticles;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.level.block.Blocks;

public class JyuratodusTickUpdateProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         boolean var10000;
         label199: {
            if (entity instanceof JyuratodusEntity) {
               JyuratodusEntity _datEntL0 = (JyuratodusEntity)entity;
               if (_datEntL0.getEntityData().get(JyuratodusEntity.DATA_isTempered)) {
                  var10000 = true;
                  break label199;
               }
            }

            var10000 = false;
         }

         if (var10000) {
            if (world instanceof ServerLevel) {
               ServerLevel _level = (ServerLevel)world;
               _level.sendParticles((SimpleParticleType)UmParticles.TEMPERED_SMOKE.get(), x, y, z, 10, 1.35D, 0.1D, 1.35D, 0.0D);
            }

            if (entity instanceof LivingEntity) {
               LivingEntity _entity = (LivingEntity)entity;
               if (!_entity.level().isClientSide()) {
                  _entity.addEffect(new MobEffectInstance((MobEffect)UmMobEffects.TEMPER_STATE.get(), 10, 3));
               }
            }
         }

         if (entity.isInWater() && entity instanceof LivingEntity) {
            LivingEntity _entity = (LivingEntity)entity;
            if (!_entity.level().isClientSide()) {
               _entity.addEffect(new MobEffectInstance(MobEffects.DOLPHINS_GRACE, 20, 0, false, false));
            }
         }

         if (entity.getDisplayName().getString().equals("Ocean") && entity instanceof JyuratodusEntity) {
            JyuratodusEntity animatable = (JyuratodusEntity)entity;
            animatable.setTexture("ocean_jyuratodus");
         }

         LivingEntity var34;
         if (entity instanceof Mob) {
            Mob _mobEnt = (Mob)entity;
            var34 = _mobEnt.getTarget();
         } else {
            var34 = null;
         }

         if (var34 != null) {
            if (entity instanceof JyuratodusEntity) {
               JyuratodusEntity _datEntSetI = (JyuratodusEntity)entity;
               SynchedEntityData var35 = _datEntSetI.getEntityData();
               EntityDataAccessor var10001 = JyuratodusEntity.DATA_chooseSkill;
               int var10002;
               if (entity instanceof JyuratodusEntity) {
                  JyuratodusEntity _datEntI = (JyuratodusEntity)entity;
                  var10002 = _datEntI.getEntityData().get(JyuratodusEntity.DATA_chooseSkill);
               } else {
                  var10002 = 0;
               }

               var35.set(var10001, var10002 + 1);
            }
         } else {
            if (entity instanceof Mob) {
               Mob _mobEnt = (Mob)entity;
               var34 = _mobEnt.getTarget();
            } else {
               var34 = null;
            }

            if (var34 != null && world.getBlockState(BlockPos.containing(x, y - 1.0D, z)).getBlock() == Blocks.MUD && entity instanceof JyuratodusEntity) {
               JyuratodusEntity _datEntSetI = (JyuratodusEntity)entity;
               SynchedEntityData var37 = _datEntSetI.getEntityData();
               EntityDataAccessor var47 = JyuratodusEntity.DATA_chooseSkillMuddy;
               int var49;
               if (entity instanceof JyuratodusEntity) {
                  JyuratodusEntity _datEntI = (JyuratodusEntity)entity;
                  var49 = _datEntI.getEntityData().get(JyuratodusEntity.DATA_chooseSkillMuddy);
               } else {
                  var49 = 0;
               }

               var37.set(var47, var49 + 1);
            }
         }

         int var38;
         if (entity instanceof JyuratodusEntity) {
            JyuratodusEntity _datEntI = (JyuratodusEntity)entity;
            var38 = _datEntI.getEntityData().get(JyuratodusEntity.DATA_chooseSkill);
         } else {
            var38 = 0;
         }

         if (var38 == 75) {
            LivingEntity var39;
            if (entity instanceof Mob) {
               Mob _mobEnt = (Mob)entity;
               var39 = _mobEnt.getTarget();
            } else {
               var39 = null;
            }

            float var40;
            if (var39 != null) {
               LivingEntity var48;
               if (entity instanceof Mob) {
                  Mob _mobEnt = (Mob)entity;
                  var48 = _mobEnt.getTarget();
               } else {
                  var48 = null;
               }

               var40 = entity.distanceTo(var48);
            } else {
               var40 = -1.0F;
            }

            if (var40 <= 8.0F) {
               JyuratodusChooseRandomSkillProcedure.execute(world, x, y, z, entity);
            }
         } else {
            if (entity instanceof JyuratodusEntity) {
               JyuratodusEntity _datEntI = (JyuratodusEntity)entity;
               var38 = _datEntI.getEntityData().get(JyuratodusEntity.DATA_chooseSkill);
            } else {
               var38 = 0;
            }

            if (var38 == 135 && entity instanceof JyuratodusEntity) {
               JyuratodusEntity _datEntSetI = (JyuratodusEntity)entity;
               _datEntSetI.getEntityData().set(JyuratodusEntity.DATA_chooseSkill, 0);
            }
         }

         label188: {
            if (entity instanceof JyuratodusEntity) {
               JyuratodusEntity _datEntL22 = (JyuratodusEntity)entity;
               if (_datEntL22.getEntityData().get(JyuratodusEntity.DATA_mudSplash)) {
                  var38 = 1;
                  break label188;
               }
            }

            var38 = 0;
         }

         if (var38 != 0) {
            JyuratodusSkillMudSplashHitboxProcedure.execute(world, x, y, z, entity);
         }

         label182: {
            if (entity instanceof JyuratodusEntity) {
               JyuratodusEntity _datEntL23 = (JyuratodusEntity)entity;
               if (_datEntL23.getEntityData().get(JyuratodusEntity.DATA_isMuddy)) {
                  var38 = 1;
                  break label182;
               }
            }

            var38 = 0;
         }

         if (var38 != 0) {
            if (entity instanceof LivingEntity) {
               LivingEntity _entity = (LivingEntity)entity;
               if (!_entity.level().isClientSide()) {
                  _entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 15, 1, false, false));
               }
            }

            if (entity instanceof LivingEntity) {
               LivingEntity _entity = (LivingEntity)entity;
               if (!_entity.level().isClientSide()) {
                  _entity.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 15, 0, false, false));
               }
            }

            if (entity instanceof JyuratodusEntity) {
               JyuratodusEntity animatable = (JyuratodusEntity)entity;
               animatable.setTexture("jyuratodus_muddy");
            }
         }

         label176: {
            if (entity instanceof JyuratodusEntity) {
               JyuratodusEntity _datEntL27 = (JyuratodusEntity)entity;
               if (_datEntL27.getEntityData().get(JyuratodusEntity.DATA_sleep)) {
                  var38 = 1;
                  break label176;
               }
            }

            var38 = 0;
         }

         if (var38 != 0) {
            LivingEntity var45;
            if (entity instanceof Mob) {
               Mob _mobEnt = (Mob)entity;
               var45 = _mobEnt.getTarget();
            } else {
               var45 = null;
            }

            if (var45 != null) {
               if (entity instanceof JyuratodusEntity) {
                  JyuratodusEntity _datEntSetL = (JyuratodusEntity)entity;
                  _datEntSetL.getEntityData().set(JyuratodusEntity.DATA_sleep, false);
               }

               if (entity instanceof JyuratodusEntity) {
                  ((JyuratodusEntity)entity).setAnimation("empty");
               }

               return;
            }
         }

         label165: {
            if (entity instanceof JyuratodusEntity) {
               JyuratodusEntity _datEntL32 = (JyuratodusEntity)entity;
               if (_datEntL32.getEntityData().get(JyuratodusEntity.DATA_sleep)) {
                  var38 = 1;
                  break label165;
               }
            }

            var38 = 0;
         }

         if (var38 != 0) {
            if (entity instanceof LivingEntity) {
               LivingEntity _entity = (LivingEntity)entity;
               if (!_entity.level().isClientSide()) {
                  _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, UmCombat.beat(10), 19, false, false));
               }
            }

            if (entity instanceof JyuratodusEntity) {
               ((JyuratodusEntity)entity).setAnimation("animation.jyuratodus.sleep");
            }
         }

      }
   }
}
