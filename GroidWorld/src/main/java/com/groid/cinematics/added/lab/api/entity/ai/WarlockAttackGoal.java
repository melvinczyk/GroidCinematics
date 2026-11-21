/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.groid.cinematics.added.lab.iron.IMagicEntity
 *  com.groid.cinematics.added.lab.iron.AbstractSpell
 *  com.groid.cinematics.added.lab.iron.WizardAttackGoal
 *  net.minecraft.util.Mth
 *  net.minecraft.world.InteractionHand
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.ai.attributes.Attributes
 */
package com.groid.cinematics.added.lab.api.entity.ai;

import com.groid.cinematics.added.lab.iron.IMagicEntity;
import com.groid.cinematics.added.lab.iron.AbstractSpell;
import com.groid.cinematics.added.lab.iron.WizardAttackGoal;
import java.util.List;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;

public class WarlockAttackGoal
extends WizardAttackGoal {
    protected float customMeleeRange;
    protected boolean wantsToMelee;
    protected int meleeTime;
    protected int meleeDecisionTime;
    protected float meleeBiasMin;
    protected float meleeBiasMax;
    protected float meleeMoveSpeedModifier;
    protected int meleeAttackIntervalMin;
    protected int meleeAttackIntervalMax;
    protected int meleeAttackDelay = -1;

    public WarlockAttackGoal(IMagicEntity abstractSpellCastingMob, double pSpeedModifier, int minAttackInterval, int maxAttackInterval, float meleeRange) {
        super(abstractSpellCastingMob, pSpeedModifier, minAttackInterval, maxAttackInterval);
        this.customMeleeRange = meleeRange;
        this.meleeDecisionTime = this.mob.getRandom().nextIntBetweenInclusive(80, 200);
        this.meleeBiasMin = 0.25f;
        this.meleeBiasMax = 0.75f;
        this.allowFleeing = false;
        this.meleeMoveSpeedModifier = (float)pSpeedModifier;
        this.meleeAttackIntervalMin = minAttackInterval;
        this.meleeAttackIntervalMax = maxAttackInterval;
    }

    public void tick() {
        super.tick();
        if (++this.meleeTime > this.meleeDecisionTime) {
            this.meleeTime = 0;
            this.wantsToMelee = this.mob.getRandom().nextFloat() <= this.meleeBias();
            this.meleeDecisionTime = this.mob.getRandom().nextIntBetweenInclusive(60, 120);
        }
    }

    protected float meleeRange() {
        return this.customMeleeRange;
    }

    protected float meleeBias() {
        return Mth.clampedLerp((float)this.meleeBiasMin, (float)this.meleeBiasMax, (float)(this.mob.getHealth() / this.mob.getMaxHealth()));
    }

    protected void doMovement(double distanceSquared) {
        if (!this.wantsToMelee) {
            super.doMovement(distanceSquared);
            return;
        }
        if (this.target.isDeadOrDying()) {
            this.mob.getNavigation().stop();
        } else {
            float meleeRange = this.meleeRange();
            this.mob.lookAt(this.target, 30.0f, 30.0f);
            float speed = (float)this.movementSpeed();
            if (distanceSquared > (double)(meleeRange * meleeRange)) {
                this.mob.setXxa(0.0f);
                if (this.mob.tickCount % 5 == 0) {
                    this.mob.getNavigation().moveTo(this.target, (double)this.meleeMoveSpeedModifier);
                }
            } else {
                this.mob.getNavigation().stop();
                float strafeForwards = 0.5f * this.meleeMoveSpeedModifier * (4.0 * distanceSquared > (double)(meleeRange * meleeRange) ? 1.5f : -1.0f);
                if (++this.strafeTime > 25 && this.mob.getRandom().nextDouble() < 0.1) {
                    this.strafingClockwise = !this.strafingClockwise;
                    this.strafeTime = 0;
                }
                float strafeDir = this.strafingClockwise ? 1.0f : -1.0f;
                this.mob.getMoveControl().strafe(strafeForwards, speed * strafeDir);
            }
            this.mob.getLookControl().setLookAt(this.target);
        }
    }

    public void stop() {
        super.stop();
        this.meleeAttackDelay = -1;
    }

    protected void handleAttackLogic(double distanceSquared) {
        float meleeRange = this.meleeRange();
        if (!this.wantsToMelee || distanceSquared > (double)(meleeRange * meleeRange) || this.spellCastingMob.isCasting()) {
            super.handleAttackLogic(distanceSquared);
        } else if (--this.meleeAttackDelay <= 0) {
            this.mob.swing(InteractionHand.MAIN_HAND);
            this.doMeleeAction();
        }
    }

    protected void doMeleeAction() {
        double distanceSquared = this.mob.distanceToSqr(this.target.getX(), this.target.getY(), this.target.getZ());
        this.mob.doHurtTarget(this.target);
        this.resetMeleeAttackInterval(distanceSquared);
    }

    protected void resetMeleeAttackInterval(double distanceSquared, int minInterval, int maxInterval) {
        float distanceRatio = (float)Math.sqrt(distanceSquared) / Math.max(1.0f, this.meleeRange());
        distanceRatio = Mth.clamp((float)distanceRatio, (float)0.0f, (float)1.0f);
        this.meleeAttackDelay = Math.max(1, Mth.floor((float)(distanceRatio * (float)(maxInterval - minInterval) + (float)minInterval)));
    }

    protected void resetMeleeAttackInterval(double distanceSquared) {
        this.resetMeleeAttackInterval(distanceSquared, this.meleeAttackIntervalMin, this.meleeAttackIntervalMax);
    }

    public WarlockAttackGoal setMeleeBias(float meleeBiasMin, float meleeBiasMax) {
        this.meleeBiasMin = meleeBiasMin;
        this.meleeBiasMax = meleeBiasMax;
        return this;
    }

    public WarlockAttackGoal setSpells(List<AbstractSpell> attackSpells, List<AbstractSpell> defenseSpells, List<AbstractSpell> movementSpells, List<AbstractSpell> supportSpells) {
        return (WarlockAttackGoal)super.setSpells(attackSpells, defenseSpells, movementSpells, supportSpells);
    }

    public WarlockAttackGoal setSpellQuality(float minSpellQuality, float maxSpellQuality) {
        return (WarlockAttackGoal)super.setSpellQuality(minSpellQuality, maxSpellQuality);
    }

    public WarlockAttackGoal setSingleUseSpell(AbstractSpell spellType, int minDelay, int maxDelay, int minLevel, int maxLevel) {
        return (WarlockAttackGoal)super.setSingleUseSpell(spellType, minDelay, maxDelay, minLevel, maxLevel);
    }

    public WarlockAttackGoal setIsFlying() {
        return (WarlockAttackGoal)super.setIsFlying();
    }

    public WarlockAttackGoal setMeleeMovespeedModifier(float meleeMovespeedModifier) {
        this.meleeMoveSpeedModifier = meleeMovespeedModifier;
        return this;
    }

    public WarlockAttackGoal setMeleeAttackInverval(int min, int max) {
        this.meleeAttackIntervalMax = max;
        this.meleeAttackIntervalMin = min;
        return this;
    }

    protected double movementSpeed() {
        return this.wantsToMelee ? (double)this.meleeMoveSpeedModifier * this.mob.getAttributeValue(Attributes.MOVEMENT_SPEED) * 2.0 : super.movementSpeed();
    }
}

