package com.groid.cinematics.added.archaion.entities.ai.goals;

import com.groid.cinematics.added.archaion.entities.Grimoray;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;

public class GrimorayFlightGoal
extends Goal {
    private final Grimoray grimoray;
    private final double speed;
    private final double hoverHeight;
    private final double strafeRadius;
    private final double separation = 3.0;
    private double angle;

    public GrimorayFlightGoal(Grimoray grimoray, double speed, double hoverHeight, double strafeRadius) {
        this.grimoray = grimoray;
        this.speed = speed;
        this.hoverHeight = hoverHeight;
        this.strafeRadius = strafeRadius;
        this.angle = grimoray.getRandom().nextFloat() * ((float)Math.PI * 2);
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    public boolean canUse() {
        return this.grimoray.getTarget() != null && this.grimoray.getTarget().isAlive();
    }

    public void tick() {
        LivingEntity target = this.grimoray.getTarget();
        if (target == null) {
            return;
        }
        this.angle += 0.05;
        double x = target.getX() + Math.cos(this.angle) * this.strafeRadius;
        double z = target.getZ() + Math.sin(this.angle) * this.strafeRadius;
        double y = target.getY() + this.hoverHeight;
        Vec3 to = new Vec3(x, y, z).subtract(this.grimoray.position());
        double dist = to.length();
        Vec3 vel = Vec3.ZERO;
        if (dist > 1.0E-4) {
            vel = to.scale(Math.min(this.speed, dist) / dist);
        }
        List<Grimoray> others = this.grimoray.level().getEntitiesOfClass(Grimoray.class, this.grimoray.getBoundingBox().inflate(this.separation), e -> e != this.grimoray);
        for (Grimoray other : others) {
            Vec3 away = this.grimoray.position().subtract(other.position());
            double d = away.length();
            if (!(d > 1.0E-4) || !(d < this.separation)) continue;
            vel = vel.add(away.normalize().scale((this.separation - d) / this.separation));
        }
        this.grimoray.setDeltaMovement(vel);
    }
}

