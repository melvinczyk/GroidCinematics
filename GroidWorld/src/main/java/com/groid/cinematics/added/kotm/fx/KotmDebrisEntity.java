package com.groid.cinematics.added.kotm.fx;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

/** GROID: a real block flung by a blow (drawn as the block, tumbling); it falls and is gone when it lands, nothing placed and nothing dropped. */
public class KotmDebrisEntity extends KotmFxEntity {
    private static final EntityDataAccessor<BlockState> BLOCK = SynchedEntityData.defineId(KotmDebrisEntity.class, EntityDataSerializers.BLOCK_STATE);

    public KotmDebrisEntity(EntityType<?> type, Level level) {
        super(type, level);
        this.noPhysics = false;
        this.setNoGravity(false);
        life(60);
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        entityData.define(BLOCK, Blocks.STONE.defaultBlockState());
    }

    void block(BlockState s) {
        entityData.set(BLOCK, s);
    }

    public BlockState block() {
        return entityData.get(BLOCK);
    }

    @Override
    public void tick() {
        Vec3 v = getDeltaMovement().add(0, -0.06, 0).scale(0.985);
        setDeltaMovement(v);
        move(MoverType.SELF, v);
        super.tick();
        if (!level().isClientSide && tickCount > 4 && (onGround() || horizontalCollision)) discard();
    }

    @Override
    protected void serverTick() {}
}
