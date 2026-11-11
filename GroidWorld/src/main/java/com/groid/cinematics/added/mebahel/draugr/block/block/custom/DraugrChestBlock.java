package com.groid.cinematics.added.mebahel.draugr.block.block.custom;

import com.groid.cinematics.added.mebahel.draugr.block.entity.ModBlockEntities;
import com.groid.cinematics.added.mebahel.draugr.block.entity.custom.DraugrChestBlockEntity;
import com.groid.cinematics.added.mebahel.api.block.block.custom.base.BaseChestBlock;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class DraugrChestBlock extends BaseChestBlock {
   private static final VoxelShape NORTH_SHAPE = Shapes.or(Block.box(1.0D, 0.0D, 1.0D, 15.0D, 6.0D, 15.0D), new VoxelShape[]{Block.box(14.0D, -0.075D, 0.5D, 16.0D, 5.925D, 2.5D), Block.box(14.0D, -0.075D, 13.5D, 16.0D, 5.925D, 15.5D), Block.box(0.0D, -0.075D, 13.5D, 2.0D, 5.925D, 15.5D), Block.box(0.0D, -0.075D, 0.5D, 2.0D, 5.925D, 2.5D), Block.box(1.0D, 6.0D, 1.0D, 15.0D, 12.0D, 15.0D), Block.box(7.0D, 4.5D, -0.5D, 9.0D, 7.5D, 1.5D), Block.box(1.0D, 5.0D, 0.0D, 15.0D, 7.0D, 2.0D), Block.box(1.0D, 5.0D, 14.0D, 15.0D, 7.0D, 16.0D), Block.box(-1.0D, 5.0D, 0.0D, 1.0D, 7.0D, 16.0D), Block.box(15.0D, 5.0D, 0.0D, 17.0D, 7.0D, 16.0D), Block.box(0.0D, 5.925D, 0.5D, 2.0D, 10.925D, 2.5D), Block.box(14.0D, 5.925D, 0.5D, 16.0D, 10.925D, 2.5D), Block.box(0.0D, 5.925D, 13.5D, 2.0D, 10.925D, 15.5D), Block.box(14.0D, 5.925D, 13.5D, 16.0D, 10.925D, 15.5D), Block.box(6.5D, 5.925D, 0.5D, 9.5D, 10.925D, 2.5D), Block.box(0.0D, 10.925D, 0.5D, 2.0D, 12.925D, 15.5D), Block.box(14.0D, 10.925D, 0.5D, 16.0D, 12.925D, 15.5D), Block.box(6.5D, 10.925D, 0.5D, 9.5D, 12.925D, 15.5D)});
   private static final VoxelShape EAST_SHAPE = rotateShape(Direction.EAST, NORTH_SHAPE);
   private static final VoxelShape SOUTH_SHAPE = rotateShape(Direction.SOUTH, NORTH_SHAPE);
   private static final VoxelShape WEST_SHAPE = rotateShape(Direction.WEST, NORTH_SHAPE);

   public DraugrChestBlock(BlockBehaviour.Properties settings) {
      super(settings, () -> ModBlockEntities.DRAUGR_CHEST_ENTITY, DraugrChestBlockEntity::new);
   }

   public VoxelShape getShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return this.getShapeForFacing(state);
   }

   public VoxelShape getCollisionShape(BlockState state, BlockGetter world, BlockPos pos, CollisionContext context) {
      return this.getShapeForFacing(state);
   }

   private VoxelShape getShapeForFacing(BlockState state) {
      Direction facing = state.hasProperty(HorizontalDirectionalBlock.FACING) ? (Direction)state.getValue(HorizontalDirectionalBlock.FACING) : Direction.NORTH;
      VoxelShape var10000;
      switch (facing) {
         case EAST:
            var10000 = EAST_SHAPE;
            break;
         case SOUTH:
            var10000 = SOUTH_SHAPE;
            break;
         case WEST:
            var10000 = WEST_SHAPE;
            break;
         default:
            var10000 = NORTH_SHAPE;
      }

      return var10000;
   }

   private static VoxelShape rotateShape(Direction to, VoxelShape shape) {
      if (to == Direction.NORTH) {
         return shape;
      } else {
         byte var10000;
         switch (to) {
            case EAST:
               var10000 = 1;
               break;
            case SOUTH:
               var10000 = 2;
               break;
            case WEST:
               var10000 = 3;
               break;
            default:
               var10000 = 0;
         }

         int times = var10000;
         VoxelShape current = shape;

         for(int i = 0; i < times; ++i) {
            VoxelShape[] rotated = new VoxelShape[]{Shapes.empty()};
            current.forAllBoxes((minX, minY, minZ, maxX, maxY, maxZ) -> rotated[0] = Shapes.or(rotated[0], Shapes.box(1.0D - maxZ, minY, minX, 1.0D - minZ, maxY, maxX)));
            current = rotated[0];
         }

         return current.optimize();
      }
   }
}
