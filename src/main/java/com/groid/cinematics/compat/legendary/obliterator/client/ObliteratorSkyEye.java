package com.groid.cinematics.compat.legendary.obliterator.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cinema.fx.CineRenderTypes;
import com.groid.cinematics.cinema.fx.Draw;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/**
 * The Obliterator's eye as the sky has it, built the way Helvar's Eye is ({@code helvar.client.EyeFx}): not a flame round a slit but a whole
 * eye, a lens of rings that the lids open (the iris clamped to them), a sclera, veins, a ringed iris, a slit of a pupil. Here it is the
 * green of an Eye of Ender: a deep emerald white shading to teal at the lids, veins of cyan, an iris of lime and gold fibres burning to a
 * pale heart, a black slit. It is drawn flat in the plane across {@code toward}, {@code r} half-wide, so that it can be hung as huge as the sky.
 * It searches (snapping saccades) and then locks on the camera, like the small one ({@link ObliteratorFx#eye}).
 */
final class ObliteratorSkyEye {
    private static final ResourceLocation GLOW = GroidCinematics.id("textures/fx/glow.png");
    /** The lens's half-height as a fraction of its half-width; the lower lid is shallower than the upper. */
    private static final float LIDH = 0.5F, LOW = 0.78F;
    private static final int N = 72;

    private ObliteratorSkyEye() {}

    private interface Pos {
        Vec3 at(int seg, int ring);
    }

    private interface Col {
        int at(int seg, int ring);
    }

    /** The plane of the eye: centre, its two axes, and how wide (blocks) and how far open (lids) it is. */
    private record Lens(Vec3 c, Vec3 right, Vec3 up, double r, float lid) {
        Vec3 p(double u, double v) {
            return c.add(right.scale(u * r)).add(up.scale(v * r));
        }

        float shape(float u) {
            float k = Mth.clamp(u, -1F, 1F);
            return (float) Math.pow(Math.max(0F, 1F - k * k), 0.9);
        }

        float top(float u) {
            return LIDH * lid * shape(u);
        }

        float bot(float u) {
            return -LIDH * LOW * lid * shape(u);
        }

        /** The outline at angle index i (0..N), scaled by {@code s} toward the centre. */
        Vec3 edge(int i, float s) {
            float th = i * Mth.TWO_PI / N, u = Mth.cos(th);
            return p(u * s, (Mth.sin(th) >= 0F ? top(u) : bot(u)) * s);
        }

        /** A point kept inside the lids. */
        Vec3 inside(float u, float v) {
            return p(u, Mth.clamp(v, bot(u), top(u)));
        }
    }

    private static int col(float a, float r, float g, float b) {
        return Draw.argb(Mth.clamp(a, 0F, 1F), Mth.clamp(r, 0F, 1F), Mth.clamp(g, 0F, 1F), Mth.clamp(b, 0F, 1F));
    }

    private static void grid(VertexConsumer vc, PoseStack pose, Vec3 cam, int rings, int segs, Pos p, Col c) {
        for (int k = 0; k < rings; k++)
            for (int i = 0; i < segs; i++)
                Draw.quad(vc, pose, cam, p.at(i, k), p.at(i + 1, k), p.at(i + 1, k + 1), p.at(i, k + 1), c.at(i, k), c.at(i + 1, k), c.at(i + 1, k + 1), c.at(i, k + 1));
    }

    private static float ease(float x) {
        x = Mth.clamp(x, 0F, 1F);
        return x * x * (3F - 2F * x);
    }

