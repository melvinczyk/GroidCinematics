package com.groid.cinematics.added.creaking.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.groid.cinematics.added.creaking.entity.LocatorentityEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;

public class LocatorentityRenderer extends HumanoidMobRenderer<LocatorentityEntity, HumanoidModel<LocatorentityEntity>> {
   public LocatorentityRenderer(EntityRendererProvider.Context context) {
      super(context, new HumanoidModel(context.bakeLayer(ModelLayers.PLAYER)), 0.0F);
      this.addLayer(new HumanoidArmorLayer(this, new HumanoidModel(context.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)), new HumanoidModel(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)), context.getModelManager()));
   }

   protected void scale(LocatorentityEntity entity, PoseStack poseStack, float f) {
      poseStack.scale(0.4F, 0.4F, 0.4F);
   }

   public ResourceLocation getTextureLocation(LocatorentityEntity entity) {
      return new ResourceLocation("groidcinematics:textures/ck/entities/invisible.png");
   }
}
