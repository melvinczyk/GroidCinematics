/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.commands.arguments.EntityAnchorArgument$Anchor
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Holder
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.SimpleParticleType
 *  net.minecraft.core.registries.Registries
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.damagesource.DamageTypes
 *  net.minecraft.world.effect.MobEffectInstance
 *  net.minecraft.world.effect.MobEffects
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.LevelAccessor
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.registries.ForgeRegistries
 */
package com.groid.cinematics.added.cftd.procedures;

import java.util.Comparator;
import java.util.List;
import com.groid.cinematics.added.cftd.CfBoot;
import com.groid.cinematics.added.cftd.entity.InjuredmarbleguardEntity;
import com.groid.cinematics.added.cftd.CfParticles;
import com.groid.cinematics.added.cftd.procedures.MarbleStateProcedure;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleOptions;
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
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

public class MarbledashProcedure {
    public static void execute(LevelAccessor world, double x, double y, double z, Entity entity) {
        if (entity == null) {
            return;
        }
        double Xpar = 0.0;
        double Ypar = 0.0;
        double Range = 0.0;
        double Zpar = 0.0;
        if (entity.getPersistentData().getDouble("IA") == 30.0) {
            LivingEntity _entity;
            if (entity instanceof LivingEntity && !(_entity = (LivingEntity)entity).level().isClientSide()) {
                _entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 80, 3));
            }
            if (entity instanceof InjuredmarbleguardEntity) {
                ((InjuredmarbleguardEntity)entity).setAnimation("marble_stomp");
            }
            CfBoot.queueServerWork(37, () -> {
                Level _level;
                if (world instanceof Level) {
                    _level = (Level)world;
                    if (!_level.isClientSide()) {
                        _level.playSound(null, BlockPos.containing((double)x, (double)y, (double)z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:cf_cs_stomp1")), SoundSource.NEUTRAL, 1.0f, 1.0f);
                    } else {
                        _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("groidcinematics:cf_cs_stomp1")), SoundSource.NEUTRAL, 1.0f, 1.0f, false);
                    }
                }
                if (world instanceof ServerLevel) {
                    _level = (ServerLevel)world;
                    ((net.minecraft.server.level.ServerLevel)_level).sendParticles((ParticleOptions)((SimpleParticleType)CfParticles.ENERGYSWORD.get()), x, y, z, 70, 3.0, 1.0, 3.0, 0.01);
                }
                Vec3 _center0 = new Vec3(x, y, z);
                List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center0, _center0).inflate(30.0), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center0))).toList();
                for (Entity entityiterator : _entfound) {
                    LivingEntity livingEntity;
                    LivingEntity livingEntity2;
                    LivingEntity livingEntity3;
                    LivingEntity livingEntity4;
                    LivingEntity livingEntity5;
                    LivingEntity livingEntity6;
                    Mob _mobEnt;
                    LivingEntity livingEntity7;
                    LivingEntity livingEntity8;
                    LivingEntity livingEntity9;
                    Mob _mobEnt2;
                    LivingEntity livingEntity10;
                    if (!entity.isAlive()) continue;
                    if (entity instanceof Mob) {
                        Mob _mobEnt3 = (Mob)entity;
                        livingEntity10 = _mobEnt3.getTarget();
                    } else {
                        livingEntity10 = null;
                    }
                    if (livingEntity10 != entityiterator) continue;
                    if (entity instanceof Mob) {
                        _mobEnt2 = (Mob)entity;
                        livingEntity9 = _mobEnt2.getTarget();
                    } else {
                        livingEntity9 = null;
                    }
                    double d = livingEntity9.getX();
                    if (entity instanceof Mob) {
                        _mobEnt2 = (Mob)entity;
                        livingEntity8 = _mobEnt2.getTarget();
                    } else {
                        livingEntity8 = null;
                    }
                    double d2 = livingEntity8.getY();
                    if (entity instanceof Mob) {
                        _mobEnt2 = (Mob)entity;
                        livingEntity7 = _mobEnt2.getTarget();
                    } else {
                        livingEntity7 = null;
                    }
                    entity.lookAt(EntityAnchorArgument.Anchor.EYES, new Vec3(d, d2, livingEntity7.getZ()));
                    if (entity instanceof Mob) {
                        _mobEnt = (Mob)entity;
                        livingEntity6 = _mobEnt.getTarget();
                    } else {
                        livingEntity6 = null;
                    }
                    double d3 = (livingEntity6.getX() - entity.getX()) * 0.35;
                    if (entity instanceof Mob) {
                        _mobEnt2 = (Mob)entity;
                        livingEntity5 = _mobEnt2.getTarget();
                    } else {
                        livingEntity5 = null;
                    }
                    double d4 = d3 - (livingEntity5.getX() - entity.getX()) * 0.05;
                    if (entity instanceof Mob) {
                        _mobEnt = (Mob)entity;
                        livingEntity4 = _mobEnt.getTarget();
                    } else {
                        livingEntity4 = null;
                    }
                    double d5 = (livingEntity4.getY() - entity.getY()) * 0.35;
                    if (entity instanceof Mob) {
                        _mobEnt2 = (Mob)entity;
                        livingEntity3 = _mobEnt2.getTarget();
                    } else {
                        livingEntity3 = null;
                    }
                    double d6 = d5 - (livingEntity3.getY() - entity.getY()) * 0.05 + 0.15;
                    if (entity instanceof Mob) {
                        _mobEnt = (Mob)entity;
                        livingEntity2 = _mobEnt.getTarget();
                    } else {
                        livingEntity2 = null;
                    }
                    double d7 = (livingEntity2.getZ() - entity.getZ()) * 0.35;
                    if (entity instanceof Mob) {
                        _mobEnt2 = (Mob)entity;
                        livingEntity = _mobEnt2.getTarget();
                    } else {
                        livingEntity = null;
                    }
                    entity.setDeltaMovement(new Vec3(d4, d6, d7 - (livingEntity.getZ() - entity.getZ()) * 0.05));
                }
            });
            Vec3 _center1 = new Vec3(x, y, z);
            List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center1, _center1).inflate(6.0), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center1))).toList();
            for (Entity entityiterator : _entfound) {
                if (entityiterator == entity) continue;
                CfBoot.queueServerWork(37, () -> {
                    entityiterator.hurt(new DamageSource((Holder)world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.MOB_ATTACK), entity), 16.0f);
                    if (world instanceof ServerLevel) {
                        ServerLevel _level = (ServerLevel)world;
                        ((net.minecraft.server.level.ServerLevel)_level).sendParticles((ParticleOptions)((SimpleParticleType)CfParticles.ENERGYSWORD.get()), x, y, z, 70, 3.0, 1.0, 3.0, 0.01);
                    }
                });
            }
        }
        if (entity.getPersistentData().getDouble("IA") == 70.0) {
            MarbleStateProcedure.execute(entity);
        }
    }
}

