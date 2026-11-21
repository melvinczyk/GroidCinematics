package com.groid.cinematics.added.antarchy.client.model;

import com.groid.cinematics.added.antarchy.entity.stratoshark.StratosharkEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class StratosharkModel extends GeoModel<StratosharkEntity> {
   public static final ResourceLocation BASE_TEXTURE = new ResourceLocation("groidcinematics", "textures/antarchy/entity/stratoshark/stratoshark.png");
   public static final ResourceLocation EMISSIVE_TEXTURE = new ResourceLocation("groidcinematics", "textures/antarchy/entity/stratoshark/stratoshark_emissive.png");

   public ResourceLocation getModelResource(StratosharkEntity animatable) {
      return new ResourceLocation("groidcinematics", "geo/antarchy/stratoshark.geo.json");
   }

   public ResourceLocation getTextureResource(StratosharkEntity animatable) {
      return BASE_TEXTURE;
   }

   public ResourceLocation getAnimationResource(StratosharkEntity animatable) {
      return new ResourceLocation("groidcinematics", "animations/antarchy/stratoshark.animation.json");
   }
}
