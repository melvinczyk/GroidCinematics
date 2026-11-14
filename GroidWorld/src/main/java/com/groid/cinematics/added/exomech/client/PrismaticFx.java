/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  com.mojang.math.Axis
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.world.phys.Vec3
 */
package com.groid.cinematics.added.exomech.client;

import com.groid.cinematics.added.exomech.CombatRuntimeRules;
import com.groid.cinematics.added.exomech.StormCombatRules;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;

final class PrismaticFx {
    static int detail = 2;
    private static final float[] WHITE = new float[]{1.0f, 1.0f, 1.0f};
    static final float[][] COLORS = new float[][]{{1.0f, 0.36f, 0.07f}, {0.36f, 1.0f, 0.12f}, {0.65f, 0.35f, 1.0f}, {0.55f, 1.0f, 0.2f}, {0.15f, 0.92f, 1.0f}, {1.0f, 0.035f, 0.09f}};

    PrismaticFx() {
    }

    static float[] color(int tint) {
        return COLORS[Math.floorMod(tint, COLORS.length)];
    }

    static VertexConsumer buffer(MultiBufferSource b) {
        return b.getBuffer(RenderType.lightning());
    }

    private static void v(PoseStack p, VertexConsumer b, float x, float y, float z, float[] c, float alpha) {
        b.vertex(p.last().pose(), x, y, z).color(c[0], c[1], c[2], alpha).endVertex();
    }

    private static void quad(PoseStack p, VertexConsumer b, float[] c, float a, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, float x4, float y4, float z4) {
        PrismaticFx.v(p, b, x1, y1, z1, c, a);
        PrismaticFx.v(p, b, x2, y2, z2, c, a);
        PrismaticFx.v(p, b, x3, y3, z3, c, a);
        PrismaticFx.v(p, b, x4, y4, z4, c, a);
    }

    static void tube(PoseStack p, VertexConsumer b, float radius, float endRadius, float length, float[] c, float alpha) {
        int count = detail == 2 ? 8 : 6;
        for (int i = 0; i < count; ++i) {
            double a = (double)i * Math.PI * 2.0 / (double)count;
            double d = (double)(i + 1) * Math.PI * 2.0 / (double)count;
            float x = (float)Math.cos(a);
            float y = (float)Math.sin(a);
            float X = (float)Math.cos(d);
            float Y = (float)Math.sin(d);
            PrismaticFx.quad(p, b, c, alpha, x * radius, y * radius, 0.0f, X * radius, Y * radius, 0.0f, X * endRadius, Y * endRadius, -length, x * endRadius, y * endRadius, -length);
            PrismaticFx.quad(p, b, c, alpha, 0.0f, 0.0f, 0.0f, X * radius, Y * radius, 0.0f, x * radius, y * radius, 0.0f, 0.0f, 0.0f, 0.0f);
        }
    }

    static void beam(PoseStack p, MultiBufferSource source, float radius, float length, int tint, float alpha) {
        VertexConsumer out = PrismaticFx.buffer(source);
        float[] c = PrismaticFx.color(tint);
        if (detail > 0) {
            PrismaticFx.tube(p, out, radius * 1.7f, radius * 1.7f, length, c, 0.09f * alpha);
        }
        PrismaticFx.tube(p, out, radius, radius, length, c, 0.62f * alpha);
        PrismaticFx.tube(p, out, radius * 0.36f, radius * 0.36f, length, WHITE, 0.93f * alpha);
    }

    static void heavyBeam(PoseStack p, MultiBufferSource source, float radius, float length, float time, int tint, boolean gamma) {
        VertexConsumer out = PrismaticFx.buffer(source);
        PrismaticFx.turbulentShell(p, out, radius, length, time, 2.25f, PrismaticFx.color(tint), 0.1f);
        if (detail > 0) {
            PrismaticFx.turbulentShell(p, out, radius, length, time, 1.45f, PrismaticFx.color(tint), 0.24f);
        }
        PrismaticFx.turbulentShell(p, out, radius, length, time, 1.02f, PrismaticFx.color(tint), 0.82f);
        PrismaticFx.turbulentShell(p, out, radius, length, time, 0.52f, WHITE, 0.96f);
        PrismaticFx.beamFilaments(p, source, radius, length, time, tint, gamma);
        float onset = Math.max(0.0f, 1.0f - time / 12.0f);
        PrismaticFx.orb(p, source, Vec3.ZERO, radius * (1.4f + onset), radius * (1.4f + onset), radius * 0.75f, PrismaticFx.color(tint), 0.22f);
        int arcs = detail == 0 ? 1 : (gamma ? 5 : 3);
        for (int i = 0; i < arcs; ++i) {
            long seed = (long)i * 7919L + (long)(time / 5.0f) * 127L;
            double angle = PrismaticFx.noise(seed) * Math.PI;
            double z = (PrismaticFx.noise(seed + 1L) + 1.0) * 0.5 * (double)length;
            Vec3 a = new Vec3(Math.cos(angle) * (double)radius, Math.sin(angle) * (double)radius, -z);
            Vec3 b = new Vec3(Math.cos(angle + 0.4) * (double)radius * 1.6, Math.sin(angle + 0.4) * (double)radius * 1.6, -Math.min((double)length, z + 5.0 + (double)(radius * 4.0f)));
            PrismaticFx.forkedLightning(p, source, a, b, seed, tint, 0.7f, 0.035f, detail > 0 ? 1 : 0);
        }
        PrismaticFx.orb(p, source, new Vec3(0.0, 0.0, (double)(-length)), radius * 1.6f, radius * 1.6f, radius * 0.6f, PrismaticFx.color(tint), 0.15f);
    }

