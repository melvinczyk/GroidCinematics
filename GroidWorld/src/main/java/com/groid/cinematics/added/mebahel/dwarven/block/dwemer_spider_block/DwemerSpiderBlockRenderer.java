package com.groid.cinematics.added.mebahel.dwarven.block.dwemer_spider_block;

import com.groid.cinematics.added.mebahel.dwarven.block.entity.custom.DwemerSpiderBlockEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

@OnlyIn(Dist.CLIENT)
public class DwemerSpiderBlockRenderer extends GeoBlockRenderer<DwemerSpiderBlockEntity> {
   public DwemerSpiderBlockRenderer(BlockEntityRendererProvider.Context context) {
      super(new DwemerSpiderBlockModel());
   }
}
