package com.groid.cinematics.added.asterion.game;

import com.groid.cinematics.added.asterion.Asterion;
import com.groid.cinematics.added.asterion.port.compat.AsterionRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;

/** GROID: the three things the Minotaur drops (Asterion's content class also held its skeleton, trophy block and creative tab, which are not ported). */
public final class AncientContent {
    public static final Item ANCIENT_BONE = AsterionRegistry.register(BuiltInRegistries.ITEM, Asterion.id("ancient_bone"), new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final Item MINOTAUR_HIDE = AsterionRegistry.register(BuiltInRegistries.ITEM, Asterion.id("minotaur_hide"), new Item(new Item.Properties().rarity(Rarity.UNCOMMON)));
    public static final Item MINOTAUR_TROPHY_ITEM = AsterionRegistry.register(BuiltInRegistries.ITEM, Asterion.id("minotaur_trophy"), new Item(new Item.Properties().rarity(Rarity.RARE)));

    private AncientContent() {}
}
