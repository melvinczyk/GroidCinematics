/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.math.Axis
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.entity.Entity
 *  software.bernie.geckolib.model.GeoModel
 *  software.bernie.geckolib.renderer.GeoEntityRenderer
 */
package com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.radioactive_tree;

import com.groid.cinematics.added.lab.api.render.TORenderEmissiveLayer;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.radioactive_tree.RadioactiveTreeEntity;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.radioactive_tree.RadioactiveTreeModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class RadioactiveTreeRenderer
extends GeoEntityRenderer<RadioactiveTreeEntity> {
    private static final ResourceLocation LAYER = ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"textures/entity/radioactive_tree/radioactive_tree_layer.png");

    public RadioactiveTreeRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, (GeoModel)new RadioactiveTreeModel());
        this.addRenderLayer(new TORenderEmissiveLayer(this, RenderType.eyes((ResourceLocation)LAYER), 1.0f, 1.0f, 1.0f, 1.0f));
        this.shadowRadius = 0.0f;
    }

    public void render(RadioactiveTreeEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        poseStack.pushPose();
        float scale = entity.getModelScale();
        poseStack.scale(scale, scale, scale);
        poseStack.mulPose(Axis.YP.rotationDegrees(-entity.getYRot()));
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
        poseStack.popPose();
    }
}

