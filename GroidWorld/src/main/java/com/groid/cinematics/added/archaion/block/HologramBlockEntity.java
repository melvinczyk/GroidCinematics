package com.groid.cinematics.added.archaion.block;

import com.groid.cinematics.added.archaion.registry.ACBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class HologramBlockEntity
extends BlockEntity {
    private static final String TAG_TEXT = "text";
    private String text = "";
    public int clientTicks = 0;

    public HologramBlockEntity(BlockPos worldPosition, BlockState blockState) {
        super((BlockEntityType)ACBlockEntities.HOLOGRAM.get(), worldPosition, blockState);
    }

    public String getText() {
        return this.text;
    }

    public void setText(String text) {
        this.text = text == null ? "" : text;
        this.setChanged();
        if (this.level != null) {
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
        }
    }

    public int getTextColor() {
        return -6029339;
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, HologramBlockEntity blockEntity) {
        ++blockEntity.clientTicks;
    }

    public void load(CompoundTag tag) {
        super.load(tag);
        this.text = tag.getString(TAG_TEXT);
    }

    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putString(TAG_TEXT, this.text);
    }

    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create((BlockEntity)this);
    }

    public CompoundTag getUpdateTag() {
        return this.saveWithoutMetadata();
    }
}

