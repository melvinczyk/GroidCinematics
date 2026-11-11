package com.groid.cinematics.added.mebahel.dwarven.block.dwemer_chest;

import com.groid.cinematics.added.mebahel.dwarven.block.entity.custom.DwemerChestBlockEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

@OnlyIn(Dist.CLIENT)
public class DwemerChestModel extends GeoModel<DwemerChestBlockEntity> {
   public ResourceLocation getModelResource(DwemerChestBlockEntity animatable) {
      return new ResourceLocation("mebahelcreaturesdwarven", "geo/dwemer_chest.geo.json");
   }

   public ResourceLocation getTextureResource(DwemerChestBlockEntity animatable) {
      return new ResourceLocation("mebahelcreaturesdwarven", "textures/block/dwemer_chest.png");
   }

   public ResourceLocation getAnimationResource(DwemerChestBlockEntity animatable) {
      return new ResourceLocation("mebahelcreaturesdwarven", "animations/dwemer_chest.animation.json");
   }
}
