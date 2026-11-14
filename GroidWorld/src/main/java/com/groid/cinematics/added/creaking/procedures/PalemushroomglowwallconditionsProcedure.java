package com.groid.cinematics.added.creaking.procedures;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;

public class PalemushroomglowwallconditionsProcedure {
   public static boolean execute(LevelAccessor world, double x, double y, double z, BlockState blockstate) {
      if (((new Object() {
         public Direction getDirection(BlockState _bs) {
            Property<?> _prop = _bs.getBlock().getStateDefinition().getProperty("facing");
            if (_prop instanceof DirectionProperty _dp) {
               return (Direction)_bs.getValue(_dp);
            } else {
               _prop = _bs.getBlock().getStateDefinition().getProperty("axis");
               if (_prop instanceof EnumProperty _ep) {
                  if (_ep.getPossibleValues().toArray()[0] instanceof Direction.Axis) {
                     return Direction.fromAxisAndDirection((Direction.Axis)_bs.getValue(_ep), AxisDirection.POSITIVE);
                  }
               }

               return Direction.NORTH;
            }
         }
      })).getDirection(blockstate) == Direction.NORTH) {
         if (world.isEmptyBlock(BlockPos.containing(x, y, z - 1.0D))) {
            return false;
         }
      } else if (((new Object() {
         public Direction getDirection(BlockState _bs) {
            Property<?> _prop = _bs.getBlock().getStateDefinition().getProperty("facing");
            if (_prop instanceof DirectionProperty _dp) {
               return (Direction)_bs.getValue(_dp);
            } else {
               _prop = _bs.getBlock().getStateDefinition().getProperty("axis");
               if (_prop instanceof EnumProperty _ep) {
                  if (_ep.getPossibleValues().toArray()[0] instanceof Direction.Axis) {
                     return Direction.fromAxisAndDirection((Direction.Axis)_bs.getValue(_ep), AxisDirection.POSITIVE);
                  }
               }

               return Direction.NORTH;
            }
         }
      })).getDirection(blockstate) == Direction.SOUTH) {
         if (world.isEmptyBlock(BlockPos.containing(x, y, z + 1.0D))) {
            return false;
         }
      } else if (((new Object() {
         public Direction getDirection(BlockState _bs) {
            Property<?> _prop = _bs.getBlock().getStateDefinition().getProperty("facing");
            if (_prop instanceof DirectionProperty _dp) {
               return (Direction)_bs.getValue(_dp);
            } else {
               _prop = _bs.getBlock().getStateDefinition().getProperty("axis");
               if (_prop instanceof EnumProperty _ep) {
                  if (_ep.getPossibleValues().toArray()[0] instanceof Direction.Axis) {
                     return Direction.fromAxisAndDirection((Direction.Axis)_bs.getValue(_ep), AxisDirection.POSITIVE);
                  }
               }

               return Direction.NORTH;
            }
         }
      })).getDirection(blockstate) == Direction.EAST) {
         if (world.isEmptyBlock(BlockPos.containing(x - 1.0D, y, z))) {
            return false;
         }
      } else if (((new Object() {
         public Direction getDirection(BlockState _bs) {
            Property<?> _prop = _bs.getBlock().getStateDefinition().getProperty("facing");
            if (_prop instanceof DirectionProperty _dp) {
               return (Direction)_bs.getValue(_dp);
            } else {
               _prop = _bs.getBlock().getStateDefinition().getProperty("axis");
               if (_prop instanceof EnumProperty _ep) {
                  if (_ep.getPossibleValues().toArray()[0] instanceof Direction.Axis) {
                     return Direction.fromAxisAndDirection((Direction.Axis)_bs.getValue(_ep), AxisDirection.POSITIVE);
                  }
               }

               return Direction.NORTH;
            }
         }
      })).getDirection(blockstate) == Direction.WEST && world.isEmptyBlock(BlockPos.containing(x + 1.0D, y, z))) {
         return false;
      }

      return true;
   }
}
