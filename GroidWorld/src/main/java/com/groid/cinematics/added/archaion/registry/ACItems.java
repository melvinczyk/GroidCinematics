package com.groid.cinematics.added.archaion.registry;

import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

/** GROID: only the block items are ported (the dungeon blocks); none of Archaion's own items. */
public class ACItems {
    public static final DeferredRegister<Item> ITEM = DeferredRegister.create(ForgeRegistries.ITEMS, "groidcinematics");
}
