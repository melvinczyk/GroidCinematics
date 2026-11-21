package com.groid.cinematics.added.unnamed.procedures;

import com.groid.cinematics.added.unnamed.UmCombat;
import java.util.Comparator;
import com.groid.cinematics.added.unnamed.UmBoot;
import com.groid.cinematics.added.unnamed.entity.BarrothEntity;
import com.groid.cinematics.added.unnamed.UmParticles;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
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

public class BarrothSkillTailSlamProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         if (world instanceof Level) {
            Level _level = (Level)world;
            if (!_level.isClientSide()) {
               _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.barroth.small_roar")), SoundSource.NEUTRAL, 1.0F, 1.0F);
            } else {
               _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.barroth.small_roar")), SoundSource.NEUTRAL, 1.0F, 1.0F, false);
            }
         }

         if (entity instanceof BarrothEntity) {
            ((BarrothEntity)entity).setAnimation("animation.barroth.hit2");
         }

         if (entity instanceof LivingEntity) {
            LivingEntity _entity = (LivingEntity)entity;
            if (!_entity.level().isClientSide()) {
               _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, UmCombat.beat(95), 16, false, false));
            }
         }

         UmBoot.queueServerWork(55, () -> {
            if (world instanceof Level _level) {
               if (!_level.isClientSide()) {
                  _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.warden.attack_impact")), SoundSource.NEUTRAL, 1.25F, 1.0F);
               } else {
                  _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.warden.attack_impact")), SoundSource.NEUTRAL, 1.25F, 1.0F, false);
               }
            }

            if (world instanceof ServerLevel _level) {
               _level.sendParticles((SimpleParticleType)UmParticles.SPIKE_HIT.get(), x, y, z, 32, 1.0D, 0.0D, 1.0D, 0.15D);
            }

            if (world instanceof ServerLevel _level) {
               _level.sendParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, x, y, z, 64, 1.0D, 0.0D, 1.0D, 1.15D);
            }

            Vec3 _center = new Vec3(x, y, z);

            for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, com.groid.cinematics.added.beast.BeastDamage.area(entity, _center, 5.0D, com.groid.cinematics.added.beast.BeastDamage.Move.TAIL), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center))).toList()) {
               if (entityiterator != entity) {
                  if (entityiterator instanceof LivingEntity) {
                     LivingEntity _livEnt7 = (LivingEntity)entityiterator;
                     if (_livEnt7.isBlocking()) {
                        if (entityiterator instanceof LivingEntity) {
                           LivingEntity _livEnt13 = (LivingEntity)entityiterator;
                           if (_livEnt13.isBlocking() && world instanceof Level) {
                              Level _level = (Level)world;
                              if (!_level.isClientSide()) {
                                 _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("item.shield.block")), SoundSource.NEUTRAL, 1.0F, 1.0F);
                              } else {
                                 _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("item.shield.block")), SoundSource.NEUTRAL, 1.0F, 1.0F, false);
                              }
                           }
                        }
                        continue;
                     }
                  }

                  com.groid.cinematics.added.beast.BeastDamage.hurt(entityiterator, new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.GENERIC), entity), entity, com.groid.cinematics.added.beast.BeastDamage.Move.TAIL);   // GROID: was 6.0 flat
                  entityiterator.push(entityiterator.getLookAngle().x * 0.25D, 0.35D, entityiterator.getLookAngle().z * 0.25D);
               }
            }

         });
      }
   }
}
