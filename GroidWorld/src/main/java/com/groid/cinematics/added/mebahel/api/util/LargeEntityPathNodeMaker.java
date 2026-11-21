package com.groid.cinematics.added.mebahel.api.util;

import java.util.EnumSet;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.pathfinder.BlockPathTypes;

public class LargeEntityPathNodeMaker extends WalkNodeEvaluator {
   public BlockPathTypes getBlockPathTypes(BlockGetter world, int x, int y, int z, EnumSet<BlockPathTypes> nearbyTypes, BlockPathTypes type, BlockPos pos) {
      int xSize = Math.max(2, this.entityWidth);
      int ySize = Math.max(4, this.entityHeight);
      int zSize = Math.max(2, this.entityDepth);

      for(int dx = 0; dx < xSize; ++dx) {
         for(int dy = 0; dy < ySize; ++dy) {
            for(int dz = 0; dz < zSize; ++dz) {
               int px = x + dx;
               int py = y + dy;
               int pz = z + dz;
               BlockPathTypes nodeType = this.getBlockPathType(world, px, py, pz);
               nodeType = this.evaluateBlockPathType(world, pos, nodeType);
               if (dx == 0 && dy == 0 && dz == 0) {
                  type = nodeType;
               }

               nearbyTypes.add(nodeType);
            }
         }
      }

      return type;
   }
}