    private static void beamFilaments(PoseStack p, MultiBufferSource source, float radius, float length, float time, int tint, boolean heavy) {
        int count = detail == 0 ? 2 : (detail == 1 ? 6 : (heavy ? 13 : 8));
        for (int i = 0; i < count; ++i) {
            long seed = (long)i * 3571L;
            double a = PrismaticFx.noise(seed) * Math.PI;
            float speed = 1.4f + (float)(PrismaticFx.noise(seed + 1L) + 1.0) * 0.7f;
            double z = ((double)(time * speed) + (PrismaticFx.noise(seed + 2L) + 1.0) * (double)length * 0.5) % (double)length;
            double r = (double)radius * (1.02 + 0.5 * (PrismaticFx.noise(seed + 3L) + 1.0)) * (0.9 + 0.1 * Math.sin((double)time * 0.3 + (double)i));
            Vec3 tip = new Vec3(Math.cos(a) * r, Math.sin(a) * r, -z);
            Vec3 tail = new Vec3(Math.cos(a + 0.08) * r * 0.9, Math.sin(a + 0.08) * r * 0.9, -Math.max(0.0, z - 3.0 - (double)(radius * 2.0f)));
            PrismaticFx.coloredLine(p, source, tail, tip, radius * 0.15f, PrismaticFx.color(tint), 0.28f);
            PrismaticFx.coloredLine(p, source, tail, tip, radius * 0.025f, WHITE, 0.82f);
        }
    }

    static void annihilation(PoseStack p, MultiBufferSource source, float radius, float length, float time) {
        long seed;
        int i;
        VertexConsumer out = PrismaticFx.buffer(source);
        PrismaticFx.turbulentShell(p, out, radius, length, time, 2.35f, PrismaticFx.color(5), 0.065f, true);
        if (detail > 0) {
            PrismaticFx.turbulentShell(p, out, radius, length, time, 1.85f, PrismaticFx.color(5), 0.13f, true);
        }
        PrismaticFx.turbulentShell(p, out, radius, length, time, 1.48f, PrismaticFx.color(5), 0.42f, true);
        PrismaticFx.turbulentShell(p, out, radius, length, time, 1.22f, new float[]{1.0f, 0.32f, 0.48f}, 0.64f, true);
        PrismaticFx.turbulentShell(p, out, radius, length, time, 1.02f, new float[]{1.0f, 0.95f, 0.98f}, 1.0f, true);
        PrismaticFx.annihilationStreams(p, source, radius, length, time);
        int count = detail == 2 ? 9 : (detail == 1 ? 5 : 2);
        for (i = 0; i < count; ++i) {
            seed = 7919L * (long)i + (long)(time / 4.0f) * 131L;
            double angle = PrismaticFx.noise(seed) * Math.PI;
            double along = (PrismaticFx.noise(seed + 1L) + 1.0) * 0.5 * (double)length;
            double outer = (double)radius * (1.1 + 0.4 * (PrismaticFx.noise(seed + 2L) + 1.0)) * (double)StormCombatRules.annihilationEnvelope((float)along, radius);
            Vec3 a = new Vec3(Math.cos(angle) * outer, Math.sin(angle) * outer, -along);
            Vec3 b = new Vec3(Math.cos(angle + 0.2) * outer * 0.8, Math.sin(angle + 0.2) * outer * 0.8, -Math.min((double)length, along + 7.0 + (PrismaticFx.noise(seed + 3L) + 1.0) * 8.0));
            PrismaticFx.forkedLightning(p, source, a, b, seed, 5, 0.62f, 0.055f, detail > 0 ? 1 : 0);
        }
        p.pushPose();
        p.translate(0.0f, 0.0f, -length);
        for (i = 0; i < (detail == 0 ? 2 : 5); ++i) {
            seed = (long)(time / 3.0f) * 41L + (long)(i * 137);
            double a = PrismaticFx.noise(seed) * Math.PI;
            double r = (double)radius * (1.2 + PrismaticFx.noise(seed + 1L) * 0.4);
            PrismaticFx.forkedLightning(p, source, Vec3.ZERO, new Vec3(Math.cos(a) * r, Math.sin(a) * r, PrismaticFx.noise(seed + 2L) * (double)radius), seed, 5, 0.6f, 0.07f, 0);
        }
        p.popPose();
    }

    static void energyBlast(PoseStack p, MultiBufferSource source, float radius, float length, float time) {
        PrismaticFx.annihilation(p, source, radius, length, time);
    }

    private static void annihilationStreams(PoseStack p, MultiBufferSource source, float radius, float length, float time) {
        VertexConsumer out = PrismaticFx.buffer(source);
        int count = detail == 2 ? 12 : (detail == 1 ? 8 : 4);
        for (int i = 0; i < count; ++i) {
            float phase = (time * (0.008f + (float)i * 4.0E-4f) + (float)i * 0.618034f) % 1.0f;
            float head = phase * (length + radius * 9.0f);
            float tail = head - radius * (float)(5 + i % 4);
            double angle = (double)i * 2.39996 + (double)time * 0.007;
            for (int j = 0; j < 10; ++j) {
                float z = Math.max(0.0f, Math.min(length, tail + (head - tail) * (float)j / 10.0f));
                float next = Math.max(0.0f, Math.min(length, tail + (head - tail) * (float)(j + 1) / 10.0f));
                if (next <= z) continue;
                double wa = 0.035 * Math.sin(Math.PI * (double)j / 10.0);
                double wb = 0.035 * Math.sin(Math.PI * (double)(j + 1) / 10.0);
                Vec3 a = PrismaticFx.shellPoint(radius, z, time, angle - wa, 1.25f, true);
                Vec3 b = PrismaticFx.shellPoint(radius, z, time, angle + wa, 1.25f, true);
                Vec3 c = PrismaticFx.shellPoint(radius, next, time, angle + wb, 1.25f, true);
                Vec3 d = PrismaticFx.shellPoint(radius, next, time, angle - wb, 1.25f, true);
                PrismaticFx.quad(p, out, i % 3 == 0 ? PrismaticFx.color(5) : WHITE, 0.72f, (float)a.x, (float)a.y, (float)a.z, (float)b.x, (float)b.y, (float)b.z, (float)c.x, (float)c.y, (float)c.z, (float)d.x, (float)d.y, (float)d.z);
            }
        }
    }

