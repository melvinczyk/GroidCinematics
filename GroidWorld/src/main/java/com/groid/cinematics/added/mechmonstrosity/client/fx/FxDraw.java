package com.groid.cinematics.added.mechmonstrosity.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** GROID: drawing helpers for the Mech Monstrosity's effects: additive, full-bright quads (strips between two points that turn to face the camera, billboards, flat rings). */
final class FxDraw {
    static final ResourceLocation BEAM = tex("beam"), GLOW = tex("glow"), FLARE = tex("flare"), BOLT = tex("bolt"), WAVE = tex("wave"), STREAK = tex("streak");

    private FxDraw() {}

    private static ResourceLocation tex(String n) {
        return new ResourceLocation("groidcinematics", "textures/mechmonstrosity/fx/" + n + ".png");
    }

    static VertexConsumer buf(MultiBufferSource b, ResourceLocation t) {
        return b.getBuffer(RenderType.eyes(t));
    }

    /** The camera, relative to the entity's drawn position (the origin of everything the renderer draws). */
    static Vec3 camRel(Entity e, float pt) {
        Vec3 cam = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        return cam.subtract(Mth.lerp(pt, e.xo, e.getX()), Mth.lerp(pt, e.yo, e.getY()), Mth.lerp(pt, e.zo, e.getZ()));
    }

