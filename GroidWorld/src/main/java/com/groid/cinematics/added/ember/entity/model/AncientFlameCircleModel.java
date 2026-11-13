package com.groid.cinematics.added.ember.entity.model;

import com.groid.cinematics.added.ember.entity.AncientFlameCircleEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class AncientFlameCircleModel extends GeoModel<AncientFlameCircleEntity> {
   public ResourceLocation getAnimationResource(AncientFlameCircleEntity entity) {
      return new ResourceLocation("groidcinematics", "animations/ei/fgmeteorinvocation.animation.json");
   }

   public ResourceLocation getModelResource(AncientFlameCircleEntity entity) {
      return new ResourceLocation("groidcinematics", "geo/ei/fgmeteorinvocation.geo.json");
   }

   public ResourceLocation getTextureResource(AncientFlameCircleEntity entity) {
      return new ResourceLocation("groidcinematics", "textures/ei/entities/" + entity.getTexture() + ".png");
   }
}
