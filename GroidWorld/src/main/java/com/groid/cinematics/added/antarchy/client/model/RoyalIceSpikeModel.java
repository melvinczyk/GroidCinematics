package com.groid.cinematics.added.antarchy.client.model;

import com.groid.cinematics.added.antarchy.client.renderer.GlimmerEchoRendering;
import com.groid.cinematics.added.antarchy.entity.royal.RoyalIceSpikeEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class RoyalIceSpikeModel extends GeoModel<RoyalIceSpikeEntity> {
   private static final ResourceLocation TEXTURE = new ResourceLocation("groidcinematics", "textures/antarchy/entity/king/ice_spike.png");
   private static final ResourceLocation GLIMMER_TEXTURE = GlimmerEchoRendering.texture("king_ice_spike");

   public ResourceLocation getModelResource(RoyalIceSpikeEntity animatable) {
      return new ResourceLocation("groidcinematics", "geo/antarchy/ice_spike.geo.json");
   }

   public ResourceLocation getTextureResource(RoyalIceSpikeEntity animatable) {
      return GlimmerEchoRendering.textureLocation(animatable, GLIMMER_TEXTURE, TEXTURE);
   }

   public ResourceLocation getAnimationResource(RoyalIceSpikeEntity animatable) {
      return new ResourceLocation("groidcinematics", "animations/antarchy/ice_spike.animation.json");
   }
}
