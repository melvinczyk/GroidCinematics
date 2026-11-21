/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.sounds.SoundEvents
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.level.Level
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
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class HoofStrikeAttack
extends SkarrnAttack {
    private final Set<Integer> hit = new HashSet<Integer>();
    private int age;
    private Vec3 fwd;

    public HoofStrikeAttack(SkarrnEntity mob) {
        super(mob);
    }

    @Override
    public String name() {
        return "hoof";
    }

    @Override
    public boolean canStart(LivingEntity target, double dist) {
        return dist < 7.0 && this.offAngle(target.position()) < 40.0f;
    }

    @Override
    public float weight(LivingEntity target, double dist) {
        return 2.0f;
    }

    @Override
    public void start(LivingEntity target) {
        this.hit.clear();
        this.age = 0;
        this.mob.startAction(SkarrnAction.HOOF_STRIKE, 0);
        this.mob.playSound(SkarrnSounds.GROAN.get(), 2.0f, 1.1f);
    }

    @Override
    public boolean tick(LivingEntity target) {
        int k;
        Level s0;
        Level level;
        ++this.age;
        int h = 19;
        if (this.age < 11) {
            this.turnTo(target.position(), 4.0f);
        }
        if (this.age == h) {
            this.fwd = this.forward();
        }
        if (this.age == h && (level = this.mob.level()) instanceof ServerLevel) {
            ServerLevel sl = (ServerLevel)level;
            Vec3 c = this.mob.position().add(this.fwd.scale(2.8));
            this.hitArc(c, 2.6, 180.0f, 16.0f, this.fwd.scale(1.5), 0.8, this.hit);
            SkarrnFx.debris(sl, c, 50, 0.9, 0.3);
            SkarrnFx.flash(sl, c.add(0.0, 0.2, 0.0), 1.6f, sl.random);
            Vec3 s0v = SkarrnFx.surfaceBelow(sl, this.mob.position().add(this.fwd.scale(3.3)).add(0.0, 1.5, 0.0));
            SkarrnFx.crack(sl, s0v, s0v.add(this.fwd.scale(7.5)), 1.0f, sl.random);
            sl.playSound(null, c.x, c.y, c.z, SkarrnSounds.STOMP.get(), SoundSource.HOSTILE, 2.5f, 0.85f);
            sl.playSound(null, c.x, c.y, c.z, SkarrnSounds.CRACKLE.get(), SoundSource.HOSTILE, 1.5f, 0.8f);
        }
        if ((k = this.age - h - 1) >= 0 && k < 7 && this.fwd != null && (s0 = this.mob.level()) instanceof ServerLevel) {
            ServerLevel sl = (ServerLevel)s0;
            Vec3 p = SkarrnFx.surfaceBelow(sl, this.mob.position().add(this.fwd.scale(4.0 + (double)k)).add(0.0, 1.5, 0.0));
            SkarrnFx.debris(sl, p, 10, 0.3, 0.25);
            if (k % 2 == 0) {
                sl.playSound(null, p.x, p.y, p.z, SoundEvents.DEEPSLATE_BREAK, SoundSource.HOSTILE, 1.0f, 0.6f);
            }
            this.hitArc(p, 1.4, 180.0f, 8.0f, this.fwd.scale(0.6), 0.7, this.hit);
        }
        if (this.mob.action() != SkarrnAction.HOOF_STRIKE && this.age > h + 8) {
            this.setCooldown(80);
            return false;
        }
        return true;
    }
}

