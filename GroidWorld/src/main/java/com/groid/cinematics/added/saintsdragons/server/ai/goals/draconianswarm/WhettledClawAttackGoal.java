package com.groid.cinematics.added.saintsdragons.server.ai.goals.draconianswarm;

import com.groid.cinematics.added.saintsdragons.server.entity.draconianswarm.Whettled;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

public class WhettledClawAttackGoal extends Goal {
    private static final int IMPACT_TICK = 5;
    private static final int ATTACK_INTERVAL = 18;
    private static final double EXTRA_REACH = 2.5D;
    private final Whettled whettled;
    private int attackTick = -1;
    private int cooldown;

    public WhettledClawAttackGoal(Whettled whettled) {
        this.whettled = whettled;
    }

    public boolean canUse() {
        LivingEntity target = this.whettled.getTarget();
        return this.whettled.canStartCombatAttack() && !this.whettled.isSwooping() && target != null && target.isAlive() && this.isInRange(target) && this.whettled.tryClaimCombatAttack();
    }

    public boolean canContinueToUse() {
        return this.canUse();
    }

    public void stop() {
        this.whettled.releaseCombatAttack();
        this.attackTick = -1;
        this.cooldown = 0;
    }

    public void tick() {
        LivingEntity target = this.whettled.getTarget();
        if (target != null) {
            if (this.cooldown > 0) {
                --this.cooldown;
            }

            if (this.attackTick < 0) {
                if (this.cooldown == 0 && this.isInRange(target)) {
                    this.attackTick = 0;
                    this.cooldown = 18;
                    this.whettled.performClawAnimation();
                }

            } else {
                ++this.attackTick;
                if (this.attackTick == 5) {
                    List<LivingEntity> victims = this.whettled.level().getEntitiesOfClass(LivingEntity.class, this.whettled.getBoundingBox().inflate(1.25D), this.whettled::canHitWithSwarmAttack);
                    boolean hit = false;

                    for(LivingEntity victim : victims) {
                        hit |= this.whettled.doHurtTarget(victim);
                    }

                    if (hit) {
                        this.whettled.requestCombatRetreat();
                    }
                }

                if (this.attackTick >= 18) {
                    this.attackTick = -1;
                }

            }
        }
    }

    private boolean isInRange(LivingEntity target) {
        double reach = (double)this.whettled.getBbWidth() * 0.5D + (double)target.getBbWidth() * 0.5D + 2.5D;
        return this.whettled.distanceToSqr(target) <= reach * reach;
    }
}
