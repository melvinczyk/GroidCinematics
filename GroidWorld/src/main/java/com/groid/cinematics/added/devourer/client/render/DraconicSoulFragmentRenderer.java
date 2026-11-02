package com.groid.cinematics.added.devourer.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.groid.cinematics.added.devourer.entity.DraconicSoulFragmentEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class DraconicSoulFragmentRenderer
extends EntityRenderer<DraconicSoulFragmentEntity> {
    private final ItemRenderer itemRenderer;

    public DraconicSoulFragmentRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
    }

    public void render(DraconicSoulFragmentEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        ItemStack stack = entity.getReward();
        if (stack.isEmpty()) {
            return;
        }
        float age = (float)entity.tickCount + partialTick;
        double bob = Math.sin((double)age * 0.08) * 0.1;
        poseStack.pushPose();
        poseStack.translate(0.0, 0.6 + bob, 0.0);
        poseStack.mulPose(Axis.YP.rotationDegrees(age * 2.5f));
        poseStack.scale(0.9f, 0.9f, 0.9f);
        this.itemRenderer.renderStatic(stack, ItemDisplayContext.GROUND, 0xF000F0, OverlayTexture.NO_OVERLAY, poseStack, bufferSource, entity.level(), 0);
        poseStack.popPose();
    }

    public ResourceLocation getTextureLocation(DraconicSoulFragmentEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}

