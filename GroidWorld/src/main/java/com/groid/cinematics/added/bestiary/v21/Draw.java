/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  net.minecraft.client.model.Model
 *  net.minecraft.client.model.geom.ModelPart
 */
package com.groid.cinematics.added.bestiary.v21;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelPart;

public final class Draw {
    private Draw() {
    }

    public static void model(Model m, PoseStack pose, VertexConsumer buf, int light, int overlay) {
        m.renderToBuffer(pose, buf, light, overlay, 1.0f, 1.0f, 1.0f, 1.0f);
    }

    public static void model(Model m, PoseStack pose, VertexConsumer buf, int light, int overlay, int argb) {
        m.renderToBuffer(pose, buf, light, overlay, Draw.r(argb), Draw.g(argb), Draw.b(argb), Draw.a(argb));
    }

    public static void part(ModelPart p, PoseStack pose, VertexConsumer buf, int light, int overlay, int argb) {
        p.render(pose, buf, light, overlay, Draw.r(argb), Draw.g(argb), Draw.b(argb), Draw.a(argb));
    }

    public static float r(int argb) {
        return (float)(argb >> 16 & 0xFF) / 255.0f;
    }

    public static float g(int argb) {
        return (float)(argb >> 8 & 0xFF) / 255.0f;
    }

    public static float b(int argb) {
        return (float)(argb & 0xFF) / 255.0f;
    }

    public static float a(int argb) {
        return (float)(argb >>> 24) / 255.0f;
    }

    public static int argb(float r, float g, float b, float a) {
        return Math.round(a * 255.0f) << 24 | Math.round(r * 255.0f) << 16 | Math.round(g * 255.0f) << 8 | Math.round(b * 255.0f);
    }
}

