package com.groid.cinematics.added.infinitygolem.procedures;

import com.groid.cinematics.added.infinitygolem.init.InfinitygolemModAttributes;
import com.groid.cinematics.added.infinitygolem.procedures.CalculateFlatViewVectorXProcedure;
import com.groid.cinematics.added.infinitygolem.procedures.CalculateFlatViewVectorZProcedure;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.registries.ForgeRegistries;

public class IGUpperAtProcedure {
    public static void execute(LevelAccessor world, double x, double y, double z, Entity entity, double actionProgress, double actionTicks) {
        if (entity == null) {
            return;
        }
        double xVector = 0.0;
        double zVector = 0.0;
        double damage = 0.0;
        double knockback = 0.0;
        if (actionTicks == 4.0 && actionProgress == 0.0) {
            entity.getPersistentData().putDouble("actionProgress", 1.0);
            if (world instanceof Level) {
                Level _level = (Level)world;
                if (!_level.isClientSide()) {
                    _level.playSound(null, BlockPos.containing((double)x, (double)y, (double)z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.iron_door.close")), SoundSource.HOSTILE, 1.0f, 0.5f);
                } else {
                    _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("block.iron_door.close")), SoundSource.HOSTILE, 1.0f, 0.5f, false);
                }
            }
        } else if (actionTicks == 16.0 && actionProgress == 1.0) {
            LivingEntity _livingEntity8;
            LivingEntity _livingEntity7;
            Level _level;
            entity.getPersistentData().putDouble("actionProgress", 2.0);
            if (world instanceof Level) {
                _level = (Level)world;
                if (!_level.isClientSide()) {
                    _level.playSound(null, BlockPos.containing((double)x, (double)y, (double)z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.iron_golem.attack")), SoundSource.HOSTILE, 1.0f, 1.5f);
                } else {
                    _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.iron_golem.attack")), SoundSource.HOSTILE, 1.0f, 1.5f, false);
                }
            }
            if (world instanceof Level) {
                _level = (Level)world;
                if (!_level.isClientSide()) {
                    _level.playSound(null, BlockPos.containing((double)x, (double)y, (double)z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.warden.attack_impact")), SoundSource.HOSTILE, 1.0f, 2.0f);
                } else {
                    _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.warden.attack_impact")), SoundSource.HOSTILE, 1.0f, 2.0f, false);
                }
            }
            xVector = CalculateFlatViewVectorXProcedure.execute(entity.getYRot());
            zVector = CalculateFlatViewVectorZProcedure.execute(entity.getYRot());
            damage = (entity instanceof LivingEntity && (_livingEntity7 = (LivingEntity)entity).getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity7.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0.0) * 1.5;
            knockback = (entity instanceof LivingEntity && (_livingEntity8 = (LivingEntity)entity).getAttributes().hasAttribute(Attributes.ATTACK_KNOCKBACK) ? _livingEntity8.getAttribute(Attributes.ATTACK_KNOCKBACK).getValue() : 0.0) * 0.4;
            for (Entity entityiterator : world.getEntities(entity, new AABB(x + (double)entity.getBbWidth() * (0.5 * xVector + 0.5), y, z + (double)entity.getBbWidth() * (0.5 * zVector + 0.5), x + (double)entity.getBbWidth() * (0.5 * xVector - 0.5), y + (double)entity.getBbHeight(), z + (double)entity.getBbWidth() * (0.5 * zVector - 0.5)))) {
                LivingEntity _livingEntity19;
                LivingEntity _livingEntity18;
                LivingEntity _livingEntity17;
                if (!(entityiterator instanceof LivingEntity)) continue;
                entityiterator.hurt(new DamageSource((Holder)world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.MOB_ATTACK), entity), (float)damage);
                entityiterator.push(xVector * knockback * Math.max(0.0, 1.0 - (entityiterator instanceof LivingEntity && (_livingEntity17 = (LivingEntity)entityiterator).getAttributes().hasAttribute(Attributes.KNOCKBACK_RESISTANCE) ? _livingEntity17.getAttribute(Attributes.KNOCKBACK_RESISTANCE).getValue() : 0.0)), knockback * Math.max(0.2, 1.0 - (entityiterator instanceof LivingEntity && (_livingEntity18 = (LivingEntity)entityiterator).getAttributes().hasAttribute(Attributes.KNOCKBACK_RESISTANCE) ? _livingEntity18.getAttribute(Attributes.KNOCKBACK_RESISTANCE).getValue() : 0.0)), zVector * knockback * Math.max(0.0, 1.0 - (entityiterator instanceof LivingEntity && (_livingEntity19 = (LivingEntity)entityiterator).getAttributes().hasAttribute(Attributes.KNOCKBACK_RESISTANCE) ? _livingEntity19.getAttribute(Attributes.KNOCKBACK_RESISTANCE).getValue() : 0.0)));
            }
        } else if (actionTicks == 24.0 && actionProgress == 2.0) {
            LivingEntity _livingEntity24;
            entity.getPersistentData().putDouble("actionProgress", 0.0);
            entity.getPersistentData().putDouble("actionTicks", 0.0);
            if (entity instanceof LivingEntity && (_livingEntity24 = (LivingEntity)entity).getAttributes().hasAttribute((Attribute)InfinitygolemModAttributes.ACTION_STATE.get())) {
                _livingEntity24.getAttribute((Attribute)InfinitygolemModAttributes.ACTION_STATE.get()).setBaseValue(0.0);
            }
        }
    }
}