    static void vtx(VertexConsumer c, PoseStack.Pose p, Vec3 v, float u, float w, float[] col) {
        c.vertex(p.pose(), (float) v.x, (float) v.y, (float) v.z).color(col[0], col[1], col[2], col[3]).uv(u, w)
                .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT).normal(p.normal(), 0, 1, 0).endVertex();
    }

    /** A quad a(u0,v0) b(u0,v1) c(u1,v1) d(u1,v0), drawn from both sides. */
    static void quad(VertexConsumer c, PoseStack.Pose p, Vec3 a, Vec3 b, Vec3 cc, Vec3 d, float u0, float v0, float u1, float v1, float[] col) {
        vtx(c, p, a, u0, v0, col);
        vtx(c, p, b, u0, v1, col);
        vtx(c, p, cc, u1, v1, col);
        vtx(c, p, d, u1, v0, col);
        vtx(c, p, d, u1, v0, col);
        vtx(c, p, cc, u1, v1, col);
        vtx(c, p, b, u0, v1, col);
        vtx(c, p, a, u0, v0, col);
    }

    /** A ribbon from {@code from} to {@code to}, {@code half} blocks to each side, turned to face the camera; u runs along it, v across. */
    static void strip(VertexConsumer c, PoseStack.Pose p, Vec3 from, Vec3 to, Vec3 camRel, double half, float u0, float u1, float[] col) {
        Vec3 dir = to.subtract(from);
        Vec3 side = dir.cross(camRel.subtract(from.add(to).scale(0.5)));
        if (side.lengthSqr() < 1e-9) side = dir.cross(new Vec3(0, 1, 0));
        if (side.lengthSqr() < 1e-9) return;
        side = side.normalize().scale(half);
        quad(c, p, from.add(side), from.subtract(side), to.subtract(side), to.add(side), u0, 0, u1, 1, col);
    }

    /** A ribbon whose alpha runs from {@code aFrom} at its start to {@code aTo} at its end (the beam's soft start). */
    static void stripFade(VertexConsumer c, PoseStack.Pose p, Vec3 from, Vec3 to, Vec3 camRel, double half, float u0, float u1, float[] col, float aFrom, float aTo) {
        Vec3 dir = to.subtract(from);
        Vec3 side = dir.cross(camRel.subtract(from.add(to).scale(0.5)));
        if (side.lengthSqr() < 1e-9) side = dir.cross(new Vec3(0, 1, 0));
        if (side.lengthSqr() < 1e-9) return;
        side = side.normalize().scale(half);
        float[] c0 = rgba(col[0], col[1], col[2], col[3] * aFrom), c1 = rgba(col[0], col[1], col[2], col[3] * aTo);
        Vec3 a = from.add(side), b = from.subtract(side), cc = to.subtract(side), d = to.add(side);
        vtx(c, p, a, u0, 0, c0);
        vtx(c, p, b, u0, 1, c0);
        vtx(c, p, cc, u1, 1, c1);
        vtx(c, p, d, u1, 0, c1);
        vtx(c, p, d, u1, 0, c1);
        vtx(c, p, cc, u1, 1, c1);
        vtx(c, p, b, u0, 1, c0);
        vtx(c, p, a, u0, 0, c0);
    }

    /** A ribbon along a ray that fades in over its first blocks and out over its last two. */
    static void soft(VertexConsumer c, PoseStack.Pose p, Vec3 dir, double len, Vec3 camRel, double half, float u0, float uRep, float[] col) {
        double in = Math.min(6.0, len * 0.4), out = Math.min(2.5, len * 0.2);
        double[] at = {0, in, len - out, len};
        float[] al = {0f, 1f, 1f, 0.35f};
        for (int i = 0; i < 3; i++)
            stripFade(c, p, dir.scale(at[i]), dir.scale(at[i + 1]), camRel, half, u0 + uRep * (float) (at[i] / len), u0 + uRep * (float) (at[i + 1] / len), col, al[i], al[i + 1]);
    }

    /** The same soft ribbon with a fixed side vector (the crossed planes that give the beam body when seen end-on). */
    static void softSide(VertexConsumer c, PoseStack.Pose p, Vec3 dir, double len, Vec3 side, float u0, float uRep, float[] col) {
        double in = Math.min(7.0, len * 0.45), out = Math.min(3.5, len * 0.25);
        double[] at = {0, in, len - out, len};
        float[] al = {0f, 1f, 1f, 0f};
        for (int i = 0; i < 3; i++) {
            Vec3 f = dir.scale(at[i]), t = dir.scale(at[i + 1]);
            float[] c0 = rgba(col[0], col[1], col[2], col[3] * al[i]), c1 = rgba(col[0], col[1], col[2], col[3] * al[i + 1]);
            float ua = u0 + uRep * (float) (at[i] / len), ub = u0 + uRep * (float) (at[i + 1] / len);
            Vec3 a = f.add(side), b = f.subtract(side), cc = t.subtract(side), d = t.add(side);
            vtx(c, p, a, ua, 0, c0);
            vtx(c, p, b, ua, 1, c0);
            vtx(c, p, cc, ub, 1, c1);
            vtx(c, p, d, ub, 0, c1);
            vtx(c, p, d, ub, 0, c1);
            vtx(c, p, cc, ub, 1, c1);
            vtx(c, p, b, ua, 1, c0);
            vtx(c, p, a, ua, 0, c0);
        }
    }

    /** A ribbon with a fixed side vector (for the cross planes of the beam). */
    static void strip(VertexConsumer c, PoseStack.Pose p, Vec3 from, Vec3 to, Vec3 side, float u0, float u1, float[] col) {
        quad(c, p, from.add(side), from.subtract(side), to.subtract(side), to.add(side), u0, 0, u1, 1, col);
    }

    /** A square sprite of this size facing the camera, turned by {@code rot} radians. */
    static void billboard(VertexConsumer c, PoseStack.Pose p, Vec3 at, Vec3 camRel, double size, double rot, float[] col) {
        Vec3 toCam = camRel.subtract(at).normalize();
        Vec3 right = new Vec3(0, 1, 0).cross(toCam);
        if (right.lengthSqr() < 1e-9) right = new Vec3(1, 0, 0);
        right = right.normalize();
        Vec3 up = toCam.cross(right);
        double h = size * 0.5, cs = Math.cos(rot), sn = Math.sin(rot);
        Vec3 r = right.scale(cs).add(up.scale(sn)).scale(h), u = up.scale(cs).subtract(right.scale(sn)).scale(h);
        quad(c, p, at.subtract(r).add(u), at.subtract(r).subtract(u), at.add(r).subtract(u), at.add(r).add(u), 0, 0, 1, 1, col);
    }

    /** A flat square on the ground plane (horizontal) of this size. */
    static void flat(VertexConsumer c, PoseStack.Pose p, Vec3 at, double size, float[] col) {
        double h = size * 0.5;
        quad(c, p, at.add(-h, 0, -h), at.add(-h, 0, h), at.add(h, 0, h), at.add(h, 0, -h), 0, 0, 1, 1, col);
    }

    static float[] rgba(float r, float g, float b, float a) {
        return new float[]{r, g, b, Mth.clamp(a, 0, 1)};
    }
}
