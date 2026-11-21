package com.groid.cinematics.added.morebosses.entity.model;

import com.groid.cinematics.added.morebosses.entity.OilEngineerEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class OilEngineerModel extends GeoModel<OilEngineerEntity> {
   public ResourceLocation getAnimationResource(OilEngineerEntity entity) {
      return new ResourceLocation("groidcinematics", "animations/mb/oil_engineer.animation.json");
   }

   public ResourceLocation getModelResource(OilEngineerEntity entity) {
      return new ResourceLocation("groidcinematics", "geo/mb/oil_engineer.geo.json");
   }

   public ResourceLocation getTextureResource(OilEngineerEntity entity) {
      return new ResourceLocation("groidcinematics", "textures/mb/entities/" + entity.getTexture() + ".png");
   }
}
