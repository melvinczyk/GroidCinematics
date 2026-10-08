package com.groid.cinematics.legendary.obliterator.client;

import com.groid.cinematics.client.fx.CineRenderTypes;
import com.groid.cinematics.client.fx.Draw;
import com.groid.cinematics.client.fx.Ember;
import com.groid.cinematics.client.fx.Ghost;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * The Obliterator's effects: light drawn by hand (its eye, in the sky; the portals its hounds come through) in the green of its own
 * annihilation. Nothing here needs another boss mod. Client side only.
 */
final class ObliteratorFx {
    /** Its annihilation green (the particles and the beam of its own mod). */
    static final int GREEN = 0x4CFF6A, DEEP = 0x0B5A2A, PALE = 0xD8FFE0;

    private ObliteratorFx() {}

    static float smooth(double k) {
        k = Mth.clamp(k, 0, 1);
        return (float) (k * k * (3 - 2 * k));
    }

    static float ramp(float t, float a, float z) {
        return smooth((t - a) / (z - a));
    }

    static void at(String id, Vec3 p, float volume, float pitch) {
        com.groid.cinematics.client.CineSound.at(id, p, volume, pitch);
    }

    static void flat(String id, float volume, float pitch) {
        com.groid.cinematics.client.CineSound.flat(id, volume, pitch);
    }

    private static int col(int rgb, float a) {
        return Draw.argb(a, (rgb >> 16 & 255) / 255F, (rgb >> 8 & 255) / 255F, (rgb & 255) / 255F);
    }

    /**
     * Its eye, in light, hung in the sky at {@code c} and turned to look at {@code toward}: an almond lid {@code r} wide that
     * {@code open} (0..1) draws apart, an iris ring and a slit of a pupil, flickering with {@code time}.
     */
    static void eye(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 c, Vec3 toward, double r, float open, float alpha, float time) {
        if (open <= 0.01F || alpha <= 0.01F) return;
        Vec3 dir = toward.subtract(c).normalize();
        Vec3 right = new Vec3(dir.z, 0, -dir.x);
        if (right.lengthSqr() < 1e-6) right = new Vec3(1, 0, 0);
        right = right.normalize();
        Vec3 up = dir.cross(right).normalize();
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        float flick = 0.9F + 0.1F * Mth.sin(time * 0.31F) * Mth.sin(time * 0.13F + 1F);
        float a = alpha * flick;
        int cols = 32;
        double hMax = r * 0.36 * open;
        int edge = col(GREEN, 0.0F), mid = col(GREEN, 0.42F * a), lid = col(PALE, 1.0F * a);
        double px = 0, pu = 0, pl = 0;
        for (int i = 0; i <= cols; i++) {
            double x = -1 + 2.0 * i / cols;
            double w = Math.pow(Math.max(0, 1 - x * x), 0.72);
            double yu = hMax * w, yl = -hMax * 0.78 * w;
            if (i > 0) {
                Vec3 a0 = c.add(right.scale(px * r)), a1 = c.add(right.scale(x * r));
                // the body of the lid: light thickest at the middle line, gone at the lids
                Draw.quad(g, pose, cam, a0.add(up.scale(pl)), a1.add(up.scale(yl)), a1, a0, edge, edge, mid, mid);
                Draw.quad(g, pose, cam, a0, a1, a1.add(up.scale(yu)), a0.add(up.scale(pu)), mid, mid, edge, edge);
                // the lid itself, a bright line along both edges
                double t = r * 0.026;
                Draw.quad(g, pose, cam, a0.add(up.scale(pu - t)), a1.add(up.scale(yu - t)), a1.add(up.scale(yu + t)), a0.add(up.scale(pu + t)), lid, lid, lid, lid);
                Draw.quad(g, pose, cam, a0.add(up.scale(pl - t)), a1.add(up.scale(yl - t)), a1.add(up.scale(yl + t)), a0.add(up.scale(pl + t)), lid, lid, lid, lid);
            }
            px = x;
            pu = yu;
            pl = yl;
        }
        // the iris: a ring of green light, and the slit down its middle
        double ri = Math.min(hMax * 0.92, r * 0.2);
        int seg = 28;
        int inner = col(GREEN, 0.35F * a), ring = col(GREEN, 1.0F * a);
        for (int i = 0; i < seg; i++) {
            double a0 = Math.PI * 2 * i / seg, a1 = Math.PI * 2 * (i + 1) / seg;
            Vec3 o0 = c.add(right.scale(Math.cos(a0) * ri)).add(up.scale(Math.sin(a0) * ri));
            Vec3 o1 = c.add(right.scale(Math.cos(a1) * ri)).add(up.scale(Math.sin(a1) * ri));
            Vec3 i0 = c.add(right.scale(Math.cos(a0) * ri * 0.45)).add(up.scale(Math.sin(a0) * ri * 0.45));
            Vec3 i1 = c.add(right.scale(Math.cos(a1) * ri * 0.45)).add(up.scale(Math.sin(a1) * ri * 0.45));
            Draw.quad(g, pose, cam, i0, i1, o1, o0, inner, inner, ring, ring);
        }
        double sw = ri * 0.13, sh = ri * 0.95;
        int slit = col(PALE, a);
        Draw.quad(g, pose, cam, c.add(up.scale(-sh)), c.add(right.scale(sw)), c.add(up.scale(sh)), c.add(right.scale(-sw)), 0, slit, 0, slit);
        buffers.endBatch(CineRenderTypes.glow());
    }

