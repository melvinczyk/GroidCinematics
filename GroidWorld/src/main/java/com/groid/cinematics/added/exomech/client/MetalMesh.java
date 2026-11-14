/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.resources.ResourceLocation
 *  org.joml.Matrix3f
 *  org.joml.Matrix4f
 */
package com.groid.cinematics.added.exomech.client;

import com.groid.cinematics.added.exomech.GeneratedMod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

final class MetalMesh {
    static final ResourceLocation[] TEXTURES = new ResourceLocation[]{GeneratedMod.id("textures/block/mech_armor.png"), GeneratedMod.id("textures/block/dark_joint.png"), GeneratedMod.id("textures/block/copper_core.png"), GeneratedMod.id("textures/block/alloy_plate.png"), GeneratedMod.id("textures/block/green_reactor.png"), GeneratedMod.id("textures/block/prismatic_core.png"), GeneratedMod.id("textures/block/exo_obsidian.png"), GeneratedMod.id("textures/block/exo_silver.png"), GeneratedMod.id("textures/block/siege_armor.png"), GeneratedMod.id("textures/block/siege_trim.png"), GeneratedMod.id("textures/block/exo_energy.png"), GeneratedMod.id("textures/block/exo_energy.png"), GeneratedMod.id("textures/block/exo_energy.png"), GeneratedMod.id("textures/block/exo_energy.png"), GeneratedMod.id("textures/block/exo_energy.png"), GeneratedMod.id("textures/block/exo_energy.png"), GeneratedMod.id("textures/block/exo_energy.png"), GeneratedMod.id("textures/block/dark_joint.png"), GeneratedMod.id("textures/block/siege_trim.png")};
    private static final ResourceLocation ENERGY = GeneratedMod.id("textures/block/exo_energy.png");
    private static final float[][] TINT_CACHE = new float[19][];

    MetalMesh() {
    }

    static boolean emissive(int material) {
        return material == 2 || material == 4 || material == 5 || material >= 10 && material <= 16;
    }

    static VertexConsumer buffer(MultiBufferSource source, int material) {
        return source.getBuffer(material < 8 && MetalMesh.emissive(material) ? RenderType.eyes((ResourceLocation)ENERGY) : RenderType.entityCutoutNoCull((ResourceLocation)TEXTURES[material]));
    }

    static float[] tint(int material) {
        return TINT_CACHE[material];
    }

    private static float[] makeTint(int material) {
        float[] fArray;
        switch (material) {
            case 2: {
                float[] fArray2 = new float[3];
                fArray2[0] = 1.0f;
                fArray2[1] = 0.4f;
                fArray = fArray2;
                fArray2[2] = 0.08f;
                break;
            }
            case 4: {
                float[] fArray3 = new float[3];
                fArray3[0] = 0.4f;
                fArray3[1] = 1.0f;
                fArray = fArray3;
                fArray3[2] = 0.15f;
                break;
            }
            case 5: {
                float[] fArray4 = new float[3];
                fArray4[0] = 0.2f;
                fArray4[1] = 0.9f;
                fArray = fArray4;
                fArray4[2] = 1.0f;
                break;
            }
            case 18: {
                float[] fArray5 = new float[3];
                fArray5[0] = 0.72f;
                fArray5[1] = 0.43f;
                fArray = fArray5;
                fArray5[2] = 0.23f;
                break;
            }
            case 10: {
                float[] fArray6 = new float[3];
                fArray6[0] = 1.0f;
                fArray6[1] = 0.56f;
                fArray = fArray6;
                fArray6[2] = 0.1f;
                break;
            }
            case 11: {
                float[] fArray7 = new float[3];
                fArray7[0] = 0.55f;
                fArray7[1] = 1.0f;
                fArray = fArray7;
                fArray7[2] = 0.19f;
                break;
            }
            case 12: {
                float[] fArray8 = new float[3];
                fArray8[0] = 0.19f;
                fArray8[1] = 0.86f;
                fArray = fArray8;
                fArray8[2] = 1.0f;
                break;
            }
            case 13: {
                float[] fArray9 = new float[3];
                fArray9[0] = 0.72f;
                fArray9[1] = 0.31f;
                fArray = fArray9;
                fArray9[2] = 1.0f;
                break;
            }
            case 14: {
                float[] fArray10 = new float[3];
                fArray10[0] = 1.0f;
                fArray10[1] = 0.85f;
                fArray = fArray10;
                fArray10[2] = 0.25f;
                break;
            }
            case 15: {
                float[] fArray11 = new float[3];
                fArray11[0] = 0.75f;
                fArray11[1] = 0.12f;
                fArray = fArray11;
                fArray11[2] = 0.2f;
                break;
            }
            case 16: {
                float[] fArray12 = new float[3];
                fArray12[0] = 0.86f;
                fArray12[1] = 1.0f;
                fArray = fArray12;
                fArray12[2] = 1.0f;
                break;
            }
            default: {
                float[] fArray13 = new float[3];
                fArray13[0] = 1.0f;
                fArray13[1] = 1.0f;
                fArray = fArray13;
                fArray13[2] = 1.0f;
            }
        }
        return fArray;
    }

