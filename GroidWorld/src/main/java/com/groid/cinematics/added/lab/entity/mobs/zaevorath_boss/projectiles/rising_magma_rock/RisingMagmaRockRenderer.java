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
package com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.rising_magma_rock;

import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.rising_magma_rock.RisingMagmaRockEmissiveLayer;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.rising_magma_rock.RisingMagmaRockEntity;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.rising_magma_rock.RisingMagmaRockModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.GeoRenderer;

public class RisingMagmaRockRenderer
extends GeoEntityRenderer<RisingMagmaRockEntity> {
    public RisingMagmaRockRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, (GeoModel)new RisingMagmaRockModel());
        this.addRenderLayer(new RisingMagmaRockEmissiveLayer((GeoRenderer<RisingMagmaRockEntity>)this));
    }

    public void render(RisingMagmaRockEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        poseStack.pushPose();
        float scale = 2.0f;
        poseStack.scale(scale, scale, scale);
        poseStack.mulPose(Axis.YP.rotationDegrees(-entityYaw));
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
        poseStack.popPose();
    }
}

