package com.groid.cinematics.compat.legendary.obliterator.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.cinema.client.CineSound;
import com.groid.cinematics.cinema.fx.CineRenderTypes;
import com.groid.cinematics.cinema.fx.Draw;
import com.groid.cinematics.cinema.fx.Ember;
import com.groid.cinematics.cinema.fx.Ghost;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import com.groid.cinematics.cinema.scene.VoiceBank;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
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

    private static final ResourceLocation GLOW = GroidCinematics.id("textures/fx/glow.png");

    private ObliteratorFx() {}

    static float smooth(double k) {
        k = Mth.clamp(k, 0, 1);
        return (float) (k * k * (3 - 2 * k));
    }

    static float ramp(float t, float a, float z) {
        return smooth((t - a) / (z - a));
    }

    /** The sound effects sit under the voice: the machine's lines are the one thing that must always be heard, so effects play at {@link #BED} of their written volume, and at {@link #UNDER} while it speaks. */
    private static final float BED = 0.62F, UNDER = 0.26F;
    private static long speaksUntil;

    /** His voice is stacked this many times: one sound tops out at full volume (Helvar's is 3; his was hard to hear at 1). */
    private static final int VOICE_COPIES = 3;

    /** A line of its speech: played at full voice volume, and the effects under it ducked for its length. */
    static void line(String boss, String line, Vec3 p, Component who, int color) {
        CineSound.line(boss, line, p, who, color, VOICE_COPIES);
        speaksUntil = System.currentTimeMillis() + (VoiceBank.ticks(boss, line, 60) + 4) * 50L;
    }

    private static float mix() {
        return System.currentTimeMillis() < speaksUntil ? UNDER : BED;
    }

    static void at(String id, Vec3 p, float volume, float pitch) {
        CineSound.at(id, p, volume * mix(), pitch);
    }

    static void flat(String id, float volume, float pitch) {
        CineSound.flat(id, volume * mix(), pitch);
    }

    private static int col(int rgb, float a) {
        return Draw.argb(a, (rgb >> 16 & 255) / 255F, (rgb >> 8 & 255) / 255F, (rgb & 255) / 255F);
    }

    /** -1: its gaze wanders and fixes on the camera by its own rhythm; 0..1: forced (1 = locked on whoever is looking). */
    static float lockOverride = -1F;

    private static float hash(int k) {
        int h = k * 374761393 + 668265263;
        h = (h ^ (h >>> 13)) * 1274126177;
        return ((h ^ (h >>> 16)) & 0xFFFF) / 32767.5F - 1F;
    }

    /** Where the eye looks while it searches: still for a beat, then a quick snap to somewhere else (-1..1, -1..1). */
    private static float[] saccade(float time) {
        int seg = 52, k = (int) Math.floor(time / seg);
        float u = smooth((time - k * seg) / 5F);
        return new float[]{Mth.lerp(u, hash(k * 2 - 2), hash(k * 2)), Mth.lerp(u, hash(k * 2 - 1), hash(k * 2 + 1))};
    }

    /** Where its gaze is, for the sky eye: how locked on the camera it is (0..1), and where it looks while it searches. */
    static float lock(float time) {
        return lockAt(time);
    }

    static float[] search(float time) {
        return saccade(time);
    }

    private static float lockAt(float time) {
        if (lockOverride >= 0F) return lockOverride;
        float c = time % 190F;
        return smooth((c - 80F) / 14F) * (1F - smooth((c - 160F) / 14F));
    }

    /**
     * Its eye, in light, hung in the sky at {@code c} and turned to look at {@code toward}: a heavy almond lid {@code r} wide that
     * {@code open} (0..1) draws apart, ringed by tongues of flame, an iris of fibres burning from green to white at its heart, and a
     * slit of a pupil. It does not stare blankly: it searches, snapping from place to place, and then it finds the camera: the iris
     * slides across to look straight down the lens, the pupil narrows, the fire flares and the light behind it opens in rays.
     */
    static void eye(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, Vec3 c, Vec3 toward, double r, float open, float alpha, float time) {
        if (open <= 0.01F || alpha <= 0.01F) return;
        Vec3 dir = toward.subtract(c).normalize();
        Vec3 right = new Vec3(dir.z, 0, -dir.x);
        if (right.lengthSqr() < 1e-6) right = new Vec3(1, 0, 0);
        right = right.normalize();
        Vec3 up = dir.cross(right).normalize();
        float lock = lockAt(time);
        float flick = 0.9F + 0.1F * Mth.sin(time * 0.31F) * Mth.sin(time * 0.13F + 1F);
        float a = alpha * flick;
        double hMax = r * 0.34 * open * (1 - 0.12 * lock);
        // the camera, as the eye sees it: where in its own plane the lens is
        Vec3 toCam = cam.subtract(c).normalize();
        double cx = Mth.clamp(toCam.dot(right) * 1.6, -1, 1), cy = Mth.clamp(toCam.dot(up) * 1.6, -1, 1);
        float[] sc = saccade(time);
        double gx = Mth.lerp(lock, sc[0] * 0.55 + 0.25 * Mth.sin(time * 0.03F), cx) * r * 0.2;
        double gy = Mth.lerp(lock, sc[1] * 0.4, cy) * hMax * 0.34;
        float glare = 0.55F + 0.45F * lock;
        VertexConsumer g = buffers.getBuffer(CineRenderTypes.glow());

        // the fire round it: tongues standing off the lid, longer above and below, wicked at the corners
        int tongues = 44;
        for (int layer = 0; layer < 2; layer++) {
            for (int i = 0; i < tongues; i++) {
                double th = Math.PI * 2 * (i + layer * 0.5) / tongues;
                double ex = Math.cos(th) * r * 1.0, ey = Math.sin(th) * hMax * 1.05;
                float n = 0.5F + 0.5F * Mth.sin(time * (0.18F + 0.07F * ((i * 7) % 5)) + i * 1.7F + layer * 2F);
                double len = r * (layer == 0 ? 0.2 + 0.34 * n : 0.1 + 0.18 * n) * (1 + 0.6 * lock) * (0.4 + 0.6 * open);
                Vec3 outward = right.scale(Math.cos(th)).add(up.scale(Math.sin(th) * 2.2)).normalize();
                Vec3 base = c.add(right.scale(ex)).add(up.scale(ey));
                Vec3 side = right.scale(-Math.sin(th)).add(up.scale(Math.cos(th))).normalize();
                double curl = Math.sin(time * 0.2F + i * 0.9) * 0.22 * len;
                Vec3 tip = base.add(outward.scale(len)).add(side.scale(curl));
                double w = r * (layer == 0 ? 0.05 : 0.035);
                int in = col(layer == 0 ? GREEN : PALE, (layer == 0 ? 0.5F : 0.55F) * a * glare), out = col(GREEN, 0F);
                Draw.quad(g, pose, cam, base.add(side.scale(-w)), base.add(side.scale(w)), tip, tip, in, in, out, out);
            }
        }
        // the heat round it: a wide soft bloom, and rays that open from the eye when it locks on
        buffers.endBatch(CineRenderTypes.glow());
        VertexConsumer bloom = buffers.getBuffer(CineRenderTypes.additive(GLOW));
        Draw.billboard(bloom, pose, cam, c, (float) (r * 1.55), 0, col(GREEN, 0.2F * a * glare));
        Draw.billboard(bloom, pose, cam, c.add(right.scale(gx)).add(up.scale(gy)), (float) (r * 0.5), 0, col(PALE, 0.28F * a * lock));
        buffers.endBatch(CineRenderTypes.additive(GLOW));
        g = buffers.getBuffer(CineRenderTypes.glow());
        if (lock > 0.02F) {
            for (int i = 0; i < 9; i++) {
                double ang = Math.PI * 2 * i / 9 + time * 0.004;
                Vec3 d = right.scale(Math.cos(ang)).add(up.scale(Math.sin(ang) * 0.6)).normalize();
                Vec3 base = c.add(d.scale(r * 0.7)), side = right.scale(-d.dot(up)).add(up.scale(d.dot(right))).normalize().scale(r * 0.035);
                Vec3 tip = base.add(d.scale(r * (2.4 + 1.2 * hash(i))));
                int in = col(PALE, 0.22F * a * lock), out = col(GREEN, 0F);
                Draw.quad(g, pose, cam, base.subtract(side), base.add(side), tip, tip, in, in, out, out);
            }
        }

        int cols = 36;
        int edge = col(GREEN, 0.0F), mid = col(GREEN, 0.5F * a), lid = col(PALE, 1.0F * a);
        double px = 0, pu = 0, pl = 0;
        for (int i = 0; i <= cols; i++) {
            double x = -1 + 2.0 * i / cols;
            double w = Math.pow(Math.max(0, 1 - x * x), 0.72);
            // a heavy upper lid pressed down at the inner corner, a cruel slant to the whole eye
            double slant = r * 0.07 * x;
            double yu = hMax * w * (1.05 - 0.3 * Math.max(0, -x)) + slant, yl = -hMax * 0.7 * w + slant;
            if (i > 0) {
                Vec3 a0 = c.add(right.scale(px * r)), a1 = c.add(right.scale(x * r));
                Vec3 s0 = a0.add(up.scale(r * 0.07 * px)), s1 = a1.add(up.scale(slant));
                // the body of the lid: light thickest along the middle, gone at the lids
                Draw.quad(g, pose, cam, a0.add(up.scale(pl)), a1.add(up.scale(yl)), s1, s0, edge, edge, mid, mid);
                Draw.quad(g, pose, cam, s0, s1, a1.add(up.scale(yu)), a0.add(up.scale(pu)), mid, mid, edge, edge);
                // the lid itself, a bright line along both edges, thicker on top
                double t = r * 0.03;
                Draw.quad(g, pose, cam, a0.add(up.scale(pu - t)), a1.add(up.scale(yu - t)), a1.add(up.scale(yu + t * 1.6)), a0.add(up.scale(pu + t * 1.6)), lid, lid, lid, lid);
                Draw.quad(g, pose, cam, a0.add(up.scale(pl - t * 0.6)), a1.add(up.scale(yl - t * 0.6)), a1.add(up.scale(yl + t * 0.6)), a0.add(up.scale(pl + t * 0.6)), lid, lid, lid, lid);
            }
            px = x;
            pu = yu;
            pl = yl;
        }
        // the iris: fibres of fire burning outward from the pupil, green at the rim and white at its heart, riding where it looks
        Vec3 ic = c.add(right.scale(gx)).add(up.scale(gy));
        double ri = Math.min(hMax * 0.9, r * 0.2);
        int seg = 32;
        for (int i = 0; i < seg; i++) {
            double a0 = Math.PI * 2 * i / seg, a1 = Math.PI * 2 * (i + 1) / seg;
            float fibre = 0.65F + 0.35F * Mth.sin(i * 2.3F + time * 0.05F);
            int inner = col(0xE8FF9A, 0.85F * a * fibre), ring = col(GREEN, 1.0F * a * fibre);
            Vec3 o0 = ic.add(right.scale(Math.cos(a0) * ri)).add(up.scale(Math.sin(a0) * ri));
            Vec3 o1 = ic.add(right.scale(Math.cos(a1) * ri)).add(up.scale(Math.sin(a1) * ri));
            Vec3 i0 = ic.add(right.scale(Math.cos(a0) * ri * 0.5)).add(up.scale(Math.sin(a0) * ri * 0.5));
            Vec3 i1 = ic.add(right.scale(Math.cos(a1) * ri * 0.5)).add(up.scale(Math.sin(a1) * ri * 0.5));
            Draw.quad(g, pose, cam, i0, i1, o1, o0, inner, inner, ring, ring);
        }
        // the pupil: a black-hot slit, tall as the lid, that narrows when it fixes on you
        double sw = ri * (0.17 - 0.09 * lock), sh = hMax * 0.95;
        // the slit is drawn as its edge, hot white against the dark it cuts out of the iris
        int edgeHot = col(PALE, a);
        Vec3[] diamond = {ic.add(up.scale(-sh)), ic.add(right.scale(sw)), ic.add(up.scale(sh)), ic.add(right.scale(-sw))};
        for (int i2 = 0; i2 < 4; i2++) {
            Vec3 p0 = diamond[i2], p1 = diamond[(i2 + 1) % 4];
            Vec3 along = p1.subtract(p0).normalize(), across = along.cross(dir).normalize().scale(r * 0.012);
            Draw.quad(g, pose, cam, p0.subtract(across), p0.add(across), p1.add(across), p1.subtract(across), edgeHot, edgeHot, edgeHot, edgeHot);
        }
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
