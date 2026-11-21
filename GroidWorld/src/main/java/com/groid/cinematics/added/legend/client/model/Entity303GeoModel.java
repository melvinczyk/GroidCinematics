package com.groid.cinematics.added.legend.client.model;

import java.util.function.Function;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.model.GeoModel;

public class Entity303GeoModel<T extends GeoAnimatable> extends GeoModel<T> {
   private static final ResourceLocation MODEL = new ResourceLocation("groidcinematics", "geo/lb/entity_303.geo.json");
   private static final ResourceLocation ANIMATIONS = new ResourceLocation("groidcinematics", "animations/lb/entity_303.animation.json");
   private final Function<T, ResourceLocation> texture;

   public Entity303GeoModel(Function<T, ResourceLocation> texture) {
      this.texture = texture;
   }

   public ResourceLocation getModelResource(T animatable) {
      return MODEL;
   }

   public ResourceLocation getTextureResource(T animatable) {
      return (ResourceLocation)this.texture.apply(animatable);
   }

   public ResourceLocation getAnimationResource(T animatable) {
      return ANIMATIONS;
   }
}
