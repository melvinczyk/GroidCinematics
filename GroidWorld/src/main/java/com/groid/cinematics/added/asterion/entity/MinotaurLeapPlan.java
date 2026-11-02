package com.groid.cinematics.added.asterion.entity;

import com.groid.cinematics.added.asterion.entity.MinotaurEntity;
import com.groid.cinematics.added.asterion.port.compat.MathCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public record MinotaurLeapPlan(Vec3 start, Vec3 landing, double rise, int ticks) {
    public Vec3 point(double tick) {
        double t = MathCompat.clamp(tick / (double)this.ticks, 0.0, 1.0);
        return this.start.lerp(this.landing, t).add(0.0, 4.0 * this.rise * t * (1.0 - t), 0.0);
    }

    public static MinotaurLeapPlan find(ServerLevel level, MinotaurEntity boss, Vec3 target) {
        Vec3 start = boss.position();
        double distance = target.subtract(start).horizontalDistance();
        if (distance < 3.0 || distance > 36.0 || Math.abs(target.y - start.y) > 10.0) {
            return null;
        }
        Vec3 towardBoss = start.subtract(target).multiply(1.0, 0.0, 1.0).normalize();
        AABB local = boss.getBoundingBox().move(start.scale(-1.0)).deflate(0.035);
        for (double setback : new double[]{0.0, 1.5, 3.0, 4.5}) {
            Vec3 candidate = target.add(towardBoss.scale(setback));
            Vec3 landing = MinotaurLeapPlan.supportedLanding(level, boss, local, candidate);
            if (landing == null || landing.subtract(start).horizontalDistance() < 3.0) continue;
            int ticks = (int)MathCompat.clamp(Math.ceil(landing.subtract(start).horizontalDistance() / 0.85), 14.0, 38.0);
            for (double rise : new double[]{3.5, 5.0, 7.0, 9.0, 12.0}) {
                MinotaurLeapPlan plan = new MinotaurLeapPlan(start, landing, rise, ticks);
                Vec3 previous = start;
                boolean clear = true;
                for (int step = 1; step <= ticks * 3; ++step) {
                    Vec3 next = plan.point((double)step / 3.0);
                    if (!MinotaurLeapPlan.clear(level, boss, local.move(previous).expandTowards(next.subtract(previous)))) {
                        clear = false;
                        break;
                    }
                    previous = next;
                }
                if (!clear) continue;
                return plan;
            }
        }
        return null;
    }

    private static Vec3 supportedLanding(ServerLevel level, MinotaurEntity boss, AABB local, Vec3 target) {
        for (int offset = 1; offset >= -9; --offset) {
            Vec3 feet;
            VoxelShape shape;
            BlockPos floor = BlockPos.containing((Position)target).offset(0, offset - 1, 0);
            if (!level.hasChunk(floor.getX() >> 4, floor.getZ() >> 4) || (shape = level.getBlockState(floor).getCollisionShape((BlockGetter)level, floor)).isEmpty() || !MinotaurLeapPlan.clear(level, boss, local.move(feet = new Vec3(target.x, (double)floor.getY() + shape.max(Direction.Axis.Y), target.z)))) continue;
            return feet;
        }
        return null;
    }

    private static boolean clear(ServerLevel level, MinotaurEntity boss, AABB box) {
        for (int x = (int)Math.floor(box.minX) >> 4; x <= (int)Math.floor(box.maxX) >> 4; ++x) {
            for (int z = (int)Math.floor(box.minZ) >> 4; z <= (int)Math.floor(box.maxZ) >> 4; ++z) {
                if (level.hasChunk(x, z)) continue;
                return false;
            }
        }
        return !level.getBlockCollisions((Entity)boss, box).iterator().hasNext();
    }
}