    private static double noise(long seed) {
        return StormCombatRules.noise(seed);
    }

    private static Vec3 shellPoint(float radius, float z, float time, double angle, float scale, boolean annihilation) {
        float envelope = annihilation ? StormCombatRules.annihilationEnvelope(z, radius) : StormCombatRules.beamEnvelope(z, radius);
        double ripple = annihilation ? 1.0 + 0.022 * Math.sin((double)(z / Math.max(0.2f, radius)) * 1.6 - (double)time * 0.24 + angle * 3.0) + 0.012 * Math.sin((double)(z / Math.max(0.2f, radius) * 3.0f) - (double)time * 0.4 - angle * 5.0) : 1.0 + 0.055 * Math.sin((double)z * 1.3 - (double)time * 0.9 + angle * 3.0) + 0.035 * Math.sin((double)z * 2.7 + (double)time * 0.61 - angle * 5.0);
        double r = (double)(radius * scale * envelope) * ripple;
        return new Vec3(Math.cos(angle) * r, Math.sin(angle) * r, (double)(-z));
    }

    private static void turbulentShell(PoseStack p, VertexConsumer out, float radius, float length, float time, float scale, float[] c, float alpha) {
        PrismaticFx.turbulentShell(p, out, radius, length, time, scale, c, alpha, false);
    }

    private static void turbulentShell(PoseStack p, VertexConsumer out, float radius, float length, float time, float scale, float[] c, float alpha, boolean annihilation) {
        int slices = detail == 2 ? 36 : (detail == 1 ? 24 : 12);
        int sides = detail == 2 ? 12 : 8;
        for (int j = 0; j < slices; ++j) {
            float z = length * (float)Math.pow((double)j / (double)slices, 1.5);
            float next = length * (float)Math.pow((double)(j + 1) / (double)slices, 1.5);
            for (int i = 0; i < sides; ++i) {
                double a = (double)i * Math.PI * 2.0 / (double)sides;
                double b = (double)(i + 1) * Math.PI * 2.0 / (double)sides;
                Vec3 v1 = PrismaticFx.shellPoint(radius, z, time, a, scale, annihilation);
                Vec3 v2 = PrismaticFx.shellPoint(radius, z, time, b, scale, annihilation);
                Vec3 v3 = PrismaticFx.shellPoint(radius, next, time, b, scale, annihilation);
                Vec3 v4 = PrismaticFx.shellPoint(radius, next, time, a, scale, annihilation);
                PrismaticFx.quad(p, out, c, alpha, (float)v1.x, (float)v1.y, (float)v1.z, (float)v2.x, (float)v2.y, (float)v2.z, (float)v3.x, (float)v3.y, (float)v3.z, (float)v4.x, (float)v4.y, (float)v4.z);
            }
        }
    }

    static void forkedLightning(PoseStack p, MultiBufferSource source, Vec3 from, Vec3 to, long seed, int tint, float alpha, float width, int branches) {
        Vec3 delta = to.subtract(from);
        double length = delta.length();
        if (length < 0.01) {
            return;
        }
        Vec3 axis = delta.normalize();
        Vec3 side = axis.cross(new Vec3(0.0, 1.0, 0.0));
        side = side.lengthSqr() < 0.01 ? new Vec3(1.0, 0.0, 0.0) : side.normalize();
        Vec3 up = axis.cross(side).normalize();
        Vec3 last = from;
        int steps = detail == 0 ? 7 : 13;
        for (int i = 1; i <= steps; ++i) {
            double t = (double)i / (double)steps;
            double envelope = Math.sin(Math.PI * t);
            double jitter = Math.min(10.0, length * 0.12) * envelope;
            Vec3 next = from.add(delta.scale(t)).add(side.scale(PrismaticFx.noise(seed + (long)(i * 19)) * jitter)).add(up.scale(PrismaticFx.noise(seed + (long)(i * 19) + 1L) * jitter * 0.65));
            PrismaticFx.coloredLine(p, source, last, next, width * 3.0f, PrismaticFx.color(tint), alpha * 0.13f);
            PrismaticFx.coloredLine(p, source, last, next, width, PrismaticFx.color(tint), alpha * 0.8f);
            PrismaticFx.coloredLine(p, source, last, next, width * 0.32f, WHITE, alpha * 0.9f);
            if (branches > 0 && i > 2 && i < steps - 2 && i % (branches == 1 ? 5 : 3) == 0) {
                Vec3 end = next.add(axis.scale(length * 0.17)).add(side.scale(PrismaticFx.noise(seed + (long)(i * 53)) * length * 0.32)).add(up.scale(PrismaticFx.noise(seed + (long)(i * 53) + 1L) * length * 0.2));
                PrismaticFx.forkedLightning(p, source, next, end, seed + (long)(i * 107), tint, alpha * 0.55f, width * 0.55f, 0);
            }
            last = next;
        }
    }

