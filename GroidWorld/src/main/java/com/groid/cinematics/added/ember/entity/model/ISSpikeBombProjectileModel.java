package com.groid.cinematics.added.ember.entity.model;

import com.groid.cinematics.added.ember.entity.ISSpikeBombProjectileEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class ISSpikeBombProjectileModel extends GeoModel<ISSpikeBombProjectileEntity> {
   public ResourceLocation getAnimationResource(ISSpikeBombProjectileEntity entity) {
      return new ResourceLocation("groidcinematics", "animations/ei/isspikebombprojectile.animation.json");
   }

   public ResourceLocation getModelResource(ISSpikeBombProjectileEntity entity) {
      return new ResourceLocation("groidcinematics", "geo/ei/isspikebombprojectile.geo.json");
   }

   public ResourceLocation getTextureResource(ISSpikeBombProjectileEntity entity) {
      return new ResourceLocation("groidcinematics", "textures/ei/entities/" + entity.getTexture() + ".png");
   }
}
