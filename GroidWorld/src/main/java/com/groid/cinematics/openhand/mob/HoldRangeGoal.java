package com.groid.cinematics.openhand.mob;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/** A caster's movement: stays between {@code min} and {@code max} blocks from its quarry (steps back when closed on, comes on when far). */
final class HoldRangeGoal extends Goal {
    private final PathfinderMob mob;
    private final double min, max, speed;

    HoldRangeGoal(PathfinderMob mob, double min, double max, double speed) {
        this.mob = mob;
        this.min = min;
        this.max = max;
        this.speed = speed;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity t = mob.getTarget();
        return t != null && t.isAlive();
    }

    @Override
    public boolean canContinueToUse() {
        return canUse();
    }

    @Override
    public void tick() {
        LivingEntity t = mob.getTarget();
        if (t == null) return;
        mob.getLookControl().setLookAt(t, 30, 30);
        double d = mob.distanceTo(t);
        if (d < min) {
            Vec3 away = DefaultRandomPos.getPosAway(mob, 10, 5, t.position());
            if (away != null) mob.getNavigation().moveTo(away.x, away.y, away.z, speed * 1.15);
        } else if (d > max || !mob.getSensing().hasLineOfSight(t)) {
            mob.getNavigation().moveTo(t, speed);
        } else {
            mob.getNavigation().stop();
        }
    }
}
