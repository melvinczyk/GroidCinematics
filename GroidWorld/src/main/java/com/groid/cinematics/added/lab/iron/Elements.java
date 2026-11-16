package com.groid.cinematics.added.lab.iron;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

/** GROID: the elements a player without spells brings to Zaevorath's shields (ZaevorathShieldInteractionRegistry). */
public final class Elements {
    private Elements() {}

    private static ItemStack weapon(DamageSource s) {
        return s.getEntity() instanceof LivingEntity l ? l.getMainHandItem() : ItemStack.EMPTY;
    }

    public static boolean fire(DamageSource s) {
        Entity direct = s.getDirectEntity();
        if (s.is(DamageTypeTags.IS_FIRE)) return true;
        if (direct != null && direct != s.getEntity() && direct.isOnFire()) return true;                     // a burning arrow
        ItemStack w = weapon(s);
        return direct == s.getEntity() && (EnchantmentHelper.getItemEnchantmentLevel(Enchantments.FIRE_ASPECT, w) > 0);
    }

    public static boolean water(DamageSource s) {
        if (s.is(DamageTypes.TRIDENT) || s.is(DamageTypes.DROWN)) return true;
        Entity attacker = s.getEntity();
        return attacker != null && s.getDirectEntity() == attacker && attacker.isInWaterOrRain();
    }

    public static boolean lightning(DamageSource s) {
        if (s.is(DamageTypeTags.IS_LIGHTNING)) return true;
        return EnchantmentHelper.getItemEnchantmentLevel(Enchantments.CHANNELING, weapon(s)) > 0;
    }
}