    private static void orb(PoseStack p, MultiBufferSource source, Vec3 center, float rx, float ry, float rz, float[] color, float alpha) {
        if (alpha <= 0.001f || rx <= 0.0f || ry <= 0.0f || rz <= 0.0f) {
            return;
        }
        int sides = detail == 2 ? 12 : 8;
        int bands = detail == 2 ? 6 : 4;
        VertexConsumer out = PrismaticFx.buffer(source);
        for (int j = 0; j < bands; ++j) {
            for (int i = 0; i < sides; ++i) {
                double low = -1.5707963267948966 + (double)j * Math.PI / (double)bands;
                double high = -1.5707963267948966 + (double)(j + 1) * Math.PI / (double)bands;
                double a = (double)i * Math.PI * 2.0 / (double)sides;
                double b = (double)(i + 1) * Math.PI * 2.0 / (double)sides;
                Vec3 v1 = PrismaticFx.ellipsoid(center, rx, ry, rz, a, low);
                Vec3 v2 = PrismaticFx.ellipsoid(center, rx, ry, rz, b, low);
                Vec3 v3 = PrismaticFx.ellipsoid(center, rx, ry, rz, b, high);
                Vec3 v4 = PrismaticFx.ellipsoid(center, rx, ry, rz, a, high);
                PrismaticFx.quad(p, out, color, alpha, (float)v1.x, (float)v1.y, (float)v1.z, (float)v2.x, (float)v2.y, (float)v2.z, (float)v3.x, (float)v3.y, (float)v3.z, (float)v4.x, (float)v4.y, (float)v4.z);
            }
        }
    }

    private static Vec3 ellipsoid(Vec3 center, float rx, float ry, float rz, double azimuth, double elevation) {
        return center.add(Math.cos(azimuth) * Math.cos(elevation) * (double)rx, Math.sin(elevation) * (double)ry, Math.sin(azimuth) * Math.cos(elevation) * (double)rz);
    }

    static void nuclearBlast(PoseStack p, MultiBufferSource source, float size, float progress, float time) {
        int i;
        float fade = 1.0f - progress;
        float expansion = (float)Math.sqrt(progress);
        float core = Math.max(0.0f, 1.0f - progress * 3.7f);
        float radius = size * (0.15f + expansion * 1.05f);
        if (core > 0.0f) {
            PrismaticFx.orb(p, source, new Vec3(0.0, (double)size * 0.22, 0.0), radius, radius * 0.8f, radius, new float[]{1.0f, 0.97f, 0.72f}, core * 0.7f);
            PrismaticFx.orb(p, source, new Vec3(0.0, (double)size * 0.25, 0.0), radius * 1.4f, radius, radius * 1.4f, PrismaticFx.color(1), core * 0.13f);
        }
        float rise = size * (0.25f + progress * 1.65f);
        float cap = size * (0.35f + expansion * 0.9f);
        float[] plume = new float[]{0.2f, 0.34f, 0.12f};
        PrismaticFx.orb(p, source, new Vec3(0.0, (double)rise * 0.45, 0.0), size * 0.32f, rise * 0.65f, size * 0.32f, plume, fade * 0.2f);
        PrismaticFx.orb(p, source, new Vec3(0.0, (double)rise, 0.0), cap, cap * 0.42f, cap, PrismaticFx.color(1), fade * 0.11f);
        int lobes = detail == 0 ? 4 : (detail == 1 ? 6 : 9);
        for (i = 0; i < lobes; ++i) {
            double a = (double)i * Math.PI * 2.0 / (double)lobes + (double)progress * 0.9;
            double scatter = 0.65 + PrismaticFx.noise(i * 139) * 0.18;
            Vec3 center = new Vec3(Math.cos(a) * (double)cap * 0.65, (double)rise + PrismaticFx.noise(i * 139 + 1) * (double)cap * 0.14, Math.sin(a) * (double)cap * 0.65);
            PrismaticFx.orb(p, source, center, cap * (float)scatter, cap * 0.36f, cap * (float)scatter, plume, fade * 0.16f);
        }
        for (i = 0; i < 3; ++i) {
            float wave = (progress - (float)i * 0.09f) / (1.0f - (float)i * 0.09f);
            if (wave <= 0.0f) continue;
            p.pushPose();
            p.translate(0.0, 0.2 + (double)((float)i * size) * 0.12, 0.0);
            p.mulPose(Axis.XP.rotationDegrees(90.0f));
            PrismaticFx.ring(p, source, size * (0.15f + (float)Math.sqrt(wave) * 2.45f), size * 0.09f * (1.0f - wave) + 0.03f, 1, (1.0f - wave) * 0.7f, 0.0f);
            p.popPose();
        }
        int rays = detail == 0 ? 6 : (detail == 1 ? 12 : 20);
        for (int i2 = 0; i2 < rays; ++i2) {
            double a = PrismaticFx.noise(i2 * 173) * Math.PI;
            Vec3 direction = new Vec3(Math.cos(a), 0.12 + (PrismaticFx.noise(i2 * 173 + 1) + 1.0) * 0.65, Math.sin(a));
            Vec3 tip = direction.scale((double)size * (0.25 + (double)expansion * 2.35)).add(0.0, (double)(-progress * progress * size) * 0.5, 0.0);
            PrismaticFx.coloredLine(p, source, tip.subtract(direction.scale((double)size * 0.35 * (double)fade)), tip, size * 0.025f * fade, PrismaticFx.color(i2 % 3 == 0 ? 0 : 1), fade * 0.8f);
            if (i2 >= (detail == 0 ? 1 : 4) || !(progress < 0.55f)) continue;
            PrismaticFx.forkedLightning(p, source, Vec3.ZERO, tip, (long)i2 * 811L, 1, fade * 0.65f, 0.055f, 0);
        }
    }

    static void crescent(PoseStack p, MultiBufferSource source, float inner, float outer, double head, double sweep, int tint, float alpha) {
        int steps = detail == 0 ? 10 : (detail == 1 ? 18 : 28);
        VertexConsumer out = PrismaticFx.buffer(source);
        for (int i = 0; i < steps; ++i) {
            double a = head - sweep * (double)i / (double)steps;
            double b = head - sweep * (double)(i + 1) / (double)steps;
            float fade = 1.0f - (float)i / (float)steps;
            float lo = inner + (outer - inner) * (1.0f - fade) * 0.6f;
            PrismaticFx.quad(p, out, PrismaticFx.color(tint), alpha * fade * fade, (float)Math.cos(a) * lo, (float)Math.sin(a) * lo, 0.0f, (float)Math.cos(a) * outer, (float)Math.sin(a) * outer, 0.0f, (float)Math.cos(b) * outer, (float)Math.sin(b) * outer, 0.0f, (float)Math.cos(b) * lo, (float)Math.sin(b) * lo, 0.0f);
        }
    }

