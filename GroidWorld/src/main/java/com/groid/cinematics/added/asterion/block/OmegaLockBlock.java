package com.groid.cinematics.added.asterion.block;

import com.mojang.serialization.MapCodec;
import com.groid.cinematics.added.asterion.Asterion;
import com.groid.cinematics.added.asterion.block.OmegaLockBlockEntity;
import com.groid.cinematics.added.asterion.entity.MinotaurEntity;
import com.groid.cinematics.added.asterion.port.legacy.ItemInteractionResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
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
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import javax.annotation.Nullable;

public final class OmegaLockBlock
extends BaseEntityBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty UNLOCKED = BooleanProperty.create((String)"unlocked");
    private static final VoxelShape NORTH_SOUTH = OmegaLockBlock.box((double)0.0, (double)0.0, (double)5.0, (double)16.0, (double)16.0, (double)11.0);
    private static final VoxelShape EAST_WEST = OmegaLockBlock.box((double)5.0, (double)0.0, (double)0.0, (double)11.0, (double)16.0, (double)16.0);

    public OmegaLockBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH)).setValue((Property)UNLOCKED, Boolean.valueOf(false)));
    }

    protected MapCodec<? extends BaseEntityBlock> codec() {
        return MapCodec.unit(this);
    }

    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        return (BlockState)this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        OmegaLockBlockEntity lock;
        BlockEntity blockEntity;
        if (!stack.is(Asterion.OMEGA_KEY)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (((Boolean)state.getValue((Property)UNLOCKED)).booleanValue()) {
            return ItemInteractionResult.SUCCESS;
        }
        if (!level.isClientSide() && (blockEntity = level.getBlockEntity(pos)) instanceof OmegaLockBlockEntity && (lock = (OmegaLockBlockEntity)blockEntity).unlock(player) && !player.isCreative()) {
            stack.shrink(1);
        }
        return ItemInteractionResult.SUCCESS;
    }

    public RenderShape getRenderShape(BlockState state) {
        return (Boolean)state.getValue((Property)UNLOCKED) != false ? RenderShape.INVISIBLE : RenderShape.MODEL;
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return (Boolean)state.getValue((Property)UNLOCKED) != false ? Shapes.empty() : (((Direction)state.getValue(FACING)).getAxis() == Direction.Axis.Z ? NORTH_SOUTH : EAST_WEST);
    }

    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        EntityCollisionContext entityContext;
        if (context instanceof EntityCollisionContext && (entityContext = (EntityCollisionContext)context).getEntity() instanceof MinotaurEntity) {
            return Shapes.empty();
        }
        return (Boolean)state.getValue((Property)UNLOCKED) != false ? Shapes.empty() : this.getShape(state, level, pos, context);
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(new Property[]{FACING, UNLOCKED});
    }

    public BlockState rotate(BlockState state, Rotation rotation) {
        return (BlockState)state.setValue(FACING, rotation.rotate((Direction)state.getValue(FACING)));
    }

    public BlockState mirror(BlockState state, Mirror mirror) {
        return this.rotate(state, mirror.getRotation((Direction)state.getValue(FACING)));
    }

    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new OmegaLockBlockEntity(pos, state);
    }

    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() || (Boolean)state.getValue((Property)UNLOCKED) == false ? null : OmegaLockBlock.createTickerHelper(type, Asterion.OMEGA_LOCK_BLOCK_ENTITY, OmegaLockBlockEntity::tick);
    }

    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemInteractionResult result = this.useItemOn(player.getItemInHand(hand), state, level, pos, player, hand, hit);
        if (result != ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION) {
            return result.result();
        }
        return super.use(state, level, pos, player, hand, hit);
    }
}

