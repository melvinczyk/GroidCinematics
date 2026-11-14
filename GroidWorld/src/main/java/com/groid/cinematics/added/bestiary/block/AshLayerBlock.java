/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.serialization.MapCodec
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.item.context.BlockPlaceContext
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.LevelAccessor
 *  net.minecraft.world.level.LevelReader
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.Blocks
 *  net.minecraft.world.level.block.state.BlockBehaviour$Properties
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.block.state.StateDefinition$Builder
 *  net.minecraft.world.level.block.state.properties.BlockStateProperties
 *  net.minecraft.world.level.block.state.properties.IntegerProperty
 *  net.minecraft.world.level.block.state.properties.Property
 *  net.minecraft.world.phys.shapes.CollisionContext
 *  net.minecraft.world.phys.shapes.Shapes
 *  net.minecraft.world.phys.shapes.VoxelShape
 */
package com.groid.cinematics.added.bestiary.block;

import com.mojang.serialization.MapCodec;
import com.groid.cinematics.added.bestiary.block.AshBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class AshLayerBlock
extends Block {
    public static final MapCodec<AshLayerBlock> CODEC = null;
    public static final IntegerProperty LAYERS = BlockStateProperties.LAYERS;
    private static final VoxelShape[] SHAPES = new VoxelShape[9];

    public AshLayerBlock(BlockBehaviour.Properties props) {
        super(props);
        this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue((Property)LAYERS, (Comparable)Integer.valueOf(1)));
    }

    public MapCodec<?> codec_() {
        return CODEC;
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(new Property[]{LAYERS});
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return SHAPES[(Integer)state.getValue((Property)LAYERS)];
    }

    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return (Integer)state.getValue((Property)LAYERS) > 1 ? SHAPES[(Integer)state.getValue((Property)LAYERS) - 1] : Shapes.empty();
    }

    public VoxelShape getBlockSupportShape(BlockState state, BlockGetter level, BlockPos pos) {
        return SHAPES[(Integer)state.getValue((Property)LAYERS)];
    }

    public boolean useShapeForLightOcclusion(BlockState state) {
        return true;
    }

    public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockState below = level.getBlockState(pos.below());
        return below.isFaceSturdy((BlockGetter)level, pos.below(), Direction.UP) || below.getBlock() instanceof AshLayerBlock;
    }

    public BlockState updateShape(BlockState state, Direction dir, BlockState other, LevelAccessor level, BlockPos pos, BlockPos otherPos) {
        return this.canSurvive(state, (LevelReader)level, pos) ? state : Blocks.AIR.defaultBlockState();
    }

    public boolean canBeReplaced(BlockState state, BlockPlaceContext ctx) {
        int layers = (Integer)state.getValue((Property)LAYERS);
        if (!ctx.getItemInHand().is(this.asItem()) || layers >= 8) {
            return layers == 0;
        }
        return ctx.replacingClickedOnBlock() ? ctx.getClickedFace() == Direction.UP : true;
    }

    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        BlockState here = ctx.getLevel().getBlockState(ctx.getClickedPos());
        if (here.is((Block)this)) {
            return (BlockState)here.setValue((Property)LAYERS, (Comparable)Integer.valueOf(Math.min(8, (Integer)here.getValue((Property)LAYERS) + 1)));
        }
        return super.getStateForPlacement(ctx);
    }

    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource rnd) {
        AshBlock.drift(level, pos, rnd, (double)((Integer)state.getValue((Property)LAYERS)).intValue() * 0.125, 12);
    }

    public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        AshBlock.kick(level, entity, (double)pos.getY() + (double)((Integer)state.getValue((Property)LAYERS)).intValue() * 0.125);
        super.stepOn(level, pos, state, entity);
    }

    static {
        for (int i = 0; i <= 8; ++i) {
            AshLayerBlock.SHAPES[i] = Block.box((double)0.0, (double)0.0, (double)0.0, (double)16.0, (double)(i * 2), (double)16.0);
        }
    }
}

