package com.groid.cinematics.added.mebahel.dwarven.entity.dwarven_sphere;

import com.groid.cinematics.added.mebahel.dwarven.entity.custom.DwemerSphereEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

@OnlyIn(Dist.CLIENT)
public class DwarvenSphereModel extends GeoModel<DwemerSphereEntity> {
   private static final ResourceLocation TEXTURE = new ResourceLocation("mebahelcreaturesdwarven", "textures/entity/dwarven_sphere/dwarven_sphere_texture.png");

   public ResourceLocation getModelResource(DwemerSphereEntity object) {
      return new ResourceLocation("mebahelcreaturesdwarven", "geo/dwarven_sphere.geo.json");
   }

   public ResourceLocation getTextureResource(DwemerSphereEntity animatable) {
      return TEXTURE;
   }

   public ResourceLocation getAnimationResource(DwemerSphereEntity animatable) {
      return new ResourceLocation("mebahelcreaturesdwarven", "animations/dwarven_sphere.animation.json");
   }
}
