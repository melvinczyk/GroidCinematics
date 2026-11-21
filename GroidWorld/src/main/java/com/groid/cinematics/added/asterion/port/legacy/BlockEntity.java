package com.groid.cinematics.added.asterion.port.legacy;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class BlockEntity
extends net.minecraft.world.level.block.entity.BlockEntity {
    protected BlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag);
    }

    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.load(tag);
    }

    protected final void saveAdditional(CompoundTag tag) {
        this.saveAdditional(tag, (HolderLookup.Provider)(this.level == null ? null : this.level.registryAccess()));
    }

    public final void load(CompoundTag tag) {
        this.loadAdditional(tag, (HolderLookup.Provider)(this.level == null ? null : this.level.registryAccess()));
    }

    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveWithoutMetadata();
    }

    public final CompoundTag getUpdateTag() {
        return this.getUpdateTag((HolderLookup.Provider)(this.level == null ? null : this.level.registryAccess()));
    }

    public final CompoundTag saveCustomOnly(HolderLookup.Provider registries) {
        return this.saveWithoutMetadata();
    }
}

