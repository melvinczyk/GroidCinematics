package com.groid.cinematics.added.infinitygolem.procedures;

import java.util.Comparator;
import java.util.List;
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
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

public class IGBaseAttackProcedure {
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
        } else if (actionTicks == 11.0 && actionProgress == 1.0) {
            LivingEntity _livingEntity8;
            LivingEntity _livingEntity7;
            Level _level;
            entity.getPersistentData().putDouble("actionProgress", 2.0);
            if (world instanceof Level) {
                _level = (Level)world;
                if (!_level.isClientSide()) {
                    _level.playSound(null, BlockPos.containing((double)x, (double)y, (double)z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.player.attack.strong")), SoundSource.HOSTILE, 1.0f, 0.5f);
                } else {
                    _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.player.attack.strong")), SoundSource.HOSTILE, 1.0f, 0.5f, false);
                }
            }
            if (world instanceof Level) {
                _level = (Level)world;
                if (!_level.isClientSide()) {
                    _level.playSound(null, BlockPos.containing((double)x, (double)y, (double)z), (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.zombie.attack_iron_door")), SoundSource.HOSTILE, 1.0f, 1.0f);
                } else {
                    _level.playLocalSound(x, y, z, (SoundEvent)ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation("entity.zombie.attack_iron_door")), SoundSource.HOSTILE, 1.0f, 1.0f, false);
                }
            }
            xVector = CalculateFlatViewVectorXProcedure.execute(entity.getYRot());
            zVector = CalculateFlatViewVectorZProcedure.execute(entity.getYRot());
            damage = entity instanceof LivingEntity && (_livingEntity7 = (LivingEntity)entity).getAttributes().hasAttribute(Attributes.ATTACK_DAMAGE) ? _livingEntity7.getAttribute(Attributes.ATTACK_DAMAGE).getValue() : 0.0;
            knockback = entity instanceof LivingEntity && (_livingEntity8 = (LivingEntity)entity).getAttributes().hasAttribute(Attributes.ATTACK_KNOCKBACK) ? _livingEntity8.getAttribute(Attributes.ATTACK_KNOCKBACK).getValue() : 0.0;
            Vec3 _center = new Vec3(x + xVector * 0.5 * (double)entity.getBbWidth(), y + (double)entity.getBbWidth() * 0.5, z + zVector * 0.5 * (double)entity.getBbWidth());
            List<Entity> _entfound = world.getEntitiesOfClass(Entity.class, new AABB(_center, _center).inflate((double)entity.getBbWidth() / 2.0), e -> true).stream().sorted(Comparator.comparingDouble(_entcnd -> _entcnd.distanceToSqr(_center))).toList();
            for (Entity entityiterator : _entfound) {
                LivingEntity _livingEntity18;
                LivingEntity _livingEntity17;
                if (!(entityiterator instanceof LivingEntity) || entityiterator == entity) continue;
                entityiterator.hurt(new DamageSource((Holder)world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.MOB_ATTACK), entity), (float)damage);
                entityiterator.push(xVector * knockback * Math.max(0.0, 0.5 - (entityiterator instanceof LivingEntity && (_livingEntity17 = (LivingEntity)entityiterator).getAttributes().hasAttribute(Attributes.KNOCKBACK_RESISTANCE) ? _livingEntity17.getAttribute(Attributes.KNOCKBACK_RESISTANCE).getValue() : 0.0)), 0.0, zVector * knockback * Math.max(0.0, 0.5 - (entityiterator instanceof LivingEntity && (_livingEntity18 = (LivingEntity)entityiterator).getAttributes().hasAttribute(Attributes.KNOCKBACK_RESISTANCE) ? _livingEntity18.getAttribute(Attributes.KNOCKBACK_RESISTANCE).getValue() : 0.0)));
            }
        } else if (actionTicks == 17.0 && actionProgress == 2.0) {
            LivingEntity _livingEntity23;
            entity.getPersistentData().putDouble("actionProgress", 0.0);
            entity.getPersistentData().putDouble("actionTicks", 0.0);
            if (entity instanceof LivingEntity && (_livingEntity23 = (LivingEntity)entity).getAttributes().hasAttribute((Attribute)InfinitygolemModAttributes.ACTION_STATE.get())) {
                _livingEntity23.getAttribute((Attribute)InfinitygolemModAttributes.ACTION_STATE.get()).setBaseValue(0.0);
            }
        }
    }
}

