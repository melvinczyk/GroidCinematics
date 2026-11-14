/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.ai.goal.Goal
 *  net.minecraft.world.entity.ai.goal.Goal$Flag
 */
package com.groid.cinematics.added.bestiary.entity.ai;

import com.groid.cinematics.added.bestiary.entity.SkarrnEntity;
import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.goal.Goal;

public class FindFootingGoal
extends Goal {
    private static final int GIVE_UP = 60;
    private static final int REST = 140;
    private final SkarrnEntity mob;
    private BlockPos spot;
    private int running;
    private int rest;

    public FindFootingGoal(SkarrnEntity mob) {
        this.mob = mob;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    public boolean canUse() {
        if (this.rest > 0) {
            --this.rest;
            return false;
        }
        if (!this.mob.onGround() || this.mob.isDeadOrDying()) {
            return false;
        }
        if (this.mob.getTarget() != null && this.mob.distanceToSqr((Entity)this.mob.getTarget()) < 196.0) {
            return false;
        }
        if (this.mob.getDeltaMovement().horizontalDistanceSqr() > 0.004) {
            return false;
        }
        if (this.mob.hoovesOn(this.mob.getX(), this.mob.getZ()) >= 4) {
            return false;
        }
        this.spot = this.look();
        return this.spot != null;
    }

    private BlockPos look() {
        int y = this.mob.blockPosition().getY();
        BlockPos best = null;
        double bestD = Double.MAX_VALUE;
        for (int dx = -4; dx <= 4; ++dx) {
            for (int dz = -4; dz <= 4; ++dz) {
                double d;
                double z;
                double x;
                if (dx == 0 && dz == 0 || this.mob.hoovesOn(x = Math.floor(this.mob.getX()) + (double)dx + 0.5, z = Math.floor(this.mob.getZ()) + (double)dz + 0.5) < 4 || !((d = this.mob.distanceToSqr(x, this.mob.getY(), z)) < bestD)) continue;
                bestD = d;
                best = BlockPos.containing((double)x, (double)y, (double)z);
            }
        }
        return best;
    }

    public boolean canContinueToUse() {
        return this.running < 60 && this.spot != null && !this.mob.getNavigation().isDone() && this.mob.hoovesOn(this.mob.getX(), this.mob.getZ()) < 4;
    }

    public void start() {
        this.running = 0;
        this.mob.setGait(0);
        this.mob.getNavigation().moveTo((double)this.spot.getX() + 0.5, (double)this.spot.getY(), (double)this.spot.getZ() + 0.5, 1.0);
    }

    public void tick() {
        ++this.running;
    }

    public void stop() {
        this.mob.getNavigation().stop();
        this.spot = null;
        this.rest = 140;
    }
}