    /** A portal standing on the ground at {@code c}, its face turned to {@code toward}: a ring of green light {@code r} across, {@code k} open (0..1). */
    static void portal(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 c, Vec3 toward, double r, float k, float time) {
        if (k <= 0.01F) return;
        Vec3 dir = toward.subtract(c).multiply(1, 0, 1).normalize();
        Vec3 right = new Vec3(dir.z, 0, -dir.x);
        Vec3 up = new Vec3(0, 1, 0);
        Vec3 mid = c.add(0, r * 1.15 * k, 0);
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        int seg = 36;
        double rr = r * k;
        float pulse = 0.85F + 0.15F * Mth.sin(time * 0.4F);
        int clear = col(GREEN, 0.0F), rim = col(PALE, 0.9F * k * pulse), disc = col(GREEN, 0.12F * k * pulse), thick = col(GREEN, 0.7F * k * pulse);
        for (int i = 0; i < seg; i++) {
            double a0 = Math.PI * 2 * i / seg, a1 = Math.PI * 2 * (i + 1) / seg;
            Vec3 o0 = mid.add(right.scale(Math.cos(a0) * rr * 0.82)).add(up.scale(Math.sin(a0) * rr * 1.15));
            Vec3 o1 = mid.add(right.scale(Math.cos(a1) * rr * 0.82)).add(up.scale(Math.sin(a1) * rr * 1.15));
            Vec3 e0 = mid.add(right.scale(Math.cos(a0) * rr * 0.96)).add(up.scale(Math.sin(a0) * rr * 1.3));
            Vec3 e1 = mid.add(right.scale(Math.cos(a1) * rr * 0.96)).add(up.scale(Math.sin(a1) * rr * 1.3));
            Draw.quad(g, pose, cam, mid, mid, o1, o0, disc, disc, disc, disc);
            Draw.quad(g, pose, cam, o0, o1, e1, e0, thick, thick, rim, rim);
            Draw.quad(g, pose, cam, e0, e1, e1.add(dir.scale(0.0)).add(0, 0, 0), e0, rim, rim, clear, clear);
        }
        buffers.endBatch(CineRenderTypes.glow());
    }

    /** A column of green light up from {@code base}, {@code h} tall and {@code r} wide at its foot: two crossed sheets, brightest low. */
    static void beam(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 base, double h, double r, float alpha, float time) {
        if (alpha <= 0.01F) return;
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        float flick = 0.9F + 0.1F * Mth.sin(time * 0.7F);
        int foot = col(GREEN, 0.75F * alpha * flick), top = col(GREEN, 0.0F), core = col(PALE, 0.95F * alpha * flick);
        for (int k = 0; k < 2; k++) {
            Vec3 side = k == 0 ? new Vec3(1, 0, 0) : new Vec3(0, 0, 1);
            for (double[] w : new double[][]{{r, 0}, {r * 0.3, 1}}) {
                Vec3 s = side.scale(w[0]);
                int c0 = w[1] == 0 ? foot : core;
                Draw.quad(g, pose, cam, base.subtract(s), base.add(s), base.add(0, h, 0).add(s.scale(0.5)), base.add(0, h, 0).subtract(s.scale(0.5)), c0, c0, top, top);
            }
        }
        buffers.endBatch(CineRenderTypes.glow());
    }

    /** One of its hounds, drawn as light (an Annihilation Pursuer, from Legendary Monsters), {@code index} picks its own actor. */
    static void hound(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, float partial, int index, Vec3 at, float yaw, float scale, float alpha) {
        Entity e = Ghost.actor("legendary_monsters:annihilation_pursuer", "obl_hound_" + index);
        if (e == null || alpha <= 0.02F) return;
        Ghost.draw(e, at, yaw, scale, Draw.argb(alpha, 0.35F, 1F, 0.5F), pose, buffers, cam, partial, null);
        buffers.endBatch(CineRenderTypes.glow());
    }

    /** Light pulled in from all round to {@code target}: matter the dark can spare. */
    static void converge(Vec3 target, double radius, int n, RandomSource rnd) {
        for (int i = 0; i < n; i++) {
            double th = rnd.nextDouble() * Math.PI * 2, ph = Math.acos(1 - 2 * rnd.nextDouble());
            Vec3 p = target.add(Math.sin(ph) * Math.cos(th) * radius, Math.cos(ph) * radius * 0.7, Math.sin(ph) * Math.sin(th) * radius);
            Ember.converge(p, target, "minecraft:soul_fire_flame", 22 + rnd.nextInt(12), 0.35F, GREEN, 0.9F);
        }
    }

    static void burst(Vec3 at, int n, double speed, RandomSource rnd) {
        var level = Minecraft.getInstance().level;
        if (level == null) return;
        for (int i = 0; i < n; i++) {
            Vec3 d = new Vec3(rnd.nextGaussian(), rnd.nextGaussian() * 0.6, rnd.nextGaussian()).normalize().scale(speed * (0.4 + rnd.nextDouble()));
            level.addParticle(net.minecraft.core.particles.ParticleTypes.SOUL_FIRE_FLAME, at.x, at.y, at.z, d.x, d.y, d.z);
        }
    }
}
