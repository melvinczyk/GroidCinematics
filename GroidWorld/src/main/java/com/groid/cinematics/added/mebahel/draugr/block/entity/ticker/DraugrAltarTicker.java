package com.groid.cinematics.added.mebahel.draugr.block.entity.ticker;

import com.groid.cinematics.added.mebahel.draugr.block.entity.custom.DraugrAltarBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntityTicker;

public final class DraugrAltarTicker implements BlockEntityTicker<BlockEntity> {
   public static final DraugrAltarTicker INSTANCE = new DraugrAltarTicker();

   private DraugrAltarTicker() {
   }

   public void tick(Level world, BlockPos pos, BlockState state, BlockEntity blockEntity) {
      if (blockEntity instanceof DraugrAltarBlockEntity altar) {
         DraugrAltarBlockEntity.tick(world, pos, state, altar);
      }
   }
}
