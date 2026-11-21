/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.math.Axis
 *  net.minecraft.client.model.geom.ModelLayerLocation
 *  net.minecraft.client.model.geom.ModelPart
 *  net.minecraft.client.model.geom.PartPose
 *  net.minecraft.client.model.geom.builders.CubeListBuilder
 *  net.minecraft.client.model.geom.builders.LayerDefinition
 *  net.minecraft.client.model.geom.builders.MeshDefinition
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
import com.groid.cinematics.added.bestiary.beasts.AcidBlob;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

public class AcidBlobRenderer
extends EntityRenderer<AcidBlob> {
    public static final ModelLayerLocation CORE_LAYER;
    public static final ModelLayerLocation SHELL_LAYER;
    private static final ResourceLocation CORE;
    private static final ResourceLocation GLOW;
    private static final ResourceLocation[] SHELL;
    private static final ResourceLocation[] AURA;
    private final ModelPart core;
    private final ModelPart shell;

    private static ResourceLocation tex(String n) {
        return new ResourceLocation("bestiary", "textures/entity/acid_blob/" + n + ".png");
    }

    public AcidBlobRenderer(EntityRendererProvider.Context ctx) {
        super(ctx);
        this.core = ctx.bakeLayer(CORE_LAYER).getChild("core");
        this.shell = ctx.bakeLayer(SHELL_LAYER).getChild("shell");
        this.shadowRadius = 0.25f;
    }

    public static LayerDefinition coreLayer() {
        MeshDefinition m = new MeshDefinition();
        m.getRoot().addOrReplaceChild("core", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0f, -4.0f, -4.0f, 8.0f, 8.0f, 8.0f), PartPose.ZERO);
        return LayerDefinition.create((MeshDefinition)m, (int)32, (int)16);
    }

    public static LayerDefinition shellLayer() {
        MeshDefinition m = new MeshDefinition();
        m.getRoot().addOrReplaceChild("shell", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0f, -4.0f, -4.0f, 8.0f, 8.0f, 14.0f), PartPose.ZERO);
        return LayerDefinition.create((MeshDefinition)m, (int)48, (int)24);
    }

    public void render(AcidBlob e, float yaw, float pt, PoseStack pose, MultiBufferSource buf, int light) {
        float age = (float)e.tickCount + pt;
        pose.pushPose();
        pose.translate(0.0, 0.25, 0.0);
        pose.mulPose(Axis.YP.rotationDegrees(Mth.rotLerp((float)pt, (float)e.yRotO, (float)e.getYRot()) + 180.0f));
        pose.mulPose(Axis.XP.rotationDegrees(Mth.lerp((float)pt, (float)e.xRotO, (float)e.getXRot())));
        pose.scale(1.15f, 1.15f, 1.15f);
        pose.pushPose();
        float w = Mth.sin((float)(age * 0.9f)) * 0.12f;
        pose.scale(1.0f + w, 1.0f - w, 1.0f + w * 0.5f);
        pose.mulPose(Axis.ZP.rotationDegrees(age * 7.0f));
        this.core.render(pose, buf.getBuffer(RenderType.entityCutoutNoCull((ResourceLocation)CORE)), light, OverlayTexture.NO_OVERLAY);
        this.core.render(pose, buf.getBuffer(RenderType.eyes((ResourceLocation)GLOW)), 0xF00000, OverlayTexture.NO_OVERLAY);
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(45.0f));
        pose.mulPose(Axis.XP.rotationDegrees(45.0f));
        pose.scale(0.86f, 0.86f, 0.86f);
        this.core.render(pose, buf.getBuffer(RenderType.entityCutoutNoCull((ResourceLocation)CORE)), light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        pose.popPose();
        pose.pushPose();
        pose.mulPose(Axis.XP.rotationDegrees(Mth.cos((float)(0.11f * age)) * 180.0f));
        pose.mulPose(Axis.YP.rotationDegrees(Mth.sin((float)(0.09f * age)) * 180.0f));
        pose.mulPose(Axis.ZP.rotationDegrees(Mth.cos((float)(0.07f * age + 2.0f)) * 180.0f));
        pose.scale(1.35f, 1.35f, 1.35f);
        this.core.render(pose, buf.getBuffer(RenderType.entityTranslucent((ResourceLocation)AURA[e.tickCount / 3 % AURA.length])), light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        pose.scale(1.2f, 1.2f, 1.2f);
        pose.mulPose(Axis.ZP.rotationDegrees(-age * 11.0f));
        ResourceLocation frame = SHELL[e.tickCount / 2 % SHELL.length];
        this.shell.render(pose, buf.getBuffer(RenderType.entityTranslucent((ResourceLocation)frame)), light, OverlayTexture.NO_OVERLAY);
        pose.popPose();
        super.render(e, yaw, pt, pose, buf, light);
    }

    public ResourceLocation getTextureLocation(AcidBlob e) {
        return CORE;
    }

    static {
        int i;
        CORE_LAYER = new ModelLayerLocation(new ResourceLocation("bestiary", "acid_blob"), "core");
        SHELL_LAYER = new ModelLayerLocation(new ResourceLocation("bestiary", "acid_blob"), "shell");
        CORE = AcidBlobRenderer.tex("core");
        GLOW = AcidBlobRenderer.tex("core_glow");
        SHELL = new ResourceLocation[6];
        AURA = new ResourceLocation[4];
        for (i = 0; i < SHELL.length; ++i) {
            AcidBlobRenderer.SHELL[i] = AcidBlobRenderer.tex("shell_" + i);
        }
        for (i = 0; i < AURA.length; ++i) {
            AcidBlobRenderer.AURA[i] = AcidBlobRenderer.tex("aura_" + i);
        }
    }
}

