package com.groid.cinematics.added.mebahel.draugr.block.block_scan;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.groid.cinematics.added.mebahel.draugr.block.entity.custom.BlockScanEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;

@OnlyIn(Dist.CLIENT)
public class BlockScanModel extends DefaultedEntityGeoModel<BlockScanEntity> {
   public BlockScanModel() {
      super(new ResourceLocation("mebahelcreaturesdraugr", "block_scan_entity"));
   }
}
