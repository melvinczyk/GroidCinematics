package com.groid.cinematics.added.unnamed.procedures;

import com.groid.cinematics.added.unnamed.UmCombat;
import java.util.Comparator;
import com.groid.cinematics.added.unnamed.UmBoot;
import com.groid.cinematics.added.unnamed.entity.JyuratodusEntity;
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
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

public class JyuratodusSkillMudBiteProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
      if (entity != null) {
         if (world instanceof Level) {
            Level _level = (Level)world;
            if (!_level.isClientSide()) {
               _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.jyuratodus.scream")), SoundSource.NEUTRAL, 1.0F, 1.0F);
            } else {
               _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.jyuratodus.scream")), SoundSource.NEUTRAL, 1.0F, 1.0F, false);
            }
         }

         if (entity instanceof JyuratodusEntity) {
            ((JyuratodusEntity)entity).setAnimation("animation.jyuratodus.hit2");
         }

         if (entity instanceof LivingEntity) {
            LivingEntity _entity = (LivingEntity)entity;
            if (!_entity.level().isClientSide()) {
               _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, UmCombat.beat(65), 16, false, false));
            }
         }

         UmBoot.queueServerWork(18, () -> {
            if (world instanceof Level _level) {
               if (!_level.isClientSide()) {
                  _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.jyuratodus.mud")), SoundSource.NEUTRAL, 1.0F, 1.0F);
               } else {
                  _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.jyuratodus.mud")), SoundSource.NEUTRAL, 1.0F, 1.0F, false);
               }
            }

            if (world instanceof ServerLevel _level) {
               _level.sendParticles((SimpleParticleType)UmParticles.SPIKE_HIT.get(), (double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(1.0D)), Block.OUTLINE, Fluid.NONE, entity)).getBlockPos().getX(), (double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(1.0D)), Block.OUTLINE, Fluid.NONE, entity)).getBlockPos().getY(), (double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(1.0D)), Block.OUTLINE, Fluid.NONE, entity)).getBlockPos().getZ(), 32, 1.0D, 0.0D, 1.0D, 0.15D);
            }

            if (world instanceof ServerLevel _level) {
               _level.sendParticles((SimpleParticleType)UmParticles.MUD_PARTICLE.get(), (double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(1.0D)), Block.OUTLINE, Fluid.NONE, entity)).getBlockPos().getX(), (double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(1.0D)), Block.OUTLINE, Fluid.NONE, entity)).getBlockPos().getY(), (double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(1.0D)), Block.OUTLINE, Fluid.NONE, entity)).getBlockPos().getZ(), 256, 0.8D, 0.0D, 0.8D, 0.15D);
            }

            Vec3 _center0 = new Vec3((double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(1.0D)), Block.OUTLINE, Fluid.NONE, entity)).getBlockPos().getX(), (double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(1.0D)), Block.OUTLINE, Fluid.NONE, entity)).getBlockPos().getY(), (double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(1.0D)), Block.OUTLINE, Fluid.NONE, entity)).getBlockPos().getZ());

            for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, com.groid.cinematics.added.beast.BeastDamage.area(entity, _center0, 3.5D, com.groid.cinematics.added.beast.BeastDamage.Move.BITE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center0))).toList()) {
               if (entityiterator != entity) {
                  if (entityiterator instanceof LivingEntity) {
                     LivingEntity _livEnt16 = (LivingEntity)entityiterator;
                     if (_livEnt16.isBlocking()) {
                        if (entityiterator instanceof LivingEntity) {
                           LivingEntity _livEnt22 = (LivingEntity)entityiterator;
                           if (_livEnt22.isBlocking() && world instanceof Level) {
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

                  com.groid.cinematics.added.beast.BeastDamage.hurt(entityiterator, new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.GENERIC), entity), entity, com.groid.cinematics.added.beast.BeastDamage.Move.BITE);   // GROID: was 3.0 flat
                  entityiterator.push(entityiterator.getLookAngle().x * 0.45D, 0.75D, entityiterator.getLookAngle().z * 0.45D);
               }
            }

         });
         UmBoot.queueServerWork(30, () -> {
            if (world instanceof Level _level) {
               if (!_level.isClientSide()) {
                  _level.playSound((Player)null, BlockPos.containing(x, y, z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.jyuratodus.special")), SoundSource.NEUTRAL, 1.0F, 1.0F);
               } else {
                  _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:um_entity.jyuratodus.special")), SoundSource.NEUTRAL, 1.0F, 1.0F, false);
               }
            }

            if (world instanceof ServerLevel _level) {
               _level.sendParticles((SimpleParticleType)UmParticles.SPIKE_HIT.get(), (double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(2.0D)), Block.OUTLINE, Fluid.NONE, entity)).getBlockPos().getX(), (double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(2.0D)), Block.OUTLINE, Fluid.NONE, entity)).getBlockPos().getY(), (double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(2.0D)), Block.OUTLINE, Fluid.NONE, entity)).getBlockPos().getZ(), 32, 1.0D, 0.0D, 1.0D, 0.05D);
            }

            if (world instanceof ServerLevel _level) {
               _level.sendParticles(ParticleTypes.GLOW, (double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(2.0D)), Block.OUTLINE, Fluid.NONE, entity)).getBlockPos().getX(), (double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(2.0D)), Block.OUTLINE, Fluid.NONE, entity)).getBlockPos().getY(), (double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(2.0D)), Block.OUTLINE, Fluid.NONE, entity)).getBlockPos().getZ(), 256, 0.8D, 0.0D, 0.8D, 0.15D);
            }

            Vec3 _center1 = new Vec3((double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(2.0D)), Block.OUTLINE, Fluid.NONE, entity)).getBlockPos().getX(), (double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(2.0D)), Block.OUTLINE, Fluid.NONE, entity)).getBlockPos().getY(), (double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(2.0D)), Block.OUTLINE, Fluid.NONE, entity)).getBlockPos().getZ());

            for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, com.groid.cinematics.added.beast.BeastDamage.area(entity, _center1, 3.0D, com.groid.cinematics.added.beast.BeastDamage.Move.BITE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center1))).toList()) {
               if (entityiterator != entity) {
                  if (entityiterator instanceof LivingEntity) {
                     LivingEntity _livEnt39 = (LivingEntity)entityiterator;
                     if (_livEnt39.isBlocking()) {
                        if (entityiterator instanceof LivingEntity) {
                           LivingEntity _livEnt45 = (LivingEntity)entityiterator;
                           if (_livEnt45.isBlocking() && world instanceof Level) {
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

                  com.groid.cinematics.added.beast.BeastDamage.hurt(entityiterator, new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.GENERIC), entity), entity, com.groid.cinematics.added.beast.BeastDamage.Move.BITE);   // GROID: was 5.0 flat
                  entityiterator.push(entityiterator.getLookAngle().x * 0.45D, 1.15D, entityiterator.getLookAngle().z * 0.45D);
               }
            }

         });
         UmBoot.queueServerWork(55, () -> {
            if (world instanceof ServerLevel _level) {
               _level.sendParticles((SimpleParticleType)UmParticles.SPIKE_HIT.get(), (double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(5.0D)), Block.OUTLINE, Fluid.NONE, entity)).getBlockPos().getX(), (double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(1.0D)), Block.OUTLINE, Fluid.NONE, entity)).getBlockPos().getY(), (double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(5.0D)), Block.OUTLINE, Fluid.NONE, entity)).getBlockPos().getZ(), 32, 1.0D, 0.0D, 1.0D, 0.05D);
            }

            if (world instanceof ServerLevel _level) {
               _level.sendParticles((SimpleParticleType)UmParticles.MUD_PARTICLE.get(), (double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(5.0D)), Block.OUTLINE, Fluid.NONE, entity)).getBlockPos().getX(), (double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(1.0D)), Block.OUTLINE, Fluid.NONE, entity)).getBlockPos().getY(), (double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(5.0D)), Block.OUTLINE, Fluid.NONE, entity)).getBlockPos().getZ(), 256, 0.8D, 0.0D, 0.8D, 1.0D);
            }

            Vec3 _center2 = new Vec3((double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(5.0D)), Block.OUTLINE, Fluid.NONE, entity)).getBlockPos().getX(), (double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(1.0D)), Block.OUTLINE, Fluid.NONE, entity)).getBlockPos().getY(), (double)entity.level().clip(new ClipContext(entity.getEyePosition(1.0F), entity.getEyePosition(1.0F).add(entity.getViewVector(1.0F).scale(5.0D)), Block.OUTLINE, Fluid.NONE, entity)).getBlockPos().getZ());

            for(Entity entityiterator : world.getEntitiesOfClass(Entity.class, com.groid.cinematics.added.beast.BeastDamage.area(entity, _center2, 2.5D, com.groid.cinematics.added.beast.BeastDamage.Move.BITE), (e) -> true).stream().sorted(Comparator.comparingDouble((_entcnd) -> _entcnd.distanceToSqr(_center2))).toList()) {
               if (entityiterator != entity) {
                  if (entityiterator instanceof LivingEntity) {
                     LivingEntity _livEnt61 = (LivingEntity)entityiterator;
                     if (_livEnt61.isBlocking()) {
                        if (entityiterator instanceof LivingEntity) {
                           LivingEntity _livEnt67 = (LivingEntity)entityiterator;
                           if (_livEnt67.isBlocking() && world instanceof Level) {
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

                  com.groid.cinematics.added.beast.BeastDamage.hurt(entityiterator, new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.GENERIC), entity), entity, com.groid.cinematics.added.beast.BeastDamage.Move.BITE);   // GROID: was 3.0 flat
                  entityiterator.push(entityiterator.getLookAngle().x * 0.45D, 0.75D, entityiterator.getLookAngle().z * 0.45D);
               }
            }

         });
      }
   }
}
