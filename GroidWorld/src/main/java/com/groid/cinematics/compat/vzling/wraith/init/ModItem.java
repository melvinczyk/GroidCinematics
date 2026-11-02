package com.groid.cinematics.compat.vzling.wraith.init;

import com.groid.cinematics.compat.vzling.wraith.item.WraithGreatswordItem;
import com.groid.cinematics.compat.vzling.wraith.item.WraithMaceItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/**
 * GROID: only what the Wraith holds and wears. His mace and greatsword are his own gear here (their weapon skills, the helmet, tokens, relics, the altar and
 * the discs are not ported); the heart is the glowing core drawn in his chest. None is in a creative tab: a memory boss drops nothing.
 */
public final class ModItem {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, "groidcinematics");
    public static final RegistryObject<Item> WRAITH_MACE = ITEMS.register("wraith_mace", () -> new WraithMaceItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> WRAITH_GREATSWORD = ITEMS.register("wraith_greatsword", () -> new WraithGreatswordItem(new Item.Properties().stacksTo(1).rarity(Rarity.UNCOMMON)));
    public static final RegistryObject<Item> WRAITH_HEART = ITEMS.register("heart_of_the_wraith", () -> new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));

    private ModItem() {}
}
