package com.groid.cinematics.added.asterion.entity;

import com.groid.cinematics.added.asterion.entity.MinotaurAnimationTiming;
import com.groid.cinematics.added.asterion.worldgen.MinotaurArenaEntrances;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.phys.Vec3;

public final class MinotaurEntranceMotion {
    private MinotaurEntranceMotion() {
    }

    public static double setback(double width) {
        return Math.max(8.0, width * 0.5 + 5.0);
    }

    public static Vec3 point(double tick, double width) {
        Direction facing = MinotaurArenaEntrances.BOSS_ENTRANCE;
        Vec3 door = Vec3.atBottomCenterOf((Vec3i)MinotaurArenaEntrances.door(facing));
        Vec3 inward = Vec3.atLowerCornerOf((Vec3i)facing.getOpposite().getNormal());
        Vec3 start = door.subtract(inward.scale(MinotaurEntranceMotion.setback(width)));
        Vec3 stop = door.add(inward.scale(width * 0.5 + 5.0));
        return start.lerp(stop, MinotaurAnimationTiming.entryWalkDistance(tick, 1.0));
    }

    public static double animationSeconds(double tick) {
        if (tick < 162.0) {
            return 0.0;
        }
        if (tick < 190.0) {
            return MinotaurAnimationTiming.entryWalkDistance(tick, 1.0) * 1.343;
        }
        return MinotaurAnimationTiming.ENTRY_ROAR.seconds(tick);
    }
}

