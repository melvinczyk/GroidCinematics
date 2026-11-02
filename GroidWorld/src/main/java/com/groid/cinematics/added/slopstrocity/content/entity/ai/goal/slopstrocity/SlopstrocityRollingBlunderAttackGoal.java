package com.groid.cinematics.added.slopstrocity.content.entity.ai.goal.slopstrocity;

import com.groid.cinematics.added.slopstrocity.api.vfx.ScreenShakeEffect;
import com.groid.cinematics.added.slopstrocity.content.entity.boss.Slopstrocity;
import com.groid.cinematics.added.slopstrocity.content.registry.SlopstrocitySoundEvents;
import com.groid.cinematics.added.slopstrocity.util.MathUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class SlopstrocityRollingBlunderAttackGoal
extends Goal {
    private static final double EPSILON = 1.0E-4;
    private static final double ROLL_START_TICK = 9.0;
    private static final double ROLL_END_TICK = 96.0;
    public static final double ATTACK_END_TICK = 112.0;
    private static final double RICOCHET_MAX_ARC_DEG = 70.0;
    private static final double RICOCHET_TARGET_BIAS = 0.3;
    private static final int RICOCHET_COOLDOWN = 2;
    private static final double PARABOLIC_TURN_TICKS = 22.0;
    private static final double PARABOLIC_TURN_STEP = 0.28;
    private static final double MIN_PROGRESS = 0.05;
    private final Slopstrocity owner;
    private final double rollSpeedMultiplier;
    private final double minInitiationRange;
    private final double maxInitiationRange;
    private final double cooldownTicks;
    private double curCooldown;
    @Nullable
    private LivingEntity focusedTarget;
    @Nullable
    private Vec3 rollDirection;
    private double curTick;
    private double prevX;
    private double prevZ;
    private boolean pushedLastTick;
    private double ticksSinceImpact;
    private boolean turnActive;
    private int ricochetCooldown;
    private int probeGate;
    private final BlockPos.MutableBlockPos solidProbePos = new BlockPos.MutableBlockPos();

    public SlopstrocityRollingBlunderAttackGoal(Slopstrocity owner, double rollSpeedMultiplier, double minInitiationRange, double maxInitiationRange, double cooldownTicks) {
        this.owner = owner;
        this.rollSpeedMultiplier = rollSpeedMultiplier;
        this.minInitiationRange = minInitiationRange;
        this.maxInitiationRange = maxInitiationRange;
        this.cooldownTicks = cooldownTicks;
    }

    public SlopstrocityRollingBlunderAttackGoal(Slopstrocity owner, double rollSpeedMultiplier, double cooldownTicks) {
        this(owner, rollSpeedMultiplier, 12.0, 36.0, cooldownTicks);
    }

    public SlopstrocityRollingBlunderAttackGoal(Slopstrocity owner, double rollSpeedMultiplier) {
        this(owner, rollSpeedMultiplier, 12.0, 36.0, 100.0);
    }

    public boolean canUse() {
        if (this.owner == null || !this.owner.isAlive() || this.owner.isAttacking()) {
            return false;
        }
        LivingEntity target = this.owner.getTarget();
        if (target == null || !target.isAlive() || !target.isAttackable()) {
            return false;
        }
        return (this.curCooldown -= 1.0) <= 0.0 && !this.owner.isDoozy() && MathUtil.isBetween((double)this.owner.distanceTo((Entity)target), this.minInitiationRange, this.maxInitiationRange) && this.owner.getRandom().nextDouble() >= 0.9;
    }

    public boolean canContinueToUse() {
        return this.owner != null && !this.owner.isDeadOrDying() && !this.owner.isDoozy() && this.curTick < 112.0;
    }

    public void start() {
        this.curTick = 0.0;
        this.rollDirection = null;
        this.focusedTarget = this.owner.getTarget();
        this.prevX = this.owner.getX();
        this.prevZ = this.owner.getZ();
        this.pushedLastTick = false;
        this.ticksSinceImpact = 0.0;
        this.turnActive = false;
        this.ricochetCooldown = 0;
        this.probeGate = 0;
        this.owner.setAttackId((byte)4);
        this.owner.stopAnimation("Idle");
        this.owner.playAnimation("Rolling Blunder Attack", true);
        this.owner.getNavigation().stop();
        this.owner.setDeltaMovement(0.0, this.owner.getDeltaMovement().y, 0.0);
        this.owner.setRollingBlunderTicks(0);
        this.owner.playSound((SoundEvent)SlopstrocitySoundEvents.SLOPSTROCITY_ROLLING_BLUNDER_ATTACK_INTRO.get());
    }

    public void stop() {
        this.focusedTarget = null;
        this.rollDirection = null;
        this.curCooldown = this.cooldownTicks;
        this.owner.resetAttackId();
        this.owner.setDeltaMovement(0.0, this.owner.getDeltaMovement().y, 0.0);
        this.owner.stopAnimation("Rolling Blunder Attack");
        this.owner.setRollingBlunderTicks(0);
        this.owner.setTopsyTurvyDuration((int)((double)this.owner.getRandom().nextInt(2, 5) * 1.79) * 20);
        this.owner.playSound((SoundEvent)SlopstrocitySoundEvents.SLOPSTROCITY_ROLLING_BLUNDER_ATTACK_END.get());
        this.owner.playSound((SoundEvent)(Math.abs(this.owner.getLastHurtMobTimestamp() - this.owner.tickCount) < 112 ? SlopstrocitySoundEvents.SLOPSTROCITY_ROLLING_BLUNDER_ATTACK_OUTRO_HIT : SlopstrocitySoundEvents.SLOPSTROCITY_ROLLING_BLUNDER_ATTACK_NEAR_MISS).get(), 2.0f, 1.0f);
    }

    public boolean requiresUpdateEveryTick() {
        return true;
    }

    public boolean isInterruptable() {
        return this.owner.isDeadOrDying() || this.owner.isDoozy();
    }

    public void tick() {
        this.owner.getNavigation().stop();
        this.curTick += 1.0;
        this.owner.setRollingBlunderTicks((int)this.curTick);
        if (this.curTick == 9.0) {
            new ScreenShakeEffect(this.owner.blockPosition(), 23.5, 0.0158f, 24.235f, 1.0f).enqueue(this.owner.level());
        }
        if (this.curTick <= 9.0) {
            this.owner.setDeltaMovement(0.0, this.owner.getDeltaMovement().y, 0.0);
        } else if (this.curTick < 96.0) {
            if (this.rollDirection == null) {
                this.rollDirection = this.initialRollDirection();
            }
            this.tickRolling();
        } else {
            this.owner.setDeltaMovement(0.0, this.owner.getDeltaMovement().y, 0.0);
        }
    }

    private void tickRolling() {
        LivingEntity target = this.currentTarget();
        if (this.ricochetCooldown > 0) {
            --this.ricochetCooldown;
            this.rollStraight();
        } else {
            double moved = Math.hypot(this.owner.getX() - this.prevX, this.owner.getZ() - this.prevZ);
            boolean hit = this.owner.horizontalCollision || this.pushedLastTick && moved < 0.05;
            boolean wallAhead = false;
            if (!hit && this.rollDirection != null) {
                if (this.probeGate <= 0) {
                    wallAhead = this.isDirectionBlocked(this.rollDirection.x, this.rollDirection.z);
                    this.probeGate = 1;
                } else {
                    --this.probeGate;
                }
            }
            if (hit || wallAhead) {
                this.ricochet(target);
                this.ticksSinceImpact = 0.0;
                this.turnActive = false;
                this.ricochetCooldown = 2;
                this.probeGate = 0;
            } else if (this.turnActive) {
                this.parabolicXZTurn(target);
            } else {
                this.ticksSinceImpact += 1.0;
                if (target != null && this.ticksSinceImpact > 22.0) {
                    this.turnActive = true;
                    this.parabolicXZTurn(target);
                } else {
                    this.rollStraight();
                }
            }
        }
        this.hitTargetsDuringRoll();
        this.prevX = this.owner.getX();
        this.prevZ = this.owner.getZ();
        this.pushedLastTick = true;
    }

    private void rollStraight() {
        if (this.rollDirection == null) {
            this.rollDirection = this.randomHorizontalDirection();
        }
        this.owner.setDeltaMovement(this.rollDirection.x * this.rollSpeedMultiplier, this.owner.getDeltaMovement().y, this.rollDirection.z * this.rollSpeedMultiplier);
        this.faceDirection(this.rollDirection);
    }

    private void ricochet(@Nullable LivingEntity target) {
        Vec3 newDirection;
        Vec3 targetDir;
        new ScreenShakeEffect(this.owner.blockPosition(), 28.5, 0.0198f, 29.235f, 0.95f).enqueue(this.owner.level());
        Vec3 dir = this.rollDirection != null ? this.rollDirection : new Vec3(1.0, 0.0, 0.0);
        double dx = dir.x;
        double dz = dir.z;
        double[][] reflections = new double[][]{{-dx, dz}, {dx, -dz}, {-dx, -dz}};
        Vec3 bounce = this.bestOpenDirection(reflections, dx, dz);
        if (bounce == null) {
            double[][] axes = new double[][]{{1.0, 0.0}, {-1.0, 0.0}, {0.0, 1.0}, {0.0, -1.0}};
            bounce = this.bestOpenDirection(axes, dx, dz);
        }
        if (bounce == null) {
            bounce = this.randomHorizontalDirection();
        }
        if ((targetDir = this.directionTo(target)) != null && bounce.dot(targetDir) > 0.0) {
            double r = 0.7;
            newDirection = new Vec3(bounce.x * r + targetDir.x * 0.3, 0.0, bounce.z * r + targetDir.z * 0.3).normalize();
        } else {
            newDirection = this.randomDirectionWithinArc(bounce);
        }
        this.rollDirection = newDirection;
        this.owner.playSound((SoundEvent)SlopstrocitySoundEvents.SLOPSTROCITY_ROLLING_BLUNDER_ATTACK_PINWHEEL_HIT.get());
        this.rollStraight();
    }

    @Nullable
    private Vec3 bestOpenDirection(double[][] candidates, double dx, double dz) {
        Vec3 best = null;
        double bestScore = Double.NEGATIVE_INFINITY;
        for (double[] c : candidates) {
            double score;
            if (this.isDirectionBlocked(c[0], c[1]) || !((score = c[0] * dx + c[1] * dz) > bestScore)) continue;
            bestScore = score;
            best = new Vec3(c[0], 0.0, c[1]).normalize();
        }
        return best;
    }

    private void parabolicXZTurn(@Nullable LivingEntity target) {
        Vec3 targetDir = this.directionTo(target);
        if (this.rollDirection == null) {
            this.rollDirection = targetDir != null ? targetDir : this.randomHorizontalDirection();
            this.rollStraight();
            return;
        }
        if (targetDir == null) {
            this.turnActive = false;
            this.rollStraight();
            return;
        }
        double angle = Math.acos(Mth.clamp((double)this.rollDirection.dot(targetDir), (double)-1.0, (double)1.0));
        double step = Math.min(0.28, angle);
        if (step <= 0.01) {
            this.rollDirection = targetDir;
            this.turnActive = false;
            this.ticksSinceImpact = 0.0;
        } else {
            this.rollDirection = this.rotateHorizontalTowards(this.rollDirection, targetDir, step);
        }
        this.rollStraight();
    }

    private Vec3 rotateHorizontalTowards(Vec3 from, Vec3 to, double step) {
        double side = from.x * to.z - from.z * to.x;
        double s = side > 0.0 ? 1.0 : -1.0;
        double cs = Math.cos(step);
        double ss = Math.sin(step);
        double rx = from.x * cs - from.z * ss * s;
        double rz = from.x * ss * s + from.z * cs;
        return new Vec3(rx, 0.0, rz).normalize();
    }

    private void faceDirection(Vec3 direction) {
        this.owner.setYRot((float)(Mth.atan2((double)direction.z, (double)direction.x) * 57.29577951308232 + 90.0));
    }

    @Nullable
    private LivingEntity currentTarget() {
        if (this.focusedTarget != null && this.isValidTarget(this.focusedTarget)) {
            return this.focusedTarget;
        }
        this.focusedTarget = this.owner.getTarget();
        return this.isValidTarget(this.focusedTarget) ? this.focusedTarget : null;
    }

    private boolean isValidTarget(@Nullable LivingEntity target) {
        return target != null && target.isAlive() && target.isAttackable() && !target.isInvulnerable() && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(target);
    }

    @Nullable
    private Vec3 directionTo(@Nullable LivingEntity target) {
        double dz;
        if (!this.isValidTarget(target)) {
            return null;
        }
        double dx = target.getX() - this.owner.getX();
        double length = Math.hypot(dx, dz = target.getZ() - this.owner.getZ());
        if (length < 0.5) {
            return null;
        }
        return new Vec3(dx / length, 0.0, dz / length);
    }

    private Vec3 initialRollDirection() {
        Vec3 dirToTarget = this.directionTo(this.currentTarget());
        return dirToTarget != null ? dirToTarget : this.randomHorizontalDirection();
    }

    private Vec3 randomHorizontalDirection() {
        double chosenAngle = this.owner.getRandom().nextDouble() * Math.PI * 2.0;
        return new Vec3(Math.cos(chosenAngle), 0.0, Math.sin(chosenAngle));
    }

    private Vec3 randomDirectionWithinArc(Vec3 base) {
        double degrees = this.owner.getRandom().nextDouble() * 70.0 - 35.0;
        double radians = degrees * Math.PI / 180.0;
        double c = Math.cos(radians);
        double s = Math.sin(radians);
        return new Vec3(base.x * c - base.z * s, 0.0, base.x * s + base.z * c).normalize();
    }

    private boolean isDirectionBlocked(double dirX, double dirZ) {
        double len = Math.hypot(dirX, dirZ);
        if (len < 1.0E-4) {
            return false;
        }
        double nx = dirX / len;
        double nz = dirZ / len;
        double radius = (double)this.owner.getBbWidth() / 2.0;
        double probe = radius + 0.35;
        double cx = this.owner.getX() + nx * probe;
        double cz = this.owner.getZ() + nz * probe;
        double feetY = this.owner.getY();
        int topBlockY = Mth.ceil((double)this.owner.getBoundingBox().maxY);
        int samples = 5;
        for (int i = 0; i < samples; ++i) {
            double offset = -radius + 2.0 * radius * (double)i / ((double)samples - 1.0);
            double px = cx + -nz * offset;
            double pz = cz + nx * offset;
            if (!this.isSolidAt(px, pz, feetY, topBlockY)) continue;
            return true;
        }
        return false;
    }

    private boolean isSolidAt(double x, double z, double feetY, int topBlockY) {
        Level curLevel = this.owner.level();
        this.solidProbePos.set(Mth.floor((double)x), Mth.floor((double)feetY), Mth.floor((double)z));
        for (int blockY = Mth.floor((double)feetY); blockY <= topBlockY; ++blockY) {
            this.solidProbePos.setY(blockY);
            BlockState curProbedState = curLevel.getBlockState((BlockPos)this.solidProbePos);
            if (curProbedState.isAir() || curProbedState.getCollisionShape((BlockGetter)curLevel, (BlockPos)this.solidProbePos).isEmpty() || !((double)blockY + 1.0 > feetY)) continue;
            return true;
        }
        return false;
    }

    private void hitTargetsDuringRoll() {
        AABB ownerBox = this.owner.getBoundingBox();
        for (LivingEntity candidate2 : this.owner.level().getEntitiesOfClass(LivingEntity.class, ownerBox, candidate -> candidate != this.owner && this.isValidTarget((LivingEntity)candidate))) {
            this.knockbackTarget(candidate2);
        }
    }

    private void knockbackTarget(LivingEntity target) {
        if (target.noPhysics) {
            return;
        }
        target.hurt(this.owner.level().damageSources().mobAttack((LivingEntity)this.owner), Math.max(5.0f, 20.5f - this.owner.distanceTo((Entity)target)));
        this.owner.setLastHurtMob((Entity)target);
        double targetAngle = (MathUtil.getAngleBetweenEntities((Entity)this.owner, (Entity)target) + 90.0) * Math.PI / 180.0;
        double knockbackMultiplier = -1.554;
        Vec3 targetDelta = target.getDeltaMovement();
        double baseVertical = targetDelta.lengthSqr() < 1.0E-4 ? 0.0 : targetDelta.normalize().y;
        double upwardKick = (this.owner.getRandom().nextDouble() * 2.0 + 0.2) * 0.7;
        target.setDeltaMovement(knockbackMultiplier * Math.cos(targetAngle), baseVertical + upwardKick, knockbackMultiplier * Math.sin(targetAngle));
        if (target.hurtTime == target.hurtDuration) {
            this.owner.playSound((SoundEvent)SlopstrocitySoundEvents.SLOPSTROCITY_ROLLING_BLUNDER_ATTACK_HIT.get());
        }
    }
}