    static void bladeCrescent(PoseStack p, MultiBufferSource source, float radius, double head, double sweep, float alpha) {
        int steps = detail == 0 ? 18 : (detail == 1 ? 32 : 48);
        VertexConsumer out = PrismaticFx.buffer(source);
        for (int i = 0; i < steps; ++i) {
            double u = (double)i / (double)steps;
            double v = (double)(i + 1) / (double)steps;
            double a = head - sweep * u;
            double b = head - sweep * v;
            float fade = (float)Math.pow(1.0 - u, 0.7);
            float fadeB = (float)Math.pow(1.0 - v, 0.7);
            float inner = radius * (1.0f - 0.34f * fade);
            float nextInner = radius * (1.0f - 0.34f * fadeB);
            for (int layer = 0; layer < 3; ++layer) {
                float[] color;
                float outer = radius - (layer == 0 ? 0.0f : (layer == 1 ? 0.1f : 0.23f));
                float lo = inner + (layer == 0 ? 0.0f : (layer == 1 ? 0.18f : 0.36f));
                float nextLo = nextInner + (layer == 0 ? 0.0f : (layer == 1 ? 0.18f : 0.36f));
                lo = Math.min(lo, outer);
                nextLo = Math.min(nextLo, outer);
                if (layer == 0) {
                    color = PrismaticFx.color(5);
                } else if (layer == 1) {
                    float[] fArray = new float[3];
                    fArray[0] = 1.0f;
                    fArray[1] = 0.35f;
                    color = fArray;
                    fArray[2] = 0.42f;
                } else {
                    color = WHITE;
                }
                float opacity = alpha * fade * (layer == 0 ? 0.5f : (layer == 1 ? 0.8f : 0.96f));
                for (int face = -1; face <= 1; face += 2) {
                    float z = (float)face * 0.055f;
                    PrismaticFx.quad(p, out, color, opacity, (float)Math.cos(a) * lo, (float)Math.sin(a) * lo, z, (float)Math.cos(a) * outer, (float)Math.sin(a) * outer, z, (float)Math.cos(b) * outer, (float)Math.sin(b) * outer, z, (float)Math.cos(b) * nextLo, (float)Math.sin(b) * nextLo, z);
                }
            }
        }
    }

    static void energyCore(PoseStack p, MultiBufferSource source, float radius, int tint, float charge, float time) {
        PrismaticFx.orb(p, source, Vec3.ZERO, radius, radius, radius, PrismaticFx.color(tint), 0.12f + charge * 0.13f);
        PrismaticFx.orb(p, source, Vec3.ZERO, radius * 0.42f, radius * 0.42f, radius * 0.42f, WHITE, 0.65f);
        PrismaticFx.corona(p, source, radius * 1.3f, tint, 0.7f, time);
        int arcs = detail == 0 ? 2 : (detail == 1 ? 4 : 6);
        for (int i = 0; i < arcs; ++i) {
            long seed = (long)i * 977L + (long)(time / 5.0f) * 131L;
            double a = (double)i * 2.39996 + (double)time * 0.035;
            Vec3 tip = new Vec3(Math.cos(a) * (double)radius * 1.8, Math.sin((double)i * 2.7 + (double)time * 0.06) * (double)radius, Math.sin(a) * (double)radius * 1.8);
            PrismaticFx.forkedLightning(p, source, Vec3.ZERO, tip, seed, tint, 0.55f + charge * 0.3f, 0.035f + charge * 0.02f, 0);
        }
    }

    static void defeatNova(PoseStack p, MultiBufferSource source, float radius, int tint, float t, float time) {
        float fade = 1.0f - t;
        float burst = Math.max(0.0f, 1.0f - t * 4.0f);
        float wave = (float)Math.sqrt(t);
        if (burst > 0.0f) {
            PrismaticFx.orb(p, source, Vec3.ZERO, radius * (0.2f + wave), radius * (0.2f + wave), radius * (0.2f + wave), WHITE, burst * 0.7f);
            PrismaticFx.orb(p, source, Vec3.ZERO, radius * (0.3f + wave * 1.4f), radius * (0.3f + wave * 1.4f), radius * (0.3f + wave * 1.4f), PrismaticFx.color(tint), burst * 0.14f);
        }
        for (int i = 0; i < 3; ++i) {
            float delay = (float)i * 0.07f;
            float progress = Math.max(0.0f, (t - delay) / (1.0f - delay));
            if (progress <= 0.0f) continue;
            p.pushPose();
            p.mulPose(Axis.XP.rotationDegrees((float)(65 + i * 38)));
            p.mulPose(Axis.YP.rotationDegrees((float)(i * 57)));
            PrismaticFx.ring(p, source, radius * (0.1f + (float)Math.sqrt(progress) * 2.8f), radius * 0.045f * (1.0f - progress) + 0.025f, tint, (1.0f - progress) * 0.8f, 0.0f);
            p.popPose();
        }
        int rays = detail == 0 ? 8 : (detail == 1 ? 16 : 28);
        for (int i = 0; i < rays; ++i) {
            double a = (double)i * 2.39996;
            Vec3 d = new Vec3(Math.cos(a), PrismaticFx.noise(i * 337) * 0.75, Math.sin(a)).normalize();
            Vec3 tip = d.scale((double)radius * (0.2 + (double)wave * 2.5)).add(0.0, (double)(-t * t * radius) * 0.25, 0.0);
            PrismaticFx.coloredLine(p, source, tip.subtract(d.scale((double)radius * 0.65 * (double)fade)), tip, radius * 0.012f * fade, WHITE, fade * 0.85f);
            PrismaticFx.line(p, source, tip.subtract(d.scale((double)radius * 0.9 * (double)fade)), tip, radius * 0.045f * fade, tint, fade * 0.22f);
            if (i >= (detail == 0 ? 2 : 5) || !((double)t < 0.6)) continue;
            PrismaticFx.forkedLightning(p, source, Vec3.ZERO, tip, (long)i * 491L, tint, fade * 0.7f, 0.045f, 1);
        }
        PrismaticFx.shards(p, source, radius * (0.2f + wave * 2.1f), tint, fade, time, 24);
    }

