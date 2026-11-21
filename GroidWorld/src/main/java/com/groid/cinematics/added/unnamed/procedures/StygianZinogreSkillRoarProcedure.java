package com.groid.cinematics.added.unnamed.procedures;

import com.groid.cinematics.added.unnamed.UmCombat;
import java.util.Comparator;
import com.groid.cinematics.added.unnamed.UmBoot;
import com.groid.cinematics.added.unnamed.entity.StygianZinogreEntity;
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
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

public class StygianZinogreSkillRoarProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         boolean var10000;
         label107: {
            if (entity instanceof StygianZinogreEntity) {
               StygianZinogreEntity _datEntL0 = (StygianZinogreEntity)entity;
               if (_datEntL0.getEntityData().get(StygianZinogreEntity.DATA_isEnraged)) {
                  var10000 = true;
                  break label107;
               }
            }

            var10000 = false;
         }

         if (!var10000) {
            label100: {
               if (entity instanceof StygianZinogreEntity) {
                  StygianZinogreEntity _datEntL1 = (StygianZinogreEntity)entity;
                  if (_datEntL1.getEntityData().get(StygianZinogreEntity.DATA_enragedIsTrue)) {
                     var10000 = true;
                     break label100;
                  }
               }

               var10000 = false;
            }

            if (!var10000) {
               Vec3 _center = new Vec3(x, y, z);

               for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, (new AABB(_center, _center)).inflate(8.0D), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center))).toList()) {
                  if (entityiterator instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)entityiterator;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, UmCombat.beat(16), 16, false, false));
                     }
                  }

                  if (entityiterator instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)entityiterator;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 16, 16, false, false));
                     }
                  }

                  if (entityiterator instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)entityiterator;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 4, 16, false, false));
                     }
                  }
               }

               // GROID: the original dropped one of its bug items here (items are not ported)

               if (entity instanceof LivingEntity) {
                  LivingEntity _entity = (LivingEntity)entity;
                  if (!_entity.level().isClientSide()) {
                     _entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 3));
                  }
               }

               if (entity instanceof StygianZinogreEntity) {
                  StygianZinogreEntity _datEntSetL = (StygianZinogreEntity)entity;
                  _datEntSetL.getEntityData().set(StygianZinogreEntity.DATA_isEnraged, true);
               }

               if (world instanceof ServerLevel) {
                  ServerLevel _level = (ServerLevel)world;
                  _level.sendParticles((SimpleParticleType)UmParticles.DRAGON_FLAME.get(), x, y, z, 345, 2.0D, 2.0D, 2.0D, 0.15D);
               }

               if (world instanceof ServerLevel) {
                  ServerLevel _level = (ServerLevel)world;
                  _level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, x, y, z, 128, 1.35D, 0.0D, 1.35D, 0.75D);
               }

               if (entity instanceof StygianZinogreEntity) {
                  StygianZinogreEntity _datEntSetL = (StygianZinogreEntity)entity;
                  _datEntSetL.getEntityData().set(StygianZinogreEntity.DATA_midSkill, true);
               }

               if (world instanceof Level) {
                  Level _level = (Level)world;
                  if (!_level.isClientSide()) {
                     _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.zinogre.fulgurhowl")), SoundSource.NEUTRAL, 1.0F, 1.0F);
                  } else {
                     _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.zinogre.fulgurhowl")), SoundSource.NEUTRAL, 1.0F, 1.0F, false);
                  }
               }

               if (entity instanceof StygianZinogreEntity) {
                  ((StygianZinogreEntity)entity).setAnimation("animation.zinogre.roar");
               }

               if (entity instanceof LivingEntity) {
                  LivingEntity _entity = (LivingEntity)entity;
                  if (!_entity.level().isClientSide()) {
                     _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, UmCombat.beat(60), 16, false, false));
                  }
               }

               if (entity instanceof StygianZinogreEntity) {
                  StygianZinogreEntity _datEntSetL = (StygianZinogreEntity)entity;
                  _datEntSetL.getEntityData().set(StygianZinogreEntity.DATA_enragedIsTrue, true);
               }

               UmBoot.queueServerWork(70, () -> {
                  if (entity instanceof StygianZinogreEntity _datEntSetL) {
                     _datEntSetL.getEntityData().set(StygianZinogreEntity.DATA_midSkill, false);
                  }

               });
               UmBoot.queueServerWork(10, () -> {
                  if (world instanceof ServerLevel _level) {
                     _level.sendParticles((SimpleParticleType)UmParticles.DRAGON_FLAME.get(), x, y, z, 345, 2.0D, 2.0D, 2.0D, 0.15D);
                  }

                  UmBoot.queueServerWork(10, () -> {
                     if (world instanceof ServerLevel _level) {
                        _level.sendParticles((SimpleParticleType)UmParticles.DRAGON_FLAME.get(), x, y, z, 345, 2.0D, 2.0D, 2.0D, 0.15D);
                     }

                     UmBoot.queueServerWork(10, () -> {
                        if (world instanceof ServerLevel _level) {
                           _level.sendParticles((SimpleParticleType)UmParticles.DRAGON_FLAME.get(), x, y, z, 345, 2.0D, 2.0D, 2.0D, 0.15D);
                        }

                     });
                  });
               });
            }
         }

         if (entity instanceof StygianZinogreEntity) {
            StygianZinogreEntity _datEntSetI = (StygianZinogreEntity)entity;
            _datEntSetI.getEntityData().set(StygianZinogreEntity.DATA_enragedDuration, 800);
         }

      }
   }
}
