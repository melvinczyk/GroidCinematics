package com.groid.cinematics.added.abyssal.entity.ai.module.movement;

import com.groid.cinematics.added.abyssal.entity.ai.AbyssalEffects;
import com.groid.cinematics.added.abyssal.entity.custom.TideSourcerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class SunkenTitanDash {
    public static void handle(TideSourcerEntity boss, ServerLevel sl) {
        if (boss.attackTick == 1) {
            boss.playSound(SoundEvents.PHANTOM_SWOOP, 1.2f, 1.2f);
            LivingEntity target = boss.getTarget();
            Vec3 dashVec = SunkenTitanDash.chooseDashVector(boss, target, sl);
            boss.setDeltaMovement(dashVec);
            boss.hasImpulse = true;
        }
        if (boss.attackTick >= 1 && boss.attackTick <= 8) {
            AbyssalEffects.spawnInfectionCloud(sl, boss.position().add(0.0, 1.0, 0.0), 0.3, 0.5);
            AbyssalEffects.spawnFearBurst(sl, boss.position().add(0.0, 0.2, 0.0), 0.5, 0.2);
        }
        if (boss.attackTick >= 10) {
            boss.resetAttack();
        }
    }

    private static Vec3 chooseDashVector(TideSourcerEntity boss, LivingEntity target, ServerLevel sl) {
        if (target == null) {
            Vec3 fallback = boss.getLookAngle().multiply(1.0, 0.0, 1.0);
            if (fallback.lengthSqr() < 1.0E-4) {
                fallback = new Vec3(1.0, 0.0, 0.0);
            }
            return fallback.normalize().scale(1.5).add(0.0, 0.2, 0.0);
        }
        Vec3 toTarget = target.position().subtract(boss.position()).multiply(1.0, 0.0, 1.0);
        if (toTarget.lengthSqr() < 1.0E-4) {
            toTarget = boss.getLookAngle().multiply(1.0, 0.0, 1.0);
        }
        if (toTarget.lengthSqr() < 1.0E-4) {
            toTarget = new Vec3(1.0, 0.0, 0.0);
        }
        Vec3 forward = toTarget.normalize();
        Vec3 side = new Vec3(-forward.z, 0.0, forward.x);
        double sideBias = sl.random.nextBoolean() ? 1.0 : -1.0;
        boolean disengage = boss.distanceToSqr((Entity)target) < 20.25;
        Vec3 dash = disengage ? forward.scale(-1.15).add(side.scale(sideBias * 1.05)) : forward.scale(1.65).add(side.scale(sideBias * 0.55));
        return dash.normalize().scale(1.85).add(0.0, 0.22, 0.0);
    }
}

