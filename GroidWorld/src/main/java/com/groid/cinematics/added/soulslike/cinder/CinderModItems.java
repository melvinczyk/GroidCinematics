package com.groid.cinematics.added.soulslike.cinder;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/** GROID: the Cinder bosses' weapons and miracles (his {@code ModItems} minus the souls, which only the Bonfire used), and a creative tab. */
public final class CinderModItems {
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "groidcinematics");
    public static final RegistryObject<Item> FIRELINK_GREATSWORD = CinderRegistry.ITEMS.register("firelink_greatsword", () -> new CinderGreatswordItem(true));
    public static final RegistryObject<Item> FARRON_GREATSWORD = CinderRegistry.ITEMS.register("farron_greatsword", () -> new CinderGreatswordItem(false));
    public static final RegistryObject<Item> SUNLIGHT_SPEAR_MIRACLE = CinderRegistry.ITEMS.register("sunlight_spear_miracle", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> SPINNING_STRIKE_MIRACLE = CinderRegistry.ITEMS.register("spinning_strike_miracle", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> LIGHT_WAVE_MIRACLE = CinderRegistry.ITEMS.register("light_wave_miracle", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> TELEPORT_MIRACLE = CinderRegistry.ITEMS.register("teleport_miracle", () -> new Item(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<CreativeModeTab> TAB = TABS.register("cinder", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.groidcinematics.cinder"))
            .icon(() -> new ItemStack(FIRELINK_GREATSWORD.get()))
            .displayItems((params, output) -> {
                output.accept(CinderRegistry.CINDER_EGG.get());
                output.accept(CinderRegistry.WATCHER_EGG.get());
                output.accept(CinderRegistry.LOTHRIC_EGG.get());
                output.accept(CinderItems.original(params.holders(), "firelink_greatsword"));
                output.accept(CinderItems.original(params.holders(), "farron_greatsword"));
                CinderItems.display(params.holders(), output);
            }).build());

    private CinderModItems() {}
}
