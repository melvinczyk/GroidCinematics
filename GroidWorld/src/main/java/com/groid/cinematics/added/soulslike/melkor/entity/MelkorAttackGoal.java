package com.groid.cinematics.added.soulslike.melkor.entity;

import com.groid.cinematics.added.soulslike.melkor.attack.DamageWindow;
import com.groid.cinematics.added.soulslike.melkor.attack.HitShape;
import com.groid.cinematics.added.soulslike.melkor.attack.MelkorAttack;
import com.groid.cinematics.added.soulslike.melkor.attack.MelkorAttackEffects;
import com.groid.cinematics.added.soulslike.melkor.attack.MelkorAttacks;
import com.groid.cinematics.added.soulslike.melkor.attack.MelkorMotion;
import com.groid.cinematics.added.soulslike.melkor.attack.SoundCue;
import com.groid.cinematics.added.soulslike.melkor.attack.TimedAction;
import com.groid.cinematics.added.soulslike.melkor.config.MelkorConfig;
import com.groid.cinematics.added.soulslike.melkor.entity.MelkorEntity;
import com.groid.cinematics.added.soulslike.nightlord.sound.ModSounds;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class MelkorAttackGoal
extends Goal {
    private final MelkorEntity boss;
    @Nullable
    private MelkorAttack current;
    private int elapsed;
    private final Set<Integer> firedSounds = new HashSet<Integer>();
    private final Set<Integer> firedActions = new HashSet<Integer>();
    private boolean followUpTaken;
    private final Set<MelkorAttack.FollowUp> firedFollowUps = new HashSet<MelkorAttack.FollowUp>();
    private final Set<Integer> hitThisWindow = new HashSet<Integer>();
    private int activeWindowIndex = -1;
    private int motionEndTick = -1;
    @Nullable
    private LivingEntity heldTarget;
    private boolean approaching;
    private double approachSeconds;
    private double approachUntil = 2.5;
    private static final double RUN_SPEED = 0.651;
    private static final double MAX_APPROACH_SECONDS = 4.0;
    private static final double TARGET_WEIGHT = 5.0;
    private static final double FACING_LEAD = 5.0;
    private static final int RECOVERY_BLEND_TICKS = 0;
    private static final int RECOVERY_CLIP_TICKS = 20;
    private static final int RECOVERY_TRANSITION_TICKS = 5;
    private static final int BACKWARDS_LOOP_TICKS = 36;
    private static final double BACKWARDS_SPEED = 0.13;
    private static final int STAGE_NONE = 0;
    private static final int STAGE_CLIP = 1;
    private static final int STAGE_TRANSITION = 2;
    private static final int STAGE_BACKWARDS = 3;
    private static final int STAGE_PHASE_CHANGE = 4;
    private static final int STAGE_HOLD = 5;
    private int recoveryHoldTicks;
    @Nullable
    private MelkorAttack recoveryPending;
    private static final int PHASE_CHANGE_TICKS = 120;
    private static final int PHASE_CHANGE_PILLAR_TICK = 55;
    private static final int PHASE_CHANGE_MUSIC_TICK = 80;
    private static final int PHASE_CHANGE_SKIP_TICK = 81;
    private int recoveryStage = 0;
    private int recoveryTicks;
    private int recoveryMeter;
    private float recoveryHealth;
    private static final double STRAFE_SIDEWAYS = 0.7;
    private static final double STRAFE_FORWARD = 0.5;
    private static final double STRAFE_PROBE_HEIGHT = 3.0;
    private static final float MAX_TURN_PER_TICK = 12.0f;
    private static final double WHEEL_LEAD = 15.0;
    private static final float WHEEL_DEGREES_PER_TICK = 2.0f;
    private static final double PROBE_HEIGHT = 1.0;

    public MelkorAttackGoal(MelkorEntity boss) {
        this.boss = boss;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    public boolean requiresUpdateEveryTick() {
        return true;
    }

    public boolean canUse() {
        if (this.boss.isPhaseChanging() || this.boss.isIntroPlaying()) {
            return false;
        }
        LivingEntity target = this.boss.getTarget();
        if (target == null && this.current != null) {
            target = this.heldTarget;
        }
        return target != null && target.isAlive() && (double)this.boss.distanceTo((Entity)target) <= 60.0;
    }

    public boolean canContinueToUse() {
        if (this.boss.isPhaseChanging() && this.recoveryStage != 4) {
            return false;
        }
        if (this.boss.isIntroPlaying()) {
            return false;
        }
        return this.current != null || this.recoveryStage != 0 || this.canUse();
    }

    public void start() {
        this.boss.getEvaluator().resetCombo();
        this.heldTarget = this.boss.getTarget();
        this.beginAttack(this.boss.getEvaluator().pick(this.boss.getRandom(), this.heldTarget));
    }

    public void stop() {
        this.current = null;
        this.recoveryStage = 0;
        this.approaching = false;
        this.heldTarget = null;
        this.motionEndTick = -1;
        this.boss.setAnimationState(null);
        this.boss.setSpinningVisible(false);
        this.boss.cancelScriptedLeap();
        this.boss.releaseAllGravityHolds();
        this.boss.getNavigation().stop();
        this.boss.setRotationMode(0);
        this.boss.setStrafing(false);
    }

    public void tick() {
        LivingEntity target = this.boss.getTarget();
        if (target == null) {
            target = this.heldTarget;
        }
        if (target == null) {
            if (this.current != null) {
                this.tickRunningAttack(null);
            } else if (this.recoveryStage != 0) {
                this.tickRecovery(null);
            }
            return;
        }
        this.applyRotation(target);
        if (this.recoveryStage != 0) {
            this.tickRecovery(target);
            return;
        }
        if (this.approaching) {
            this.tickApproach(target);
            return;
        }
        if (this.current == null) {
            if (this.boss.getEvaluator().isTimeSkipDue()) {
                this.beginAttack(this.boss.getEvaluator().takeTimeSkip(this.boss.getRandom(), target));
                return;
            }
            if (this.maybeBeginApproach(target)) {
                return;
            }
            this.beginAttack(this.boss.getEvaluator().pick(this.boss.getRandom(), target));
            return;
        }
        this.tickRunningAttack(target);
    }

    private void tickRunningAttack(@Nullable LivingEntity target) {
        if (this.current == null) {
            return;
        }
        ++this.elapsed;
        double time = (double)(this.elapsed - MelkorAttackGoal.blendOf(this.current)) / 20.0;
        if (time < 0.0) {
            return;
        }
        this.applyRootMotion(time);
        this.chaseTarget(time, target);
        this.runSoundCues(time);
        this.runTimedActions(time, target);
        if (this.boss.isStrafing()) {
            this.applyStrafe();
        }
        this.applyDamage(time);
        if (this.takeFollowUp(time, target)) {
            return;
        }
        double endAt = Math.max(this.current.lengthSeconds() - (double)MelkorAttackGoal.blendOf(this.current) / 20.0, MelkorAttackGoal.lastEventTime(this.current));
        if (time >= endAt) {
            this.finishAttack(target);
        }
    }

    @Nullable
    private MelkorAttack resolveImmediateBranch(MelkorAttack attack) {
        for (MelkorAttack.FollowUp followUp : attack.followUps()) {
            MelkorAttack next;
            if (followUp.atSeconds() > 0.0) continue;
            this.firedFollowUps.add(followUp);
            if (followUp.chance() < 1.0 && this.boss.getRandom().nextDouble() >= followUp.chance() || (next = MelkorAttacks.byId(followUp.nextId())) == null || next == attack) continue;
            return next;
        }
        return null;
    }

    private static int blendOf(MelkorAttack attack) {
        return attack.blendTicks() >= 0 ? attack.blendTicks() : 8;
    }

    private void beginAttack(@Nullable MelkorAttack attack) {
        this.beginAttack(attack, Integer.MIN_VALUE);
    }

    private void beginAttack(@Nullable MelkorAttack attack, int blendOverride) {
        this.boss.cancelScriptedLeap();
        this.boss.setDeltaMovement(0.0, this.boss.getDeltaMovement().y, 0.0);
        this.boss.getNavigation().stop();
        this.current = attack;
        this.elapsed = 0;
        this.firedSounds.clear();
        this.firedActions.clear();
        this.hitThisWindow.clear();
        this.activeWindowIndex = -1;
        this.followUpTaken = false;
        this.firedFollowUps.clear();
        this.boss.setRotationMode(0);
        this.boss.setStrafing(false);
        if (attack == null) {
            this.motionEndTick = -1;
            this.boss.releaseGravity(MelkorEntity.GravityHold.ROOT_MOTION);
            this.boss.setAnimationState(null);
            this.boss.setSpinningVisible(false);
            return;
        }
        if (this.boss.getTarget() != null) {
            this.heldTarget = this.boss.getTarget();
        }
        this.motionEndTick = MelkorMotion.lastMotionTick(attack.clip());
        if (this.motionEndTick >= 0 && MelkorMotion.hasVerticalMotion(attack.clip())) {
            this.boss.holdGravity(MelkorEntity.GravityHold.ROOT_MOTION);
        } else {
            this.boss.releaseGravity(MelkorEntity.GravityHold.ROOT_MOTION);
        }
        MelkorAttack immediate = this.resolveImmediateBranch(attack);
        if (immediate != null) {
            this.beginAttack(immediate, MelkorAttackGoal.blendOf(attack));
            return;
        }
        this.boss.getEvaluator().markUsed(attack);
        this.boss.setSpinningVisible(attack.spinningTexture());
        this.boss.setAnimationState(attack.clip(), blendOverride == Integer.MIN_VALUE ? MelkorAttackGoal.blendOf(attack) : blendOverride);
        this.playSound(attack.triggerSound());
    }

    private void finishAttack(@Nullable LivingEntity target) {
        MelkorAttack finished = this.current;
        this.current = null;
        this.motionEndTick = -1;
        this.boss.setSpinningVisible(false);
        this.boss.setRotationMode(0);
        this.boss.setStrafing(false);
        this.boss.releaseGravity(MelkorEntity.GravityHold.ROOT_MOTION);
        this.boss.releaseGravity(MelkorEntity.GravityHold.SCRIPTED);
        if (finished != null && "jump_back".equals(finished.id())) {
            this.beginAttack(this.boss.getEvaluator().pickAfterJumpBack(this.boss.getRandom()));
            return;
        }
        if (finished != null && finished.alwaysRecovers()) {
            this.startRecovery(finished);
            return;
        }
        if (this.boss.getEvaluator().continueCombo(this.boss.getRandom())) {
            if (this.maybeBeginApproach(target)) {
                return;
            }
            MelkorAttack next = this.boss.getEvaluator().pick(this.boss.getRandom(), target);
            if (next == null) {
                this.startRecovery(finished);
                return;
            }
            this.beginAttack(next);
        } else {
            this.startRecovery(finished);
        }
    }

    private boolean takeFollowUp(double time, @Nullable LivingEntity target) {
        if (this.current == null || this.followUpTaken) {
            return false;
        }
        for (MelkorAttack.FollowUp followUp : this.current.followUps()) {
            MelkorAttack next;
            if (time < followUp.atSeconds() || !this.firedFollowUps.add(followUp)) continue;
            double d = target == null ? Double.MAX_VALUE : (double)this.boss.distanceTo((Entity)target);
            double distance = d;
            if (!followUp.distanceMatches(distance) || followUp.chance() < 1.0 && this.boss.getRandom().nextDouble() >= followUp.chance() || (next = MelkorAttacks.byId(followUp.nextId())) == null) continue;
            this.followUpTaken = true;
            this.beginAttack(next);
            return true;
        }
        return false;
    }

    private void applyStrafe() {
        Vec3 left = this.leftward();
        if (this.probeClear(left, 2.5) && this.probeClear(left, 1.0)) {
            this.boss.move(MoverType.SELF, left.scale(0.7));
            return;
        }
        if (!this.probeClear(left, 3.5) && !this.probeClear(left, 2.0)) {
            this.boss.move(MoverType.SELF, this.forward().scale(0.5));
        }
    }

    private boolean probeClear(Vec3 direction, double distance) {
        Vec3 at = this.boss.position().add(direction.scale(distance)).add(0.0, 3.0, 0.0);
        return this.boss.level().getBlockState(BlockPos.containing((Position)at)).isAir();
    }

    private Vec3 leftward() {
        double yaw = Math.toRadians(this.boss.getYRot());
        return new Vec3(Math.cos(yaw), 0.0, Math.sin(yaw));
    }

    private void applyRootMotion(double time) {
        if (this.current == null || this.motionEndTick < 0) {
            return;
        }
        int tick = (int)Math.round(time / 0.05);
        if (tick > this.motionEndTick) {
            this.boss.releaseGravity(MelkorEntity.GravityHold.ROOT_MOTION);
            return;
        }
        double[] step = MelkorMotion.step(this.current.clip(), tick);
        if (step == null) {
            return;
        }
        float yaw = this.boss.getYRot() * ((float)Math.PI / 180);
        double sin = Mth.sin((float)yaw);
        double cos = Mth.cos((float)yaw);
        double left = step[0];
        double forward = step[2];
        Vec3 delta = new Vec3(-sin * forward + cos * left, step[1], cos * forward + sin * left);
        this.boss.setDeltaMovement(Vec3.ZERO);
        this.boss.move(MoverType.SELF, delta);
        this.boss.hasImpulse = true;
    }

    private void chaseTarget(double time, @Nullable LivingEntity target) {
        if (this.current == null || target == null || time >= this.current.chaseUntilSeconds()) {
            return;
        }
        Vec3 to = target.position().subtract(this.boss.position());
        double flat = Math.sqrt(to.x * to.x + to.z * to.z);
        if (flat <= 1.5) {
            return;
        }
        double step = this.current.chaseSpeed();
        this.boss.move(MoverType.SELF, new Vec3(to.x / flat * step, 0.0, to.z / flat * step));
    }

    private void steerAndAdvance(LivingEntity target) {
        this.boss.getNavigation().stop();
        this.faceTarget(target, 5.0);
        float yaw = this.boss.getYRot() * ((float)Math.PI / 180);
        Vec3 forward = new Vec3((double)(-Mth.sin((float)yaw)) * 0.651, 0.0, (double)Mth.cos((float)yaw) * 0.651);
        this.boss.setDeltaMovement(0.0, this.boss.getDeltaMovement().y, 0.0);
        this.boss.move(MoverType.SELF, forward);
        this.boss.hasImpulse = true;
    }

    private void startLocomotionClip() {
        if (!"running".equals(this.boss.currentAnimationName())) {
            this.boss.setAnimationState("running");
        }
    }

    private boolean maybeBeginApproach(@Nullable LivingEntity target) {
        if (target == null) {
            return false;
        }
        if ((double)this.boss.distanceTo((Entity)target) <= 15.0) {
            return false;
        }
        this.approaching = true;
        this.approachSeconds = 0.0;
        this.approachUntil = 2.5;
        return true;
    }

    private void tickApproach(LivingEntity target) {
        this.approachSeconds += 0.05;
        if ((double)this.boss.distanceTo((Entity)target) <= this.approachUntil || this.approachSeconds >= 4.0) {
            this.approaching = false;
            this.boss.getNavigation().stop();
            this.boss.setAnimationState(null);
            this.beginAttack(this.boss.getEvaluator().pick(this.boss.getRandom(), target));
            return;
        }
        this.startLocomotionClip();
        this.steerAndAdvance(target);
    }

    private void applyRotation(LivingEntity target) {
        double[] window;
        if (this.approaching) {
            return;
        }
        if (this.current == null) {
            this.faceTarget(target, 5.0);
            return;
        }
        int mode = this.boss.getRotationMode();
        if (mode == 11) {
            this.faceAwayFromTarget(target, 5.0);
            return;
        }
        if (mode == 12) {
            if (!this.boss.consumeSpinningPin()) {
                this.faceAwayFromTarget(target, 15.0);
            }
            float spun = this.boss.getYRot() - 2.0f;
            this.boss.setYRot(spun);
            this.boss.yBodyRot = spun;
            this.boss.yHeadRot = spun;
            this.boss.setXRot(0.0f);
            return;
        }
        double time = (double)(this.elapsed - MelkorAttackGoal.blendOf(this.current)) / 20.0;
        if (time >= (window = this.current.rotationWindow())[0] && time < window[1]) {
            this.faceTarget(target, 5.0);
        } else {
            this.holdFacing();
        }
    }

    private void faceTarget(LivingEntity target, double lead) {
        double dz;
        double dx = target.getX() - this.boss.getX();
        double flat = Math.sqrt(dx * dx + (dz = target.getZ() - this.boss.getZ()) * dz);
        if (flat < 1.0E-4) {
            return;
        }
        float now = this.boss.getYRot() * ((float)Math.PI / 180);
        double fx = -Mth.sin((float)now);
        double fz = Mth.cos((float)now);
        double bx = 5.0 * (dx / flat) + lead * fx;
        double bz = 5.0 * (dz / flat) + lead * fz;
        float turned = (float)(Mth.atan2((double)bz, (double)bx) * 57.2957763671875) - 90.0f;
        this.applyTurn(turned);
    }

    private void applyTurn(float wanted) {
        float now = this.boss.getYRot();
        float delta = Mth.wrapDegrees((float)(wanted - now));
        float capped = now + Mth.clamp((float)delta, (float)-12.0f, (float)12.0f);
        this.boss.setYRot(capped);
        this.boss.yBodyRot = capped;
        this.boss.yHeadRot = capped;
        this.boss.setXRot(0.0f);
    }

    private void faceAwayFromTarget(LivingEntity target, double lead) {
        double dz;
        double dx = this.boss.getX() - target.getX();
        double flat = Math.sqrt(dx * dx + (dz = this.boss.getZ() - target.getZ()) * dz);
        if (flat < 1.0E-4) {
            return;
        }
        float now = this.boss.getYRot() * ((float)Math.PI / 180);
        double fx = -Mth.sin((float)now);
        double fz = Mth.cos((float)now);
        double bx = 5.0 * (dx / flat) + lead * fx;
        double bz = 5.0 * (dz / flat) + lead * fz;
        float turned = (float)(Mth.atan2((double)bz, (double)bx) * 57.2957763671875) - 90.0f;
        this.applyTurn(turned);
    }

    private void holdFacing() {
        float held;
        this.boss.yBodyRot = held = this.boss.getYRot();
        this.boss.yHeadRot = held;
        this.boss.setYHeadRot(held);
    }

    private void startRecovery(@Nullable MelkorAttack finished) {
        double hold;
        this.boss.getEvaluator().resetCombo();
        double d = hold = finished == null ? 0.0 : finished.recoveryHoldSeconds();
        if (hold > 0.0) {
            this.recoveryStage = 5;
            this.recoveryTicks = 0;
            this.recoveryHoldTicks = (int)Math.round(hold * 20.0);
            this.recoveryPending = finished;
            this.recoveryMeter = this.boss.getRandom().nextInt(3) - 1;
            this.recoveryHealth = this.boss.getHealth();
            return;
        }
        this.recoveryStage = 1;
        this.recoveryTicks = 0;
        this.recoveryMeter = this.boss.getRandom().nextInt(3) - 1;
        this.recoveryHealth = this.boss.getHealth();
        String clip = finished == null ? null : finished.recoveryClip();
        int blend = finished == null || finished.recoveryBlendTicks() < 0 ? 0 : finished.recoveryBlendTicks();
        this.boss.setAnimationState(clip == null ? "backwards_to_idle" : clip, blend);
        this.boss.rerollTarget();
        this.heldTarget = this.boss.getTarget();
        this.playSound("slb.soc.armor");
        this.playSound("slb.soc.breathing");
    }

    private void tickRecovery(@Nullable LivingEntity target) {
        ++this.recoveryTicks;
        switch (this.recoveryStage) {
            case 1: {
                this.boss.setDeltaMovement(0.0, this.boss.getDeltaMovement().y, 0.0);
                if (this.recoveryTicks < 20) break;
                if (this.boss.shouldChangePhase()) {
                    this.startPhaseChange();
                    return;
                }
                this.recoveryStage = 2;
                this.recoveryTicks = 0;
                this.boss.setAnimationState("recovery_to_backwards", 0);
                break;
            }
            case 2: {
                if (this.recoveryTicks < 5) break;
                this.recoveryStage = 3;
                this.recoveryTicks = 0;
                this.boss.setAnimationState("backwards", 0);
                break;
            }
            case 3: {
                MelkorAttack cracks;
                if (target != null && (double)this.boss.distanceTo((Entity)target) > 15.0) {
                    this.recoveryStage = 0;
                    this.boss.setAnimationState(null);
                    if (!this.maybeBeginApproach(target)) {
                        this.beginAttack(this.boss.getEvaluator().pick(this.boss.getRandom(), target));
                    }
                    return;
                }
                this.stepBackwards(target);
                if (this.recoveryTicks == 35 && (cracks = this.boss.getEvaluator().rollFireCracks(this.boss.getRandom(), target)) != null) {
                    this.recoveryStage = 0;
                    this.beginAttack(cracks);
                    return;
                }
                if (this.recoveryTicks < 36) break;
                this.recoveryTicks = 0;
                ++this.recoveryMeter;
                if (this.boss.getHealth() < this.recoveryHealth) {
                    this.recoveryMeter = 3;
                }
                if (this.recoveryMeter < 2) break;
                this.recoveryStage = 0;
                this.boss.setAnimationState(null);
                if (this.maybeBeginApproach(target)) break;
                this.beginAttack(this.boss.getEvaluator().pick(this.boss.getRandom(), target));
                break;
            }
            case 5: {
                this.boss.setDeltaMovement(0.0, this.boss.getDeltaMovement().y, 0.0);
                if (this.recoveryTicks < this.recoveryHoldTicks) break;
                MelkorAttack pending = this.recoveryPending;
                this.recoveryPending = null;
                this.recoveryHoldTicks = 0;
                this.recoveryStage = 1;
                this.recoveryTicks = 0;
                String clip = pending == null ? null : pending.recoveryClip();
                int blend = pending == null || pending.recoveryBlendTicks() < 0 ? 0 : pending.recoveryBlendTicks();
                this.boss.setAnimationState(clip == null ? "backwards_to_idle" : clip, blend);
                this.playSound("slb.soc.armor");
                this.playSound("slb.soc.breathing");
                break;
            }
            case 4: {
                this.tickPhaseChange();
                break;
            }
            default: {
                this.recoveryStage = 0;
            }
        }
    }

    private void stepBackwards(@Nullable LivingEntity target) {
        if (target == null) {
            return;
        }
        this.faceTarget(target, 5.0);
        float yaw = this.boss.getYRot() * ((float)Math.PI / 180);
        this.boss.setDeltaMovement(0.0, this.boss.getDeltaMovement().y, 0.0);
        this.boss.move(MoverType.SELF, new Vec3((double)Mth.sin((float)yaw) * 0.13, 0.0, (double)(-Mth.cos((float)yaw)) * 0.13));
    }

    private void startPhaseChange() {
        this.recoveryStage = 4;
        this.recoveryTicks = 0;
        this.boss.setPhaseChanging(true);
        this.boss.cancelScriptedLeap();
        this.boss.getNavigation().stop();
        this.boss.setAnimationState("gigant_lightning_bolt");
    }

    private void tickPhaseChange() {
        this.boss.setDeltaMovement(0.0, this.boss.getDeltaMovement().y, 0.0);
        switch (this.recoveryTicks) {
            case 55: {
                this.boss.setPhase(2);
                MelkorAttackEffects.spawnFirePillar(this.boss, 1, 0.0);
                break;
            }
            case 80: {
                this.boss.setInvisible(true);
                this.boss.switchMusicTrack("slb.te.music.3");
                break;
            }
            case 81: {
                MelkorAttackEffects.beginTimeSkip(this.boss, null);
                this.boss.setClockMode(3);
                break;
            }
        }
        if (this.recoveryTicks >= 120) {
            this.recoveryStage = 0;
            this.boss.setPhaseChanging(false);
            this.boss.setInvisible(false);
            this.boss.setClockMode(1);
            this.boss.setClockVisual(0);
            this.beginAttack(this.boss.getEvaluator().takeTimeSkip(this.boss.getRandom(), this.heldTarget));
        }
    }

    private static double lastEventTime(MelkorAttack attack) {
        double last = 0.0;
        for (DamageWindow window : attack.damageWindows()) {
            last = Math.max(last, window.endSeconds());
        }
        for (SoundCue cue : attack.soundCues()) {
            last = Math.max(last, cue.atSeconds());
        }
        for (TimedAction action : attack.timedActions()) {
            last = Math.max(last, action.atSeconds());
        }
        for (MelkorAttack.FollowUp followUp : attack.followUps()) {
            last = Math.max(last, followUp.atSeconds());
        }
        return last;
    }

    private void runSoundCues(double time) {
        if (this.current == null) {
            return;
        }
        for (int i = 0; i < this.current.soundCues().size(); ++i) {
            SoundCue cue = this.current.soundCues().get(i);
            if (!(time >= cue.atSeconds()) || !this.firedSounds.add(i)) continue;
            this.playSound(cue.soundId());
        }
    }

    private void runTimedActions(double time, @Nullable LivingEntity target) {
        if (this.current == null) {
            return;
        }
        for (int i = 0; i < this.current.timedActions().size(); ++i) {
            TimedAction action = this.current.timedActions().get(i);
            if (!(time >= action.atSeconds()) || !this.firedActions.add(i)) continue;
            action.run(this.boss, target);
        }
    }

    private void applyDamage(double time) {
        if (this.current == null) {
            return;
        }
        int phase = this.boss.getPhase();
        for (int i = 0; i < this.current.damageWindows().size(); ++i) {
            DamageWindow window = this.current.damageWindows().get(i);
            if (!window.isActive(time, phase)) continue;
            if (this.activeWindowIndex != i) {
                this.activeWindowIndex = i;
                this.hitThisWindow.clear();
            }
            this.hit(window);
            return;
        }
        this.activeWindowIndex = -1;
    }

    private void hit(DamageWindow window) {
        double damage = window.damage() * (Double)MelkorConfig.DAMAGE_MULTIPLIER.get();
        AABB box = this.boss.getBoundingBox().inflate(window.reach() + 2.0);
        for (LivingEntity victim : MelkorAttackEffects.victims(this.boss, box)) {
            if (!window.repeating() && !this.hitThisWindow.add(victim.getId())) continue;
            if (!this.inShape(window, victim)) {
                this.hitThisWindow.remove(victim.getId());
                continue;
            }
            MelkorAttackEffects.hurtVictim(victim, this.boss.damageSources().mobAttack((LivingEntity)this.boss), damage);
            if (!window.repeating() || !((double)victim.distanceTo((Entity)this.boss) <= 3.0)) continue;
            this.boss.pinSpinning();
        }
    }

    private boolean inShape(DamageWindow window, LivingEntity victim) {
        Vec3 bossPos = this.boss.position();
        double distance = victim.distanceTo((Entity)this.boss);
        return switch (window.shape()) {
            case RADIAL -> {
                if (distance <= window.reach()) {
                    yield true;
                }
                yield false;
            }
            case FRONT_SPHERE -> {
                if (distance > window.reach()) {
                    yield false;
                }
                Vec3 behind = bossPos.add(this.forward().scale(-2.5));
                if (victim.position().distanceTo(behind) > 2.5) {
                    yield true;
                }
                yield false;
            }
            case CORRIDOR -> {
                Vec3 dir = this.forward();
                AABB box = victim.getBoundingBox().inflate(1.5);
                for (double step = 1.0; step <= window.reach(); step += 1.0) {
                    if (!box.contains(bossPos.add(dir.scale(step)).add(0.0, 1.0, 0.0))) continue;
                    yield true;
                }
                yield false;
            }
        };
    }

    private Vec3 forward() {
        double yaw = Math.toRadians(this.boss.getYRot());
        return new Vec3(-Math.sin(yaw), 0.0, Math.cos(yaw));
    }

    private void playSound(@Nullable String soundId) {
        if (soundId == null) {
            return;
        }
        SoundEvent event = ModSounds.get(soundId);
        if (event == null) {
            return;
        }
        this.boss.level().playSound(null, this.boss.getX(), this.boss.getY(), this.boss.getZ(), event, SoundSource.HOSTILE, 3.0f, 0.9f);
    }
}

