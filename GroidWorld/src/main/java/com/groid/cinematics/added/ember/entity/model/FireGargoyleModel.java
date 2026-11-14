package com.groid.cinematics.added.ember.entity.model;

import com.groid.cinematics.added.ember.entity.FireGargoyleEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class FireGargoyleModel extends GeoModel<FireGargoyleEntity> {
   public ResourceLocation getAnimationResource(FireGargoyleEntity entity) {
      return new ResourceLocation("groidcinematics", "animations/ei/firegargoyle.animation.json");
   }

   public ResourceLocation getModelResource(FireGargoyleEntity entity) {
      return new ResourceLocation("groidcinematics", "geo/ei/firegargoyle.geo.json");
   }

   public ResourceLocation getTextureResource(FireGargoyleEntity entity) {
      return new ResourceLocation("groidcinematics", "textures/ei/entities/" + entity.getTexture() + ".png");
   }
}
