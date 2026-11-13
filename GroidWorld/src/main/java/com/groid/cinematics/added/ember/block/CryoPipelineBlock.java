package com.groid.cinematics.added.ember.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class CryoPipelineBlock extends Block {
   public static final BooleanProperty UP = BlockStateProperties.UP;
   public static final BooleanProperty DOWN = BlockStateProperties.DOWN;
   public static final BooleanProperty NORTH = BlockStateProperties.NORTH;
   public static final BooleanProperty SOUTH = BlockStateProperties.SOUTH;
   public static final BooleanProperty EAST = BlockStateProperties.EAST;
   public static final BooleanProperty WEST = BlockStateProperties.WEST;
   private static final VoxelShape CENTER_AABB = Block.box(5.0D, 5.0D, 5.0D, 11.0D, 11.0D, 11.0D);
   private static final VoxelShape UP_AABB = Block.box(5.0D, 11.0D, 5.0D, 11.0D, 16.0D, 11.0D);
   private static final VoxelShape DOWN_AABB = Block.box(5.0D, 0.0D, 5.0D, 11.0D, 5.0D, 11.0D);
   private static final VoxelShape NORTH_AABB = Block.box(5.0D, 5.0D, 0.0D, 11.0D, 11.0D, 5.0D);
   private static final VoxelShape SOUTH_AABB = Block.box(5.0D, 5.0D, 11.0D, 11.0D, 11.0D, 16.0D);
   private static final VoxelShape WEST_AABB = Block.box(0.0D, 5.0D, 5.0D, 5.0D, 11.0D, 11.0D);
   private static final VoxelShape EAST_AABB = Block.box(11.0D, 5.0D, 5.0D, 16.0D, 11.0D, 11.0D);

   public CryoPipelineBlock() {
      super(Properties.of().sound(SoundType.METAL).strength(4.25F, 20.5F).friction(0.8F).noOcclusion().randomTicks());
      this.registerDefaultState((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(UP, false)).setValue(DOWN, false)).setValue(NORTH, false)).setValue(SOUTH, false)).setValue(EAST, false)).setValue(WEST, false));
   }

   public boolean propagatesSkylightDown(BlockState state, BlockGetter reader, BlockPos pos) {
      return true;
   }

   public int getLightBlock(BlockState state, BlockGetter worldIn, BlockPos pos) {
      return 0;
   }

   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(new Property[]{UP, DOWN, NORTH, SOUTH, EAST, WEST});
   }

   private BlockState calcularConexiones(BlockState estadoActual, BlockGetter world, BlockPos pos) {
      boolean conUp = world.getBlockState(pos.above()).getBlock() instanceof CryoPipelineBlock || world.getBlockState(pos.above()).isFaceSturdy(world, pos.above(), Direction.DOWN);
      boolean conDown = world.getBlockState(pos.below()).getBlock() instanceof CryoPipelineBlock || world.getBlockState(pos.below()).isFaceSturdy(world, pos.below(), Direction.UP);
      boolean conNorth = world.getBlockState(pos.north()).getBlock() instanceof CryoPipelineBlock || world.getBlockState(pos.north()).isFaceSturdy(world, pos.north(), Direction.SOUTH);
      boolean conSouth = world.getBlockState(pos.south()).getBlock() instanceof CryoPipelineBlock || world.getBlockState(pos.south()).isFaceSturdy(world, pos.south(), Direction.NORTH);
      boolean conEast = world.getBlockState(pos.east()).getBlock() instanceof CryoPipelineBlock || world.getBlockState(pos.east()).isFaceSturdy(world, pos.east(), Direction.WEST);
      boolean conWest = world.getBlockState(pos.west()).getBlock() instanceof CryoPipelineBlock || world.getBlockState(pos.west()).isFaceSturdy(world, pos.west(), Direction.EAST);
      return (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)estadoActual.setValue(UP, conUp)).setValue(DOWN, conDown)).setValue(NORTH, conNorth)).setValue(SOUTH, conSouth)).setValue(EAST, conEast)).setValue(WEST, conWest);
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      return this.calcularConexiones(this.defaultBlockState(), context.getLevel(), context.getClickedPos());
   }

   public void onPlace(BlockState state, Level world, BlockPos pos, BlockState oldState, boolean isMoving) {
      super.onPlace(state, world, pos, oldState, isMoving);
      if (!world.isClientSide() && state.getBlock() != oldState.getBlock()) {
         world.scheduleTick(pos, this, 1);
      }

   }

   public void tick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
      super.tick(state, world, pos, random);
      BlockState estadoCorregido = this.calcularConexiones(state, world, pos);
      if (!state.equals(estadoCorregido)) {
         world.setBlock(pos, estadoCorregido, 3);
      }

   }

   public void randomTick(BlockState state, ServerLevel world, BlockPos pos, RandomSource random) {
      super.randomTick(state, world, pos, random);
      BlockState estadoCorregido = this.calcularConexiones(state, world, pos);
      if (!state.equals(estadoCorregido)) {
         world.setBlock(pos, estadoCorregido, 3);
      }

   }

   public BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
      return this.calcularConexiones(state, world, pos);
   }

   public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      VoxelShape hitboxFinal = CENTER_AABB;
      if (state.getValue(UP)) {
         hitboxFinal = Shapes.or(hitboxFinal, UP_AABB);
      }

      if (state.getValue(DOWN)) {
         hitboxFinal = Shapes.or(hitboxFinal, DOWN_AABB);
      }

      if (state.getValue(NORTH)) {
         hitboxFinal = Shapes.or(hitboxFinal, NORTH_AABB);
      }

      if (state.getValue(SOUTH)) {
         hitboxFinal = Shapes.or(hitboxFinal, SOUTH_AABB);
      }

      if (state.getValue(EAST)) {
         hitboxFinal = Shapes.or(hitboxFinal, EAST_AABB);
      }

      if (state.getValue(WEST)) {
         hitboxFinal = Shapes.or(hitboxFinal, WEST_AABB);
      }

      return hitboxFinal;
   }
}
