package com.groid.cinematics.compat.azazel.client;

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
    /** The Traphive's veins (netherman's own textures, read at runtime): one tile of its red weave with its seven glowing frames laid over it. Null: fall back to the force field. */
    private static ResourceLocation[] frames;
    private static boolean framesTried;

    private static void loadFrames() {
        framesTried = true;
        var mc = net.minecraft.client.Minecraft.getInstance();
        var rm = mc.getResourceManager();
        try {
            net.minecraft.server.packs.resources.Resource baseRes = rm.getResource(new ResourceLocation("netherman", "textures/block/traphive.png")).orElseThrow();
            com.mojang.blaze3d.platform.NativeImage base;
            try (var in = baseRes.open()) {
                base = com.mojang.blaze3d.platform.NativeImage.read(in);
            }
            final int ox = 0, oy = 16, size = 16;                                                     // a tile of the weave (it repeats every 16 px)
            ResourceLocation[] out = new ResourceLocation[7];
            for (int f = 0; f < 7; f++) {
                com.mojang.blaze3d.platform.NativeImage emis;
                try (var in = rm.getResource(new ResourceLocation("netherman", "textures/block/traphive_emissive_" + f + ".png")).orElseThrow().open()) {
                    emis = com.mojang.blaze3d.platform.NativeImage.read(in);
                }
                var img = new com.mojang.blaze3d.platform.NativeImage(size, size, false);
                for (int y = 0; y < size; y++)
                    for (int x = 0; x < size; x++) {
                        int bc = base.getPixelRGBA(ox + x, oy + y), ec = emis.getPixelRGBA(ox + x, oy + y);
                        float ea = (ec >>> 24 & 255) / 255F;
                        int r = Math.min(255, (bc & 255) + Math.round((ec & 255) * ea * 1.4F));
                        int g = Math.min(255, (bc >> 8 & 255) + Math.round((ec >> 8 & 255) * ea * 1.4F));
                        int b = Math.min(255, (bc >> 16 & 255) + Math.round((ec >> 16 & 255) * ea * 1.4F));
                        img.setPixelRGBA(x, y, 0xFF000000 | b << 16 | g << 8 | r);
                    }
                emis.close();
                out[f] = mc.getTextureManager().register("groidcinematics_seal_veil_" + f, new net.minecraft.client.renderer.texture.DynamicTexture(img));
            }
            base.close();
            frames = out;
        } catch (Exception ex) {
            GroidCinematics.LOG.warn("[sealveil] no Traphive texture, using the force field: {}", ex.toString());
        }
    }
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
        if (!framesTried) loadFrames();
        long now = System.currentTimeMillis();
        int step = (int) (now / 110 % 12);                                                         // the veins pulse through their seven frames and back
        RenderSystem.setShaderTexture(0, frames != null ? frames[step < 7 ? step : 12 - step] : FORCEFIELD);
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
                        float uv = frames != null ? 0.5F : 0.25F, u0 = (float) (a * uv % 1.0) + time * 0.5F, u1 = u0 + (float) ((a1 - a) * uv), v0 = (float) (y * uv % 1.0) - time, v1 = v0 + (float) ((yy - y) * uv);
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
        bb.vertex(m, (float) x, (float) y, (float) z).uv(u, v).color(alt ? 0.1F : frames != null ? 1F : 0.75F, alt ? 0.8F : frames != null ? 1F : 0.07F, alt ? 0.09F : frames != null ? 1F : 0.09F, a).endVertex();
    }
}
