package com.groid.cinematics.added.antarchy.client.model;

import com.groid.cinematics.added.antarchy.entity.EmperorScorpionEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class EmperorScorpionModel extends GeoModel<EmperorScorpionEntity> {
   public static final ResourceLocation NORMAL_TEXTURE = new ResourceLocation("groidcinematics", "textures/antarchy/entity/emperor_scorpion/emperor_scorpion.png");
   public static final ResourceLocation HARDEN_TEXTURE = new ResourceLocation("groidcinematics", "textures/antarchy/entity/emperor_scorpion/emperor_scorpion_harden.png");
   public static final ResourceLocation EMISSIVE_TEXTURE = new ResourceLocation("groidcinematics", "textures/antarchy/entity/emperor_scorpion/emperor_scorpion_emissive.png");

   public ResourceLocation getModelResource(EmperorScorpionEntity animatable) {
      return new ResourceLocation("groidcinematics", "geo/antarchy/emperor_scorpion.geo.json");
   }

   public ResourceLocation getTextureResource(EmperorScorpionEntity animatable) {
      return NORMAL_TEXTURE;
   }

   public ResourceLocation getAnimationResource(EmperorScorpionEntity animatable) {
      return new ResourceLocation("groidcinematics", "animations/antarchy/emperor_scorpion.animation.json");
   }
}
