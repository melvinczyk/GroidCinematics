package com.groid.cinematics.added.devourer.effect;

import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

public class DevouredVitalityEffect
extends MobEffect {
    private static final int COLOR = 10377195;
    public static final int FULL_BLOCK_LEVEL = 5;

    public DevouredVitalityEffect() {
        super(MobEffectCategory.HARMFUL, 10377195);
    }

    public static float healingFactor(LivingEntity entity, MobEffect effect) {
        MobEffectInstance instance = entity.getEffect(effect);
        if (instance == null) {
            return 1.0f;
        }
        int level = instance.getAmplifier() + 1;
        return Mth.clamp((float)((float)(5 - level) / 4.0f), (float)0.0f, (float)1.0f);
    }
}

