package com.groid.cinematics.added.asterion.block;

import com.mojang.serialization.MapCodec;
import com.groid.cinematics.added.asterion.block.GreekFireTorchBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import javax.annotation.Nullable;

public final class GreekFireTorchBlock
extends BaseEntityBlock
implements SimpleWaterloggedBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty TOP = BooleanProperty.create((String)"top");
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final IntegerProperty RELIGHT = IntegerProperty.create((String)"relight", (int)0, (int)10);
    public final boolean wall;
    public final FireColor fireColor;
    private static final double[][] WALL_BOXES = new double[][]{{6.0, 1.0, 13.0, 10.0, 9.0, 16.0}, {6.0, 5.0, 10.0, 10.0, 11.0, 14.0}, {6.0, 9.0, 7.0, 10.0, 16.0, 11.0}, {6.0, 14.0, 4.0, 10.0, 20.0, 8.0}, {3.0, 18.0, 1.0, 13.0, 22.0, 10.0}};
    private static final VoxelShape[] WALL_SHAPES = new VoxelShape[]{GreekFireTorchBlock.wallShape(0), GreekFireTorchBlock.wallShape(1), GreekFireTorchBlock.wallShape(2), GreekFireTorchBlock.wallShape(3)};

    public GreekFireTorchBlock(BlockBehaviour.Properties properties, boolean wall, FireColor fireColor) {
        super(properties);
        this.wall = wall;
        this.fireColor = fireColor;
        this.registerDefaultState((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH)).setValue((Property)TOP, Boolean.valueOf(true))).setValue((Property)LIT, Boolean.valueOf(true))).setValue((Property)WATERLOGGED, Boolean.valueOf(false))).setValue((Property)RELIGHT, Integer.valueOf(0)));
    }

    protected MapCodec<? extends BaseEntityBlock> codec() {
        return MapCodec.unit(this);
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(new Property[]{FACING, TOP, LIT, WATERLOGGED, RELIGHT});
    }

    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction face = context.getClickedFace();
        if (this.wall) {
            if (!face.getAxis().isHorizontal()) {
                return null;
            }
            BlockPos pos = context.getClickedPos();
            boolean wet = context.getLevel().getFluidState(pos).getType() == Fluids.WATER;
            BlockState state = (BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(FACING, face)).setValue((Property)WATERLOGGED, Boolean.valueOf(wet))).setValue((Property)LIT, Boolean.valueOf(!wet));
            return this.canSurvive(state, (LevelReader)context.getLevel(), pos) && context.getLevel().getBlockState(pos.above()).canBeReplaced(context) ? state : null;
        }
        if (face != Direction.UP) {
            return null;
        }
        BlockPos pos = context.getClickedPos();
        boolean wet = context.getLevel().getFluidState(pos).getType() == Fluids.WATER;
        BlockState state = (BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue((Property)TOP, Boolean.valueOf(context.getLevel().getBlockState(pos.above()).getBlock() != this))).setValue((Property)WATERLOGGED, Boolean.valueOf(wet))).setValue((Property)LIT, Boolean.valueOf(!wet));
        return this.canSurvive(state, (LevelReader)context.getLevel(), context.getClickedPos()) ? state : null;
    }

    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (this.wall) {
            Direction support = ((Direction)state.getValue(FACING)).getOpposite();
            BlockPos supportPos = pos.relative(support);
            return level.getBlockState(supportPos).isFaceSturdy((BlockGetter)level, supportPos, (Direction)state.getValue(FACING));
        }
        BlockPos below = pos.below();
        return level.getBlockState(below).getBlock() == this || Block.canSupportCenter((LevelReader)level, (BlockPos)below, (Direction)Direction.UP);
    }

    public BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (((Boolean)state.getValue((Property)WATERLOGGED)).booleanValue()) {
            level.scheduleTick(pos, (Fluid)Fluids.WATER, Fluids.WATER.getTickDelay((LevelReader)level));
        }
        if (!this.canSurvive(state, (LevelReader)level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        if (!this.wall && direction == Direction.UP) {
            return (BlockState)state.setValue((Property)TOP, Boolean.valueOf(neighbor.getBlock() != this));
        }
        return state;
    }

    public FluidState getFluidState(BlockState state) {
        return (Boolean)state.getValue((Property)WATERLOGGED) != false ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    public boolean placeLiquid(LevelAccessor level, BlockPos pos, BlockState state, FluidState fluid) {
        if (!SimpleWaterloggedBlock.super.placeLiquid(level, pos, state, fluid)) {
            return false;
        }
        BlockState wet = level.getBlockState(pos);
        if (wet.is((Block)this)) {
            level.setBlock(pos, (BlockState)((BlockState)wet.setValue((Property)LIT, Boolean.valueOf(false))).setValue((Property)RELIGHT, Integer.valueOf(0)), 3);
        }
        return true;
    }

    public ItemStack pickupBlock(LevelAccessor level, BlockPos pos, BlockState state) {
        ItemStack result = SimpleWaterloggedBlock.super.pickupBlock(level, pos, state);
        if (!result.isEmpty() && level instanceof ServerLevel) {
            ServerLevel server = (ServerLevel)level;
            BlockState dry = server.getBlockState(pos);
            if (dry.is((Block)this)) {
                server.setBlock(pos, (BlockState)((BlockState)dry.setValue((Property)LIT, Boolean.valueOf(false))).setValue((Property)RELIGHT, Integer.valueOf(10)), 3);
            }
            server.scheduleTick(pos, (Block)this, 20);
        }
        return result;
    }

    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (((Boolean)state.getValue((Property)WATERLOGGED)).booleanValue() || ((Boolean)state.getValue((Property)LIT)).booleanValue()) {
            return;
        }
        int remaining = (Integer)state.getValue((Property)RELIGHT);
        if (remaining <= 1) {
            level.setBlock(pos, (BlockState)((BlockState)state.setValue((Property)LIT, Boolean.valueOf(true))).setValue((Property)RELIGHT, Integer.valueOf(0)), 3);
            return;
        }
        level.setBlock(pos, (BlockState)state.setValue((Property)RELIGHT, Integer.valueOf(remaining - 1)), 2);
        level.scheduleTick(pos, (Block)this, 20);
    }

    public BlockState rotate(BlockState state, Rotation rotation) {
        return (BlockState)state.setValue(FACING, rotation.rotate((Direction)state.getValue(FACING)));
    }

    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation((Direction)state.getValue(FACING)));
    }

    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (!this.wall) {
            return (Boolean)state.getValue((Property)TOP) != false ? GreekFireTorchBlock.box((double)1.0, (double)0.0, (double)1.0, (double)15.0, (double)16.0, (double)15.0) : GreekFireTorchBlock.box((double)6.0, (double)0.0, (double)6.0, (double)10.0, (double)16.0, (double)10.0);
        }
        return switch ((Direction)state.getValue(FACING)) {
            case EAST -> WALL_SHAPES[1];
            case SOUTH -> WALL_SHAPES[2];
            case WEST -> WALL_SHAPES[3];
            default -> WALL_SHAPES[0];
        };
    }

    private static VoxelShape wallShape(int turns) {
        VoxelShape[] boxes = new VoxelShape[WALL_BOXES.length];
        for (int index = 0; index < WALL_BOXES.length; ++index) {
            double[] source = WALL_BOXES[index];
            double minX = source[0];
            double minZ = source[2];
            double maxX = source[3];
            double maxZ = source[5];
            for (int turn = 0; turn < turns; ++turn) {
                double rotatedMinX = 16.0 - maxZ;
                double rotatedMinZ = minX;
                double rotatedMaxX = 16.0 - minZ;
                double rotatedMaxZ = maxX;
                minX = rotatedMinX;
                minZ = rotatedMinZ;
                maxX = rotatedMaxX;
                maxZ = rotatedMaxZ;
            }
            boxes[index] = GreekFireTorchBlock.box((double)minX, (double)source[1], (double)minZ, (double)maxX, (double)source[4], (double)maxZ);
        }
        return Shapes.or((VoxelShape)boxes[0], (VoxelShape[])new VoxelShape[]{boxes[1], boxes[2], boxes[3], boxes[4]});
    }

    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GreekFireTorchBlockEntity(pos, state);
    }

    public static enum FireColor {
        GREEK("torch_greek_fire", 0.18f, 1.0f, 0.3f),
        RED("torch_red_fire", 1.0f, 0.12f, 0.06f),
        ORANGE("torch_orange_fire", 1.0f, 0.46f, 0.08f);

        public final String texture;
        public final float red;
        public final float green;
        public final float blue;

        private FireColor(String texture, float red, float green, float blue) {
            this.texture = texture;
            this.red = red;
            this.green = green;
            this.blue = blue;
        }
    }
}

