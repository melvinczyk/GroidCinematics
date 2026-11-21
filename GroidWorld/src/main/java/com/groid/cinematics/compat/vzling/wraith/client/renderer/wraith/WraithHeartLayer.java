package com.groid.cinematics.compat.vzling.wraith.client.renderer.wraith;

import com.groid.cinematics.compat.vzling.wraith.client.model.wraith.AncientWraithModel;
import com.groid.cinematics.compat.vzling.wraith.entity.boss.AncientWraithEntity;
import com.groid.cinematics.compat.vzling.wraith.init.ModItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public class WraithHeartLayer<T extends AncientWraithEntity> extends RenderLayer<T, AncientWraithModel<T>> {
    private final ItemRenderer itemRenderer;

    public WraithHeartLayer(AncientWraithRenderer<T> renderer, ItemRenderer itemRenderer) {
        super(renderer);
        this.itemRenderer = itemRenderer;
    }

    public void render(@NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight, @NotNull T entity, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        poseStack.pushPose();
        ((AncientWraithModel)this.getParentModel()).translateToHeart(poseStack);
        poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
        if (entity.deathTime > 0) {
            float shakeIntensity = Math.min((float)entity.deathTime / 20.0F, 1.0F) * 0.1F;
            poseStack.translate((entity.getRandom().nextFloat() - 0.5F) * shakeIntensity, (entity.getRandom().nextFloat() - 0.5F) * shakeIntensity, (entity.getRandom().nextFloat() - 0.5F) * shakeIntensity);
        }

        this.itemRenderer.renderStatic(new ItemStack((ItemLike)ModItem.WRAITH_HEART.get()), ItemDisplayContext.FIXED, 15728880, OverlayTexture.NO_OVERLAY, poseStack, buffer, entity.level(), entity.getId());
        poseStack.popPose();
    }
}
