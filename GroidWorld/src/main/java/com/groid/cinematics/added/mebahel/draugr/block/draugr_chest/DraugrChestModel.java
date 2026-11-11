package com.groid.cinematics.added.mebahel.draugr.block.draugr_chest;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.groid.cinematics.added.mebahel.draugr.block.entity.custom.DraugrChestBlockEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

@OnlyIn(Dist.CLIENT)
public class DraugrChestModel extends GeoModel<DraugrChestBlockEntity> {
   public ResourceLocation getModelResource(DraugrChestBlockEntity animatable) {
      return new ResourceLocation("mebahelcreaturesdraugr", "geo/draugr_chest.geo.json");
   }

   public ResourceLocation getTextureResource(DraugrChestBlockEntity animatable) {
      return new ResourceLocation("mebahelcreaturesdraugr", "textures/block/draugr_chest_texture.png");
   }

   public ResourceLocation getAnimationResource(DraugrChestBlockEntity animatable) {
      return new ResourceLocation("mebahelcreaturesdraugr", "animations/draugr_chest.animation.json");
   }
}
