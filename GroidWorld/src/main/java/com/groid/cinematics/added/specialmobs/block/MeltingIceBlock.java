package com.groid.cinematics.added.specialmobs.block;

import com.groid.cinematics.added.specialmobs.bestiary.SpecialMob;
import com.groid.cinematics.added.specialmobs.core.register.SMBlocks;
import com.groid.cinematics.added.specialmobs.util.References;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.IceBlock;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.HitResult;

public class MeltingIceBlock extends IceBlock {
   public static final IntegerProperty AGE = BlockStateProperties.AGE_3;
   public static final BooleanProperty HAS_WATER = BooleanProperty.create("has_water");


   public static BlockState getState(Level level, BlockPos pos) {
      BlockState currentBlock = level.getBlockState(pos);
      return (BlockState)((Block)SMBlocks.MELTING_ICE.get()).defaultBlockState().setValue(HAS_WATER, currentBlock.is(Blocks.FROSTED_ICE) || currentBlock.getBlock() == Blocks.WATER && currentBlock.getValue(LiquidBlock.LEVEL) == 0);
   }

   public static void scheduleFirstTick(Level level, BlockPos pos, RandomSource random) {
      level.scheduleTick(pos, (Block)SMBlocks.MELTING_ICE.get(), Mth.nextInt(random, 60, 120));
   }

   private void scheduleTick(Level level, BlockPos pos, RandomSource random) {
      int darkness = 15 - getLight(level, pos);
      int solidNeighbors = 0;
      BlockPos.MutableBlockPos neighborPos = new BlockPos.MutableBlockPos();

      for(Direction direction : Plane.HORIZONTAL) {
         if (level.getBlockState(neighborPos.setWithOffset(pos, direction)).isSolid()) {
            ++solidNeighbors;
         }
      }

      int delay = 5 + darkness + 10 * solidNeighbors;
      level.scheduleTick(pos, this, Mth.nextInt(random, delay, delay << 1));
   }

   private static int getLight(Level level, BlockPos pos) {
      int highestLight = 0;
      BlockPos.MutableBlockPos neighborPos = new BlockPos.MutableBlockPos();

      for(Direction direction : Direction.values()) {
         int neighborLight = level.getBrightness(LightLayer.BLOCK, neighborPos.setWithOffset(pos, direction));
         if (neighborLight > 14) {
            return 15;
         }

         if (neighborLight > highestLight) {
            highestLight = neighborLight;
         }
      }

      return highestLight;
   }

   public MeltingIceBlock() {
      super(Properties.copy(Blocks.ICE).sound(SoundType.GLASS).noOcclusion().randomTicks().friction(0.98F).strength(0.5F));
      this.registerDefaultState((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(AGE, 0)).setValue(HAS_WATER, true));
   }

   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(new Property[]{AGE}).add(new Property[]{HAS_WATER});
   }

   public ItemStack getCloneItemStack(BlockState state, HitResult target, BlockGetter level, BlockPos pos, Player player) {
      return ItemStack.EMPTY;
   }

   public void playerDestroy(Level level, Player player, BlockPos pos, BlockState state, @Nullable BlockEntity blockEntity, ItemStack tool) {
      player.awardStat(Stats.BLOCK_MINED.get(this));
      player.causeFoodExhaustion(0.005F);
      dropResources(state, level, pos, blockEntity, player, tool);
      if (tool.getEnchantmentLevel(Enchantments.SILK_TOUCH) == 0) {
         this.melt(state, level, pos);
      }

   }

   public void randomTick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
      this.tick(state, world, pos, random);
   }

   public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
      if (this.canMelt(level, pos)) {
         if (this.slightlyMelt(state, level, pos, random)) {
            BlockPos.MutableBlockPos neighborPos = new BlockPos.MutableBlockPos();
            this.trySlightlyMelt(level, neighborPos.setWithOffset(pos, Direction.DOWN), random);

            for(Direction direction : Plane.HORIZONTAL) {
               this.trySlightlyMelt(level, neighborPos.setWithOffset(pos, direction), random);
            }
         }
      } else {
         this.scheduleTick(level, pos, random);
      }

   }

   private boolean canMelt(Level level, BlockPos pos) {
      if (getLight(level, pos) > 13) {
         return true;
      } else {
         BlockPos.MutableBlockPos neighborPos = new BlockPos.MutableBlockPos();

         for(Direction direction : Plane.HORIZONTAL) {
            if (!level.getBlockState(neighborPos.setWithOffset(pos, direction)).is(this)) {
               return !level.getBlockState(neighborPos.setWithOffset(pos, Direction.UP)).is(this) || level.getBlockState(neighborPos.setWithOffset(pos, Direction.DOWN)).isAir();
            }
         }

         return false;
      }
   }

   private void trySlightlyMelt(Level level, BlockPos pos, RandomSource random) {
      BlockState state = level.getBlockState(pos);
      if (state.is(this) && this.canMelt(level, pos)) {
         this.slightlyMelt(state, level, pos, random);
      }

   }

   private boolean slightlyMelt(BlockState state, Level level, BlockPos pos, RandomSource random) {
      int age = state.getValue(AGE);
      if (age < 3) {
         level.setBlock(pos, (BlockState)state.setValue(AGE, age + 1), 2);
         this.scheduleTick(level, pos, random);
         return false;
      } else {
         this.melt(state, level, pos);
         return true;
      }
   }

   protected void melt(BlockState state, Level level, BlockPos pos) {
      if (!level.dimensionType().ultraWarm() && state.getValue(HAS_WATER)) {
         level.setBlockAndUpdate(pos, Blocks.WATER.defaultBlockState());
         level.neighborChanged(pos, Blocks.WATER, pos);
      } else {
         level.removeBlock(pos, false);
      }

   }
}
