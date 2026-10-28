package com.groid.cinematics.board;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * The projector's screen size (sneak and right-click to step it; saved and sent to everyone). The champion's head turn is kept here, client
 * side, so it eases.
 */
public class BulletinEntity extends BlockEntity {
    /** The screen's width in blocks at each size; its height is 5/9 of that ({@code ProjectorHolo}'s 9:5 page). */
    public static final float[] WIDTH = {5, 7, 9, 12};
    public static final int DEFAULT = 2;
    public float headYaw, headPitch;
    private int size = DEFAULT;

    public BulletinEntity(BlockPos pos, BlockState state) {
        super(Boards.ENTITY.get(), pos, state);
    }

    public int size() {
        return size;
    }

    public float width() {
        return WIDTH[size];
    }

    public float height() {
        return WIDTH[size] * 5 / 9;
    }

    /** "9 × 5": the size in whole blocks. */
    public static String label(int size) {
        return Math.round(WIDTH[size]) + " × " + Math.round(WIDTH[size] * 5 / 9);
    }

    void cycle() {
        size = (size + 1) % WIDTH.length;
        setChanged();
        if (level != null) level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override
    protected void saveAdditional(CompoundTag t) {
        super.saveAdditional(t);
        t.putInt("size", size);
    }

    @Override
    public void load(CompoundTag t) {
        super.load(t);
        size = t.contains("size") ? Mth.clamp(t.getInt("size"), 0, WIDTH.length - 1) : DEFAULT;
    }

    @Override
    public CompoundTag getUpdateTag() {
        return saveWithoutMetadata();
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    /** The thrown screen stands well above and beside the block; without this the block's own box decides when it is drawn. */
    @Override
    public AABB getRenderBoundingBox() {
        float half = width() / 2 + 0.5f;
        return new AABB(worldPosition).expandTowards(0, 1.5 + height(), 0).inflate(half, 0, half);
    }
}
