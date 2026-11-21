package com.groid.cinematics.added.lab.iron;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.Goal;

/**
 * GROID: in place of Iron's wizard attack goal: keeps a target, closes in and strafes, and every {attackInterval} calls handleAttackLogic. The
 * spell side is empty (no spells here): the lab's goals override the attack logic with their own melee and attack entities.
 */
public class WizardAttackGoal extends Goal {
    protected final PathfinderMob mob;
    protected final IMagicEntity spellCastingMob;
    protected LivingEntity target;
    protected double speedModifier;
    protected final int spellAttackIntervalMin;
    protected final int spellAttackIntervalMax;
    protected float spellcastingRange = 20.0f;
    protected float spellcastingRangeSqr = 400.0f;
    protected boolean shortCircuitTemp;
    protected boolean hasLineOfSight;
    protected int seeTime;
    protected int strafeTime;
    protected boolean strafingClockwise;
    protected int spellAttackDelay = -1;
    protected boolean isFlying;
    protected boolean allowFleeing;
    protected boolean isFleeing;
    protected float meleeRange = 3.0f;
    protected final List<AbstractSpell> attackSpells = new ArrayList<>();

    public WizardAttackGoal(IMagicEntity mob, double speedModifier, int attackIntervalMin, int attackIntervalMax) {
        this.spellCastingMob = mob;
        if (!(mob instanceof PathfinderMob p)) throw new IllegalStateException("not a PathfinderMob: " + mob);
        this.mob = p;
        this.speedModifier = speedModifier;
        this.spellAttackIntervalMin = attackIntervalMin;
        this.spellAttackIntervalMax = attackIntervalMax;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    public WizardAttackGoal setSpells(List<AbstractSpell> attack, List<AbstractSpell> defense, List<AbstractSpell> movement, List<AbstractSpell> support) { return this; }

    public WizardAttackGoal setSpellQuality(float min, float max) { return this; }

    public WizardAttackGoal setSingleUseSpell(AbstractSpell spell, int minDelay, int maxDelay, int minLevel, int maxLevel) { return this; }

    public WizardAttackGoal setIsFlying() { this.isFlying = true; return this; }

    public WizardAttackGoal setAllowFleeing(boolean allow) { this.allowFleeing = allow; return this; }

    public WizardAttackGoal setDrinksPotions() { return this; }

    @Override
    public boolean canUse() {
        LivingEntity t = this.mob.getTarget();
        if (t != null && t.isAlive()) { this.target = t; return true; }
        return false;
    }

    @Override
    public boolean canContinueToUse() { return this.canUse() || (this.target != null && this.target.isAlive() && !this.mob.getNavigation().isDone()); }

    @Override
    public void stop() {
        this.target = null;
        this.seeTime = 0;
        this.spellAttackDelay = -1;
        this.mob.setAggressive(false);
        this.mob.getMoveControl().strafe(0, 0);
        this.mob.getNavigation().stop();
    }

    @Override
    public boolean requiresUpdateEveryTick() { return true; }

    @Override
    public void tick() {
        if (this.target == null) return;
        double distanceSquared = this.mob.distanceToSqr(this.target.getX(), this.target.getY(), this.target.getZ());
        this.hasLineOfSight = this.mob.getSensing().hasLineOfSight(this.target);
        if (this.hasLineOfSight) this.seeTime++; else this.seeTime--;
        doMovement(distanceSquared);
        if (this.mob.getLastHurtByMobTimestamp() == this.mob.tickCount - 1) this.spellAttackDelay = (int) (this.spellAttackDelay * 0.75f);
        handleAttackLogic(distanceSquared);
    }

    protected void resetSpellAttackTimer(double distanceSquared) {
        float ratio = (float) Math.sqrt(distanceSquared) / Math.max(1.0f, this.spellcastingRange);
        this.spellAttackDelay = Math.max(1, (int) (ratio * (spellAttackIntervalMax - spellAttackIntervalMin) + spellAttackIntervalMin));
    }

    protected void handleAttackLogic(double distanceSquared) {
        if (--this.spellAttackDelay == 0) resetSpellAttackTimer(distanceSquared);
        else if (this.spellAttackDelay < 0) resetSpellAttackTimer(distanceSquared);
    }

    protected double movementSpeed() { return this.speedModifier * this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED) * 2.0; }

    protected void doMovement(double distanceSquared) {
        double speed = movementSpeed();
        this.mob.lookAt(this.target, 30.0f, 30.0f);
        if (distanceSquared < this.spellcastingRangeSqr && this.seeTime >= 5) {
            this.mob.getNavigation().stop();
            if (++this.strafeTime > 25 && this.mob.getRandom().nextDouble() < 0.1) {
                this.strafingClockwise = !this.strafingClockwise;
                this.strafeTime = 0;
            }
            float forward = distanceSquared < this.spellcastingRangeSqr * 0.25 ? -0.5f : 0.5f;
            this.mob.getMoveControl().strafe(forward * (float) this.speedModifier, (float) speed * (this.strafingClockwise ? 1 : -1));
        } else if (this.mob.tickCount % 5 == 0) {
            this.mob.getNavigation().moveTo(this.target, this.speedModifier);
        }
        this.mob.getLookControl().setLookAt(this.target);
    }
}
