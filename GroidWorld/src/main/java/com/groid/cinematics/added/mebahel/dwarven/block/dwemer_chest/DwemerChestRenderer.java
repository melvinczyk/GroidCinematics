package com.groid.cinematics.added.mebahel.dwarven.block.dwemer_chest;

import com.groid.cinematics.added.mebahel.dwarven.block.entity.custom.DwemerChestBlockEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

@OnlyIn(Dist.CLIENT)
public class DwemerChestRenderer extends GeoBlockRenderer<DwemerChestBlockEntity> {
   public DwemerChestRenderer(BlockEntityRendererProvider.Context context) {
      super(new DwemerChestModel());
   }
}
