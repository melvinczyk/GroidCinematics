/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.sounds.SoundSource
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
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class StompWaveAttack
extends SkarrnAttack {
    private final Set<Integer> hit = new HashSet<Integer>();
    private int age;
    private double radius = -1.0;
    private Vec3 center;

    public StompWaveAttack(SkarrnEntity mob) {
        super(mob);
    }

    @Override
    public String name() {
        return "stomp";
    }

    @Override
    public boolean canStart(LivingEntity target, double dist) {
        return dist < 11.0 && this.mob.onGround();
    }

    @Override
    public float weight(LivingEntity target, double dist) {
        return dist < 5.0 ? 2.0f : 1.2f;
    }

    @Override
    public void start(LivingEntity target) {
        this.hit.clear();
        this.age = 0;
        this.radius = -1.0;
        this.mob.startAction(SkarrnAction.STOMP, 0);
    }

    @Override
    public boolean tick(LivingEntity target) {
        Level level;
        ++this.age;
        if (this.age < 8) {
            this.turnTo(target.position(), 5.0f);
        }
        if (!((level = this.mob.level()) instanceof ServerLevel)) {
            return false;
        }
        ServerLevel sl = (ServerLevel)level;
        if (this.age == 30) {
            this.center = this.mob.hoof(true);
            this.radius = 1.2;
            SkarrnFx.wave(sl, this.center, 10.0f, 0.45f, sl.random);
            SkarrnFx.flash(sl, this.center.add(0.0, 0.2, 0.0), 1.2f, sl.random);
            sl.playSound(null, this.center.x, this.center.y, this.center.z, SkarrnSounds.STOMP.get(), SoundSource.HOSTILE, 3.0f, 0.75f);
        }
        if (this.radius > 0.0 && this.radius < 10.0) {
            this.radius += 0.45;
            int n = (int)(this.radius * 2.5);
            for (int i = 0; i < n; ++i) {
                double a = ((double)i + sl.random.nextDouble()) / (double)n * 6.2831854820251465;
                Vec3 p = new Vec3(this.center.x + Math.cos(a) * this.radius, this.center.y, this.center.z + Math.sin(a) * this.radius);
                SkarrnFx.debris(sl, p, 1, 0.05, 0.15);
            }
            AABB box = new AABB(this.center, this.center).inflate(this.radius + 1.0, 2.0, this.radius + 1.0);
            for (LivingEntity e2 : sl.getEntitiesOfClass(LivingEntity.class, box, e -> e != this.mob && e.isAlive() && e.onGround())) {
                double d = e2.position().subtract(this.center).horizontalDistance();
                if (d < this.radius - 0.8 || d > this.radius + 0.5 || this.hit.contains(e2.getId())) continue;
                this.hit.add(e2.getId());
                Vec3 out = e2.position().subtract(this.center).multiply(1.0, 0.0, 1.0).normalize().scale(0.9);
                this.hit(e2, this.mob.damageSources().mobAttack((LivingEntity)this.mob), 9.0f, out, 0.75);
            }
        }
        if (this.mob.action() != SkarrnAction.STOMP && (this.radius < 0.0 || this.radius >= 10.0)) {
            this.setCooldown(140);
            return false;
        }
        return true;
    }
}

