package com.groid.cinematics.added.m3h.entity.model;

import com.groid.cinematics.added.m3h.entity.BulldromeEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class BulldromeModel extends GeoModel<BulldromeEntity> {
   public ResourceLocation getAnimationResource(BulldromeEntity entity) {
      return new ResourceLocation("groidcinematics", "animations/m3h/bulldrome.animation.json");
   }

   public ResourceLocation getModelResource(BulldromeEntity entity) {
      return new ResourceLocation("groidcinematics", "geo/m3h/bulldrome.geo.json");
   }

   public ResourceLocation getTextureResource(BulldromeEntity entity) {
      return new ResourceLocation("groidcinematics", "textures/m3h/entities/" + entity.getTexture() + ".png");
   }
}
