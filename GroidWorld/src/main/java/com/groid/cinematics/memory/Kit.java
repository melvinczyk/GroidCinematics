package com.groid.cinematics.memory;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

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

    /** A delve run: the class's own kit is handed out by {@code Classes.equip} (a second kit here once put a stray set of armour on every class). Only the body is made ready. */
    public static void give(ServerPlayer p) {
        p.setHealth(p.getMaxHealth());
        p.getFoodData().setFoodLevel(20);
        p.getFoodData().setSaturation(10f);
        p.inventoryMenu.broadcastChanges();
    }
}
