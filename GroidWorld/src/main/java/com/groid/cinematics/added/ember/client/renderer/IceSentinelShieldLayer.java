package com.groid.cinematics.added.ember.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.groid.cinematics.added.ember.entity.IceSentinelEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public class IceSentinelShieldLayer extends GeoRenderLayer<IceSentinelEntity> {
   private static final ResourceLocation SHIELD_TEXTURE = new ResourceLocation("groidcinematics", "textures/ei/entities/icesentinelbossshieldtextu.png");

   public IceSentinelShieldLayer(GeoRenderer<IceSentinelEntity> entityRendererIn) {
      super(entityRendererIn);
   }

   public void render(PoseStack poseStack, IceSentinelEntity animatable, BakedGeoModel bakedModel, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
      float shieldHealth = animatable.getEntityData().get(IceSentinelEntity.DATA_SHIELD);
      if (shieldHealth > 0.0F) {
         float f = (float)animatable.tickCount + partialTick;
         RenderType armorRenderType = RenderType.energySwirl(SHIELD_TEXTURE, f * 0.01F % 1.0F, f * 0.01F % 1.0F);
         VertexConsumer armorBuffer = bufferSource.getBuffer(armorRenderType);
         String[] hiddenBones = new String[]{"gear", "gear3", "gear2", "icespikeleft", "icespikehand4", "icespikehand2", "icespikehand1", "icespikehand3", "icespikeleft2", "Shield"};

         for(String boneName : hiddenBones) {
            GeoBone bone = (GeoBone)bakedModel.getBone(boneName).orElse(null);
            if (bone != null) {
               bone.setHidden(true);
            }
         }

         poseStack.pushPose();
         poseStack.scale(1.05F, 1.05F, 1.05F);
         this.getRenderer().reRender(bakedModel, poseStack, bufferSource, animatable, armorRenderType, armorBuffer, partialTick, packedLight, packedOverlay, 1.0F, 1.0F, 1.0F, 1.0F);
         poseStack.popPose();

         for(String boneName : hiddenBones) {
            GeoBone bone = (GeoBone)bakedModel.getBone(boneName).orElse(null);
            if (bone != null) {
               bone.setHidden(false);
            }
         }
      }

   }
}
