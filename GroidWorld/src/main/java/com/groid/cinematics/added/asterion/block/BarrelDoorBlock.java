package com.groid.cinematics.added.asterion.block;

import com.mojang.serialization.MapCodec;
import com.groid.cinematics.added.asterion.Asterion;
import com.groid.cinematics.added.asterion.block.BarrelDoorBlockEntity;
import com.groid.cinematics.added.asterion.block.WaterloggedDecoration;
import com.groid.cinematics.added.asterion.port.compat.InteractionCompat;
import com.groid.cinematics.added.asterion.port.legacy.ItemInteractionResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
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
import net.minecraft.world.level.block.LiquidBlock;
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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import javax.annotation.Nullable;

public final class BarrelDoorBlock
extends BaseEntityBlock
implements WaterloggedDecoration {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    public static final BooleanProperty CURSED_LOCKED = BooleanProperty.create((String)"cursed_locked");
    public static final IntegerProperty COLUMN = IntegerProperty.create((String)"column", (int)0, (int)3);
    public static final BooleanProperty WING = BooleanProperty.create((String)"wing");
    public static final IntegerProperty ROW = IntegerProperty.create((String)"row", (int)0, (int)3);

    public BarrelDoorBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue((Property)BlockStateProperties.WATERLOGGED, Boolean.valueOf(false))).setValue(FACING, Direction.NORTH)).setValue((Property)OPEN, Boolean.valueOf(false))).setValue((Property)CURSED_LOCKED, Boolean.valueOf(false))).setValue((Property)WING, Boolean.valueOf(false))).setValue((Property)COLUMN, Integer.valueOf(1))).setValue((Property)ROW, Integer.valueOf(0)));
    }

    protected MapCodec<? extends BaseEntityBlock> codec() {
        return MapCodec.unit(this);
    }

    public static boolean isRoot(BlockState state) {
        return (Boolean)state.getValue((Property)WING) == false && (Integer)state.getValue((Property)COLUMN) == 1 && (Integer)state.getValue((Property)ROW) == 0;
    }

    public static BlockPos root(BlockPos pos, BlockState state) {
        Direction facing = (Direction)state.getValue(FACING);
        return (Boolean)state.getValue((Property)WING) != false ? pos.relative(facing.getClockWise(), -1).relative(facing, ((Integer)state.getValue((Property)COLUMN)).intValue()).below(((Integer)state.getValue((Property)ROW)).intValue()) : pos.relative(facing.getClockWise(), 1 - (Integer)state.getValue((Property)COLUMN)).below(((Integer)state.getValue((Property)ROW)).intValue());
    }

    public static BlockPos part(BlockPos root, Direction facing, int column, int row) {
        return root.relative(facing.getClockWise(), column - 1).above(row);
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(new Property[]{FACING, OPEN, CURSED_LOCKED, COLUMN, ROW, WING, BlockStateProperties.WATERLOGGED});
    }

    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        int column;
        Level level = context.getLevel();
        BlockPos root = context.getClickedPos();
        Direction facing = context.getHorizontalDirection().getOpposite();
        for (column = 0; column < 3; ++column) {
            for (int row = 0; row < 4; ++row) {
                BlockPos pos = BarrelDoorBlock.part(root, facing, column, row);
                if (!level.isOutsideBuildHeight(pos) && level.getWorldBorder().isWithinBounds(pos) && level.getBlockState(pos).canBeReplaced(context)) continue;
                return null;
            }
        }
        for (column = 0; column < 3; ++column) {
            if (level.getBlockState(BarrelDoorBlock.part(root, facing, column, 0).below()).isFaceSturdy((BlockGetter)level, BarrelDoorBlock.part(root, facing, column, 0).below(), Direction.UP)) continue;
            return null;
        }
        return (BlockState)this.defaultBlockState().setValue(FACING, facing);
    }

    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        if (!level.isClientSide()) {
            BarrelDoorBlock.place(level, pos, (Direction)state.getValue(FACING));
        }
    }

    public static void place(Level level, BlockPos root, Direction facing) {
        BlockState base = (BlockState)Asterion.BARREL_DOOR.defaultBlockState().setValue(FACING, facing);
        level.setBlock(root, WaterloggedDecoration.retain(base, level.getFluidState(root)), 2);
        for (int column = 0; column < 3; ++column) {
            for (int row = 0; row < 4; ++row) {
                if (column == 1 && row == 0) continue;
                BlockPos part = BarrelDoorBlock.part(root, facing, column, row);
                level.setBlock(part, WaterloggedDecoration.retain((BlockState)((BlockState)base.setValue((Property)COLUMN, Integer.valueOf(column))).setValue((Property)ROW, Integer.valueOf(row)), level.getFluidState(part)), 2);
            }
        }
    }

    private static BlockPos wing(BlockPos root, Direction facing, int depth, int row) {
        return root.relative(facing.getClockWise()).relative(facing.getOpposite(), depth).above(row);
    }

    public static boolean prepareSwing(Level level, BlockPos root, Direction facing) {
        for (int depth = 1; depth <= 3; ++depth) {
            for (int row = 0; row < 4; ++row) {
                BlockPos pos = BarrelDoorBlock.wing(root, facing, depth, row);
                if (level.isLoaded(pos) && level.getWorldBorder().isWithinBounds(pos)) continue;
                return false;
            }
        }
        BlockState base = (BlockState)((BlockState)((BlockState)Asterion.BARREL_DOOR.defaultBlockState().setValue(FACING, facing)).setValue((Property)OPEN, Boolean.valueOf(true))).setValue((Property)WING, Boolean.valueOf(true));
        for (int depth = 1; depth <= 3; ++depth) {
            for (int row = 0; row < 4; ++row) {
                BlockPos part = BarrelDoorBlock.wing(root, facing, depth, row);
                BlockState existing = level.getBlockState(part);
                if (!existing.isAir() && (!existing.is(Asterion.BARREL_DOOR) || !BarrelDoorBlock.root(part, existing).equals(root) && !(existing.getBlock() instanceof LiquidBlock) || !level.getEntities((Entity)null, new AABB(part), entity -> entity.isAlive() && !entity.isSpectator()).isEmpty())) continue;
                level.setBlock(part, WaterloggedDecoration.retain((BlockState)((BlockState)base.setValue((Property)COLUMN, Integer.valueOf(depth))).setValue((Property)ROW, Integer.valueOf(row)), level.getFluidState(part)), 2);
            }
        }
        return true;
    }

    private static void removeWing(Level level, BlockPos root, Direction facing) {
        for (int depth = 1; depth <= 3; ++depth) {
            for (int row = 0; row < 4; ++row) {
                BlockState state;
                BlockPos pos = BarrelDoorBlock.wing(root, facing, depth, row);
                if (!level.isLoaded(pos) || !(state = level.getBlockState(pos)).is(Asterion.BARREL_DOOR) || !((Boolean)state.getValue((Property)WING)).booleanValue() || !BarrelDoorBlock.root(pos, state).equals(root)) continue;
                level.setBlock(pos, state.getFluidState().createLegacyBlock(), 2);
            }
        }
    }

    public static void setOpen(Level level, BlockPos root, Direction facing, boolean open) {
        if (!open) {
            BarrelDoorBlock.removeWing(level, root, facing);
        }
        for (int column = 0; column < 3; ++column) {
            for (int row = 0; row < 4; ++row) {
                BlockPos pos = BarrelDoorBlock.part(root, facing, column, row);
                BlockState state = level.getBlockState(pos);
                if (!state.is(Asterion.BARREL_DOOR) || !BarrelDoorBlock.root(pos, state).equals(root)) continue;
                level.setBlock(pos, (BlockState)state.setValue((Property)OPEN, Boolean.valueOf(open)), 2);
            }
        }
    }

    public static void removeDoor(Level level, BlockPos root, Direction facing) {
        BarrelDoorBlock.removeWing(level, root, facing);
        for (int column = 0; column < 3; ++column) {
            for (int row = 0; row < 4; ++row) {
                BlockPos pos = BarrelDoorBlock.part(root, facing, column, row);
                BlockState state = level.getBlockState(pos);
                if (!state.is(Asterion.BARREL_DOOR) || !BarrelDoorBlock.root(pos, state).equals(root)) continue;
                level.setBlock(pos, state.getFluidState().createLegacyBlock(), 2);
            }
        }
    }

    private InteractionResult interact(Level level, BlockPos pos, BlockState state, Player player, ItemStack held) {
        BlockEntity blockEntity = level.getBlockEntity(BarrelDoorBlock.root(pos, state));
        if (blockEntity instanceof BarrelDoorBlockEntity) {
            BarrelDoorBlockEntity door = (BarrelDoorBlockEntity)blockEntity;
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
        BlockPos root = BarrelDoorBlock.root(pos, state);
        if (!level.isLoaded(root)) {
            return;
        }
        if (!(level.getBlockEntity(root) instanceof BarrelDoorBlockEntity)) {
            BarrelDoorBlock.removeDoor((Level)level, root, (Direction)state.getValue(FACING));
            return;
        }
        Direction facing = (Direction)state.getValue(FACING);
        for (column = 0; column < 3; ++column) {
            for (row = 0; row < 4; ++row) {
                if (level.isLoaded(BarrelDoorBlock.part(root, facing, column, row))) continue;
                return;
            }
        }
        for (column = 0; column < 3; ++column) {
            for (row = 0; row < 4; ++row) {
                BlockPos part = BarrelDoorBlock.part(root, facing, column, row);
                BlockState other = level.getBlockState(part);
                if (other.is((Block)this) && BarrelDoorBlock.root(part, other).equals(root)) continue;
                BarrelDoorBlock.removeDoor((Level)level, root, facing);
                return;
            }
        }
    }

    public BlockState rotate(BlockState state, Rotation rotation) {
        return (BlockState)state.setValue(FACING, rotation.rotate((Direction)state.getValue(FACING)));
    }

    public BlockState mirror(BlockState state, Mirror mirror) {
        return mirror == Mirror.NONE ? state : (BlockState)((BlockState)state.setValue(FACING, mirror.mirror((Direction)state.getValue(FACING)))).setValue((Property)COLUMN, ((Boolean)state.getValue((Property)WING) != false ? (Integer)state.getValue((Property)COLUMN) : Integer.valueOf(2 - (Integer)state.getValue((Property)COLUMN))));
    }

    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide()) {
            if (!player.isCreative()) {
                BarrelDoorBlock.popResource((Level)level, (BlockPos)pos, (ItemStack)new ItemStack((ItemLike)Asterion.BARREL_DOOR));
            }
            BarrelDoorBlock.removeDoor(level, BarrelDoorBlock.root(pos, state), (Direction)state.getValue(FACING));
        }
        super.playerWillDestroy(level, pos, state, player);
    }

    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        if (!((Boolean)state.getValue((Property)OPEN)).booleanValue()) {
            return ((Direction)state.getValue(FACING)).getAxis() == Direction.Axis.Z ? BarrelDoorBlock.box((double)0.0, (double)0.0, (double)5.0, (double)16.0, (double)16.0, (double)11.0) : BarrelDoorBlock.box((double)5.0, (double)0.0, (double)0.0, (double)11.0, (double)16.0, (double)16.0);
        }
        if (!((Boolean)state.getValue((Property)WING)).booleanValue() && (Integer)state.getValue((Property)COLUMN) != 2) {
            return Shapes.empty();
        }
        double z0 = (Boolean)state.getValue((Property)WING) != false ? 0.0 : 5.0;
        double z1 = (Boolean)state.getValue((Property)WING) != false && (Integer)state.getValue((Property)COLUMN) == 3 ? 5.0 : 16.0;
        return switch ((Direction)state.getValue(FACING)) {
            case SOUTH -> BarrelDoorBlock.box((double)0.0, (double)0.0, (double)(16.0 - z1), (double)6.0, (double)16.0, (double)(16.0 - z0));
            case WEST -> BarrelDoorBlock.box((double)z0, (double)0.0, (double)0.0, (double)z1, (double)16.0, (double)6.0);
            case EAST -> BarrelDoorBlock.box((double)(16.0 - z1), (double)0.0, (double)10.0, (double)(16.0 - z0), (double)16.0, (double)16.0);
            default -> BarrelDoorBlock.box((double)10.0, (double)0.0, (double)z0, (double)16.0, (double)16.0, (double)z1);
        };
    }

    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return this.getShape(state, level, pos, context);
    }

    public VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
        return Shapes.empty();
    }

    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BarrelDoorBlockEntity(pos, state);
    }

    public static void setCursedLocked(Level level, BlockPos root, Direction facing, boolean locked) {
        for (int column = 0; column < 3; ++column) {
            for (int row = 0; row < 4; ++row) {
                BlockPos pos = BarrelDoorBlock.part(root, facing, column, row);
                BlockState state = level.getBlockState(pos);
                if (!state.is(Asterion.BARREL_DOOR) || ((Boolean)state.getValue((Property)WING)).booleanValue() || !BarrelDoorBlock.root(pos, state).equals(root)) continue;
                level.setBlock(pos, (BlockState)state.setValue((Property)CURSED_LOCKED, Boolean.valueOf(locked)), 2);
            }
        }
    }

    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return BarrelDoorBlock.isRoot(state) ? BarrelDoorBlock.createTickerHelper(type, Asterion.BARREL_DOOR_BLOCK_ENTITY, BarrelDoorBlockEntity::tick) : null;
    }

    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemInteractionResult result = this.useItemOn(player.getItemInHand(hand), state, level, pos, player, hand, hit);
        if (result != ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION) {
            return result.result();
        }
        return this.useWithoutItem(state, level, pos, player, hit);
    }
}

