package com.groid.cinematics.memory;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** What a player has in a kit run: nothing of their own. One class for now (the Warrior); picking a class at the start comes later. */
public final class Kit {
    private Kit() {}

    /** The Labyrinth: no gear at all but one torch and two sticks of chalk. */
    static void bare(ServerPlayer p) {
        p.getInventory().setItem(0, Labyrinth.torch());
        p.getInventory().setItem(1, new ItemStack(Chalk.RED.get()));
        p.getInventory().setItem(2, new ItemStack(Chalk.WHITE.get()));
        p.getInventory().selected = 0;
        p.setHealth(p.getMaxHealth());
        p.getFoodData().setFoodLevel(20);
        p.getFoodData().setSaturation(10f);
        p.inventoryMenu.broadcastChanges();
    }

    public static void give(ServerPlayer p) {
        p.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.LEATHER_HELMET));
        p.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
        p.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.LEATHER_LEGGINGS));
        p.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.LEATHER_BOOTS));
        p.getInventory().setItem(0, new ItemStack(Items.IRON_SWORD));
        p.getInventory().setItem(1, new ItemStack(Items.BOW));
        p.getInventory().setItem(2, new ItemStack(Items.ARROW, 48));
        p.getInventory().setItem(3, new ItemStack(Items.COOKED_BEEF, 8));
        p.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
        p.setHealth(p.getMaxHealth());
        p.getFoodData().setFoodLevel(20);
        p.getFoodData().setSaturation(10f);
        p.inventoryMenu.broadcastChanges();
    }
}
