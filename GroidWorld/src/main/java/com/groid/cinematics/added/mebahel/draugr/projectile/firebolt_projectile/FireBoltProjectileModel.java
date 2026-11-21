package com.groid.cinematics.added.mebahel.draugr.projectile.firebolt_projectile;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.groid.cinematics.added.mebahel.draugr.entity.projectile.FireboltEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

@OnlyIn(Dist.CLIENT)
public class FireBoltProjectileModel extends GeoModel<FireboltEntity> {
   public ResourceLocation getModelResource(FireboltEntity object) {
      return new ResourceLocation("mebahelcreaturesdraugr", "geo/firebolt_projectile.geo.json");
   }

   public ResourceLocation getTextureResource(FireboltEntity object) {
      return new ResourceLocation("mebahelcreaturesdraugr", "textures/entity/firebolt_projectile.png");
   }

   public ResourceLocation getAnimationResource(FireboltEntity animatable) {
      return new ResourceLocation("mebahelcreaturesdraugr", "animations/firebolt_projectile.animation.json");
   }
}
