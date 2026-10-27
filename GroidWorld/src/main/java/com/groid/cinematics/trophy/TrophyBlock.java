package com.groid.cinematics.trophy;

import com.mojang.brigadier.StringReader;
import net.minecraft.commands.arguments.ParticleArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Vector3f;

import java.util.EnumMap;
import java.util.Map;

/** A boss's trophy: faces whoever places it; right-click plays the boss and shows its stats; a solo one sheds gold motes. */
public class TrophyBlock extends HorizontalDirectionalBlock implements EntityBlock {
    private static final DustParticleOptions GOLD = new DustParticleOptions(new Vector3f(1F, 0.78F, 0.2F), 0.8F);
    private static final DustParticleOptions GOLD_BIG = new DustParticleOptions(new Vector3f(1F, 0.9F, 0.45F), 1.3F);
    private final Trophies.Row row;
    private final Map<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);

    public TrophyBlock(Trophies.Row row) {
        super(Properties.of().mapColor(MapColor.STONE).strength(1.5F, 6F).sound(SoundType.STONE).noOcclusion());
        this.row = row;
        float[] b = row.box();
        shapes.put(Direction.NORTH, box(b[0], b[1], b[2], b[3], b[4], b[5]));
        shapes.put(Direction.SOUTH, box(16 - b[3], b[1], 16 - b[5], 16 - b[0], b[4], 16 - b[2]));
        shapes.put(Direction.EAST, box(16 - b[5], b[1], b[0], 16 - b[2], b[4], b[3]));
        shapes.put(Direction.WEST, box(b[2], b[1], 16 - b[3], b[5], b[4], 16 - b[0]));
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    public Trophies.Row row() {
        return row;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());           // looks at whoever placed it
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        return shapes.get(state.getValue(FACING));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TrophyBlockEntity(pos, state);
    }

    /** The solo name and time came in with the item (BlockEntityTag); the clients need them for the glint. */
    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity by, ItemStack stack) {
        if (!level.isClientSide) level.sendBlockUpdated(pos, state, state, Block.UPDATE_ALL);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (player.isShiftKeyDown()) return InteractionResult.PASS;                                       // sneak-click places against it
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (hand != InteractionHand.MAIN_HAND || !(level.getBlockEntity(pos) instanceof TrophyBlockEntity be)) return InteractionResult.CONSUME;
        if (level.getGameTime() - be.lastUse < 10) return InteractionResult.CONSUME;                        // spam-clicking can't stack sounds
        be.lastUse = level.getGameTime();
        double x = pos.getX() + 0.5, y = pos.getY() + 0.7, z = pos.getZ() + 0.5;
        if (!row.sound().isEmpty())
            level.playSound(null, x, y, z, SoundEvent.createVariableRangeEvent(new net.minecraft.resources.ResourceLocation(row.sound())), SoundSource.BLOCKS,
                    2F, row.pitch() * (0.9F + level.random.nextFloat() * 0.2F));
        ServerLevel sl = (ServerLevel) level;
        for (int i = 0; i < row.particles().size(); i++) {
            ParticleOptions p = particle(sl, row.particles().get(i));
            if (p != null) sl.sendParticles(p, x, y, z, i == 0 ? 14 : 8, 0.35 + i * 0.05, 0.4 + i * 0.05, 0.35 + i * 0.05, 0.02);
        }
        if (player instanceof ServerPlayer sp) TrophyStats.send(sp, row.boss());
        return InteractionResult.CONSUME;
    }

    private static ParticleOptions particle(ServerLevel level, String spec) {
        try {
            return ParticleArgument.readParticle(new StringReader(spec), level.holderLookup(Registries.PARTICLE_TYPE));
        } catch (Exception e) {
            return null;
        }
    }

    /** A solo trophy sheds gold: motes drifting up off it and the odd glinting spark (sampled like a torch's flame). */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource rand) {
        if (!(level.getBlockEntity(pos) instanceof TrophyBlockEntity be) || !be.solo()) return;
        float[] b = row.box();
        for (int i = 0; i < 3; i++) {
            double x = pos.getX() + (b[0] + rand.nextDouble() * (b[3] - b[0])) / 16, y = pos.getY() + rand.nextDouble() * b[4] / 16;
            double z = pos.getZ() + (b[2] + rand.nextDouble() * (b[5] - b[2])) / 16;
            level.addParticle(i == 0 && rand.nextInt(2) == 0 ? ParticleTypes.WAX_ON : GOLD, x, y, z, 0, 0.015 + rand.nextDouble() * 0.02, 0);
        }
        if (rand.nextInt(2) == 0)                                                                         // and a bright one over its crown
            level.addParticle(GOLD_BIG, pos.getX() + 0.5 + (rand.nextDouble() - 0.5) * 0.8, pos.getY() + b[4] / 16 + 0.05, pos.getZ() + 0.5 + (rand.nextDouble() - 0.5) * 0.8, 0, 0.01, 0);
    }
}
