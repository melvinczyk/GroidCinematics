package com.groid.cinematics.added.unnamed.procedures;

import com.groid.cinematics.added.unnamed.UmCombat;
import com.groid.cinematics.added.unnamed.UmBoot;
import com.groid.cinematics.added.unnamed.entity.AnjanathEntity;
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
import net.minecraftforge.registries.ForgeRegistries;

public class AnjanathSkillJawEatProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         if (world instanceof Level) {
            Level _level = (Level)world;
            if (!_level.isClientSide()) {
               _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.anjanath.miniroar")), SoundSource.NEUTRAL, 1.0F, 1.0F);
            } else {
               _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.anjanath.miniroar")), SoundSource.NEUTRAL, 1.0F, 1.0F, false);
            }
         }

         if (entity instanceof AnjanathEntity) {
            ((AnjanathEntity)entity).setAnimation("animation.anjanath.hit2");
         }

         if (entity instanceof LivingEntity) {
            LivingEntity _entity = (LivingEntity)entity;
            if (!_entity.level().isClientSide()) {
               _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, UmCombat.beat(20), 16, false, false));
            }
         }

         if (entity instanceof AnjanathEntity) {
            AnjanathEntity _datEntSetL = (AnjanathEntity)entity;
            _datEntSetL.getEntityData().set(AnjanathEntity.DATA_midSkill, true);
         }

         UmBoot.queueServerWork(25, () -> {
            if (world instanceof Level _level) {
               if (!_level.isClientSide()) {
                  _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.anjanath.fire")), SoundSource.NEUTRAL, 0.85F, 1.0F);
               } else {
                  _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.anjanath.fire")), SoundSource.NEUTRAL, 0.85F, 1.0F, false);
               }
            }

            if (entity instanceof AnjanathEntity _datEntSetL) {
               _datEntSetL.getEntityData().set(AnjanathEntity.DATA_jawEat, true);
            }

            UmBoot.queueServerWork(25, () -> {
               if (entity instanceof AnjanathEntity _datEntSetL) {
                  _datEntSetL.getEntityData().set(AnjanathEntity.DATA_jawEat, false);
               }

               UmBoot.queueServerWork(18, () -> {
                  if (entity instanceof AnjanathEntity _datEntSetL) {
                     _datEntSetL.getEntityData().set(AnjanathEntity.DATA_jawEat, true);
                  }

                  UmBoot.queueServerWork(32, () -> {
                     if (entity instanceof LivingEntity _entity) {
                        if (!_entity.level().isClientSide()) {
                           _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, UmCombat.beat(50), 16, false, false));
                        }
                     }

                     if (entity instanceof AnjanathEntity _datEntSetL) {
                        _datEntSetL.getEntityData().set(AnjanathEntity.DATA_jawEat, false);
                     }

                     UmBoot.queueServerWork(50, () -> {
                        if (entity instanceof AnjanathEntity _datEntSetL) {
                           _datEntSetL.getEntityData().set(AnjanathEntity.DATA_midSkill, false);
                        }

                     });
                  });
               });
            });
         });
      }
   }
}
