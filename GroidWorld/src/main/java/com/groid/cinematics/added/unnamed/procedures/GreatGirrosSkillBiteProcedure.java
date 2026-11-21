package com.groid.cinematics.added.unnamed.procedures;

import com.groid.cinematics.added.unnamed.UmCombat;
import java.util.Comparator;
import com.groid.cinematics.added.unnamed.UmBoot;
import com.groid.cinematics.added.unnamed.entity.GreatGirrosEntity;
import com.groid.cinematics.added.unnamed.UmMobEffects;
import com.groid.cinematics.added.unnamed.UmParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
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
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

public class GreatGirrosSkillBiteProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         if (world instanceof Level) {
            Level _level = (Level)world;
            if (!_level.isClientSide()) {
               _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.great_girros.prepare_spit")), SoundSource.NEUTRAL, 1.0F, 1.0F);
            } else {
               _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.great_girros.prepare_spit")), SoundSource.NEUTRAL, 1.0F, 1.0F, false);
            }
         }

         if (entity instanceof GreatGirrosEntity) {
            ((GreatGirrosEntity)entity).setAnimation("animation.great_girros.hit1");
         }

         if (entity instanceof LivingEntity) {
            LivingEntity _entity = (LivingEntity)entity;
            if (!_entity.level().isClientSide()) {
               _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, UmCombat.beat(35), 16, false, false));
            }
         }

         UmBoot.queueServerWork(17, () -> {
            if (world instanceof Level _level) {
               if (!_level.isClientSide()) {
                  _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.great_girros.aggressive_roar")), SoundSource.HOSTILE, 1.25F, 1.0F);
               } else {
                  _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.great_girros.aggressive_roar")), SoundSource.HOSTILE, 1.25F, 1.0F, false);
               }
            }

            if (world instanceof ServerLevel _level) {
               _level.sendParticles((SimpleParticleType)UmParticles.CIRCLE_HIT.get(), x, y + 2.0D, z, 80, 0.15D, 0.0D, 0.15D, 0.1D);
            }

            if (world instanceof ServerLevel _level) {
               _level.sendParticles(ParticleTypes.SQUID_INK, x, y + 2.0D, z, 80, 0.15D, 0.0D, 0.15D, 0.1D);
            }

            Vec3 _center = new Vec3((double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(2.0D)), Block.OUTLINE, Fluid.NONE, entity)).getBlockPos().getX(), (double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(2.0D)), Block.OUTLINE, Fluid.NONE, entity)).getBlockPos().getY(), (double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(2.0D)), Block.OUTLINE, Fluid.NONE, entity)).getBlockPos().getZ());

            for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, com.groid.cinematics.added.beast.BeastDamage.area(entity, _center, 4.0D, com.groid.cinematics.added.beast.BeastDamage.Move.BITE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center))).toList()) {
               if (entityiterator != entity) {
                  if (entityiterator instanceof LivingEntity) {
                     LivingEntity _livEnt10 = (LivingEntity)entityiterator;
                     if (_livEnt10.isBlocking()) {
                        if (entityiterator instanceof LivingEntity) {
                           LivingEntity _livEnt25 = (LivingEntity)entityiterator;
                           if (_livEnt25.isBlocking() && world instanceof Level) {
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

                  int var10000;
                  if (entity instanceof GreatGirrosEntity) {
                     GreatGirrosEntity _datEntI = (GreatGirrosEntity)entity;
                     var10000 = _datEntI.getEntityData().get(GreatGirrosEntity.DATA_paralysisMeter);
                  } else {
                     var10000 = 0;
                  }

                  if (var10000 >= 100) {
                     if (entity instanceof GreatGirrosEntity) {
                        GreatGirrosEntity _datEntSetI = (GreatGirrosEntity)entity;
                        _datEntSetI.getEntityData().set(GreatGirrosEntity.DATA_paralysisMeter, 0);
                     }

                     if (entityiterator instanceof LivingEntity) {
                        LivingEntity _entity = (LivingEntity)entityiterator;
                        if (!_entity.level().isClientSide()) {
                           _entity.addEffect(new MobEffectInstance((MobEffect)UmMobEffects.PARALYSIS.get(), 200, 0, false, true));
                        }
                     }
                  }

                  if (entity instanceof GreatGirrosEntity) {
                     GreatGirrosEntity _datEntSetI = (GreatGirrosEntity)entity;
                     SynchedEntityData var23 = _datEntSetI.getEntityData();
                     EntityDataAccessor var10001 = GreatGirrosEntity.DATA_paralysisMeter;
                     int var10002;
                     if (entity instanceof GreatGirrosEntity) {
                        GreatGirrosEntity _datEntI = (GreatGirrosEntity)entity;
                        var10002 = _datEntI.getEntityData().get(GreatGirrosEntity.DATA_paralysisMeter);
                     } else {
                        var10002 = 0;
                     }

                     var23.set(var10001, var10002 + 40);
                  }

                  com.groid.cinematics.added.beast.BeastDamage.hurt(entityiterator, new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.GENERIC), entity), entity, com.groid.cinematics.added.beast.BeastDamage.Move.BITE);   // GROID: was 6.0 flat
                  entityiterator.setDeltaMovement(new Vec3(entityiterator.getDeltaMovement().x() - entityiterator.getLookAngle().x * 1.0D, entityiterator.getDeltaMovement().y() + 0.8D - entityiterator.getLookAngle().y * 0.25D, entityiterator.getDeltaMovement().z() - entityiterator.getLookAngle().z * 1.0D));
               }
            }

         });
      }
   }
}
