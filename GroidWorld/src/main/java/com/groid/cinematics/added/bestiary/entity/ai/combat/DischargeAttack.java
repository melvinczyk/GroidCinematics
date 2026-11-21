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
import com.groid.cinematics.added.bestiary.entity.ai.combat.Hits;
import com.groid.cinematics.added.bestiary.entity.ai.combat.SkarrnAttack;
import com.groid.cinematics.added.bestiary.fx.SkarrnFx;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class DischargeAttack
extends SkarrnAttack {
    private static final double RADIUS = 6.0;
    private int age;

    public DischargeAttack(SkarrnEntity mob) {
        super(mob);
    }

    @Override
    public String name() {
        return "discharge";
    }

    @Override
    public boolean canStart(LivingEntity target, double dist) {
        return dist < 5.5 && this.mob.pressure >= 4.0f;
    }

    @Override
    public float weight(LivingEntity target, double dist) {
        return 10.0f;
    }

    @Override
    public void start(LivingEntity target) {
        this.age = 0;
        this.mob.pressure = 0.0f;
        this.mob.startAction(SkarrnAction.DISCHARGE, 0);
        Level level = this.mob.level();
        if (level instanceof ServerLevel) {
            ServerLevel sl = (ServerLevel)level;
            SkarrnFx.warn(sl, this.mob.position(), 6.0f, 20, sl.random);
            sl.playSound(null, this.mob.getX(), this.mob.getY() + 2.0, this.mob.getZ(), SkarrnSounds.CHARGE_UP.get(), SoundSource.HOSTILE, 2.5f, 1.25f);
        }
    }

    @Override
    public boolean tick(LivingEntity target) {
        Level level;
        ++this.age;
        if (this.age == 20 && (level = this.mob.level()) instanceof ServerLevel) {
            ServerLevel sl = (ServerLevel)level;
            this.blast(sl);
        }
        if (this.mob.action() != SkarrnAction.DISCHARGE && this.age > 20) {
            this.setCooldown(120);
            return false;
        }
        return true;
    }

    private void blast(ServerLevel sl) {
        Vec3 c = this.mob.position();
        Vec3 core = c.add(0.0, 2.2, 0.0);
        for (int i = 0; i < 9; ++i) {
            double a = ((double)i + sl.random.nextDouble() * 0.6) / 9.0 * Math.PI * 2.0;
            double r = 6.0 * (0.6 + 0.4 * sl.random.nextDouble());
            Vec3 g = SkarrnFx.surfaceBelow(sl, c.add(Math.cos(a) * r, 2.0, Math.sin(a) * r));
            SkarrnFx.bolt(sl, core.add(sl.random.nextGaussian() * 0.8, sl.random.nextGaussian() * 0.5, sl.random.nextGaussian() * 0.8), g, sl.random, null, 0.7f);
        }
        SkarrnFx.bolt(sl, core, core.add(0.0, 6.0, 0.0), sl.random, (Entity)this.mob, 0.8f);
        SkarrnFx.impact(sl, c, 4.2f, sl.random);
        SkarrnFx.wave(sl, c, 6.0f, 0.9f, sl.random);
        sl.playSound(null, c.x, c.y, c.z, SkarrnSounds.THUNDER.get(), SoundSource.HOSTILE, 3.5f, 1.1f);
        sl.playSound(null, c.x, c.y, c.z, SkarrnSounds.STOMP.get(), SoundSource.HOSTILE, 2.0f, 1.0f);
        for (LivingEntity e2 : sl.getEntitiesOfClass(LivingEntity.class, new AABB(c, c).inflate(6.0, 3.0, 6.0), e -> e != this.mob && e.isAlive())) {
            Vec3 d = e2.position().subtract(c).multiply(1.0, 0.0, 1.0);
            if (d.length() > 6.0 + (double)(e2.getBbWidth() / 2.0f)) continue;
            Vec3 out = d.lengthSqr() < 1.0E-4 ? this.forward() : d.normalize();
            Hits.apply(e2, Hits.lightning((Entity)this.mob, c), 11.0f, out.scale(2.0), 0.8, false);
        }
    }
}

