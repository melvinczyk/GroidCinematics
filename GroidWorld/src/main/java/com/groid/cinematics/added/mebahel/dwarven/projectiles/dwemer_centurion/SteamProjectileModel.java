package com.groid.cinematics.added.mebahel.dwarven.projectiles.dwemer_centurion;

import com.groid.cinematics.added.mebahel.dwarven.entity.projectile.SteamProjectileEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

@OnlyIn(Dist.CLIENT)
public class SteamProjectileModel extends GeoModel<SteamProjectileEntity> {
   public ResourceLocation getModelResource(SteamProjectileEntity object) {
      return new ResourceLocation("mebahelcreaturesdwarven", "geo/venom_entity.geo.json");
   }

   public ResourceLocation getTextureResource(SteamProjectileEntity object) {
      return new ResourceLocation("mebahelcreaturesdwarven", "textures/entity/mummy_projectile_entity_texture.png");
   }

   public ResourceLocation getAnimationResource(SteamProjectileEntity animatable) {
      return new ResourceLocation("mebahelcreaturesdwarven", "animations/venom_entity.animation.json");
   }
}
