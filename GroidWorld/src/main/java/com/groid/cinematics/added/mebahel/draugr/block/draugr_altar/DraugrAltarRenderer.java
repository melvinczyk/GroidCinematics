package com.groid.cinematics.added.mebahel.draugr.block.draugr_altar;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.groid.cinematics.added.mebahel.draugr.block.entity.custom.DraugrAltarBlockEntity;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import software.bernie.geckolib.renderer.GeoBlockRenderer;

@OnlyIn(Dist.CLIENT)
public class DraugrAltarRenderer extends GeoBlockRenderer<DraugrAltarBlockEntity> {
   public DraugrAltarRenderer(BlockEntityRendererProvider.Context context) {
      super(new DraugrAltarModel());
   }
}
