package com.groid.cinematics.added.antarchy.client.model;

import com.groid.cinematics.added.antarchy.entity.nightmare.NightmarePortalEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class NightmarePortalModel extends GeoModel<NightmarePortalEntity> {
   public static final ResourceLocation TEXTURE = new ResourceLocation("groidcinematics", "textures/antarchy/vfx/nightmare_portal.png");

   public ResourceLocation getModelResource(NightmarePortalEntity animatable) {
      return new ResourceLocation("groidcinematics", "geo/antarchy/nightmare_portal.geo.json");
   }

   public ResourceLocation getTextureResource(NightmarePortalEntity animatable) {
      return TEXTURE;
   }

   public ResourceLocation getAnimationResource(NightmarePortalEntity animatable) {
      return new ResourceLocation("groidcinematics", "animations/antarchy/nightmare_portal.animation.json");
   }
}
