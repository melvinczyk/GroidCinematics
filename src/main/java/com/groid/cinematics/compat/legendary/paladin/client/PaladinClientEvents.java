package com.groid.cinematics.compat.legendary.paladin.client;

import com.groid.cinematics.cinema.client.ClientScenes;
import com.groid.cinematics.compat.legendary.paladin.PaladinBeats;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Keeps the boss bar (the mod draws its own from the vanilla boss event) off the screen while our scenes play. */
public final class PaladinClientEvents {
    private PaladinClientEvents() {}

    private static boolean ours(String key) {
        return PaladinBeats.WAKE.equals(key) || PaladinBeats.WAKE_SHORT.equals(key) || PaladinBeats.PHASE2.equals(key) || PaladinBeats.DEATH.equals(key);
    }

    /** Every real creature in the world but the Paladin is invisible while his scene plays (players included); our own actors are not in the world and still draw. */
    @SubscribeEvent
    public static void onLiving(RenderLivingEvent.Pre<?, ?> event) {
        var c = ClientScenes.ctx();
        if (c == null || !ours(c.key)) return;
        var e = event.getEntity();
        var level = net.minecraft.client.Minecraft.getInstance().level;
        if (level == null || level.getEntity(e.getId()) != e || e == c.subject()) return;
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onOverlay(RenderGuiOverlayEvent.Pre event) {
        var c = ClientScenes.ctx();
        if (c == null || !(PaladinBeats.WAKE.equals(c.key) || PaladinBeats.WAKE_SHORT.equals(c.key)
                || PaladinBeats.PHASE2.equals(c.key) || PaladinBeats.DEATH.equals(c.key))) return;
        if (event.getOverlay().equals(VanillaGuiOverlay.BOSS_EVENT_PROGRESS.type())) event.setCanceled(true);
    }
}
