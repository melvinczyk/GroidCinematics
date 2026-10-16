package com.groid.cinematics.compat.alexscaves.tremorzilla.client;

import com.groid.cinematics.compat.alexscaves.tremorzilla.TremorBoss;
import net.minecraftforge.client.event.RenderNameTagEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** The addon's name for the boss ({@value TremorBoss#NAME}) is never shown over it. Its size and Ultra look: {@link TremorBossRenderer}. */
public final class TremorRender {
    private TremorRender() {}

    @SubscribeEvent
    public static void nameTag(RenderNameTagEvent e) {
        if (TremorBoss.isBoss(e.getEntity())) e.setResult(Event.Result.DENY);
    }
}
