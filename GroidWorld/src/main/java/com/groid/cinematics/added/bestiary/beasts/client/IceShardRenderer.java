/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.math.Axis
 *  net.minecraft.client.model.geom.ModelPart
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.entity.EntityRenderer
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 */
package com.groid.cinematics.added.bestiary.beasts.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.groid.cinematics.added.bestiary.beasts.ColossusIce;
import com.groid.cinematics.added.bestiary.beasts.client.BeastModel;
import com.groid.cinematics.added.bestiary.beasts.client.MeteorRenderer;
import com.groid.cinematics.added.bestiary.v21.Draw;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

public class IceShardRenderer
extends EntityRenderer<ColossusIce.IceShard> {
    private static final String NAME = "ice_shard";
    private static final ResourceLocation PACKED = new ResourceLocation("textures/block/packed_ice.png");
    private static final ResourceLocation ICE = new ResourceLocation("textures/block/ice.png");
    private final BeastModel<ColossusIce.IceShard> model;
    private final BeastModel<ColossusIce.IceShard> colossus;
    private final BeastModel<ColossusIce.IceShard> splinter;

    public IceShardRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.model = new BeastModel<ColossusIce.IceShard>(ctx.bakeLayer(BeastModel.layer(NAME)), NAME, (m, e, age, pt) -> {});
        this.colossus = new BeastModel<ColossusIce.IceShard>(ctx.bakeLayer(BeastModel.layer("ice_colossus")), "ice_colossus", (m, e, age, pt) -> {});
        this.splinter = new BeastModel<ColossusIce.IceShard>(ctx.bakeLayer(BeastModel.layer("frost_shard")), "frost_shard", (m, e, age, pt) -> {});
    }

    public void render(ColossusIce.IceShard e, float yaw, float pt, PoseStack pose, MultiBufferSource buf, int light) {
        ModelPart crys;
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(Mth.rotLerp((float)pt, (float)e.yRotO, (float)e.getYRot()) + 180.0f));
        pose.mulPose(Axis.XP.rotationDegrees(Mth.lerp((float)pt, (float)e.xRotO, (float)e.getXRot())));
        pose.mulPose(Axis.ZP.rotationDegrees(((float)e.tickCount + pt) * 9.0f));
        ModelPart modelPart = crys = e.small() || e.icicle() ? null : this.colossus.bone("crys" + Math.floorMod(e.getId(), 6));
        if (crys != null) {
            pose.mulPose(Axis.XP.rotationDegrees(-90.0f));
            pose.translate(0.0, -0.5, 0.0);
            pose.scale(-1.0f, -1.0f, 1.0f);
            crys.resetPose();
            crys.z = 0.0f;
            crys.y = 0.0f;
            crys.x = 0.0f;
            crys.zScale = 1.0f;
            crys.yScale = 1.0f;
            crys.xScale = 1.0f;
            crys.visible = true;
            int lit = Math.max(light, 0xA000A0);
            crys.render(pose, buf.getBuffer(RenderType.entityCutoutNoCull((ResourceLocation)BeastModel.texture("ice_colossus"))), lit, OverlayTexture.NO_OVERLAY);
            crys.render(pose, buf.getBuffer(RenderType.eyes((ResourceLocation)BeastModel.glowTexture("ice_colossus"))), 0xF00000, OverlayTexture.NO_OVERLAY);
            pose.popPose();
            super.render(e, yaw, pt, pose, buf, light);
            return;
        }
        if (e.small() || e.icicle()) {
            float k = e.icicle() ? 2.4f : 1.0f;
            pose.scale(-k, -k, k);
            int lit = Math.max(light, 0xA000A0);
            Draw.model(this.splinter, pose, buf.getBuffer(RenderType.entityCutoutNoCull((ResourceLocation)BeastModel.texture("frost_shard"))), lit, OverlayTexture.NO_OVERLAY, -1);
            Draw.model(this.splinter, pose, buf.getBuffer(RenderType.eyes((ResourceLocation)BeastModel.glowTexture("frost_shard"))), 0xF00000, OverlayTexture.NO_OVERLAY, -1);
            pose.popPose();
            super.render(e, yaw, pt, pose, buf, light);
            return;
        }
        float s = e.small() ? 0.5f : 1.0f;
        float[][] seg = new float[][]{{0.55f, 0.3f}, {0.15f, 0.24f}, {-0.22f, 0.17f}, {-0.55f, 0.1f}, {-0.8f, 0.05f}};
        for (int k = 0; k < seg.length; ++k) {
            pose.pushPose();
            pose.translate(0.0f, 0.0f, seg[k][0] * s);
            float h = seg[k][1] * s;
            MeteorRenderer.cube(buf.getBuffer(RenderType.entityCutoutNoCull((ResourceLocation)(k < 2 ? PACKED : ICE))), pose, h, 1.0f, Math.max(light, 0xA000A0), -1);
            pose.popPose();
        }
        pose.popPose();
        super.render(e, yaw, pt, pose, buf, light);
    }

    public ResourceLocation getTextureLocation(ColossusIce.IceShard e) {
        return BeastModel.texture(NAME);
    }
}

