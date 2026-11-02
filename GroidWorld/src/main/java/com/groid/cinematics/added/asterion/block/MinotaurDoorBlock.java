package com.groid.cinematics.added.asterion.block;

import com.mojang.serialization.MapCodec;
import com.groid.cinematics.added.asterion.Asterion;
import com.groid.cinematics.added.asterion.block.MinotaurDoorBlockEntity;
import com.groid.cinematics.added.asterion.port.compat.InteractionCompat;
import com.groid.cinematics.added.asterion.port.legacy.ItemInteractionResult;
import com.groid.cinematics.added.asterion.worldgen.MinotaurArenaEntrances;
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
import net.minecraft.world.level.block.Blocks;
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

public final class MinotaurDoorBlock
extends BaseEntityBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    public static final IntegerProperty COLUMN = IntegerProperty.create((String)"column", (int)0, (int)6);
    public static final IntegerProperty ROW = IntegerProperty.create((String)"row", (int)0, (int)4);

    public MinotaurDoorBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH)).setValue((Property)OPEN, Boolean.valueOf(false))).setValue((Property)COLUMN, Integer.valueOf(3))).setValue((Property)ROW, Integer.valueOf(0)));
    }

    protected MapCodec<? extends BaseEntityBlock> codec() {
        return MapCodec.unit(this);
    }

    public static boolean isRoot(BlockState state) {
        return (Integer)state.getValue((Property)COLUMN) == 3 && (Integer)state.getValue((Property)ROW) == 0;
    }

    public static BlockPos root(BlockPos pos, BlockState state) {
        return pos.relative(((Direction)state.getValue(FACING)).getClockWise(), 3 - (Integer)state.getValue((Property)COLUMN)).below(((Integer)state.getValue((Property)ROW)).intValue());
    }

    public static BlockPos part(BlockPos root, Direction facing, int column, int row) {
        return root.relative(facing.getClockWise(), column - 3).above(row);
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(new Property[]{FACING, OPEN, COLUMN, ROW});
    }

    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        int column;
        Level level = context.getLevel();
        BlockPos root = context.getClickedPos();
        Direction facing = context.getHorizontalDirection().getOpposite();
        for (column = 0; column < 7; ++column) {
            for (int row = 0; row < 5; ++row) {
                BlockPos pos = MinotaurDoorBlock.part(root, facing, column, row);
                if (!level.isOutsideBuildHeight(pos) && level.getWorldBorder().isWithinBounds(pos) && level.getBlockState(pos).canBeReplaced(context)) continue;
                return null;
            }
        }
        for (column = 0; column < 7; ++column) {
            if (level.getBlockState(MinotaurDoorBlock.part(root, facing, column, 0).below()).isFaceSturdy((BlockGetter)level, MinotaurDoorBlock.part(root, facing, column, 0).below(), Direction.UP)) continue;
            return null;
        }
        return (BlockState)this.defaultBlockState().setValue(FACING, facing);
    }

    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        if (!level.isClientSide()) {
            MinotaurDoorBlock.place(level, pos, (Direction)state.getValue(FACING));
        }
    }

    public static void place(Level level, BlockPos root, Direction facing) {
        BlockState base = (BlockState)Asterion.MINOTAUR_DOOR.defaultBlockState().setValue(FACING, facing);
        level.setBlock(root, base, 2);
        for (int column = 0; column < 7; ++column) {
            for (int row = 0; row < 5; ++row) {
                if (column == 3 && row == 0) continue;
                level.setBlock(MinotaurDoorBlock.part(root, facing, column, row), (BlockState)((BlockState)base.setValue((Property)COLUMN, Integer.valueOf(column))).setValue((Property)ROW, Integer.valueOf(row)), 2);
            }
        }
    }

    public static void setOpen(Level level, BlockPos root, Direction facing, boolean open) {
        for (int column = 0; column < 7; ++column) {
            for (int row = 0; row < 5; ++row) {
                BlockPos pos = MinotaurDoorBlock.part(root, facing, column, row);
                BlockState state = level.getBlockState(pos);
                if (!state.is(Asterion.MINOTAUR_DOOR) || !MinotaurDoorBlock.root(pos, state).equals(root)) continue;
                level.setBlock(pos, (BlockState)state.setValue((Property)OPEN, Boolean.valueOf(open)), 2);
            }
        }
    }

    public static void removeDoor(Level level, BlockPos root, Direction facing) {
        for (int column = 0; column < 7; ++column) {
            for (int row = 0; row < 5; ++row) {
                BlockPos pos = MinotaurDoorBlock.part(root, facing, column, row);
                BlockState state = level.getBlockState(pos);
                if (!state.is(Asterion.MINOTAUR_DOOR) || !MinotaurDoorBlock.root(pos, state).equals(root)) continue;
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 2);
            }
        }
    }

    private InteractionResult interact(Level level, BlockPos pos, BlockState state, Player player, ItemStack held) {
        BlockEntity blockEntity = level.getBlockEntity(MinotaurDoorBlock.root(pos, state));
        if (blockEntity instanceof MinotaurDoorBlockEntity) {
            MinotaurDoorBlockEntity door = (MinotaurDoorBlockEntity)blockEntity;
            if (!level.isClientSide()) {
                door.interact(player, held);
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
        level.scheduleTick(pos, (Block)this, 1);
        return state;
    }

    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int row;
        int column;
        BlockPos root = MinotaurDoorBlock.root(pos, state);
        if (!level.isLoaded(root)) {
            return;
        }
        if (!(level.getBlockEntity(root) instanceof MinotaurDoorBlockEntity)) {
            MinotaurDoorBlock.removeDoor((Level)level, root, (Direction)state.getValue(FACING));
            return;
        }
        Direction facing = (Direction)state.getValue(FACING);
        for (column = 0; column < 7; ++column) {
            for (row = 0; row < 5; ++row) {
                if (level.isLoaded(MinotaurDoorBlock.part(root, facing, column, row))) continue;
                return;
            }
        }
        for (column = 0; column < 7; ++column) {
            for (row = 0; row < 5; ++row) {
                BlockPos part = MinotaurDoorBlock.part(root, facing, column, row);
                BlockState other = level.getBlockState(part);
                if (other.is((Block)this) && MinotaurDoorBlock.root(part, other).equals(root)) continue;
                MinotaurDoorBlock.removeDoor((Level)level, root, facing);
                return;
            }
        }
    }

    public BlockState rotate(BlockState state, Rotation rotation) {
        return (BlockState)state.setValue(FACING, rotation.rotate((Direction)state.getValue(FACING)));
    }

    public BlockState mirror(BlockState state, Mirror mirror) {
        return mirror == Mirror.NONE ? state : (BlockState)((BlockState)state.setValue(FACING, mirror.mirror((Direction)state.getValue(FACING)))).setValue((Property)COLUMN, Integer.valueOf(6 - (Integer)state.getValue((Property)COLUMN)));
    }

    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide()) {
            if (!player.isCreative()) {
                MinotaurDoorBlock.popResource((Level)level, (BlockPos)pos, (ItemStack)new ItemStack((ItemLike)Asterion.MINOTAUR_DOOR));
            }
            MinotaurDoorBlock.removeDoor(level, MinotaurDoorBlock.root(pos, state), (Direction)state.getValue(FACING));
        }
        super.playerWillDestroy(level, pos, state, player);
    }

    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        if (!player.isCreative() && player.level().dimension().equals(Asterion.ASTERION_LEVEL) && MinotaurDoorBlock.root(pos, state).equals((Object)MinotaurArenaEntrances.door((Direction)state.getValue(FACING)))) {
            return 0.0f;
        }
        return super.getDestroyProgress(state, player, level, pos);
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return ((Direction)state.getValue(FACING)).getAxis() == Direction.Axis.Z ? MinotaurDoorBlock.box((double)0.0, (double)0.0, (double)3.0, (double)16.0, (double)16.0, (double)13.0) : MinotaurDoorBlock.box((double)3.0, (double)0.0, (double)0.0, (double)13.0, (double)16.0, (double)16.0);
    }

    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return (Boolean)state.getValue((Property)OPEN) != false ? Shapes.empty() : this.getShape(state, level, pos, context);
    }

    public VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
        return Shapes.empty();
    }

    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return MinotaurDoorBlock.isRoot(state) ? new MinotaurDoorBlockEntity(pos, state) : null;
    }

    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return MinotaurDoorBlock.createTickerHelper(type, Asterion.MINOTAUR_DOOR_BLOCK_ENTITY, MinotaurDoorBlockEntity::tick);
    }

    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemInteractionResult result = this.useItemOn(player.getItemInHand(hand), state, level, pos, player, hand, hit);
        if (result != ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION) {
            return result.result();
        }
        return this.useWithoutItem(state, level, pos, player, hit);
    }
}

