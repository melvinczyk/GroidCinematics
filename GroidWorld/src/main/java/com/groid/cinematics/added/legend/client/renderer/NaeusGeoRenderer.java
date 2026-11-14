package com.groid.cinematics.added.legend.client.renderer;

import com.groid.cinematics.added.legend.client.model.NaeusGeoModel;
import com.groid.cinematics.added.legend.entity.boss.NaeusEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;
import software.bernie.geckolib.renderer.layer.BlockAndItemGeoLayer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public class NaeusGeoRenderer extends GeoEntityRenderer<NaeusEntity> {
   private static final String RIGHT_HAND_ITEM_BONE = "right_item";
   private static final ResourceLocation WITHER_ARCS = new ResourceLocation("textures/entity/wither/wither_armor.png");
   private static final float ARC_SHELL_SCALE = 1.05F;
   private static final float ARC_BRIGHTNESS = 0.5F;

   public NaeusGeoRenderer(EntityRendererProvider.Context context) {
      super(context, new NaeusGeoModel());
      this.shadowRadius = 0.6F;
      this.addRenderLayer(new AutoGlowingGeoLayer(this));
      this.addRenderLayer(new GeoRenderLayer<NaeusEntity>(this) {
         public void render(PoseStack poseStack, NaeusEntity animatable, BakedGeoModel bakedModel, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
            float brightness = animatable.wardGlow(partialTick) * 0.5F;
            if (!(brightness <= 0.0F)) {
               float t = (float)animatable.tickCount + partialTick;
               RenderType arcs = RenderType.energySwirl(NaeusGeoRenderer.WITHER_ARCS, Mth.cos(t * 0.02F) * 3.0F % 1.0F, t * 0.01F % 1.0F);
               poseStack.pushPose();
               poseStack.scale(1.05F, 1.05F, 1.05F);
               this.getRenderer().reRender(bakedModel, poseStack, bufferSource, animatable, arcs, bufferSource.getBuffer(arcs), partialTick, 15728880, OverlayTexture.NO_OVERLAY, brightness, brightness, brightness, 1.0F);
               poseStack.popPose();
            }
         }
      });
      this.addRenderLayer(new BlockAndItemGeoLayer<NaeusEntity>(this) {
         protected ItemStack getStackForBone(GeoBone bone, NaeusEntity animatable) {
            return "right_item".equals(bone.getName()) ? animatable.getMainHandItem() : null;
         }

         protected ItemDisplayContext getTransformTypeForStack(GeoBone bone, ItemStack stack, NaeusEntity animatable) {
            return ItemDisplayContext.THIRD_PERSON_RIGHT_HAND;
         }

         protected void renderStackForBone(PoseStack poseStack, GeoBone bone, ItemStack stack, NaeusEntity animatable, MultiBufferSource bufferSource, float partialTick, int packedLight, int packedOverlay) {
            poseStack.mulPose(Axis.XP.rotationDegrees(-90.0F));
            super.renderStackForBone(poseStack, bone, stack, animatable, bufferSource, partialTick, packedLight, packedOverlay);
         }
      });
   }

   public void render(NaeusEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
      if (!entity.isShadowed()) {
         super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
      }
   }
}
