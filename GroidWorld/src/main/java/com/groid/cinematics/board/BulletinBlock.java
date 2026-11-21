package com.groid.cinematics.board;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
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
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * The champion's forge (a blackstone hearth bound in iron, coals glowing behind a grate on its front and in a bed on its top), raising the
 * champion's board with its face toward {@code FACING} ({@code BulletinRenderer}); right-click it to open it, sneak and right-click to change
 * the board's size ({@code Boards#sneakUse}). Its coals throw up sparks and smoke.
 */
public class BulletinBlock extends HorizontalDirectionalBlock implements EntityBlock {
    private static final VoxelShape SHAPE = Shapes.block();

    public BulletinBlock() {
        super(Properties.of().strength(2F).sound(SoundType.POLISHED_DEEPSLATE).noOcclusion().lightLevel(st -> 10));
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, net.minecraft.util.RandomSource r) {
        double x = pos.getX() + 0.25 + r.nextDouble() * 0.5, y = pos.getY() + 1.02, z = pos.getZ() + 0.25 + r.nextDouble() * 0.5;
        if (r.nextInt(3) == 0) level.addParticle(net.minecraft.core.particles.ParticleTypes.SMALL_FLAME, x, y, z, 0, 0.01, 0);
        if (r.nextInt(4) == 0) level.addParticle(net.minecraft.core.particles.ParticleTypes.SMOKE, x, y, z, 0, 0.03, 0);
        if (r.nextInt(12) == 0) level.addParticle(net.minecraft.core.particles.ParticleTypes.LAVA, x, y, z, 0, 0, 0);
        Direction f = state.getValue(FACING);                                                           // the grate in front breathes a little smoke
        if (r.nextInt(5) == 0) level.addParticle(net.minecraft.core.particles.ParticleTypes.SMOKE, pos.getX() + 0.5 + f.getStepX() * 0.52,
                pos.getY() + 0.5, pos.getZ() + 0.5 + f.getStepZ() * 0.52, 0, 0.02, 0);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
        b.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext c) {
        return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite());
    }

    @Override
    public VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) {
        return SHAPE;
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.isClientSide)
            net.minecraftforge.fml.DistExecutor.unsafeRunWhenOn(net.minecraftforge.api.distmarker.Dist.CLIENT, () -> () -> com.groid.cinematics.board.client.BoardClient.open(null));
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BulletinEntity(pos, state);
    }
}
