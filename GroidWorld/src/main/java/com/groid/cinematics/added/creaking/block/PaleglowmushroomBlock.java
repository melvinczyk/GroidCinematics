package com.groid.cinematics.added.creaking.block;

import com.groid.cinematics.added.creaking.procedures.PaleglowmushroomBlockAddedProcedure;
import com.groid.cinematics.added.creaking.procedures.PaleglowmushroomBlockValidPlacementConditionProcedure;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.BlockBehaviour.OffsetType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class PaleglowmushroomBlock extends Block {
   public static final IntegerProperty BLOCKSTATE = IntegerProperty.create("blockstate", 0, 1);
   public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

   public PaleglowmushroomBlock() {
      super(Properties.of().instrument(NoteBlockInstrument.BASEDRUM).sound(SoundType.FUNGUS).strength(0.2F, 10.0F).lightLevel((s) -> ((new Object() {
            public int getLightLevel() {
               return s.getValue(PaleglowmushroomBlock.BLOCKSTATE) == 1 ? 0 : 3;
            }
         })).getLightLevel()).noCollission().noOcclusion().hasPostProcess((bs, br, bp) -> true).emissiveRendering((bs, br, bp) -> true).isRedstoneConductor((bs, br, bp) -> false).dynamicShape().offsetType(OffsetType.XZ));
      this.registerDefaultState((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH));
   }

   public boolean propagatesSkylightDown(BlockState state, BlockGetter reader, BlockPos pos) {
      return true;
   }

   public int getLightBlock(BlockState state, BlockGetter worldIn, BlockPos pos) {
      return 0;
   }

   public VoxelShape getVisualShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return Shapes.empty();
   }

   public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      if (state.getValue(BLOCKSTATE) == 1) {
         Vec3 offset = state.getOffset(world, pos);
         VoxelShape var7;
         switch ((Direction)state.getValue(FACING)) {
            case NORTH:
               var7 = box(0.0D, 5.0D, 4.0D, 7.0D, 16.0D, 16.0D);
               break;
            case EAST:
               var7 = box(0.0D, 5.0D, 0.0D, 12.0D, 16.0D, 7.0D);
               break;
            case WEST:
               var7 = box(4.0D, 5.0D, 9.0D, 16.0D, 16.0D, 16.0D);
               break;
            default:
               var7 = box(9.0D, 5.0D, 0.0D, 16.0D, 16.0D, 12.0D);
         }

         return var7.move(offset.x, offset.y, offset.z);
      } else {
         Vec3 offset = state.getOffset(world, pos);
         VoxelShape var10000;
         switch ((Direction)state.getValue(FACING)) {
            case NORTH:
               var10000 = box(2.0D, 0.0D, 6.0D, 14.0D, 16.0D, 10.0D);
               break;
            case EAST:
               var10000 = box(6.0D, 0.0D, 2.0D, 10.0D, 16.0D, 14.0D);
               break;
            case WEST:
               var10000 = box(6.0D, 0.0D, 2.0D, 10.0D, 16.0D, 14.0D);
               break;
            default:
               var10000 = box(2.0D, 0.0D, 6.0D, 14.0D, 16.0D, 10.0D);
         }

         return var10000.move(offset.x, offset.y, offset.z);
      }
   }

   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING, BLOCKSTATE});
   }

   public BlockState getStateForPlacement(BlockPlaceContext context) {
      return (BlockState)this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
   }

   public BlockState rotate(BlockState state, Rotation rot) {
      return (BlockState)state.setValue(FACING, rot.rotate((Direction)state.getValue(FACING)));
   }

   public BlockState mirror(BlockState state, Mirror mirrorIn) {
      return state.rotate(mirrorIn.getRotation((Direction)state.getValue(FACING)));
   }

   public boolean canSurvive(BlockState blockstate, LevelReader worldIn, BlockPos pos) {
      if (worldIn instanceof LevelAccessor world) {
         int x = pos.getX();
         int y = pos.getY();
         int z = pos.getZ();
         return PaleglowmushroomBlockValidPlacementConditionProcedure.execute(world, (double)x, (double)y, (double)z);
      } else {
         return super.canSurvive(blockstate, worldIn, pos);
      }
   }

   public BlockState updateShape(BlockState state, Direction facing, BlockState facingState, LevelAccessor world, BlockPos currentPos, BlockPos facingPos) {
      return !state.canSurvive(world, currentPos) ? Blocks.AIR.defaultBlockState() : super.updateShape(state, facing, facingState, world, currentPos, facingPos);
   }

   public void onPlace(BlockState blockstate, Level world, BlockPos pos, BlockState oldState, boolean moving) {
      super.onPlace(blockstate, world, pos, oldState, moving);
      PaleglowmushroomBlockAddedProcedure.execute(world, (double)pos.getX(), (double)pos.getY(), (double)pos.getZ());
   }
}
