package com.groid.cinematics.added.asterion.block;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.BiConsumer;
import com.groid.cinematics.added.asterion.Asterion;
import com.groid.cinematics.added.asterion.port.legacy.ItemInteractionResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import javax.annotation.Nullable;

public final class GreekBrazierBlock
extends Block
implements SimpleWaterloggedBlock {
    private static final int RELIGHT_DELAY = 600;
    private static final Map<ServerLevel, Map<Long, Long>> RELIGHT_AT = Collections.synchronizedMap(new WeakHashMap());
    public static final IntegerProperty COLUMN = IntegerProperty.create((String)"column", (int)0, (int)2);
    public static final IntegerProperty ROW = IntegerProperty.create((String)"row", (int)0, (int)2);
    public static final BooleanProperty FORMED = BooleanProperty.create((String)"formed");
    private static final double[][] CUBES = new double[][]{{-11.0, 4.0, -11.0, 27.0, 13.0, 27.0}, {-13.0, 13.0, -13.0, 29.0, 16.0, 29.0}, {0.0, 2.0, 0.0, 16.0, 4.0, 16.0}, {-6.0, 0.0, -6.0, 22.0, 2.0, 22.0}};
    private static final VoxelShape[] SHAPES = GreekBrazierBlock.createShapes();

    public GreekBrazierBlock(BlockBehaviour.Properties properties) {
        super(properties.pushReaction(PushReaction.BLOCK));
        this.registerDefaultState((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue((Property)BlockStateProperties.LIT, Boolean.valueOf(true))).setValue((Property)BlockStateProperties.WATERLOGGED, Boolean.valueOf(false))).setValue((Property)COLUMN, Integer.valueOf(1))).setValue((Property)ROW, Integer.valueOf(1))).setValue((Property)FORMED, Boolean.valueOf(false)));
    }

    public static boolean isRoot(BlockState state) {
        return (Integer)state.getValue((Property)COLUMN) == 1 && (Integer)state.getValue((Property)ROW) == 1;
    }

    public static BlockPos root(BlockPos pos, BlockState state) {
        return pos.offset(1 - (Integer)state.getValue((Property)COLUMN), 0, 1 - (Integer)state.getValue((Property)ROW));
    }

    private static BlockPos part(BlockPos root, int x, int z) {
        return root.offset(x - 1, 0, z - 1);
    }

    private static boolean owned(BlockState state, BlockPos pos, BlockPos root) {
        return state.getBlock() instanceof GreekBrazierBlock && GreekBrazierBlock.root(pos, state).equals(root);
    }

    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(new Property[]{BlockStateProperties.LIT, BlockStateProperties.WATERLOGGED, COLUMN, ROW, FORMED});
    }

    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos center = context.getClickedPos();
        for (int x = 0; x < 3; ++x) {
            for (int z = 0; z < 3; ++z) {
                BlockPos pos = GreekBrazierBlock.part(center, x, z);
                if (level.isLoaded(pos) && !level.isOutsideBuildHeight(pos) && level.getWorldBorder().isWithinBounds(pos) && level.getBlockState(pos).canBeReplaced(context)) continue;
                return null;
            }
        }
        boolean wet = level.getFluidState(center).is(FluidTags.WATER);
        return (BlockState)((BlockState)this.defaultBlockState().setValue((Property)BlockStateProperties.WATERLOGGED, Boolean.valueOf(wet))).setValue((Property)BlockStateProperties.LIT, Boolean.valueOf(!wet));
    }

    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        if (level instanceof ServerLevel) {
            ServerLevel server = (ServerLevel)level;
            this.form(server, pos, state);
        }
    }

    private boolean form(ServerLevel level, BlockPos center, BlockState base) {
        for (int x = 0; x < 3; ++x) {
            for (int z = 0; z < 3; ++z) {
                BlockPos pos = GreekBrazierBlock.part(center, x, z);
                BlockState other = level.getBlockState(pos);
                if (GreekBrazierBlock.owned(other, pos, center) || other.canBeReplaced()) continue;
                return false;
            }
        }
        boolean wet = false;
        for (int x = 0; x < 3; ++x) {
            for (int z = 0; z < 3; ++z) {
                BlockPos pos = GreekBrazierBlock.part(center, x, z);
                boolean water = level.getFluidState(pos).is(FluidTags.WATER);
                wet |= water;
                level.setBlock(pos, (BlockState)((BlockState)((BlockState)((BlockState)base.setValue((Property)COLUMN, Integer.valueOf(x))).setValue((Property)ROW, Integer.valueOf(z))).setValue((Property)FORMED, Boolean.valueOf(true))).setValue((Property)BlockStateProperties.WATERLOGGED, Boolean.valueOf(water)), 2);
            }
        }
        if (wet) {
            GreekBrazierBlock.extinguish(level, center);
        }
        return true;
    }

    public static void placeStructure(BiConsumer<BlockPos, BlockState> place, BlockPos center) {
        for (int x = 0; x < 3; ++x) {
            for (int z = 0; z < 3; ++z) {
                place.accept(GreekBrazierBlock.part(center, x, z), (BlockState)((BlockState)((BlockState)Asterion.GREEK_BRAZIER.defaultBlockState().setValue((Property)COLUMN, Integer.valueOf(x))).setValue((Property)ROW, Integer.valueOf(z))).setValue((Property)FORMED, Boolean.valueOf(true)));
            }
        }
    }

    private static void removeAll(Level level, BlockPos center) {
        for (int x = 0; x < 3; ++x) {
            for (int z = 0; z < 3; ++z) {
                BlockPos pos = GreekBrazierBlock.part(center, x, z);
                BlockState state = level.getBlockState(pos);
                if (!GreekBrazierBlock.owned(state, pos, center)) continue;
                level.setBlock(pos, (Boolean)state.getValue((Property)BlockStateProperties.WATERLOGGED) != false ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState(), 3);
            }
        }
    }

    public static void removeStructure(Level level, BlockPos center) {
        BlockState state = level.getBlockState(center);
        if (state.getBlock() instanceof GreekBrazierBlock) {
            center = GreekBrazierBlock.root(center, state);
        }
        GreekBrazierBlock.removeAll(level, center);
    }

    public static boolean extinguish(ServerLevel level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof GreekBrazierBlock)) {
            return false;
        }
        BlockPos center = GreekBrazierBlock.root(pos, state);
        BlockState anchor = level.getBlockState(center);
        if (!GreekBrazierBlock.owned(anchor, center, center) || !((Boolean)anchor.getValue((Property)BlockStateProperties.LIT)).booleanValue()) {
            return false;
        }
        for (int x = 0; x < 3; ++x) {
            for (int z = 0; z < 3; ++z) {
                BlockPos tile = GreekBrazierBlock.part(center, x, z);
                BlockState other = level.getBlockState(tile);
                if (!GreekBrazierBlock.owned(other, tile, center)) continue;
                level.setBlock(tile, (BlockState)other.setValue((Property)BlockStateProperties.LIT, Boolean.valueOf(false)), 3);
            }
        }
        level.playSound(null, center, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1.3f, 0.8f);
        level.sendParticles((ParticleOptions)ParticleTypes.SMOKE, (double)center.getX() + 0.5, (double)center.getY() + 1.1, (double)center.getZ() + 0.5, 24, 0.85, 0.2, 0.85, 0.025);
        RELIGHT_AT.computeIfAbsent(level, ignored -> new HashMap()).put(center.asLong(), level.getGameTime() + 600L);
        level.scheduleTick(center, state.getBlock(), 600);
        return true;
    }

    public static boolean relight(ServerLevel level, BlockPos pos) {
        BlockPos tile;
        int z;
        int x;
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof GreekBrazierBlock)) {
            return false;
        }
        BlockPos center = GreekBrazierBlock.root(pos, state);
        for (x = 0; x < 3; ++x) {
            for (z = 0; z < 3; ++z) {
                tile = GreekBrazierBlock.part(center, x, z);
                BlockState other = level.getBlockState(tile);
                if (GreekBrazierBlock.owned(other, tile, center) && other.getFluidState().isEmpty()) continue;
                return false;
            }
        }
        for (x = 0; x < 3; ++x) {
            for (z = 0; z < 3; ++z) {
                tile = GreekBrazierBlock.part(center, x, z);
                level.setBlock(tile, (BlockState)level.getBlockState(tile).setValue((Property)BlockStateProperties.LIT, Boolean.valueOf(true)), 3);
            }
        }
        Map<Long, Long> timers = RELIGHT_AT.get(level);
        if (timers != null) {
            timers.remove(center.asLong());
        }
        level.scheduleTick(center, state.getBlock(), 20);
        level.playSound(null, center, SoundEvents.FIRECHARGE_USE, SoundSource.BLOCKS, 1.2f, 0.7f);
        level.sendParticles((ParticleOptions)Asterion.GREEK_FIRE, (double)center.getX() + 0.5, (double)center.getY() + 1.1, (double)center.getZ() + 0.5, 18, 0.7, 0.3, 0.7, 0.035);
        return true;
    }

    public FluidState getFluidState(BlockState state) {
        return (Boolean)state.getValue((Property)BlockStateProperties.WATERLOGGED) != false ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    public boolean placeLiquid(LevelAccessor level, BlockPos pos, BlockState state, FluidState fluid) {
        if (!SimpleWaterloggedBlock.super.placeLiquid(level, pos, state, fluid)) {
            return false;
        }
        if (level instanceof ServerLevel) {
            ServerLevel server = (ServerLevel)level;
            GreekBrazierBlock.extinguish(server, pos);
        }
        return true;
    }

    public void onPlace(BlockState state, Level level, BlockPos pos, BlockState old, boolean moved) {
        if (!level.isClientSide()) {
            this.scheduleValidation(level, pos, state);
        }
    }

    public void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighbor, BlockPos neighborPos, boolean moved) {
        if (!level.isClientSide()) {
            this.scheduleValidation(level, pos, state);
        }
    }

    private void scheduleValidation(Level level, BlockPos pos, BlockState state) {
        BlockPos center = GreekBrazierBlock.root(pos, state);
        if (!level.isLoaded(center)) {
            level.scheduleTick(pos, (Block)this, 1);
            return;
        }
        BlockState anchor = level.getBlockState(center);
        level.scheduleTick(GreekBrazierBlock.owned(anchor, center, center) ? center : pos, (Block)this, 1);
    }

    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BlockPos center = GreekBrazierBlock.root(pos, state);
        for (int x = 0; x < 3; ++x) {
            for (int z = 0; z < 3; ++z) {
                if (level.isLoaded(GreekBrazierBlock.part(center, x, z))) continue;
                level.scheduleTick(pos, (Block)this, 20);
                return;
            }
        }
        BlockState anchor = level.getBlockState(center);
        if (!GreekBrazierBlock.owned(anchor, center, center)) {
            GreekBrazierBlock.removeAll((Level)level, center);
            return;
        }
        if (!((Boolean)anchor.getValue((Property)FORMED)).booleanValue()) {
            if (!this.form(level, center, anchor)) {
                GreekBrazierBlock.popResource((Level)level, (BlockPos)center, (ItemStack)new ItemStack((ItemLike)this));
                GreekBrazierBlock.removeAll((Level)level, center);
                return;
            }
            anchor = level.getBlockState(center);
        }
        boolean wet = false;
        for (int x = 0; x < 3; ++x) {
            for (int z = 0; z < 3; ++z) {
                BlockPos tile = GreekBrazierBlock.part(center, x, z);
                BlockState other = level.getBlockState(tile);
                if (!GreekBrazierBlock.owned(other, tile, center)) {
                    GreekBrazierBlock.popResource((Level)level, (BlockPos)center, (ItemStack)new ItemStack((ItemLike)this));
                    GreekBrazierBlock.removeAll((Level)level, center);
                    return;
                }
                wet |= ((Boolean)other.getValue((Property)BlockStateProperties.WATERLOGGED)).booleanValue();
                for (Direction direction : Direction.values()) {
                    if (direction == Direction.DOWN || !level.getFluidState(tile.relative(direction)).is(FluidTags.WATER)) continue;
                    wet = true;
                }
            }
        }
        if (wet) {
            GreekBrazierBlock.extinguish(level, center);
        }
        if (GreekBrazierBlock.isRoot(anchor) && !wet && !((Boolean)anchor.getValue((Property)BlockStateProperties.LIT)).booleanValue()) {
            Map<Long, Long> timers = (Map<Long, Long>)RELIGHT_AT.computeIfAbsent(level, ignored -> new HashMap());
            long deadline = timers.computeIfAbsent(center.asLong(), ignored -> level.getGameTime() + 600L);
            long remaining = deadline - level.getGameTime();
            if (remaining <= 0L) {
                GreekBrazierBlock.relight(level, center);
            } else {
                level.scheduleTick(center, (Block)this, (int)Math.min(remaining, 600L));
            }
            return;
        }
        if (GreekBrazierBlock.isRoot(state) && ((Boolean)anchor.getValue((Property)BlockStateProperties.LIT)).booleanValue()) {
            level.scheduleTick(center, (Block)this, 20);
        }
    }

    public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide()) {
            if (!player.isCreative()) {
                GreekBrazierBlock.popResource((Level)level, (BlockPos)pos, (ItemStack)new ItemStack((ItemLike)this));
            }
            GreekBrazierBlock.removeAll(level, GreekBrazierBlock.root(pos, state));
        }
        super.playerWillDestroy(level, pos, state, player);
    }

    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ServerLevel server;
        if (!((Boolean)state.getValue((Property)BlockStateProperties.LIT)).booleanValue() || !stack.is(Items.WATER_BUCKET) && !(stack.getItem() instanceof ShovelItem)) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (player.getY() < (double)pos.getY() - 2.5) {
            return ItemInteractionResult.FAIL;
        }
        if (level instanceof ServerLevel && GreekBrazierBlock.extinguish(server = (ServerLevel)level, pos) && stack.is(Items.WATER_BUCKET) && !player.getAbilities().instabuild) {
            player.setItemInHand(hand, new ItemStack((ItemLike)Items.BUCKET));
        }
        return ItemInteractionResult.SUCCESS;
    }

    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!GreekBrazierBlock.isRoot(state) || !((Boolean)state.getValue((Property)BlockStateProperties.LIT)).booleanValue()) {
            return;
        }
        for (int i = 0; i < 3; ++i) {
            level.addParticle((ParticleOptions)Asterion.BRAZIER_FIRE, (double)pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 1.6, (double)pos.getY() + 1.22 + random.nextDouble() * 0.12, (double)pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 1.6, 0.0, 0.11, 0.0);
        }
        if (random.nextInt(6) == 0) {
            level.addParticle((ParticleOptions)ParticleTypes.SMOKE, (double)pos.getX() + 0.5, (double)pos.getY() + 2.8, (double)pos.getZ() + 0.5, 0.0, 0.055, 0.0);
        }
    }

    public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (((Boolean)state.getValue((Property)BlockStateProperties.LIT)).booleanValue() && entity instanceof LivingEntity && level instanceof ServerLevel) {
            ServerLevel server = (ServerLevel)level;
            entity.hurt(server.damageSources().inFire(), 2.0f);
        }
        super.entityInside(state, level, pos, entity);
    }

    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[(Integer)state.getValue((Property)COLUMN) * 3 + (Integer)state.getValue((Property)ROW)];
    }

    public BlockState updateShape(BlockState state, Direction direction, BlockState other, LevelAccessor level, BlockPos pos, BlockPos neighbor) {
        level.scheduleTick(pos, (Block)this, 1);
        if (((Boolean)state.getValue((Property)BlockStateProperties.WATERLOGGED)).booleanValue()) {
            level.scheduleTick(pos, (Fluid)Fluids.WATER, Fluids.WATER.getTickDelay((LevelReader)level));
        }
        return state;
    }

    public BlockState rotate(BlockState state, Rotation rotation) {
        int x = (Integer)state.getValue((Property)COLUMN) - 1;
        int z = (Integer)state.getValue((Property)ROW) - 1;
        return switch (rotation) {
            case CLOCKWISE_90 -> (BlockState)((BlockState)state.setValue((Property)COLUMN, Integer.valueOf(1 - z))).setValue((Property)ROW, Integer.valueOf(1 + x));
            case CLOCKWISE_180 -> (BlockState)((BlockState)state.setValue((Property)COLUMN, Integer.valueOf(1 - x))).setValue((Property)ROW, Integer.valueOf(1 - z));
            case COUNTERCLOCKWISE_90 -> (BlockState)((BlockState)state.setValue((Property)COLUMN, Integer.valueOf(1 + z))).setValue((Property)ROW, Integer.valueOf(1 - x));
            default -> state;
        };
    }

    public BlockState mirror(BlockState state, Mirror mirror) {
        return switch (mirror) {
            case LEFT_RIGHT -> (BlockState)state.setValue((Property)ROW, Integer.valueOf(2 - (Integer)state.getValue((Property)ROW)));
            case FRONT_BACK -> (BlockState)state.setValue((Property)COLUMN, Integer.valueOf(2 - (Integer)state.getValue((Property)COLUMN)));
            default -> state;
        };
    }

    private static VoxelShape[] createShapes() {
        VoxelShape[] result = new VoxelShape[9];
        for (int x = 0; x < 3; ++x) {
            for (int z = 0; z < 3; ++z) {
                VoxelShape shape = Shapes.empty();
                double ox = (x - 1) * 16;
                double oz = (z - 1) * 16;
                for (double[] cube : CUBES) {
                    double minX = Math.max(0.0, cube[0] - ox);
                    double maxX = Math.min(16.0, cube[3] - ox);
                    double minZ = Math.max(0.0, cube[2] - oz);
                    double maxZ = Math.min(16.0, cube[5] - oz);
                    if (!(minX < maxX) || !(minZ < maxZ)) continue;
                    shape = Shapes.or((VoxelShape)shape, (VoxelShape)GreekBrazierBlock.box((double)minX, (double)cube[1], (double)minZ, (double)maxX, (double)cube[4], (double)maxZ));
                }
                result[x * 3 + z] = shape.optimize();
            }
        }
        return result;
    }

    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        ItemInteractionResult result = this.useItemOn(player.getItemInHand(hand), state, level, pos, player, hand, hit);
        if (result != ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION) {
            return result.result();
        }
        return super.use(state, level, pos, player, hand, hit);
    }
}

