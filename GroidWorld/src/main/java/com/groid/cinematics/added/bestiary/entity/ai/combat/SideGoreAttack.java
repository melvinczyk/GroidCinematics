/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.phys.AABB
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
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class SideGoreAttack
extends SkarrnAttack {
    private final Set<Integer> hit = new HashSet<Integer>();
    private int age;
    private int side;

    public SideGoreAttack(SkarrnEntity mob) {
        super(mob);
    }

    @Override
    public String name() {
        return "gore";
    }

    private Vec3 sideVec(int s) {
        return this.left().scale(s == 1 ? 1.0 : -1.0);
    }

    private int sideOf(Vec3 p) {
        return p.subtract(this.mob.position()).dot(this.left()) > 0.0 ? 1 : 2;
    }

    @Override
    public boolean canStart(LivingEntity target, double dist) {
        float off = this.offAngle(target.position());
        if (dist > 5.5 || off < 45.0f || off > 125.0f) {
            return false;
        }
        Vec3 flank = this.mob.position().add(this.sideVec(this.sideOf(target.position())).scale(2.0)).add(this.forward().scale(0.6));
        return target.position().subtract(flank).horizontalDistance() < 3.2;
    }

    @Override
    public float weight(LivingEntity target, double dist) {
        return 5.0f;
    }

    @Override
    public void start(LivingEntity target) {
        this.hit.clear();
        this.age = 0;
        this.side = this.sideOf(target.position());
        this.mob.startAction(SkarrnAction.GORE, 0, this.side);
    }

    @Override
    public boolean tick(LivingEntity target) {
        ++this.age;
        int h = 11;
        if (this.age == h - 3) {
            this.mob.level().playSound(null, this.mob.getX(), this.mob.getY() + 3.0, this.mob.getZ(), SkarrnSounds.WHOOSH.get(), SoundSource.HOSTILE, 1.8f, 1.1f);
        }
        if (this.age >= h - 1 && this.age <= h + 1) {
            Vec3 sv = this.sideVec(this.side);
            Vec3 c = this.mob.position().add(sv.scale(2.0)).add(this.forward().scale(0.8));
            for (LivingEntity e2 : this.mob.level().getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(3.3, 2.5, 3.3), e -> e != this.mob && e.isAlive())) {
                if (this.hit.contains(e2.getId())) continue;
                Vec3 d = e2.position().subtract(this.mob.position()).multiply(1.0, 0.0, 1.0);
                if (e2.position().subtract(c).horizontalDistance() > 3.3 + (double)(e2.getBbWidth() / 2.0f) || d.dot(sv) < 0.3) continue;
                this.hit.add(e2.getId());
                if (!this.hit(e2, this.mob.damageSources().mobAttack((LivingEntity)this.mob), 12.0f, sv.scale(1.6).add(this.forward().scale(0.3)), 0.55)) continue;
                this.mob.level().playSound(null, e2.getX(), e2.getY() + 1.0, e2.getZ(), SkarrnSounds.HURT.get(), SoundSource.HOSTILE, 1.2f, 1.3f);
            }
        }
        if (this.mob.action() != SkarrnAction.GORE && this.age > h) {
            this.setCooldown(30);
            return false;
        }
        return true;
    }
}

