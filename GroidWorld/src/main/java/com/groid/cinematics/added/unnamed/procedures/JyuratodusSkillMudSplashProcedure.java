package com.groid.cinematics.added.unnamed.procedures;

import com.groid.cinematics.added.unnamed.UmCombat;
import com.groid.cinematics.added.unnamed.UmBoot;
import com.groid.cinematics.added.unnamed.entity.JyuratodusEntity;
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

public class JyuratodusSkillMudSplashProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         if (world instanceof Level) {
            Level _level = (Level)world;
            if (!_level.isClientSide()) {
               _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.jyuratodus.small")), SoundSource.NEUTRAL, 1.0F, 1.0F);
            } else {
               _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.jyuratodus.small")), SoundSource.NEUTRAL, 1.0F, 1.0F, false);
            }
         }

         if (entity instanceof JyuratodusEntity) {
            ((JyuratodusEntity)entity).setAnimation("animation.jyuratodus.hit3");
         }

         if (entity instanceof LivingEntity) {
            LivingEntity _entity = (LivingEntity)entity;
            if (!_entity.level().isClientSide()) {
               _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, UmCombat.beat(18), 16, false, false));
            }
         }

         UmBoot.queueServerWork(18, () -> entity.setDeltaMovement(new Vec3(entity.getDeltaMovement().x() + entity.getLookAngle().x * 1.0D, entity.getDeltaMovement().y() + 0.0D + entity.getLookAngle().y * 0.125D, entity.getDeltaMovement().z() + entity.getLookAngle().z * 1.0D)));
         UmBoot.queueServerWork(25, () -> {
            entity.setDeltaMovement(new Vec3(entity.getDeltaMovement().x() + entity.getLookAngle().x * 1.35D, entity.getDeltaMovement().y() + 0.0D + entity.getLookAngle().y * 0.125D, entity.getDeltaMovement().z() + entity.getLookAngle().z * 1.35D));
            if (entity instanceof LivingEntity _entity) {
               if (!_entity.level().isClientSide()) {
                  _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, UmCombat.beat(35), 16, false, false));
               }
            }

         });
         UmBoot.queueServerWork(35, () -> {
            if (world instanceof Level _level) {
               if (!_level.isClientSide()) {
                  _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.jyuratodus.mud")), SoundSource.NEUTRAL, 0.85F, 1.0F);
               } else {
                  _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.jyuratodus.mud")), SoundSource.NEUTRAL, 0.85F, 1.0F, false);
               }
            }

            if (world instanceof Level _level) {
               if (!_level.isClientSide()) {
                  _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.generic.explode")), SoundSource.NEUTRAL, 0.85F, 1.0F);
               } else {
                  _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.generic.explode")), SoundSource.NEUTRAL, 0.85F, 1.0F, false);
               }
            }

            if (entity instanceof JyuratodusEntity _datEntSetL) {
               _datEntSetL.getEntityData().set(JyuratodusEntity.DATA_isMuddy, true);
            }

            if (entity instanceof JyuratodusEntity _datEntSetL) {
               _datEntSetL.getEntityData().set(JyuratodusEntity.DATA_mudSplash, true);
            }

            if (entity instanceof JyuratodusEntity _datEntSetI) {
               _datEntSetI.getEntityData().set(JyuratodusEntity.DATA_muddyHits, 10);
            }

         });
         UmBoot.queueServerWork(45, () -> {
            if (entity instanceof LivingEntity _entity) {
               if (!_entity.level().isClientSide()) {
                  _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, UmCombat.beat(40), 16, false, false));
               }
            }

            if (entity instanceof JyuratodusEntity _datEntSetL) {
               _datEntSetL.getEntityData().set(JyuratodusEntity.DATA_mudSplash, false);
            }

         });
      }
   }
}
