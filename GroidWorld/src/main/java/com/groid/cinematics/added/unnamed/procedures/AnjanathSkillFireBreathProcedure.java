package com.groid.cinematics.added.unnamed.procedures;

import com.groid.cinematics.added.unnamed.UmCombat;
import com.groid.cinematics.added.unnamed.UmBoot;
import com.groid.cinematics.added.unnamed.entity.AnjanathEntity;
import com.groid.cinematics.added.unnamed.UmParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraftforge.registries.ForgeRegistries;

public class AnjanathSkillFireBreathProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         if (world instanceof Level) {
            Level _level = (Level)world;
            if (!_level.isClientSide()) {
               _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.anjanath.charge")), SoundSource.NEUTRAL, 1.0F, 1.0F);
            } else {
               _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.anjanath.charge")), SoundSource.NEUTRAL, 1.0F, 1.0F, false);
            }
         }

         if (entity instanceof AnjanathEntity) {
            ((AnjanathEntity)entity).setAnimation("animation.anjanath.hit3");
         }

         if (entity instanceof LivingEntity) {
            LivingEntity _entity = (LivingEntity)entity;
            if (!_entity.level().isClientSide()) {
               _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, UmCombat.beat(85), 16, false, false));
            }
         }

         UmBoot.queueServerWork(24, () -> {
            if (world instanceof Level _level) {
               if (!_level.isClientSide()) {
                  _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.anjanath.fire")), SoundSource.HOSTILE, 1.25F, 1.0F);
               } else {
                  _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.anjanath.fire")), SoundSource.HOSTILE, 1.25F, 1.0F, false);
               }
            }

            if (world instanceof ServerLevel _level) {
               _level.sendParticles((SimpleParticleType)UmParticles.SPIKE_HIT.get(), x, y, z, 32, 1.0D, 0.0D, 1.0D, 0.15D);
            }

            if (world instanceof ServerLevel _level) {
               _level.sendParticles(ParticleTypes.SMOKE, x, y, z, 128, 0.25D, 0.25D, 0.25D, 1.6D);
            }

            if (entity instanceof AnjanathEntity _datEntSetL) {
               _datEntSetL.getEntityData().set(AnjanathEntity.DATA_fireBreath, true);
            }

            if (entity instanceof AnjanathEntity _datEntSetL) {
               _datEntSetL.getEntityData().set(AnjanathEntity.DATA_midSkill, true);
            }

         });
         UmBoot.queueServerWork(50, () -> {
            if (entity instanceof AnjanathEntity _datEntSetL) {
               _datEntSetL.getEntityData().set(AnjanathEntity.DATA_midSkill, false);
            }

            if (entity instanceof AnjanathEntity _datEntSetL) {
               _datEntSetL.getEntityData().set(AnjanathEntity.DATA_fireBreath, false);
            }

         });
      }
   }
}
