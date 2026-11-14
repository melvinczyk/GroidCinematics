package com.groid.cinematics.memory.delve;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * The blacksmith (docs/delve/ROGUELIKE.md): a shop on every floor where run gear is paid up a rarity (Apotheosis loot of the next rarity, affixes drawn anew) or
 * reforged (same rarity, affixes drawn anew). A big Fragment sink, and a ceiling the run cannot pass, so the gear never outgrows the orb: the ceiling is the
 * orb's (Artifact rare, Heirloom epic, Esoteric mythic; one more at Difficulty 6) and the floor's (uncommon on the first, a step more each floor, one more in a hard run).
 */
public final class Smith {
    /** Fragments to bring a piece up to rarity {@code i} (index into {@link RunLoot#RARITY}); 0 is not a step. A whole kit to the ceiling is a run's savings. */
    static final int[] UP = {0, 45, 110, 260, 600};

    private Smith() {}

    /** The rarity index (0 common .. 4 mythic) the smith will take a piece to on this floor of a run; {@code orbRank} 0 Artifact, 1 Heirloom, 2 Esoteric ({@code OrbTier.ordinal()}). */
    public static int cap(int orbRank, int pact, boolean hard, int floorNo) {
        int orb = 2 + Math.max(0, Math.min(2, orbRank)) + (pact >= 6 ? 1 : 0);
        int floor = 1 + floorNo + (hard ? 1 : 0);
        return Math.min(4, Math.min(orb, floor));
    }

    /** What the pieces are worth: index into {@link RunLoot#RARITY}, -1 when the piece has no Apotheosis rarity (plain gear). */
    public static int rarity(ItemStack s) {
        CompoundTag tag = s.getTag();
        String r = tag != null && tag.contains("affix_data") ? tag.getCompound("affix_data").getString("rarity") : "";
        for (int i = RunLoot.RARITY.length - 1; i >= 0; i--) if (r.endsWith(RunLoot.RARITY[i])) return i;
        return -1;
    }

    /** Gear the smith will work: a piece of the run's gear pool, or anything with Apotheosis affixes. */
    public static boolean workable(ItemStack s) {
        if (s.isEmpty()) return false;
        var key = ForgeRegistries.ITEMS.getKey(s.getItem());
        return key != null && (GearPool.tierOf(key.toString()) >= 0 || rarity(s) >= 0);
    }

    /** Armour away from the chest is cheaper: a helmet and boots 0.6, leggings 0.8, everything else 1. */
    static double weight(ItemStack s) {
        if (s.getItem() instanceof ArmorItem a) return a.getEquipmentSlot() == EquipmentSlot.HEAD || a.getEquipmentSlot() == EquipmentSlot.FEET ? 0.6 : a.getEquipmentSlot() == EquipmentSlot.LEGS ? 0.8 : 1.0;
        return 1.0;
    }

    /** Fragments to take {@code s} to rarity index {@code target} (before the Difficulty price rise). */
    public static int upPrice(ItemStack s, int target) {
        return (int) Math.round(UP[Math.max(1, Math.min(4, target))] * weight(s));
    }

    /** Fragments to draw {@code s}'s affixes anew at the rarity it has: two fifths of what that rarity cost. */
    public static int rerollPrice(ItemStack s) {
        int r = Math.max(0, rarity(s));
        return (int) Math.round(Math.max(15, UP[Math.max(1, r)] * 0.4) * weight(s));
    }
}
