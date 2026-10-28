package com.groid.cinematics.board;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** Holds nothing saved: the plinth reads the synced board data. The champion's head turn is kept here, client side, so it eases. */
public class BulletinEntity extends BlockEntity {
    public float headYaw, headPitch;

    public BulletinEntity(BlockPos pos, BlockState state) {
        super(Boards.ENTITY.get(), pos, state);
    }

    /** The champion stands on top; without this the block's own box decides when it is drawn and they blink out at the edge of view. */
    @Override
    public AABB getRenderBoundingBox() {
        return new AABB(worldPosition).expandTowards(0, 2.2, 0).inflate(0.5, 0, 0.5);
    }
}
