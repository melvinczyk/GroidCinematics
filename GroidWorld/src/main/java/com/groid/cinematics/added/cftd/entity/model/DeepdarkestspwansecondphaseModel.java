package com.groid.cinematics.added.cftd.entity.model;

import com.groid.cinematics.added.cftd.entity.DeepdarkestspwansecondphaseEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class DeepdarkestspwansecondphaseModel extends GeoModel<DeepdarkestspwansecondphaseEntity> {
   public ResourceLocation getAnimationResource(DeepdarkestspwansecondphaseEntity entity) {
      return new ResourceLocation("groidcinematics", "animations/cf/spawn_2.animation.json");
   }

   public ResourceLocation getModelResource(DeepdarkestspwansecondphaseEntity entity) {
      return new ResourceLocation("groidcinematics", "geo/cf/spawn_2.geo.json");
   }

   public ResourceLocation getTextureResource(DeepdarkestspwansecondphaseEntity entity) {
      return new ResourceLocation("groidcinematics", "textures/cf/entities/" + entity.getTexture() + ".png");
   }
}
