package com.groid.cinematics.added.creaking.procedures;

import com.google.common.collect.UnmodifiableIterator;
import java.util.Map;
import com.groid.cinematics.added.creaking.CkBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

public class PaleVinesDownBlockValidPlacementConditionProcedure {
   public static boolean execute(LevelAccessor world, double x, double y, double z) {
      if (world.isEmptyBlock(BlockPos.containing(x, y + 1.0D, z))) {
         return false;
      } else {
         if (world.getFluidState(BlockPos.containing(x, y - 1.0D, z)).createLegacyBlock().getBlock() == CkBlocks.PALE_VINES_DOWN.get()) {
            BlockPos _bp = BlockPos.containing(x, y, z);
            BlockState _bs = ((Block)CkBlocks.PALE_VINES.get()).defaultBlockState();
            BlockState _bso = world.getBlockState(_bp);
            UnmodifiableIterator var10 = _bso.getValues().entrySet().iterator();

            while(var10.hasNext()) {
               Map.Entry<Property<?>, Comparable<?>> entry = (Map.Entry)var10.next();
               Property _property = _bs.getBlock().getStateDefinition().getProperty(((Property)entry.getKey()).getName());
               if (_property != null && _bs.getValue(_property) != null) {
                  try {
                     _bs = (BlockState)_bs.setValue(_property, (Comparable)entry.getValue());
                  } catch (Exception var15) {
                  }
               }
            }

            world.setBlock(_bp, _bs, 3);
         }

         if (world.getFluidState(BlockPos.containing(x, y - 1.0D, z)).createLegacyBlock().getBlock() == CkBlocks.HANGINGPALEFLOVERSDOWN.get()) {
            BlockPos _bp = BlockPos.containing(x, y, z);
            BlockState _bs = ((Block)CkBlocks.HANGINGFLOVERS.get()).defaultBlockState();
            BlockState _bso = world.getBlockState(_bp);
            UnmodifiableIterator var19 = _bso.getValues().entrySet().iterator();

            while(var19.hasNext()) {
               Map.Entry<Property<?>, Comparable<?>> entry = (Map.Entry)var19.next();
               Property _property = _bs.getBlock().getStateDefinition().getProperty(((Property)entry.getKey()).getName());
               if (_property != null && _bs.getValue(_property) != null) {
                  try {
                     _bs = (BlockState)_bs.setValue(_property, (Comparable)entry.getValue());
                  } catch (Exception var14) {
                  }
               }
            }

            world.setBlock(_bp, _bs, 3);
         }

         return true;
      }
   }
}
