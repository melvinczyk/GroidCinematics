package com.groid.cinematics.added.kotm.fx;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * GROID: a tornado: a funnel of the palette's light that drifts after the owner's target, sucks in and lifts whoever it catches, spins them round and
 * throws them out of its top; it tears up the ground it passes over (mobGriefing: debris only).
 * Synced: A = radius at its foot, B = height, C = drift speed.
 */
public class KotmVortexEntity extends KotmFxEntity {
    private float dps;
    private Vec3 heading = Vec3.ZERO;

    public KotmVortexEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    void set(float radius, float height, float speed, float dps) {
        entityData.set(A, radius);
        entityData.set(B, height);
        entityData.set(C, speed);
        this.dps = dps;
    }

    public float radius() {
        return a();
    }

    public float height() {
        return b();
    }

    /** 0..1: grows over its first second, fades over its last. */
    public float grow(float pt) {
        float t = tickCount + pt;
        return Math.min(1F, t / 20F) * Math.min(1F, (life() - t) / 15F);
    }

    @Override
    protected void serverTick() {
        LivingEntity t = owner instanceof Mob m ? m.getTarget() : null;
        if (t != null) {
            Vec3 want = new Vec3(t.getX() - getX(), 0, t.getZ() - getZ());
            if (want.lengthSqr() > 1) heading = heading.scale(0.9).add(want.normalize().scale(0.1));
        }
        double sp = c();
        Vec3 next = position().add(heading.x * sp + Math.sin(tickCount * 0.21) * 0.08, 0, heading.z * sp + Math.cos(tickCount * 0.17) * 0.08);
        setPos(next.x, KotmFx.groundY(level(), next.x, getY(), next.z), next.z);
        float r = radius() * grow(0) * 1.6F;
        for (LivingEntity v : level().getEntitiesOfClass(LivingEntity.class, new AABB(position(), position()).inflate(r + 2, height(), r + 2), KotmFx.foe(owner))) {
            Vec3 d = new Vec3(getX() - v.getX(), 0, getZ() - v.getZ());
            double dist = d.length();
            if (dist > r + 2 || v.getY() > getY() + height()) continue;
            Vec3 tangent = new Vec3(-d.z, 0, d.x).normalize().scale(0.45);
            Vec3 in = dist > 0.5 ? d.normalize().scale(0.18) : Vec3.ZERO;
            double lift = v.getY() < getY() + height() * 0.8 ? 0.32 : 0.9;
            v.setDeltaMovement(tangent.add(in).add(0, lift, 0));
            v.hurtMarked = true;
            v.fallDistance = 0;
            if (tickCount % 10 == 0 && owner != null) KotmFx.hit(owner, v, dps / 2F, true);
        }
        if (tickCount % 3 == 0 && KotmFx.griefing(level())) {
            double a = random.nextDouble() * Math.PI * 2;
            Vec3 at = position().add(Math.cos(a) * r * 0.8, 0.5, Math.sin(a) * r * 0.8);
            KotmFx.debris((ServerLevel) level(), at, KotmFx.ground(level(), at), new Vec3(-Math.sin(a) * 0.4, 0.7 + random.nextDouble() * 0.4, Math.cos(a) * 0.4));
        }
        if (tickCount % 20 == 1) level().playSound(null, getX(), getY(), getZ(), SoundEvents.ELYTRA_FLYING, SoundSource.HOSTILE, 3F, 0.4F);
    }
}
