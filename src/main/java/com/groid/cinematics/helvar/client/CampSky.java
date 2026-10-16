package com.groid.cinematics.helvar.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

/**
 * Near one of Helvar's camps the sky is a dark blue: it deepens over some fifty blocks as you come in (and is full over the warped ground),
 * and lifts as you leave. A translucent dome drawn straight after the sky, and the fog (the horizon) taken the same way.
 */
@Mod.EventBusSubscriber(value = Dist.CLIENT, modid = "groidcinematics")
public final class CampSky {
    private static double cx, cz;
    private static float radius, level, target;
    private static final float R = 0.015F, G = 0.04F, B = 0.17F;

    private CampSky() {}

    public static void set(double x, double z, float r) {
        cx = x;
        cz = z;
        radius = r;
        if (r <= 0) target = 0;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        var mc = Minecraft.getInstance();
        if (e.phase != TickEvent.Phase.END) return;
        if (mc.player == null || radius <= 0) {
            target = 0;
        } else {
            double d = Math.hypot(mc.player.getX() - cx, mc.player.getZ() - cz);
            float inner = Math.max(10F, radius * 0.7F), outer = radius + 56F;
            float t = Mth.clamp((float) ((outer - d) / (outer - inner)), 0F, 1F);
            target = t * t * (3 - 2 * t);
        }
        level += (target - level) * 0.04F;                      // it comes and goes, it does not snap
        if (Math.abs(level - target) < 0.002F) level = target;
    }

    @SubscribeEvent
    public static void fog(ViewportEvent.ComputeFogColor e) {
        if (level <= 0.01F) return;
        float k = level * 0.92F;
        e.setRed(Mth.lerp(k, e.getRed(), R * 1.6F));
        e.setGreen(Mth.lerp(k, e.getGreen(), G * 1.6F));
        e.setBlue(Mth.lerp(k, e.getBlue(), B * 1.4F));
    }

    /** The air thickens and dims with the sky: the far edge of the world comes in as the dark deepens. */
    @SubscribeEvent
    public static void closeIn(ViewportEvent.RenderFog e) {
        if (level <= 0.01F || e.getCamera().getFluidInCamera() != net.minecraft.world.level.material.FogType.NONE) return;
        float far = Mth.lerp(level * 0.8F, e.getFarPlaneDistance(), Math.min(e.getFarPlaneDistance(), 70F));
        e.setNearPlaneDistance(Mth.lerp(level * 0.8F, e.getNearPlaneDistance(), 0F));
        e.setFarPlaneDistance(far);
        e.setCanceled(true);
    }

    @SubscribeEvent
    public static void dome(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_SKY || level <= 0.01F) return;
        float a = Math.min(0.94F, level);
        Matrix4f m = e.getPoseStack().last().pose();
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder b = Tesselator.getInstance().getBuilder();
        b.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
        float s = 60F;
        // a cube round the eye; a deeper blue overhead, a little lighter toward the horizon
        face(b, m, a, -s, s, -s, s, s, -s, s, s, s, -s, s, s, 1F);
        face(b, m, a, -s, -s, -s, -s, -s, s, s, -s, s, s, -s, -s, 0.55F);
        side(b, m, a, -s, -s, -s, -s, s, -s, s, s, -s, s, -s, -s);
        side(b, m, a, -s, -s, s, s, -s, s, s, s, s, -s, s, s);
        side(b, m, a, -s, -s, -s, -s, -s, s, -s, s, s, -s, s, -s);
        side(b, m, a, s, -s, -s, s, s, -s, s, s, s, s, -s, s);
        Tesselator.getInstance().end();
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        RenderSystem.depthMask(true);
        RenderSystem.enableDepthTest();
    }

    private static void face(BufferBuilder b, Matrix4f m, float a, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, float x4, float y4, float z4, float shade) {
        v(b, m, x1, y1, z1, a, shade);
        v(b, m, x2, y2, z2, a, shade);
        v(b, m, x3, y3, z3, a, shade);
        v(b, m, x4, y4, z4, a, shade);
    }

    private static void side(BufferBuilder b, Matrix4f m, float a, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, float x4, float y4, float z4) {
        v(b, m, x1, y1, z1, a, 0.8F);
        v(b, m, x2, y2, z2, a, 0.8F);
        v(b, m, x3, y3, z3, a, 0.8F);
        v(b, m, x4, y4, z4, a, 0.8F);
    }

    private static void v(BufferBuilder b, Matrix4f m, float x, float y, float z, float a, float shade) {
        b.vertex(m, x, y, z).color(Math.min(1F, R * shade * 1.3F), Math.min(1F, G * shade * 1.3F), Math.min(1F, B * shade * 1.2F), a).endVertex();
    }
}
