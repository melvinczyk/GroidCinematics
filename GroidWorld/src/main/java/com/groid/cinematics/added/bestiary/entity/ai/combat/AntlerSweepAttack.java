/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.phys.Vec3
 */
package com.groid.cinematics.added.bestiary.entity.ai.combat;

import com.groid.cinematics.added.bestiary.SkarrnSounds;
import com.groid.cinematics.added.bestiary.entity.SkarrnAction;
import com.groid.cinematics.added.bestiary.entity.SkarrnEntity;
import com.groid.cinematics.added.bestiary.entity.ai.combat.SkarrnAttack;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class AntlerSweepAttack
extends SkarrnAttack {
    private final Set<Integer> hit = new HashSet<Integer>();
    private int age;
    private int side;

    public AntlerSweepAttack(SkarrnEntity mob) {
        super(mob);
    }

    @Override
    public String name() {
        return "sweep";
    }

    @Override
    public boolean canStart(LivingEntity target, double dist) {
        return dist < 5.5 && this.offAngle(target.position()) < 70.0f;
    }

    @Override
    public float weight(LivingEntity target, double dist) {
        return 3.0f;
    }

    @Override
    public void start(LivingEntity target) {
        this.hit.clear();
        this.age = 0;
        this.mob.startAction(SkarrnAction.SWEEP, 0);
        this.side = (double)(this.mob.actionSeed() >>> 8) / 1.6777216E7 < 0.5 ? 1 : -1;
    }

    @Override
    public boolean tick(LivingEntity target) {
        int h;
        ++this.age;
        if (this.age < 9) {
            this.turnTo(target.position(), 6.0f);
        }
        if (this.age == (h = 15) - 3) {
            this.mob.level().playSound(null, this.mob.getX(), this.mob.getY() + 3.0, this.mob.getZ(), SkarrnSounds.WHOOSH.get(), SoundSource.HOSTILE, 2.0f, 0.8f);
        }
        if (this.age >= h - 2 && this.age <= h + 2) {
            Vec3 push = this.left().scale((double)(-this.side) * 1.4).add(this.forward().scale(1.1));
            if (this.hitArc(this.mob.position().add(this.forward().scale(1.2)), 5.0, 90.0f, 14.0f, push, 0.6, this.hit) > 0) {
                this.mob.level().playSound(null, this.mob.getX(), this.mob.getY() + 2.0, this.mob.getZ(), SkarrnSounds.HURT.get(), SoundSource.HOSTILE, 1.4f, 1.2f);
            }
        }
        if (this.mob.action() != SkarrnAction.SWEEP && this.age > h) {
            this.setCooldown(25);
            return false;
        }
        return true;
    }
}

