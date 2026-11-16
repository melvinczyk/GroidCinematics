/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  com.mojang.math.Axis
 *  com.groid.cinematics.added.lab.iron.IronsSpellbooks
 *  net.minecraft.client.model.geom.ModelLayerLocation
 *  net.minecraft.client.model.geom.ModelPart
 *  net.minecraft.client.model.geom.PartPose
 *  net.minecraft.client.model.geom.builders.CubeListBuilder
 *  net.minecraft.client.model.geom.builders.LayerDefinition
 *  net.minecraft.client.model.geom.builders.MeshDefinition
 *  net.minecraft.client.model.geom.builders.PartDefinition
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.entity.EntityRenderer
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 */
package com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.catalytic_ball;

import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.catalytic_ball.CatalyticBallEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.groid.cinematics.added.lab.iron.IronsSpellbooks;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

public class CatalyticBallRenderer
extends EntityRenderer<CatalyticBallEntity> {
    public static final ModelLayerLocation MODEL_LAYER_LOCATION = new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"catalytic_ball_model"), "main");
    public static final ResourceLocation ACID_BASE_TEXTURE = ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"textures/entity/acidic_ball/acid_crack.png");
    public static final ResourceLocation[] ACID_TEXTURES = new ResourceLocation[]{ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"textures/entity/acidic_ball/acid_0.png"), ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"textures/entity/acidic_ball/acid_1.png"), ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"textures/entity/acidic_ball/acid_2.png"), ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"textures/entity/acidic_ball/acid_3.png"), ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"textures/entity/acidic_ball/acid_4.png"), ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"textures/entity/acidic_ball/acid_5.png"), ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"textures/entity/acidic_ball/acid_6.png"), ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"textures/entity/acidic_ball/acid_7.png")};
    public static final ResourceLocation FIRE_BASE_TEXTURE = IronsSpellbooks.id((String)"textures/entity/fireball/magma.png");
    public static final ResourceLocation[] FIRE_TEXTURES = new ResourceLocation[]{IronsSpellbooks.id((String)"textures/entity/fireball/fire_0.png"), IronsSpellbooks.id((String)"textures/entity/fireball/fire_1.png"), IronsSpellbooks.id((String)"textures/entity/fireball/fire_2.png"), IronsSpellbooks.id((String)"textures/entity/fireball/fire_3.png"), IronsSpellbooks.id((String)"textures/entity/fireball/fire_4.png"), IronsSpellbooks.id((String)"textures/entity/fireball/fire_5.png"), IronsSpellbooks.id((String)"textures/entity/fireball/fire_6.png"), IronsSpellbooks.id((String)"textures/entity/fireball/fire_7.png")};
    public static final ResourceLocation AQUA_BASE_TEXTURE = ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"textures/entity/aqua_ball/water_crack.png");
    public static final ResourceLocation[] AQUA_TEXTURES = new ResourceLocation[]{ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"textures/entity/aqua_ball/water_0.png"), ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"textures/entity/aqua_ball/water_1.png"), ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"textures/entity/aqua_ball/water_2.png"), ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"textures/entity/aqua_ball/water_3.png"), ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"textures/entity/aqua_ball/water_4.png"), ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"textures/entity/aqua_ball/water_5.png"), ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"textures/entity/aqua_ball/water_6.png"), ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"textures/entity/aqua_ball/water_7.png")};
    protected final ModelPart body;
    protected final ModelPart outline;

    public CatalyticBallRenderer(EntityRendererProvider.Context context) {
        super(context);
        ModelPart modelpart = context.bakeLayer(MODEL_LAYER_LOCATION);
        this.body = modelpart.getChild("body");
        this.outline = modelpart.getChild("outline");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition meshdefinition = new MeshDefinition();
        PartDefinition partdefinition = meshdefinition.getRoot();
        partdefinition.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0f, -4.0f, -4.0f, 8.0f, 8.0f, 8.0f), PartPose.ZERO);
        partdefinition.addOrReplaceChild("outline", CubeListBuilder.create().texOffs(0, 0).addBox(-4.0f, -4.0f, -4.0f, 8.0f, 8.0f, 16.0f), PartPose.ZERO);
        return LayerDefinition.create((MeshDefinition)meshdefinition, (int)48, (int)24);
    }

    public void render(CatalyticBallEntity entity, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource bufferSource, int light) {
        float scale = entity.getScale();
        poseStack.pushPose();
        poseStack.translate(0.0, entity.getBoundingBox().getYsize() * 0.5, 0.0);
        poseStack.scale(scale, scale, scale);
        poseStack.mulPose(Axis.YP.rotationDegrees(Mth.lerp((float)partialTicks, (float)entity.yRotO, (float)entity.getYRot()) + 180.0f));
        poseStack.mulPose(Axis.XP.rotationDegrees(Mth.lerp((float)partialTicks, (float)entity.xRotO, (float)entity.getXRot())));
        VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull((ResourceLocation)this.getTextureLocation(entity)));
        this.body.render(poseStack, consumer, 0xF000F0, OverlayTexture.NO_OVERLAY);
        consumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull((ResourceLocation)this.getAnimatedTextureLocation(entity)));
        poseStack.scale(1.15f, 1.15f, 1.15f);
        this.outline.render(poseStack, consumer, 0xF000F0, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
        super.render(entity, yaw, partialTicks, poseStack, bufferSource, light);
    }

    public ResourceLocation getTextureLocation(CatalyticBallEntity entity) {
        return switch (entity.getElement()) {
            case 0 -> ACID_BASE_TEXTURE;
            case 1 -> FIRE_BASE_TEXTURE;
            case 2 -> AQUA_BASE_TEXTURE;
            default -> ACID_BASE_TEXTURE;
        };
    }

    public ResourceLocation getAnimatedTextureLocation(CatalyticBallEntity entity) {
        int frame = entity.tickCount % 8;
        return switch (entity.getElement()) {
            case 0 -> ACID_TEXTURES[frame];
            case 1 -> FIRE_TEXTURES[frame];
            case 2 -> AQUA_TEXTURES[frame];
            default -> ACID_TEXTURES[frame];
        };
    }
}

