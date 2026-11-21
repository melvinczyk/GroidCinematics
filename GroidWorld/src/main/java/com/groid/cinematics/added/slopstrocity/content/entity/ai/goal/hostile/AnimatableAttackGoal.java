package com.groid.cinematics.added.slopstrocity.content.entity.ai.goal.hostile;

import com.groid.cinematics.added.slopstrocity.api.misc.QuadConsumer;
import com.groid.cinematics.added.slopstrocity.content.entity.base.WrappedAnimatable;
import com.groid.cinematics.added.slopstrocity.content.entity.base.WrappedMonster;
import com.groid.cinematics.added.slopstrocity.util.EntityUtil;
import com.groid.cinematics.added.slopstrocity.util.MathUtil;
import it.unimi.dsi.fastutil.doubles.Double2DoubleFunction;
import it.unimi.dsi.fastutil.doubles.DoubleDoubleMutablePair;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import org.jetbrains.annotations.Nullable;

public class AnimatableAttackGoal<AO extends Mob>
extends Goal {
    protected final AO animatableOwner;
    protected final ObjectArrayList<String> attackAnimations;
    protected final double attackTickDuration;
    protected final boolean staticAttack;
    protected final byte attackId;
    protected final DoubleDoubleMutablePair attackFrame = DoubleDoubleMutablePair.of((double)2.0, (double)4.0);
    @Nullable
    protected QuadConsumer<AO, LivingEntity, List<LivingEntity>, Double> actionOnStart;
    @Nullable
    protected QuadConsumer<AO, LivingEntity, List<LivingEntity>, Double> actionOnEnd;
    @Nullable
    protected QuadConsumer<AO, LivingEntity, List<LivingEntity>, Double> actionOnAttack;
    @Nullable
    protected QuadConsumer<AO, LivingEntity, List<LivingEntity>, Double> actionOnTick;
    @Nullable
    protected AnimationState selectedAttackAnimation;
    protected String selectedAttackAnimationName = "";
    protected double potentialTargetRadius = 3.0;
    protected boolean usePreciseTicking = true;
    protected double preciseAttackTick = 0.0;
    protected double attackArc = 100.0;
    protected double initiationRange = Double.MAX_VALUE;
    protected double attackTickCooldown = 20.0;
    protected double attackCooldownTimer = 0.0;
    protected boolean performDefaultAttack = true;
    @Nullable
    protected Predicate<AO> additionalStartConditions;
    @Nullable
    protected Double2DoubleFunction attackTickDurationFunction;
    protected double chosenTickDuration;

    public AnimatableAttackGoal(AO animatableOwner, ObjectArrayList<String> attackAnimations, double attackTickDuration, boolean staticAttack, byte attackId) {
        this.animatableOwner = animatableOwner;
        this.attackAnimations = attackAnimations;
        this.attackTickDuration = attackTickDuration;
        this.staticAttack = staticAttack;
        this.attackId = attackId;
    }

    public AnimatableAttackGoal<AO> actionOnStart(QuadConsumer<AO, LivingEntity, List<LivingEntity>, Double> actionOnStart) {
        this.actionOnStart = actionOnStart;
        return this;
    }

    public AnimatableAttackGoal<AO> actionOnEnd(QuadConsumer<AO, LivingEntity, List<LivingEntity>, Double> actionOnEnd) {
        this.actionOnEnd = actionOnEnd;
        return this;
    }

    public AnimatableAttackGoal<AO> actionOnAttack(QuadConsumer<AO, LivingEntity, List<LivingEntity>, Double> actionOnAttack) {
        this.actionOnAttack = actionOnAttack;
        return this;
    }

    public AnimatableAttackGoal<AO> attackFrame(double start, double end) {
        this.attackFrame.left(start);
        this.attackFrame.right(end);
        return this;
    }

    public AnimatableAttackGoal<AO> potentialTargetRadius(double potentialTargetRadius) {
        this.potentialTargetRadius = potentialTargetRadius;
        return this;
    }

    public AnimatableAttackGoal<AO> usePreciseTicking(boolean usePreciseTicking) {
        this.usePreciseTicking = usePreciseTicking;
        return this;
    }

    public AnimatableAttackGoal<AO> attackArc(double attackArc) {
        this.attackArc = attackArc;
        return this;
    }

    public AnimatableAttackGoal<AO> initiationRange(double initiationRange) {
        this.initiationRange = initiationRange;
        return this;
    }

    public AnimatableAttackGoal<AO> attackTickCooldown(double attackTickCooldown) {
        this.attackTickCooldown = attackTickCooldown;
        return this;
    }

    public AnimatableAttackGoal<AO> actionOnTick(QuadConsumer<AO, LivingEntity, List<LivingEntity>, Double> actionOnTick) {
        this.actionOnTick = actionOnTick;
        return this;
    }

    public AnimatableAttackGoal<AO> performDefaultAttack(boolean performDefaultAttack) {
        this.performDefaultAttack = performDefaultAttack;
        return this;
    }

    public AnimatableAttackGoal<AO> additionalStartConditions(Predicate<AO> additionalStartConditions) {
        this.additionalStartConditions = additionalStartConditions;
        return this;
    }

    public AnimatableAttackGoal<AO> applyToPreciseDuration(Double2DoubleFunction attackTickDurationFunction) {
        this.attackTickDurationFunction = attackTickDurationFunction;
        return this;
    }

    public boolean canUse() {
        WrappedMonster monsterOwner;
        AO AO;
        LivingEntity target = this.animatableOwner.getTarget();
        double validRange = this.initiationRange != Double.MAX_VALUE ? this.initiationRange * this.initiationRange : (target == null ? (double)this.animatableOwner.getBbWidth() / 2.0 : EntityUtil.getMeleeAttackReachSqr(this.animatableOwner, (Entity)target));
        double d = this.attackCooldownTimer = Math.max(this.attackCooldownTimer - 1.0, 0.0);
        return d <= 0.0 && this.animatableOwner.isAlive() && (!((AO = this.animatableOwner) instanceof WrappedMonster) || !(monsterOwner = (WrappedMonster)AO).isAttacking()) && target != null && target.isAlive() && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(target) && !target.isInvulnerable() && this.animatableOwner.distanceToSqr((Entity)target) <= validRange && (this.additionalStartConditions == null || this.additionalStartConditions.test(this.animatableOwner));
    }

    public boolean canContinueToUse() {
        double currentAttackTick = this.usePreciseTicking ? this.preciseAttackTick : Math.floor((double)this.selectedAttackAnimation.getAccumulatedTime() / 1000.0 * 20.0);
        return this.animatableOwner.isAlive() && (this.attackAnimations.isEmpty() || this.selectedAttackAnimation != null) && currentAttackTick < this.chosenTickDuration;
    }

    public void start() {
        this.chosenTickDuration = this.attackTickDurationFunction != null ? this.attackTickDurationFunction.applyAsDouble(this.attackTickDuration) : this.attackTickDuration;
        LivingEntity target = this.animatableOwner.getTarget();
        String selectedAnimName = this.attackAnimations.isEmpty() ? "" : (String)this.attackAnimations.get(this.animatableOwner.getRandom().nextInt(this.attackAnimations.size()));
        this.selectedAttackAnimation = this.attackAnimations.isEmpty() ? null : (AnimationState)((WrappedAnimatable)this.animatableOwner).getCachedAnimationStates().get(selectedAnimName).right();
        this.selectedAttackAnimationName = selectedAnimName;
        this.preciseAttackTick = 0.0;
        AO AO = this.animatableOwner;
        if (AO instanceof WrappedMonster) {
            WrappedMonster monsterOwner = (WrappedMonster)AO;
            monsterOwner.setAttackId(this.attackId);
            monsterOwner.setAttackTick(0.0f);
        }
        if (this.selectedAttackAnimation != null) {
            ((WrappedAnimatable)this.animatableOwner).stopAnimation(this.selectedAttackAnimationName);
            ((WrappedAnimatable)this.animatableOwner).playAnimation(this.selectedAttackAnimation, false);
        }
        if (this.actionOnStart != null) {
            this.actionOnStart.accept(this.animatableOwner, target, EntityUtil.getAllEntitiesAround(this.animatableOwner, this.potentialTargetRadius, this.potentialTargetRadius, this.potentialTargetRadius, this.potentialTargetRadius).stream().filter(entity -> !this.animatableOwner.isAlliedTo((Entity)entity) && !entity.isAlliedTo(this.animatableOwner) && this.animatableOwner.getClass() != entity.getClass() && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(entity)).toList(), 0.0);
        }
        if (this.staticAttack) {
            this.animatableOwner.setYRot(((Mob)this.animatableOwner).yRotO);
            this.animatableOwner.getNavigation().stop();
            this.animatableOwner.setDeltaMovement(this.animatableOwner.getDeltaMovement().multiply(0.0, 1.0, 0.0));
        }
    }

    public void stop() {
        AO AO;
        if (this.actionOnEnd != null) {
            this.actionOnEnd.accept(this.animatableOwner, this.animatableOwner.getTarget(), EntityUtil.getAllEntitiesAround(this.animatableOwner, this.potentialTargetRadius, this.potentialTargetRadius, this.potentialTargetRadius, this.potentialTargetRadius).stream().filter(entity -> !this.animatableOwner.isAlliedTo((Entity)entity) && !entity.isAlliedTo(this.animatableOwner) && this.animatableOwner.getClass() != entity.getClass() && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(entity)).toList(), this.chosenTickDuration);
        }
        if (this.selectedAttackAnimation != null) {
            ((WrappedAnimatable)this.animatableOwner).stopAnimation(this.selectedAttackAnimationName);
        }
        if ((AO = this.animatableOwner) instanceof WrappedMonster) {
            WrappedMonster monsterOwner = (WrappedMonster)AO;
            monsterOwner.resetAttackId();
            monsterOwner.resetAttackTick();
        }
        this.preciseAttackTick = 0.0;
        this.selectedAttackAnimation = null;
        this.selectedAttackAnimationName = "";
        this.attackCooldownTimer = this.attackTickCooldown;
    }

    public boolean requiresUpdateEveryTick() {
        return true;
    }

    public boolean isInterruptable() {
        return this.animatableOwner.isDeadOrDying();
    }

    public void tick() {
        Object object;
        double currentAttackTick;
        LivingEntity target = this.animatableOwner.getTarget();
        if (this.staticAttack) {
            this.animatableOwner.setYRot(((Mob)this.animatableOwner).yRotO);
            this.animatableOwner.getNavigation().stop();
            this.animatableOwner.setDeltaMovement(this.animatableOwner.getDeltaMovement().multiply(0.0, 1.0, 0.0));
        }
        if (this.usePreciseTicking) {
            this.preciseAttackTick += 1.0;
        }
        double d = currentAttackTick = this.usePreciseTicking || this.selectedAttackAnimation == null ? this.preciseAttackTick : (double)this.selectedAttackAnimation.getAccumulatedTime() / 1000.0 * 20.0;
        if (!(target == null || this.staticAttack || (this.performDefaultAttack || this.actionOnAttack != null) && MathUtil.isBetween(currentAttackTick, this.attackFrame.leftDouble(), this.attackFrame.rightDouble()))) {
            this.animatableOwner.getLookControl().setLookAt((Entity)target, 30.0f, 30.0f);
        }
        if (this.actionOnTick != null) {
            this.actionOnTick.accept(this.animatableOwner, target, EntityUtil.getAllEntitiesAround(this.animatableOwner, this.potentialTargetRadius, this.potentialTargetRadius, this.potentialTargetRadius, this.potentialTargetRadius).stream().filter(entity -> !this.animatableOwner.isAlliedTo((Entity)entity) && !entity.isAlliedTo(this.animatableOwner) && this.animatableOwner.getClass() != entity.getClass() && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(entity)).toList(), currentAttackTick);
        }
        if (this.actionOnAttack != null && MathUtil.isBetween(currentAttackTick, this.attackFrame.leftDouble(), this.attackFrame.rightDouble())) {
            this.actionOnAttack.accept(this.animatableOwner, target, EntityUtil.getAllEntitiesAround(this.animatableOwner, this.potentialTargetRadius, this.potentialTargetRadius, this.potentialTargetRadius, this.potentialTargetRadius).stream().filter(entity -> !this.animatableOwner.isAlliedTo((Entity)entity) && !entity.isAlliedTo(this.animatableOwner) && this.animatableOwner.getClass() != entity.getClass() && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(entity)).toList(), currentAttackTick);
        }
        if (this.performDefaultAttack && target != null) {
            List<LivingEntity> potentialTargets = EntityUtil.getAllEntitiesAround(this.animatableOwner, this.potentialTargetRadius, this.potentialTargetRadius, this.potentialTargetRadius, this.potentialTargetRadius).stream().filter(entity -> !this.animatableOwner.isAlliedTo((Entity)entity) && !entity.isAlliedTo(this.animatableOwner) && this.animatableOwner.getClass() != entity.getClass() && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(entity)).toList();
            java.util.Iterator<LivingEntity> it = potentialTargets.iterator();
            while (it.hasNext()) {
                LivingEntity potentialTarget = it.next();
                if (this.animatableOwner.isAlliedTo((Entity)potentialTarget) || this.animatableOwner.getClass() == potentialTarget.getClass()) continue;
                double targetAngle = MathUtil.getRelativeAngleBetweenEntities(this.animatableOwner, (Entity)potentialTarget);
                double attackAngle = ((Mob)this.animatableOwner).yBodyRot % 360.0f;
                if (targetAngle < 0.0) {
                    targetAngle += 360.0;
                }
                if (attackAngle < 0.0) {
                    attackAngle += 360.0;
                }
                double relativeHitAngle = targetAngle - attackAngle;
                if (!MathUtil.isBetween(currentAttackTick, this.attackFrame.leftDouble(), this.attackFrame.rightDouble()) || !(this.animatableOwner.distanceToSqr((Entity)potentialTarget) <= this.potentialTargetRadius * this.potentialTargetRadius) || !MathUtil.isWithinAngleRestriction(relativeHitAngle, this.attackArc)) continue;
                this.animatableOwner.doHurtTarget((Entity)potentialTarget);
            }
        }
        if ((object = this.animatableOwner) instanceof WrappedMonster) {
            WrappedMonster monsterOwner = (WrappedMonster)object;
            monsterOwner.setAttackTick((float)this.preciseAttackTick);
        }
    }
}

