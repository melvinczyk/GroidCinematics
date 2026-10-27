package com.groid.cinematics.trophy.client;

import com.groid.cinematics.trophy.Trophies;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;

public final class TrophyClient {
    private TrophyClient() {}

    public static void init(IEventBus bus) {
        bus.addListener((EntityRenderersEvent.RegisterRenderers e) -> e.registerBlockEntityRenderer(Trophies.ENTITY.get(), c -> new TrophyGlintRenderer()));
    }
}
