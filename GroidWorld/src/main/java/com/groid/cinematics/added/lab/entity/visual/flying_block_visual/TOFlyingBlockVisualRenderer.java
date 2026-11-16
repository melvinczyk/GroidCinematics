/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.block.BlockRenderDispatcher
 *  net.minecraft.client.renderer.entity.EntityRenderer
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 */
package com.groid.cinematics.added.lab.entity.visual.flying_block_visual;

import com.groid.cinematics.added.lab.api.utils.TOGeneralUtils;
import com.groid.cinematics.added.lab.entity.visual.flying_block_visual.TOFlyingBlockVisualEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

public class TOFlyingBlockVisualRenderer
extends EntityRenderer<TOFlyingBlockVisualEntity> {
    public TOFlyingBlockVisualRenderer(EntityRendererProvider.Context mgr) {
        super(mgr);
    }

    public void render(TOFlyingBlockVisualEntity entityIn, float entityYaw, float partialTicks, PoseStack matrixStackIn, MultiBufferSource bufferIn, int packedLightIn) {
        BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();
        matrixStackIn.pushPose();
        matrixStackIn.translate(0.0f, 0.5f, 0.0f);
        matrixStackIn.mulPose(TOGeneralUtils.quatFromRotationXYZ(0.0f, Mth.lerp((float)partialTicks, (float)entityIn.yRotO, (float)entityIn.getYRot()), 0.0f, true));
        matrixStackIn.mulPose(TOGeneralUtils.quatFromRotationXYZ(Mth.lerp((float)partialTicks, (float)entityIn.xRotO, (float)entityIn.getXRot()), 0.0f, 0.0f, true));
        matrixStackIn.translate(-0.5f, -0.5f, -0.5f);
        dispatcher.renderSingleBlock(entityIn.getBlock(), matrixStackIn, bufferIn, packedLightIn, OverlayTexture.NO_OVERLAY);
        matrixStackIn.popPose();
    }

    public ResourceLocation getTextureLocation(TOFlyingBlockVisualEntity entity) {
        return null;
    }
}

