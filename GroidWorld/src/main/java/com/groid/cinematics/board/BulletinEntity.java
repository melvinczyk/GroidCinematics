package com.groid.cinematics.board;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** Holds nothing: the screen reads the synced board data. */
public class BulletinEntity extends BlockEntity {
    public BulletinEntity(BlockPos pos, BlockState state) {
        super(Boards.ENTITY.get(), pos, state);
    }

    /** The screen stands well outside the block; without this the block's own box decides when it is drawn and the screen blinks out at the edge of view. */
    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(worldPosition).inflate(6, 6, 6);
    }
}
