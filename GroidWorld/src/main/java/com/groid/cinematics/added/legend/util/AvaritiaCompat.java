package com.groid.cinematics.added.legend.util;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** GROID (by hand): the original's answers to Avaritia's infinity gear. Avaritia is not in the pack: nobody wears or wields it. */
public final class AvaritiaCompat {
    private AvaritiaCompat() {}

    public static boolean isInfinityArmor(ItemStack stack) {
        return false;
    }

    public static boolean isFullyInfinite(LivingEntity entity) {
        return false;
    }

    public static boolean isWieldingInfinityGear(Player player) {
        return false;
    }

    public static boolean isWearingInfinityBoots(LivingEntity entity) {
        return false;
    }

    public static boolean isWearingInfinityElytra(Player player) {
        return false;
    }

    public static Vec3 avaritiaNeoBootsPush(Player player) {
        return Vec3.ZERO;
    }
}
