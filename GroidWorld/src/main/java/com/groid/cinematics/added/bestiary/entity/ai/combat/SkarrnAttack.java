/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.util.Mth
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 */
package com.groid.cinematics.added.bestiary.entity.ai.combat;

import com.groid.cinematics.added.bestiary.entity.SkarrnEntity;
import com.groid.cinematics.added.bestiary.entity.ai.combat.Hits;
import java.util.Set;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public abstract class SkarrnAttack {
    protected final SkarrnEntity mob;
    private int cooldown;

    protected SkarrnAttack(SkarrnEntity mob) {
        this.mob = mob;
    }

    public final boolean ready() {
        return this.cooldown <= 0;
    }

    public final void coolDown() {
        if (this.cooldown > 0) {
            --this.cooldown;
        }
    }

    protected final void setCooldown(int ticks) {
        float f = this.mob.phase() == 1 ? 1.0f : (this.mob.phase() == 2 ? 0.75f : 0.55f);
        this.cooldown = (int)((float)ticks * f) + this.mob.getRandom().nextInt(20);
    }

    protected float yawTo(Vec3 p) {
        return (float)(Mth.atan2((double)(p.z - this.mob.getZ()), (double)(p.x - this.mob.getX())) * 57.2957763671875) - 90.0f;
    }

    protected float offAngle(Vec3 p) {
        return Math.abs(Mth.wrapDegrees((float)(this.yawTo(p) - this.mob.yBodyRot)));
    }

    protected void turnTo(Vec3 p, float rate) {
        float y = Mth.approachDegrees((float)this.mob.getYRot(), (float)this.yawTo(p), (float)rate);
        this.mob.setYRot(y);
        this.mob.yBodyRot = y;
        this.mob.yHeadRot = y;
    }

    protected Vec3 forward() {
        float r = this.mob.yBodyRot * ((float)Math.PI / 180);
        return new Vec3((double)(-Mth.sin((float)r)), 0.0, (double)Mth.cos((float)r));
    }

    protected Vec3 left() {
        float r = this.mob.yBodyRot * ((float)Math.PI / 180);
        return new Vec3((double)Mth.cos((float)r), 0.0, (double)Mth.sin((float)r));
    }

    protected int hitArc(Vec3 center, double radius, float halfAngle, float damage, Vec3 push, double lift, Set<Integer> already) {
        int n = 0;
        AABB box = new AABB(center, center).inflate(radius, 2.5, radius);
        for (LivingEntity e2 : this.mob.level().getEntitiesOfClass(LivingEntity.class, box, e -> e != this.mob && e.isAlive())) {
            Vec3 d;
            if (already != null && already.contains(e2.getId()) || (d = e2.position().subtract(center).multiply(1.0, 0.0, 1.0)).length() > radius + (double)(e2.getBbWidth() / 2.0f) || halfAngle < 180.0f && this.offAngle(e2.position()) > halfAngle) continue;
            if (this.hit(e2, this.mob.damageSources().mobAttack((LivingEntity)this.mob), damage, push, lift)) {
                ++n;
            }
            if (already == null) continue;
            already.add(e2.getId());
        }
        return n;
    }

    protected boolean hit(LivingEntity e, DamageSource src, float damage, Vec3 push, double lift) {
        return Hits.apply(e, src, damage, push, lift, false);
    }

    public abstract boolean canStart(LivingEntity var1, double var2);

    public float weight(LivingEntity target, double dist) {
        return 1.0f;
    }

    public abstract void start(LivingEntity var1);

    public abstract boolean tick(LivingEntity var1);

    public void abort() {
    }

    public abstract String name();
}

