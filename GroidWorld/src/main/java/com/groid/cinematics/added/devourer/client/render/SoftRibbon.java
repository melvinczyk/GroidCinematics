package com.groid.cinematics.added.devourer.client.render;

import com.mojang.blaze3d.vertex.BufferBuilder;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public final class SoftRibbon {
    public static final SideAxis VIEW_FACING = Vec3::cross;
    private static final double MITRE_LIMIT = 2.5;

    public static SideAxis inPlane(Vec3 planeNormal) {
        return (chord, point) -> chord.cross(planeNormal);
    }

    private SoftRibbon() {
    }

    public static void draw(BufferBuilder builder, Matrix4f pose, Vec3[] points, float[] halfWidth, int[] alpha, int count, int r, int g, int b, SideAxis axis, Vec3[] side) {
        SoftRibbon.draw(builder, pose, points, halfWidth, alpha, null, count, r, g, b, axis, side);
    }

    public static void draw(BufferBuilder builder, Matrix4f pose, Vec3[] points, float[] halfWidth, int[] alpha, int[] colour, int count, int r, int g, int b, SideAxis axis, Vec3[] side) {
        int i;
        if (count < 2) {
            return;
        }
        for (i = 0; i < count; ++i) {
            Vec3 normal;
            Vec3 point = points[i];
            Vec3 normalBefore = i > 0 ? SoftRibbon.unitSide(axis, point.subtract(points[i - 1]), point) : null;
            Vec3 normalAfter = i < count - 1 ? SoftRibbon.unitSide(axis, points[i + 1].subtract(point), point) : null;
            double stretch = 1.0;
            if (normalBefore == null) {
                normal = normalAfter;
            } else if (normalAfter == null) {
                normal = normalBefore;
            } else {
                Vec3 bisector = normalBefore.add(normalAfter);
                if (bisector.lengthSqr() < 1.0E-8) {
                    normal = normalAfter;
                } else {
                    normal = bisector.normalize();
                    double cos = normal.dot(normalAfter);
                    stretch = cos < 0.001 ? 2.5 : Math.min(1.0 / cos, 2.5);
                }
            }
            side[i] = normal == null ? Vec3.ZERO : normal.scale((double)halfWidth[i] * stretch);
        }
        for (i = 0; i < count - 1; ++i) {
            int a0 = alpha[i];
            int a1 = alpha[i + 1];
            if (a0 < 3 && a1 < 3) continue;
            Vec3 p0 = points[i];
            Vec3 p1 = points[i + 1];
            Vec3 s0 = side[i];
            Vec3 s1 = side[i + 1];
            int r0 = r;
            int g0 = g;
            int b0 = b;
            int r1 = r;
            int g1 = g;
            int b1 = b;
            if (colour != null) {
                r0 = colour[i] >> 16 & 0xFF;
                g0 = colour[i] >> 8 & 0xFF;
                b0 = colour[i] & 0xFF;
                r1 = colour[i + 1] >> 16 & 0xFF;
                g1 = colour[i + 1] >> 8 & 0xFF;
                b1 = colour[i + 1] & 0xFF;
            }
            SoftRibbon.vertexTex(builder, pose, p0.subtract(s0), 0.5f, 0.0f, r0, g0, b0, a0);
            SoftRibbon.vertexTex(builder, pose, p0.add(s0), 0.5f, 1.0f, r0, g0, b0, a0);
            SoftRibbon.vertexTex(builder, pose, p1.add(s1), 0.5f, 1.0f, r1, g1, b1, a1);
            SoftRibbon.vertexTex(builder, pose, p1.subtract(s1), 0.5f, 0.0f, r1, g1, b1, a1);
        }
    }

    private static Vec3 unitSide(SideAxis axis, Vec3 chord, Vec3 point) {
        if (chord.lengthSqr() < 1.0E-10) {
            return null;
        }
        Vec3 side = axis.at(chord, point);
        return side.lengthSqr() < 1.0E-10 ? null : side.normalize();
    }

    public static void vertexTex(BufferBuilder builder, Matrix4f pose, Vec3 pos, float u, float v, int r, int g, int b, int a) {
        builder.vertex(pose, (float)pos.x, (float)pos.y, (float)pos.z).uv(u, v).color(r, g, b, Mth.clamp((int)a, (int)0, (int)255)).endVertex();
    }

    @FunctionalInterface
    public static interface SideAxis {
        public Vec3 at(Vec3 var1, Vec3 var2);
    }
}

