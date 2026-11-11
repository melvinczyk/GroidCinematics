package com.groid.cinematics.added.mebahel.draugr.projectile.ebony_arrow;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.groid.cinematics.added.mebahel.draugr.entity.projectile.EbonyArrowEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

@OnlyIn(Dist.CLIENT)
public class EbonyArrowModel extends GeoModel<EbonyArrowEntity> {
   public ResourceLocation getModelResource(EbonyArrowEntity object) {
      return new ResourceLocation("mebahelcreaturesdraugr", "geo/ebony_arrow.geo.json");
   }

   public ResourceLocation getTextureResource(EbonyArrowEntity object) {
      return new ResourceLocation("mebahelcreaturesdraugr", "textures/entity/ebony_arrow.png");
   }

   public ResourceLocation getAnimationResource(EbonyArrowEntity animatable) {
      return new ResourceLocation("mebahelcreaturesdraugr", "animations/venom_entity.animation.json");
   }
}
