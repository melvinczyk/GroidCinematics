package com.groid.cinematics.compat.vzling.wraith.client.renderer.wraith;

import com.groid.cinematics.compat.vzling.wraith.client.model.item.WraithGreatswordItemModel;
import com.groid.cinematics.compat.vzling.wraith.client.model.item.WraithMaceItemModel;
import com.groid.cinematics.compat.vzling.wraith.config.AnkaMobsConfig;
import com.groid.cinematics.compat.vzling.wraith.entity.boss.AncientWraithEntity;
import com.groid.cinematics.compat.vzling.wraith.item.WraithGreatswordItem;
import com.groid.cinematics.compat.vzling.wraith.item.WraithMaceItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public class AlphaItemInHandLayer<T extends AncientWraithEntity, M extends EntityModel<T> & ArmedModel> extends RenderLayer<T, M> {
    private final ItemInHandRenderer itemInHandRenderer;
    private final WraithGreatswordItemModel<Entity> greatswordModel;
    private final WraithMaceItemModel<Entity> maceModel;

    public AlphaItemInHandLayer(RenderLayerParent<T, M> parent, ItemInHandRenderer itemInHandRenderer) {
        super(parent);
        this.itemInHandRenderer = itemInHandRenderer;
        this.greatswordModel = new WraithGreatswordItemModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(WraithGreatswordItemModel.LAYER_LOCATION));
        this.maceModel = new WraithMaceItemModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(WraithMaceItemModel.LAYER_LOCATION));
    }

    public void render(@NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight, @NotNull T entity, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        float alpha = 1.0F;
        if (entity.updateRetire && entity.retireTick >= 40) {
            alpha = Math.max(0.0F, 1.0F - ((float)entity.retireTick - 40.0F + partialTick) / 25.0F);
            if (alpha <= 0.0F) {
                return;
            }
        }

        boolean flag = entity.getMainArm() == HumanoidArm.RIGHT;
        ItemStack offhandStack = flag ? entity.getOffhandItem() : entity.getMainHandItem();
        ItemStack mainhandStack = flag ? entity.getMainHandItem() : entity.getOffhandItem();
        if (!offhandStack.isEmpty() || !mainhandStack.isEmpty()) {
            poseStack.pushPose();
            if (this.getParentModel().young) {
                poseStack.translate(0.0F, 0.75F, 0.0F);
                poseStack.scale(0.5F, 0.5F, 0.5F);
            }

            this.renderArmWithItem(entity, mainhandStack, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, HumanoidArm.RIGHT, poseStack, buffer, packedLight, alpha);
            this.renderArmWithItem(entity, offhandStack, ItemDisplayContext.THIRD_PERSON_LEFT_HAND, HumanoidArm.LEFT, poseStack, buffer, packedLight, alpha);
            poseStack.popPose();
        }

    }

    private void renderArmWithItem(T entity, ItemStack itemStack, ItemDisplayContext displayContext, HumanoidArm arm, PoseStack poseStack, MultiBufferSource buffer, int packedLight, float alpha) {
        if (!itemStack.isEmpty()) {
            poseStack.pushPose();
            ((ArmedModel)this.getParentModel()).translateToHand(arm, poseStack);
            poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
            boolean flag = arm == HumanoidArm.LEFT;
            poseStack.translate((float)(flag ? -1 : 1) / 16.0F, 0.125F, -0.625F);
            if (itemStack.getItem() instanceof WraithGreatswordItem) {
                this.renderGreatsword(poseStack, buffer, packedLight, alpha);
            } else if (itemStack.getItem() instanceof WraithMaceItem) {
                this.renderMace(poseStack, buffer, packedLight, alpha);
            } else {
                this.itemInHandRenderer.renderItem(entity, itemStack, displayContext, flag, poseStack, buffer, packedLight);
            }

            poseStack.popPose();
        }

    }

    private void renderGreatsword(PoseStack poseStack, MultiBufferSource buffer, int packedLight, float alpha) {
        poseStack.pushPose();
        ResourceLocation texture = ResourceLocation.fromNamespaceAndPath("groidcinematics", "textures/anka/wraith_greatsword.png");
        RenderType renderType = alpha < 1.0F ? RenderType.entityTranslucent(texture) : RenderType.entityCutout(texture);
        poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        poseStack.translate(0.0D, 0.225D, 0.1425D);
        VertexConsumer vertexConsumer = buffer.getBuffer(renderType);
        this.greatswordModel.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, alpha);
        poseStack.popPose();
    }

    private void renderMace(PoseStack poseStack, MultiBufferSource buffer, int packedLight, float alpha) {
        poseStack.pushPose();
        ResourceLocation texture = AnkaMobsConfig.LEGACY_MODEL.get() ? ResourceLocation.fromNamespaceAndPath("groidcinematics", "textures/anka/ancient_wraith_legacy.png") : ResourceLocation.fromNamespaceAndPath("groidcinematics", "textures/anka/ancient_wraith.png");
        RenderType renderType = alpha < 1.0F ? RenderType.entityTranslucent(texture) : RenderType.entityCutout(texture);
        poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        poseStack.translate(0.0D, 0.225D, 0.1425D);
        VertexConsumer vertexConsumer = buffer.getBuffer(renderType);
        this.maceModel.renderToBuffer(poseStack, vertexConsumer, packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, alpha);
        poseStack.popPose();
    }
}
