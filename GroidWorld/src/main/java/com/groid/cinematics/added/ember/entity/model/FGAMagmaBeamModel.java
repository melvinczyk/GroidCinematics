package com.groid.cinematics.added.ember.entity.model;

import com.groid.cinematics.added.ember.entity.FGAMagmaBeamEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class FGAMagmaBeamModel extends GeoModel<FGAMagmaBeamEntity> {
   public ResourceLocation getAnimationResource(FGAMagmaBeamEntity entity) {
      return new ResourceLocation("groidcinematics", "animations/ei/magmabeangargoyleatk.animation.json");
   }

   public ResourceLocation getModelResource(FGAMagmaBeamEntity entity) {
      return new ResourceLocation("groidcinematics", "geo/ei/magmabeangargoyleatk.geo.json");
   }

   public ResourceLocation getTextureResource(FGAMagmaBeamEntity entity) {
      return new ResourceLocation("groidcinematics", "textures/ei/entities/" + entity.getTexture() + ".png");
   }
}
