/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.math.Axis
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.world.entity.Entity
 *  software.bernie.geckolib.model.GeoModel
 *  software.bernie.geckolib.renderer.GeoEntityRenderer
 *  software.bernie.geckolib.renderer.GeoRenderer
 */
package com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.rising_magma_spike;

import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.rising_magma_spike.RisingMagmaSpikeEmissiveLayer;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.rising_magma_spike.RisingMagmaSpikeEntity;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.rising_magma_spike.RisingMagmaSpikeModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.GeoRenderer;

public class RisingMagmaSpikeRenderer
extends GeoEntityRenderer<RisingMagmaSpikeEntity> {
    public RisingMagmaSpikeRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, (GeoModel)new RisingMagmaSpikeModel());
        this.addRenderLayer(new RisingMagmaSpikeEmissiveLayer((GeoRenderer<RisingMagmaSpikeEntity>)this));
    }

    public void render(RisingMagmaSpikeEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        poseStack.pushPose();
        float scale = 3.0f;
        poseStack.scale(scale, scale, scale);
        poseStack.mulPose(Axis.YP.rotationDegrees(-entityYaw));
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
        poseStack.popPose();
    }
}

