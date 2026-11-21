package com.groid.cinematics.added.abyssal.entity.ai.module.epic;

import com.groid.cinematics.added.abyssal.entity.ai.AbyssalEffects;
import com.groid.cinematics.added.abyssal.entity.custom.TideSourcerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.SpectralArrow;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class ArmoryOfTrench {
    public static void handle(TideSourcerEntity boss, ServerLevel sl) {
        Vec3 p;
        double radius;
        double angle;
        int i;
        Vec3 center;
        Vec3 right;
        Vec3 lookDir;
        LivingEntity target = boss.getTarget();
        if (boss.attackTick == 1) {
            boss.playSound(SoundEvents.ELDER_GUARDIAN_CURSE, 3.0f, 0.5f);
            boss.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 130, 0, false, false, false));
        }
        if (boss.attackTick > 10 && boss.attackTick < 130) {
            boss.setDeltaMovement(0.0, 0.0, 0.0);
            boss.hasImpulse = true;
            lookDir = boss.getLookAngle().normalize();
            right = lookDir.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
            center = boss.position().add(0.0, 2.5, 0.0).subtract(lookDir.scale(2.5));
            if (boss.attackTick % 8 == 2) {
                AbyssalEffects.spawnRangedCharge(sl, center, lookDir, 10.0);
            }
            for (i = 0; i < 8; ++i) {
                angle = sl.random.nextDouble() * Math.PI;
                radius = 2.0 + sl.random.nextDouble() * 5.0;
                p = center.add(right.scale(Math.cos(angle) * radius)).add(0.0, Math.sin(angle) * radius, 0.0);
                AbyssalEffects.spawnCharge(sl, p, 0.0, 0.0);
            }
        }
        if (boss.attackTick >= 40 && boss.attackTick <= 100 && boss.attackTick % 4 == 0 && target != null) {
            ArmoryOfTrench.fireTreasureWeapon(boss, target, sl, false);
        }
        if (boss.attackTick == 110 && target != null) {
            boss.playSound(SoundEvents.SOUL_ESCAPE, 4.0f, 1.0f);
            lookDir = boss.getLookAngle().normalize();
            right = lookDir.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
            center = boss.position().add(0.0, 2.5, 0.0).subtract(lookDir.scale(2.5));
            for (i = 0; i < 40; ++i) {
                angle = sl.random.nextDouble() * Math.PI;
                radius = 2.0 + sl.random.nextDouble() * 5.0;
                p = center.add(right.scale(Math.cos(angle) * radius)).add(0.0, Math.sin(angle) * radius, 0.0);
                AbyssalEffects.spawnFearBurst(sl, p, 0.0, 0.0);
            }
        }
        if (boss.attackTick == 120 && target != null) {
            for (int i2 = 0; i2 < 20; ++i2) {
                ArmoryOfTrench.fireTreasureWeapon(boss, target, sl, true);
            }
            boss.armoryActiveTick = 800;
        }
        if (boss.attackTick >= 140) {
            boss.removeEffect(MobEffects.LEVITATION);
            boss.resetAttack();
        }
    }

    private static void fireTreasureWeapon(TideSourcerEntity boss, LivingEntity target, ServerLevel sl, boolean isVolley) {
        net.minecraft.world.entity.projectile.AbstractArrow weapon;
        Vec3 lookDir = boss.getLookAngle().normalize();
        Vec3 right = lookDir.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
        double spawnAngle = sl.random.nextDouble() * Math.PI;
        double spawnRadius = 3.0 + sl.random.nextDouble() * 6.0;
        Vec3 spawnPos = boss.position().add(0.0, 3.5, 0.0).subtract(lookDir.scale(2.0)).add(right.scale(Math.cos(spawnAngle) * spawnRadius)).add(0.0, Math.sin(spawnAngle) * spawnRadius, 0.0);
        Vec3 targetPos = target.position().add(0.0, (double)target.getBbHeight() / 2.0, 0.0);
        Vec3 targetVel = target.getDeltaMovement();
        targetPos = targetPos.add(targetVel.scale(8.0));
        Vec3 shootDir = targetPos.subtract(spawnPos).normalize();
        if (isVolley) {
            shootDir = shootDir.add((sl.random.nextDouble() - 0.5) * 0.4, (sl.random.nextDouble() - 0.5) * 0.4, (sl.random.nextDouble() - 0.5) * 0.4).normalize();
        }
        AbyssalEffects.spawnImpact(sl, spawnPos, 0.2, 0.2);
        float rand = sl.random.nextFloat();
        if (rand < 0.3f) {
            boss.playSound(SoundEvents.WITHER_SHOOT, 2.0f, 0.8f + sl.random.nextFloat() * 0.4f);
            weapon = new ThrownTrident(EntityType.TRIDENT, (Level)sl);
            weapon.setBaseDamage(12.0);
        } else if (rand < 0.7f) {
            boss.playSound(SoundEvents.SKELETON_SHOOT, 2.0f, 0.5f + sl.random.nextFloat() * 0.5f);
            weapon = new SpectralArrow(EntityType.SPECTRAL_ARROW, (Level)sl);
            weapon.setBaseDamage(11.0);
        } else {
            boss.playSound(SoundEvents.CROSSBOW_SHOOT, 2.0f, 0.8f + sl.random.nextFloat() * 0.4f);
            weapon = new Arrow(EntityType.ARROW, (Level)sl);
            weapon.setBaseDamage(14.0);
        }
        weapon.setOwner((Entity)boss);
        weapon.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
        weapon.setDeltaMovement(shootDir.scale(3.5));
        weapon.pickup = AbstractArrow.Pickup.DISALLOWED;
        sl.addFreshEntity((Entity)weapon);
        boss.activeArmoryWeapons.add((AbstractArrow)weapon);
    }
}

