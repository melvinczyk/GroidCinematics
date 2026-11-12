package com.groid.cinematics.added.kotm;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * GROID: how a KOTM beast closes on its target. A kaiju does not thread a path grid: in the open it walks straight at the target (its body breaks
 * soft blocks on the way, {@link KotmBeast#carve}), turning first and walking as it comes round; only when it is blocked (no headway for a second)
 * does it ask the pathfinder, and it goes back to walking straight once moving again. It stops at the reach of its blows, facing the target, and
 * never walks under an attack (the brain's moves move it themselves).
 */
public class KotmChaseGoal extends Goal {
    private final KotmBeast mob;
    private int blocked;
    private int pathFor;
    private Vec3 last = Vec3.ZERO;

    public KotmChaseGoal(KotmBeast mob) {
        this.mob = mob;
        setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        LivingEntity t = mob.getTarget();
        return t != null && t.isAlive() && !mob.isRooted();
    }

    @Override
    public boolean canContinueToUse() {
        return canUse();
    }

    @Override
    public void stop() {
        mob.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity t = mob.getTarget();
        if (t == null) return;
        mob.getLookControl().setLookAt(t, 30, 30);
        if (mob.isActing()) {
            mob.getNavigation().stop();
            return;
        }
        double gap = mob.distanceTo(t) - mob.getBbWidth() * 0.5 - t.getBbWidth() * 0.5;
        if (gap <= mob.meleeRange() * 0.8) {             // in reach: stand and face it, the brain swings
            mob.getNavigation().stop();
            mob.faceSlow(t, 12);
            return;
        }
        double speed = mob.chaseSpeed();
        // headway check: a second without moving a block is blocked
        if (mob.tickCount % 20 == 0) {
            blocked = mob.position().distanceTo(last) < 1.0 ? blocked + 1 : 0;
            last = mob.position();
        }
        if (pathFor > 0) {
            pathFor--;
            if (mob.getNavigation().isDone() || mob.tickCount % 10 == 0) mob.getNavigation().moveTo(t, speed);
            return;
        }
        if (blocked >= 1) {                              // walked into something it cannot break: path round it for a while
            blocked = 0;
            pathFor = 60;
            mob.getNavigation().moveTo(t, speed);
            return;
        }
        mob.getNavigation().stop();
        Vec3 p = t.position();
        mob.getMoveControl().setWantedPosition(p.x, p.y, p.z, speed);
        if (mob.horizontalCollision && mob.onGround() && t.getY() > mob.getY() + 0.5) mob.getJumpControl().jump();
    }

    static float turnError(KotmBeast mob, double x, double z) {
        float want = (float) (Mth.atan2(z - mob.getZ(), x - mob.getX()) * (180F / Math.PI)) - 90F;
        return Math.abs(Mth.wrapDegrees(want - mob.getYRot()));
    }
}
