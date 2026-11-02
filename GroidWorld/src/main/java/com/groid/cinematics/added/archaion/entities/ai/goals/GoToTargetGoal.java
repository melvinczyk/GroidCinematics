package com.groid.cinematics.added.archaion.entities.ai.goals;

import com.groid.cinematics.added.archaion.api.entity.ActionManager;
import com.groid.cinematics.added.archaion.entities.ai.ACEntity;
import java.util.EnumSet;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class GoToTargetGoal
extends Goal {
    protected final Mob entity;
    protected final float speedModifier;
    protected int pathRecalcTicks;
    protected float distToTarget;
    private Vec3 fallbackDir = Vec3.ZERO;
    private Vec3 lastPos = Vec3.ZERO;
    private boolean inFallback;
    private int stuckTicks;
    private int escapeSide = 1;

    public GoToTargetGoal(Mob entity, float speedModifier, float distToTarget) {
        this.entity = entity;
        this.speedModifier = speedModifier;
        this.distToTarget = distToTarget;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    public boolean canUse() {
        return this.entity.getTarget() != null && this.entity.getTarget().isAlive() && this.entity.getTarget().distanceTo((Entity)this.entity) > this.distToTarget;
    }

    public boolean canContinueToUse() {
        return this.canUse();
    }

    public void tick() {
        boolean stalled;
        LivingEntity target = this.entity.getTarget();
        if (target == null) {
            return;
        }
        boolean far = this.entity.distanceTo((Entity)target) > this.distToTarget;
        boolean bl = stalled = !this.hasHorizontalProgress();
        if (--this.pathRecalcTicks <= 0) {
            this.pathRecalcTicks = 8;
            boolean navOk = this.entity.getNavigation().moveTo(target.position().x, target.position().y, target.position().z, (double)this.speedModifier);
            if (this.inFallback) {
                if (navOk && !stalled) {
                    this.inFallback = false;
                }
            } else if (!navOk) {
                this.inFallback = true;
                this.fallbackDir = this.headingTo(target);
            }
        }
        if (!this.inFallback && far && this.entity.getNavigation().isInProgress() && stalled) {
            this.inFallback = true;
            this.fallbackDir = this.headingTo(target);
            this.entity.getNavigation().stop();
        }
        if (this.inFallback) {
            this.applyFallbackSteering(target, stalled);
        }
    }

    private boolean isBusyWithAction() {
        ACEntity ac;
        Mob mob = this.entity;
        return mob instanceof ACEntity && (ac = (ACEntity)mob).getActionManagers().stream().anyMatch(m -> ((ActionManager)m).isBusy());
    }

    private void applyFallbackSteering(LivingEntity target, boolean stalled) {
        if (this.isBusyWithAction()) {
            return;
        }
        if (stalled) {
            ++this.stuckTicks;
            if (this.stuckTicks % 8 == 0) {
                this.escapeSide = -this.escapeSide;
            }
            this.fallbackDir = GoToTargetGoal.directionFromYaw(GoToTargetGoal.yawOf(this.fallbackDir) + (float)this.escapeSide * 30.0f);
        } else {
            this.stuckTicks = 0;
            Vec3 toTarget = this.headingTo(target);
            if (toTarget.lengthSqr() > 0.0) {
                float yaw = GoToTargetGoal.yawOf(this.fallbackDir);
                float eased = Mth.rotLerp((float)0.4f, (float)yaw, (float)GoToTargetGoal.yawOf(toTarget));
                float turn = Mth.clamp((float)Mth.degreesDifference((float)yaw, (float)eased), (float)-1.75f, (float)1.75f);
                this.fallbackDir = GoToTargetGoal.directionFromYaw(yaw + turn);
            }
        }
        this.fallbackDir = this.avoidWalls(this.fallbackDir);
        double vy = this.entity.getDeltaMovement().y;
        this.entity.setDeltaMovement(this.fallbackDir.scale(this.walkSpeed()).add(0.0, vy, 0.0));
        float yaw = GoToTargetGoal.yawOf(this.fallbackDir);
        this.entity.setYRot(yaw);
        this.entity.yBodyRot = yaw;
    }

    private boolean hasHorizontalProgress() {
        double dx = this.entity.getX() - this.lastPos.x;
        double dz = this.entity.getZ() - this.lastPos.z;
        this.lastPos = this.entity.position();
        return dx * dx + dz * dz >= 9.0E-4;
    }

    private double walkSpeed() {
        return this.entity.getAttributeValue(Attributes.MOVEMENT_SPEED) * (double)this.speedModifier;
    }

    private Vec3 avoidWalls(Vec3 dir) {
        Vec3 from = this.entity.position().add(0.0, (double)this.entity.getBbHeight() * 0.5, 0.0);
        double probe = (double)this.entity.getBbWidth() * 0.5 + 1.5;
        BlockHitResult hit = this.entity.level().clip(new ClipContext(from, from.add(dir.scale(probe)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)this.entity));
        if (hit.getType() == HitResult.Type.BLOCK && hit.getDirection().getAxis().isHorizontal()) {
            Vec3 normal = Vec3.atLowerCornerOf((Vec3i)hit.getDirection().getNormal());
            Vec3 tangent = dir.subtract(normal.scale(dir.dot(normal)));
            tangent = tangent.lengthSqr() < 1.0E-6 ? new Vec3(-normal.z, 0.0, normal.x) : tangent.normalize();
            return GoToTargetGoal.directionFromYaw(GoToTargetGoal.yawOf(dir) + Mth.clamp((float)Mth.degreesDifference((float)GoToTargetGoal.yawOf(dir), (float)GoToTargetGoal.yawOf(tangent)), (float)-22.0f, (float)22.0f));
        }
        return dir;
    }

    private Vec3 headingTo(LivingEntity target) {
        Vec3 dir = target.position().subtract(this.entity.position()).with(Direction.Axis.Y, 0.0);
        double len = dir.length();
        return len < 1.0E-4 ? Vec3.ZERO : dir.normalize();
    }

    private static float yawOf(Vec3 dir) {
        return (float)(Mth.atan2((double)(-dir.x), (double)dir.z) * 57.2957763671875);
    }

    private static Vec3 directionFromYaw(float yaw) {
        float rad = yaw * ((float)Math.PI / 180);
        return new Vec3((double)(-Mth.sin((float)rad)), 0.0, (double)Mth.cos((float)rad));
    }

    public void stop() {
        this.entity.getNavigation().stop();
        this.inFallback = false;
    }
}

