package com.groid.cinematics.added.saintsdragons.server.ai.navigation.async.explicit;

import com.groid.cinematics.added.saintsdragons.server.ai.navigation.async.VoxelAabbSweeper;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Future;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class AsyncSwarmFlightController {
    private static final int PATH_RECALC_INTERVAL = 35;
    private static final int STUCK_THRESHOLD_TICKS = 30;
    private static final double STUCK_DISTANCE_SQ = 0.04D;
    private static final double LOOK_AHEAD_DISTANCE = 4.0D;
    private static final double NODE_REACHED_DISTANCE = 1.25D;
    private final Mob mob;
    private final AsyncSwarmFlightMovementExecutor movementExecutor;
    private final List<Vec3> pathNodes = new ArrayList();
    private Vec3 waypoint;
    private Vec3 lastStuckCheckPos = Vec3.ZERO;
    private AsyncSwarmFlightController.State state = AsyncSwarmFlightController.State.IDLE;
    private double speed = 0.25D;
    private int pathIndex;
    private int recalcTicks;
    private int stuckTicks;
    private long pathGeneration;
    private @Nullable Future<?> activePathRequest;
    private @Nullable Vec3 requestedTarget;

    public AsyncSwarmFlightController(Mob mob) {
        this.mob = mob;
        this.movementExecutor = new AsyncSwarmFlightMovementExecutor(mob);
        this.lastStuckCheckPos = mob.position();
    }

    public void serverTick() {
        if (!this.mob.level().isClientSide) {
            if (this.waypoint != null && this.state != AsyncSwarmFlightController.State.IDLE && this.state != AsyncSwarmFlightController.State.FAILED) {
                double arrivalDistance = this.calculateArrivalDistance();
                if (this.mob.position().distanceToSqr(this.waypoint) <= arrivalDistance * arrivalDistance) {
                    this.clearWaypoint(false);
                } else {
                    Vec3 lookAhead = this.pathNodes.isEmpty() ? this.calculateSafeDirectLookAhead(this.waypoint) : this.calculateLookAheadPoint();
                    if (lookAhead != null) {
                        this.movementExecutor.executeMovement(lookAhead, this.waypoint, this.speed, arrivalDistance, this.pathNodes.isEmpty());
                    } else {
                        this.movementExecutor.applyIdleFriction();
                    }

                    if (this.isStuck()) {
                        this.requestPath(this.waypoint);
                        this.stuckTicks = 0;
                    }

                    if (this.state != AsyncSwarmFlightController.State.DIRECT && ++this.recalcTicks >= 35) {
                        this.requestPath(this.waypoint);
                    }

                }
            } else {
                this.movementExecutor.applyIdleFriction();
            }
        }
    }

    public void setWaypoint(Vec3 waypoint, double speed) {
        if (waypoint != null && !this.mob.level().isClientSide) {
            if (this.waypoint != null && this.waypoint.distanceToSqr(waypoint) < 1.0D && this.state != AsyncSwarmFlightController.State.FAILED) {
                this.waypoint = waypoint;
                this.speed = speed;
            } else {
                this.waypoint = waypoint;
                this.speed = speed;
                this.requestPath(waypoint);
            }
        }
    }

    public void setDirectWaypoint(Vec3 waypoint, double speed) {
        if (waypoint != null && !this.mob.level().isClientSide) {
            this.waypoint = waypoint;
            this.speed = speed;
            this.pathNodes.clear();
            this.pathIndex = 0;
            this.state = AsyncSwarmFlightController.State.DIRECT;
            this.recalcTicks = 0;
            this.stuckTicks = 0;
            ++this.pathGeneration;
            this.cancelActivePathRequest();
        }
    }

    public void clearWaypoint() {
        this.clearWaypoint(true);
    }

    private void clearWaypoint(boolean zeroVelocity) {
        this.waypoint = null;
        this.pathNodes.clear();
        this.pathIndex = 0;
        this.state = AsyncSwarmFlightController.State.IDLE;
        this.recalcTicks = 0;
        this.stuckTicks = 0;
        ++this.pathGeneration;
        this.cancelActivePathRequest();
        if (zeroVelocity) {
            this.movementExecutor.zeroVelocity();
        }

    }

    public boolean isIdle() {
        return this.state == AsyncSwarmFlightController.State.IDLE || this.state == AsyncSwarmFlightController.State.FAILED;
    }

    public Vec3 getWaypoint() {
        return this.waypoint;
    }

    private void requestPath(Vec3 target) {
        if (target != null && !this.mob.level().isClientSide) {
            if (this.activePathRequest != null) {
                if (this.requestedTarget != null && this.requestedTarget.distanceToSqr(target) < 1.0D) {
                    return;
                }

                this.activePathRequest.cancel(true);
            }

            if (this.pathNodes.isEmpty()) {
                this.state = AsyncSwarmFlightController.State.CALCULATING;
            }

            this.recalcTicks = 0;
            this.requestedTarget = target;
            long generation = ++this.pathGeneration;
            this.activePathRequest = pathAsync(this.mob, target, (path) -> {
                if (generation == this.pathGeneration && !this.mob.isRemoved() && this.mob.isAlive()) {
                    this.activePathRequest = null;
                    this.requestedTarget = null;
                    this.recalcTicks = 0;
                    if (path != null && path.getNodeCount() != 0) {
                        this.cachePath(path, target, path.canReach());
                        this.state = AsyncSwarmFlightController.State.FOLLOWING;
                    } else {
                        this.pathNodes.clear();
                        this.pathIndex = 0;
                        this.state = AsyncSwarmFlightController.State.FOLLOWING;
                    }
                }
            });
        }
    }

    private void cachePath(Path path, Vec3 target, boolean canReach) {
        this.pathNodes.clear();
        this.pathIndex = 0;

        for(int i = 0; i < path.getNodeCount(); ++i) {
            Node node = path.getNode(i);
            this.pathNodes.add(new Vec3((double)node.x + 0.5D, (double)node.y + 0.5D, (double)node.z + 0.5D));
        }

        if (canReach && !this.pathNodes.isEmpty() && ((Vec3)this.pathNodes.get(this.pathNodes.size() - 1)).distanceToSqr(target) > 1.0D && this.isSegmentClear((Vec3)this.pathNodes.get(this.pathNodes.size() - 1), target)) {
            this.pathNodes.add(target);
        }

    }

    private Vec3 calculateLookAheadPoint() {
        if (this.pathNodes.isEmpty()) {
            return this.waypoint;
        } else {
            Vec3 pos;
            for(pos = this.mob.position(); this.pathIndex + 1 < this.pathNodes.size() && pos.distanceToSqr((Vec3)this.pathNodes.get(this.pathIndex)) < 1.5625D; ++this.pathIndex) {
            }

            int visibleIndex = this.pathIndex;
            if (!this.isSegmentClear(pos, (Vec3)this.pathNodes.get(visibleIndex))) {
                return null;
            } else {
                for(int candidate = this.pathIndex + 1; candidate < this.pathNodes.size(); visibleIndex = candidate++) {
                    Vec3 candidateNode = (Vec3)this.pathNodes.get(candidate);
                    if (pos.distanceToSqr(candidateNode) > 16.0D || !this.isSegmentClear(pos, candidateNode)) {
                        break;
                    }
                }

                this.pathIndex = visibleIndex;
                return (Vec3)this.pathNodes.get(visibleIndex);
            }
        }
    }

    private boolean isSegmentClear(Vec3 start, Vec3 end) {
        Vec3 movement = end.subtract(start);
        Vec3 boxOffset = start.subtract(this.mob.position());
        return VoxelAabbSweeper.isClear(this.mob.level(), this.mob, this.mob.getBoundingBox().move(boxOffset), movement);
    }

    private @Nullable Vec3 calculateSafeDirectLookAhead(Vec3 target) {
        Vec3 position = this.mob.position();
        Vec3 offset = target.subtract(position);
        double distance = offset.length();
        if (distance < 1.0E-4D) {
            return target;
        } else {
            Vec3 localTarget = distance <= 4.0D ? target : position.add(offset.scale(4.0D / distance));
            return this.isSegmentClear(position, localTarget) ? localTarget : null;
        }
    }

    private void cancelActivePathRequest() {
        if (this.activePathRequest != null) {
            this.activePathRequest.cancel(true);
            this.activePathRequest = null;
        }

        this.requestedTarget = null;
    }

    private double calculateArrivalDistance() {
        return Math.max(1.0D, (double)this.mob.getBbWidth() * 0.8D);
    }

    private boolean isStuck() {
        if (this.state == AsyncSwarmFlightController.State.CALCULATING) {
            return false;
        } else if (this.mob.tickCount % 10 != 0) {
            return false;
        } else {
            double movedSq = this.mob.position().distanceToSqr(this.lastStuckCheckPos);
            this.lastStuckCheckPos = this.mob.position();
            if (movedSq < 0.04D) {
                this.stuckTicks += 10;
            } else {
                this.stuckTicks = 0;
            }

            return this.stuckTicks >= 30;
        }
    }

    private static enum State {
        IDLE,
        CALCULATING,
        FOLLOWING,
        DIRECT,
        FAILED;
    }

    /**
     * GROID: their mod planned swarm flight on a two-thread worker over a block snapshot (AsyncDragonPathfinder, 900 lines tied to its dragons). Here the
     * vanilla flying path is found at once and handed back on the next server tick, so the controller's request/answer flow is unchanged.
     */
    private static Future<?> pathAsync(Mob mob, Vec3 target, java.util.function.Consumer<Path> callback) {
        var server = mob.getServer();
        java.util.concurrent.CompletableFuture<Void> done = new java.util.concurrent.CompletableFuture<>();
        if (server == null) {
            done.complete(null);
            return done;
        }
        Path path = new net.minecraft.world.entity.ai.navigation.FlyingPathNavigation(mob, mob.level()).createPath(net.minecraft.core.BlockPos.containing(target), 1);
        server.tell(new net.minecraft.server.TickTask(server.getTickCount(), () -> {
            if (!done.isCancelled()) callback.accept(path);
            done.complete(null);
        }));
        return done;
    }
}
