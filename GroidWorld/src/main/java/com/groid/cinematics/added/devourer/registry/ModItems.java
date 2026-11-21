package com.groid.cinematics.added.devourer.registry;

import com.groid.cinematics.added.devourer.item.DevourerSummonItem;
import com.groid.cinematics.added.devourer.item.DraconicSoulFragmentItem;
import com.groid.cinematics.added.devourer.registry.ModSounds;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryObject;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create((IForgeRegistry)ForgeRegistries.ITEMS, (String)"groidcinematics");
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create((ResourceKey)Registries.CREATIVE_MODE_TAB, (String)"groidcinematics");
    public static final RegistryObject<Item> COSMIC_WORM = ITEMS.register("cosmic_worm", () -> new DevourerSummonItem(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC)));
    public static final RegistryObject<Item> DRACONIC_SOUL_FRAGMENT = ITEMS.register("draconic_soul_fragment", () -> new DraconicSoulFragmentItem(new Item.Properties().rarity(Rarity.RARE)));
    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("groidcinematics", () -> CreativeModeTab.builder().title((Component)Component.translatable((String)"itemGroup.groidcinematics.devourer")).icon(() -> new ItemStack((ItemLike)COSMIC_WORM.get())).displayItems((params, output) -> {
        output.accept((ItemLike)COSMIC_WORM.get());
        output.accept((ItemLike)DRACONIC_SOUL_FRAGMENT.get());
    }).build());

    private ModItems() {
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
        TABS.register(modEventBus);
    }
}

