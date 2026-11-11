package com.groid.cinematics.added.mebahel.core.block.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;

import javax.annotation.Nullable;

/**
 * GROID: an Elder Scrolls Core standing stone (the Lover, Ranger, Strider, Thief, Traveler, Warrior), a pillar two blocks tall drawn by its lower half
 * as the original. Ported as the stone only, for the Draugr Barrow's stone circle (docs/delve/MEBAHEL.md): the original's blessing (a screen choosing
 * the stone's power, kept on the player by a mixin) is Elder Scrolls Core's own game and is not ported.
 */
public class StandingStoneBlock extends Block {
   public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;

   public StandingStoneBlock(Properties p) {
      super(p);
      registerDefaultState(stateDefinition.any().setValue(HALF, DoubleBlockHalf.LOWER));
   }

   @Override
   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) {
      b.add(HALF);
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext c) {
      BlockPos p = c.getClickedPos();
      return p.getY() < c.getLevel().getMaxBuildHeight() - 1 && c.getLevel().getBlockState(p.above()).canBeReplaced(c) ? defaultBlockState() : null;
   }

   @Override
   public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity by, ItemStack stack) {
      level.setBlock(pos.above(), state.setValue(HALF, DoubleBlockHalf.UPPER), 3);
   }

   @Override
   public BlockState updateShape(BlockState state, Direction dir, BlockState other, LevelAccessor level, BlockPos pos, BlockPos otherPos) {
      DoubleBlockHalf half = state.getValue(HALF);
      if (dir.getAxis() == Direction.Axis.Y && (half == DoubleBlockHalf.LOWER) == (dir == Direction.UP))
         return other.is(this) && other.getValue(HALF) != half ? state : Blocks.AIR.defaultBlockState();
      return state;
   }

   @Override
   public void playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
      if (!level.isClientSide && player.isCreative() && state.getValue(HALF) == DoubleBlockHalf.UPPER) {
         BlockPos below = pos.below();
         if (level.getBlockState(below).is(this)) level.setBlock(below, Blocks.AIR.defaultBlockState(), 35);
      }
      super.playerWillDestroy(level, pos, state, player);
   }
}
