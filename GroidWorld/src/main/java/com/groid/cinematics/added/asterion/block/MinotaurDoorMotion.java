package com.groid.cinematics.added.asterion.block;

import com.groid.cinematics.added.asterion.physics.CinematicMotion;

import com.groid.cinematics.added.asterion.port.compat.MathCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

public final class MinotaurDoorMotion {
    public static final int WIDTH = 7;
    public static final int HEIGHT = 5;
    public static final int OPEN_TICKS = 72;
    public static final int BREAK_TICK = 112;
    public static final float OPEN_ANGLE = (float)Math.toRadians(100.0);
    public static final float BREAK_ANGLE = (float)Math.toRadians(58.0);
    private static final int[] IMPACTS = new int[]{14, 44, 78};

    private MinotaurDoorMotion() {
    }

    public static float ease(float t) {
        t = MathCompat.clamp(t, 0.0f, 1.0f);
        return t * t * (3.0f - 2.0f * t);
    }

    public static float breachAngle(float tick) {
        if (tick >= 96.0f) {
            return BREAK_ANGLE * MinotaurDoorMotion.ease((tick - 96.0f) / 16.0f);
        }
        float angle = 0.0f;
        for (int impact : IMPACTS) {
            float t = tick - (float)impact;
            angle += (float)CinematicMotion.impulse(t, Math.toRadians(11 + impact / 8), 0.65, 0.2);
        }
        return angle;
    }

    public static float yaw(Direction facing) {
        return switch (facing) {
            case SOUTH -> (float)Math.PI;
            case WEST -> 1.5707964f;
            case EAST -> -1.5707964f;
            default -> 0.0f;
        };
    }

    public static Vec3 toWorld(BlockPos root, Direction facing, Vec3 local) {
        Direction right = facing.getClockWise();
        return new Vec3((double)root.getX() + 0.5 + (double)right.getStepX() * local.x - (double)facing.getStepX() * local.z, (double)root.getY() + local.y, (double)root.getZ() + 0.5 + (double)right.getStepZ() * local.x - (double)facing.getStepZ() * local.z);
    }

    public static Vec3 leafPoint(int side, float angle, double x, double y) {
        double hinge = (double)side * 3.0;
        double dx = (double)side * x - hinge;
        double rotation = (float)side * angle;
        return new Vec3(hinge + dx * Math.cos(rotation), y, -dx * Math.sin(rotation));
    }

    public static Vec3 emitter(BlockPos root, Direction facing, int side, float angle) {
        return MinotaurDoorMotion.toWorld(root, facing, MinotaurDoorMotion.leafPoint(side, angle, 0.3125, 0.125));
    }

    public static Vec3 leafCenter(BlockPos root, Direction facing, int side, float angle) {
        return MinotaurDoorMotion.toWorld(root, facing, MinotaurDoorMotion.leafPoint(side, angle, 1.75, 2.5));
    }
}

