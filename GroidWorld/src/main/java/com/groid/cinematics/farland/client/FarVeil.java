package com.groid.cinematics.farland.client;

import com.groid.cinematics.GroidCinematics;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;

import java.io.IOException;

/**
 * The far border: four walls on a square of side {@code 2 * dist}, drawn the way {@code SealVeil} draws the mansion's border (right after the weather, camera-relative,
 * depth-tested so the ground hides it) but with its own shader ({@code far_veil}): a violet membrane of flowing noise, rifts of cold light that crawl through it and
 * curtains rising up it. Nothing is placed in the world and nothing blocks the way: you can walk through.
 */
public final class FarVeil {
    private static final double SHOW = 320, TILE = 16, DOWN = 112, UP = 224;
    private static final long T0 = System.nanoTime();
    private static ShaderInstance shader;

    private FarVeil() {}

    /** The shader is registered on the mod bus. */
    @Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class Register {
        @SubscribeEvent
        public static void shaders(RegisterShadersEvent e) throws IOException {
            e.registerShader(new ShaderInstance(e.getResourceProvider(), GroidCinematics.id("far_veil"), DefaultVertexFormat.POSITION_TEX_COLOR), s -> shader = s);
        }
    }

    /** The draw is a forge-bus subscriber. */
    @Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static final class Draw {
        @SubscribeEvent
        public static void render(RenderLevelStageEvent e) {
            int d = FarClient.dist;
            if (d <= 0 || shader == null || e.getStage() != RenderLevelStageEvent.Stage.AFTER_WEATHER) return;
            Vec3 cam = e.getCamera().getPosition();
            BufferBuilder bb = Tesselator.getInstance().getBuilder();
            bb.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
            boolean any = false;
            Matrix4f m = new Matrix4f();
            double y0 = Math.floor((cam.y - DOWN) / TILE) * TILE, y1 = y0 + (DOWN + UP);
            for (int side = 0; side < 4; side++) {
                boolean xWall = side < 2;                                                          // a wall at x = +-d runs along z
                double fixed = (side & 1) == 0 ? -d : d, camAcross = xWall ? cam.x : cam.z, camAlong = xWall ? cam.z : cam.x;
                if (Math.abs(camAcross - fixed) > SHOW) continue;
                double lo = Math.max(-d, Math.floor((camAlong - SHOW) / TILE) * TILE), hi = Math.min(d, camAlong + SHOW);
                for (double a = lo; a < hi; a += TILE) {
                    double a1 = Math.min(a + TILE, d);
                    for (double y = y0; y < y1; y += TILE) {
                        double yy = y + TILE;
                        float u0 = (float) a + side * 1733F, u1 = (float) a1 + side * 1733F;
                        vtx(bb, m, xWall, fixed, a, y, cam, u0, (float) y);
                        vtx(bb, m, xWall, fixed, a1, y, cam, u1, (float) y);
                        vtx(bb, m, xWall, fixed, a1, yy, cam, u1, (float) yy);
                        vtx(bb, m, xWall, fixed, a, yy, cam, u0, (float) yy);
                        any = true;
                    }
                }
            }
            if (!any) {
                bb.end().release();
                return;
            }
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.enableDepthTest();                                                        // blocks must hide the wall (and the part of it under the ground)
            RenderSystem.depthFunc(515);
            RenderSystem.depthMask(false);
            RenderSystem.disableCull();
            RenderSystem.enablePolygonOffset();
            RenderSystem.polygonOffset(-3F, -3F);
            RenderSystem.setShader(() -> shader);
            var time = shader.getUniform("FarTime");
            if (time != null) time.set((System.nanoTime() - T0) / 1_000_000_000F);
            Tesselator.getInstance().end();
            RenderSystem.polygonOffset(0F, 0F);
            RenderSystem.disablePolygonOffset();
            RenderSystem.enableCull();
            RenderSystem.depthMask(true);
            RenderSystem.disableBlend();
        }

        private static void vtx(BufferBuilder bb, Matrix4f m, boolean xWall, double fixed, double along, double y, Vec3 cam, float u, float v) {
            double wx = xWall ? fixed : along, wz = xWall ? along : fixed;
            double dist = Math.sqrt(Mth.square(wx - cam.x) + Mth.square(y - cam.y) + Mth.square(wz - cam.z));
            float a = (float) Math.pow(Mth.clamp(1 - dist / SHOW, 0, 1), 0.55);
            bb.vertex(m, (float) (wx - cam.x), (float) (y - cam.y), (float) (wz - cam.z)).uv(u, v).color(1F, 1F, 1F, a).endVertex();
        }
    }
}
