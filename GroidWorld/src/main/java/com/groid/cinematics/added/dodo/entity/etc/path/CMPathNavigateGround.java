package com.groid.cinematics.added.dodo.entity.etc.path;

import java.util.Objects;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.Vec3;

public class CMPathNavigateGround extends GroundPathNavigation {
   static final float EPSILON = 1.0E-8F;

   public CMPathNavigateGround(Mob mob, Level world) {
      super(mob, world);
   }

   protected PathFinder createPathFinder(int maxVisitedNodes) {
      this.nodeEvaluator = new WalkNodeEvaluator();
      this.nodeEvaluator.setCanPassDoors(true);
      return new CMPathFinder(this.nodeEvaluator, maxVisitedNodes);
   }

   protected void followThePath() {
      Path path = (Path)Objects.requireNonNull(this.path);
      Vec3 entityPos = this.getTempMobPos();
      int pathLength = path.getNodeCount();

      for(int i = path.getNextNodeIndex(); i < path.getNodeCount(); ++i) {
         if ((double)path.getNode(i).y != Math.floor(entityPos.y)) {
            pathLength = i;
            break;
         }
      }

      Vec3 base = entityPos.add((double)(-this.mob.getBbWidth() * 0.5F), 0.0D, (double)(-this.mob.getBbWidth() * 0.5F));
      Vec3 max = base.add((double)this.mob.getBbWidth(), (double)this.mob.getBbHeight(), (double)this.mob.getBbWidth());
      if (this.tryShortcut(path, new Vec3(this.mob.getX(), this.mob.getY(), this.mob.getZ()), pathLength, base, max) && (this.isAt(path, 0.5F) || this.atElevationChange(path) && this.isAt(path, this.mob.getBbWidth() * 0.5F))) {
         path.setNextNodeIndex(path.getNextNodeIndex() + 1);
      }

      this.doStuckDetection(entityPos);
   }

   private boolean isAt(Path path, float threshold) {
      Vec3 pathPos = path.getNextEntityPos(this.mob);
      return Mth.abs((float)(this.mob.getX() - pathPos.x)) < threshold && Mth.abs((float)(this.mob.getZ() - pathPos.z)) < threshold && Math.abs(this.mob.getY() - pathPos.y) < 1.0D;
   }

   private boolean atElevationChange(Path path) {
      int curr = path.getNextNodeIndex();
      int end = Math.min(path.getNodeCount(), curr + Mth.ceil(this.mob.getBbWidth() * 0.5F) + 1);
      int currY = path.getNode(curr).y;

      for(int i = curr + 1; i < end; ++i) {
         if (path.getNode(i).y != currY) {
            return true;
         }
      }

      return false;
   }

   private boolean tryShortcut(Path path, Vec3 entityPos, int pathLength, Vec3 base, Vec3 max) {
      int i = pathLength;

      Vec3 vec;
      do {
         --i;
         if (i <= path.getNextNodeIndex()) {
            return true;
         }

         vec = path.getEntityPosAtNode(this.mob, i).subtract(entityPos);
      } while(!this.sweep(vec, base, max));

      path.setNextNodeIndex(i);
      return false;
   }

   private boolean sweep(Vec3 vec, Vec3 base, Vec3 max) {
      float t = 0.0F;
      float max_t = (float)vec.length();
      if (max_t < 1.0E-8F) {
         return true;
      } else {
         float[] tr = new float[3];
         int[] ldi = new int[3];
         int[] tri = new int[3];
         int[] step = new int[3];
         float[] tDelta = new float[3];
         float[] tNext = new float[3];
         float[] normed = new float[3];

         for(int i = 0; i < 3; ++i) {
            float value = element(vec, i);
            boolean dir = value >= 0.0F;
            step[i] = dir ? 1 : -1;
            float lead = element(dir ? max : base, i);
            tr[i] = element(dir ? base : max, i);
            ldi[i] = leadEdgeToInt(lead, step[i]);
            tri[i] = trailEdgeToInt(tr[i], step[i]);
            normed[i] = value / max_t;
            tDelta[i] = Mth.abs(max_t / value);
            float dist = dir ? (float)(ldi[i] + 1) - lead : lead - (float)ldi[i];
            tNext[i] = tDelta[i] < Float.POSITIVE_INFINITY ? tDelta[i] * dist : Float.POSITIVE_INFINITY;
         }

         return true;
      }
   }

   protected boolean hasValidPathType(BlockPathTypes p_26467_) {
      if (p_26467_ == BlockPathTypes.WATER) {
         return false;
      } else if (p_26467_ == BlockPathTypes.LAVA) {
         return false;
      } else {
         return p_26467_ != BlockPathTypes.OPEN;
      }
   }

   static int leadEdgeToInt(float coord, int step) {
      return Mth.floor(coord - (float)step * 1.0E-8F);
   }

   static int trailEdgeToInt(float coord, int step) {
      return Mth.floor(coord + (float)step * 1.0E-8F);
   }

   static float element(Vec3 v, int i) {
      switch (i) {
         case 0:
            return (float)v.x;
         case 1:
            return (float)v.y;
         case 2:
            return (float)v.z;
         default:
            return 0.0F;
      }
   }
}
