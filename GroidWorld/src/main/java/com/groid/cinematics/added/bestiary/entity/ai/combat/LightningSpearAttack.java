/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.sounds.SoundSource
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.phys.Vec3
 */
package com.groid.cinematics.added.bestiary.entity.ai.combat;

import com.groid.cinematics.added.bestiary.SkarrnMod;
import com.groid.cinematics.added.bestiary.SkarrnSounds;
import com.groid.cinematics.added.bestiary.entity.LightningSpearEntity;
import com.groid.cinematics.added.bestiary.entity.SkarrnAction;
import com.groid.cinematics.added.bestiary.entity.SkarrnEntity;
import com.groid.cinematics.added.bestiary.entity.ai.combat.SkarrnAttack;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class LightningSpearAttack
extends SkarrnAttack {
    private static final int FIRST = 30;
    private static final int GAP_MIN = 9;
    private static final int GAP_VAR = 5;
    private int age;
    private int count;

    public LightningSpearAttack(SkarrnEntity mob) {
        super(mob);
    }

    @Override
    public String name() {
        return "spears";
    }

    @Override
    public boolean canStart(LivingEntity target, double dist) {
        return dist > 5.0 && dist < 36.0 && this.mob.hasLineOfSight((Entity)target) && !LightningSpearAttack.spearsOut(this.mob);
    }

    @Override
    public float weight(LivingEntity target, double dist) {
        return dist > 10.0 ? 1.6f : 0.9f;
    }

    static boolean spearsOut(SkarrnEntity mob) {
        return !mob.level().getEntitiesOfClass(LightningSpearEntity.class, mob.getBoundingBox().inflate(48.0)).isEmpty();
    }

    @Override
    public void start(LivingEntity target) {
        this.age = 0;
        this.count = 1 + this.mob.phase() + this.mob.getRandom().nextInt(2);
        this.mob.startAction(SkarrnAction.FLING, 0);
        this.mob.level().playSound(null, this.mob.getX(), this.mob.getY() + 4.0, this.mob.getZ(), SkarrnSounds.CHARGE_UP.get(), SoundSource.HOSTILE, 2.0f, 1.3f);
    }

    @Override
    public boolean tick(LivingEntity target) {
        ++this.age;
        if (this.age < 8) {
            this.turnTo(target.position(), 4.0f);
        }
        if (this.age == 11) {
            this.spawn(target);
        }
        if (this.mob.action() != SkarrnAction.FLING && this.age > 11) {
            this.setCooldown(220);
            return false;
        }
        return true;
    }

    private void spawn(LivingEntity target) {
        int i;
        RandomSource rnd = this.mob.getRandom();
        int[] order = new int[this.count];
        for (i = 0; i < this.count; ++i) {
            order[i] = i;
        }
        for (i = this.count - 1; i > 0; --i) {
            int j = rnd.nextInt(i + 1);
            int t = order[i];
            order[i] = order[j];
            order[j] = t;
        }
        Vec3 fwd = this.forward();
        Vec3 left = this.left();
        int launch = 30;
        int[] launchAt = new int[this.count];
        for (int k = 0; k < this.count; ++k) {
            launchAt[order[k]] = launch;
            launch += 9 + rnd.nextInt(5);
        }
        for (int i2 = 0; i2 < this.count; ++i2) {
            double u = this.count == 1 ? 0.0 : (double)i2 / (double)(this.count - 1) * 2.0 - 1.0;
            Vec3 offset = left.scale(u * (1.6 + 0.5 * (double)this.count)).add(fwd.scale(-0.6 + 0.4 * (1.0 - Math.abs(u)))).add(0.0, 5.4 + 1.2 * (1.0 - u * u) + rnd.nextDouble() * 0.5, 0.0);
            Vec3 tip = this.mob.mouth(1.3, 4.6).add(left.scale(u >= 0.0 ? 1.1 : -1.1));
            LightningSpearEntity sp = (LightningSpearEntity)SkarrnMod.LIGHTNING_SPEAR.get().create(this.mob.level());
            if (sp == null) continue;
            sp.moveTo(tip.x, tip.y, tip.z);
            sp.setup(this.mob, target, offset, launchAt[i2]);
            this.mob.level().addFreshEntity((Entity)sp);
        }
        this.mob.level().playSound(null, this.mob.getX(), this.mob.getY() + 5.0, this.mob.getZ(), SkarrnSounds.SPEAR_FORM.get(), SoundSource.HOSTILE, 2.2f, 1.0f);
    }
}