    static void box(PoseStack ps, VertexConsumer out, int light, float x, float y, float z, float w, float h, float d, float r, float g, float b) {
        MetalMesh.box(ps.last().pose(), ps.last().normal(), out, light, x, y, z, w, h, d, r, g, b);
    }

    static void box(Matrix4f matrix, Matrix3f normal, VertexConsumer out, int light, float x, float y, float z, float w, float h, float d, float r, float g, float b) {
        MetalMesh.box(matrix, normal, out, light, x, y, z, w, h, d, r, g, b, 1.0f);
    }

    static void box(Matrix4f matrix, Matrix3f normal, VertexConsumer out, int light, float x, float y, float z, float w, float h, float d, float r, float g, float b, float alpha) {
        float X = x + w;
        float Y = y + h;
        float Z = z + d;
        Surface p = new Surface(matrix, normal, alpha);
        MetalMesh.face(p, out, light, r, g, b, 0.0f, 0.0f, -1.0f, X, y, z, x, y, z, x, Y, z, X, Y, z);
        MetalMesh.face(p, out, light, r, g, b, 0.0f, 0.0f, 1.0f, x, y, Z, X, y, Z, X, Y, Z, x, Y, Z);
        MetalMesh.face(p, out, light, r, g, b, -1.0f, 0.0f, 0.0f, x, y, z, x, y, Z, x, Y, Z, x, Y, z);
        MetalMesh.face(p, out, light, r, g, b, 1.0f, 0.0f, 0.0f, X, y, Z, X, y, z, X, Y, z, X, Y, Z);
        MetalMesh.face(p, out, light, r, g, b, 0.0f, 1.0f, 0.0f, x, Y, Z, X, Y, Z, X, Y, z, x, Y, z);
        MetalMesh.face(p, out, light, r, g, b, 0.0f, -1.0f, 0.0f, x, y, z, X, y, z, X, y, Z, x, y, Z);
    }

    private static void face(Surface p, VertexConsumer out, int l, float r, float g, float b, float nx, float ny, float nz, float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float dx, float dy, float dz) {
        MetalMesh.vertex(p, out, l, r, g, b, nx, ny, nz, ax, ay, az, 0.0f, 1.0f);
        MetalMesh.vertex(p, out, l, r, g, b, nx, ny, nz, bx, by, bz, 1.0f, 1.0f);
        MetalMesh.vertex(p, out, l, r, g, b, nx, ny, nz, cx, cy, cz, 1.0f, 0.0f);
        MetalMesh.vertex(p, out, l, r, g, b, nx, ny, nz, dx, dy, dz, 0.0f, 0.0f);
    }

    private static void vertex(Surface p, VertexConsumer out, int l, float r, float g, float b, float nx, float ny, float nz, float x, float y, float z, float u, float v) {
        out.vertex(p.pose(), x, y, z).color(r, g, b, p.alpha()).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(l).normal(p.normal(), nx, ny, nz).endVertex();
    }

    static void frame(PoseStack ps, VertexConsumer v, int light, float radius, float width, float r, float g, float b) {
        MetalMesh.box(ps, v, light, -radius, -radius, -0.04f, radius * 2.0f, width, 0.08f, r, g, b);
        MetalMesh.box(ps, v, light, -radius, radius - width, -0.04f, radius * 2.0f, width, 0.08f, r, g, b);
        MetalMesh.box(ps, v, light, -radius, -radius, -0.04f, width, radius * 2.0f, 0.08f, r, g, b);
        MetalMesh.box(ps, v, light, radius - width, -radius, -0.04f, width, radius * 2.0f, 0.08f, r, g, b);
    }

    static {
        for (int i = 0; i < TINT_CACHE.length; ++i) {
            MetalMesh.TINT_CACHE[i] = MetalMesh.makeTint(i);
        }
    }

    private record Surface(Matrix4f pose, Matrix3f normal, float alpha) {
    }
}

