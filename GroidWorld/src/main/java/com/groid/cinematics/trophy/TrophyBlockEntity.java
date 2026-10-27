package com.groid.cinematics.trophy;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** A placed trophy: who soloed the boss and in how long, when it is a solo trophy (Soloist, SoloMs; empty otherwise). */
public class TrophyBlockEntity extends BlockEntity {
    String soloist = "";
    long soloMs = -1;
    long lastUse;

    public TrophyBlockEntity(BlockPos pos, BlockState state) {
        super(Trophies.ENTITY.get(), pos, state);
    }

    public boolean solo() {
        return !soloist.isEmpty();
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        soloist = tag.getString("Soloist");
        soloMs = tag.contains("SoloMs") ? tag.getLong("SoloMs") : -1;
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        if (!solo()) return;
        tag.putString("Soloist", soloist);
        if (soloMs >= 0) tag.putLong("SoloMs", soloMs);
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
