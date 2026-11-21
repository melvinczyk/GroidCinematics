package com.groid.cinematics.added.asterion.game;

import com.groid.cinematics.added.asterion.Asterion;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;

public final class BossGunDamage {
    private static final TagKey<DamageType> GUN_DAMAGE = TagKey.create((ResourceKey)Registries.DAMAGE_TYPE, (ResourceLocation)Asterion.id("gun_damage"));

    private BossGunDamage() {
    }

    public static float scale(DamageSource source, float amount) {
        return source.is(GUN_DAMAGE) ? amount * 0.5f : amount;
    }
}

