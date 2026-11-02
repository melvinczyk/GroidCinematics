package com.groid.cinematics.added.slopstrocity.content.entity.ai.goal.slopstrocity;

import com.groid.cinematics.added.slopstrocity.api.vfx.ScreenShakeEffect;
import com.groid.cinematics.added.slopstrocity.content.entity.boss.Slopstrocity;
import com.groid.cinematics.added.slopstrocity.util.EntityUtil;
import com.groid.cinematics.added.slopstrocity.util.MathUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class SlopstrocityLeapChequeAttackGoal
extends Goal {
    private static final double START_ANIM_TICKS = 30.0;
    private static final double TAKEOFF_TICK = 17.2;
    private static final double END_ANIM_TICKS = 18.4;
    private static final double DEFAULT_LEAP_POWER = 1.8;
    private static final double DEFAULT_LEAP_ARC = 1.05;
    private static final double DEFAULT_ARC_START_TICK = 0.0;
    private static final double DEFAULT_COOLDOWN_TICKS = 100.0;
    private static final double DEFAULT_MIN_INITIATION_RANGE = 28.0;
    private static final double DEFAULT_MAX_INITIATION_RANGE = 50.0;
    private final Slopstrocity owner;
    private final double leapPower;
    private final double leapArc;
    private final double arcStartTick;
    private final double cooldownTicks;
    private final double minInitiationRange;
    private final double maxInitiationRange;
    private double curCooldown;
    private double curTick;
    private Phase curPhase = Phase.START;
    @Nullable
    private LivingEntity focusedTarget;
    @Nullable
    private Vec3 leapDirection;
    private boolean takeoffTriggered;
    private double arcTicks;
    private boolean prevGrounded;

    public SlopstrocityLeapChequeAttackGoal(Slopstrocity owner, double leapPower, double leapArc, double arcStartTick, double cooldownTicks, double minInitiationRange, double maxInitiationRange) {
        this.owner = owner;
        this.leapPower = leapPower;
        this.leapArc = leapArc;
        this.arcStartTick = arcStartTick;
        this.cooldownTicks = cooldownTicks;
        this.minInitiationRange = minInitiationRange;
        this.maxInitiationRange = maxInitiationRange;
    }

    public SlopstrocityLeapChequeAttackGoal(Slopstrocity owner, double leapPower, double leapArc, double arcStartTick, double cooldownTicks) {
        this(owner, leapPower, leapArc, arcStartTick, cooldownTicks, 28.0, 50.0);
    }

    public SlopstrocityLeapChequeAttackGoal(Slopstrocity owner, double leapPower, double leapArc, double arcStartTick) {
        this(owner, leapPower, leapArc, arcStartTick, 100.0);
    }

    public SlopstrocityLeapChequeAttackGoal(Slopstrocity owner, double leapPower, double leapArc) {
        this(owner, leapPower, leapArc, 0.0);
    }

    public SlopstrocityLeapChequeAttackGoal(Slopstrocity owner) {
        this(owner, 1.8, 1.05);
    }

    public boolean canUse() {
        if (this.owner == null || !this.owner.isAlive() || this.owner.isAttacking()) {
            return false;
        }
        LivingEntity target = this.owner.getTarget();
        if (target == null || !target.isAlive() || !target.isAttackable()) {
            return false;
        }
        return (this.curCooldown -= 1.0) <= 0.0 && !this.owner.isDoozy() && MathUtil.isBetween((double)this.owner.distanceTo((Entity)target), this.minInitiationRange, this.maxInitiationRange) && this.owner.getRandom().nextDouble() >= 0.85;
    }

    public boolean canContinueToUse() {
        if (this.owner == null || this.owner.isDeadOrDying() || this.owner.isDoozy()) {
            return false;
        }
        return this.curPhase != Phase.END || this.curTick < 18.4;
    }

    public void start() {
        this.curTick = 0.0;
        this.curPhase = Phase.START;
        this.focusedTarget = this.owner.getTarget();
        this.leapDirection = null;
        this.takeoffTriggered = false;
        this.arcTicks = 0.0;
        this.prevGrounded = this.owner.onGround();
        this.owner.setAttackId((byte)5);
        this.owner.stopAnimation("Idle");
        this.owner.playAnimation("Leap Cheque Attack (Start)", true);
        this.owner.getNavigation().stop();
        this.owner.setDeltaMovement(0.0, this.owner.getDeltaMovement().y, 0.0);
    }

    public void stop() {
        this.focusedTarget = null;
        this.leapDirection = null;
        this.curCooldown = this.cooldownTicks;
        this.owner.resetAttackId();
        this.owner.setDeltaMovement(0.0, this.owner.getDeltaMovement().y, 0.0);
        this.owner.stopAnimation("Leap Cheque Attack (Start)");
        this.owner.stopAnimation("Leap Cheque Attack (Loop)");
        this.owner.stopAnimation("Leap Cheque Attack (End)");
        this.owner.playAnimation("Idle", true);
    }

    public boolean requiresUpdateEveryTick() {
        return true;
    }

    public boolean isInterruptable() {
        return this.owner.isDeadOrDying() || this.owner.isDoozy();
    }

    public void tick() {
        this.curTick += 1.0;
        switch (this.curPhase.ordinal()) {
            case 0: {
                this.tickStart();
                break;
            }
            case 1: {
                this.tickLoop();
                break;
            }
            case 2: {
                this.tickEnd();
            }
        }
        this.prevGrounded = this.owner.onGround();
    }

    private void tickStart() {
        this.owner.getNavigation().stop();
        if (!this.takeoffTriggered && this.curTick >= 17.2) {
            this.takeoffTriggered = true;
            this.takeoff();
        }
        if (this.takeoffTriggered) {
            this.tickAirborne();
        } else {
            this.owner.setDeltaMovement(0.0, this.owner.getDeltaMovement().y, 0.0);
        }
        if (this.curTick >= 30.0) {
            this.beginLoop();
        }
    }

    private void takeoff() {
        LivingEntity target = this.currentTarget();
        this.leapDirection = this.directionTo(target);
        if (this.leapDirection == null) {
            this.leapDirection = this.randomHorizontalDirection();
        }
        this.faceDirection(this.leapDirection);
        this.owner.setDeltaMovement(0.0, this.leapPower, 0.0);
        this.arcTicks = 0.0;
        new ScreenShakeEffect(this.owner.blockPosition(), 55.0, 0.0086f, 64.0f, 1.35f).enqueue(this.owner.level());
        this.owner.initializeQuake(3.0, 10.0, () -> this.owner.causeAestheticEarthquake(this.owner.getCurrentAnimatedBlockOffset(), 360.0f, 1.0 + this.owner.getCurrentAnimatedBlockOffset() * 0.15), Double.valueOf(this.owner.getYRot()), this.owner.blockPosition(), this.owner.getBoundingBox());
    }

    private void beginLoop() {
        this.curPhase = Phase.LOOP;
        this.curTick = 0.0;
        this.owner.stopAnimation("Leap Cheque Attack (Start)");
        this.owner.playAnimation("Leap Cheque Attack (Loop)", true);
    }

    private void tickLoop() {
        this.tickAirborne();
    }

    private void tickAirborne() {
        this.owner.getNavigation().stop();
        if (this.owner.onGround() && !this.prevGrounded) {
            this.land();
            return;
        }
        if (this.arcTicks >= this.arcStartTick && this.leapDirection != null) {
            this.owner.setDeltaMovement(this.leapDirection.x * this.leapArc, this.owner.getDeltaMovement().y, this.leapDirection.z * this.leapArc);
            this.faceDirection(this.leapDirection);
        } else {
            this.owner.setDeltaMovement(0.0, this.owner.getDeltaMovement().y, 0.0);
        }
        this.arcTicks += 1.0;
    }

    private void land() {
        this.curPhase = Phase.END;
        this.curTick = 0.0;
        this.owner.setDeltaMovement(0.0, this.owner.getDeltaMovement().y, 0.0);
        this.owner.stopAnimation("Leap Cheque Attack (Loop)");
        this.owner.playAnimation("Leap Cheque Attack (End)", true);
        new ScreenShakeEffect(this.owner.blockPosition(), 70.5, 0.0046f, 87.12f, 1.4f).enqueue(this.owner.level());
        this.owner.initializeQuake(3.0, 15.0, () -> this.owner.causeAestheticEarthquake(this.owner.getCurrentAnimatedBlockOffset(), 360.0f, 1.0 + this.owner.getCurrentAnimatedBlockOffset() * 0.2), Double.valueOf(this.owner.getYRot()), this.owner.blockPosition(), this.owner.getBoundingBox());
        this.owner.hurtTargets(this.owner, this.owner.getTarget(), EntityUtil.getAllEntitiesAround((Entity)this.owner, 6.0, 6.0, 6.0, 5.55).stream().filter(entity -> !this.owner.isAlliedTo((Entity)entity) && !entity.isAlliedTo((Entity)this.owner) && this.owner.getClass() != entity.getClass() && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(entity)).toList());
    }

    private void tickEnd() {
        this.owner.getNavigation().stop();
        this.owner.setDeltaMovement(0.0, this.owner.getDeltaMovement().y, 0.0);
    }

    private void faceDirection(Vec3 direction) {
        this.owner.setYRot((float)(Mth.atan2((double)direction.z, (double)direction.x) * 57.29577951308232 - 90.0));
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

    private Vec3 randomHorizontalDirection() {
        double angle = this.owner.getRandom().nextDouble() * Math.PI * 2.0;
        return new Vec3(Math.cos(angle), 0.0, Math.sin(angle));
    }

    private static enum Phase {
        START,
        LOOP,
        END;

    }
}

