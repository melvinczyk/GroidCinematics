package com.groid.cinematics.added.mebahel.dwarven.block.dwemer_metal_pipe_gear;

import com.groid.cinematics.added.mebahel.dwarven.block.entity.custom.DwemerMetalPipeGearBlockEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

@OnlyIn(Dist.CLIENT)
public class DwarvenMetalPipeGearModel extends GeoModel<DwemerMetalPipeGearBlockEntity> {
   public ResourceLocation getModelResource(DwemerMetalPipeGearBlockEntity animatable) {
      return new ResourceLocation("mebahelcreaturesdwarven", "geo/dwemer_metal_pipe_gear.geo.json");
   }

   public ResourceLocation getTextureResource(DwemerMetalPipeGearBlockEntity animatable) {
      return new ResourceLocation("mebahelcreaturesdwarven", "textures/block/dwemer_metal_pipe.png");
   }

   public ResourceLocation getAnimationResource(DwemerMetalPipeGearBlockEntity animatable) {
      return new ResourceLocation("mebahelcreaturesdwarven", "animations/dwemer_metal_pipe_gear.animation.json");
   }
}
