package com.groid.cinematics.added.mebahel.draugr.block.entity.custom;

import com.groid.cinematics.added.mebahel.draugr.block.entity.ModBlockEntities;
import com.groid.cinematics.added.mebahel.api.block.entity.base.BaseChestBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;

public class DraugrChestBlockEntity extends BaseChestBlockEntity {
   public DraugrChestBlockEntity(BlockPos pos, BlockState state) {
      super(ModBlockEntities.DRAUGR_CHEST_ENTITY, pos, state, 36);
   }

   protected Component getChestTitle() {
      return Component.translatable("block.mebahelcreaturesdraugr.draugr_chest");
   }

   protected String getLogPrefix() {
      return "[block.mebahelcreaturesdraugr.draugr_chest]";
   }
}
