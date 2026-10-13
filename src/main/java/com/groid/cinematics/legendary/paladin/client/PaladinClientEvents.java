package com.groid.cinematics.legendary.paladin.client;

import com.groid.cinematics.client.ClientScenes;
import com.groid.cinematics.legendary.paladin.PaladinBeats;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Keeps the boss bar (the mod draws its own from the vanilla boss event) off the screen while our scenes play. */
public final class PaladinClientEvents {
    private PaladinClientEvents() {}

    @SubscribeEvent
    public static void onOverlay(RenderGuiOverlayEvent.Pre event) {
        var c = ClientScenes.ctx();
        if (c == null || !(PaladinBeats.WAKE.equals(c.key) || PaladinBeats.WAKE_SHORT.equals(c.key)
                || PaladinBeats.PHASE2.equals(c.key) || PaladinBeats.DEATH.equals(c.key))) return;
        if (event.getOverlay().equals(VanillaGuiOverlay.BOSS_EVENT_PROGRESS.type())) event.setCanceled(true);
    }
}
