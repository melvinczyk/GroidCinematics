package com.groid.cinematics.compat.bfb.helvar.client;

import com.groid.cine.fx.CineRenderTypes;
import com.groid.cine.fx.Draw;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * Souls drawn the way Yazz's Dungeons draws the Twisted Warden's escaping souls: its own soul sprite ({@code ydtwo:textures/misc/soul.png},
 * a little white spirit, tinted from its cyan palette) leading a long wriggling ribbon of light. Without that mod the head is our glow.
 * A spirit is a path ({@link Path}: where it is at a time); the tail is the path behind it.
 */
public final class Spirits {
    private static final ResourceLocation YAZZ = new ResourceLocation("ydtwo", "textures/misc/soul.png");
    /** Soul blues (the user, 2026-10-26: "the souls need to be blue not white"), Yazz's own cyan at the pale end. */
    private static final int[] PALETTE = {0x3FA8FF, 0x2A7BFF, 0x52C8FF, 0x1A6CFF, 0x38A8FF, 0x63C2FF, 0x2F8CFF};
    private static Boolean haveYazz;

    private Spirits() {}

    public interface Path {
        Vec3 at(float t);
    }

    private static ResourceLocation head() {
        if (haveYazz == null) haveYazz = Minecraft.getInstance().getResourceManager().getResource(YAZZ).isPresent();
        return haveYazz ? YAZZ : HelvarFx.GLOW;
    }

    public static int color(int seed) {
        return PALETTE[Math.floorMod(seed * 7 + 3, PALETTE.length)];
    }

    /** Its wriggle off a straight line: two waves across its way, as Yazz's souls swim. */
    public static Vec3 wiggle(Vec3 p, Vec3 dir, float t, int seed, double amp) {
        Vec3 side = dir.cross(new Vec3(0, 1, 0));
        if (side.lengthSqr() < 1e-6) side = new Vec3(1, 0, 0);
        side = side.normalize();
        Vec3 up = side.cross(dir).normalize();
        float ph = seed * 1.7F;
        double a = amp * Mth.sin(t * 0.62F * 0.6F + ph), b = amp * 0.8 * Mth.sin(t * 0.63F * 0.45F + ph * 2.3F);
        return p.add(side.scale(a)).add(up.scale(b));
    }

    /** One spirit at {@code t} along {@code path}: its sprite and its tail ({@code tail} ticks of its way behind it). */
    public static void draw(MultiBufferSource.BufferSource buffers, PoseStack pose, Vec3 cam, Path path, float t, float tail, float size, float alpha, int seed) {
        if (alpha <= 0.01F) return;
        int col = color(seed);
        float r = ((col >> 16) & 255) / 255F, g = ((col >> 8) & 255) / 255F, bl = (col & 255) / 255F;
        // the ribbon: camera-facing, widest at the head, thinning and fading down its length
        VertexConsumer glow = buffers.getBuffer(CineRenderTypes.glow());
        int n = 10;
        Vec3 prev = path.at(t);
        double w0 = 0.3 * size;
        for (int i = 1; i <= n; i++) {
            float k0 = (i - 1) / (float) n, k1 = i / (float) n;
            Vec3 p = path.at(t - tail * k1);
            Vec3 d = prev.subtract(p);
            Vec3 view = prev.subtract(cam);
            Vec3 side = d.cross(view);
            if (side.lengthSqr() > 1e-8) {
                side = side.normalize();
                double wa = w0 * (1 - k0 * 0.85), wb = w0 * (1 - k1 * 0.85);
                int ca = Draw.argb(alpha * (1 - k0 * 0.9F), r, g, bl), cb = Draw.argb(alpha * (1 - k1 * 0.9F), r, g, bl);
                Draw.quad(glow, pose, cam, prev.add(side.scale(wa)), p.add(side.scale(wb)), p.subtract(side.scale(wb)), prev.subtract(side.scale(wa)), ca, cb, cb, ca);
            }
            prev = p;
        }
        buffers.endBatch(CineRenderTypes.glow());
        // the head: Yazz's spirit, with a soft light round it
        Vec3 at = path.at(t);
        VertexConsumer h = buffers.getBuffer(CineRenderTypes.additive(head()));
        Draw.billboard(h, pose, cam, at, 0.24F * size, 0.25F * Mth.sin(t * 0.3F + seed), Draw.argb(alpha, Math.min(1, r + 0.2F), Math.min(1, g + 0.2F), 1F));
        buffers.endBatch(CineRenderTypes.additive(head()));
        HelvarFx.light(pose, buffers, cam, at, 0.7F * size, HelvarFx.argbA(col, 0.45F * alpha), HelvarFx.GLOW, 0);
    }

    /**
     * A soul leaving a body: a quick launch up and out (Yazz's forward-up cone), then a long wriggling climb into the dark.
     * {@code age} ticks since it left {@code from}.
     */
    public static Vec3 escape(Vec3 from, float age, int seed) {
        double an = seed * 2.399, out = 1.2 * (1 - Math.exp(-age / 6.0));
        Vec3 o = from.add(Math.cos(an) * out, 0, Math.sin(an) * out);
        Vec3 p = o.add(0, 0.06 * age + 0.0009 * age * age, 0);
        return wiggle(p, new Vec3(0, 1, 0), age, seed, 0.45);
    }

    /** Every frame's draw for a soul on {@link #escape}: born at {@code born}, gone after {@code life} ticks. */
    public static void escaping(MultiBufferSource.BufferSource buffers, PoseStack pose, Vec3 cam, Vec3 from, float time, float born, float life, float size, float alpha, int seed) {
        float age = time - born;
        if (age <= 0 || age > life) return;
        float a = alpha * Math.min(1F, age / 4F) * (1 - HelvarFx.ramp(age, life * 0.7F, life));
        draw(buffers, pose, cam, x -> escape(from, Math.max(0, x - born), seed), time, Math.min(age, 12), size, a, seed);
    }
}
