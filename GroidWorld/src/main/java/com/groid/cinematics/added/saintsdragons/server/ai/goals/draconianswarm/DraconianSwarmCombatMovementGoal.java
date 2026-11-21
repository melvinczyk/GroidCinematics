package com.groid.cinematics.added.saintsdragons.server.ai.goals.draconianswarm;

import com.groid.cinematics.added.saintsdragons.server.entity.draconianswarm.AbstractDraconianSwarmEntity;
import java.util.EnumSet;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.Goal.Flag;
import net.minecraft.world.phys.Vec3;

public class DraconianSwarmCombatMovementGoal extends Goal {
    private final AbstractDraconianSwarmEntity swarm;
    private DraconianSwarmCombatMovementGoal.Phase phase;
    private Vec3 retreatPoint;
    private int phaseTicks;
    private int waypointTicks;

    public DraconianSwarmCombatMovementGoal(AbstractDraconianSwarmEntity swarm) {
        this.swarm = swarm;
        this.setFlags(EnumSet.of(Flag.MOVE, Flag.LOOK));
    }

    public boolean canUse() {
        LivingEntity target = this.swarm.getTarget();
        return target != null && target.isAlive();
    }

    public boolean canContinueToUse() {
        return this.canUse();
    }

    public void start() {
        if (this.swarm.hasCombatRetreatRequest()) {
            this.beginRetreat(this.swarm.consumeCombatRetreatDistance());
        } else if (this.swarm.getCombatStyle() == AbstractDraconianSwarmEntity.CombatStyle.PRECISE) {
            this.beginApproach();
        } else {
            this.beginOrbit();
        }

    }

    public void stop() {
        this.swarm.setCombatAttackWindow(false);
        this.swarm.releaseCombatAttack();
        this.swarm.getSwarmFlightController().clearWaypoint();
        this.retreatPoint = null;
    }

    public void tick() {
        LivingEntity target = this.swarm.getTarget();
        if (target != null) {
            this.swarm.getLookControl().setLookAt(target, 100.0F, 100.0F);
            if (this.swarm.hasCombatRetreatRequest()) {
                this.beginRetreat(this.swarm.consumeCombatRetreatDistance());
            }

            switch (this.phase) {
                case ORBIT:
                    this.tickOrbit(target);
                    break;
                case APPROACH:
                    this.tickApproach(target);
                    break;
                case RETREAT:
                    this.tickRetreat(target);
            }

        }
    }

    private void tickOrbit(LivingEntity target) {
        this.swarm.setCombatAttackWindow(false);
        if (--this.phaseTicks <= 0) {
            this.beginApproach();
        } else {
            if (--this.waypointTicks <= 0 || this.swarm.getSwarmFlightController().isIdle()) {
                this.waypointTicks = 10;
                DraconianSwarmCoordinator.OrbitSlot slot = DraconianSwarmCoordinator.getOrbitSlot(this.swarm, target);
                double direction = (target.getId() & 1) == 0 ? 1.0D : -1.0D;
                double coordinatedAngle = (double)target.tickCount * 0.07D * direction + slot.angleOffset();
                double radius = this.swarm.getCombatOrbitRadius();
                double height = this.swarm.getCombatOrbitHeight();
                Vec3 anchor = target.getBoundingBox().getCenter();
                Vec3 orbitPoint = anchor.add(Math.cos(coordinatedAngle) * radius, height, Math.sin(coordinatedAngle) * radius);
                this.swarm.getSwarmFlightController().setWaypoint(orbitPoint, this.swarm.getOrbitSpeed());
            }

        }
    }

    private void tickApproach(LivingEntity target) {
        if (DraconianSwarmCoordinator.isAttackReservedByOther(this.swarm, target)) {
            this.beginOrbit();
        } else {
            this.swarm.setCombatAttackWindow(true);
            Vec3 velocity = target.getDeltaMovement();
            double prediction = this.swarm.getCombatStyle() == AbstractDraconianSwarmEntity.CombatStyle.PRECISE ? 2.0D : 3.0D;
            Vec3 targetPoint = target.position().add(velocity.x * prediction, (double)target.getBbHeight() * 0.55D + velocity.y, velocity.z * prediction);
            this.swarm.getSwarmFlightController().setDirectWaypoint(targetPoint, this.swarm.getChaseSpeed());
        }
    }

    private void tickRetreat(LivingEntity target) {
        this.swarm.setCombatAttackWindow(false);
        if (this.retreatPoint != null && --this.phaseTicks > 0 && !(this.swarm.position().distanceToSqr(this.retreatPoint) < 2.25D)) {
            this.swarm.getSwarmFlightController().setDirectWaypoint(this.retreatPoint, this.swarm.getRetreatSpeed());
            this.swarm.getLookControl().setLookAt(target, 100.0F, 100.0F);
        } else {
            if (this.swarm.getCombatStyle() == AbstractDraconianSwarmEntity.CombatStyle.PRECISE) {
                this.beginApproach();
            } else {
                this.beginOrbit();
            }

        }
    }

    private void beginOrbit() {
        this.phase = DraconianSwarmCombatMovementGoal.Phase.ORBIT;
        this.phaseTicks = this.swarm.getOrbitDurationTicks();
        this.waypointTicks = 0;
        this.retreatPoint = null;
        this.swarm.setCombatAttackWindow(false);
    }

    private void beginApproach() {
        this.phase = DraconianSwarmCombatMovementGoal.Phase.APPROACH;
        this.retreatPoint = null;
        this.swarm.setCombatAttackWindow(true);
    }

    private void beginRetreat(double distance) {
        LivingEntity target = this.swarm.getTarget();
        if (target == null) {
            this.beginOrbit();
        } else {
            Vec3 away = this.swarm.getBoundingBox().getCenter().subtract(target.getBoundingBox().getCenter());
            if (away.lengthSqr() < 1.0E-4D) {
                away = this.swarm.getLookAngle().scale(-1.0D);
            }

            away = away.normalize();
            this.retreatPoint = this.swarm.position().add(away.scale(distance)).add(0.0D, 1.5D, 0.0D);
            this.phase = DraconianSwarmCombatMovementGoal.Phase.RETREAT;
            this.phaseTicks = 30;
            this.swarm.setCombatAttackWindow(false);
            this.swarm.getSwarmFlightController().setDirectWaypoint(this.retreatPoint, this.swarm.getRetreatSpeed());
        }
    }

    private static enum Phase {
        ORBIT,
        APPROACH,
        RETREAT;
    }
}
