/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.groid.cinematics.added.lab.iron.ISSDamageTypes
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.damagesource.DamageType
 *  net.minecraft.world.damagesource.DamageTypes
 */
package com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss;

import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.ZaevorathBossEntity;
import com.groid.cinematics.added.lab.util.TravelopticsDamageTypes;
import com.groid.cinematics.added.lab.iron.ISSDamageTypes;
import java.util.Set;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;

public class ZaevorathShieldInteractionRegistry {
    public static final Set<ResourceKey<DamageType>> ENVIRONMENTAL_IMMUNITIES = Set.of(DamageTypes.IN_FIRE, DamageTypes.ON_FIRE, DamageTypes.LAVA, DamageTypes.CACTUS, DamageTypes.EXPLOSION, DamageTypes.IN_WALL, DamageTypes.STARVE, DamageTypes.DROWN, DamageTypes.SWEET_BERRY_BUSH, DamageTypes.FREEZE);

    public static boolean canDamageShield(ZaevorathBossEntity.ShieldElement shieldElement, DamageSource source) {
        return switch (shieldElement) {
            default -> throw new IncompatibleClassChangeError();
            case NATURE -> source.is(ISSDamageTypes.FIRE_MAGIC) || com.groid.cinematics.added.lab.iron.Elements.fire(source);
            case FIRE -> source.is(TravelopticsDamageTypes.AQUA_MAGIC) || com.groid.cinematics.added.lab.iron.Elements.water(source);
            case AQUA -> source.is(ISSDamageTypes.LIGHTNING_MAGIC) || com.groid.cinematics.added.lab.iron.Elements.lightning(source);
        };
    }

    public static boolean canHealShield(ZaevorathBossEntity.ShieldElement shieldElement, DamageSource source) {
        return switch (shieldElement) {
            default -> throw new IncompatibleClassChangeError();
            case NATURE -> source.is(ISSDamageTypes.NATURE_MAGIC);
            case FIRE -> source.is(ISSDamageTypes.FIRE_MAGIC);
            case AQUA -> source.is(TravelopticsDamageTypes.AQUA_MAGIC);
        };
    }

    public static boolean canDamageHealth(DamageSource source) {
        return source.is(DamageTypes.PLAYER_ATTACK) || source.is(DamageTypes.MOB_ATTACK) || source.is(DamageTypes.MOB_ATTACK_NO_AGGRO);
    }

    public static boolean isEnvironmentalDamage(DamageSource source) {
        return ENVIRONMENTAL_IMMUNITIES.stream().anyMatch(arg_0 -> ((DamageSource)source).is(arg_0));
    }
}

