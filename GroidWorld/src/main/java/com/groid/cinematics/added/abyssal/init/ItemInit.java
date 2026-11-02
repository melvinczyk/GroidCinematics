package com.groid.cinematics.added.abyssal.init;

import com.groid.cinematics.added.abyssal.init.BlockInit;
import com.groid.cinematics.added.abyssal.init.EntityInit;
import java.util.function.Supplier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryObject;

public class ItemInit {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create((IForgeRegistry)ForgeRegistries.ITEMS, (String)"groidcinematics");
    public static final Supplier<Item> ABYSSAL_CORRUPTER_SPAWN_EGG = ITEMS.register("abyssal_corrupter_spawn_egg", () -> new ForgeSpawnEggItem(EntityInit.ABYSSAL_CORRUPTER, 658706, 6797199, new Item.Properties().rarity(Rarity.EPIC).stacksTo(1)));
    public static final RegistryObject<BlockItem> ABYSSAL_SUMMONING_ALTAR = ITEMS.register("abyssal_summoning_altar", () -> new BlockItem((Block)BlockInit.ABYSSAL_SUMMONING_ALTAR.get(), new Item.Properties().rarity(Rarity.EPIC).stacksTo(1)));
}

