package com.groid.cinematics.added.slopstrocity.content.entity.ai.pathnav;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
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
import net.minecraft.world.level.block.state.BlockState;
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

public class DirectGroundPathNavigation
extends GroundPathNavigation {
    public static final float EPSILON = 1.0E-6f;

    public DirectGroundPathNavigation(Mob entity, Level world) {
        super(entity, world);
    }

    @NotNull
    protected PathFinder createPathFinder(int maxNodes) {
        this.nodeEvaluator = new WalkNodeEvaluator();
        this.nodeEvaluator.setCanPassDoors(true);
        return new BandaidPathFinder(this.nodeEvaluator, maxNodes);
    }

    protected void followThePath() {
        Path curPath = Objects.requireNonNull(this.path);
        Vec3 pathEntityTempPos = this.getTempMobPos();
        Mob pathEntity = this.mob;
        int pathLength = curPath.getNodeCount();
        Vec3 center = pathEntityTempPos.add((double)(-pathEntity.getBbWidth() * 0.5f), 0.0, (double)(-pathEntity.getBbWidth() * 0.5f));
        Vec3 maxArea = center.add((double)pathEntity.getBbWidth(), (double)pathEntity.getBbHeight(), (double)pathEntity.getBbWidth());
        Vec3 entityPos = new Vec3(pathEntity.getX(), pathEntity.getY(), pathEntity.getZ());
        for (int i = curPath.getNextNodeIndex(); i < curPath.getNodeCount(); ++i) {
            if ((double)curPath.getNode((int)i).y == Math.floor(pathEntityTempPos.y) || !this.hasValidPathType(curPath.getNode((int)i).type)) continue;
            pathLength = i;
            break;
        }
        if (this.tryTruncateNodes(curPath, pathLength, entityPos, center, maxArea) && (this.followingPath(curPath, 0.2f) || this.elevationChangedFor(curPath) && this.followingPath(curPath, this.mob.getBbWidth() * 0.5f) && this.canCutCorner(curPath.getNextNode().type))) {
            curPath.setNextNodeIndex(curPath.getNextNodeIndex() + 1);
        }
        this.doStuckDetection(pathEntityTempPos);
    }

    protected static int leti(float c, int step) {
        return Mth.floor((float)(c - (float)step * 1.0E-6f));
    }

    protected static int teti(float c, int step) {
        return Mth.floor((float)(c + (float)step * 1.0E-6f));
    }

    protected static float switchAxis(Vec3 pos, int axisIndex) {
        switch (axisIndex) {
            case 0: {
                return (float)pos.x;
            }
            case 1: {
                return (float)pos.y;
            }
            case 2: {
                return (float)pos.z;
            }
        }
        return 0.0f;
    }

    private boolean followingPath(Path curPath, float threshold) {
        Mob pathEntity = this.mob;
        Vec3 pathPos = curPath.getNextEntityPos((Entity)pathEntity);
        float distX = Mth.abs((float)((float)(pathEntity.getX() - pathPos.x)));
        float distY = Mth.abs((float)((float)(pathEntity.getY() - pathPos.y)));
        float distZ = Mth.abs((float)((float)(pathEntity.getZ() - pathPos.z)));
        return distX < threshold && (double)distY < 1.0 && distZ < threshold;
    }

    protected boolean canMoveDirectly(Vec3 pPosVec31, Vec3 pPosVec32) {
        return true;
    }

    protected boolean elevationChangedFor(Path ePath) {
        int curNode = ePath.getNextNodeIndex();
        int curNodeY = ePath.getNode((int)curNode).y;
        int targetNode = (int)Math.min((double)ePath.getNodeCount(), (double)curNode + Math.ceil((double)this.mob.getBbWidth() / 2.0) + 1.0);
        for (int progress = curNode + 1; progress < targetNode; ++progress) {
            if (ePath.getNode((int)progress).y == curNodeY) continue;
            return true;
        }
        return false;
    }

    private boolean tryTruncateNodes(Path pathToTrim, int pathLength, Vec3 pathEntityPos, Vec3 center, Vec3 maxArea) {
        int length = pathLength;
        while (--length > pathToTrim.getNextNodeIndex()) {
            Vec3 dist = pathToTrim.getEntityPosAtNode((Entity)this.mob, length).subtract(pathEntityPos);
            if (!this.sweepThrough(dist, center, maxArea)) continue;
            pathToTrim.setNextNodeIndex(length);
            return false;
        }
        return true;
    }

    protected boolean sweepThrough(Vec3 pathVec, Vec3 center, Vec3 max) {
        float l = 0.0f;
        float ml = (float)pathVec.length();
        if (ml < 1.0E-6f) {
            return true;
        }
        float[] trailEdge = new float[3];
        int[] leadEdgeI = new int[3];
        int[] trailEdgeI = new int[3];
        int[] step = new int[3];
        float[] trailDelta = new float[3];
        float[] trailNext = new float[3];
        float[] normalised = new float[3];
        for (int i = 0; i < 3; ++i) {
            float axis = DirectGroundPathNavigation.switchAxis(pathVec, i);
            boolean direction = axis >= 0.0f;
            step[i] = direction ? 1 : -1;
            float lead = DirectGroundPathNavigation.switchAxis(direction ? max : center, i);
            trailEdge[i] = DirectGroundPathNavigation.switchAxis(direction ? center : max, i);
            leadEdgeI[i] = DirectGroundPathNavigation.leti(lead, step[i]);
            trailEdgeI[i] = DirectGroundPathNavigation.teti(trailEdge[i], step[i]);
            normalised[i] = axis / ml;
            trailDelta[i] = Mth.abs((float)(ml / axis));
            float dist = direction ? (float)(leadEdgeI[i] + 1) - lead : lead - (float)leadEdgeI[i];
            trailNext[i] = trailDelta[i] < Float.POSITIVE_INFINITY ? trailDelta[i] * dist : Float.POSITIVE_INFINITY;
        }
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        do {
            int axis = trailNext[0] < trailNext[1] ? (trailNext[0] < trailNext[2] ? 0 : 2) : (trailNext[1] < trailNext[2] ? 1 : 2);
            float nextDirection = trailNext[axis] - l;
            l = trailNext[axis];
            int n = axis;
            leadEdgeI[n] = leadEdgeI[n] + step[axis];
            int n2 = axis;
            trailNext[n2] = trailNext[n2] + trailDelta[axis];
            for (int i = 0; i < 3; ++i) {
                int n3 = i;
                trailEdge[n3] = trailEdge[n3] + nextDirection * normalised[i];
                trailEdgeI[i] = DirectGroundPathNavigation.teti(trailEdge[i], step[i]);
            }
            int stepx = step[0];
            int x0 = axis == 0 ? leadEdgeI[0] : trailEdgeI[0];
            int x1 = leadEdgeI[0] + stepx;
            int stepy = step[1];
            int y0 = axis == 1 ? leadEdgeI[1] : trailEdgeI[1];
            int y1 = leadEdgeI[1] + stepy;
            int stepz = step[2];
            int z0 = axis == 2 ? leadEdgeI[2] : trailEdgeI[2];
            int z1 = leadEdgeI[2] + stepz;
            for (int x = x0; x != x1; x += stepx) {
                for (int z = z0; z != z1; z += stepz) {
                    for (int y = y0; y != y1; y += stepy) {
                        BlockState block = this.level.getBlockState((BlockPos)pos.set(x, y, z));
                        if (block.isPathfindable(this.level, pos, PathComputationType.LAND)) continue;
                        return false;
                    }
                    BlockPathTypes below = this.nodeEvaluator.getBlockPathType(this.level, x, y0 - 1, z);
                    if (below == BlockPathTypes.WATER || below == BlockPathTypes.LAVA || below == BlockPathTypes.OPEN) {
                        return false;
                    }
                    BlockPathTypes in = this.nodeEvaluator.getBlockPathType(this.level, x, y0, z);
                    float priority = this.mob.getPathfindingMalus(in);
                    if (priority < 0.0f || priority >= 8.0f) {
                        return false;
                    }
                    if (in != BlockPathTypes.DAMAGE_FIRE && in != BlockPathTypes.DANGER_FIRE && in != BlockPathTypes.DAMAGE_OTHER && in != BlockPathTypes.WATER) continue;
                    return false;
                }
            }
        } while (l < ml);
        return true;
    }

    protected boolean hasValidPathType(BlockPathTypes type) {
        if (type == BlockPathTypes.WATER) {
            return false;
        }
        if (type == BlockPathTypes.LAVA) {
            return false;
        }
        return type != BlockPathTypes.OPEN;
    }

    public boolean canCutCorner(BlockPathTypes pPathType) {
        return pPathType != BlockPathTypes.LAVA && super.canCutCorner(pPathType);
    }

    public static class BandaidPathFinder
    extends PathFinder {
        public BandaidPathFinder(NodeEvaluator processor, int maxVisitedNodes) {
            super(processor, maxVisitedNodes);
        }

        @Nullable
        public Path findPath(@NotNull PathNavigationRegion region, @NotNull Mob pathfindingEntity, @NotNull Set<BlockPos> targetPosSet, float range, int accuracy, float ySearchMultiplier) {
            Path superPath = super.findPath(region, pathfindingEntity, targetPosSet, range, accuracy, ySearchMultiplier);
            return superPath == null ? null : new BandaidPath(superPath);
        }
    }

    public static class BandaidPath
    extends Path {
        public BandaidPath(Path origin) {
            super(BandaidPath.copyPathPoints(origin), origin.getTarget(), origin.canReach());
        }

        public static ObjectArrayList<Node> copyPathPoints(Path origin) {
            ObjectArrayList pathpoints = new ObjectArrayList();
            for (int count = 0; count < origin.getNodeCount(); ++count) {
                pathpoints.add(origin.getNode(count));
            }
            return pathpoints;
        }

        @NotNull
        public Vec3 getEntityPosAtNode(Entity pathEntity, int index) {
            Node nextPos = this.getNode(index);
            double x = (double)nextPos.x + Math.floor(pathEntity.getBbWidth() + 1.0f) * 0.5;
            double y = nextPos.y;
            double z = (double)nextPos.z + Math.floor(pathEntity.getBbWidth() + 1.0f) * 0.5;
            Vec3 newNextPos = new Vec3(x, y, z);
            return newNextPos;
        }

        public static void divertPath(Mob pathEntity, Path from, Path to, double speedMultiplier) {
            if (pathEntity.getNavigation().isDone()) {
                return;
            }
            if (pathEntity.getNavigation().getPath().equals(from) && pathEntity.getNavigation().isInProgress()) {
                pathEntity.getNavigation().stop();
                to = pathEntity.getNavigation().createPath(to.getTarget(), 0);
                pathEntity.getNavigation().moveTo(to, speedMultiplier);
            }
        }

        public static void divertPath(Mob pathEntity, Path from, Path to) {
            BandaidPath.divertPath(pathEntity, from, to, 1.0);
        }
    }
}

