package com.groid.cinematics.added.antarchy.client.model;

import com.groid.cinematics.added.antarchy.client.renderer.GlimmerEchoRendering;
import com.groid.cinematics.added.antarchy.entity.portal.DimensionalTearEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class DimensionalTearModel extends GeoModel<DimensionalTearEntity> {
   public static final ResourceLocation TEXTURE = new ResourceLocation("groidcinematics", "textures/antarchy/vfx/dimensional_tear.png");
   public static final ResourceLocation GLIMMER_TEXTURE = GlimmerEchoRendering.texture("dimensional_tear");

   public ResourceLocation getModelResource(DimensionalTearEntity animatable) {
      return new ResourceLocation("groidcinematics", "geo/antarchy/dimensional_tear.geo.json");
   }

   public ResourceLocation getTextureResource(DimensionalTearEntity animatable) {
      return GlimmerEchoRendering.textureLocation(animatable, GLIMMER_TEXTURE, TEXTURE);
   }

   public ResourceLocation getAnimationResource(DimensionalTearEntity animatable) {
      return new ResourceLocation("groidcinematics", "animations/antarchy/dimensional_tear.animation.json");
   }
}
