package com.groid.cinematics.compat.legendary.obliterator.client;

import com.groid.cinematics.cinema.fx.CineRenderTypes;
import com.groid.cinematics.cinema.fx.Draw;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

import static com.groid.cinematics.compat.legendary.obliterator.client.ObliteratorFx.GREEN;
import static com.groid.cinematics.compat.legendary.obliterator.client.ObliteratorFx.PALE;

/**
 * More of the Obliterator's light, drawn by hand: the Builders' seal, lightning, a shockwave across the floor, and the lines that
 * run out along the hall's four roads. All additive, depth-tested (the hall's walls hide them), client side only.
 */
final class ObliteratorLight {
    private ObliteratorLight() {}

    private static int col(int rgb, float a) {
        return Draw.argb(a, (rgb >> 16 & 255) / 255F, (rgb >> 8 & 255) / 255F, (rgb & 255) / 255F);
    }

    private static Vec3[] basis(Vec3 normal) {
        Vec3 n = normal.normalize();
        Vec3 u = Math.abs(n.y) > 0.9 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0).cross(n).normalize();
        Vec3 v = n.cross(u).normalize();
        return new Vec3[]{u, v};
    }

    private static Vec3 side(Vec3 normal, Vec3 d) {
        Vec3 s = normal.cross(d);
        return s.lengthSqr() < 1e-8 ? new Vec3(1, 0, 0) : s.normalize();
    }

    /**
     * The Builders' seal: rings of broken arc and tick marks, turning against each other, standing in the plane across {@code normal}
     * at {@code c}, {@code r} wide. {@code spin} is its clock (radians); {@code alpha} its strength; {@code crack} (0..1) breaks the arcs
     * apart (they slide off their rings and thin out) as the seal fails.
     */
    static void seal(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 c, Vec3 normal, double r, float spin, float alpha, float crack) {
        if (alpha <= 0.01F) return;
        Vec3[] b = basis(normal);
        Vec3 u = b[0], v = b[1];
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        double[] radii = {1.0, 0.84, 0.66, 0.46, 0.3};
        int core = col(PALE, 0.95F * alpha), edge = col(GREEN, 0.0F), mid = col(GREEN, 0.55F * alpha);
        for (int i = 0; i < radii.length; i++) {
            double rr = r * radii[i], w = r * (i == 0 ? 0.022 : 0.014);
            int arcs = 5 + 2 * i;
            double dir = i % 2 == 0 ? 1 : -1, base = spin * dir * (0.55 + 0.2 * i);
            for (int a = 0; a < arcs; a++) {
                double span = Math.PI * 2 / arcs;
                // a cracked seal's arcs drift off their rings, each its own way, and shorten
                double drift = crack * (Math.sin(a * 12.9898 + i * 4.1) * 0.9), grow = 1 - 0.55 * crack * (0.5 + 0.5 * Math.sin(a * 78.233 + i));
                double a0 = base + a * span + drift, a1 = a0 + span * (0.64 - 0.06 * i) * grow;
                double rOff = rr + crack * Math.sin(a * 3.7 + i) * r * 0.06;
                int steps = 8;
                for (int k = 0; k < steps; k++) {
                    double t0 = a0 + (a1 - a0) * k / steps, t1 = a0 + (a1 - a0) * (k + 1) / steps;
                    Vec3 p0 = c.add(u.scale(Math.cos(t0) * rOff)).add(v.scale(Math.sin(t0) * rOff));
                    Vec3 p1 = c.add(u.scale(Math.cos(t1) * rOff)).add(v.scale(Math.sin(t1) * rOff));
                    Vec3 o0 = p0.subtract(c).normalize().scale(w), o1 = p1.subtract(c).normalize().scale(w);
                    Draw.quad(g, pose, cam, p0.subtract(o0.scale(2.2)), p1.subtract(o1.scale(2.2)), p1, p0, edge, edge, mid, mid);
                    Draw.quad(g, pose, cam, p0, p1, p1.add(o1), p0.add(o0), core, core, mid, mid);
                    Draw.quad(g, pose, cam, p0.add(o0), p1.add(o1), p1.add(o1.scale(3)), p0.add(o0.scale(3)), mid, mid, edge, edge);
                }
            }
            // tick marks between this ring and the next
            if (i + 1 < radii.length) {
                int ticks = 18 + 6 * i;
                for (int k = 0; k < ticks; k++) {
                    double ang = -spin * dir * 0.2 + k * Math.PI * 2 / ticks;
                    if (crack > 0 && Math.sin(k * 5.1 + i) * 0.5 + 0.5 < crack * 0.8) continue;
                    Vec3 d = u.scale(Math.cos(ang)).add(v.scale(Math.sin(ang)));
                    Vec3 p0 = c.add(d.scale(rr - w * 3)), p1 = c.add(d.scale(r * radii[i + 1] + w * 3));
                    Vec3 sd = side(normal, d).scale(w * 0.5);
                    Draw.quad(g, pose, cam, p0.subtract(sd), p1.subtract(sd), p1.add(sd), p0.add(sd), mid, mid, mid, mid);
                }
            }
        }
        buffers.endBatch(CineRenderTypes.glow());
    }

    /** A jagged bolt from {@code a} to {@code b}, redrawn from {@code seed} (flicker it by changing the seed); {@code width} in blocks. */
    static void lightning(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 a, Vec3 b, long seed, double width, float alpha) {
        if (alpha <= 0.01F) return;
        RandomSource rnd = RandomSource.create(seed);
        Vec3 d = b.subtract(a);
        double len = d.length();
        if (len < 0.1) return;
        Vec3 dir = d.scale(1 / len);
        int n = Math.max(4, (int) (len / 1.6));
        Vec3[] pts = new Vec3[n + 1];
        pts[0] = a;
        pts[n] = b;
        Vec3 perp1 = Math.abs(dir.y) > 0.9 ? new Vec3(1, 0, 0) : new Vec3(0, 1, 0).cross(dir).normalize(), perp2 = dir.cross(perp1).normalize();
        for (int i = 1; i < n; i++) {
            double off = len * 0.035;
            pts[i] = a.add(d.scale(i / (double) n)).add(perp1.scale((rnd.nextDouble() - 0.5) * 2 * off)).add(perp2.scale((rnd.nextDouble() - 0.5) * 2 * off));
        }
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        Vec3 view = a.add(b).scale(0.5).subtract(cam);
        for (int pass = 0; pass < 2; pass++) {
            double w = pass == 0 ? width * 3.2 : width;
            int c0 = pass == 0 ? col(GREEN, 0.38F * alpha) : col(PALE, alpha);
            for (int i = 0; i < n; i++) {
                Vec3 seg = pts[i + 1].subtract(pts[i]);
                Vec3 sd = seg.cross(view);
                if (sd.lengthSqr() < 1e-10) continue;
                sd = sd.normalize().scale(w * 0.5);
                Draw.quad(g, pose, cam, pts[i].subtract(sd), pts[i + 1].subtract(sd), pts[i + 1].add(sd), pts[i].add(sd), c0, c0, c0, c0);
            }
        }
        buffers.endBatch(CineRenderTypes.glow());
    }

    /** A shockwave across the floor: a bright ring at radius {@code r} with a wall of light standing up from it {@code h} tall. */
    static void shock(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 c, double r, double width, double h, float alpha) {
        if (alpha <= 0.01F || r <= 0.05) return;
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        int seg = 56;
        int foot = col(PALE, 0.9F * alpha), top = col(GREEN, 0F), faint = col(GREEN, 0.0F), mid = col(GREEN, 0.5F * alpha);
        for (int i = 0; i < seg; i++) {
            double a0 = Math.PI * 2 * i / seg, a1 = Math.PI * 2 * (i + 1) / seg;
            Vec3 i0 = c.add(Math.cos(a0) * (r - width), 0.04, Math.sin(a0) * (r - width)), i1 = c.add(Math.cos(a1) * (r - width), 0.04, Math.sin(a1) * (r - width));
            Vec3 o0 = c.add(Math.cos(a0) * r, 0.04, Math.sin(a0) * r), o1 = c.add(Math.cos(a1) * r, 0.04, Math.sin(a1) * r);
            Draw.quad(g, pose, cam, i0, i1, o1, o0, faint, faint, foot, foot);
            Draw.quad(g, pose, cam, o0, o1, o1.add(Math.cos(a1) * width * 0.3, 0, Math.sin(a1) * width * 0.3), o0.add(Math.cos(a0) * width * 0.3, 0, Math.sin(a0) * width * 0.3), foot, foot, faint, faint);
            Draw.quad(g, pose, cam, o0, o1, o1.add(0, h, 0), o0.add(0, h, 0), mid, mid, top, top);
        }
        buffers.endBatch(CineRenderTypes.glow());
    }

    /**
     * Light running out of {@code c} along the floor's four roads (the world's axes: the hall's arches lie on them), {@code k} (0..1) of the way
     * to {@code len}, a hot head at the front and a trail behind it.
     */
    static void floorLines(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 c, double len, float k, float alpha, float time) {
        if (k <= 0.005F || alpha <= 0.01F) return;
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        Vec3[] dirs = {new Vec3(1, 0, 0), new Vec3(-1, 0, 0), new Vec3(0, 0, 1), new Vec3(0, 0, -1)};
        float flick = 0.85F + 0.15F * Mth.sin(time * 0.9F);
        for (Vec3 d : dirs) {
            double head = len * k;
            Vec3 o = c.add(0, 0.05, 0);
            Vec3 a = o.add(d.scale(1.4)), tail = o.add(d.scale(Math.max(1.4, head - len * 0.7))), h = o.add(d.scale(head));
            int cold = col(GREEN, 0.0F), warm = col(GREEN, 0.55F * alpha * flick), hot = col(PALE, 0.95F * alpha);
            Draw.strip(g, pose, cam, tail, h, 1.5, warm, cold);
            Draw.strip(g, pose, cam, a, tail, 0.55, warm, cold);
            Draw.strip(g, pose, cam, h.subtract(d.scale(Math.min(5, head))), h.add(d.scale(0.8)), 1.1, hot, cold);
        }
        buffers.endBatch(CineRenderTypes.glow());
    }
}