    static void draw(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 c, Vec3 toward, double r, float open, float alpha, float time) {
        if (open <= 0.01F || alpha <= 0.01F) return;
        Vec3 dir = toward.subtract(c).normalize();
        Vec3 right = new Vec3(dir.z, 0, -dir.x);
        if (right.lengthSqr() < 1e-6) right = new Vec3(1, 0, 0);
        right = right.normalize();
        Vec3 up = dir.cross(right).normalize();

        float lock = ObliteratorFx.lock(time);
        float flick = 0.92F + 0.08F * Mth.sin(time * 0.31F) * Mth.sin(time * 0.13F + 1F);
        float a = alpha * flick, pulse = 0.9F + 0.1F * Mth.sin(time * 0.11F);
        float lid = ease(open) * (1F - 0.06F * Mth.sin(time * 0.37F) * (1F - ease(open)));        // the lids open, twitching as they go
        float bright = (0.85F + 0.35F * lock) * pulse;
        Lens L = new Lens(c, right, up, r, lid);

        // where it looks: searching, the iris wanders the whole eye; locked, it comes to rest on the lens
        Vec3 toCam = cam.subtract(c).normalize();
        float cx = Mth.clamp((float) toCam.dot(right) * 1.6F, -1F, 1F), cy = Mth.clamp((float) toCam.dot(up) * 1.6F, -1F, 1F);
        float[] sc = ObliteratorFx.search(time);
        float scanU = 0.4F * sc[0] + 0.07F * Mth.sin(time * 0.047F), scanV = 0.12F * sc[1];
        float cu = Mth.lerp(lock, scanU, cx * 0.1F + 0.008F * Mth.sin(time * 0.31F)), cv = Mth.lerp(lock, scanV, cy * 0.07F + 0.006F * Mth.sin(time * 0.27F));

        if (lid < 0.02F) {
            seam(buffers, pose, cam, L, a, time);
            return;
        }
        halo(buffers, pose, cam, L, a, 0.55F + 0.4F * lock);
        VertexConsumer sky = buffers.getBuffer(CineRenderTypes.sky());
        rim(sky, pose, cam, L, a);
        sclera(sky, pose, cam, L, a, bright);
        buffers.endBatch(CineRenderTypes.sky());
        veins(buffers, pose, cam, L, a, cu, cv, time, lock);
        sky = buffers.getBuffer(CineRenderTypes.sky());
        iris(sky, pose, cam, L, a, cu, cv, time, bright, lock);
        pupil(sky, pose, cam, L, a, cu, cv, lock);
        buffers.endBatch(CineRenderTypes.sky());
        light(buffers, pose, cam, L, a, cu, cv, time, lock);
    }

    /** A green light round the lids, added to the dark. */
    private static void halo(MultiBufferSource.BufferSource buffers, PoseStack pose, Vec3 cam, Lens L, float a, float strength) {
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        float k = a * strength * Math.min(1F, L.lid * 3F);
        grid(g, pose, cam, 2, N, (i, ring) -> {
            Vec3 e = L.edge(i, 1F);
            float th = i * Mth.TWO_PI / N, sgn = Mth.sin(th) >= 0F ? 1F : -1F, u = Mth.cos(th);
            return switch (ring) {
                case 0 -> e;
                case 1 -> L.p(u * 1.04F, (sgn >= 0 ? L.top(u) : L.bot(u)) + sgn * (0.12F + 0.1F * LIDH) * L.shape(u) * 1.6F);
                default -> L.p(u * 1.14F, (sgn >= 0 ? L.top(u) : L.bot(u)) + sgn * 0.55F * (float) Math.sqrt(L.shape(u)));
            };
        }, (i, ring) -> ring == 0 ? col(0.5F * k, 0.1F, 0.95F, 0.45F) : ring == 1 ? col(0.22F * k, 0.05F, 0.7F, 0.4F) : col(0F, 0.02F, 0.3F, 0.2F));
        buffers.endBatch(CineRenderTypes.glow());
    }

    /** The shadow of the lids' folds, dark against the glow. */
    private static void rim(VertexConsumer vc, PoseStack pose, Vec3 cam, Lens L, float a) {
        grid(vc, pose, cam, 1, N, (i, ring) -> {
            float th = i * Mth.TWO_PI / N, sgn = Mth.sin(th) >= 0F ? 1F : -1F, u = Mth.cos(th);
            return ring == 0 ? L.edge(i, 1F) : L.p(u * 1.03F, (sgn >= 0 ? L.top(u) : L.bot(u)) + sgn * 0.09F * L.shape(u));
        }, (i, ring) -> ring == 0 ? col(0.97F * a, 0F, 0.02F, 0.012F) : col(0F, 0F, 0.02F, 0.012F));
    }

    /** The white of the eye: pale mint at the iris, deepening through emerald to near-black teal at the lids, with fibres in it. */
    private static void sclera(VertexConsumer vc, PoseStack pose, Vec3 cam, Lens L, float a, float bright) {
        final int rings = 7;
        grid(vc, pose, cam, rings, N, (i, k) -> L.edge(i, (float) k / rings), (i, k) -> {
            float r = (float) k / rings, m = (float) Math.pow(r, 1.6F), c = 1F - m;
            float fib = 0.9F + 0.1F * Mth.sin(i * 1.7F + r * 9F);
            float teal = 0.5F + 0.5F * Mth.sin(i * 0.52F + r * 3F);                     // a slow wash of teal through the green
            return col(0.97F * a, (0.01F + 0.2F * c * c) * bright * fib, (0.1F + 0.6F * c * c) * bright * fib, (0.05F + 0.26F * c + 0.18F * c * teal) * bright * fib);
        });
    }

