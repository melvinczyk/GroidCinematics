package com.groid.cinematics.added.mebahel.dwarven.block.block.custom;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.block.state.BlockBehaviour;
import org.jetbrains.annotations.Nullable;

public class DwarvenMetalPipeBlock extends Block {
   public static final BooleanProperty CONNECTED_SIDE = BooleanProperty.create("connected_side");
   public static final DirectionProperty FACING = BlockStateProperties.FACING;
   public static final BooleanProperty FRONT_CONNECTED = BooleanProperty.create("front_connected");
   public static final BooleanProperty BACK_CONNECTED = BooleanProperty.create("back_connected");
   public static final BooleanProperty SMOOTH = BooleanProperty.create("smooth");
   private static final VoxelShape NORTH_SHAPE = Shapes.box(0.125D, 0.125D, 0.1875D, 0.875D, 0.875D, 1.0D);
   private static final VoxelShape NORTH_SMOOTH = Shapes.box(0.125D, 0.125D, 0.0D, 0.875D, 0.875D, 1.0D);
   private static final VoxelShape NORTH_BACK_SMOOTH_SIDE = Shapes.box(0.125D, 0.125D, 0.125D, 0.875D, 0.875D, 1.0D);
   private static final VoxelShape NORTH_BACK = Shapes.box(0.125D, 0.125D, 0.0D, 0.875D, 0.875D, 1.125D);
   private static final VoxelShape NORTH_BACK_SMOOTH_TOP = Shapes.box(0.125D, 0.125D, 0.125D, 0.875D, 0.875D, 1.125D);
   private static final VoxelShape NORTH_BACK_SMOOTH = Shapes.box(0.125D, 0.125D, 0.0D, 0.875D, 0.875D, 1.125D);
   private static final VoxelShape NORTH_FRONT = Shapes.box(0.125D, 0.125D, -0.125D, 0.875D, 0.875D, 1.0D);
   private static final VoxelShape UP_BACK_SMOOTH_TOP = Shapes.box(0.125D, -0.125D, 0.125D, 0.875D, 0.875D, 0.875D);
   private static final VoxelShape UP_BACK_SMOOTH_SIDE = Shapes.box(0.125D, 0.0D, 0.125D, 0.875D, 0.875D, 0.875D);
   private static final VoxelShape UP_BACK = Shapes.box(0.125D, -0.125D, 0.125D, 0.875D, 0.875D, 0.875D);
   private static final VoxelShape UP_BACK_SMOOTH = Shapes.box(0.125D, -0.125D, 0.125D, 0.875D, 1.0D, 0.875D);
   private static final VoxelShape UP_SHAPE = Shapes.box(0.125D, 0.0D, 0.125D, 0.875D, 0.875D, 0.875D);
   private static final VoxelShape DOWN_DOUBLE = Shapes.box(0.125D, -0.125D, 0.125D, 0.875D, 1.125D, 0.875D);
   private static final VoxelShape SOUTH_SHAPE = Shapes.box(0.125D, 0.125D, 0.0D, 0.875D, 0.875D, 0.875D);
   private static final VoxelShape SOUTH_BACK = Shapes.box(0.125D, 0.125D, -0.125D, 0.875D, 0.875D, 0.875D);
   private static final VoxelShape SOUTH_BACK_SMOOTH = Shapes.box(0.125D, 0.125D, -0.125D, 0.875D, 0.875D, 1.0D);
   private static final VoxelShape SOUTH_BACK_SMOOTH_SIDE = Shapes.box(0.125D, 0.125D, 0.0D, 0.875D, 0.875D, 0.875D);
   private static final VoxelShape SOUTH_BACK_SMOOTH_TOP = Shapes.box(0.125D, 0.125D, -0.125D, 0.875D, 0.875D, 0.875D);
   private static final VoxelShape EAST_SHAPE = Shapes.box(0.0D, 0.125D, 0.125D, 0.875D, 0.875D, 0.875D);
   private static final VoxelShape EAST_BACK = Shapes.box(-0.125D, 0.125D, 0.125D, 0.875D, 0.875D, 0.875D);
   private static final VoxelShape EAST_BACK_SMOOTH = Shapes.box(-0.125D, 0.125D, 0.125D, 1.0D, 0.875D, 0.875D);
   private static final VoxelShape EAST_SMOOTH = Shapes.box(0.0D, 0.125D, 0.125D, 1.0D, 0.875D, 0.875D);
   private static final VoxelShape EAST_BACK_SMOOTH_SIDE = Shapes.box(0.0D, 0.125D, 0.125D, 0.875D, 0.875D, 0.875D);
   private static final VoxelShape EAST_DOUBLE = Shapes.box(-0.125D, 0.125D, 0.125D, 1.125D, 0.875D, 0.875D);
   private static final VoxelShape EAST_FRONT = Shapes.box(0.0D, 0.125D, 0.125D, 1.125D, 0.875D, 0.875D);
   private static final VoxelShape WEST_BACK_SMOOTH_SIDE = Shapes.box(0.125D, 0.125D, 0.125D, 1.0D, 0.875D, 0.875D);
   private static final VoxelShape WEST_BACK_SMOOTH = Shapes.box(0.0D, 0.125D, 0.125D, 1.125D, 0.875D, 0.875D);
   private static final VoxelShape DOWN_SHAPE = Shapes.box(0.125D, 0.0D, 0.125D, 0.875D, 1.0D, 0.875D);
   private static final VoxelShape DOWN_BACK = Shapes.box(0.125D, 0.0D, 0.125D, 0.875D, 1.125D, 0.875D);
   private static final VoxelShape DOWN_BACK_SMOOTH = Shapes.box(0.125D, 0.0D, 0.125D, 0.875D, 1.125D, 0.875D);
   private static final VoxelShape DOWN_BACK_SMOOTH_TOP = Shapes.box(0.125D, 0.0D, 0.125D, 0.875D, 0.875D, 0.875D);
   private static final VoxelShape DOWN_BACK_SMOOTH_SIDE = Shapes.box(0.125D, 0.125D, 0.125D, 0.875D, 1.0D, 0.875D);
   private static final VoxelShape WEST_SHAPE = Shapes.box(0.125D, 0.125D, 0.125D, 1.0D, 0.875D, 0.875D);
   private static final VoxelShape WEST_BACK = Shapes.box(0.125D, 0.125D, 0.125D, 1.125D, 0.875D, 0.875D);
   private static final VoxelShape UP_FRONT = Shapes.box(0.125D, 0.125D, 0.125D, 0.875D, 1.0D, 0.875D);
   private static final VoxelShape DOWN_FRONT = Shapes.box(0.125D, -0.125D, 0.125D, 0.875D, 0.875D, 0.875D);
   private static final VoxelShape SOUTH_FRONT = Shapes.box(0.125D, 0.125D, 0.125D, 0.875D, 0.875D, 1.125D);
   private static final VoxelShape WEST_FRONT = Shapes.box(-0.125D, 0.125D, 0.125D, 0.875D, 0.875D, 0.875D);
   private static final VoxelShape NORTH_DOUBLE = Shapes.box(0.125D, 0.125D, -0.125D, 0.875D, 0.875D, 1.125D);
   private static final VoxelShape WEST_BACK_SMOOTH_TOP = Shapes.box(0.125D, 0.125D, 0.125D, 1.125D, 0.875D, 0.875D);
   private static final VoxelShape DOWN_SMOOTH = Shapes.box(0.125D, 0.0D, 0.125D, 0.875D, 1.0D, 0.875D);
   private static final VoxelShape EAST_BACK_SMOOTH_TOP = Shapes.box(-0.125D, 0.125D, 0.125D, 0.875D, 0.875D, 0.875D);

