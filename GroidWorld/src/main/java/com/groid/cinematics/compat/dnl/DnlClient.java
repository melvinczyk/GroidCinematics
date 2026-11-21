package com.groid.cinematics.compat.dnl;

import com.groid.cine.client.ClientScenes;
import com.groid.cine.client.CullingCompat;
import com.groid.cinematics.compat.dnl.client.FairkeeperWakeScript;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** Dungeon Now Loading, client side. */
final class DnlClient {
    private DnlClient() {}

    static void init(IEventBus modBus) {
        modBus.addListener((FMLClientSetupEvent e) -> e.enqueueWork(() -> {
            ClientScenes.register(FairkeeperBeats.WAKE, FairkeeperWakeScript::new);
            CullingCompat.protect(new ResourceLocation("dungeonnowloading", "fairkeeper_boros"));
            CullingCompat.protect(new ResourceLocation("dungeonnowloading", "fairkeeper_ouros"));
            CullingCompat.protect(new ResourceLocation("dungeonnowloading", "fairkeeper_serpent_caller"));
        }));
    }
}
