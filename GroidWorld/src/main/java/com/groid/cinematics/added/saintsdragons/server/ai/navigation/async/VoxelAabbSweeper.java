package com.groid.cinematics.added.saintsdragons.server.ai.navigation.async;

import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.CollisionGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class VoxelAabbSweeper {
    private static final double EPSILON = 1.0E-7D;

    private VoxelAabbSweeper() {
    }

    public static boolean isClear(CollisionGetter level, Entity entity, AABB startBox, Vec3 movement) {
        AABB broadPhase = sweptBounds(startBox, movement);
        return isClear(startBox, movement, level.getCollisions(entity, broadPhase));
    }

    // GROID: the snapshot sweeps (their async pathfinder's) are not ported; only the live-level sweep is used here.
    static boolean isClear(AABB startBox, Vec3 movement, Iterable<VoxelShape> collisionShapes) {
        for(VoxelShape shape : collisionShapes) {
            for(AABB obstacle : shape.toAabbs()) {
                if (collidesDuringSweep(startBox, movement, obstacle)) {
                    return false;
                }
            }
        }

        return true;
    }

    private static AABB sweptBounds(AABB startBox, Vec3 movement) {
        return startBox.minmax(startBox.move(movement)).inflate(1.0E-7D);
    }

    private static boolean collidesDuringSweep(AABB moving, Vec3 movement, AABB obstacle) {
        if (moving.intersects(obstacle)) {
            return true;
        } else if (!separatedOnStaticAxis(moving.minX, moving.maxX, obstacle.minX, obstacle.maxX, movement.x) && !separatedOnStaticAxis(moving.minY, moving.maxY, obstacle.minY, obstacle.maxY, movement.y) && !separatedOnStaticAxis(moving.minZ, moving.maxZ, obstacle.minZ, obstacle.maxZ, movement.z)) {
            double entry = Math.max(entryTime(moving.minX, moving.maxX, obstacle.minX, obstacle.maxX, movement.x), Math.max(entryTime(moving.minY, moving.maxY, obstacle.minY, obstacle.maxY, movement.y), entryTime(moving.minZ, moving.maxZ, obstacle.minZ, obstacle.maxZ, movement.z)));
            double exit = Math.min(exitTime(moving.minX, moving.maxX, obstacle.minX, obstacle.maxX, movement.x), Math.min(exitTime(moving.minY, moving.maxY, obstacle.minY, obstacle.maxY, movement.y), exitTime(moving.minZ, moving.maxZ, obstacle.minZ, obstacle.maxZ, movement.z)));
            return entry <= exit + 1.0E-7D && exit > 1.0E-7D && entry < 0.9999999D;
        } else {
            return false;
        }
    }

    private static boolean separatedOnStaticAxis(double movingMin, double movingMax, double obstacleMin, double obstacleMax, double velocity) {
        return Math.abs(velocity) <= 1.0E-7D && (movingMax <= obstacleMin + 1.0E-7D || movingMin >= obstacleMax - 1.0E-7D);
    }

    private static double entryTime(double movingMin, double movingMax, double obstacleMin, double obstacleMax, double velocity) {
        if (Math.abs(velocity) <= 1.0E-7D) {
            return Double.NEGATIVE_INFINITY;
        } else {
            double first = (obstacleMin - movingMax) / velocity;
            double second = (obstacleMax - movingMin) / velocity;
            return Math.min(first, second);
        }
    }

    private static double exitTime(double movingMin, double movingMax, double obstacleMin, double obstacleMax, double velocity) {
        if (Math.abs(velocity) <= 1.0E-7D) {
            return Double.POSITIVE_INFINITY;
        } else {
            double first = (obstacleMin - movingMax) / velocity;
            double second = (obstacleMax - movingMin) / velocity;
            return Math.max(first, second);
        }
    }
}
