package com.groid.cinematics.added.archaion.effect;

import com.groid.cinematics.added.archaion.Archaion;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class ArmorBreakEffect
extends MobEffect {
    private static final double REDUCTION_PER_LEVEL = 0.05;

    public ArmorBreakEffect(MobEffectCategory category, int color) {
        super(category, color);
        this.addAttributeModifier(Attributes.ARMOR, "7f3f0d4e-5b0a-4f57-9a43-0a1c3b6e0001", -0.05, AttributeModifier.Operation.MULTIPLY_TOTAL);
        this.addAttributeModifier(Attributes.ARMOR_TOUGHNESS, "7f3f0d4e-5b0a-4f57-9a43-0a1c3b6e0002", -0.05, AttributeModifier.Operation.MULTIPLY_TOTAL);
    }
}