    static void rupture(PoseStack p, MultiBufferSource source, float size, float t, float time) {
        float fade = 1.0f - t;
        if (t < 0.3f) {
            PrismaticFx.energyCore(p, source, size * (0.15f + t * 2.0f), 5, fade, time);
        }
        int clouds = detail == 0 ? 2 : 4;
        for (int i = 0; i < clouds; ++i) {
            double a = (double)i * 2.39996;
            Vec3 center = new Vec3(Math.cos(a) * (double)size * (double)t, (double)(size * t) * (0.3 + (double)i * 0.2), Math.sin(a) * (double)size * (double)t);
            PrismaticFx.orb(p, source, center, size * (0.3f + t * 0.7f), size * (0.25f + t), size * (0.3f + t * 0.7f), new float[]{0.13f, 0.08f, 0.09f}, fade * 0.3f);
        }
        PrismaticFx.shards(p, source, size * (0.2f + t * 2.0f), 5, fade, time, 10);
    }

    static void portal(PoseStack p, MultiBufferSource source, float radius, int tint, float fade, float time) {
        int i;
        PrismaticFx.ring(p, source, radius, 0.14f, tint, fade * 0.85f, time * 0.025f);
        PrismaticFx.ring(p, source, radius * 0.84f, 0.05f, tint, fade * 0.6f, -time * 0.035f);
        for (i = 0; i < 4; ++i) {
            PrismaticFx.crescent(p, source, radius * 0.89f, radius * 1.08f, (double)time * 0.07 + (double)i * Math.PI / 2.0, 1.1, tint, fade * 0.65f);
        }
        if (detail > 0) {
            for (i = 0; i < 4; ++i) {
                double a = (double)i * Math.PI / 2.0 + (double)time * 0.04;
                Vec3 from = new Vec3(Math.cos(a) * (double)radius, Math.sin(a) * (double)radius, 0.0);
                Vec3 to = new Vec3(Math.cos(a + 0.7) * (double)radius, Math.sin(a + 0.7) * (double)radius, 0.0);
                PrismaticFx.forkedLightning(p, source, from, to, (long)i * 131L + (long)(time / 5.0f), tint, fade * 0.85f, 0.035f, 0);
            }
        }
    }

    static void ring(PoseStack p, MultiBufferSource source, float radius, float width, int tint, float alpha, float rotation) {
        VertexConsumer b = PrismaticFx.buffer(source);
        float[] c = PrismaticFx.color(tint);
        int count = CombatRuntimeRules.ringSegments(detail, radius);
        for (int i = 0; i < count; ++i) {
            double a = (double)i * Math.PI * 2.0 / (double)count + (double)rotation;
            double d = (double)(i + 1) * Math.PI * 2.0 / (double)count + (double)rotation;
            float x = (float)Math.cos(a);
            float y = (float)Math.sin(a);
            float X = (float)Math.cos(d);
            float Y = (float)Math.sin(d);
            PrismaticFx.quad(p, b, c, alpha, x * radius, y * radius, 0.0f, X * radius, Y * radius, 0.0f, X * (radius + width), Y * (radius + width), 0.0f, x * (radius + width), y * (radius + width), 0.0f);
        }
    }

    static void line(PoseStack p, MultiBufferSource source, Vec3 from, Vec3 to, float radius, int tint, float alpha) {
        PrismaticFx.coloredLine(p, source, from, to, radius, PrismaticFx.color(tint), alpha);
    }

    static void coloredLine(PoseStack p, MultiBufferSource source, Vec3 from, Vec3 to, float radius, float[] c, float alpha) {
        Vec3 d = to.subtract(from);
        double length = d.length();
        if (length < 0.001) {
            return;
        }
        Vec3 axis = d.scale(1.0 / length);
        Vec3 side = axis.cross(new Vec3(0.0, 1.0, 0.0));
        side = side.lengthSqr() < 0.01 ? new Vec3(1.0, 0.0, 0.0) : side.normalize();
        Vec3 up = axis.cross(side).normalize();
        VertexConsumer out = PrismaticFx.buffer(source);
        PrismaticFx.ribbon(p, out, from, to, side.scale((double)radius), c, alpha);
        PrismaticFx.ribbon(p, out, from, to, up.scale((double)radius), c, alpha);
    }

    private static void ribbon(PoseStack p, VertexConsumer out, Vec3 a, Vec3 b, Vec3 side, float[] color, float alpha) {
        PrismaticFx.quad(p, out, color, alpha, (float)(a.x - side.x), (float)(a.y - side.y), (float)(a.z - side.z), (float)(a.x + side.x), (float)(a.y + side.y), (float)(a.z + side.z), (float)(b.x + side.x), (float)(b.y + side.y), (float)(b.z + side.z), (float)(b.x - side.x), (float)(b.y - side.y), (float)(b.z - side.z));
    }

    static void orient(PoseStack p, Vec3 delta) {
        p.mulPose(Axis.YP.rotation((float)Math.atan2(-delta.x, -delta.z)));
        p.mulPose(Axis.XP.rotation((float)Math.atan2(delta.y, delta.horizontalDistance())));
    }

