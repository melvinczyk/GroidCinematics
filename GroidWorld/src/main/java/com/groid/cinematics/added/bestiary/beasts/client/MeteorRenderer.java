/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.PoseStack$Pose
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  com.mojang.math.Axis
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.entity.EntityRenderer
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.phys.Vec3
 */
package com.groid.cinematics.added.bestiary.beasts.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.groid.cinematics.added.bestiary.beasts.Meteor;
import com.groid.cinematics.added.bestiary.v21.Vtx;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public class MeteorRenderer
extends EntityRenderer<Meteor> {
    private static final ResourceLocation CORE = MeteorRenderer.tex("fireball_core");
    private static final ResourceLocation[] FIRE = new ResourceLocation[]{MeteorRenderer.tex("fireball_fire_0"), MeteorRenderer.tex("fireball_fire_1"), MeteorRenderer.tex("fireball_fire_2"), MeteorRenderer.tex("fireball_fire_3")};

    private static ResourceLocation tex(String n) {
        return new ResourceLocation("bestiary", "textures/entity/beast/" + n + ".png");
    }

    public MeteorRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
    }

    public void render(Meteor e, float yaw, float pt, PoseStack pose, MultiBufferSource buf, int light) {
        float age = (float)e.tickCount + pt;
        Vec3 v = e.getDeltaMovement();
        if (v.lengthSqr() < 1.0E-4) {
            v = new Vec3(0.0, -1.0, 0.0);
        }
        v = v.normalize();
        pose.pushPose();
        pose.translate(0.0, 0.6, 0.0);
        pose.mulPose(Axis.YP.rotationDegrees((float)Math.toDegrees(Math.atan2(v.x, v.z))));
        pose.mulPose(Axis.XP.rotationDegrees((float)(-Math.toDegrees(Math.asin(Mth.clamp((double)v.y, (double)-1.0, (double)1.0))))));
        pose.mulPose(Axis.ZP.rotationDegrees(age * 9.0f));
        MeteorRenderer.box(buf.getBuffer(RenderType.entityCutoutNoCull((ResourceLocation)CORE)), pose, 0.5f, 0.5f, 0.5f, 1.0f);
        int f = e.tickCount / 2 % 4;
        for (int k = 0; k < 2; ++k) {
            pose.pushPose();
            float g = k == 0 ? 0.6f : 0.7f;
            pose.mulPose(Axis.ZP.rotationDegrees((float)(k * 45)));
            MeteorRenderer.shell(buf.getBuffer(RenderType.entityCutoutNoCull((ResourceLocation)FIRE[(f + k) % 4])), pose, g, g, g * (k == 0 ? 2.6f : 2.2f));
            pose.popPose();
        }
        pose.popPose();
        super.render(e, yaw, pt, pose, buf, light);
    }

    public static void box(VertexConsumer vc, PoseStack pose, float x, float y, float z, float uv) {
        pose.pushPose();
        pose.scale(x / 0.5f, y / 0.5f, z / 0.5f);
        MeteorRenderer.cube(vc, pose, 0.5f, 0.0f, 0.0f, uv, uv, 0xF000F0, -1);
        pose.popPose();
    }

    public static void shell(VertexConsumer vc, PoseStack pose, float hx, float hy, float len) {
        PoseStack.Pose p = pose.last();
        float zf = hx;
        float zb = hx - len;
        MeteorRenderer.q(vc, p, -hx, hy, zf, hx, hy, zf, hx, hy, zb, -hx, hy, zb, 0.0f, 0.5f, 0.0f, 1.0f, 0.0f);
        MeteorRenderer.q(vc, p, hx, -hy, zf, -hx, -hy, zf, -hx, -hy, zb, hx, -hy, zb, 0.0f, 0.5f, 0.0f, -1.0f, 0.0f);
        MeteorRenderer.q(vc, p, hx, hy, zf, hx, -hy, zf, hx, -hy, zb, hx, hy, zb, 0.0f, 0.5f, 1.0f, 0.0f, 0.0f);
        MeteorRenderer.q(vc, p, -hx, -hy, zf, -hx, hy, zf, -hx, hy, zb, -hx, -hy, zb, 0.0f, 0.5f, -1.0f, 0.0f, 0.0f);
        MeteorRenderer.disc(vc, p, hx, hy, zf, 0.5f, 0.75f, 1.0f);
        MeteorRenderer.disc(vc, p, hx, hy, zb, 0.75f, 1.0f, -1.0f);
    }

    private static void q(VertexConsumer vc, PoseStack.Pose p, float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float dx, float dy, float dz, float u0, float u1, float nx, float ny, float nz) {
        MeteorRenderer.sv(vc, p, ax, ay, az, u0, 0.0f, nx, ny, nz);
        MeteorRenderer.sv(vc, p, bx, by, bz, u0, 1.0f, nx, ny, nz);
        MeteorRenderer.sv(vc, p, cx, cy, cz, u1, 1.0f, nx, ny, nz);
        MeteorRenderer.sv(vc, p, dx, dy, dz, u1, 0.0f, nx, ny, nz);
    }

    private static void disc(VertexConsumer vc, PoseStack.Pose p, float hx, float hy, float z, float u0, float u1, float nz) {
        MeteorRenderer.sv(vc, p, -hx, -hy, z, u0, 1.0f, 0.0f, 0.0f, nz);
        MeteorRenderer.sv(vc, p, hx, -hy, z, u1, 1.0f, 0.0f, 0.0f, nz);
        MeteorRenderer.sv(vc, p, hx, hy, z, u1, 0.0f, 0.0f, 0.0f, nz);
        MeteorRenderer.sv(vc, p, -hx, hy, z, u0, 0.0f, 0.0f, 0.0f, nz);
    }

    private static void sv(VertexConsumer vc, PoseStack.Pose p, float x, float y, float z, float u, float v, float nx, float ny, float nz) {
        Vtx.of(vc).addVertex(p, x, y, z).setColor(-1).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xF000F0).setNormal(p, nx, ny, nz).end();
    }

    public static void cube(VertexConsumer vc, PoseStack pose, float h, float u0, float v0, float u1, float v1, int light, int argb) {
        PoseStack.Pose last = pose.last();
        float[][] faces = new float[][]{{-h, -h, h, h, -h, h, h, h, h, -h, h, h, 0.0f, 0.0f, 1.0f}, {h, -h, -h, -h, -h, -h, -h, h, -h, h, h, -h, 0.0f, 0.0f, -1.0f}, {h, -h, h, h, -h, -h, h, h, -h, h, h, h, 1.0f, 0.0f, 0.0f}, {-h, -h, -h, -h, -h, h, -h, h, h, -h, h, -h, -1.0f, 0.0f, 0.0f}, {-h, h, h, h, h, h, h, h, -h, -h, h, -h, 0.0f, 1.0f, 0.0f}, {-h, -h, -h, h, -h, -h, h, -h, h, -h, -h, h, 0.0f, -1.0f, 0.0f}};
        float[][] uvs = new float[][]{{u0, v1}, {u1, v1}, {u1, v0}, {u0, v0}};
        for (float[] f : faces) {
            for (int k = 0; k < 4; ++k) {
                Vtx.of(vc).addVertex(last, f[k * 3], f[k * 3 + 1], f[k * 3 + 2]).setColor(argb).setUv(uvs[k][0], uvs[k][1]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(last, f[12], f[13], f[14]).end();
            }
        }
    }

    public static void cube(VertexConsumer vc, PoseStack pose, float h, float uv, int light, int argb) {
        PoseStack.Pose last = pose.last();
        float[][] faces = new float[][]{{-h, -h, h, h, -h, h, h, h, h, -h, h, h, 0.0f, 0.0f, 1.0f}, {h, -h, -h, -h, -h, -h, -h, h, -h, h, h, -h, 0.0f, 0.0f, -1.0f}, {h, -h, h, h, -h, -h, h, h, -h, h, h, h, 1.0f, 0.0f, 0.0f}, {-h, -h, -h, -h, -h, h, -h, h, h, -h, h, -h, -1.0f, 0.0f, 0.0f}, {-h, h, h, h, h, h, h, h, -h, -h, h, -h, 0.0f, 1.0f, 0.0f}, {-h, -h, -h, h, -h, -h, h, -h, h, -h, -h, h, 0.0f, -1.0f, 0.0f}};
        float[][] uvs = new float[][]{{0.0f, uv}, {uv, uv}, {uv, 0.0f}, {0.0f, 0.0f}};
        for (float[] f : faces) {
            for (int k = 0; k < 4; ++k) {
                Vtx.of(vc).addVertex(last, f[k * 3], f[k * 3 + 1], f[k * 3 + 2]).setColor(argb).setUv(uvs[k][0], uvs[k][1]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(last, f[12], f[13], f[14]).end();
            }
        }
    }

    public ResourceLocation getTextureLocation(Meteor e) {
        return CORE;
    }
}

