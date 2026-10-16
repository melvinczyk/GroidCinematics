package com.groid.cinematics.gear.armor;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;

public record GroidArmorMaterial(ArmorSet set) implements ArmorMaterial {
    // Vanilla per-slot durability bases, indexed by ArmorItem.Type ordinal: helmet, chestplate, leggings, boots.
    private static final int[] BASE = {11, 16, 15, 13};

    @Override public int getDurabilityForType(ArmorItem.Type type) { return BASE[type.ordinal()] * set.durability(); }
    // defense is listed helmet, chestplate, leggings, boots
    @Override public int getDefenseForType(ArmorItem.Type type) {
        return switch (type) {
            case HELMET -> set.defense()[0];
            case CHESTPLATE -> set.defense()[1];
            case LEGGINGS -> set.defense()[2];
            case BOOTS -> set.defense()[3];
        };
    }
    @Override public int getEnchantmentValue() { return 20; }
    @Override public SoundEvent getEquipSound() { return SoundEvents.ARMOR_EQUIP_NETHERITE; }
    @Override public Ingredient getRepairIngredient() { return set.repairIngredient(); }
    @Override public String getName() { return GroidCinematics.MOD_ID + ":" + set.id(); }
    @Override public float getToughness() { return set.toughness(); }
    @Override public float getKnockbackResistance() { return set.knockback(); }
}
