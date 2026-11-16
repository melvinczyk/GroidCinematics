/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.PathfinderMob
 *  net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal
 */
package com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss;

import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.ZaevorathBossEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;

public class ZaevorathHurtByTargetGoal
extends HurtByTargetGoal {
    private final ZaevorathBossEntity zaevorath;

    public ZaevorathHurtByTargetGoal(ZaevorathBossEntity zaevorath, Class<?> ... excludeReinforcementTypes) {
        super((PathfinderMob)zaevorath, (Class[])excludeReinforcementTypes);
        this.zaevorath = zaevorath;
    }

    public boolean canUse() {
        if (this.zaevorath.isDevourActive()) {
            return false;
        }
        if (!super.canUse()) {
            LivingEntity lastTarget = this.mob.getLastHurtMob();
            if (lastTarget != null && this.mob.getLastHurtByMob() == null) {
                this.mob.setLastHurtByMob(lastTarget);
            }
            return false;
        }
        return true;
    }

    public boolean canContinueToUse() {
        if (this.zaevorath.isDevourActive()) {
            return false;
        }
        if (!super.canContinueToUse()) {
            return false;
        }
        LivingEntity revengeTarget = this.mob.getLastHurtByMob();
        if (super.canUse() && revengeTarget != this.targetMob && this.targetMob != null && revengeTarget != null && this.mob.distanceToSqr(revengeTarget) < this.mob.distanceToSqr(this.targetMob)) {
            this.mob.setLastHurtMob(this.targetMob);
            return false;
        }
        return true;
    }
}

