package com.groid.cinematics.added.unnamed.procedures;

import com.groid.cinematics.added.unnamed.UmCombat;
import com.groid.cinematics.added.unnamed.UmBoot;
import com.groid.cinematics.added.unnamed.entity.RathalosEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

public class RathalosSkillAirChargeProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         if (world instanceof Level) {
            Level _level = (Level)world;
            if (!_level.isClientSide()) {
               _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.rathalos.fireball")), SoundSource.NEUTRAL, 1.0F, 1.0F);
            } else {
               _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.rathalos.fireball")), SoundSource.NEUTRAL, 1.0F, 1.0F, false);
            }
         }

         if (entity instanceof RathalosEntity) {
            ((RathalosEntity)entity).setAnimation("animation.rathalos.hit4");
         }

         if (entity instanceof LivingEntity) {
            LivingEntity _entity = (LivingEntity)entity;
            if (!_entity.level().isClientSide()) {
               _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, UmCombat.beat(55), 16, false, false));
            }
         }

         UmBoot.queueServerWork(10, () -> {
            entity.setDeltaMovement(new Vec3(entity.getDeltaMovement().x() + entity.getLookAngle().x * 1.0D, entity.getDeltaMovement().y() + 0.0D + entity.getLookAngle().y * 0.125D, entity.getDeltaMovement().z() + entity.getLookAngle().z * 1.0D));
            if (entity instanceof RathalosEntity _datEntSetL) {
               _datEntSetL.getEntityData().set(RathalosEntity.DATA_onAir, true);
            }

         });
         UmBoot.queueServerWork(15, () -> {
            entity.setDeltaMovement(new Vec3(entity.getDeltaMovement().x() + entity.getLookAngle().x * 1.0D, entity.getDeltaMovement().y() + 0.0D + entity.getLookAngle().y * 0.125D, entity.getDeltaMovement().z() + entity.getLookAngle().z * 1.0D));
            if (entity instanceof RathalosEntity _datEntSetL) {
               _datEntSetL.getEntityData().set(RathalosEntity.DATA_isAirCharge, true);
            }

         });
         UmBoot.queueServerWork(16, () -> {
            if (entity instanceof RathalosEntity _datEntSetL) {
               _datEntSetL.getEntityData().set(RathalosEntity.DATA_isAirCharge, false);
            }

            if (entity instanceof RathalosEntity _datEntSetL) {
               _datEntSetL.getEntityData().set(RathalosEntity.DATA_onAir, false);
            }

         });
         UmBoot.queueServerWork(20, () -> {
            entity.setDeltaMovement(new Vec3(entity.getDeltaMovement().x() + entity.getLookAngle().x * 1.0D, entity.getDeltaMovement().y() + 0.0D + entity.getLookAngle().y * 0.125D, entity.getDeltaMovement().z() + entity.getLookAngle().z * 1.0D));
            if (world instanceof Level _level) {
               if (!_level.isClientSide()) {
                  _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.rathalos.roar")), SoundSource.NEUTRAL, 0.85F, 1.0F);
               } else {
                  _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.rathalos.roar")), SoundSource.NEUTRAL, 0.85F, 1.0F, false);
               }
            }

            if (world instanceof Level _level) {
               if (!_level.isClientSide()) {
                  _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.generic.explode")), SoundSource.NEUTRAL, 0.85F, 1.0F);
               } else {
                  _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.generic.explode")), SoundSource.NEUTRAL, 0.85F, 1.0F, false);
               }
            }

            if (entity instanceof RathalosEntity _datEntSetL) {
               _datEntSetL.getEntityData().set(RathalosEntity.DATA_isAirSlam, true);
            }

         });
         UmBoot.queueServerWork(35, () -> {
            if (entity instanceof LivingEntity _entity) {
               if (!_entity.level().isClientSide()) {
                  _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, UmCombat.beat(5), 16, false, false));
               }
            }

            if (entity instanceof RathalosEntity _datEntSetL) {
               _datEntSetL.getEntityData().set(RathalosEntity.DATA_isAirCharge, false);
            }

            if (entity instanceof RathalosEntity _datEntSetL) {
               _datEntSetL.getEntityData().set(RathalosEntity.DATA_isAirSlam, false);
            }

         });
      }
   }
}
