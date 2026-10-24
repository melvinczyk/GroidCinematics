package com.groid.cinematics.dragon.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.fml.ModList;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * The dragon's void beam: Evolved Dagonzilla's own beam when Ben's Titans is there, else (below) drawn along +Z from the pose's origin: a hot white-violet core and a wide violet glow round it, both made of the
 * beacon's scrolling beam texture, so it reads as light pouring out (the breath beam, its pillars and the crystals' bolts).
 */
public final class DragonBeamDraw {
    private static final ResourceLocation BEAM = new ResourceLocation("textures/entity/beacon_beam.png");

    private DragonBeamDraw() {}

    public static void draw(PoseStack pose, MultiBufferSource buffers, float width, float length, float time, float alpha) {
        if (length <= 0.05F || width <= 0.01F) return;
        if (ModList.get().isLoaded("benstitans")) {
            // the pack's own beam: Evolved Dagonzilla's, with its textures and end model
            com.groid.cinematics.compat.benstitans.client.DagonBolts.drawLoaned(pose, buffers, time, width, length);
            return;
        }
        float scroll = -time * 0.12F;
        // the glow: wide, faint, translucent
        prism(pose, buffers.getBuffer(RenderType.beaconBeam(BEAM, true)), width, length, scroll * 0.6F, 150, 60, 255, (int) (110 * alpha));
        prism(pose, buffers.getBuffer(RenderType.beaconBeam(BEAM, true)), width * 0.62F, length, scroll * 0.8F, 205, 120, 255, (int) (170 * alpha));
        // the core
        prism(pose, buffers.getBuffer(RenderType.beaconBeam(BEAM, false)), width * 0.28F, length, scroll, 250, 225, 255, (int) (255 * alpha));
    }

    /** Four faces of a square tube of half-width {@code r}, from z 0 to {@code len}. */
    private static void prism(PoseStack pose, VertexConsumer v, float r, float len, float v0, int cr, int cg, int cb, int a) {
        Matrix4f m = pose.last().pose();
        Matrix3f n = pose.last().normal();
        float v1 = v0 + len / Math.max(0.5F, r * 4);
        float[][] corners = {{-r, -r}, {r, -r}, {r, r}, {-r, r}};
        for (int i = 0; i < 4; i++) {
            float[] p = corners[i], q = corners[(i + 1) % 4];
            vert(v, m, n, p[0], p[1], 0, 0, v1, cr, cg, cb, a);
            vert(v, m, n, p[0], p[1], len, 0, v0, cr, cg, cb, a);
            vert(v, m, n, q[0], q[1], len, 1, v0, cr, cg, cb, a);
            vert(v, m, n, q[0], q[1], 0, 1, v1, cr, cg, cb, a);
        }
    }

    private static void vert(VertexConsumer v, Matrix4f m, Matrix3f n, float x, float y, float z, float u, float vv, int r, int g, int b, int a) {
        v.vertex(m, x, y, z).color(r, g, b, Mth.clamp(a, 0, 255)).uv(u, vv).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(0xF000F0).normal(n, 0, 1, 0).endVertex();
    }
}
