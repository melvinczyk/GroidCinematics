/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal
 *  net.minecraft.world.entity.player.Player
 */
package com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss;

import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.ZaevorathBossEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;

public class ZaevorathNearestTargetGoal
extends NearestAttackableTargetGoal<Player> {
    private final ZaevorathBossEntity zaevorath;

    public ZaevorathNearestTargetGoal(ZaevorathBossEntity zaevorath, Class<Player> targetType, boolean losCheck) {
        super((Mob)zaevorath, targetType, losCheck);
        this.zaevorath = zaevorath;
    }

    public boolean canUse() {
        if (this.zaevorath.isDevourActive()) {
            return false;
        }
        return super.canUse();
    }

    public boolean canContinueToUse() {
        if (this.zaevorath.isDevourActive()) {
            return false;
        }
        return super.canContinueToUse();
    }
}

