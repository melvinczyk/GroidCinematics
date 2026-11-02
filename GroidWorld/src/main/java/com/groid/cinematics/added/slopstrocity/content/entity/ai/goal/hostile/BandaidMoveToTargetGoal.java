package com.groid.cinematics.added.slopstrocity.content.entity.ai.goal.hostile;

import com.groid.cinematics.added.slopstrocity.content.entity.base.AnimatableMonster;
import com.groid.cinematics.added.slopstrocity.util.EntityUtil;
import java.util.EnumSet;
import java.util.function.BiConsumer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

public class BandaidMoveToTargetGoal
extends Goal {
    protected final Mob owner;
    protected final double speedMultiplier;
    protected final int checkRate;
    protected int pathCheckRate;
    protected int failedIterations = 0;
    protected int maxFailedIterations = 20;
    protected double satisDist = 0.0;
    @Nullable
    protected BiConsumer<Mob, LivingEntity> onFail;

    public BandaidMoveToTargetGoal(Mob owner, double speedMultiplier, int checkRate) {
        this.owner = owner;
        this.speedMultiplier = speedMultiplier;
        this.checkRate = checkRate;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
    }

    public BandaidMoveToTargetGoal(Mob owner, double speedMultiplier) {
        this(owner, speedMultiplier, 3);
    }

    public BandaidMoveToTargetGoal(Mob owner) {
        this(owner, 1.2);
    }

    public BandaidMoveToTargetGoal satisfactoryDist(double dist) {
        this.satisDist = dist;
        return this;
    }

    public BandaidMoveToTargetGoal maxFailedIterations(int iterations) {
        this.maxFailedIterations = iterations;
        return this;
    }

    public BandaidMoveToTargetGoal onFail(BiConsumer<Mob, LivingEntity> onFail) {
        this.onFail = onFail;
        return this;
    }

    public boolean canUse() {
        return this.isExecutable(this.owner.getTarget());
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    public boolean canContinueToUse() {
        if (!this.isExecutable(this.owner.getTarget())) return false;
        if (!this.owner.isWithinRestriction(this.owner.getTarget().blockPosition())) return false;
        if (this.failedIterations >= this.maxFailedIterations) return false;
        double d = this.owner.distanceToSqr((Entity)this.owner.getTarget());
        double d2 = this.satisDist != 0.0 ? this.satisDist * this.satisDist : EntityUtil.getMeleeAttackReachSqr(this.owner, (Entity)this.owner.getTarget());
        if (!(d > d2)) return false;
        return true;
    }

    public void start() {
        this.pathCheckRate = this.checkRate;
        this.failedIterations = 0;
        if (this.owner.getTarget() != null) {
            this.owner.getNavigation().moveTo((Entity)this.owner.getTarget(), this.speedMultiplier);
        }
    }

    public void stop() {
        this.pathCheckRate = 1;
        LivingEntity target = this.owner.getTarget();
        if (!EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(target)) {
            this.owner.setTarget(null);
        }
        if (this.onFail != null && this.failedIterations >= this.maxFailedIterations) {
            this.onFail.accept(this.owner, target);
        }
        this.owner.getNavigation().stop();
    }

    public void tick() {
        LivingEntity target = this.owner.getTarget();
        if (target == null || !EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(target) || !target.isAlive()) {
            return;
        }
        if (this.owner.level().getGameTime() < 1L || this.owner.tickCount < 1) {
            return;
        }
        if (this.pathCheckRate > 0) {
            --this.pathCheckRate;
        }
        this.owner.getLookControl().setLookAt((Entity)target, 30.0f, 30.0f);
        if ((this.pathCheckRate <= 0 || this.owner.getNavigation().isDone() || this.owner.getNavigation().isStuck()) && this.owner.getSensing().hasLineOfSight((Entity)target)) {
            double d = this.owner.distanceToSqr((Entity)target);
            double d2 = this.satisDist != 0.0 ? this.satisDist * this.satisDist : EntityUtil.getMeleeAttackReachSqr(this.owner, (Entity)this.owner.getTarget());
            if (d > d2) {
                this.pathCheckRate = Mth.nextInt((RandomSource)this.owner.getRandom(), (int)4, (int)11);
                if (!this.owner.getNavigation().moveTo((Entity)this.owner.getTarget(), this.speedMultiplier)) {
                    this.pathCheckRate += 15;
                }
            }
        }
    }

    /*
     * Enabled force condition propagation
     * Lifted jumps to return sites
     */
    protected boolean isExecutable(LivingEntity target) {
        Player playerTarget;
        if (target == null) {
            return false;
        }
        if (!target.isAlive()) return false;
        if (target.isSpectator()) return false;
        if (target instanceof Player && (playerTarget = (Player)target).isCreative()) {
            return false;
        }
        Mob mob = this.owner;
        if (!(mob instanceof AnimatableMonster)) return this.owner.getSensing().hasLineOfSight((Entity)target);
        AnimatableMonster emOwner = (AnimatableMonster)mob;
        if (!emOwner.getSensing().hasLineOfSight((Entity)target)) return false;
        double d = emOwner.distanceToSqr((Entity)target);
        double d2 = this.satisDist != 0.0 ? this.satisDist * this.satisDist : EntityUtil.getMeleeAttackReachSqr((Mob)emOwner, (Entity)target);
        if (!(d > d2)) return false;
        if (emOwner.isAttackingStatically()) return false;
        return true;
    }
}

