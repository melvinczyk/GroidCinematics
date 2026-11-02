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

public class SunkenTitanAttack2 {
    public static void handle(TideSourcerEntity boss, ServerLevel sl) {
        if (boss.attackVariant == 1) {
            Vec3 horizontal;
            Vec3 delta;
            LivingEntity target;
            if (boss.attackTick == 15 && (target = boss.getTarget()) != null) {
                delta = target.position().subtract(boss.position());
                horizontal = new Vec3(delta.x, 0.0, delta.z);
                if (horizontal.lengthSqr() < 1.0E-4) {
                    horizontal = boss.getLookAngle().multiply(1.0, 0.0, 1.0);
                }
                Vec3 dash = horizontal.normalize();
                double horizontalDistance = Math.max(1.0, horizontal.length());
                double horizontalSpeed = Math.min(1.9, 0.95 + horizontalDistance * 0.08);
                double verticalBoost = 0.42 + Math.min(0.26, horizontalDistance * 0.02) + Math.max(0.0, Math.min(0.18, delta.y * 0.05));
                boss.setDeltaMovement(dash.x * horizontalSpeed, verticalBoost, dash.z * horizontalSpeed);
                boss.hasImpulse = true;
                boss.playSound(SoundEvents.PHANTOM_SWOOP, 1.2f, 0.7f);
            }
            if (boss.attackTick > 15 && boss.attackTick < 30 && (target = boss.getTarget()) != null && !boss.onGround()) {
                delta = target.position().subtract(boss.position());
                horizontal = new Vec3(delta.x, 0.0, delta.z);
                if (horizontal.lengthSqr() > 1.0E-4) {
                    Vec3 desired = horizontal.normalize();
                    Vec3 current = boss.getDeltaMovement();
                    boss.setDeltaMovement(current.x * 0.86 + desired.x * 0.16, current.y, current.z * 0.86 + desired.z * 0.16);
                    boss.hasImpulse = true;
                }
            }
            if (boss.attackTick >= 26 && boss.attackTick < 35 && boss.attackTick % 3 == 2) {
                AbyssalEffects.spawnGroundCrackTelegraph(sl, boss.position().add(0.0, 0.05, 0.0), 4.0, boss.attackTick - 26, 9);
            }
            if (boss.attackTick == 35) {
                AABB hitBox = boss.getBoundingBox().inflate(4.0, 0.5, 4.0).move(0.0, -0.5, 0.0);
                List<LivingEntity> targets = sl.getEntitiesOfClass(LivingEntity.class, hitBox, e -> e != boss && e.isAlive());
                for (LivingEntity e2 : targets) {
                    if (!(e2.distanceToSqr(boss.getX(), e2.getY(), boss.getZ()) <= 16.0)) continue;
                    e2.hurt(boss.damageSources().mobAttack((LivingEntity)boss), AbyssalConfig.scaledDamage(22.0f));
                    e2.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 0, false, false, false));
                    e2.setDeltaMovement(e2.getDeltaMovement().add(0.0, 0.6, 0.0));
                    e2.hasImpulse = true;
                }
                boss.playSound(SoundEvents.WARDEN_ATTACK_IMPACT, 2.0f, 0.8f);
                boss.playSound(SoundEvents.GENERIC_EXPLODE, 1.3f, 0.72f);
                for (int i = 0; i < 360; i += 15) {
                    double rad = Math.toRadians(i);
                    double px = boss.getX() + Math.cos(rad) * 3.5;
                    double pz = boss.getZ() + Math.sin(rad) * 3.5;
                    AbyssalEffects.spawnRiftPillar(sl, px, boss.getY() + 0.2, pz);
                }
                AbyssalEffects.spawnImpact(sl, boss.position().add(0.0, 0.1, 0.0), 1.0, 0.3);
                AbyssalEffects.spawnAftershock(sl, boss.position().add(0.0, 0.05, 0.0), 5.2);
            }
            if (boss.attackTick >= 60) {
                boss.resetAttack();
            }
        } else if (boss.attackVariant == 2) {
            if (boss.attackTick == 15) {
                LivingEntity target = boss.getTarget();
                if (target != null) {
                    boss.geyserX = target.getX();
                    boss.geyserY = target.getY();
                    boss.geyserZ = target.getZ();
                } else {
                    boss.geyserX = boss.getX();
                    boss.geyserY = boss.getY();
                    boss.geyserZ = boss.getZ();
                }
                boss.setDeltaMovement(0.0, 1.0, 0.0);
                boss.hasImpulse = true;
                boss.playSound(SoundEvents.WITHER_SPAWN, 1.5f, 1.1f);
            }
            if (boss.attackTick >= 15 && boss.attackTick < 35) {
                AbyssalEffects.spawnInfectionCloud(sl, new Vec3(boss.geyserX, boss.geyserY + 0.5, boss.geyserZ), 1.0, 0.3);
                if (boss.attackTick % 4 == 1) {
                    AbyssalEffects.spawnGroundCrackTelegraph(sl, new Vec3(boss.geyserX, boss.geyserY + 0.05, boss.geyserZ), 2.8, boss.attackTick - 15, 20);
                }
            }
            if (boss.attackTick == 35) {
                boss.playSound(SoundEvents.WARDEN_ATTACK_IMPACT, 2.0f, 0.8f);
                boss.playSound(SoundEvents.SOUL_ESCAPE, 2.0f, 0.5f);
                boss.playSound(SoundEvents.GENERIC_EXPLODE, 1.5f, 0.68f);
                for (int h = 0; h <= 6; ++h) {
                    AbyssalEffects.spawnRiftPillar(sl, boss.geyserX, boss.geyserY + (double)h * 0.8, boss.geyserZ);
                }
                AbyssalEffects.spawnImpact(sl, new Vec3(boss.geyserX, boss.geyserY + 0.5, boss.geyserZ), 1.5, 3.0);
                AABB hitBox = new AABB(boss.geyserX - 2.5, boss.geyserY - 1.0, boss.geyserZ - 2.5, boss.geyserX + 2.5, boss.geyserY + 4.0, boss.geyserZ + 2.5);
                List<LivingEntity> targets = sl.getEntitiesOfClass(LivingEntity.class, hitBox, e -> e != boss && e.isAlive());
                for (LivingEntity e3 : targets) {
                    e3.hurt(boss.damageSources().mobAttack((LivingEntity)boss), AbyssalConfig.scaledDamage(18.0f));
                    e3.setDeltaMovement(e3.getDeltaMovement().add(0.0, 1.2, 0.0));
                    e3.hasImpulse = true;
                }
            }
            if (boss.attackTick >= 60) {
                boss.resetAttack();
            }
        } else if (boss.attackVariant == 3) {
            if (boss.attackTick == 10) {
                LivingEntity target = boss.getTarget();
                if (target != null) {
                    boss.geyserX = target.getX();
                    boss.geyserY = target.getY();
                    boss.geyserZ = target.getZ();
                }
                boss.playSound(SoundEvents.WITHER_SPAWN, 3.0f, 0.8f);
                boss.setDeltaMovement(0.0, 3.5, 0.0);
                boss.hasImpulse = true;
            }
            if (boss.attackTick >= 10 && boss.attackTick < 50) {
                AbyssalEffects.spawnInfectionCloud(sl, new Vec3(boss.geyserX, boss.geyserY + 0.2, boss.geyserZ), 3.0, 0.2);
                AbyssalEffects.spawnCharge(sl, new Vec3(boss.geyserX, boss.geyserY + 0.2, boss.geyserZ), 3.0, 0.2);
                if (boss.attackTick % 5 == 0) {
                    AbyssalEffects.spawnGroundCrackTelegraph(sl, new Vec3(boss.geyserX, boss.geyserY + 0.05, boss.geyserZ), 9.5, boss.attackTick - 10, 40);
                }
            }
            if (boss.attackTick == 50) {
                boss.teleportTo(boss.geyserX, boss.geyserY + 0.5, boss.geyserZ);
                boss.playSound(SoundEvents.WARDEN_SONIC_BOOM, 4.0f, 0.8f);
                boss.playSound(SoundEvents.GENERIC_EXPLODE, 2.0f, 0.62f);
                for (int i = 0; i < 360; i += 5) {
                    double rad = Math.toRadians(i);
                    double px = boss.getX() + Math.cos(rad) * 10.0;
                    double pz = boss.getZ() + Math.sin(rad) * 10.0;
                    AbyssalEffects.spawnFearBurst(sl, new Vec3(px, boss.getY() + 0.5, pz), 0.5, 2.0);
                }
                AbyssalEffects.spawnImpact(sl, boss.position().add(0.0, 1.0, 0.0), 2.0, 1.0);
                AbyssalEffects.spawnAftershock(sl, boss.position().add(0.0, 0.05, 0.0), 10.0);
                AABB hitBox = boss.getBoundingBox().inflate(10.0);
                List<LivingEntity> targets = sl.getEntitiesOfClass(LivingEntity.class, hitBox, e -> e != boss && e.isAlive());
                for (LivingEntity e4 : targets) {
                    double dist = Math.sqrt(e4.distanceToSqr((Entity)boss));
                    float damage = (float)(36.0 - dist);
                    if (!(damage > 0.0f)) continue;
                    e4.hurt(boss.damageSources().mobAttack((LivingEntity)boss), AbyssalConfig.scaledDamage(damage));
                    e4.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 1, false, false, false));
                    Vec3 push = e4.position().subtract(boss.position()).normalize().scale(1.5);
                    e4.setDeltaMovement(push.x, 0.8, push.z);
                    e4.hasImpulse = true;
                }
            }
            if (boss.attackTick >= 70) {
                boss.resetAttack();
            }
        }
    }
}

