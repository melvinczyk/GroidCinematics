package com.groid.cinematics.added.m3h.client.renderer;

import com.groid.cinematics.added.m3h.entity.BlangoWAHitboxEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.resources.ResourceLocation;

public class BlangoWAHitboxRenderer extends HumanoidMobRenderer<BlangoWAHitboxEntity, HumanoidModel<BlangoWAHitboxEntity>> {
   public BlangoWAHitboxRenderer(EntityRendererProvider.Context context) {
      super(context, new HumanoidModel(context.bakeLayer(ModelLayers.PLAYER)), 0.0F);
      this.addLayer(new HumanoidArmorLayer(this, new HumanoidModel(context.bakeLayer(ModelLayers.PLAYER_INNER_ARMOR)), new HumanoidModel(context.bakeLayer(ModelLayers.PLAYER_OUTER_ARMOR)), context.getModelManager()));
   }

   public ResourceLocation getTextureLocation(BlangoWAHitboxEntity entity) {
      return new ResourceLocation("groidcinematics:textures/m3h/entities/wildassault.png");
   }
}
