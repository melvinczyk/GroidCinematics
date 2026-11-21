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
import com.groid.cinematics.added.bestiary.entity.ai.combat.LightningSpearAttack;
import com.groid.cinematics.added.bestiary.entity.ai.combat.SkarrnAttack;
import com.groid.cinematics.added.bestiary.fx.SkarrnFx;
import java.util.Arrays;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class AntlerBoltAttack
extends SkarrnAttack {
    private static final int WARN = 18;
    private static final int GAP = 8;
    private static final int BOLTS = 3;
    private final Vec3[] spots = new Vec3[3];
    private int age;

    public AntlerBoltAttack(SkarrnEntity mob) {
        super(mob);
    }

    @Override
    public String name() {
        return "bolt";
    }

    @Override
    public boolean canStart(LivingEntity target, double dist) {
        return dist > 7.0 && dist < 32.0 && this.mob.hasLineOfSight((Entity)target) && !this.mob.strikesPending() && !LightningSpearAttack.spearsOut(this.mob);
    }

    @Override
    public float weight(LivingEntity target, double dist) {
        return 1.6f;
    }

    @Override
    public void start(LivingEntity target) {
        this.age = 0;
        Arrays.fill(this.spots, null);
        this.mob.startAction(SkarrnAction.CAST, 0);
        this.mob.level().playSound(null, this.mob.getX(), this.mob.getY() + 4.0, this.mob.getZ(), SkarrnSounds.CHARGE_UP.get(), SoundSource.HOSTILE, 2.5f, 1.0f);
    }

    @Override
    public boolean tick(LivingEntity target) {
        ++this.age;
        Level level = this.mob.level();
        if (!(level instanceof ServerLevel)) {
            return false;
        }
        ServerLevel sl = (ServerLevel)level;
        if (this.age < 22) {
            this.turnTo(target.position(), 4.0f);
        }
        Vec3 tip = this.mob.mouth(1.6, 4.8);
        for (int i = 0; i < 3; ++i) {
            int strike = 22 + i * 8;
            if (this.age == strike - 18) {
                Vec3 lead = target.getDeltaMovement().multiply(1.0, 0.0, 1.0).scale(i == 0 ? 0.0 : (double)(10 + 6 * i));
                Vec3 want = SkarrnFx.surfaceBelow(sl, target.position().add(lead).add(0.0, 1.0, 0.0));
                Vec3 p = this.mob.claimStrike(want, 1.8, 18);
                if (p == null) continue;
                this.spots[i] = SkarrnFx.surfaceBelow(sl, p.add(0.0, 2.0, 0.0));
                SkarrnFx.warn(sl, this.spots[i], 1.8f, 18, sl.random);
            }
            if (this.spots[i] == null || this.age != strike) continue;
            this.strike(sl, tip, this.spots[i]);
        }
        if (this.mob.action() != SkarrnAction.CAST && this.age > 38) {
            this.setCooldown(180);
            return false;
        }
        return true;
    }

    private void strike(ServerLevel sl, Vec3 from, Vec3 at) {
        SkarrnFx.bolt(sl, from, at, sl.random, (Entity)this.mob);
        SkarrnFx.impact(sl, at, 1.8f, sl.random);
        sl.playSound(null, at.x, at.y, at.z, SkarrnSounds.THUNDER.get(), SoundSource.HOSTILE, 3.0f, 0.95f + 0.1f * sl.random.nextFloat());
        AABB box = new AABB(at, at).inflate(2.0, 2.5, 2.0);
        for (LivingEntity e2 : sl.getEntitiesOfClass(LivingEntity.class, box, e -> e != this.mob && e.isAlive())) {
            if (e2.position().subtract(at).horizontalDistance() > 2.0 + (double)(e2.getBbWidth() / 2.0f)) continue;
            Vec3 out = e2.position().subtract(at).multiply(1.0, 0.0, 1.0);
            out = out.lengthSqr() < 1.0E-4 ? Vec3.ZERO : out.normalize().scale(0.4);
            Hits.apply(e2, Hits.lightning((Entity)this.mob, this.mob.position()), 10.0f, out, 0.4, false);
        }
    }
}

