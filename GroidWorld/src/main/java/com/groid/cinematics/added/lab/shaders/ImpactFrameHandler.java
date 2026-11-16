/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.player.LocalPlayer
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.packs.resources.ResourceManager
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.api.distmarker.OnlyIn
 *  net.minecraftforge.client.event.RenderLevelStageEvent
 *  net.minecraftforge.client.event.RenderLevelStageEvent$Stage
 *  net.minecraftforge.event.TickEvent$ClientTickEvent
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.eventbus.api.EventPriority
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 */
package com.groid.cinematics.added.lab.shaders;

import com.groid.cinematics.added.lab.api.client.shader.DirectPostShaderRenderer;
import com.groid.cinematics.added.lab.LabMod;
import com.groid.cinematics.added.lab.network.ImpactFramePacket;
import java.io.IOException;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

// GROID: registered by LabClient (or not at all: the music)
@OnlyIn(value=Dist.CLIENT)
public class ImpactFrameHandler {
    private static DirectPostShaderRenderer shaderRenderer;
    private static List<ImpactFramePacket.Frame> frames;
    private static int ticks;

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (!((Boolean)LabMod.enableImpactFrame.get()).booleanValue() || event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL || shaderRenderer == null || frames == null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.isPaused()) {
            return;
        }
        ImpactFramePacket.Frame frame = frames.get(ticks);
        shaderRenderer.setUniform("Threshold", frame.threshold());
        shaderRenderer.setUniform("ThresholdLerp", frame.softness());
        shaderRenderer.setUniform("ColorBleed", frame.colorBleed());
        shaderRenderer.setUniform("Aberration", frame.aberration());
        shaderRenderer.setUniform("Streak", frame.streak());
        shaderRenderer.setUniform("EffectMix", frame.effectMix());
        ImpactFrameHandler.setColor("Highlight", frame.highlight());
        ImpactFrameHandler.setColor("Shadow", frame.shadow());
        shaderRenderer.renderToScreen();
    }

    private static void setColor(String prefix, int rgb) {
        shaderRenderer.setUniform(prefix + "R", (float)(rgb >> 16 & 0xFF) / 255.0f);
        shaderRenderer.setUniform(prefix + "G", (float)(rgb >> 8 & 0xFF) / 255.0f);
        shaderRenderer.setUniform(prefix + "B", (float)(rgb & 0xFF) / 255.0f);
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.START || Minecraft.getInstance().isPaused() || frames == null) {
            return;
        }
        if (++ticks >= frames.size()) {
            ImpactFrameHandler.clear();
        }
    }

    public static void trigger(List<ImpactFramePacket.Frame> sequence) {
        if (sequence.isEmpty()) {
            ImpactFrameHandler.clear();
            return;
        }
        frames = sequence;
        ticks = 0;
    }

    public static void clear() {
        frames = null;
        ticks = 0;
    }

    public static void initializeShader(ResourceManager resourceManager) throws IOException {
        if (shaderRenderer != null) {
            shaderRenderer.close();
        }
        shaderRenderer = new DirectPostShaderRenderer(ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"shaders/post/impact_frame.json"));
        shaderRenderer.initialize(resourceManager);
    }

    public static void close() {
        if (shaderRenderer != null) {
            shaderRenderer.close();
            shaderRenderer = null;
        }
    }

    static {
        ticks = 0;
    }
}

