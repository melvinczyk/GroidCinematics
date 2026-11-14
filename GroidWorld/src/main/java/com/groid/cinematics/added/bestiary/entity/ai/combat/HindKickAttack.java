/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 */
package com.groid.cinematics.added.bestiary.entity.ai.combat;

import com.groid.cinematics.added.bestiary.SkarrnSounds;
import com.groid.cinematics.added.bestiary.entity.SkarrnAction;
import com.groid.cinematics.added.bestiary.entity.SkarrnEntity;
import com.groid.cinematics.added.bestiary.entity.ai.combat.SkarrnAttack;
import com.groid.cinematics.added.bestiary.fx.SkarrnFx;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class HindKickAttack
extends SkarrnAttack {
    private final Set<Integer> hit = new HashSet<Integer>();
    private int age;

    public HindKickAttack(SkarrnEntity mob) {
        super(mob);
    }

    @Override
    public String name() {
        return "kick";
    }

    @Override
    public boolean canStart(LivingEntity target, double dist) {
        Vec3 rear;
        Vec3 then = target.position().add(target.getDeltaMovement().multiply(1.0, 0.0, 1.0).scale(13.0));
        return then.subtract(rear = this.mob.position().add(this.forward().scale(-3.0))).horizontalDistance() < 2.8 && this.offAngle(then) > 110.0f && this.offAngle(target.position()) > 105.0f;
    }

    @Override
    public float weight(LivingEntity target, double dist) {
        return 6.0f;
    }

    @Override
    public void start(LivingEntity target) {
        this.hit.clear();
        this.age = 0;
        this.mob.startAction(SkarrnAction.KICK, 0);
        this.mob.getLookControl().setLookAt((Entity)target, 30.0f, 30.0f);
    }

    @Override
    public boolean tick(LivingEntity target) {
        ++this.age;
        this.mob.getLookControl().setLookAt((Entity)target, 30.0f, 30.0f);
        int h = 13;
        if (this.age >= h - 1 && this.age <= h + 1) {
            Level level;
            Vec3 back = this.forward().scale(-1.0);
            Vec3 c = this.mob.position().add(back.scale(3.0));
            for (LivingEntity e2 : this.mob.level().getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(3.2, 2.5, 3.2), e -> e != this.mob && e.isAlive())) {
                if (this.hit.contains(e2.getId()) || e2.position().subtract(c).horizontalDistance() > 3.2 + (double)(e2.getBbWidth() / 2.0f) || this.offAngle(e2.position()) < 80.0f) continue;
                this.hit.add(e2.getId());
                Vec3 away = e2.position().subtract(this.mob.position()).multiply(1.0, 0.0, 1.0).normalize();
                this.hit(e2, this.mob.damageSources().mobAttack((LivingEntity)this.mob), 14.0f, away.scale(1.8), 0.7);
            }
            if (this.age == h && (level = this.mob.level()) instanceof ServerLevel) {
                ServerLevel sl = (ServerLevel)level;
                sl.playSound(null, c.x, c.y + 1.0, c.z, SkarrnSounds.WHOOSH.get(), SoundSource.HOSTILE, 1.8f, 0.9f);
                sl.playSound(null, c.x, c.y + 1.0, c.z, SkarrnSounds.STOMP.get(), SoundSource.HOSTILE, 1.2f, 1.2f);
                SkarrnFx.flash(sl, this.mob.position().add(back.scale(2.6)).add(0.0, 1.0, 0.0), 1.2f, sl.random);
            }
        }
        if (this.mob.action() != SkarrnAction.KICK && this.age > h) {
            this.setCooldown(40);
            return false;
        }
        return true;
    }
}

