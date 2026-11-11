package com.groid.cinematics.added.mebahel.draugr.block.draugr_chest;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.groid.cinematics.added.mebahel.draugr.block.entity.custom.DraugrChestBlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

@OnlyIn(Dist.CLIENT)
public class DraugrChestRenderer extends GeoBlockRenderer<DraugrChestBlockEntity> {
   public DraugrChestRenderer(BlockEntityRendererProvider.Context context) {
      super(new DraugrChestModel());
   }
}
