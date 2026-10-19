package com.groid.cinematics.gear.weapon;

import com.groid.cinematics.gear.armor.power.Powers;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * What a boss's own weapon lets its holder do: his moves, on right-click ({@link Weapons#FIRST}) and sneak + right-click
 * ({@link Weapons#SECOND}), and, for a weapon he wields in more than one form (Helvar's, steel and soul), the form it is in: swap hands
 * (F) turns it from one to the other, and each form has its own two moves. One per weapon, registered by the boss mod's compat (so only
 * class-loaded with that mod) through {@link Weapons#register}. Server side; the weapon is the boss mod's own item, left as it is.
 */
public abstract class WeaponArt {
    /** How many forms the weapon has (1: none to switch between). */
    public int forms() {
        return 1;
    }

    /** Ticks before {@code move} (of {@code form}) can be used again. */
    public abstract int cooldown(int form, int move);

    /** The move begins. False if it cannot now (nothing to aim at): no cooldown is spent. */
    public abstract boolean use(ServerPlayer p, ItemStack weapon, int form, int move, Powers.Use u);

    /** The weapon has turned to {@code form} in the holder's hand (the flourish, the sound). */
    public void formed(ServerPlayer p, ItemStack weapon, int form) {}

    /** The holder struck {@code v} with it, for {@code amount}: what it deals instead (the form's own edge). */
    public float strike(ServerPlayer p, ItemStack weapon, int form, LivingEntity v, float amount) {
        return amount;
    }

    /** Whether the item's own held use (a block, a parry, a charge) may still begin; false: it never does. */
    public boolean itemUse() {
        return true;
    }

    /** Every tick it is held in the main hand. */
    public void held(ServerPlayer p, ItemStack weapon, int form, Powers.Use u) {}
}
