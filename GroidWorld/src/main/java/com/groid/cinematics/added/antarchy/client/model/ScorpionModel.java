package com.groid.cinematics.added.antarchy.client.model;

import com.groid.cinematics.added.antarchy.entity.ScorpionEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class ScorpionModel extends GeoModel<ScorpionEntity> {
   private static final ResourceLocation MODEL = new ResourceLocation("groidcinematics", "geo/antarchy/scorpion.geo.json");
   private static final ResourceLocation BLUE_TEXTURE = new ResourceLocation("groidcinematics", "textures/antarchy/entity/scorpion/scorpion_blue.png");
   private static final ResourceLocation GREEN_TEXTURE = new ResourceLocation("groidcinematics", "textures/antarchy/entity/scorpion/scorpion_green.png");
   private static final ResourceLocation BLUE_EMISSIVE_TEXTURE = new ResourceLocation("groidcinematics", "textures/antarchy/entity/scorpion/scorpion_blue_emissive.png");
   private static final ResourceLocation GREEN_EMISSIVE_TEXTURE = new ResourceLocation("groidcinematics", "textures/antarchy/entity/scorpion/scorpion_green_emissive.png");
   private static final ResourceLocation ANIMATION = new ResourceLocation("groidcinematics", "animations/antarchy/scorpion.animation.json");

   public ResourceLocation getModelResource(ScorpionEntity animatable) {
      return MODEL;
   }

   public ResourceLocation getTextureResource(ScorpionEntity animatable) {
      return textureFor(animatable);
   }

   public ResourceLocation getAnimationResource(ScorpionEntity animatable) {
      return ANIMATION;
   }

   public static ResourceLocation textureFor(ScorpionEntity animatable) {
      return animatable.getTextureVariant() == 1 ? GREEN_TEXTURE : BLUE_TEXTURE;
   }

   public static ResourceLocation emissiveTextureFor(ScorpionEntity animatable) {
      return animatable.getTextureVariant() == 1 ? GREEN_EMISSIVE_TEXTURE : BLUE_EMISSIVE_TEXTURE;
   }
}
