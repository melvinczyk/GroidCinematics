package com.groid.cinematics.added.legend;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * GROID: the weapons the legends hold, as plain items with their own models (the original's ModItems, cut): Herobrine's three blades, Entity 303's two
 * scythes, Naeus's Dread Blade. Only for the bosses' hands: none of their powers is ported, nothing drops them, no creative tab shows them.
 */
public final class LbItems {
    static final DeferredRegister<Item> REGISTRY = DeferredRegister.create(ForgeRegistries.ITEMS, "groidcinematics");
    public static final RegistryObject<Item> HEROBRINE_VOID_BLADE = REGISTRY.register("lb_herobrine_void_blade", () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> HEROBRINE_RUNE_GREATSWORD = REGISTRY.register("lb_herobrine_rune_greatsword", () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> HEROBRINE_CRIMSON_GREATSWORD = REGISTRY.register("lb_herobrine_crimson_greatsword", () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> ENTITY_303_SCYTHE = REGISTRY.register("lb_entity_303_scythe", () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));
    public static final RegistryObject<Item> ENTITY_303_INFERNO_SCYTHE = REGISTRY.register("lb_entity_303_inferno_scythe", () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));
    public static final RegistryObject<Item> DREAD_BLADE = REGISTRY.register("lb_dread_blade", () -> new Item(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC).fireResistant()));

    private LbItems() {}
}
