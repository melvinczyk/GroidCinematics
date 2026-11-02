package com.groid.cinematics.added.asterion.effect;

import com.groid.cinematics.added.asterion.Asterion;
import com.groid.cinematics.added.asterion.port.compat.AttributeCompat;
import com.groid.cinematics.added.asterion.port.compat.EntityCompat;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;

public final class GreekFireBurn {
    private GreekFireBurn() {
    }

    public static void ignite(LivingEntity victim, float seconds) {
        if (!victim.fireImmune() && !victim.hasEffect(MobEffects.FIRE_RESISTANCE)) {
            EntityCompat.ignite((Entity)victim, seconds);
        }
    }

    public static void clearLegacyScar(LivingEntity entity) {
        AttributeInstance health = entity.getAttribute(Attributes.MAX_HEALTH);
        if (health != null) {
            AttributeCompat.remove(health, Asterion.id("singed_scars"));
        }
    }
}

