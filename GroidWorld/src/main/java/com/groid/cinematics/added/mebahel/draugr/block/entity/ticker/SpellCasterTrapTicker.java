package com.groid.cinematics.added.mebahel.draugr.block.entity.ticker;

import com.groid.cinematics.added.mebahel.draugr.block.entity.custom.base.AbstractSpellCasterTrapBlockEntity;
import net.minecraft.world.level.Level;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntityTicker;

public final class SpellCasterTrapTicker implements BlockEntityTicker<BlockEntity> {
   public static final SpellCasterTrapTicker INSTANCE = new SpellCasterTrapTicker();

   private SpellCasterTrapTicker() {
   }

   public void tick(Level world, BlockPos pos, BlockState state, BlockEntity blockEntity) {
      if (blockEntity instanceof AbstractSpellCasterTrapBlockEntity trap) {
         AbstractSpellCasterTrapBlockEntity.tick(world, pos, state, trap);
      }
   }
}
