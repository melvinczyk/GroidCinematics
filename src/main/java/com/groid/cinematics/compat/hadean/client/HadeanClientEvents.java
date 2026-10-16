package com.groid.cinematics.compat.hadean.client;

import com.groid.cinematics.cinema.client.ClientScenes;
import com.groid.cinematics.compat.hadean.HadeanBeats;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Keeps the boss bar (the mod draws its own from the vanilla boss event) off the screen while our scenes play. */
public final class HadeanClientEvents {
    private HadeanClientEvents() {}

    @SubscribeEvent
    public static void onOverlay(RenderGuiOverlayEvent.Pre event) {
        var c = ClientScenes.ctx();
        if (c == null || !(HadeanBeats.WAKE.equals(c.key) || HadeanBeats.DEATH.equals(c.key))) return;
        if (event.getOverlay().equals(VanillaGuiOverlay.BOSS_EVENT_PROGRESS.type())) event.setCanceled(true);
    }
}
