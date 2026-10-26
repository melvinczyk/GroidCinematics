package com.groid.cinematics.compat.roaring.armor;

import com.groid.cinematics.gear.armor.GroidArmorItem;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;

/**
 * The Roaring Knight's armor (and the Kaizo Knight's, its upgrade): which pieces a wearer has on, and what each set does on its own: the
 * Roaring set's Guard (a charge that turns one blow aside into the dark), the Kaizo set's Parry (a key press), and the resistance to the
 * Knight's own dark damage. See {@link RoaringArmorEvents}.
 */
public final class RoaringArmor {
    public static final String ROARING = "roaring", KAIZO = "kaizo";
    public static final int GUARD_MAX_CHARGE = 600;
    public static final String GUARD_CHARGE_TAG = "RoaringKnightGuardCharge";
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    private RoaringArmor() {}

    private static String set(ItemStack stack) {
        return stack.getItem() instanceof GroidArmorItem g ? g.set().id() : "";
    }

    public static boolean isRoaringArmor(ItemStack stack) {
        String s = set(stack);
        return s.equals(ROARING) || s.equals(KAIZO);
    }

    public static boolean isKaizoArmor(ItemStack stack) {
        return set(stack).equals(KAIZO);
    }

    /** All four pieces, of the one set (the Roaring Knight's, or the Kaizo Knight's). */
    public static boolean hasFullSet(LivingEntity e) {
        String helmet = set(e.getItemBySlot(EquipmentSlot.HEAD));
        if (!helmet.equals(ROARING) && !helmet.equals(KAIZO)) return false;
        for (EquipmentSlot slot : SLOTS) if (!set(e.getItemBySlot(slot)).equals(helmet)) return false;
        return true;
    }

    public static boolean hasFullKaizoSet(LivingEntity e) {
        return hasFullSet(e) && isKaizoArmor(e.getItemBySlot(EquipmentSlot.HEAD));
    }

    public static int wornPieces(LivingEntity e) {
        int n = 0;
        for (EquipmentSlot slot : SLOTS) if (isRoaringArmor(e.getItemBySlot(slot))) n++;
        return n;
    }

    /** One for a Roaring Knight piece, two for a Kaizo Knight piece: what the second phase's blows weigh against. */
    public static int protectionUnits(LivingEntity e) {
        int n = 0;
        for (EquipmentSlot slot : SLOTS) {
            ItemStack stack = e.getItemBySlot(slot);
            if (isKaizoArmor(stack)) n += 2;
            else if (isRoaringArmor(stack)) n++;
        }
        return n;
    }

    public static int guardCharge(ItemStack stack) {
        return stack.getOrCreateTag().getInt(GUARD_CHARGE_TAG);
    }

    public static void setGuardCharge(ItemStack stack, int charge) {
        stack.getOrCreateTag().putInt(GUARD_CHARGE_TAG, Math.max(0, Math.min(GUARD_MAX_CHARGE, charge)));
    }

    /** What a piece takes off the Knight's dark damage, in percent (the Kaizo set's twice that). */
    public static int darkReductionPercent(ArmorItem.Type type, boolean kaizo) {
        int base = switch (type) {
            case HELMET, BOOTS -> 35;
            case CHESTPLATE -> 60;
            case LEGGINGS -> 45;
        };
        return kaizo ? base * 2 : base;
    }

    public static int guardChargePerTick(ItemStack chest) {
        return isKaizoArmor(chest) ? 2 : 1;
    }

    public static int guardDurationTicks(ItemStack chest) {
        return isKaizoArmor(chest) ? 200 : 100;
    }

    /** The Kaizo set's parry (its chestplate's cooldown: 20 active ticks of 80), as 0 to 1 for the bar. */
    public static float parryProgress(Player player, float partialTick) {
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!hasFullKaizoSet(player)) return 0.0F;
        float left = player.getCooldowns().getCooldownPercent(chest.getItem(), partialTick);
        float activeThreshold = 0.75F;
        if (left > activeThreshold) return Mth.clamp((left - activeThreshold) / 0.25F, 0.0F, 1.0F);
        return Mth.clamp(1.0F - left / activeThreshold, 0.0F, 1.0F);
    }

    public static boolean isParryActiveClient(Player player) {
        if (!hasFullKaizoSet(player)) return false;
        return player.getCooldowns().getCooldownPercent(player.getItemBySlot(EquipmentSlot.CHEST).getItem(), 0.0F) > 0.75F;
    }
}
