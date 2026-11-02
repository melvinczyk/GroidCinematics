package com.groid.cinematics.added.devourer.effect;

import com.groid.cinematics.added.devourer.DogConfig;
import com.groid.cinematics.added.devourer.entity.boss.DevourerHeadEntity;
import com.groid.cinematics.added.devourer.registry.ModDamageTypes;
import java.util.UUID;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class CosmicFlameEffect
extends MobEffect {
    private static final int COLOR = 4178687;
    private static final UUID ARMOR_MODIFIER = UUID.fromString("7c2f5b41-9a3e-4d68-8f10-2b6c9d4e7a31");
    private static final UUID TOUGHNESS_MODIFIER = UUID.fromString("1e8d3a97-64b2-4c05-9d7f-3a5e8c1b6042");
    private static final double TOUGHNESS_SHARE = 0.25;

    public CosmicFlameEffect() {
        super(MobEffectCategory.HARMFUL, 4178687);
    }

    public void addAttributeModifiers(LivingEntity entity, AttributeMap attributes, int amplifier) {
        super.addAttributeModifiers(entity, attributes, amplifier);
        double armor = (Double)DogConfig.COMMON.cosmicFlameArmorReduction.get();
        if (armor <= 0.0) {
            return;
        }
        CosmicFlameEffect.applyReduction(attributes, Attributes.ARMOR, ARMOR_MODIFIER, "Cosmic Flame armor", armor);
        CosmicFlameEffect.applyReduction(attributes, Attributes.ARMOR_TOUGHNESS, TOUGHNESS_MODIFIER, "Cosmic Flame toughness", armor * 0.25);
    }

    public void removeAttributeModifiers(LivingEntity entity, AttributeMap attributes, int amplifier) {
        super.removeAttributeModifiers(entity, attributes, amplifier);
        CosmicFlameEffect.removeReduction(attributes, Attributes.ARMOR, ARMOR_MODIFIER);
        CosmicFlameEffect.removeReduction(attributes, Attributes.ARMOR_TOUGHNESS, TOUGHNESS_MODIFIER);
    }

    private static void applyReduction(AttributeMap attributes, Attribute attribute, UUID id, String name, double amount) {
        AttributeInstance instance = attributes.getInstance(attribute);
        if (instance == null) {
            return;
        }
        instance.removeModifier(id);
        instance.addTransientModifier(new AttributeModifier(id, name, -amount, AttributeModifier.Operation.ADDITION));
    }

    private static void removeReduction(AttributeMap attributes, Attribute attribute, UUID id) {
        AttributeInstance instance = attributes.getInstance(attribute);
        if (instance != null) {
            instance.removeModifier(id);
        }
    }

    public void applyEffectTick(LivingEntity entity, int amplifier) {
        float damage = (((Double)DogConfig.COMMON.cosmicFlameDamage.get()).floatValue() + (float)amplifier) * DevourerHeadEntity.globalDamageMultiplier();
        entity.hurt(ModDamageTypes.fireball(entity.level(), null), damage);
    }

    public boolean isDurationEffectTick(int duration, int amplifier) {
        return duration % (Integer)DogConfig.COMMON.cosmicFlameProcIntervalTicks.get() == 0;
    }
}

