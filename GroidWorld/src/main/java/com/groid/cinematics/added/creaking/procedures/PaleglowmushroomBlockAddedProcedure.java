package com.groid.cinematics.added.creaking.procedures;

import com.google.common.collect.UnmodifiableIterator;
import java.util.Map;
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

public class PaleglowmushroomBlockAddedProcedure {
   public static void execute(LevelAccessor world, double x, double y, double z) {
      double direction = 0.0D;
      if (world.getBlockState(BlockPos.containing(x, y, z - 1.0D)).canOcclude()) {
         BlockPos _bp = BlockPos.containing(x, y, z);
         BlockState _bs = ((Block)CkBlocks.PALEGLOWMUSHROOMWALL.get()).defaultBlockState();
         BlockState _bso = world.getBlockState(_bp);
         UnmodifiableIterator _props = _bso.getValues().entrySet().iterator();

         while(_props.hasNext()) {
            Map.Entry<Property<?>, Comparable<?>> entry = (Map.Entry)_props.next();
            Property _property = _bs.getBlock().getStateDefinition().getProperty(((Property)entry.getKey()).getName());
            if (_property != null && _bs.getValue(_property) != null) {
               try {
                  _bs = (BlockState)_bs.setValue(_property, (Comparable)entry.getValue());
               } catch (Exception var23) {
               }
            }
         }

         world.setBlock(_bp, _bs, 3);
         Direction _dir = Direction.SOUTH;
         BlockPos _pos = BlockPos.containing(x, y, z);
         _bso = world.getBlockState(_pos);
         Property<?> _property = _bso.getBlock().getStateDefinition().getProperty("facing");
         if (_property instanceof DirectionProperty) {
            DirectionProperty _dp = (DirectionProperty)_property;
            if (_dp.getPossibleValues().contains(_dir)) {
               world.setBlock(_pos, (BlockState)_bso.setValue(_dp, _dir), 3);
               return;
            }
         }

         _property = _bso.getBlock().getStateDefinition().getProperty("axis");
         if (_property instanceof EnumProperty) {
            EnumProperty _ap = (EnumProperty)_property;
            if (_ap.getPossibleValues().contains(_dir.getAxis())) {
               world.setBlock(_pos, (BlockState)_bso.setValue(_ap, _dir.getAxis()), 3);
            }
         }
      } else if (world.getBlockState(BlockPos.containing(x, y, z + 1.0D)).canOcclude()) {
         BlockPos _bp = BlockPos.containing(x, y, z);
         BlockState _bs = ((Block)CkBlocks.PALEGLOWMUSHROOMWALL.get()).defaultBlockState();
         BlockState _bso = world.getBlockState(_bp);
         UnmodifiableIterator var72 = _bso.getValues().entrySet().iterator();

         while(var72.hasNext()) {
            Map.Entry<Property<?>, Comparable<?>> entry = (Map.Entry)var72.next();
            Property _property = _bs.getBlock().getStateDefinition().getProperty(((Property)entry.getKey()).getName());
            if (_property != null && _bs.getValue(_property) != null) {
               try {
                  _bs = (BlockState)_bs.setValue(_property, (Comparable)entry.getValue());
               } catch (Exception var22) {
               }
            }
         }

         world.setBlock(_bp, _bs, 3);
         Direction _dir = Direction.NORTH;
         BlockPos _pos = BlockPos.containing(x, y, z);
         _bso = world.getBlockState(_pos);
         Property<?> _property = _bso.getBlock().getStateDefinition().getProperty("facing");
         if (_property instanceof DirectionProperty) {
            DirectionProperty _dp = (DirectionProperty)_property;
            if (_dp.getPossibleValues().contains(_dir)) {
               world.setBlock(_pos, (BlockState)_bso.setValue(_dp, _dir), 3);
               return;
            }
         }

         _property = _bso.getBlock().getStateDefinition().getProperty("axis");
         if (_property instanceof EnumProperty) {
            EnumProperty _ap = (EnumProperty)_property;
            if (_ap.getPossibleValues().contains(_dir.getAxis())) {
               world.setBlock(_pos, (BlockState)_bso.setValue(_ap, _dir.getAxis()), 3);
            }
         }
      } else if (world.getBlockState(BlockPos.containing(x + 1.0D, y, z)).canOcclude()) {
         BlockPos _bp = BlockPos.containing(x, y, z);
         BlockState _bs = ((Block)CkBlocks.PALEGLOWMUSHROOMWALL.get()).defaultBlockState();
         BlockState _bso = world.getBlockState(_bp);
         UnmodifiableIterator var75 = _bso.getValues().entrySet().iterator();

         while(var75.hasNext()) {
            Map.Entry<Property<?>, Comparable<?>> entry = (Map.Entry)var75.next();
            Property _property = _bs.getBlock().getStateDefinition().getProperty(((Property)entry.getKey()).getName());
            if (_property != null && _bs.getValue(_property) != null) {
               try {
                  _bs = (BlockState)_bs.setValue(_property, (Comparable)entry.getValue());
               } catch (Exception var21) {
               }
            }
         }

         world.setBlock(_bp, _bs, 3);
         Direction _dir = Direction.WEST;
         BlockPos _pos = BlockPos.containing(x, y, z);
         _bso = world.getBlockState(_pos);
         Property<?> _property = _bso.getBlock().getStateDefinition().getProperty("facing");
         if (_property instanceof DirectionProperty) {
            DirectionProperty _dp = (DirectionProperty)_property;
            if (_dp.getPossibleValues().contains(_dir)) {
               world.setBlock(_pos, (BlockState)_bso.setValue(_dp, _dir), 3);
               return;
            }
         }

         _property = _bso.getBlock().getStateDefinition().getProperty("axis");
         if (_property instanceof EnumProperty) {
            EnumProperty _ap = (EnumProperty)_property;
            if (_ap.getPossibleValues().contains(_dir.getAxis())) {
               world.setBlock(_pos, (BlockState)_bso.setValue(_ap, _dir.getAxis()), 3);
            }
         }
      } else if (world.getBlockState(BlockPos.containing(x - 1.0D, y, z)).canOcclude()) {
         BlockPos _bp = BlockPos.containing(x, y, z);
         BlockState _bs = ((Block)CkBlocks.PALEGLOWMUSHROOMWALL.get()).defaultBlockState();
         BlockState _bso = world.getBlockState(_bp);
         UnmodifiableIterator var78 = _bso.getValues().entrySet().iterator();

         while(var78.hasNext()) {
            Map.Entry<Property<?>, Comparable<?>> entry = (Map.Entry)var78.next();
            Property _property = _bs.getBlock().getStateDefinition().getProperty(((Property)entry.getKey()).getName());
            if (_property != null && _bs.getValue(_property) != null) {
               try {
                  _bs = (BlockState)_bs.setValue(_property, (Comparable)entry.getValue());
               } catch (Exception var20) {
               }
            }
         }

         world.setBlock(_bp, _bs, 3);
         Direction _dir = Direction.EAST;
         BlockPos _pos = BlockPos.containing(x, y, z);
         _bso = world.getBlockState(_pos);
         Property<?> _property = _bso.getBlock().getStateDefinition().getProperty("facing");
         if (_property instanceof DirectionProperty) {
            DirectionProperty _dp = (DirectionProperty)_property;
            if (_dp.getPossibleValues().contains(_dir)) {
               world.setBlock(_pos, (BlockState)_bso.setValue(_dp, _dir), 3);
               return;
            }
         }

         _property = _bso.getBlock().getStateDefinition().getProperty("axis");
         if (_property instanceof EnumProperty) {
            EnumProperty _ap = (EnumProperty)_property;
            if (_ap.getPossibleValues().contains(_dir.getAxis())) {
               world.setBlock(_pos, (BlockState)_bso.setValue(_ap, _dir.getAxis()), 3);
            }
         }
      } else {
         direction = (double)Mth.nextInt(RandomSource.create(), 1, 4);
         if (direction == 1.0D) {
            BlockPos _bp = BlockPos.containing(x, y, z);
            BlockState _bs = ((Block)CkBlocks.PALEGLOWMUSHROOM.get()).defaultBlockState();
            BlockState _bso = world.getBlockState(_bp);
            UnmodifiableIterator var81 = _bso.getValues().entrySet().iterator();

            while(var81.hasNext()) {
               Map.Entry<Property<?>, Comparable<?>> entry = (Map.Entry)var81.next();
               Property _property = _bs.getBlock().getStateDefinition().getProperty(((Property)entry.getKey()).getName());
               if (_property != null && _bs.getValue(_property) != null) {
                  try {
                     _bs = (BlockState)_bs.setValue(_property, (Comparable)entry.getValue());
                  } catch (Exception var19) {
                  }
               }
            }

            world.setBlock(_bp, _bs, 3);
            Direction _dir = Direction.SOUTH;
            BlockPos _pos = BlockPos.containing(x, y, z);
            _bso = world.getBlockState(_pos);
            Property<?> _property = _bso.getBlock().getStateDefinition().getProperty("facing");
            if (_property instanceof DirectionProperty) {
               DirectionProperty _dp = (DirectionProperty)_property;
               if (_dp.getPossibleValues().contains(_dir)) {
                  world.setBlock(_pos, (BlockState)_bso.setValue(_dp, _dir), 3);
                  return;
               }
            }

            _property = _bso.getBlock().getStateDefinition().getProperty("axis");
            if (_property instanceof EnumProperty) {
               EnumProperty _ap = (EnumProperty)_property;
               if (_ap.getPossibleValues().contains(_dir.getAxis())) {
                  world.setBlock(_pos, (BlockState)_bso.setValue(_ap, _dir.getAxis()), 3);
               }
            }
         } else if (direction == 2.0D) {
            BlockPos _bp = BlockPos.containing(x, y, z);
            BlockState _bs = ((Block)CkBlocks.PALEGLOWMUSHROOM.get()).defaultBlockState();
            BlockState _bso = world.getBlockState(_bp);
            UnmodifiableIterator var84 = _bso.getValues().entrySet().iterator();

            while(var84.hasNext()) {
               Map.Entry<Property<?>, Comparable<?>> entry = (Map.Entry)var84.next();
               Property _property = _bs.getBlock().getStateDefinition().getProperty(((Property)entry.getKey()).getName());
               if (_property != null && _bs.getValue(_property) != null) {
                  try {
                     _bs = (BlockState)_bs.setValue(_property, (Comparable)entry.getValue());
                  } catch (Exception var18) {
                  }
               }
            }

            world.setBlock(_bp, _bs, 3);
            Direction _dir = Direction.NORTH;
            BlockPos _pos = BlockPos.containing(x, y, z);
            _bso = world.getBlockState(_pos);
            Property<?> _property = _bso.getBlock().getStateDefinition().getProperty("facing");
            if (_property instanceof DirectionProperty) {
               DirectionProperty _dp = (DirectionProperty)_property;
               if (_dp.getPossibleValues().contains(_dir)) {
                  world.setBlock(_pos, (BlockState)_bso.setValue(_dp, _dir), 3);
                  return;
               }
            }

            _property = _bso.getBlock().getStateDefinition().getProperty("axis");
            if (_property instanceof EnumProperty) {
               EnumProperty _ap = (EnumProperty)_property;
               if (_ap.getPossibleValues().contains(_dir.getAxis())) {
                  world.setBlock(_pos, (BlockState)_bso.setValue(_ap, _dir.getAxis()), 3);
               }
            }
         } else if (direction == 3.0D) {
            BlockPos _bp = BlockPos.containing(x, y, z);
            BlockState _bs = ((Block)CkBlocks.PALEGLOWMUSHROOM.get()).defaultBlockState();
            BlockState _bso = world.getBlockState(_bp);
            UnmodifiableIterator var87 = _bso.getValues().entrySet().iterator();

            while(var87.hasNext()) {
               Map.Entry<Property<?>, Comparable<?>> entry = (Map.Entry)var87.next();
               Property _property = _bs.getBlock().getStateDefinition().getProperty(((Property)entry.getKey()).getName());
               if (_property != null && _bs.getValue(_property) != null) {
                  try {
                     _bs = (BlockState)_bs.setValue(_property, (Comparable)entry.getValue());
                  } catch (Exception var17) {
                  }
               }
            }

            world.setBlock(_bp, _bs, 3);
            Direction _dir = Direction.EAST;
            BlockPos _pos = BlockPos.containing(x, y, z);
            _bso = world.getBlockState(_pos);
            Property<?> _property = _bso.getBlock().getStateDefinition().getProperty("facing");
            if (_property instanceof DirectionProperty) {
               DirectionProperty _dp = (DirectionProperty)_property;
               if (_dp.getPossibleValues().contains(_dir)) {
                  world.setBlock(_pos, (BlockState)_bso.setValue(_dp, _dir), 3);
                  return;
               }
            }

            _property = _bso.getBlock().getStateDefinition().getProperty("axis");
            if (_property instanceof EnumProperty) {
               EnumProperty _ap = (EnumProperty)_property;
               if (_ap.getPossibleValues().contains(_dir.getAxis())) {
                  world.setBlock(_pos, (BlockState)_bso.setValue(_ap, _dir.getAxis()), 3);
               }
            }
         } else if (direction == 4.0D) {
            BlockPos _bp = BlockPos.containing(x, y, z);
            BlockState _bs = ((Block)CkBlocks.PALEGLOWMUSHROOM.get()).defaultBlockState();
            BlockState _bso = world.getBlockState(_bp);
            UnmodifiableIterator var90 = _bso.getValues().entrySet().iterator();

            while(var90.hasNext()) {
               Map.Entry<Property<?>, Comparable<?>> entry = (Map.Entry)var90.next();
               Property _property = _bs.getBlock().getStateDefinition().getProperty(((Property)entry.getKey()).getName());
               if (_property != null && _bs.getValue(_property) != null) {
                  try {
                     _bs = (BlockState)_bs.setValue(_property, (Comparable)entry.getValue());
                  } catch (Exception var16) {
                  }
               }
            }

            world.setBlock(_bp, _bs, 3);
            Direction _dir = Direction.WEST;
            BlockPos _pos = BlockPos.containing(x, y, z);
            _bso = world.getBlockState(_pos);
            Property<?> _property = _bso.getBlock().getStateDefinition().getProperty("facing");
            if (_property instanceof DirectionProperty) {
               DirectionProperty _dp = (DirectionProperty)_property;
               if (_dp.getPossibleValues().contains(_dir)) {
                  world.setBlock(_pos, (BlockState)_bso.setValue(_dp, _dir), 3);
                  return;
               }
            }

            _property = _bso.getBlock().getStateDefinition().getProperty("axis");
            if (_property instanceof EnumProperty) {
               EnumProperty _ap = (EnumProperty)_property;
               if (_ap.getPossibleValues().contains(_dir.getAxis())) {
                  world.setBlock(_pos, (BlockState)_bso.setValue(_ap, _dir.getAxis()), 3);
               }
            }
         }
      }

   }
}
