package com.groid.cinematics.added.asterion.block;

import com.mojang.serialization.MapCodec;
import com.groid.cinematics.added.asterion.Asterion;
import com.groid.cinematics.added.asterion.block.SkeletonBlockEntity;
import com.groid.cinematics.added.asterion.block.WaterloggedDecoration;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import javax.annotation.Nullable;

public final class SkeletonBlock
extends BaseEntityBlock
implements WaterloggedDecoration {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final VoxelShape NORTH_SOUTH_SHAPE = SkeletonBlock.box((double)2.0, (double)0.0, (double)0.0, (double)14.0, (double)2.5, (double)16.0);
    private static final VoxelShape EAST_WEST_SHAPE = SkeletonBlock.box((double)0.0, (double)0.0, (double)2.0, (double)16.0, (double)2.5, (double)14.0);

    public SkeletonBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue((Property)BlockStateProperties.WATERLOGGED, Boolean.valueOf(false))).setValue(FACING, Direction.NORTH));
    }

    protected MapCodec<? extends BaseEntityBlock> codec() {
        return MapCodec.unit(this);
    }

    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return (BlockState)this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    public BlockState rotate(BlockState state, Rotation rotation) {
        return (BlockState)state.setValue(FACING, rotation.rotate((Direction)state.getValue(FACING)));
    }

    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation((Direction)state.getValue(FACING)));
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(new Property[]{FACING, BlockStateProperties.WATERLOGGED});
    }

    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return ((Direction)state.getValue(FACING)).getAxis() == Direction.Axis.Z ? NORTH_SOUTH_SHAPE : EAST_WEST_SHAPE;
    }

    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(3) != 0) {
            return;
        }
        Direction facing = (Direction)state.getValue(FACING);
        double forward = (random.nextDouble() - 0.5) * 1.7;
        double sideways = (random.nextBoolean() ? 1.0 : -1.0) * (0.58 + random.nextDouble() * 0.22);
        double x = (double)pos.getX() + 0.5 + (double)facing.getStepX() * forward - (double)facing.getStepZ() * sideways;
        double y = (double)pos.getY() + 0.32 + random.nextDouble() * 0.48;
        double z = (double)pos.getZ() + 0.5 + (double)facing.getStepZ() * forward + (double)facing.getStepX() * sideways;
        double outwardX = (double)(-facing.getStepZ()) * Math.signum(sideways);
        double outwardZ = (double)facing.getStepX() * Math.signum(sideways);
        double drift = (random.nextDouble() - 0.5) * 0.012;
        level.addParticle((ParticleOptions)Asterion.FLY, x, y, z, outwardX * 0.026 + (double)facing.getStepX() * drift, 0.012 + random.nextDouble() * 0.012, outwardZ * 0.026 + (double)facing.getStepZ() * drift);
    }

    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SkeletonBlockEntity(pos, state);
    }
}

