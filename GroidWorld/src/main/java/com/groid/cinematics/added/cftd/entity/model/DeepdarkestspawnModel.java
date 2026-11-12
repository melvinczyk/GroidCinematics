package com.groid.cinematics.added.cftd.entity.model;

import com.groid.cinematics.added.cftd.entity.DeepdarkestspawnEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class DeepdarkestspawnModel extends GeoModel<DeepdarkestspawnEntity> {
   public ResourceLocation getAnimationResource(DeepdarkestspawnEntity entity) {
      return new ResourceLocation("groidcinematics", "animations/cf/spawn2.animation.json");
   }

   public ResourceLocation getModelResource(DeepdarkestspawnEntity entity) {
      return new ResourceLocation("groidcinematics", "geo/cf/spawn2.geo.json");
   }

   public ResourceLocation getTextureResource(DeepdarkestspawnEntity entity) {
      return new ResourceLocation("groidcinematics", "textures/cf/entities/" + entity.getTexture() + ".png");
   }
}
