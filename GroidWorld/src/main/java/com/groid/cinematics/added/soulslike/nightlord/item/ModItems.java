package com.groid.cinematics.added.soulslike.nightlord.item;

import com.groid.cinematics.added.soulslike.melkor.item.MelkorItems;
import com.groid.cinematics.added.soulslike.nightlord.entity.ModEntities;
import com.groid.cinematics.added.soulslike.nightlord.item.DarkMoonGreatswordItem;
import com.groid.cinematics.added.soulslike.nightlord.item.NightlordSpawnEggItem;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.registries.RegistryObject;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create((IForgeRegistry)ForgeRegistries.ITEMS, (String)"groidcinematics");
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create((ResourceKey)Registries.CREATIVE_MODE_TAB, (String)"groidcinematics");
    public static final RegistryObject<Item> DARK_MOON_GREATSWORD = ITEMS.register("dark_moon_greatsword", DarkMoonGreatswordItem::new);
    public static final RegistryObject<Item> NIGHTLORD_SPAWN_EGG = ITEMS.register("nightlord_spawn_egg", () -> new NightlordSpawnEggItem((Supplier<? extends EntityType<? extends Mob>>)ModEntities.NIGHT_LORD));
    public static final RegistryObject<Item> MOD_LOGO = ITEMS.register("soulslike_logo", () -> new Item(new Item.Properties()));
    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("soulslike", () -> CreativeModeTab.builder().title((Component)Component.translatable((String)"itemGroup.groidcinematics.soulslike")).icon(() -> new ItemStack((ItemLike)MOD_LOGO.get())).displayItems((params, output) -> {
        output.accept((ItemLike)NIGHTLORD_SPAWN_EGG.get());
        output.accept((ItemLike)DARK_MOON_GREATSWORD.get());
        output.accept((ItemLike)MelkorItems.MELKOR_SPAWN_EGG.get());
        output.accept((ItemLike)MelkorItems.SPEAR_OF_MELKOR.get());
    }).build());
}

