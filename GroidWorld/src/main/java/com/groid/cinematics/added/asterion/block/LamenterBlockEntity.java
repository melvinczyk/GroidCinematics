package com.groid.cinematics.added.asterion.block;

import com.groid.cinematics.added.asterion.Asterion;
import com.groid.cinematics.added.asterion.block.GreekBrazierBlock;
import com.groid.cinematics.added.asterion.block.LamenterBlock;
import com.groid.cinematics.added.asterion.port.legacy.BlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.Vec3;

public final class LamenterBlockEntity
extends BlockEntity {
    public static final int EXTINGUISH_TICKS = 160;
    public static final int TEAR_REACH = 6;
    private static final double[] TEAR_U = new double[]{0.21875, 0.28125, 0.71875, 0.78125};
    private final BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
    private BlockPos wetBrazier;
    private int soakingTicks;
    private long lastTick = Long.MIN_VALUE;
    private boolean powerDirty = true;
    private boolean powered;

    public void invalidatePower() {
        this.powerDirty = true;
    }

    public LamenterBlockEntity(BlockPos pos, BlockState state) {
        super(Asterion.LAMENTER_BLOCK_ENTITY, pos, state);
    }

    public static void tick(Level level, BlockPos pos, BlockState state, LamenterBlockEntity lamenter) {
        boolean crying;
        if (level.isClientSide()) {
            if (((Boolean)state.getValue((Property)LamenterBlock.CRYING)).booleanValue()) {
                int track;
                int phase = Math.floorMod(level.getGameTime() + pos.asLong(), 8);
                if (phase != 0 && phase != 4) {
                    return;
                }
                if (level.getNearestPlayer((double)pos.getX() + 0.5, (double)pos.getY() + 0.5, (double)pos.getZ() + 0.5, 32.0, false) == null) {
                    return;
                }
                int n = track = phase == 0 ? 0 : 1;
                while (track < TEAR_U.length) {
                    Direction facing = (Direction)state.getValue(LamenterBlock.FACING);
                    Vec3 source = LamenterBlockEntity.tearOrigin(pos, facing, track);
                    level.addParticle((ParticleOptions)Asterion.LAMENTER_TEAR, source.x, source.y, source.z, (double)facing.getStepX() * 0.014, 0.0, (double)facing.getStepZ() * 0.014);
                    track += 2;
                }
            }
            return;
        }
        ServerLevel server = (ServerLevel)level;
        if (lamenter.powerDirty) {
            lamenter.powered = level.hasNeighborSignal(pos);
            lamenter.powerDirty = false;
        }
        boolean bl = crying = (Boolean)state.getValue((Property)LamenterBlock.ACTIVE) != false || lamenter.powered;
        if (crying != (Boolean)state.getValue((Property)LamenterBlock.CRYING)) {
            level.setBlock(pos, (BlockState)state.setValue((Property)LamenterBlock.CRYING, Boolean.valueOf(crying)), 2);
            if (crying) {
                level.playSound(null, pos, SoundEvents.POINTED_DRIPSTONE_DRIP_WATER, SoundSource.BLOCKS, 0.65f, 0.8f);
            }
        }
        if (lamenter.lastTick != level.getGameTime() - 1L) {
            lamenter.resetSoaking();
        }
        lamenter.lastTick = level.getGameTime();
        if (!crying) {
            lamenter.resetSoaking();
            return;
        }
        BlockPos target = lamenter.findBrazier(server, pos, (Direction)state.getValue(LamenterBlock.FACING));
        if (target == null) {
            lamenter.resetSoaking();
            return;
        }
        if (!target.equals(lamenter.wetBrazier)) {
            lamenter.wetBrazier = target.immutable();
            lamenter.soakingTicks = 0;
        }
        if (++lamenter.soakingTicks >= 160) {
            GreekBrazierBlock.extinguish(server, target);
            lamenter.resetSoaking();
        }
    }

    private BlockPos findBrazier(ServerLevel level, BlockPos pos, Direction facing) {
        this.cursor.set((Vec3i)pos).move(facing);
        for (int down = 0; down <= 6; ++down) {
            if (!level.getChunkSource().hasChunk(this.cursor.getX() >> 4, this.cursor.getZ() >> 4)) {
                return null;
            }
            BlockState candidate = level.getBlockState((BlockPos)this.cursor);
            if (candidate.is(Asterion.GREEK_BRAZIER)) {
                return (Boolean)candidate.getValue((Property)BlockStateProperties.LIT) != false ? this.cursor : null;
            }
            if (!candidate.getCollisionShape((BlockGetter)level, (BlockPos)this.cursor).isEmpty() || !candidate.getFluidState().isEmpty()) {
                return null;
            }
            this.cursor.move(Direction.DOWN);
        }
        return null;
    }

    private void resetSoaking() {
        this.wetBrazier = null;
        this.soakingTicks = 0;
    }

    public static Vec3 tearOrigin(BlockPos pos, Direction facing, int track) {
        double across = TEAR_U[track] - 0.5;
        Direction right = facing.getCounterClockWise();
        return new Vec3((double)pos.getX() + 0.5 + (double)facing.getStepX() * 0.515 + (double)right.getStepX() * across, (double)pos.getY() + 0.53125, (double)pos.getZ() + 0.5 + (double)facing.getStepZ() * 0.515 + (double)right.getStepZ() * across);
    }
}

