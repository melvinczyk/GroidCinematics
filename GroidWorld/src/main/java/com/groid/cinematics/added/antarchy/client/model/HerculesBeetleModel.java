package com.groid.cinematics.added.antarchy.client.model;

import com.groid.cinematics.added.antarchy.client.renderer.GlimmerEchoRendering;
import com.groid.cinematics.added.antarchy.entity.HerculesBeetleEntity;
import com.groid.cinematics.added.antarchy.glimmerecho.GlimmerEchoes;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class HerculesBeetleModel extends GeoModel<HerculesBeetleEntity> {
   private static final ResourceLocation TEXTURE = new ResourceLocation("groidcinematics", "textures/antarchy/entity/hercules_beetle/hercules_beetle.png");
   private static final ResourceLocation TEXTURE_SADDLED = new ResourceLocation("groidcinematics", "textures/antarchy/entity/hercules_beetle/hercules_beetle_saddle.png");
   private static final ResourceLocation GLIMMER_TEXTURE = GlimmerEchoRendering.texture("hercules_beetle");
   public static final ResourceLocation EMISSIVE_TEXTURE = new ResourceLocation("groidcinematics", "textures/antarchy/entity/hercules_beetle/hercules_beetle_emissive.png");

   public ResourceLocation getModelResource(HerculesBeetleEntity animatable) {
      return new ResourceLocation("groidcinematics", "geo/antarchy/hercules_beetle.geo.json");
   }

   public ResourceLocation getTextureResource(HerculesBeetleEntity animatable) {
      if (GlimmerEchoes.isGlimmerEcho(animatable)) {
         return GLIMMER_TEXTURE;
      } else {
         return animatable.hasSaddle() ? TEXTURE_SADDLED : TEXTURE;
      }
   }

   public ResourceLocation getAnimationResource(HerculesBeetleEntity animatable) {
      return new ResourceLocation("groidcinematics", "animations/antarchy/hercules_beetle.animation.json");
   }
}
