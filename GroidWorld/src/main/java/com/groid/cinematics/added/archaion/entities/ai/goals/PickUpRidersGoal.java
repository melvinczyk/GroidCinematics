package com.groid.cinematics.added.archaion.entities.ai.goals;

import com.groid.cinematics.added.archaion.entities.DeepslateSentinel;
import com.groid.cinematics.added.archaion.entities.Wight;
import java.util.EnumSet;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class PickUpRidersGoal
extends Goal {
    private final DeepslateSentinel sentinel;
    private final double speedModifier;
    private final double searchRadius;
    private Entity target;
    private int pathRecalcTicks;

    public PickUpRidersGoal(DeepslateSentinel sentinel, double speedModifier, double searchRadius) {
        this.sentinel = sentinel;
        this.speedModifier = speedModifier;
        this.searchRadius = searchRadius;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    public boolean canUse() {
        this.target = this.findPickupTarget();
        return this.target != null;
    }

    public boolean canContinueToUse() {
        return this.target != null && this.target.isAlive() && !this.target.isPassenger() && this.sentinel.getPassengers().isEmpty();
    }

    public void start() {
        this.pathRecalcTicks = 0;
    }

    public void stop() {
        this.target = null;
        this.sentinel.getNavigation().stop();
    }

    public void tick() {
        if (this.target == null) {
            return;
        }
        if (--this.pathRecalcTicks <= 0) {
            this.pathRecalcTicks = 5;
            Vec3 targetPos = this.target.position();
            this.sentinel.getNavigation().moveTo(targetPos.x, targetPos.y, targetPos.z, this.speedModifier);
        }
        if (this.sentinel.distanceToSqr(this.target) < 6.0) {
            this.target.startRiding((Entity)this.sentinel);
        }
    }

    private Entity findPickupTarget() {
        if (!this.sentinel.getPassengers().isEmpty()) {
            return null;
        }
        AABB box = this.sentinel.getBoundingBox().inflate(this.searchRadius);
        Predicate<Entity> free = e -> e.isAlive() && !e.isPassenger();
        List<Wight> wights = this.sentinel.level().getEntitiesOfClass(Wight.class, box, free).stream().filter(arg_0 -> ((DeepslateSentinel)this.sentinel).hasLineOfSight(arg_0)).toList();
        return this.nearest(wights);
    }

    private <T extends Entity> T nearest(List<T> entities) {
        Entity nearest = null;
        double nearestDistSqr = Double.MAX_VALUE;
        for (Entity e : entities) {
            double distSqr = this.sentinel.distanceToSqr(e);
            if (!(distSqr < nearestDistSqr)) continue;
            nearestDistSqr = distSqr;
            nearest = e;
        }
        return (T)nearest;
    }
}

