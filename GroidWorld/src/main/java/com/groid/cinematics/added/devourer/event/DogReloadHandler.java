package com.groid.cinematics.added.devourer.event;

import com.groid.cinematics.added.devourer.laser.LaserPatternLibrary;
import com.groid.cinematics.added.devourer.taunt.TauntLibrary;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

public final class DogReloadHandler {
    private DogReloadHandler() {
    }

    @SubscribeEvent
    public static void onAddReloadListeners(AddReloadListenerEvent event) {
        event.addListener((PreparableReloadListener)new TauntLibrary());
        event.addListener((PreparableReloadListener)new LaserPatternLibrary());
    }
}

