package com.groid.cinematics.added.archaion.entities.ai.goals;

import com.groid.cinematics.added.archaion.entities.Brave;
import java.util.EnumSet;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

public class BraveDistanceAwayGoal
extends Goal {
    private final Brave entity;
    private final double speedModifier;
    private final double desiredDistance;
    private int pathRecalcTicks;

    public BraveDistanceAwayGoal(Brave entity, double speedModifier, double desiredDistance) {
        this.entity = entity;
        this.speedModifier = speedModifier;
        this.desiredDistance = desiredDistance;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    public boolean canUse() {
        LivingEntity target = this.entity.getTarget();
        if (this.entity.attackManager.isBusy()) {
            return false;
        }
        return target != null && target.isAlive() && this.entity.mustRetreat(target.position());
    }

    public boolean canContinueToUse() {
        LivingEntity target = this.entity.getTarget();
        if (this.entity.attackManager.isBusy()) {
            return false;
        }
        return target != null && target.isAlive() && this.entity.distanceToSqr((Entity)target) < this.desiredDistance * this.desiredDistance;
    }

    public void tick() {
        LivingEntity target = this.entity.getTarget();
        if (target == null) {
            return;
        }
        if (--this.pathRecalcTicks <= 0) {
            double dz;
            this.pathRecalcTicks = 8 + this.entity.getRandom().nextInt(5);
            double dx = this.entity.getX() - target.getX();
            double distanceSqr = dx * dx + (dz = this.entity.getZ() - target.getZ()) * dz;
            if (distanceSqr < 1.0E-4) {
                return;
            }
            double distance = Math.sqrt(distanceSqr);
            Vec3 destination = new Vec3(target.getX() + dx / distance * this.desiredDistance, this.entity.getY(), target.getZ() + dz / distance * this.desiredDistance);
            this.entity.getNavigation().moveTo(destination.x, destination.y, destination.z, this.speedModifier);
        }
    }

    public void stop() {
        this.entity.getNavigation().stop();
    }
}

