/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 */
package com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.anti_cheese;

import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.ZaevorathBossEntity;

public class ZaevorathAntiCheatHealingHandler {
    public void tick(ZaevorathBossEntity boss) {
        if (boss.level().isClientSide) {
            return;
        }
        if (boss.getShieldAmount() < 1.0f) {
            return;
        }
        if (boss.isDeadOrDying()) {
            return;
        }
        if (boss.isSpawning()) {
            return;
        }
        float threshold = this.getCurrentPhaseHealthThreshold(boss);
        if (threshold > 0.0f && boss.getHealth() < threshold) {
            boss.setHealth(threshold);
        }
    }

    private float getCurrentPhaseHealthThreshold(ZaevorathBossEntity boss) {
        float maxHealth = boss.getMaxHealth();
        ZaevorathBossEntity.Phase phase = boss.getCurrentPhase();
        return switch (phase) {
            default -> throw new IncompatibleClassChangeError();
            case FIRST -> maxHealth;
            case TRANSITION_1, SECOND -> maxHealth * 0.6667f;
            case TRANSITION_2, THIRD -> maxHealth * 0.3333f;
            case DEATH -> 0.0f;
        };
    }
}

