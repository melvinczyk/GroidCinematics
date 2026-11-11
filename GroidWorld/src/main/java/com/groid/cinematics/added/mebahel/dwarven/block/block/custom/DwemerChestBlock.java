package com.groid.cinematics.added.mebahel.dwarven.block.block.custom;

import com.groid.cinematics.added.mebahel.dwarven.block.entity.ModBlockEntities;
import com.groid.cinematics.added.mebahel.dwarven.block.entity.custom.DwemerChestBlockEntity;
import com.groid.cinematics.added.mebahel.dwarven.config.ModMultiplayerChest;
import com.groid.cinematics.added.mebahel.api.block.block.custom.base.BaseChestBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class DwemerChestBlock extends BaseChestBlock {
   public DwemerChestBlock(BlockBehaviour.Properties settings) {
      super(settings, () -> ModBlockEntities.DWEMER_CHEST_ENTITY, DwemerChestBlockEntity::new);
   }

   protected boolean isMultiplayerEnabled() {
      return ModMultiplayerChest.turnOnMultiplayerDraugrChest;
   }
}