    static void flare(PoseStack p, MultiBufferSource source, float radius, int tint, float alpha, float time) {
        PrismaticFx.ring(p, source, radius, 0.06f, tint, alpha * 0.65f, time * 0.02f);
        p.pushPose();
        p.mulPose(Axis.ZP.rotationDegrees(time * 2.0f));
        for (int i = 0; i < 4; ++i) {
            p.mulPose(Axis.ZP.rotationDegrees(90.0f));
            PrismaticFx.quad(p, PrismaticFx.buffer(source), PrismaticFx.color(tint), alpha, -radius * 0.09f, 0.0f, 0.0f, 0.0f, radius * 2.0f, 0.0f, radius * 0.09f, 0.0f, 0.0f, 0.0f, -radius * 0.2f, 0.0f);
        }
        p.popPose();
    }

    static void square(PoseStack p, MultiBufferSource source, float radius, float width, int tint, float alpha) {
        float[] c = PrismaticFx.color(tint);
        VertexConsumer out = PrismaticFx.buffer(source);
        float r = radius;
        float w = width;
        PrismaticFx.quad(p, out, c, alpha, -r, -r, 0.0f, r, -r, 0.0f, r, -r + w, 0.0f, -r, -r + w, 0.0f);
        PrismaticFx.quad(p, out, c, alpha, -r, r - w, 0.0f, r, r - w, 0.0f, r, r, 0.0f, -r, r, 0.0f);
        PrismaticFx.quad(p, out, c, alpha, -r, -r + w, 0.0f, -r + w, -r + w, 0.0f, -r + w, r - w, 0.0f, -r, r - w, 0.0f);
        PrismaticFx.quad(p, out, c, alpha, r - w, -r + w, 0.0f, r, -r + w, 0.0f, r, r - w, 0.0f, r - w, r - w, 0.0f);
    }

    static void sigil(PoseStack p, MultiBufferSource source, float radius, int tint, float alpha, float time) {
        PrismaticFx.square(p, source, radius, 0.07f, tint, alpha);
        p.pushPose();
        p.mulPose(Axis.ZP.rotationDegrees(45.0f));
        PrismaticFx.square(p, source, radius * 0.68f, 0.04f, tint, alpha * 0.55f);
        p.popPose();
        for (int i = 0; i < 4; ++i) {
            p.pushPose();
            p.mulPose(Axis.ZP.rotationDegrees((float)(i * 90)));
            for (int j = 0; j < 5; ++j) {
                float x = -radius * 0.7f + (float)j * radius * 0.35f;
                PrismaticFx.quad(p, PrismaticFx.buffer(source), PrismaticFx.color(tint), alpha * 0.65f, x, radius + 0.12f, 0.0f, x + 0.09f, radius + 0.12f, 0.0f, x + 0.09f, radius + 0.32f, 0.0f, x, radius + 0.32f, 0.0f);
            }
            p.popPose();
        }
    }

    static void helix(PoseStack p, MultiBufferSource source, float radius, float length, int tint, float time) {
        int steps = CombatRuntimeRules.helixSteps(detail);
        if (steps == 0) {
            return;
        }
        for (int strand = 0; strand < 2; ++strand) {
            Vec3 prev = null;
            for (int i = 0; i <= steps; ++i) {
                float z = length * (float)i / (float)steps;
                double a = (double)z * 0.9 - (double)time * 0.16 + (double)strand * Math.PI;
                Vec3 next = new Vec3(Math.cos(a) * (double)radius, Math.sin(a) * (double)radius, (double)(-z));
                if (prev != null) {
                    PrismaticFx.line(p, source, prev, next, 0.025f, tint, 0.55f);
                }
                prev = next;
            }
        }
    }

    static void shards(PoseStack p, MultiBufferSource source, float radius, int tint, float alpha, float time, int count) {
        count = Math.min(count, detail == 0 ? 0 : (detail == 1 ? 8 : 16));
        for (int i = 0; i < count; ++i) {
            double a = (double)i * 2.39996 + (double)time * 0.025;
            float y = (float)Math.sin((double)i * 3.71) * radius * 0.6f;
            p.pushPose();
            p.translate(Math.cos(a) * (double)radius, (double)y, Math.sin(a) * (double)radius);
            p.mulPose(Axis.YP.rotationDegrees(time * 4.0f + (float)(i * 31)));
            p.mulPose(Axis.ZP.rotationDegrees(45.0f));
            float s = 0.06f + (float)(i % 3) * 0.025f;
            VertexConsumer out = PrismaticFx.buffer(source);
            PrismaticFx.tube(p, out, s, s, 0.13f, PrismaticFx.color((tint + i / 4) % 5), alpha);
            p.popPose();
        }
    }

    static void corona(PoseStack p, MultiBufferSource source, float radius, int tint, float alpha, float time) {
        int i;
        for (i = 0; i < (detail == 0 ? 1 : (detail == 1 ? 2 : 3)); ++i) {
            p.pushPose();
            p.mulPose(Axis.YP.rotationDegrees((float)(i * 60) + time * 0.8f));
            p.mulPose(Axis.XP.rotationDegrees((float)(30 + i * 45)));
            PrismaticFx.ring(p, source, radius * (1.0f + (float)i * 0.12f), 0.045f, tint, alpha * 0.65f, time * 0.04f);
            p.popPose();
        }
        p.pushPose();
        p.mulPose(Axis.ZP.rotationDegrees(-time * 1.7f));
        for (i = 0; i < 8; ++i) {
            double a = (double)i * Math.PI / 4.0;
            Vec3 start = new Vec3(Math.cos(a) * (double)radius, Math.sin(a) * (double)radius, 0.0);
            Vec3 end = start.scale(1.25);
            PrismaticFx.line(p, source, start, end, 0.035f, tint, alpha);
        }
        p.popPose();
    }

