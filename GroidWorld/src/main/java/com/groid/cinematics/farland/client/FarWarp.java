package com.groid.cinematics.farland.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.added.lab.api.client.shader.DirectPostShaderRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The screen warps as the player nears the far border (ripple, a swelling lens, split colour, a violet vignette and a flash on the crossing): one post pass,
 * {@code shaders/post/far_warp.json}, run after the world and before the hud, so the hud stays clean.
 */
@Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class FarWarp {
    private static DirectPostShaderRenderer pass;
    private static boolean failed;
    private static final long T0 = System.nanoTime();

    private FarWarp() {}

    @Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class Reload {
        @SubscribeEvent
        public static void register(RegisterClientReloadListenersEvent e) {
            e.registerReloadListener((ResourceManagerReloadListener) rm -> {
                if (pass != null) pass.close();
                pass = null;
                failed = false;
            });
        }
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL || failed || FarClient.dist <= 0) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.isPaused()) return;
        float s = Math.min(1.5F, FarClient.warp(e.getCamera().getPosition()) + FarClient.pulse);
        if (s <= 0.01F) return;
        if (pass == null) {
            try {
                pass = new DirectPostShaderRenderer(GroidCinematics.id("shaders/post/far_warp.json"));
                pass.initialize(mc.getResourceManager());
            } catch (Exception ex) {
                failed = true;
                pass = null;
                GroidCinematics.LOG.warn("[far] the warp shader failed to load: {}", ex.toString());
                return;
            }
        }
        pass.setUniform("Strength", s);
        pass.setUniform("Time", (System.nanoTime() - T0) / 1_000_000_000F);
        pass.renderToScreen();
    }
}
