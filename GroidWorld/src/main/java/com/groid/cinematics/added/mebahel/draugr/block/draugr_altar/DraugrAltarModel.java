package com.groid.cinematics.added.mebahel.draugr.block.draugr_altar;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.groid.cinematics.added.mebahel.draugr.block.entity.custom.DraugrAltarBlockEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

@OnlyIn(Dist.CLIENT)
public class DraugrAltarModel extends GeoModel<DraugrAltarBlockEntity> {
   public ResourceLocation getModelResource(DraugrAltarBlockEntity animatable) {
      return new ResourceLocation("mebahelcreaturesdraugr", "geo/draugr_altar.geo.json");
   }

   public ResourceLocation getTextureResource(DraugrAltarBlockEntity animatable) {
      return new ResourceLocation("mebahelcreaturesdraugr", "textures/block/draugr_altar_2.png");
   }

   public ResourceLocation getAnimationResource(DraugrAltarBlockEntity animatable) {
      return new ResourceLocation("mebahelcreaturesdraugr", "animations/draugr_altar.animation.json");
   }
}
