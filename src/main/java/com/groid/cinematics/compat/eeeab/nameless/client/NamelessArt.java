package com.groid.cinematics.compat.eeeab.nameless.client;

import com.groid.cinematics.cinema.fx.CineRenderTypes;
import com.groid.cinematics.cinema.fx.Draw;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * The Nameless Guardian's scene art: EEEAB's own textures (its rings, glows, flashes, its guardian sparks) in its own blue, the
 * colours of its glow layer ({@code nameless_guardian_glow.png}).
 */
final class NamelessArt {
    private static final String E = "eeeabsmobs";
    static final ResourceLocation RING = new ResourceLocation(E, "textures/particle/big_ring.png"), THUMP = new ResourceLocation(E, "textures/particle/thump_ring.png"),
            GLOW = new ResourceLocation(E, "textures/particle/glow.png"), FLASH = new ResourceLocation(E, "textures/particle/cross_flash.png"),
            CRIT = new ResourceLocation(E, "textures/particle/crit_ring_1.png"), RADIAL = new ResourceLocation(E, "textures/particle/radial_opacity_ring.png"),
            ORB = new ResourceLocation(E, "textures/particle/orb.png");
    /** Its glow layer's own colours: the blue, the deep blue, the pale. */
    static final int BLUE = 0x55B4D3, DEEP = 0x41A8C9, PALE = 0xC8EEFA, WHITE = 0xF2FCFF, LAMP = 0xFFC870, ASH = 0x6A6A6A;
    /** Particle sprites (the particle atlas): its own sparks, and its dust. */
    static final String[] SPARKS = {E + ":guardian_spark_1", E + ":guardian_spark_2", E + ":guardian_spark_3", E + ":guardian_spark_4"};

    private NamelessArt() {}

    static float ramp(float t, float a, float z) {
        float k = Mth.clamp((t - a) / (z - a), 0F, 1F);
        return k * k * (3 - 2 * k);
    }

    static int argb(float a, int rgb) {
        return Draw.argb(Mth.clamp(a, 0F, 1F), ((rgb >> 16) & 255) / 255F, ((rgb >> 8) & 255) / 255F, (rgb & 255) / 255F);
    }

    /** A flat square of {@code tex} on the floor round {@code c}, radius {@code r}, turned {@code rot}. */
    static void decal(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, ResourceLocation tex, Vec3 c, double r, double rot, int col) {
        if (((col >>> 24) & 255) < 2 || r <= 0.01) return;
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.additive(tex));
        Vec3[] p = new Vec3[4];
        for (int i = 0; i < 4; i++) {
            double a = rot + Math.PI / 4 + i * Math.PI / 2;
            p[i] = c.add(Math.cos(a) * r * 1.41421, 0, Math.sin(a) * r * 1.41421);
        }
        Draw.quadUv(vc, pose, cam, p[0], p[1], p[2], p[3], col, 0, 0, 1, 1);
        buffers.endBatch(CineRenderTypes.additive(tex));
    }

    /** A camera-facing flare; it fades as the camera comes close, so nothing lands over the eyes. */
    static void flare(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, ResourceLocation tex, Vec3 at, float r, float spin, int col) {
        float near = (float) Mth.clamp((cam.distanceTo(at) - 0.6) / (r * 1.2 + 0.8), 0, 1);
        col = ((int) (((col >>> 24) & 255) * near) << 24) | (col & 0xFFFFFF);
        if (((col >>> 24) & 255) < 2 || r <= 0.01) return;
        VertexConsumer vc = buffers.getBuffer(CineRenderTypes.additive(tex));
        Draw.billboard(vc, pose, cam, at, r, spin, col);
        buffers.endBatch(CineRenderTypes.additive(tex));
    }

    /** A shock ring racing out over the floor from {@code at}: {@code k} ticks since it began, gone at 30. */
    static void shock(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 at, float k, float speed, int rgb) {
        if (k < 0 || k >= 30) return;
        float r = 1 + k * speed;
        float a = 1F - k / 30F;
        decal(pose, buffers, cam, RING, at.add(0, 0.08, 0), r, 0, argb(0.85F * a, rgb));
        decal(pose, buffers, cam, THUMP, at.add(0, 0.09, 0), r * 0.85, k * 0.04, argb(0.5F * a, PALE));
    }

    /** A soft column of light standing on {@code base}, {@code h} tall: its own glow wrapped round. */
    static void column(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 base, double h, double r, int bottom) {
        if (((bottom >>> 24) & 255) < 2) return;
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        Draw.tube(g, pose, cam, base, h, r, r * 0.6, 16, bottom, bottom & 0xFFFFFF, 1F, 1F, 0F, 0);
        buffers.endBatch(CineRenderTypes.glow());
    }
}
