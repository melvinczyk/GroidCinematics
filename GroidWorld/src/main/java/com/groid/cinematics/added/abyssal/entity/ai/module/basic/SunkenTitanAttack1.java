package com.groid.cinematics.added.abyssal.entity.ai.module.basic;

import com.groid.cinematics.added.abyssal.config.AbyssalConfig;
import com.groid.cinematics.added.abyssal.entity.ai.AbyssalEffects;
import com.groid.cinematics.added.abyssal.entity.custom.TideSourcerEntity;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class SunkenTitanAttack1 {
    public static void handle(TideSourcerEntity boss, ServerLevel sl) {
        if (boss.attackVariant == 1) {
            if (boss.attackTick >= 6 && boss.attackTick < 15 && boss.attackTick % 3 == 0) {
                AbyssalEffects.spawnMeleeTelegraph(sl, boss.position(), boss.getLookAngle(), 2.7, 1.0);
            }
            if (boss.attackTick == 15) {
                SunkenTitanAttack1.performPreciseStrike(boss, 3.0, 0.5, true);
                boss.playSound(SoundEvents.WARDEN_ATTACK_IMPACT, 1.2f, 0.8f);
                Vec3 lookDir = boss.getLookAngle().normalize().scale(1.5);
                AbyssalEffects.spawnImpact(sl, boss.position().add(lookDir).add(0.0, 1.0, 0.0), 1.0, 0.5);
            }
            if (boss.attackTick >= 30) {
                boss.resetAttack();
            }
        } else if (boss.attackVariant == 2) {
            if (boss.attackTick >= 4 && boss.attackTick < 30 && boss.attackTick % 5 == 4) {
                AbyssalEffects.spawnMeleeTelegraph(sl, boss.position(), boss.getLookAngle(), 3.6, 1.45);
            }
            if (boss.attackTick >= 10 && boss.attackTick <= 30 && boss.attackTick % 5 == 0) {
                SunkenTitanAttack1.performPreciseStrike(boss, 4.5, 0.2, false);
                boss.playSound(SoundEvents.WITHER_SHOOT, 1.4f, 0.9f + sl.random.nextFloat() * 0.25f);
                boss.playSound(SoundEvents.WARDEN_ATTACK_IMPACT, 1.1f, 1.0f);
                Vec3 lookDir = boss.getLookAngle().normalize();
                boss.setDeltaMovement(lookDir.x * 0.4, boss.getDeltaMovement().y, lookDir.z * 0.4);
                boss.hasImpulse = true;
                Vec3 particlePos = boss.position().add(lookDir.scale(2.0)).add(0.0, 1.0, 0.0);
                AbyssalEffects.spawnFearBurst(sl, particlePos, 0.8, 0.5);
            }
            if (boss.attackTick >= 45) {
                boss.resetAttack();
            }
        } else if (boss.attackVariant == 3) {
            LivingEntity target = boss.getTarget();
            if (boss.attackTick == 10) {
                boss.playSound(SoundEvents.ELDER_GUARDIAN_CURSE, 2.0f, 0.7f);
            }
            if (boss.attackTick >= 10 && boss.attackTick < 30) {
                AbyssalEffects.spawnCharge(sl, boss.position().add(0.0, 3.0, 0.0), 2.0, 0.5);
                LivingEntity targetForCharge = boss.getTarget();
                if (targetForCharge != null && boss.attackTick % 4 == 0) {
                    Vec3 startPos = boss.position().add(0.0, 3.0, 0.0);
                    Vec3 dir = targetForCharge.position().add(0.0, (double)targetForCharge.getBbHeight() / 2.0, 0.0).subtract(startPos).normalize();
                    AbyssalEffects.spawnRangedCharge(sl, startPos, dir, 12.0);
                }
            }
            if (boss.attackTick >= 30 && boss.attackTick <= 50 && boss.attackTick % 5 == 0 && target != null) {
                boss.playSound(SoundEvents.WARDEN_SONIC_BOOM, 2.0f, 1.1f);
                Vec3 startPos = boss.position().add(0.0, 3.0, 0.0);
                Vec3 dir = target.position().add(0.0, (double)target.getBbHeight() / 2.0, 0.0).subtract(startPos).normalize();
                AbyssalEffects.spawnBeam(sl, startPos, dir, 25, 1.0);
                for (int i = 1; i <= 25; ++i) {
                    Vec3 path = startPos.add(dir.scale((double)i));
                    AABB hitBox = new AABB(path.x - 0.5, path.y - 0.5, path.z - 0.5, path.x + 0.5, path.y + 0.5, path.z + 0.5);
                    List<LivingEntity> hits = sl.getEntitiesOfClass(LivingEntity.class, hitBox, e -> e != boss && e.isAlive());
                    for (LivingEntity e2 : hits) {
                        e2.hurt(boss.damageSources().magic(), AbyssalConfig.scaledDamage(12.0f));
                        e2.addEffect(new MobEffectInstance(MobEffects.WITHER, 40, 0, false, false, false));
                    }
                }
            }
            if (boss.attackTick >= 70) {
                boss.resetAttack();
            }
        }
    }

    private static void performPreciseStrike(TideSourcerEntity boss, double reach, double arcThreshold, boolean useDefaultDamage) {
        Vec3 lookDir = boss.getLookAngle().normalize();
        Vec3 bossPos = boss.position();
        AABB hitBox = boss.getBoundingBox().inflate(reach);
        List<LivingEntity> hitTargets = boss.level().getEntitiesOfClass(LivingEntity.class, hitBox, entity -> {
            if (entity == boss || !entity.isAlive()) {
                return false;
            }
            Vec3 dirToTarget = entity.position().subtract(bossPos).normalize();
            return dirToTarget.dot(lookDir) > arcThreshold;
        });
        for (LivingEntity hitTarget : hitTargets) {
            if (useDefaultDamage) {
                boss.doHurtTarget((Entity)hitTarget);
                continue;
            }
            hitTarget.hurt(boss.damageSources().mobAttack((LivingEntity)boss), AbyssalConfig.scaledDamage(8.0f));
        }
    }
}

