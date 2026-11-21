package com.groid.cinematics.trophy;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** A placed trophy. Its only data is a solo trophy's {@link Solo} (in its Forge data), sent to clients for the gold. */
public class TrophyBlockEntity extends BlockEntity {
    long lastUse;

    public TrophyBlockEntity(BlockPos pos, BlockState state) {
        super(Trophies.ENTITY.get(), pos, state);
    }

    /** A solo trophy is drawn only by its renderer (see {@link TrophyBlock#getRenderShape}): the whole statue, some taller than a block, stays drawn. */
    @Override
    public net.minecraft.world.phys.AABB getRenderBoundingBox() {
        return new net.minecraft.world.phys.AABB(worldPosition).inflate(0.5, 1, 0.5);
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
