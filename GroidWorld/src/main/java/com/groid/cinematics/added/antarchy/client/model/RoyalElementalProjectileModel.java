package com.groid.cinematics.added.antarchy.client.model;

import com.groid.cinematics.added.antarchy.client.renderer.GlimmerEchoRendering;
import com.groid.cinematics.added.antarchy.entity.royal.RoyalElementalProjectileEntity;
import com.groid.cinematics.added.antarchy.glimmerecho.GlimmerEchoes;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class RoyalElementalProjectileModel extends GeoModel<RoyalElementalProjectileEntity> {
   private static final ResourceLocation GLIMMER_FIRE_BALL = GlimmerEchoRendering.texture("king_fire_ball");
   private static final ResourceLocation GLIMMER_ICE_BALL = GlimmerEchoRendering.texture("king_ice_ball");
   private static final ResourceLocation GLIMMER_DREAM_FIRE_BALL = GlimmerEchoRendering.texture("queen_dream_fire_ball");

   public ResourceLocation getModelResource(RoyalElementalProjectileEntity animatable) {
      return new ResourceLocation("groidcinematics", "geo/antarchy/" + (animatable.isIceball() ? "ice_ball" : "fire_ball") + ".geo.json");
   }

   public ResourceLocation getTextureResource(RoyalElementalProjectileEntity animatable) {
      if (GlimmerEchoes.isGlimmerEcho(animatable)) {
         return animatable.isDreamFireball() ? GLIMMER_DREAM_FIRE_BALL : (animatable.isIceball() ? GLIMMER_ICE_BALL : GLIMMER_FIRE_BALL);
      } else {
         return animatable.isDreamFireball() ? new ResourceLocation("groidcinematics", "textures/antarchy/entity/queen/dream_fire_ball.png") : new ResourceLocation("groidcinematics", "textures/antarchy/entity/king/" + (animatable.isIceball() ? "ice_ball" : "fire_ball") + ".png");
      }
   }

   public ResourceLocation getAnimationResource(RoyalElementalProjectileEntity animatable) {
      return new ResourceLocation("groidcinematics", "animations/antarchy/" + (animatable.isIceball() ? "ice_ball" : "fire_ball") + ".animation.json");
   }
}
