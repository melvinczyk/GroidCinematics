package com.groid.cinematics.added.soulslike.melkor.entity;

import com.groid.cinematics.added.soulslike.melkor.entity.MelkorEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;

public class MelkorTargetGoal
extends NearestAttackableTargetGoal<Player> {
    public MelkorTargetGoal(MelkorEntity boss) {
        super((Mob)boss, Player.class, true);
    }

    protected double getFollowDistance() {
        return this.mob.getTarget() != null ? 60.0 : 25.0;
    }
}

