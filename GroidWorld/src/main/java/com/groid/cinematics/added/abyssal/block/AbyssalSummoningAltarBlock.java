package com.groid.cinematics.added.abyssal.block;

import com.groid.cinematics.added.abyssal.block.entity.AbyssalSummoningAltarBlockEntity;
import com.groid.cinematics.added.abyssal.init.BlockEntityInit;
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
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class AbyssalSummoningAltarBlock
extends BaseEntityBlock {
    public static final BooleanProperty ACTIVE = BlockStateProperties.POWERED;
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final VoxelShape SHAPE = Shapes.or((VoxelShape)Block.box((double)1.0, (double)0.0, (double)1.0, (double)15.0, (double)2.0, (double)15.0), (VoxelShape[])new VoxelShape[]{Block.box((double)2.0, (double)2.0, (double)2.0, (double)14.0, (double)4.0, (double)14.0), Block.box((double)4.0, (double)4.0, (double)4.0, (double)12.0, (double)7.0, (double)12.0), Block.box((double)2.0, (double)4.0, (double)2.0, (double)4.0, (double)11.0, (double)4.0), Block.box((double)12.0, (double)4.0, (double)2.0, (double)14.0, (double)11.0, (double)4.0), Block.box((double)2.0, (double)4.0, (double)12.0, (double)4.0, (double)11.0, (double)14.0), Block.box((double)12.0, (double)4.0, (double)12.0, (double)14.0, (double)11.0, (double)14.0)});

    public AbyssalSummoningAltarBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue((Property)ACTIVE, (Comparable)Boolean.valueOf(false))).setValue((Property)FACING, (Comparable)Direction.NORTH));
    }

    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return (BlockState)((BlockState)this.defaultBlockState().setValue((Property)FACING, (Comparable)context.getHorizontalDirection().getOpposite())).setValue((Property)ACTIVE, (Comparable)Boolean.valueOf(false));
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(new Property[]{ACTIVE, FACING});
    }

    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        return AbyssalSummoningAltarBlock.activate(level, pos, player, player.getItemInHand(hand));
    }

    private static InteractionResult activate(Level level, BlockPos pos, Player player, ItemStack stack) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity instanceof AbyssalSummoningAltarBlockEntity) {
            AbyssalSummoningAltarBlockEntity altar = (AbyssalSummoningAltarBlockEntity)blockEntity;
            return altar.tryStartSummoning(player, stack) ? InteractionResult.sidedSuccess((boolean)level.isClientSide()) : InteractionResult.FAIL;
        }
        return InteractionResult.PASS;
    }

    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AbyssalSummoningAltarBlockEntity(pos, state);
    }

    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        if (level.isClientSide()) {
            return null;
        }
        return AbyssalSummoningAltarBlock.createTickerHelper(blockEntityType, (BlockEntityType)((BlockEntityType)BlockEntityInit.ABYSSAL_SUMMONING_ALTAR.get()), AbyssalSummoningAltarBlockEntity::serverTick);
    }
}

