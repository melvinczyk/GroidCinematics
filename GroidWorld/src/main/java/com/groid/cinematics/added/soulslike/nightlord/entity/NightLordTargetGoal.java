package com.groid.cinematics.added.soulslike.nightlord.entity;

import com.groid.cinematics.added.soulslike.nightlord.entity.NightLordEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;

public class NightLordTargetGoal
extends NearestAttackableTargetGoal<Player> {
    public NightLordTargetGoal(NightLordEntity boss) {
        super((Mob)boss, Player.class, true);
    }

    protected double getFollowDistance() {
        return this.mob.getTarget() != null ? 50.0 : 25.0;
    }
}

