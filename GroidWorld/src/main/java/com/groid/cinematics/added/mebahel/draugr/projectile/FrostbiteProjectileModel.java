package com.groid.cinematics.added.mebahel.draugr.projectile;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.groid.cinematics.added.mebahel.draugr.entity.projectile.FrostbiteProjectileEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

@OnlyIn(Dist.CLIENT)
public class FrostbiteProjectileModel extends GeoModel<FrostbiteProjectileEntity> {
   public ResourceLocation getModelResource(FrostbiteProjectileEntity object) {
      return new ResourceLocation("mebahelcreaturesdraugr", "geo/venom_entity.geo.json");
   }

   public ResourceLocation getTextureResource(FrostbiteProjectileEntity object) {
      return new ResourceLocation("mebahelcreaturesdraugr", "textures/entity/mummy_projectile_entity_texture.png");
   }

   public ResourceLocation getAnimationResource(FrostbiteProjectileEntity animatable) {
      return new ResourceLocation("mebahelcreaturesdraugr", "animations/venom_entity.animation.json");
   }
}
