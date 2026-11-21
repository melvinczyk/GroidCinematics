package com.groid.cinematics.gear.armor;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * One boss's armor set. Models live at {@code geo/armor/<id>.geo.json}, textures at {@code textures/models/armor/<id>.png}
 * (+ {@code _glow.png} if {@code glow}), animation at {@code animations/armor/<id>.animation.json}; items are
 * {@code <id>_helmet|chestplate|leggings|boots}.
 *
 * @param id          the set's name, e.g. "harbinger"
 * @param mod         the mod whose boss drops it: the set only exists when that mod is installed
 * @param boss        the boss entity whose death drops it
 * @param repair      repair material (an item id; netherite ingot if that item is missing)
 * @param durability  multiplier on the vanilla per-slot base (netherite is 37)
 * @param defense     helmet, chestplate, leggings, boots
 * @param pieceChance chance (before looting) that a kill drops one random piece
 * @param glow        whether the set has an emissive layer
 * @param template    whether the boss also always drops a smithing template that upgrades netherite armor into the set
 * @param helmetOnly  the set is a single helmet (the Fairkeepers' heads): no chestplate, leggings or boots are registered
 */
public record ArmorSet(String id, String mod, ResourceLocation boss, ResourceLocation repair, int durability, int[] defense, float toughness,
                       float knockback, float pieceChance, boolean glow, boolean template, boolean helmetOnly) {

    /** A full four-piece set. */
    public ArmorSet(String id, String mod, ResourceLocation boss, ResourceLocation repair, int durability, int[] defense, float toughness,
                    float knockback, float pieceChance, boolean glow, boolean template) {
        this(id, mod, boss, repair, durability, defense, toughness, knockback, pieceChance, glow, template, false);
    }

    public Ingredient repairIngredient() {
        Item item = ForgeRegistries.ITEMS.getValue(repair);
        return Ingredient.of(item == null || item == Items.AIR ? Items.NETHERITE_INGOT : item);
    }

    /** The sets that are another set's looks: the Possessed Paladin's armor in Orion's and in the Paladin of Justice's colours, the Tremorzilla's
     * charred, the Infernal Dragon's burnt to the bone, Paimon's in his gem dust shape. They share its power (Paimon's picks its moves by the look). */
    private static final java.util.Map<String, String> LOOKS = java.util.Map.of("orion", "paladin", "holy", "paladin", "tremor_ash", "tremor", "dragon_bone", "dragon", "paimon_gem", "paimon");

    /** The set whose power this one has (itself, unless it is another set's look). */
    public String power() { return LOOKS.getOrDefault(id, id); }

    public ResourceLocation geo() { return GroidCinematics.id("geo/armor/" + id + ".geo.json"); }
    public ResourceLocation texture() { return GroidCinematics.id("textures/models/armor/" + id + ".png"); }
    public ResourceLocation glowTexture() { return GroidCinematics.id("textures/models/armor/" + id + "_glow.png"); }
    public ResourceLocation animation() { return GroidCinematics.id("animations/armor/" + id + ".animation.json"); }
}
