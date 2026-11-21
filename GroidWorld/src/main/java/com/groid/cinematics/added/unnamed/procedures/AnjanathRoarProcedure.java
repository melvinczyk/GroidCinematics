package com.groid.cinematics.added.unnamed.procedures;

import com.groid.cinematics.added.unnamed.UmCombat;
import java.util.Comparator;
import com.groid.cinematics.added.unnamed.UmBoot;
import com.groid.cinematics.added.unnamed.entity.AnjanathEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

public class AnjanathRoarProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         boolean var10000;
         label101: {
            if (entity instanceof AnjanathEntity) {
               AnjanathEntity _datEntL0 = (AnjanathEntity)entity;
               if (_datEntL0.getEntityData().get(AnjanathEntity.DATA_hasEnraged)) {
                  var10000 = true;
                  break label101;
               }
            }

            var10000 = false;
         }

         if (!var10000) {
            label94: {
               if (entity instanceof AnjanathEntity) {
                  AnjanathEntity _datEntL1 = (AnjanathEntity)entity;
                  if (_datEntL1.getEntityData().get(AnjanathEntity.DATA_enragedIsTrue)) {
                     var10000 = true;
                     break label94;
                  }
               }

               var10000 = false;
            }

            if (!var10000) {
               if (entity instanceof LivingEntity) {
                  LivingEntity _entity = (LivingEntity)entity;
                  if (!_entity.level().isClientSide()) {
                     _entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 3));
                  }
               }

               if (entity instanceof AnjanathEntity) {
                  AnjanathEntity _datEntSetL = (AnjanathEntity)entity;
                  _datEntSetL.getEntityData().set(AnjanathEntity.DATA_midSkill, true);
               }

               if (world instanceof ServerLevel) {
                  ServerLevel _level = (ServerLevel)world;
                  _level.sendParticles(ParticleTypes.FLAME, x, y + 2.0D, z, 456, 0.0D, 0.0D, 0.0D, 2.0D);
               }

               if (world instanceof ServerLevel) {
                  ServerLevel _level = (ServerLevel)world;
                  _level.sendParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, x, y, z, 456, 2.0D, 0.0D, 2.0D, 2.0D);
               }

               if (world instanceof Level) {
                  Level _level = (Level)world;
                  if (!_level.isClientSide()) {
                     _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.anjanath.roar")), SoundSource.NEUTRAL, 1.0F, 1.0F);
                  } else {
                     _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.anjanath.roar")), SoundSource.NEUTRAL, 1.0F, 1.0F, false);
                  }
               }

               if (entity instanceof AnjanathEntity) {
                  ((AnjanathEntity)entity).setAnimation("animation.anjanath.roar");
               }

               if (entity instanceof AnjanathEntity) {
                  AnjanathEntity animatable = (AnjanathEntity)entity;
                  animatable.setTexture("anjanath");
               }

               if (entity instanceof LivingEntity) {
                  LivingEntity _entity = (LivingEntity)entity;
                  if (!_entity.level().isClientSide()) {
                     _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, UmCombat.beat(60), 16, false, false));
                  }
               }

               if (entity instanceof AnjanathEntity) {
                  AnjanathEntity _datEntSetL = (AnjanathEntity)entity;
                  _datEntSetL.getEntityData().set(AnjanathEntity.DATA_hasEnraged, true);
               }

               UmBoot.queueServerWork(60, () -> {
                  if (entity instanceof AnjanathEntity _datEntSetL) {
                     _datEntSetL.getEntityData().set(AnjanathEntity.DATA_midSkill, false);
                  }

               });
               Vec3 _center = new Vec3(x, y, z);

               for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center, _center)).inflate(8.0D), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center))).toList()) {
                  if (entityiterator instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)entityiterator;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 16, 16));
                     }
                  }

                  if (entityiterator instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)entityiterator;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 16, 16));
                     }
                  }

                  if (entityiterator instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)entityiterator;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 4, 16));
                     }
                  }
               }
            }
         }

         if (entity instanceof AnjanathEntity) {
            AnjanathEntity _datEntSetL = (AnjanathEntity)entity;
            _datEntSetL.getEntityData().set(AnjanathEntity.DATA_enragedIsTrue, true);
         }

      }
   }
}
