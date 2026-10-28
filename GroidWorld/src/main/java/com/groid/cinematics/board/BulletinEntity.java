package com.groid.cinematics.board;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Holds nothing: the screen reads the synced board data. */
public class BulletinEntity extends BlockEntity {
    public BulletinEntity(BlockPos pos, BlockState state) {
        super(Boards.ENTITY.get(), pos, state);
    }
}
