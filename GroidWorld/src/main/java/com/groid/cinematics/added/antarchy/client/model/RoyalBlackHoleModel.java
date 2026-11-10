package com.groid.cinematics.added.antarchy.client.model;

import com.groid.cinematics.added.antarchy.client.renderer.GlimmerEchoRendering;
import com.groid.cinematics.added.antarchy.entity.royal.RoyalBlackHoleEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class RoyalBlackHoleModel<T extends RoyalBlackHoleEntity> extends GeoModel<T> {
   private static final ResourceLocation TEXTURE = new ResourceLocation("groidcinematics", "textures/antarchy/entity/queen/black_hole.png");
   private static final ResourceLocation GLIMMER_TEXTURE = GlimmerEchoRendering.texture("queen_black_hole");

   public ResourceLocation getModelResource(T animatable) {
      return new ResourceLocation("groidcinematics", "geo/antarchy/black_hole.geo.json");
   }

   public ResourceLocation getTextureResource(T animatable) {
      return GlimmerEchoRendering.textureLocation(animatable, GLIMMER_TEXTURE, TEXTURE);
   }

   public ResourceLocation getAnimationResource(T animatable) {
      return new ResourceLocation("groidcinematics", "animations/antarchy/black_hole.animation.json");
   }
}
