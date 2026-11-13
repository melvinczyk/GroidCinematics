package com.groid.cinematics.added.ember.entity.model;

import com.groid.cinematics.added.ember.entity.ISMissileProjectileEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class ISMissileProjectileModel extends GeoModel<ISMissileProjectileEntity> {
   public ResourceLocation getAnimationResource(ISMissileProjectileEntity entity) {
      return new ResourceLocation("groidcinematics", "animations/ei/ismissileprojectile.animation.json");
   }

   public ResourceLocation getModelResource(ISMissileProjectileEntity entity) {
      return new ResourceLocation("groidcinematics", "geo/ei/ismissileprojectile.geo.json");
   }

   public ResourceLocation getTextureResource(ISMissileProjectileEntity entity) {
      return new ResourceLocation("groidcinematics", "textures/ei/entities/" + entity.getTexture() + ".png");
   }
}
