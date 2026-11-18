package com.groid.cinematics.added.specialmobs.entity.ai;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;

public class FluidPathNavigator extends GroundPathNavigation {
   private final boolean waterWalkable;
   private final boolean lavaWalkable;

   public FluidPathNavigator(Mob entity, Level level, boolean water, boolean lava) {
      super(entity, level);
      this.waterWalkable = water;
      this.lavaWalkable = lava;
   }

   protected PathFinder createPathFinder(int maxPathSize) {
      this.nodeEvaluator = new WalkNodeEvaluator();
      return new PathFinder(this.nodeEvaluator, maxPathSize);
   }

   protected boolean hasValidPathType(BlockPathTypes type) {
      return this.waterWalkable && (type == BlockPathTypes.WATER || type == BlockPathTypes.WATER_BORDER) || this.lavaWalkable && (type == BlockPathTypes.LAVA || type == BlockPathTypes.DAMAGE_FIRE || type == BlockPathTypes.DANGER_FIRE) || super.hasValidPathType(type);
   }

   public boolean isStableDestination(BlockPos pos) {
      BlockState block = this.level.getBlockState(pos);
      return this.waterWalkable && block.is(Blocks.WATER) || this.lavaWalkable && block.is(Blocks.LAVA) || super.isStableDestination(pos);
   }
}
