package com.groid.cinematics.added.asterion.block;

import com.mojang.serialization.MapCodec;
import java.util.function.BiConsumer;
import com.groid.cinematics.added.asterion.Asterion;
import com.groid.cinematics.added.asterion.block.PillarBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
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
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import javax.annotation.Nullable;

public final class PillarBlock
extends BaseEntityBlock {
    public static final int MODEL_HEIGHT = 27;
    public static final IntegerProperty COLUMN = IntegerProperty.create((String)"column", (int)0, (int)2);
    public static final IntegerProperty ROW = IntegerProperty.create((String)"row", (int)0, (int)26);
    public static final IntegerProperty DEPTH = IntegerProperty.create((String)"depth", (int)0, (int)2);
    public static final IntegerProperty HEIGHT = IntegerProperty.create((String)"height", (int)1, (int)27);
    private static final VoxelShape[] SHAPES = PillarBlock.shapes();

    public PillarBlock(BlockBehaviour.Properties properties) {
        super(properties.pushReaction(PushReaction.BLOCK));
        this.registerDefaultState((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue((Property)COLUMN, Integer.valueOf(1))).setValue((Property)DEPTH, Integer.valueOf(1))).setValue((Property)ROW, Integer.valueOf(0))).setValue((Property)HEIGHT, Integer.valueOf(27)));
    }

    protected MapCodec<? extends BaseEntityBlock> codec() {
        return MapCodec.unit(this);
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(new Property[]{COLUMN, ROW, DEPTH, HEIGHT});
    }

    public static boolean isRoot(BlockState state) {
        return (Integer)state.getValue((Property)COLUMN) == 1 && (Integer)state.getValue((Property)DEPTH) == 1 && (Integer)state.getValue((Property)ROW) == 0;
    }

    public static BlockPos root(BlockPos pos, BlockState state) {
        return pos.offset(1 - (Integer)state.getValue((Property)COLUMN), -((Integer)state.getValue((Property)ROW)).intValue(), 1 - (Integer)state.getValue((Property)DEPTH));
    }

    public static BlockPos part(BlockPos root, int x, int y, int z) {
        return root.offset(x - 1, y, z - 1);
    }

    private static boolean owned(BlockState state, BlockPos pos, BlockPos root, int height) {
        return state.is(Asterion.PILLAR) && (Integer)state.getValue((Property)HEIGHT) == height && PillarBlock.root(pos, state).equals(root);
    }

    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos root;
        Level level = context.getLevel();
        if (!level.getBlockState((root = context.getClickedPos()).below()).isFaceSturdy((BlockGetter)level, root.below(), Direction.UP)) {
            return null;
        }
        for (int x = 0; x < 3; ++x) {
            for (int y = 0; y < 27; ++y) {
                for (int z = 0; z < 3; ++z) {
                    BlockPos pos = PillarBlock.part(root, x, y, z);
                    if (!level.isLoaded(pos) || level.isOutsideBuildHeight(pos) || !level.getWorldBorder().isWithinBounds(pos) || !level.getBlockState(pos).canBeReplaced(context)) {
                        return null;
                    }
                    VoxelShape shape = SHAPES[PillarBlock.index(27, x, y, z)];
                    if (shape.isEmpty() || level.isUnobstructed(null, shape.move((double)pos.getX(), (double)pos.getY(), (double)pos.getZ()))) continue;
                    return null;
                }
            }
        }
        return this.defaultBlockState();
    }

    public void setPlacedBy(Level level, BlockPos root, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        if (!level.isClientSide()) {
            PillarBlock.placeStructure((pos, part) -> level.setBlock(pos, part, 2), root, (Integer)state.getValue((Property)HEIGHT));
        }
    }

    public static void placeStructure(BiConsumer<BlockPos, BlockState> place, BlockPos root, int height) {
        if (height < 1 || height > 27) {
            throw new IllegalArgumentException("Pillar height must be 1..27");
        }
        for (int x = 0; x < 3; ++x) {
            for (int y = 0; y < height; ++y) {
                for (int z = 0; z < 3; ++z) {
                    place.accept(PillarBlock.part(root, x, y, z), (BlockState)((BlockState)((BlockState)((BlockState)Asterion.PILLAR.defaultBlockState().setValue((Property)COLUMN, Integer.valueOf(x))).setValue((Property)ROW, Integer.valueOf(y))).setValue((Property)DEPTH, Integer.valueOf(z))).setValue((Property)HEIGHT, Integer.valueOf(height)));
                }
            }
        }
    }

    public static void removeStructure(Level level, BlockPos root, int height) {
        for (int x = 0; x < 3; ++x) {
            for (int y = 0; y < height; ++y) {
                for (int z = 0; z < 3; ++z) {
                    BlockPos pos = PillarBlock.part(root, x, y, z);
                    if (!level.isLoaded(pos) || !PillarBlock.owned(level.getBlockState(pos), pos, root, height)) continue;
                    level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
                }
            }
        }
    }

    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide()) {
            if (!player.isCreative()) {
                PillarBlock.popResource((Level)level, (BlockPos)pos, (ItemStack)new ItemStack((ItemLike)this));
            }
            PillarBlock.removeStructure(level, PillarBlock.root(pos, state), (Integer)state.getValue((Property)HEIGHT));
        }
        super.playerWillDestroy(level, pos, state, player);
    }

    public BlockState updateShape(BlockState state, Direction side, BlockState other, LevelAccessor level, BlockPos pos, BlockPos neighbor) {
        level.scheduleTick(pos, (Block)this, 1);
        return state;
    }

    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BlockPos root = PillarBlock.root(pos, state);
        int height = (Integer)state.getValue((Property)HEIGHT);
        if (!level.isLoaded(root)) {
            level.scheduleTick(pos, (Block)this, 20);
            return;
        }
        if (!PillarBlock.owned(level.getBlockState(root), root, root, height)) {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            return;
        }
        if (!PillarBlock.isRoot(state)) {
            level.scheduleTick(root, (Block)this, 1);
            return;
        }
        for (int x = 0; x < 3; ++x) {
            for (int y = 0; y < height; ++y) {
                for (int z = 0; z < 3; ++z) {
                    if (level.isLoaded(PillarBlock.part(root, x, y, z))) continue;
                    level.scheduleTick(root, (Block)this, 20);
                    return;
                }
            }
        }
        boolean intact = level.getBlockState(root.below()).isFaceSturdy((BlockGetter)level, root.below(), Direction.UP);
        for (int x = 0; x < 3 && intact; ++x) {
            block4: for (int y = 0; y < height && intact; ++y) {
                for (int z = 0; z < 3; ++z) {
                    if (PillarBlock.owned(level.getBlockState(PillarBlock.part(root, x, y, z)), PillarBlock.part(root, x, y, z), root, height)) continue;
                    intact = false;
                    continue block4;
                }
            }
        }
        if (!intact) {
            PillarBlock.removeStructure((Level)level, root, height);
            PillarBlock.popResource((Level)level, (BlockPos)root, (ItemStack)new ItemStack((ItemLike)this));
        }
    }

    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return PillarBlock.isRoot(state) ? new PillarBlockEntity(pos, state) : null;
    }

    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    public BlockState rotate(BlockState state, Rotation rotation) {
        int x = (Integer)state.getValue((Property)COLUMN);
        int z = (Integer)state.getValue((Property)DEPTH);
        return switch (rotation) {
            case CLOCKWISE_90 -> (BlockState)((BlockState)state.setValue((Property)COLUMN, Integer.valueOf(2 - z))).setValue((Property)DEPTH, Integer.valueOf(x));
            case CLOCKWISE_180 -> (BlockState)((BlockState)state.setValue((Property)COLUMN, Integer.valueOf(2 - x))).setValue((Property)DEPTH, Integer.valueOf(2 - z));
            case COUNTERCLOCKWISE_90 -> (BlockState)((BlockState)state.setValue((Property)COLUMN, Integer.valueOf(z))).setValue((Property)DEPTH, Integer.valueOf(2 - x));
            default -> state;
        };
    }

    public BlockState mirror(BlockState state, Mirror mirror) {
        return switch (mirror) {
            case LEFT_RIGHT -> (BlockState)state.setValue((Property)DEPTH, Integer.valueOf(2 - (Integer)state.getValue((Property)DEPTH)));
            case FRONT_BACK -> (BlockState)state.setValue((Property)COLUMN, Integer.valueOf(2 - (Integer)state.getValue((Property)COLUMN)));
            default -> state;
        };
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[PillarBlock.index((Integer)state.getValue((Property)HEIGHT), (Integer)state.getValue((Property)COLUMN), (Integer)state.getValue((Property)ROW), (Integer)state.getValue((Property)DEPTH))];
    }

    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return this.getShape(state, level, pos, context);
    }

    private static int index(int height, int x, int y, int z) {
        return (((height - 1) * 27 + y) * 3 + x) * 3 + z;
    }

    private static VoxelShape[] shapes() {
        VoxelShape[] shapes = new VoxelShape[6561];
        for (int h = 1; h <= 27; ++h) {
            for (int y = 0; y < 27; ++y) {
                for (int x = 0; x < 3; ++x) {
                    for (int z = 0; z < 3; ++z) {
                        double[][] cubes;
                        double scale = (double)h / 27.0;
                        double ox = (x - 1) * 16;
                        double oy = y * 16;
                        double oz = (z - 1) * 16;
                        VoxelShape shape = Shapes.empty();
                        for (double[] cube : cubes = new double[][]{{-16.0, 0.0, -16.0, 32.0, 16.0 * scale, 32.0}, {-8.0, 16.0 * scale, -8.0, 24.0, 416.0 * scale, 24.0}, {-16.0, 416.0 * scale, -16.0, 32.0, 432.0 * scale, 32.0}}) {
                            double a = Math.max(0.0, cube[0] - ox);
                            double b = Math.max(0.0, cube[1] - oy);
                            double c = Math.max(0.0, cube[2] - oz);
                            double d = Math.min(16.0, cube[3] - ox);
                            double e = Math.min(16.0, cube[4] - oy);
                            double f = Math.min(16.0, cube[5] - oz);
                            if (!(a < d) || !(b < e) || !(c < f)) continue;
                            shape = Shapes.or((VoxelShape)shape, (VoxelShape)PillarBlock.box((double)a, (double)b, (double)c, (double)d, (double)e, (double)f));
                        }
                        shapes[PillarBlock.index((int)h, (int)x, (int)y, (int)z)] = shape.optimize();
                    }
                }
            }
        }
        return shapes;
    }
}

