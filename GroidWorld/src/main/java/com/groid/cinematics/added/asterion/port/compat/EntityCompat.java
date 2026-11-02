package com.groid.cinematics.added.asterion.port.compat;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class EntityCompat {
    public static double reach(Player player) {
        return player.isCreative() ? 5.0 : 3.0;
    }

    public static void ignite(Entity entity, float seconds) {
        entity.setSecondsOnFire((int)Math.ceil(seconds));
    }

    public static void igniteTicks(Entity entity, int ticks) {
        entity.setRemainingFireTicks(Math.max(entity.getRemainingFireTicks(), ticks));
    }

    public static void hurtAndBreak(ItemStack stack, int amount, LivingEntity entity, EquipmentSlot slot) {
        stack.hurtAndBreak(amount, entity, e -> e.broadcastBreakEvent(slot));
    }

    public static void broken(LivingEntity entity, Item item, EquipmentSlot slot) {
        entity.broadcastBreakEvent(slot);
    }
}

