/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  com.mojang.math.Axis
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.culling.Frustum
 *  net.minecraft.client.renderer.entity.EntityRenderer
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 */
package com.groid.cinematics.added.exomech.client;

import com.groid.cinematics.added.exomech.FarViewNetwork;
import com.groid.cinematics.added.exomech.GeometryEffectEntity;
import com.groid.cinematics.added.exomech.client.FarViewClient;
import com.groid.cinematics.added.exomech.client.MetalMesh;
import com.groid.cinematics.added.exomech.client.PrismaticFx;
import com.groid.cinematics.added.exomech.client.RenderBudget;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class GeometryEffectRenderer
extends EntityRenderer<GeometryEffectEntity> {
    public GeometryEffectRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.shadowRadius = 0.0f;
    }

    public ResourceLocation getTextureLocation(GeometryEffectEntity e) {
        return MetalMesh.TEXTURES[2];
    }

    public boolean shouldRender(GeometryEffectEntity e, Frustum frustum, double x, double y, double z) {
        if (!FarViewClient.rendering()) {
            return false;
        }
        AABB bounds = FarViewNetwork.bounds(e);
        return FarViewNetwork.inRange(bounds, x, y, z) && frustum.isVisible(bounds);
    }

    public void render(GeometryEffectEntity e, float yaw, float partial, PoseStack ps, MultiBufferSource source, int light) {
        if (!FarViewClient.rendering()) {
            return;
        }
        RenderBudget.begin(e);
        float age = (float)e.age() + partial;
        float t = Math.min(1.0f, age / (float)e.life());
        float size = e.size();
        float fade = 1.0f - t;
        int tint = e.tint();
        ps.pushPose();
        ps.mulPose(Axis.YP.rotationDegrees(180.0f - e.getYRot()));
        if (e.kind() == 8) {
            float envelope = Math.min(1.0f, age / 6.0f) * Math.min(1.0f, ((float)e.life() - age) / 10.0f);
            PrismaticFx.portal(ps, source, size, tint, envelope, age);
        } else if (e.kind() == 10) {
            PrismaticFx.defeatNova(ps, source, size, tint, t, age);
        } else if (e.kind() == 9) {
            PrismaticFx.rupture(ps, source, size, t, age);
        } else if (e.kind() == 11) {
            ps.mulPose(Axis.XP.rotationDegrees(45.0f));
            for (int i = 0; i < 4; ++i) {
                PrismaticFx.crescent(ps, source, size * 0.7f, size, (double)age * 0.1 + (double)i * Math.PI / 2.0, 1.35, tint, fade * 0.3f);
            }
        } else if (e.kind() == 7) {
            for (int i = 0; i < 3; ++i) {
                ps.pushPose();
                ps.mulPose(Axis.XP.rotationDegrees((float)(30 + i * 55)));
                ps.mulPose(Axis.YP.rotationDegrees((float)(i * 55)));
                PrismaticFx.ring(ps, source, size * (0.3f + t * 2.8f), 0.22f * fade, tint, fade * 0.75f, 0.0f);
                ps.popPose();
            }
            PrismaticFx.flare(ps, source, size * fade, tint, fade, age);
            PrismaticFx.shards(ps, source, size * (0.3f + t * 2.2f), tint, fade, age, 16);
        } else if (e.kind() == 6) {
            if (t < 0.35f) {
                PrismaticFx.flare(ps, source, size * 0.28f * (1.0f - t * 2.0f), tint, fade, age);
            }
            int count = PrismaticFx.detail == 0 ? 3 : (PrismaticFx.detail == 1 ? 6 : 9);
            for (int i = 0; i < count; ++i) {
                double a = (double)i * 2.39996;
                Vec3 dir = new Vec3(Math.cos(a), 0.3 + Math.sin((double)i * 1.7) * 0.65, Math.sin(a));
                Vec3 tip = dir.scale((double)size * (0.12 + (double)t * 1.9)).add(0.0, (double)(-t * t) * 0.65, 0.0);
                PrismaticFx.line(ps, source, tip, tip.add(dir.scale(-0.18 * (double)fade)), 0.025f * fade, tint, fade);
            }
        } else if (e.kind() == 0) {
            for (int i = 0; i < 3; ++i) {
                ps.pushPose();
                ps.translate(0.0, 0.0, -((double)i * 1.7 + 1.0));
                PrismaticFx.ring(ps, source, 0.6f - (float)i * 0.1f, 0.04f, tint, fade, age * 0.05f);
                ps.popPose();
            }
        } else if (e.kind() == 1 || e.kind() == 2) {
            int i;
            PrismaticFx.shards(ps, source, size * (0.3f + t * 1.7f), tint, fade, age, e.kind() == 2 ? 24 : 16);
            ps.pushPose();
            ps.mulPose(Axis.XP.rotationDegrees(90.0f));
            PrismaticFx.sigil(ps, source, size * (0.2f + t * 1.5f), tint, fade * 0.65f, age);
            ps.popPose();
            for (i = 0; i < 3; ++i) {
                ps.pushPose();
                ps.mulPose(Axis.XP.rotationDegrees((float)(i * 60)));
                ps.mulPose(Axis.YP.rotationDegrees((float)(i * 45)));
                PrismaticFx.ring(ps, source, size * (0.1f + t * 1.6f), 0.12f * fade + 0.02f, tint, fade * 0.65f, age * 0.02f);
                ps.popPose();
            }
            for (i = 0; i < 20; ++i) {
                double a = (double)i * Math.PI * 2.0 / 20.0;
                Vec3 dir = new Vec3(Math.cos(a), Math.sin((double)i * 2.1) * 0.65, Math.sin(a));
                Vec3 p = dir.scale((double)size * (0.2 + (double)t * 1.8));
                PrismaticFx.line(ps, source, p, p.add(dir.scale(0.4 + (double)size * 0.2 * (double)fade)), 0.035f * fade, tint, fade);
            }
            if (e.kind() == 2) {
                VertexConsumer out = MetalMesh.buffer(source, 6);
                for (int i2 = 0; i2 < 12; ++i2) {
                    double a = (double)i2 * Math.PI * 2.0 / 12.0;
                    ps.pushPose();
                    ps.translate(Math.cos(a) * (double)size * (double)t, Math.sin((double)i2 * 2.1) * (double)t * (double)size - (double)(t * t * 2.0f), Math.sin(a) * (double)size * (double)t);
                    ps.mulPose(Axis.XP.rotationDegrees((float)(i2 * 37) + age * 7.0f));
                    ps.mulPose(Axis.ZP.rotationDegrees(age * 11.0f + (float)(i2 * 28)));
                    float s = fade * 0.25f + 0.03f;
                    MetalMesh.box(ps, out, light, -s, -s, -s, s * 2.0f, s * 2.0f, s * 2.0f, 1.0f, 1.0f, 1.0f);
                    ps.popPose();
                }
            }
        } else if (e.kind() == 5) {
            PrismaticFx.nuclearBlast(ps, source, size, t, age);
            PrismaticFx.shards(ps, source, size * (0.2f + (float)Math.sqrt(t) * 1.5f), tint, fade, age, 16);
        } else if (e.kind() == 4) {
            PrismaticFx.corona(ps, source, size * (0.2f + t * 1.8f), tint, fade, age * 2.0f);
            PrismaticFx.shards(ps, source, size * (0.2f + t * 2.0f), tint, fade, age, 24);
            for (int i = 0; i < 4; ++i) {
                ps.pushPose();
                ps.translate(0.0, (double)i * 0.25, 0.0);
                ps.mulPose(Axis.XP.rotationDegrees(90.0f));
                PrismaticFx.ring(ps, source, size * (0.3f + t * 2.2f) + (float)i * 0.3f, 0.14f * fade, tint, fade * 0.7f, age);
                ps.popPose();
            }
            PrismaticFx.flare(ps, source, size * fade, tint, fade * 0.65f, age);
        } else {
            ps.mulPose(Axis.XP.rotationDegrees(90.0f));
            PrismaticFx.ring(ps, source, size * (0.5f + t), 0.12f, tint, fade, age * 0.04f);
            PrismaticFx.ring(ps, source, size * (0.3f + t * 0.8f), 0.06f, tint, fade, -age * 0.04f);
        }
        ps.popPose();
    }
}

