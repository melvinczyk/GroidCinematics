package com.groid.cinematics.added.creaking.procedures;

import com.groid.cinematics.added.creaking.CkBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;

public class CreakingNervesOnTickUpdateProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z) {
      Direction direction = Direction.NORTH;
      double rotation = 0.0D;
      double RandomX = 0.0D;
      double RandomZ = 0.0D;
      if (Math.random() < 0.01D) {
         rotation = (double)Mth.nextInt(RandomSource.create(), 1, 4);
         if (rotation == 1.0D) {
            direction = Direction.NORTH;
         } else if (rotation == 2.0D) {
            direction = Direction.SOUTH;
         } else if (rotation == 3.0D) {
            direction = Direction.WEST;
         } else if (rotation == 4.0D) {
            direction = Direction.EAST;
         }

         RandomX = (double)Mth.nextInt(RandomSource.create(), -1, 1);
         RandomZ = (double)Mth.nextInt(RandomSource.create(), -1, 1);
         if (world.isEmptyBlock(BlockPos.containing(x + RandomX, y, z + RandomZ)) && world.getBlockState(BlockPos.containing(x + RandomX, y - 1.0D, z + RandomZ)).canOcclude() && world.getBlockState(BlockPos.containing(x + RandomX, y - 1.0D, z + RandomZ)).getBlock() != CkBlocks.CREAKING_NERVES.get()) {
            world.setBlock(BlockPos.containing(x + RandomX, y, z + RandomZ), ((Block)CkBlocks.CREAKING_NERVES.get()).defaultBlockState(), 3);
            BlockPos _pos = BlockPos.containing(x + RandomX, y, z + RandomZ);
            BlockState _bs = world.getBlockState(_pos);
            Property<?> _property = _bs.getBlock().getStateDefinition().getProperty("facing");
            if (_property instanceof DirectionProperty) {
               DirectionProperty _dp = (DirectionProperty)_property;
               if (_dp.getPossibleValues().contains(direction)) {
                  world.setBlock(_pos, (BlockState)_bs.setValue(_dp, direction), 3);
                  return;
               }
            }

            _property = _bs.getBlock().getStateDefinition().getProperty("axis");
            if (_property instanceof EnumProperty) {
               EnumProperty _ap = (EnumProperty)_property;
               if (_ap.getPossibleValues().contains(direction.getAxis())) {
                  world.setBlock(_pos, (BlockState)_bs.setValue(_ap, direction.getAxis()), 3);
               }
            }
         } else if (world.isEmptyBlock(BlockPos.containing(x + RandomX, y + 1.0D, z + RandomZ)) && world.getBlockState(BlockPos.containing(x + RandomX, y, z + RandomZ)).canOcclude() && world.getBlockState(BlockPos.containing(x + RandomX, y, z + RandomZ)).getBlock() != CkBlocks.CREAKING_NERVES.get()) {
            world.setBlock(BlockPos.containing(x + RandomX, y + 1.0D, z + RandomZ), ((Block)CkBlocks.CREAKING_NERVES.get()).defaultBlockState(), 3);
            BlockPos _pos = BlockPos.containing(x + RandomX, y + 1.0D, z + RandomZ);
            BlockState _bs = world.getBlockState(_pos);
            Property<?> _property = _bs.getBlock().getStateDefinition().getProperty("facing");
            if (_property instanceof DirectionProperty) {
               DirectionProperty _dp = (DirectionProperty)_property;
               if (_dp.getPossibleValues().contains(direction)) {
                  world.setBlock(_pos, (BlockState)_bs.setValue(_dp, direction), 3);
                  return;
               }
            }

            _property = _bs.getBlock().getStateDefinition().getProperty("axis");
            if (_property instanceof EnumProperty) {
               EnumProperty _ap = (EnumProperty)_property;
               if (_ap.getPossibleValues().contains(direction.getAxis())) {
                  world.setBlock(_pos, (BlockState)_bs.setValue(_ap, direction.getAxis()), 3);
               }
            }
         }
      }

   }
}
