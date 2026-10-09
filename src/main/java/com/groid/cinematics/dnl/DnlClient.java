package com.groid.cinematics.dnl;

import com.groid.cinematics.client.dev.AutoShot;
import com.groid.cinematics.dnl.client.FairkeeperShots;
import com.groid.cinematics.client.ClientScenes;
import com.groid.cinematics.client.CullingCompat;
import com.groid.cinematics.dnl.client.FairkeeperWakeScript;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** Dungeon Now Loading, client side. */
final class DnlClient {
    private DnlClient() {}

    static void init(IEventBus modBus) {
        if (AutoShot.mode().startsWith("fairkeepers")) {
            AutoShot.otherPlan = FairkeeperShots::plan;
            AutoShot.world = "helvar_flat";
            AutoShot.flat = true;
        }
        modBus.addListener((FMLClientSetupEvent e) -> e.enqueueWork(() -> {
            ClientScenes.register(FairkeeperBeats.WAKE, FairkeeperWakeScript::new);
            CullingCompat.protect(new ResourceLocation("dungeonnowloading", "fairkeeper_boros"));
            CullingCompat.protect(new ResourceLocation("dungeonnowloading", "fairkeeper_ouros"));
            CullingCompat.protect(new ResourceLocation("dungeonnowloading", "fairkeeper_serpent_caller"));
        }));
    }
}