    /** Cyan veins running out from the iris to the lids. */
    private static void veins(MultiBufferSource.BufferSource buffers, PoseStack pose, Vec3 cam, Lens L, float a, float cu, float cv, float t, float lock) {
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        int count = 30;
        for (int n = 0; n < count; n++) {
            float th = (n + 0.37F * Mth.sin(n * 2.3F)) * Mth.TWO_PI / count;
            int bi = Math.floorMod(Math.round(th / Mth.TWO_PI * N), N);
            Vec3 e = L.edge(bi, 0.97F);
            float eu = (float) e.subtract(L.c).dot(L.right) / (float) L.r, ev = (float) e.subtract(L.c).dot(L.up) / (float) L.r;
            float su = cu + Mth.cos(th) * 0.26F, sv = cv + Mth.sin(th) * 0.26F;
            int segs = 9;
            float lu = su, lv = sv;
            for (int s = 1; s <= segs; s++) {
                float f = (float) s / segs, wob = 0.014F * Mth.sin(f * 11F + n * 1.9F + t * 0.02F) * (1F - f * 0.5F);
                float nu = Mth.lerp(f, su, eu) - Mth.sin(th) * wob, nv = Mth.lerp(f, sv, ev) + Mth.cos(th) * wob;
                float w0 = 0.0042F * (1F - (f - 1F / segs)), w1 = 0.0042F * (1F - f);
                float al0 = (0.38F + 0.2F * lock) * a * (1F - (f - 1F / segs) * 0.85F), al1 = (0.38F + 0.2F * lock) * a * (1F - f * 0.85F);
                int c0 = col(al0, 0.35F, 1F, 0.8F), c1 = col(al1, 0.35F, 1F, 0.8F);
                Draw.quad(g, pose, cam, L.inside(lu - w0, lv), L.inside(lu + w0, lv), L.inside(nu + w1, nv), L.inside(nu - w1, nv), c0, c0, c1, c1);
                lu = nu;
                lv = nv;
            }
        }
        buffers.endBatch(CineRenderTypes.glow());
    }

    /** The iris: ringed, fibred, lime and gold toward the pupil, emerald and teal toward the rim, ringed in black; clipped by the lids. */
    private static void iris(VertexConsumer vc, PoseStack pose, Vec3 cam, Lens L, float a, float cu, float cv, float t, float bright, float lock) {
        final int segs = 72, rings = 8;
        final float ri = 0.24F * (1F + 0.06F * lock);
        grid(vc, pose, cam, rings, segs, (i, k) -> {
            float ph = i * Mth.TWO_PI / segs, r = (float) k / rings;
            return L.inside(cu + Mth.cos(ph) * ri * r, cv + Mth.sin(ph) * ri * r);
        }, (i, k) -> {
            float ph = i * Mth.TWO_PI / segs, r = (float) k / rings;
            float fib = 0.62F + 0.38F * (0.5F + 0.5F * Mth.sin(ph * 23F + 2F * Mth.sin(ph * 5F + t * 0.01F) + r * 6F)) + 0.12F * Mth.sin(ph * 61F + r * 17F);
            float hue = 0.5F + 0.5F * Mth.sin(ph * 7F + t * 0.015F + r * 4F);                // the colour moving through the fibres: gold to cyan
            float rr, gg, b;
            if (r < 0.34F) {                                                              // by the pupil: pale gold-green, near white
                float f = r / 0.34F;
                rr = Mth.lerp(f, 0.92F, 0.62F);
                gg = 1F;
                b = Mth.lerp(f, 0.7F, 0.28F);
            } else if (r < 0.86F) {
                float f = (r - 0.34F) / 0.52F;
                rr = Mth.lerp(f, 0.62F, 0.04F) * (1F - 0.5F * hue * f);
                gg = Mth.lerp(f, 1F, 0.62F);
                b = Mth.lerp(f, 0.28F, 0.5F) + 0.4F * hue * f;
            } else {                                                                      // the dark ring of the limbus
                float f = (r - 0.86F) / 0.14F;
                rr = 0F;
                gg = Mth.lerp(f, 0.62F, 0.06F);
                b = Mth.lerp(f, 0.55F, 0.08F);
            }
            float s = fib * bright;
            return col(a, rr * s, gg * s, b * s);
        });
    }

    /** The pupil: a slit, black, wider while it searches and a hair thin once it has found the lens. */
    private static void pupil(VertexConsumer vc, PoseStack pose, Vec3 cam, Lens L, float a, float cu, float cv, float lock) {
        final int segs = 40;
        float pw = Mth.lerp(lock, 0.062F, 0.026F), ph = 0.24F * 0.92F;
        grid(vc, pose, cam, 2, segs, (i, k) -> {
            float p = i * Mth.TWO_PI / segs, s = k == 0 ? 0F : k == 1 ? 1F : 1.5F;
            return L.inside(cu + Mth.cos(p) * pw * s, cv + Mth.sin(p) * ph * s);
        }, (i, k) -> col(k == 2 ? 0F : a, 0F, 0.004F, 0.002F));
    }

