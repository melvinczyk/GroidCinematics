package com.groid.cinematics.added.mebahel.dwarven.block.dwemer_spider_block;

import com.groid.cinematics.added.mebahel.dwarven.block.block.custom.DwemerSpiderBlock;
import com.groid.cinematics.added.mebahel.dwarven.block.entity.custom.DwemerSpiderBlockEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

@OnlyIn(Dist.CLIENT)
public class DwemerSpiderBlockModel extends GeoModel<DwemerSpiderBlockEntity> {
   public ResourceLocation getModelResource(DwemerSpiderBlockEntity object) {
      return new ResourceLocation("mebahelcreaturesdwarven", "geo/dwarven_spider_block.geo.json");
   }

   public ResourceLocation getTextureResource(DwemerSpiderBlockEntity animatable) {
      int state = animatable.getBlockState().getValue(DwemerSpiderBlock.STATE);
      ResourceLocation var10000;
      switch (state) {
         case 1:
            var10000 = new ResourceLocation("mebahelcreaturesdwarven", "textures/block/dwarven_spider_block_damaged.png");
            break;
         case 2:
            var10000 = new ResourceLocation("mebahelcreaturesdwarven", "textures/block/dwarven_spider_block_broken.png");
            break;
         default:
            var10000 = new ResourceLocation("mebahelcreaturesdwarven", "textures/block/dwarven_spider_block_intact.png");
      }

      return var10000;
   }

   public ResourceLocation getAnimationResource(DwemerSpiderBlockEntity animatable) {
      return new ResourceLocation("mebahelcreaturesdwarven", "animations/dwarven_spider.animation.json");
   }
}
