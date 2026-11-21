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
import com.groid.cinematics.added.bestiary.entity.SkarrnEntity;
import com.groid.cinematics.added.bestiary.entity.ai.combat.Hits;
import com.groid.cinematics.added.bestiary.fx.SkarrnFx;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class EscapingLightning {
    private static final int WARN = 22;
    private static final double RADIUS = 2.3;
    private final SkarrnEntity mob;
    private int timer = 60;
    private Vec3 spot;
    private int strikeIn = -1;

    public EscapingLightning(SkarrnEntity mob) {
        this.mob = mob;
    }

    public void tick(LivingEntity target) {
        Vec3 want;
        Level level;
        if (this.mob.phase() < 2 || this.mob.broken() == 0 || !((level = this.mob.level()) instanceof ServerLevel)) {
            return;
        }
        ServerLevel sl = (ServerLevel)level;
        if (this.strikeIn > 0 && --this.strikeIn == 0) {
            this.strike(sl);
        }
        if (--this.timer > 0 || this.strikeIn > 0) {
            return;
        }
        int n = this.timer = this.mob.phase() == 2 ? 80 + this.mob.getRandom().nextInt(70) : 45 + this.mob.getRandom().nextInt(45);
        if (target != null && this.mob.getRandom().nextBoolean()) {
            want = target.position().add(target.getDeltaMovement().multiply(10.0, 0.0, 10.0)).add(this.mob.getRandom().nextGaussian() * 2.0, 0.0, this.mob.getRandom().nextGaussian() * 2.0);
        } else {
            double a = this.mob.getRandom().nextDouble() * Math.PI * 2.0;
            double r = 5.0 + this.mob.getRandom().nextDouble() * 11.0;
            want = this.mob.position().add(Math.cos(a) * r, 0.0, Math.sin(a) * r);
        }
        Vec3 p = this.mob.claimStrike(SkarrnFx.surfaceBelow(sl, want.add(0.0, 2.0, 0.0)), 2.3, 22);
        if (p == null) {
            return;
        }
        this.spot = SkarrnFx.surfaceBelow(sl, p.add(0.0, 2.0, 0.0));
        this.strikeIn = 22;
        SkarrnFx.warn(sl, this.spot, 2.3f, 22, sl.random);
    }

    private void strike(ServerLevel sl) {
        Vec3 stump = this.mob.mouth(1.2, 4.3);
        SkarrnFx.bolt(sl, stump, this.spot, sl.random, (Entity)this.mob, 1.0f, true);
        SkarrnFx.impact(sl, this.spot, 2.3f, sl.random);
        sl.playSound(null, this.spot.x, this.spot.y, this.spot.z, SkarrnSounds.THUNDER.get(), SoundSource.HOSTILE, 3.0f, 1.1f);
        for (LivingEntity e2 : sl.getEntitiesOfClass(LivingEntity.class, new AABB(this.spot, this.spot).inflate(2.3, 2.5, 2.3), e -> e != this.mob && e.isAlive())) {
            Vec3 d = e2.position().subtract(this.spot).multiply(1.0, 0.0, 1.0);
            if (d.length() > 2.3 + (double)(e2.getBbWidth() / 2.0f)) continue;
            Vec3 out = d.lengthSqr() < 1.0E-4 ? Vec3.ZERO : d.normalize().scale(0.5);
            Hits.apply(e2, Hits.lightning((Entity)this.mob, stump), 8.0f, out, 0.4, false);
        }
    }
}

