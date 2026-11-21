package com.groid.cinematics.added.archaion.entities.ai.controls.pathnav;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.GroundPathNavigation;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.PathNavigationRegion;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.NodeEvaluator;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.level.pathfinder.PathFinder;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class LargeEntityPathNavigation
extends GroundPathNavigation {
    private static final float EPSILON = 1.0E-6f;

    public LargeEntityPathNavigation(Mob mob, Level level) {
        super(mob, level);
    }

    protected PathFinder createPathFinder(int maxNodes) {
        this.nodeEvaluator = new WalkNodeEvaluator();
        this.nodeEvaluator.setCanPassDoors(true);
        return new BandaidPathFinder(this.nodeEvaluator, maxNodes);
    }

    protected void followThePath() {
        Path curPath = Objects.requireNonNull(this.path);
        Vec3 tempPos = this.getTempMobPos();
        Mob e = this.mob;
        Vec3 center = tempPos.add((double)(-e.getBbWidth() * 0.5f), 0.0, (double)(-e.getBbWidth() * 0.5f));
        Vec3 maxArea = center.add((double)e.getBbWidth(), (double)e.getBbHeight(), (double)e.getBbWidth());
        Vec3 entityPos = new Vec3(e.getX(), e.getY(), e.getZ());
        int pathLength = curPath.getNodeCount();
        for (int i = this.path.getNextNodeIndex(); i < curPath.getNodeCount(); ++i) {
            if ((double)this.path.getNode((int)i).y == Math.floor(tempPos.y) || !this.hasValidPathType(this.path.getNode((int)i).type)) continue;
            pathLength = i;
            break;
        }
        if (this.tryTruncateNodes(curPath, pathLength, entityPos, center, maxArea)) {
            float maxDistanceToWaypoint;
            float f = maxDistanceToWaypoint = e.getBbWidth() > 0.75f ? e.getBbWidth() * 0.5f : 0.75f - e.getBbWidth() * 0.5f;
            if (this.followingPath(curPath, maxDistanceToWaypoint) || this.elevationChangedFor(curPath) && this.followingPath(curPath, e.getBbWidth() * 0.5f) && this.canCutCorner(this.path.getNextNode().type)) {
                this.path.setNextNodeIndex(this.path.getNextNodeIndex() + 1);
            }
        }
        this.doStuckDetection(tempPos);
    }

    private static int leti(float c, int step) {
        return Mth.floor((float)(c - (float)step * 1.0E-6f));
    }

    private static int teti(float c, int step) {
        return Mth.floor((float)(c + (float)step * 1.0E-6f));
    }

    private static float axisOf(Vec3 pos, int axis) {
        return switch (axis) {
            case 1 -> (float)pos.x;
            case 2 -> (float)pos.y;
            case 3 -> (float)pos.z;
            default -> 0.0f;
        };
    }

    private boolean followingPath(Path curPath, float threshold) {
        Vec3 pos = curPath.getNextEntityPos((Entity)this.mob);
        float dx = Mth.abs((float)((float)(this.mob.getX() - pos.x)));
        float dy = Mth.abs((float)((float)(this.mob.getY() - pos.y)));
        float dz = Mth.abs((float)((float)(this.mob.getZ() - pos.z)));
        return dx < threshold && (double)dy < 1.0 && dz < threshold;
    }

    protected boolean canMoveDirectly(Vec3 a, Vec3 b) {
        return LargeEntityPathNavigation.isClearForMovementBetween((Mob)this.mob, (Vec3)a, (Vec3)b, (boolean)false);
    }

    private boolean elevationChangedFor(Path ePath) {
        int curNode = ePath.getNextNodeIndex();
        int curY = ePath.getNode((int)curNode).y;
        int end = (int)Math.min((double)ePath.getNodeCount(), (double)curNode + Math.ceil((double)this.mob.getBbWidth() / 2.0) + 1.0);
        for (int i = curNode + 1; i < end; ++i) {
            if (ePath.getNode((int)i).y == curY) continue;
            return true;
        }
        return false;
    }

    private boolean tryTruncateNodes(Path pathToTrim, int pathLength, Vec3 entityPos, Vec3 center, Vec3 max) {
        int i = pathLength;
        while (--i > pathToTrim.getNextNodeIndex()) {
            Node node = pathToTrim.getNode(i);
            double half = (double)Mth.floor((float)(this.mob.getBbWidth() + 1.0f)) * 0.5;
            Vec3 nodePos = new Vec3((double)node.x + half, (double)node.y, (double)node.z + half);
            Vec3 dist = nodePos.subtract(entityPos);
            if (!this.sweepThrough(dist, center, max)) continue;
            pathToTrim.setNextNodeIndex(i);
            return false;
        }
        return true;
    }

    private boolean sweepThrough(Vec3 pathVec, Vec3 center, Vec3 max) {
        float l = 0.0f;
        float ml = (float)pathVec.length();
        if (ml < 1.0E-6f) {
            return true;
        }
        float[] trailEdge = new float[3];
        int[] leadI = new int[3];
        int[] trailI = new int[3];
        int[] step = new int[3];
        float[] trailDelta = new float[3];
        float[] trailNext = new float[3];
        float[] normal = new float[3];
        for (int i = 0; i < 3; ++i) {
            float axis = LargeEntityPathNavigation.axisOf(pathVec, i);
            boolean dir = axis >= 0.0f;
            step[i] = dir ? 1 : -1;
            float lead = LargeEntityPathNavigation.axisOf(dir ? max : center, i);
            trailEdge[i] = LargeEntityPathNavigation.axisOf(dir ? center : max, i);
            leadI[i] = LargeEntityPathNavigation.leti(lead, step[i]);
            trailI[i] = LargeEntityPathNavigation.teti(trailEdge[i], step[i]);
            normal[i] = axis / ml;
            trailDelta[i] = Mth.abs((float)(ml / axis));
            float dist = dir ? (float)(leadI[i] + 1) - lead : lead - (float)leadI[i];
            trailNext[i] = trailDelta[i] < Float.POSITIVE_INFINITY ? trailDelta[i] * dist : Float.POSITIVE_INFINITY;
        }
        BlockPos.MutableBlockPos mpos = new BlockPos.MutableBlockPos();
        do {
            int axis = trailNext[0] < trailNext[1] ? (trailNext[0] < trailNext[2] ? 0 : 2) : (trailNext[1] < trailNext[2] ? 1 : 2);
            float nd = trailNext[axis] - l;
            l = trailNext[axis];
            int n = axis;
            leadI[n] = leadI[n] + step[axis];
            int n2 = axis;
            trailNext[n2] = trailNext[n2] + trailDelta[axis];
            for (int i = 0; i < 3; ++i) {
                int n3 = i;
                trailEdge[n3] = trailEdge[n3] + nd * normal[i];
                trailI[i] = LargeEntityPathNavigation.teti(trailEdge[i], step[i]);
            }
            int sx = step[0];
            int x0 = axis == 0 ? leadI[0] : trailI[0];
            int x1 = leadI[0] + sx;
            int sy = step[1];
            int y0 = axis == 1 ? leadI[1] : trailI[1];
            int y1 = leadI[1] + sy;
            int sz = step[2];
            int z0 = axis == 2 ? leadI[2] : trailI[2];
            int z1 = leadI[2] + sz;
            for (int x = x0; x != x1; x += sx) {
                for (int z = z0; z != z1; z += sz) {
                    for (int y = y0; y != y1; y += sy) {
                        if (this.level.getBlockState((BlockPos)mpos.set(x, y, z)).isPathfindable(this.level, mpos, PathComputationType.LAND)) continue;
                        return false;
                    }
                    BlockPathTypes below = this.nodeEvaluator.getBlockPathType((net.minecraft.world.level.BlockGetter)this.level, x, y0 - 1, z);
                    if (below == BlockPathTypes.WATER || below == BlockPathTypes.LAVA || below == BlockPathTypes.OPEN) {
                        return false;
                    }
                    BlockPathTypes in = this.nodeEvaluator.getBlockPathType((net.minecraft.world.level.BlockGetter)this.level, x, y0, z);
                    float malus = this.mob.getPathfindingMalus(in);
                    if (malus < 0.0f || malus >= 8.0f) {
                        return false;
                    }
                    if (in != BlockPathTypes.DANGER_FIRE && in != BlockPathTypes.DANGER_OTHER && in != BlockPathTypes.WATER) continue;
                    return false;
                }
            }
        } while (l <= ml);
        return true;
    }

    protected boolean hasValidPathType(BlockPathTypes type) {
        return type != BlockPathTypes.WATER && type != BlockPathTypes.LAVA && type != BlockPathTypes.OPEN;
    }

    public boolean canCutCorner(BlockPathTypes type) {
        return type != BlockPathTypes.LAVA && super.canCutCorner(type);
    }

    public static class BandaidPathFinder
    extends PathFinder {
        public BandaidPathFinder(NodeEvaluator processor, int maxVisitedNodes) {
            super(processor, maxVisitedNodes);
        }

        @Nullable
        public Path findPath(@NotNull PathNavigationRegion region, @NotNull Mob entity, @NotNull Set<BlockPos> targets, float range, int accuracy, float ySearchMultiplier) {
            Path p = super.findPath(region, entity, targets, range, accuracy, ySearchMultiplier);
            return p == null ? null : new BandaidPath(p);
        }
    }

    public static class BandaidPath
    extends Path {
        public BandaidPath(Path origin) {
            super(BandaidPath.copyNodes(origin), origin.getTarget(), origin.canReach());
        }

        private static List<Node> copyNodes(Path origin) {
            ObjectArrayList list = new ObjectArrayList();
            for (int i = 0; i < origin.getNodeCount(); ++i) {
                list.add(origin.getNode(i));
            }
            return list;
        }

        @NotNull
        public Vec3 getEntityPosAtNode(Entity entity, int index) {
            Node node = this.getNode(index);
            return new Vec3((double)node.x + Math.floor(entity.getBbWidth() + 1.0f) * 0.5, (double)node.y, (double)node.z + Math.floor(entity.getBbWidth() + 1.0f) * 0.5);
        }

        public String toString() {
            if (this.getNextNodeIndex() < this.getNodeCount()) {
                return "archaion Path: [length=" + this.getNodeCount() + ", start=" + String.valueOf(this.getNodePos(0)) + ", next=" + String.valueOf(this.getNextNodePos()) + ", dest=" + String.valueOf(this.getEndNode().asBlockPos()) + "]";
            }
            return "NULL OR INVALID PATH";
        }
    }
}

