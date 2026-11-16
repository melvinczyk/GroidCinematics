/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.world.entity.Entity
 *  software.bernie.geckolib.model.GeoModel
 *  software.bernie.geckolib.renderer.GeoEntityRenderer
 *  software.bernie.geckolib.renderer.GeoRenderer
 */
package com.groid.cinematics.added.lab.entity.projectiles.supernova.supermassive_black_hole;

import com.groid.cinematics.added.lab.entity.projectiles.supernova.supermassive_black_hole.SupermassiveBlackHoleEntity;
import com.groid.cinematics.added.lab.entity.projectiles.supernova.supermassive_black_hole.SupermassiveBlackHoleLayer;
import com.groid.cinematics.added.lab.entity.projectiles.supernova.supermassive_black_hole.SupermassiveBlackHoleModel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.GeoRenderer;

public class SupermassiveBlackHoleRenderer
extends GeoEntityRenderer<SupermassiveBlackHoleEntity> {
    public SupermassiveBlackHoleRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, (GeoModel)new SupermassiveBlackHoleModel());
        this.addRenderLayer(new SupermassiveBlackHoleLayer((GeoRenderer<SupermassiveBlackHoleEntity>)this));
        this.shadowRadius = 0.0f;
    }

    public void render(SupermassiveBlackHoleEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        float scale = 3.5f;
        poseStack.pushPose();
        poseStack.scale(scale, scale, scale);
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
        poseStack.popPose();
    }
}

