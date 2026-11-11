package com.groid.cinematics.added.mebahel.dwarven.entity.dwarven_spider;

import com.groid.cinematics.added.mebahel.dwarven.entity.custom.DwemerSpiderEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

@OnlyIn(Dist.CLIENT)
public class DwarvenSpidersModel extends GeoModel<DwemerSpiderEntity> {
   private static final ResourceLocation TEXTURE = new ResourceLocation("mebahelcreaturesdwarven", "textures/entity/dwarven_spider/dwarven_spider_texture.png");

   public ResourceLocation getModelResource(DwemerSpiderEntity object) {
      return new ResourceLocation("mebahelcreaturesdwarven", "geo/dwarven_spider.geo.json");
   }

   public ResourceLocation getTextureResource(DwemerSpiderEntity animatable) {
      return TEXTURE;
   }

   public ResourceLocation getAnimationResource(DwemerSpiderEntity animatable) {
      return new ResourceLocation("mebahelcreaturesdwarven", "animations/dwarven_spider.animation.json");
   }
}
