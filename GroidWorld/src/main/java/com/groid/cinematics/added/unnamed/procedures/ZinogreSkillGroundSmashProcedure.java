package com.groid.cinematics.added.unnamed.procedures;

import com.groid.cinematics.added.unnamed.UmCombat;
import java.util.Comparator;
import com.groid.cinematics.added.unnamed.UmBoot;
import com.groid.cinematics.added.unnamed.entity.ZinogreEntity;
import com.groid.cinematics.added.unnamed.UmMobEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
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

public class ZinogreSkillGroundSmashProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         if (world instanceof Level) {
            Level _level = (Level)world;
            if (!_level.isClientSide()) {
               _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.zinogre.heavy")), SoundSource.NEUTRAL, 1.0F, 1.0F);
            } else {
               _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.zinogre.heavy")), SoundSource.NEUTRAL, 1.0F, 1.0F, false);
            }
         }

         if (entity instanceof ZinogreEntity) {
            ((ZinogreEntity)entity).setAnimation("animation.zinogre.hit1");
         }

         if (entity instanceof LivingEntity) {
            LivingEntity _entity = (LivingEntity)entity;
            if (!_entity.level().isClientSide()) {
               _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, UmCombat.beat(35), 30, false, false));
            }
         }

         UmBoot.queueServerWork(30, () -> {
            if (entity instanceof LivingEntity _entity) {
               if (!_entity.level().isClientSide()) {
                  _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, UmCombat.beat(50), 30, false, false));
               }
            }

            if (world instanceof Level _level) {
               if (!_level.isClientSide()) {
                  _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.generic.explode")), SoundSource.NEUTRAL, 1.0F, 1.0F);
               } else {
                  _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.generic.explode")), SoundSource.NEUTRAL, 1.0F, 1.0F, false);
               }
            }

            if (world instanceof ServerLevel _level) {
               _level.sendParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, x, y, z, 350, 0.0D, 0.3D, 0.0D, 2.5D);
            }

            if (world instanceof ServerLevel _level) {
               _level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, x, y, z, 250, 0.0D, 0.3D, 0.0D, 2.5D);
            }

            Vec3 _center = new Vec3(x, y, z);

            for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, com.groid.cinematics.added.beast.BeastDamage.area(entity, _center, 7.0D, com.groid.cinematics.added.beast.BeastDamage.Move.SLAM), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center))).toList()) {
               if (entityiterator != entity) {
                  if (entityiterator instanceof LivingEntity) {
                     LivingEntity _livEnt8 = (LivingEntity)entityiterator;
                     if (_livEnt8.isBlocking()) {
                        if (entityiterator instanceof LivingEntity) {
                           LivingEntity _livEnt20 = (LivingEntity)entityiterator;
                           if (_livEnt20.isBlocking() && world instanceof Level) {
                              Level _level = (Level)world;
                              if (!_level.isClientSide()) {
                                 _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("item.shield.break")), SoundSource.NEUTRAL, 1.0F, 1.0F);
                              } else {
                                 _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("item.shield.break")), SoundSource.NEUTRAL, 1.0F, 1.0F, false);
                              }
                           }
                        }
                        continue;
                     }
                  }

                  boolean var10000;
                  label61: {
                     com.groid.cinematics.added.beast.BeastDamage.hurt(entityiterator, new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.GENERIC), entity), entity, com.groid.cinematics.added.beast.BeastDamage.Move.SLAM);   // GROID: was 14.0 flat
                     entityiterator.setDeltaMovement(new Vec3(entityiterator.getDeltaMovement().x() - entityiterator.getLookAngle().x * 0.0D, entityiterator.getDeltaMovement().y() + 1.0D - entityiterator.getLookAngle().y * 1.45D, entityiterator.getDeltaMovement().z() - entityiterator.getLookAngle().z * 0.0D));
                     if (entity instanceof ZinogreEntity) {
                        ZinogreEntity _datEntL18 = (ZinogreEntity)entity;
                        if (_datEntL18.getEntityData().get(ZinogreEntity.DATA_enragedIsTrue)) {
                           var10000 = true;
                           break label61;
                        }
                     }

                     var10000 = false;
                  }

                  if (var10000 && entityiterator instanceof LivingEntity) {
                     LivingEntity _entity = (LivingEntity)entityiterator;
                     if (!_entity.level().isClientSide()) {
                        _entity.addEffect(new MobEffectInstance((MobEffect)UmMobEffects.THUNDERBLIGHT.get(), 180, 0));
                     }
                  }
               }
            }

         });
      }
   }
}
