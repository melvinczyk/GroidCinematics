package com.groid.cinematics.added.mebahel.dwarven.block.entity.custom;

import com.groid.cinematics.added.mebahel.dwarven.block.entity.ModBlockEntities;
import com.groid.cinematics.added.mebahel.dwarven.config.ModMultiplayerChest;
import com.groid.cinematics.added.mebahel.dwarven.sound.ModSounds;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import com.groid.cinematics.added.mebahel.api.block.entity.base.BaseChestBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;

public class DwemerChestBlockEntity extends BaseChestBlockEntity {
   public DwemerChestBlockEntity(BlockPos pos, BlockState state) {
      super(ModBlockEntities.DWEMER_CHEST_ENTITY, pos, state, 36);
   }

   protected Component getChestTitle() {
      return Component.translatable("block.com.groid.cinematics.added.mebahel.dwarven.dwemer_chest");
   }

   protected String getLogPrefix() {
      return "[DwemerChest]";
   }

   @OnlyIn(Dist.CLIENT)
   public void playOpenSound() {
      this.playChestSound(ModSounds.DWARVEN_CHEST_OPEN);
   }

   @OnlyIn(Dist.CLIENT)
   public void playCloseSound() {
      this.playChestSound(ModSounds.DWARVEN_CHEST_CLOSE);
   }

   protected boolean isMultiplayerEnabled() {
      return ModMultiplayerChest.turnOnMultiplayerDraugrChest;
   }
}