   public DwarvenMetalPipeBlock(BlockBehaviour.Properties settings) {
      super(settings);
      this.registerDefaultState((BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.stateDefinition.any()).setValue(FACING, Direction.NORTH)).setValue(FRONT_CONNECTED, false)).setValue(BACK_CONNECTED, false)).setValue(SMOOTH, false));
   }

   protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
      builder.add(new Property[]{FACING, FRONT_CONNECTED, BACK_CONNECTED, SMOOTH, CONNECTED_SIDE});
   }

   public BlockState getStateForPlacement(BlockPlaceContext ctx) {
      Direction dir = ctx.getClickedFace();
      BlockPos pos = ctx.getClickedPos();
      LevelAccessor world = ctx.getLevel();
      return (BlockState)((BlockState)((BlockState)((BlockState)((BlockState)this.defaultBlockState().setValue(FACING, dir)).setValue(FRONT_CONNECTED, this.canConnectFront(world, pos, dir))).setValue(BACK_CONNECTED, this.canConnectBack(world, pos, dir))).setValue(SMOOTH, this.isSmooth(world, pos, dir))).setValue(CONNECTED_SIDE, this.hasSideConnection(world, pos, dir));
   }

   public void setPlacedBy(Level world, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack itemStack) {
      super.setPlacedBy(world, pos, state, placer, itemStack);

      for(Direction dir : Direction.values()) {
         BlockPos neighborPos = pos.relative(dir);
         BlockState neighborState = world.getBlockState(neighborPos);
         if (neighborState.getBlock() instanceof DwarvenMetalPipeBlock) {
            BlockState updated = (BlockState)((BlockState)((BlockState)((BlockState)neighborState.setValue(FRONT_CONNECTED, this.canConnectFront(world, neighborPos, (Direction)neighborState.getValue(FACING)))).setValue(BACK_CONNECTED, this.canConnectBack(world, neighborPos, (Direction)neighborState.getValue(FACING)))).setValue(SMOOTH, this.isSmooth(world, neighborPos, (Direction)neighborState.getValue(FACING)))).setValue(CONNECTED_SIDE, this.hasSideConnection(world, neighborPos, (Direction)neighborState.getValue(FACING)));
            world.setBlockAndUpdate(neighborPos, updated);
         }
      }

   }

   public BlockState updateShape(BlockState state, Direction dir, BlockState neighborState, LevelAccessor world, BlockPos pos, BlockPos neighborPos) {
      Direction facing = (Direction)state.getValue(FACING);
      BlockState newState = (BlockState)((BlockState)((BlockState)((BlockState)state.setValue(FRONT_CONNECTED, this.canConnectFront(world, pos, facing))).setValue(BACK_CONNECTED, this.canConnectBack(world, pos, facing))).setValue(SMOOTH, this.isSmooth(world, pos, facing))).setValue(CONNECTED_SIDE, this.hasSideConnection(world, pos, facing));
      if (!world.isClientSide()) {
         world.scheduleTick(pos, this, 1);
      }

      return newState;
   }

   private boolean canConnectFront(BlockGetter world, BlockPos pos, Direction dir) {
      BlockState target = world.getBlockState(pos.relative(dir));
      return (target.getBlock() instanceof DwarvenMetalPipeBlock || target.getBlock() instanceof DwemerMetalPipeGearBlock) && target.getValue(FACING) != dir && target.getValue(FACING) != dir.getOpposite();
   }

   private boolean canConnectBack(BlockGetter world, BlockPos pos, Direction dir) {
      BlockState target = world.getBlockState(pos.relative(dir.getOpposite()));
      return (target.getBlock() instanceof DwarvenMetalPipeBlock || target.getBlock() instanceof DwemerMetalPipeGearBlock) && target.getValue(FACING) != dir && target.getValue(FACING) != dir.getOpposite();
   }

   private boolean isSmooth(BlockGetter world, BlockPos pos, Direction dir) {
      BlockState target = world.getBlockState(pos.relative(dir));
      return (target.getBlock() instanceof DwarvenMetalPipeBlock || target.getBlock() instanceof DwemerMetalPipeGearBlock) && target.getValue(FACING) == dir && !this.canConnectFront(world, pos, dir);
   }

   private boolean hasSideConnection(LevelAccessor world, BlockPos pos, Direction facing) {
      for(Direction dir : Direction.values()) {
         if (dir.getAxis() != facing.getAxis()) {
            BlockPos neighborPos = pos.relative(dir);
            BlockState neighborState = world.getBlockState(neighborPos);
            if (neighborState.getBlock() instanceof DwarvenMetalPipeBlock || neighborState.getBlock() instanceof DwemerMetalPipeGearBlock) {
               Direction neighborFacing = (Direction)neighborState.getValue(FACING);
               if (neighborFacing.getAxis() != facing.getAxis()) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   public BlockState rotate(BlockState state, Rotation rotation) {
      return (BlockState)state.setValue(FACING, rotation.rotate((Direction)state.getValue(FACING)));
   }

   public BlockState mirror(BlockState state, Mirror mirror) {
      return this.rotate(state, mirror.getRotation((Direction)state.getValue(FACING)));
   }

   public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      Direction facing = (Direction)state.getValue(FACING);
      boolean front = state.getValue(FRONT_CONNECTED);
      boolean back = state.getValue(BACK_CONNECTED);
      boolean smooth = state.getValue(SMOOTH);
      boolean connected_side = state.getValue(CONNECTED_SIDE);
      if (connected_side && !front && !back && !smooth) {
         VoxelShape var16;
         switch (facing) {
            case DOWN:
               var16 = DOWN_BACK_SMOOTH_SIDE;
               break;
            case UP:
               var16 = UP_BACK_SMOOTH_SIDE;
               break;
            case NORTH:
               var16 = NORTH_BACK_SMOOTH_SIDE;
               break;
            case SOUTH:
               var16 = SOUTH_BACK_SMOOTH_SIDE;
               break;
            case EAST:
               var16 = EAST_BACK_SMOOTH_SIDE;
               break;
            case WEST:
               var16 = WEST_BACK_SMOOTH_SIDE;
               break;
            default:
               throw new IncompatibleClassChangeError();
         }

         return var16;
      } else if (connected_side && back && !front && !smooth) {
         VoxelShape var15;
         switch (facing) {
            case DOWN:
               var15 = DOWN_BACK_SMOOTH_TOP;
               break;
            case UP:
               var15 = UP_BACK_SMOOTH_TOP;
               break;
            case NORTH:
               var15 = NORTH_BACK_SMOOTH_TOP;
               break;
            case SOUTH:
               var15 = SOUTH_BACK_SMOOTH_TOP;
               break;
            case EAST:
               var15 = EAST_BACK_SMOOTH_TOP;
               break;
            case WEST:
               var15 = WEST_BACK_SMOOTH_TOP;
               break;
            default:
               throw new IncompatibleClassChangeError();
         }

         return var15;
      } else if (smooth && back) {
         VoxelShape var14;
         switch (facing) {
            case DOWN:
               var14 = DOWN_BACK_SMOOTH;
               break;
            case UP:
               var14 = UP_BACK_SMOOTH;
               break;
            case NORTH:
               var14 = NORTH_BACK_SMOOTH;
               break;
            case SOUTH:
               var14 = SOUTH_BACK_SMOOTH;
               break;
            case EAST:
               var14 = EAST_BACK_SMOOTH;
               break;
            case WEST:
               var14 = WEST_BACK_SMOOTH;
               break;
            default:
               throw new IncompatibleClassChangeError();
         }

         return var14;
      } else if (smooth) {
         VoxelShape var13;
         switch (facing) {
            case DOWN:
            case UP:
               var13 = DOWN_SMOOTH;
               break;
            case NORTH:
            case SOUTH:
               var13 = NORTH_SMOOTH;
               break;
            case EAST:
            case WEST:
               var13 = EAST_SMOOTH;
               break;
            default:
               throw new IncompatibleClassChangeError();
         }

         return var13;
      } else if (front && back) {
         VoxelShape var12;
         switch (facing) {
            case DOWN:
            case UP:
               var12 = DOWN_DOUBLE;
               break;
            case NORTH:
            case SOUTH:
               var12 = NORTH_DOUBLE;
               break;
            case EAST:
            case WEST:
               var12 = EAST_DOUBLE;
               break;
            default:
               throw new IncompatibleClassChangeError();
         }

         return var12;
      } else if (front) {
         VoxelShape var11;
         switch (facing) {
            case DOWN:
               var11 = DOWN_FRONT;
               break;
            case UP:
               var11 = UP_FRONT;
               break;
            case NORTH:
               var11 = NORTH_FRONT;
               break;
            case SOUTH:
               var11 = SOUTH_FRONT;
               break;
            case EAST:
               var11 = EAST_FRONT;
               break;
            case WEST:
               var11 = WEST_FRONT;
               break;
            default:
               throw new IncompatibleClassChangeError();
         }

         return var11;
      } else if (back) {
         VoxelShape var10;
         switch (facing) {
            case DOWN:
               var10 = DOWN_BACK;
               break;
            case UP:
               var10 = UP_BACK;
               break;
            case NORTH:
               var10 = NORTH_BACK;
               break;
            case SOUTH:
               var10 = SOUTH_BACK;
               break;
            case EAST:
               var10 = EAST_BACK;
               break;
            case WEST:
               var10 = WEST_BACK;
               break;
            default:
               throw new IncompatibleClassChangeError();
         }

         return var10;
      } else {
         VoxelShape var10000;
         switch (facing) {
            case DOWN:
               var10000 = DOWN_SHAPE;
               break;
            case UP:
               var10000 = UP_SHAPE;
               break;
            case NORTH:
               var10000 = NORTH_SHAPE;
               break;
            case SOUTH:
               var10000 = SOUTH_SHAPE;
               break;
            case EAST:
               var10000 = EAST_SHAPE;
               break;
            case WEST:
               var10000 = WEST_SHAPE;
               break;
            default:
               throw new IncompatibleClassChangeError();
         }

         return var10000;
      }
   }
}
