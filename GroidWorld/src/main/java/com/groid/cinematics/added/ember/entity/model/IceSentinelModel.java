package com.groid.cinematics.added.ember.entity.model;

import com.groid.cinematics.added.ember.entity.IceSentinelEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class IceSentinelModel extends GeoModel<IceSentinelEntity> {
   public ResourceLocation getAnimationResource(IceSentinelEntity entity) {
      return new ResourceLocation("groidcinematics", "animations/ei/icesentinelr.animation.json");
   }

   public ResourceLocation getModelResource(IceSentinelEntity entity) {
      return new ResourceLocation("groidcinematics", "geo/ei/icesentinelr.geo.json");
   }

   public ResourceLocation getTextureResource(IceSentinelEntity entity) {
      return new ResourceLocation("groidcinematics", "textures/ei/entities/" + entity.getTexture() + ".png");
   }
}
