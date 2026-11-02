package com.groid.cinematics.added.saintsdragons.server.ai.goals.draconianswarm;

import com.groid.cinematics.added.saintsdragons.server.entity.draconianswarm.Latcher;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;

public class LatcherBiteGoal extends Goal {
    private static final int DAMAGE_TICK = 2;
    private static final int ATTACK_INTERVAL = 12;
    private final Latcher latcher;
    private int attackTick = -1;
    private int cooldown;

    public LatcherBiteGoal(Latcher latcher) {
        this.latcher = latcher;
    }

    public boolean canUse() {
        LivingEntity target = this.latcher.getTarget();
        return target != null && target.isAlive() && this.latcher.canStartCombatAttack() && this.latcher.isInBiteRange(target) && this.latcher.tryClaimCombatAttack();
    }

    public boolean canContinueToUse() {
        return this.canUse();
    }

    public void stop() {
        this.latcher.releaseCombatAttack();
        this.attackTick = -1;
        this.cooldown = 0;
    }

    public void tick() {
        LivingEntity target = this.latcher.getTarget();
        if (target != null) {
            if (this.cooldown > 0) {
                --this.cooldown;
            }

            if (this.attackTick >= 0) {
                ++this.attackTick;
                if (this.attackTick == 2 && this.latcher.isInBiteRange(target)) {
                    this.latcher.doHurtTarget(target);
                }

                if (this.attackTick >= 12) {
                    this.attackTick = -1;
                }

            } else {
                if (this.cooldown == 0 && this.latcher.isInBiteRange(target)) {
                    this.attackTick = 0;
                    this.cooldown = 12;
                    this.latcher.performBiteAnimation(this.latcher.isMovingForAnimation());
                }

            }
        }
    }
}
