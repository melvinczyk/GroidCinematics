package com.groid.cinematics.added.asterion.block;

import com.mojang.serialization.MapCodec;
import com.groid.cinematics.added.asterion.Asterion;
import com.groid.cinematics.added.asterion.block.LabyrinthVineBlockEntity;
import com.groid.cinematics.added.asterion.block.WaterloggedDecoration;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import javax.annotation.Nullable;

public final class LabyrinthVineBlock
extends BaseEntityBlock
implements WaterloggedDecoration {
    public static final EnumProperty<Direction> FACING = EnumProperty.create((String)"facing", Direction.class, direction -> direction.getAxis() == Direction.Axis.Y);
    private static final VoxelShape SHAPE = LabyrinthVineBlock.box((double)5.0, (double)0.0, (double)5.0, (double)11.0, (double)16.0, (double)11.0);
    public static final BooleanProperty END = BooleanProperty.create((String)"end");

    public LabyrinthVineBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue((Property)BlockStateProperties.WATERLOGGED, Boolean.valueOf(false))).setValue(FACING, Direction.DOWN)).setValue((Property)END, Boolean.valueOf(true)));
    }

    protected MapCodec<? extends BaseEntityBlock> codec() {
        return MapCodec.unit(this);
    }

    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction clicked = context.getClickedFace();
        Direction direction = clicked.getAxis() == Direction.Axis.Y ? clicked : Direction.DOWN;
        return (BlockState)((BlockState)this.defaultBlockState().setValue(FACING, direction)).setValue((Property)END, Boolean.valueOf(true));
    }

    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        Direction supportDirection = ((Direction)state.getValue(FACING)).getOpposite();
        if (direction == supportDirection && !this.canSurvive(state, (LevelReader)level, pos)) {
            return state.getFluidState().createLegacyBlock();
        }
        Direction growth = (Direction)state.getValue(FACING);
        if (direction != growth) {
            return state;
        }
        BlockState child = neighborState;
        boolean hasChild = child.is((Block)Asterion.LABYRINTH_VINE) && child.getValue(FACING) == growth;
        return (BlockState)state.setValue((Property)END, Boolean.valueOf(!hasChild));
    }

    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        Direction growthDirection = (Direction)state.getValue(FACING);
        BlockPos supportPos = pos.relative(growthDirection.getOpposite());
        BlockState support = level.getBlockState(supportPos);
        return support.is((Block)Asterion.LABYRINTH_VINE) || Block.canSupportCenter((LevelReader)level, (BlockPos)supportPos, (Direction)growthDirection);
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(new Property[]{FACING, END, BlockStateProperties.WATERLOGGED});
    }

    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!((Boolean)state.getValue((Property)END)).booleanValue() || random.nextInt(20) != 0) {
            return;
        }
        Direction facing = (Direction)state.getValue(FACING);
        double x = (double)pos.getX() + 0.5 + (double)facing.getStepX() * 0.34 + (random.nextDouble() - 0.5) * 0.5;
        double y = (double)pos.getY() + 0.5 + (double)facing.getStepY() * 0.34 + (random.nextDouble() - 0.5) * 0.5;
        double z = (double)pos.getZ() + 0.5 + (double)facing.getStepZ() * 0.34 + (random.nextDouble() - 0.5) * 0.5;
        level.addParticle((ParticleOptions)Asterion.FIREFLY, x, y, z, (random.nextDouble() - 0.5) * 0.018, (random.nextDouble() - 0.35) * 0.014, (random.nextDouble() - 0.5) * 0.018);
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LabyrinthVineBlockEntity(pos, state);
    }
}