    /** What is added on top: the pupil's hot edge, a bloom, soul-lights wheeling round the iris, and rays when it locks on. */
    private static void light(MultiBufferSource.BufferSource buffers, PoseStack pose, Vec3 cam, Lens L, float a, float cu, float cv, float t, float lock) {
        Vec3 ic = L.p(cu, cv);
        VertexConsumer bloom = buffers.getBuffer(CineRenderTypes.additive(GLOW));
        Draw.billboard(bloom, pose, cam, L.c, (float) (L.r * 1.6), 0, col(0.16F * a * (0.55F + 0.45F * lock), 0.1F, 1F, 0.5F));
        Draw.billboard(bloom, pose, cam, ic, (float) (L.r * 0.5), 0, col(0.26F * a * lock, 0.85F, 1F, 0.8F));
        buffers.endBatch(CineRenderTypes.additive(GLOW));

        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        // the slit's edge, hot against the dark it cuts out of the iris
        float pw = Mth.lerp(lock, 0.062F, 0.026F), ph = 0.24F * 0.92F;
        int hot = col(0.8F * a, 0.8F, 1F, 0.75F), none = col(0F, 0.3F, 1F, 0.5F);
        int segs = 40;
        grid(g, pose, cam, 1, segs, (i, k) -> {
            float p = i * Mth.TWO_PI / segs, s = k == 0 ? 1F : 1.35F;
            return L.inside(cu + Mth.cos(p) * pw * s, cv + Mth.sin(p) * ph * s);
        }, (i, k) -> k == 0 ? hot : none);
        // soul-lights wheeling round the iris
        for (int n = 0; n < 18; n++) {
            float rad = 0.24F * (1.15F + 0.5F * ((n * 7) % 5) / 4F), sp = (n % 2 == 0 ? 1F : -1F) * (0.004F + 0.002F * (n % 3)), ph2 = n * 0.9F + t * sp;
            float u = cu + Mth.cos(ph2) * rad, v = cv + Mth.sin(ph2) * rad, sz = 0.011F + 0.005F * (n % 3);
            if (v > L.top(u) || v < L.bot(u)) continue;
            float al = (0.5F + 0.4F * Mth.sin(t * 0.13F + n)) * a;
            int c = n % 3 == 0 ? col(al, 0.95F, 1F, 0.55F) : col(al, 0.45F, 1F, 0.85F);
            Draw.quad(g, pose, cam, L.p(u - sz, v - sz), L.p(u + sz, v - sz), L.p(u + sz, v + sz), L.p(u - sz, v + sz), c, c, c, c);
        }
        // when it finds the lens, rays open from the eye across the sky
        if (lock > 0.02F) {
            for (int i = 0; i < 11; i++) {
                double ang = Math.PI * 2 * i / 11 + t * 0.004;
                Vec3 d = L.right.scale(Math.cos(ang)).add(L.up.scale(Math.sin(ang) * 0.6)).normalize();
                Vec3 base = L.c.add(d.scale(L.r * 0.75)), side = L.right.scale(-d.dot(L.up)).add(L.up.scale(d.dot(L.right))).normalize().scale(L.r * 0.04);
                Vec3 tip = base.add(d.scale(L.r * (1.6 + 0.8 * Math.abs(Math.sin(i * 12.9898)))));
                int in = col(0.2F * a * lock, 0.7F, 1F, 0.75F), out = col(0F, 0.1F, 1F, 0.5F);
                Draw.quad(g, pose, cam, base.subtract(side), base.add(side), tip, tip, in, in, out, out);
            }
        }
        buffers.endBatch(CineRenderTypes.glow());
    }

    /** The eye as it first begins: a seam of green light before the lids part. */
    private static void seam(MultiBufferSource.BufferSource buffers, PoseStack pose, Vec3 cam, Lens L, float a, float t) {
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());
        float al = a * (0.35F + 0.2F * Mth.sin(t * 0.2F));
        int n = 48;
        for (int i = 0; i < n; i++) {
            float u0 = -1F + 2F * i / n, u1 = -1F + 2F * (i + 1) / n, k0 = L.shape(u0), k1 = L.shape(u1);
            int edge = col(0F, 0.1F, 1F, 0.5F), mid0 = col(al * k0, 0.5F, 1F, 0.7F), mid1 = col(al * k1, 0.5F, 1F, 0.7F);
            Draw.quad(g, pose, cam, L.p(u0, -0.012F * k0 - 0.001F), L.p(u1, -0.012F * k1 - 0.001F), L.p(u1, 0), L.p(u0, 0), edge, edge, mid1, mid0);
            Draw.quad(g, pose, cam, L.p(u0, 0), L.p(u1, 0), L.p(u1, 0.012F * k1 + 0.001F), L.p(u0, 0.012F * k0 + 0.001F), mid0, mid1, edge, edge);
        }
        buffers.endBatch(CineRenderTypes.glow());
    }
}
