package com.groid.cinematics.trophy.client;

import com.groid.cinematics.trophy.Trophies;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;

public final class TrophyClient {
    private TrophyClient() {}

    public static void init(IEventBus bus) {
        bus.addListener((EntityRenderersEvent.RegisterRenderers e) -> e.registerBlockEntityRenderer(Trophies.ENTITY.get(), c -> new TrophyGlintRenderer()));
        // another mod's trophy (Twilight Forest's) names its soloist too
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.entity.player.ItemTooltipEvent e) -> {
            var row = Trophies.ofItem(e.getItemStack().getItem());
            if (row != null && row.item() != null) com.groid.cinematics.trophy.TrophyItem.tooltip(e.getItemStack(), e.getToolTip());
        });
    }
}
