/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.groid.cinematics.added.lab.iron.AttributeRegistry
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.SimpleParticleType
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.effect.MobEffect
 *  net.minecraft.world.effect.MobEffectCategory
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.ai.attributes.Attribute
 *  net.minecraft.world.entity.ai.attributes.AttributeModifier$Operation
 *  net.minecraft.world.level.Level
 */
package com.groid.cinematics.added.lab.effects;

import com.groid.cinematics.added.lab.LabParticles;
import com.groid.cinematics.added.lab.iron.AttributeRegistry;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.level.Level;

public class ManaWitherEffect
extends MobEffect {
    public ManaWitherEffect() {
        super(MobEffectCategory.HARMFUL, 4886754);
        this.addAttributeModifier(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE, "e8f23a45-6b1c-4d89-9f2e-3c4d5e6f7a8b", -0.1, AttributeModifier.Operation.MULTIPLY_TOTAL);
    }

    public void applyEffectTick(LivingEntity entity, int amplifier) {
        Level level;
        if (!entity.level().isClientSide() && (level = entity.level()) instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)level;
            double offsetX = (entity.getRandom().nextDouble() - 0.5) * (double)entity.getBbWidth();
            double offsetY = entity.getRandom().nextDouble() * (double)entity.getBbHeight();
            double offsetZ = (entity.getRandom().nextDouble() - 0.5) * (double)entity.getBbWidth();
            serverLevel.sendParticles((ParticleOptions)((SimpleParticleType)LabParticles.WATER_BUBBLE_ENERGY_PARTICLE.get()), entity.getX() + offsetX, entity.getY() + offsetY, entity.getZ() + offsetZ, 1, 0.0, 0.1, 0.0, 0.02);
        }
    }

    public boolean isDurationEffectTick(int duration, int amplifier) {
        return duration % 3 == 0;
    }
}

