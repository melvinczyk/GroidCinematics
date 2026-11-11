package com.groid.cinematics.added.mebahel.dwarven.projectiles.ebony_arrow;

import com.groid.cinematics.added.mebahel.dwarven.entity.projectile.DwarvenArrowEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

@OnlyIn(Dist.CLIENT)
public class DwarvenArrowModel extends GeoModel<DwarvenArrowEntity> {
   public ResourceLocation getModelResource(DwarvenArrowEntity object) {
      return new ResourceLocation("mebahelcreaturesdwarven", "geo/dwarven_arrow.geo.json");
   }

   public ResourceLocation getTextureResource(DwarvenArrowEntity object) {
      return new ResourceLocation("mebahelcreaturesdwarven", "textures/entity/dwarven_arrow.png");
   }

   public ResourceLocation getAnimationResource(DwarvenArrowEntity animatable) {
      return new ResourceLocation("mebahelcreaturesdwarven", "animations/venom_entity.animation.json");
   }
}
