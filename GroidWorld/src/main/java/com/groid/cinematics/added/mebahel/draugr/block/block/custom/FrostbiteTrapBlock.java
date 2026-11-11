package com.groid.cinematics.added.mebahel.draugr.block.block.custom;

import com.groid.cinematics.added.mebahel.draugr.block.block.custom.base.AbstractSpellCasterTrapBlock;
import com.groid.cinematics.added.mebahel.draugr.block.entity.ModBlockEntities;
import com.groid.cinematics.added.mebahel.draugr.block.entity.custom.FrostBiteTrapBlockEntity;
import com.groid.cinematics.added.mebahel.draugr.block.entity.custom.base.AbstractSpellCasterTrapBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.jetbrains.annotations.Nullable;

public class FrostbiteTrapBlock extends AbstractSpellCasterTrapBlock {
   public FrostbiteTrapBlock(BlockBehaviour.Properties settings, boolean defaultPlayerOwned) {
      super(settings, defaultPlayerOwned);
   }

   protected BlockEntityType<? extends AbstractSpellCasterTrapBlockEntity> getTrapBlockEntityType() {
      return ModBlockEntities.FROSTBITE_TRAP_BLOCK_ENTITY;
   }

   public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new FrostBiteTrapBlockEntity(pos, state);
   }
}
