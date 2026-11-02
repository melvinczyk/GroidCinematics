package com.groid.cinematics.added.abyssal.init;

import com.groid.cinematics.added.abyssal.init.ItemInit;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class CreativeTabInit {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create((ResourceKey)Registries.CREATIVE_MODE_TAB, (String)"groidcinematics");
    public static final RegistryObject<CreativeModeTab> ABYSSAL_CORRUPTER_TAB = CREATIVE_MODE_TABS.register("abyssal_corrupter", () -> CreativeModeTab.builder().title((Component)Component.translatable((String)"itemGroup.groidcinematics.abyssal_corrupter")).icon(() -> new ItemStack((ItemLike)ItemInit.ABYSSAL_SUMMONING_ALTAR.get())).displayItems((parameters, output) -> {
        output.accept((ItemLike)ItemInit.ABYSSAL_SUMMONING_ALTAR.get());
        output.accept((ItemLike)ItemInit.ABYSSAL_CORRUPTER_SPAWN_EGG.get());
    }).build());

    private CreativeTabInit() {
    }
}

