package com.groid.cinematics.compat.roaring.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cinema.client.ClientScenes;
import com.groid.cinematics.cinema.client.SceneCtx;
import com.groid.cinematics.compat.roaring.RoaringBeats;
import net.mcreator.roaring.client.boss.RoaringKnightBossBar;
import net.mcreator.roaring.entity.RoaringKnightEntity;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.lang.reflect.Field;
import java.util.Map;

/**
 * Keeps the real, held Knight out of the Unsealing (see {@link RoaringCineRenderer}), and empties the mod's own boss bar (drawn on its
 * own from a list its Knights keep filling) for the scene.
 */
public final class RoaringClientEvents {
    private static final RoaringBeats.Unseal B = new RoaringBeats.Unseal();
    private static Field bars;
    private static boolean barsFailed;

    private RoaringClientEvents() {}

    private static SceneCtx scene() {
        SceneCtx c = ClientScenes.ctx();
        return c != null && RoaringBeats.UNSEAL.equals(c.key) ? c : null;
    }

    /** The Knight the Unsealing is holding, until it lets it go. */
    static boolean held(RoaringKnightEntity k) {
        SceneCtx c = scene();
        return c != null && c.t() < B.release && c.subject() == k;
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onGui(RenderGuiEvent.Pre event) {
        SceneCtx c = scene();
        if (c == null || barsFailed) return;
        try {
            if (bars == null) {
                bars = RoaringKnightBossBar.class.getDeclaredField("activeBars");
                bars.setAccessible(true);
            }
            ((Map<?, ?>) bars.get(null)).clear();
        } catch (Throwable e) {
            barsFailed = true;
            GroidCinematics.LOG.warn("[cine] cannot reach the Roaring Knight's boss bar list", e);
        }
    }
}
