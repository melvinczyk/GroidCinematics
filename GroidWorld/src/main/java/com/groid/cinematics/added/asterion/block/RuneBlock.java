package com.groid.cinematics.added.asterion.block;

import com.mojang.serialization.MapCodec;
import com.groid.cinematics.added.asterion.Asterion;
import com.groid.cinematics.added.asterion.block.RuneBlockEntity;
import com.groid.cinematics.added.asterion.block.WaterloggedDecoration;
import com.groid.cinematics.added.asterion.port.compat.InteractionCompat;
import com.groid.cinematics.added.asterion.port.legacy.ItemInteractionResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import javax.annotation.Nullable;

public final class RuneBlock
extends BaseEntityBlock
implements WaterloggedDecoration {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final IntegerProperty COLUMN = IntegerProperty.create((String)"column", (int)0, (int)2);
    public static final IntegerProperty ROW = IntegerProperty.create((String)"row", (int)0, (int)2);
    private final int runeIndex;

    public int runeIndex() {
        return this.runeIndex;
    }

    public RuneBlock(int runeIndex, BlockBehaviour.Properties properties) {
        super(properties);
        this.runeIndex = runeIndex;
        this.registerDefaultState((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH)).setValue((Property)POWERED, Boolean.valueOf(false))).setValue((Property)COLUMN, Integer.valueOf(1))).setValue((Property)ROW, Integer.valueOf(0)).setValue((Property)BlockStateProperties.WATERLOGGED, Boolean.valueOf(false)));
    }

    protected MapCodec<? extends BaseEntityBlock> codec() {
        return MapCodec.unit(this);
    }

    public static boolean isRoot(BlockState state) {
        return (Integer)state.getValue((Property)COLUMN) == 1 && (Integer)state.getValue((Property)ROW) == 0;
    }

    public static BlockPos root(BlockPos pos, BlockState state) {
        return pos.relative(((Direction)state.getValue(FACING)).getClockWise(), 1 - (Integer)state.getValue((Property)COLUMN)).below(((Integer)state.getValue((Property)ROW)).intValue());
    }

    public static BlockPos part(BlockPos root, Direction facing, int column, int row) {
        return root.relative(facing.getClockWise(), column - 1).above(row);
    }

    @Override
    public net.minecraft.world.level.material.FluidState getFluidState(BlockState state) {
        return state.getValue(BlockStateProperties.WATERLOGGED) ? net.minecraft.world.level.material.Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(new Property[]{FACING, POWERED, COLUMN, ROW, BlockStateProperties.WATERLOGGED});          // GROID: the port left waterlogged out; placing one crashed
    }

    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos root = context.getClickedPos();
        Direction facing = context.getClickedFace().getAxis().isHorizontal() ? context.getClickedFace() : context.getHorizontalDirection().getOpposite();
        for (int column = 0; column < 3; ++column) {
            for (int row = 0; row < 3; ++row) {
                BlockPos pos = RuneBlock.part(root, facing, column, row);
                if (!level.isOutsideBuildHeight(pos) && level.getWorldBorder().isWithinBounds(pos) && level.getBlockState(pos).canBeReplaced(context)) continue;
                return null;
            }
        }
        return (BlockState)this.defaultBlockState().setValue(FACING, facing);
    }

    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        if (!level.isClientSide()) {
            this.place(level, pos, (Direction)state.getValue(FACING));
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof RuneBlockEntity) {
                RuneBlockEntity rune = (RuneBlockEntity)blockEntity;
                rune.setWorldGenerated(false);
            }
        }
    }

    public void place(Level level, BlockPos root, Direction facing) {
        BlockState base = (BlockState)this.defaultBlockState().setValue(FACING, facing);
        level.setBlock(root, WaterloggedDecoration.retain(base, level.getFluidState(root)), 3);
        for (int column = 0; column < 3; ++column) {
            for (int row = 0; row < 3; ++row) {
                if (column == 1 && row == 0) continue;
                BlockPos pos = RuneBlock.part(root, facing, column, row);
                level.setBlock(pos, WaterloggedDecoration.retain((BlockState)((BlockState)base.setValue((Property)COLUMN, Integer.valueOf(column))).setValue((Property)ROW, Integer.valueOf(row)), level.getFluidState(pos)), 3);
            }
        }
    }

    public static void setPowered(Level level, BlockPos root, Direction facing, boolean powered) {
        BlockState state;
        BlockPos pos;
        int row;
        int column;
        for (column = 0; column < 3; ++column) {
            for (row = 0; row < 3; ++row) {
                pos = RuneBlock.part(root, facing, column, row);
                state = level.getBlockState(pos);
                if (!(state.getBlock() instanceof RuneBlock) || !RuneBlock.root(pos, state).equals(root)) continue;
                level.setBlock(pos, (BlockState)state.setValue((Property)POWERED, Boolean.valueOf(powered)), 2);
            }
        }
        for (column = 0; column < 3; ++column) {
            for (row = 0; row < 3; ++row) {
                pos = RuneBlock.part(root, facing, column, row);
                state = level.getBlockState(pos);
                level.updateNeighborsAt(pos, state.getBlock());
                for (Direction side : Direction.values()) {
                    level.updateNeighborsAt(pos.relative(side), state.getBlock());
                }
            }
        }
    }

    public static void removeRune(Level level, BlockPos root, Direction facing) {
        BlockState state;
        BlockPos pos;
        int row;
        int column;
        for (column = 0; column < 3; ++column) {
            for (row = 0; row < 3; ++row) {
                pos = RuneBlock.part(root, facing, column, row);
                state = level.getBlockState(pos);
                if (!(state.getBlock() instanceof RuneBlock) || !RuneBlock.root(pos, state).equals(root)) continue;
                level.setBlock(pos, state.getFluidState().createLegacyBlock(), 2);
            }
        }
        for (column = 0; column < 3; ++column) {
            for (row = 0; row < 3; ++row) {
                pos = RuneBlock.part(root, facing, column, row);
                state = level.getBlockState(pos);
                level.updateNeighborsAt(pos, state.getBlock());
                for (Direction side : Direction.values()) {
                    level.updateNeighborsAt(pos.relative(side), state.getBlock());
                }
            }
        }
    }

    private InteractionResult interact(Level level, BlockPos pos, BlockState state, Player player, ItemStack held) {
        BlockEntity blockEntity = level.getBlockEntity(RuneBlock.root(pos, state));
        if (blockEntity instanceof RuneBlockEntity) {
            RuneBlockEntity rune = (RuneBlockEntity)blockEntity;
            if (!level.isClientSide()) {
                rune.interact(player, held);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    protected ItemInteractionResult useItemOn(ItemStack held, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        return InteractionCompat.item(this.interact(level, pos, state, player, held));
    }

    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return this.interact(level, pos, state, player, ItemStack.EMPTY);
    }

    public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighbor) {
        BlockPos anchorPos = RuneBlock.root(pos, state);
        boolean anchorLoaded = level.hasChunk(anchorPos.getX() >> 4, anchorPos.getZ() >> 4);
        BlockState anchor = anchorLoaded ? level.getBlockState(anchorPos) : state;
        level.scheduleTick(anchorLoaded && anchor.is((Block)this) && RuneBlock.isRoot(anchor) ? anchorPos : pos, (Block)this, 1);
        return state;
    }

    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int row;
        int column;
        BlockPos root = RuneBlock.root(pos, state);
        if (!level.isLoaded(root)) {
            return;
        }
        if (!(level.getBlockEntity(root) instanceof RuneBlockEntity)) {
            RuneBlock.removeRune((Level)level, root, (Direction)state.getValue(FACING));
            return;
        }
        Direction facing = (Direction)state.getValue(FACING);
        for (column = 0; column < 3; ++column) {
            for (row = 0; row < 3; ++row) {
                if (level.isLoaded(RuneBlock.part(root, facing, column, row))) continue;
                return;
            }
        }
        for (column = 0; column < 3; ++column) {
            for (row = 0; row < 3; ++row) {
                BlockPos part = RuneBlock.part(root, facing, column, row);
                BlockState other = level.getBlockState(part);
                if (other.is((Block)this) && RuneBlock.root(part, other).equals(root)) continue;
                RuneBlock.removeRune((Level)level, root, facing);
                return;
            }
        }
    }

    public BlockState rotate(BlockState state, Rotation rotation) {
        return (BlockState)state.setValue(FACING, rotation.rotate((Direction)state.getValue(FACING)));
    }

    public BlockState mirror(BlockState state, Mirror mirror) {
        return mirror == Mirror.NONE ? state : (BlockState)((BlockState)state.setValue(FACING, mirror.mirror((Direction)state.getValue(FACING)))).setValue((Property)COLUMN, Integer.valueOf(2 - (Integer)state.getValue((Property)COLUMN)));
    }

    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide()) {
            if (!player.isCreative()) {
                RuneBlock.popResource((Level)level, (BlockPos)pos, (ItemStack)new ItemStack((ItemLike)this));
            }
            RuneBlock.removeRune(level, RuneBlock.root(pos, state), (Direction)state.getValue(FACING));
        }
        super.playerWillDestroy(level, pos, state, player);
    }

    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch ((Direction)state.getValue(FACING)) {
            case SOUTH -> RuneBlock.box((double)0.0, (double)0.0, (double)0.0, (double)16.0, (double)16.0, (double)2.0);
            case EAST -> RuneBlock.box((double)0.0, (double)0.0, (double)0.0, (double)2.0, (double)16.0, (double)16.0);
            case WEST -> RuneBlock.box((double)14.0, (double)0.0, (double)0.0, (double)16.0, (double)16.0, (double)16.0);
            default -> RuneBlock.box((double)0.0, (double)0.0, (double)14.0, (double)16.0, (double)16.0, (double)16.0);
        };
    }

    public boolean isSignalSource(BlockState state) {
        return true;
    }

    public int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return (Boolean)state.getValue((Property)POWERED) != false ? 15 : 0;
    }

    public int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction side) {
        return this.getSignal(state, level, pos, side);
    }

    public VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
        return Shapes.empty();
    }

    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return RuneBlock.isRoot(state) ? new RuneBlockEntity(pos, state) : null;
    }

    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return RuneBlock.isRoot(state) ? RuneBlock.createTickerHelper(type, Asterion.RUNE_BLOCK_ENTITY, RuneBlockEntity::tick) : null;
    }

    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemInteractionResult result = this.useItemOn(player.getItemInHand(hand), state, level, pos, player, hand, hit);
        if (result != ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION) {
            return result.result();
        }
        return this.useWithoutItem(state, level, pos, player, hit);
    }
}