    static void arc(PoseStack p, MultiBufferSource source, Vec3 from, Vec3 to, int tint, float alpha, float time) {
        Vec3 delta = to.subtract(from);
        int steps = Math.min(24, Math.max(3, (int)(delta.length() * 2.0)));
        Vec3 side = delta.normalize().cross(new Vec3(0.0, 1.0, 0.0));
        if (side.lengthSqr() < 0.01) {
            side = new Vec3(1.0, 0.0, 0.0);
        }
        Vec3 last = from;
        for (int i = 1; i <= steps; ++i) {
            double jitter = i == steps ? 0.0 : Math.sin((double)i * 6.7 + (double)((int)(time / 3.0f)) * 2.8) * 0.32;
            Vec3 next = from.add(delta.scale((double)i / (double)steps)).add(side.scale(jitter));
            PrismaticFx.line(p, source, last, next, 0.035f, tint, alpha);
            last = next;
        }
    }

    static void arrival(PoseStack p, MultiBufferSource source, float progress, float radius, int tint, float time) {
        int i;
        float fade = 1.0f - progress;
        for (i = 0; i < 3; ++i) {
            p.pushPose();
            p.translate(0.0f, (1.0f - progress) * (float)(5 + i * 2), 0.0f);
            p.mulPose(Axis.XP.rotationDegrees(90.0f));
            PrismaticFx.ring(p, source, radius * (0.45f + progress * 0.6f) + (float)i * 0.6f, 0.12f, tint, fade * 0.6f, time * 0.02f);
            PrismaticFx.sigil(p, source, radius * (0.5f + progress * 0.5f), tint, fade * 0.4f, time);
            p.popPose();
        }
        for (i = 0; i < 8; ++i) {
            double a = (double)i * Math.PI / 4.0;
            Vec3 base = new Vec3(Math.cos(a) * (double)radius, 0.1, Math.sin(a) * (double)radius);
            PrismaticFx.line(p, source, base, base.add(0.0, (double)(12.0f * fade), 0.0), 0.035f, tint, fade * 0.65f);
        }
        PrismaticFx.shards(p, source, radius * 0.9f, tint, fade, time, 24);
    }

    static void dashWake(PoseStack p, MultiBufferSource source, Vec3[] history, Vec3 base, Vec3 direction, int tint, float time, float size) {
        int stride;
        if (history[0] == null) {
            return;
        }
        Vec3 head = history[0].subtract(base);
        Vec3 right = direction.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
        if (right.lengthSqr() < 0.1) {
            right = new Vec3(1.0, 0.0, 0.0);
        }
        Vec3 up = right.cross(direction).normalize();
        p.pushPose();
        p.translate(head.x, head.y, head.z);
        PrismaticFx.orient(p, direction.scale(-1.0));
        VertexConsumer out = PrismaticFx.buffer(source);
        float length = (13.0f + 1.5f * (float)Math.sin((double)time * 0.4)) * size;
        PrismaticFx.tube(p, out, 1.8f * size, 0.02f, length, PrismaticFx.color(tint), 0.16f);
        PrismaticFx.tube(p, out, 1.05f * size, 0.0f, length * 0.85f, new float[]{0.22f, 0.48f, 1.0f}, 0.5f);
        PrismaticFx.tube(p, out, 0.65f * size, 0.0f, length * 0.65f, WHITE, 0.94f);
        for (int i = 0; i < (detail == 0 ? 1 : 3); ++i) {
            float u = (time * 0.12f + (float)i * 0.33f) % 1.0f;
            p.pushPose();
            p.translate(0.0f, 0.0f, -u * length);
            PrismaticFx.ring(p, source, (0.5f + u * 1.8f) * size, 0.055f, tint, (1.0f - u) * 0.45f, 0.0f);
            p.popPose();
        }
        p.popPose();
        for (int i = stride = detail == 0 ? 3 : (detail == 1 ? 2 : 1); i < Math.min(18, history.length); i += stride) {
            if (history[i] == null || history[i - stride] == null || history[i].distanceToSqr(history[i - stride]) > 144.0) continue;
            float fade = 1.0f - (float)i / 18.0f;
            Vec3 a = history[i - stride].subtract(base);
            Vec3 b = history[i].subtract(base);
            PrismaticFx.coloredLine(p, source, a, b, 0.42f * size * fade, WHITE, fade * 0.8f);
            for (int s = -1; s <= 1; s += 2) {
                Vec3 offset = right.scale((double)((float)s * size) * (1.7 + (double)i * 0.08)).add(up.scale(Math.sin((double)time * 0.12 - (double)i * 0.2) * 0.3));
                PrismaticFx.coloredLine(p, source, a.add(offset), b.add(offset), 0.13f * fade, PrismaticFx.color(tint), fade * 0.65f);
                if (detail <= 0) continue;
                PrismaticFx.coloredLine(p, source, a.add(offset.scale(1.8)), b.add(offset.scale(1.8)), 0.035f * fade, WHITE, fade * 0.25f);
            }
        }
    }

    static void trail(PoseStack ps, MultiBufferSource source, Vec3[] history, Vec3 base, int tint, float size) {
        int stride;
        for (int i = stride = detail == 0 ? 3 : (detail == 1 ? 2 : 1); i < history.length; i += stride) {
            if (history[i] == null || history[i - stride] == null || !(history[i].distanceToSqr(history[i - stride]) < 144.0)) continue;
            float fade = 1.0f - (float)i / (float)history.length;
            Vec3 a = history[i - stride].subtract(base);
            Vec3 b = history[i].subtract(base);
            PrismaticFx.line(ps, source, a, b, size * fade, tint, 0.65f * fade);
            if (i % 3 != 0) continue;
            ps.pushPose();
            ps.translate(b.x, b.y, b.z);
            ps.mulPose(Axis.YP.rotationDegrees((float)(i * 23)));
            PrismaticFx.square(ps, source, size * fade * 2.0f, 0.025f, tint, fade * 0.4f);
            ps.popPose();
        }
    }
}

