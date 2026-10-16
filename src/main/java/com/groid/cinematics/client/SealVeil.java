package com.groid.cinematics.client;

import com.groid.cinematics.GroidCinematics;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

/**
 * The border around Azazel's mansion for a player who may not enter it: the same red-tinted force field the world border uses, standing on the
 * outer faces of the whole structure. The server sends the boxes ({@code CineNetwork.SealBoxes}); nothing is placed in the world.
 */
@Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class SealVeil {
    private static final ResourceLocation FORCEFIELD = new ResourceLocation("textures/misc/forcefield.png");
    private static final double SHOW = 64, TILE = 8;
    private static final boolean DEBUG = "mansionsealdebug".equals(System.getProperty("groidcine.autoshot", ""));
    private static boolean logged;
    private static volatile int[] boxes = new int[0];

    private SealVeil() {}

    public static void set(int[] b) {
        boxes = b;
    }

    private static boolean inAny(int[] b, double x, double y, double z) {
        for (int i = 0; i < b.length; i += 6)
            if (x >= b[i] && x < b[i + 3] + 1 && y >= b[i + 1] && y < b[i + 4] + 1 && z >= b[i + 2] && z < b[i + 5] + 1) return true;
        return false;
    }

    @SubscribeEvent
    public static void onRender(RenderLevelStageEvent e) {
        int[] b = boxes;
        if (b.length == 0 || e.getStage() != RenderLevelStageEvent.Stage.AFTER_WEATHER) return;
        Vec3 cam = e.getCamera().getPosition();
        // drawn exactly where and how vanilla draws the world border (right after this stage): the camera's rotation is already in the model-view matrix
        // and the render target is the right one, so the vertices are plain camera-relative coordinates
        Matrix4f m = new Matrix4f();
        if (!logged) {
            logged = true;
            GroidCinematics.LOG.info("[sealveil] drawing, camera at {}", cam);
        }
        float time = DEBUG ? 0F : (System.currentTimeMillis() % 3000L) / 3000F;
        float pulse = 0.55F + 0.15F * Mth.sin((System.currentTimeMillis() % 4000L) / 4000F * Mth.TWO_PI);
        BufferBuilder bb = Tesselator.getInstance().getBuilder();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableDepthTest();                                                            // blocks must hide the border (and the part of it under the ground)
        RenderSystem.depthFunc(515);
        RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
        RenderSystem.setShaderTexture(0, FORCEFIELD);
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.enablePolygonOffset();
        RenderSystem.polygonOffset(-3F, -3F);
        bb.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
        boolean any = false;
        for (int i = 0; i < b.length; i += 6) {
            double x0 = b[i], y0 = b[i + 1], z0 = b[i + 2], x1 = b[i + 3] + 1.0, y1 = b[i + 4] + 1.0, z1 = b[i + 5] + 1.0;
            for (int side = 0; side < 4; side++) {
                boolean xFace = side < 2;
                double fixed = side == 0 ? x0 : side == 1 ? x1 : side == 2 ? z0 : z1;
                double lo = xFace ? z0 : x0, hi = xFace ? z1 : x1;
                double camAlong = xFace ? cam.z : cam.x;
                if (Math.abs((xFace ? cam.x : cam.z) - fixed) > SHOW) continue;
                for (double a = lo; a < hi; a += TILE) {
                    double a1 = Math.min(a + TILE, hi);
                    if (a1 < camAlong - SHOW || a > camAlong + SHOW) continue;
                    for (double y = y0; y < y1; y += TILE) {
                        double yy = Math.min(y + TILE, y1);
                        if (yy < cam.y - SHOW || y > cam.y + SHOW) continue;
                        double mx = (a + a1) / 2, my = (y + yy) / 2, off = (side & 1) == 0 ? -0.5 : 0.5;
                        if (inAny(b, xFace ? fixed + off : mx, my, xFace ? mx : fixed + off)) continue;       // a wall between two sealed pieces is not the border
                        double dist = Math.sqrt(Mth.square((xFace ? fixed : mx) - cam.x) + Mth.square(my - cam.y) + Mth.square((xFace ? mx : fixed) - cam.z));
                        float alpha = DEBUG ? 0.55F : (float) Mth.clamp((SHOW - dist) / SHOW * 1.4, 0, 1) * pulse;
                        boolean alt = DEBUG && ((int) Math.floor(a / TILE) + (int) Math.floor(y / TILE)) % 2 == 0;
                        if (alpha <= 0.01F) continue;
                        float u0 = (float) (a * 0.25 % 1.0) + time, u1 = u0 + (float) ((a1 - a) * 0.25), v0 = (float) (y * 0.25 % 1.0) + time, v1 = v0 + (float) ((yy - y) * 0.25);
                        double xa = xFace ? fixed : a, za = xFace ? a : fixed, xb = xFace ? fixed : a1, zb = xFace ? a1 : fixed;
                        vtx(bb, m, xa - cam.x, y - cam.y, za - cam.z, u0, v0, alpha, alt);
                        vtx(bb, m, xb - cam.x, y - cam.y, zb - cam.z, u1, v0, alpha, alt);
                        vtx(bb, m, xb - cam.x, yy - cam.y, zb - cam.z, u1, v1, alpha, alt);
                        vtx(bb, m, xa - cam.x, yy - cam.y, za - cam.z, u0, v1, alpha, alt);
                        any = true;
                    }
                }
            }
        }
        if (any) Tesselator.getInstance().end();
        else bb.end().release();
        RenderSystem.polygonOffset(0F, 0F);
        RenderSystem.disablePolygonOffset();
        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
    }

    private static void vtx(BufferBuilder bb, Matrix4f m, double x, double y, double z, float u, float v, float a, boolean alt) {
        bb.vertex(m, (float) x, (float) y, (float) z).uv(u, v).color(alt ? 0.1F : 0.75F, alt ? 0.8F : 0.07F, 0.09F, a).endVertex();
    }
}
