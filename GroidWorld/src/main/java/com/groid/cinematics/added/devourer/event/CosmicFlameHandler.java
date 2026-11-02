package com.groid.cinematics.added.devourer.event;

import com.groid.cinematics.added.devourer.DogConfig;
import com.groid.cinematics.added.devourer.registry.ModEffects;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

public final class CosmicFlameHandler {
    private static final float RESISTANCE_STEP = 5.0f;
    private static final float RESISTANCE_SCALE = 25.0f;

    private CosmicFlameHandler() {
    }

    @SubscribeEvent(priority=EventPriority.HIGH)
    public static void onHurt(LivingHurtEvent event) {
        int strip = (Integer)DogConfig.COMMON.cosmicFlameResistanceReduction.get();
        if (strip <= 0) {
            return;
        }
        LivingEntity entity = event.getEntity();
        if (!entity.hasEffect((MobEffect)ModEffects.COSMIC_FLAME.get())) {
            return;
        }
        if (event.getSource().is(DamageTypes.FELL_OUT_OF_WORLD)) {
            return;
        }
        MobEffectInstance resistance = entity.getEffect(MobEffects.DAMAGE_RESISTANCE);
        if (resistance == null) {
            return;
        }
        int level = resistance.getAmplifier() + 1;
        float actual = CosmicFlameHandler.factorFor(level);
        if (actual <= 0.0f) {
            return;
        }
        float wanted = CosmicFlameHandler.factorFor(Math.max(0, level - strip));
        event.setAmount(event.getAmount() * (wanted / actual));
    }

    private static float factorFor(int level) {
        return Mth.clamp((float)((25.0f - (float)level * 5.0f) / 25.0f), (float)0.0f, (float)1.0f);
    }
}

