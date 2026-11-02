package com.groid.cinematics.added.devourer.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.groid.cinematics.added.devourer.entity.CosmicWormRitualEntity;
import com.groid.cinematics.added.devourer.registry.ModItems;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public class CosmicWormRitualRenderer
extends EntityRenderer<CosmicWormRitualEntity> {
    private static final double FLOAT_HEIGHT = 4.5;
    private final ItemRenderer itemRenderer;
    private final ItemStack stack;

    public CosmicWormRitualRenderer(EntityRendererProvider.Context context) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
        this.stack = new ItemStack((ItemLike)ModItems.COSMIC_WORM.get());
    }

    public boolean shouldRender(CosmicWormRitualEntity entity, Frustum frustum, double camX, double camY, double camZ) {
        return true;
    }

    public void render(CosmicWormRitualEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        float floatProgress = entity.getFloatProgress();
        if (floatProgress >= 1.0f) {
            return;
        }
        float age = (float)entity.tickCount + partialTick;
        float ease = floatProgress * floatProgress * (3.0f - 2.0f * floatProgress);
        double orbit = 0.9 * (double)floatProgress;
        double angle = (double)age * 0.14;
        poseStack.pushPose();
        poseStack.translate(Math.cos(angle) * orbit, 1.0 + 4.5 * (double)ease, Math.sin(angle) * orbit);
        poseStack.mulPose(Axis.YP.rotationDegrees(age * 6.0f));
        poseStack.mulPose(Axis.XP.rotationDegrees(age * 3.0f));
        poseStack.scale(1.25f, 1.25f, 1.25f);
        this.itemRenderer.renderStatic(this.stack, ItemDisplayContext.GROUND, 0xF000F0, OverlayTexture.NO_OVERLAY, poseStack, bufferSource, entity.level(), 0);
        poseStack.popPose();
    }

    public ResourceLocation getTextureLocation(CosmicWormRitualEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}

