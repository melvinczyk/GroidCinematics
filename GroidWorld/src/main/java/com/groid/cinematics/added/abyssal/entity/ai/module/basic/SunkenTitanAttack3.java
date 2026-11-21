package com.groid.cinematics.added.abyssal.entity.ai.module.basic;

import com.groid.cinematics.added.abyssal.config.AbyssalConfig;
import com.groid.cinematics.added.abyssal.entity.ai.AbyssalEffects;
import com.groid.cinematics.added.abyssal.entity.ai.module.SkillCastHelper;
import com.groid.cinematics.added.abyssal.entity.custom.TideSourcerEntity;
import java.util.List;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class SunkenTitanAttack3 {
    public static void handle(TideSourcerEntity boss, ServerLevel sl) {
        if (boss.attackVariant == 1) {
            if (boss.attackTick >= 15 && boss.attackTick <= 70) {
                if (boss.attackTick % 2 == 0) {
                    for (int i = 0; i < 8; ++i) {
                        double angle = sl.random.nextDouble() * 2.0 * Math.PI;
                        double radius = 1.0 + sl.random.nextDouble() * 11.0;
                        double px = boss.getX() + Math.cos(angle) * radius;
                        double pz = boss.getZ() + Math.sin(angle) * radius;
                        AbyssalEffects.spawnInfectionCloud(sl, new Vec3(px, boss.getY() + sl.random.nextDouble() * 3.0, pz), 0.4, 0.4);
                        AbyssalEffects.spawnCharge(sl, new Vec3(px, boss.getY() + 1.0, pz), 0.2, 0.5);
                    }
                }
                if (boss.attackTick % 6 == 3) {
                    AbyssalEffects.spawnControlMist(sl, boss.position().add(0.0, 1.0, 0.0), 2.0, 0.8);
                }
                AABB pullBox = boss.getBoundingBox().inflate(12.0);
                List<LivingEntity> targets = sl.getEntitiesOfClass(LivingEntity.class, pullBox, e -> e != boss && e.isAlive());
                for (LivingEntity e2 : targets) {
                    double distSqr = e2.distanceToSqr((Entity)boss);
                    if (!(distSqr <= 144.0)) continue;
                    Vec3 pull = boss.position().subtract(e2.position()).normalize().scale(0.15);
                    e2.setDeltaMovement(e2.getDeltaMovement().add(pull.x, 0.0, pull.z));
                    e2.hasImpulse = true;
                    e2.hurtMarked = true;
                    if (!(distSqr <= 16.0) || boss.attackTick % 10 != 0) continue;
                    e2.hurt(boss.damageSources().mobAttack((LivingEntity)boss), AbyssalConfig.scaledDamage(8.0f));
                    e2.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0, false, false, false));
                }
            }
            if (boss.attackTick >= 80) {
                boss.resetAttack();
            }
        } else if (boss.attackVariant == 2) {
            if (boss.attackTick == 1 && !SkillCastHelper.snapCasterToGround(boss, sl, 3.0)) {
                boss.resetAttack();
                return;
            }
            Vec3 center = SkillCastHelper.groundCenter(boss, sl, 1.0);
            if (boss.attackTick == 1) {
                boss.playSound(SoundEvents.RESPAWN_ANCHOR_CHARGE, 1.6f, 0.78f);
            }
            if (boss.attackTick >= 6 && boss.attackTick < 20 && boss.attackTick % 4 == 2) {
                SunkenTitanAttack3.renderRepulsionTelegraph(sl, center, boss.attackTick);
                AbyssalEffects.spawnGroundCrackTelegraph(sl, center, 6.5, boss.attackTick - 6, 14);
                if (boss.attackTick == 14) {
                    boss.playSound(SoundEvents.WARDEN_HEARTBEAT, 1.6f, 0.74f);
                }
            }
            if (boss.attackTick == 20) {
                boss.playSound(SoundEvents.WARDEN_SONIC_BOOM, 2.0f, 1.0f);
                AbyssalEffects.spawnFearBurst(sl, center, 3.0, 1.0);
                AbyssalEffects.spawnImpact(sl, center, 3.0, 1.0);
                SunkenTitanAttack3.renderRepulsionReleaseFlash(sl, center);
                SunkenTitanAttack3.spawnRepulsionWave(sl, center);
                AABB pushBox = boss.getBoundingBox().inflate(8.0);
                List<LivingEntity> targets = sl.getEntitiesOfClass(LivingEntity.class, pushBox, e -> e != boss && e.isAlive());
                for (LivingEntity e3 : targets) {
                    Vec3 push = e3.position().subtract(boss.position()).normalize().scale(1.8);
                    e3.setDeltaMovement(push.x, 0.6, push.z);
                    e3.hasImpulse = true;
                    e3.hurt(boss.damageSources().mobAttack((LivingEntity)boss), AbyssalConfig.scaledDamage(10.0f));
                    e3.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 1, false, false, false));
                    AbyssalEffects.spawnImpact(sl, e3.position().add(0.0, 1.0, 0.0), 0.35, 0.35);
                }
                List<Projectile> projectiles = sl.getEntitiesOfClass(Projectile.class, pushBox);
                for (Projectile p : projectiles) {
                    p.discard();
                }
            }
            if (boss.attackTick > 20 && boss.attackTick <= 28 && boss.attackTick % 4 == 0) {
                SunkenTitanAttack3.renderRepulsionAftershock(sl, center, boss.attackTick - 20);
            }
            if (boss.attackTick >= 80) {
                boss.resetAttack();
            }
        } else if (boss.attackVariant == 3) {
            LivingEntity target = boss.getTarget();
            if (boss.attackTick == 15 && target != null) {
                boss.playSound(SoundEvents.ELDER_GUARDIAN_CURSE, 2.0f, 0.6f);
                target.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 60, 1, false, false, false));
                target.addEffect(new MobEffectInstance(MobEffects.DIG_SLOWDOWN, 60, 4, false, false, false));
            }
            if (boss.attackTick >= 15 && boss.attackTick < 75 && target != null) {
                Vec3 targetPos = target.position().add(0.0, 1.0, 0.0);
                AbyssalEffects.spawnInfectionCloud(sl, targetPos, 1.5, 1.5);
                AbyssalEffects.spawnFearBurst(sl, targetPos, 1.2, 1.2);
                if (boss.attackTick % 5 == 0) {
                    AbyssalEffects.spawnControlMist(sl, targetPos, 0.85, 1.1);
                }
            }
            if (boss.attackTick == 75 && target != null) {
                boss.playSound(SoundEvents.WARDEN_ATTACK_IMPACT, 2.0f, 0.8f);
                boss.playSound(SoundEvents.GENERIC_EXPLODE, 1.2f, 0.78f);
                AbyssalEffects.spawnImpact(sl, target.position().add(0.0, 1.0, 0.0), 1.0, 1.0);
                target.removeEffect(MobEffects.LEVITATION);
                target.setDeltaMovement(0.0, -2.5, 0.0);
                target.hasImpulse = true;
                target.hurt(boss.damageSources().magic(), AbyssalConfig.scaledDamage(30.0f));
                target.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 0, false, false, false));
            }
            if (boss.attackTick >= 90) {
                boss.resetAttack();
            }
        }
    }

    private static void spawnRepulsionWave(ServerLevel sl, Vec3 center) {
        for (int ring = 1; ring <= 3; ++ring) {
            double radius = (double)ring * 2.3;
            int points = 10 + ring * 2;
            for (int i = 0; i < points; ++i) {
                double angle = Math.PI * 2 * (double)i / (double)points;
                double x = center.x + Math.cos(angle) * radius;
                double z = center.z + Math.sin(angle) * radius;
                sl.sendParticles((ParticleOptions)ParticleTypes.SONIC_BOOM, x, center.y + 0.04, z, 1, 0.0, 0.0, 0.0, 0.0);
                if ((i + ring) % 2 != 0) continue;
                sl.sendParticles((ParticleOptions)ParticleTypes.SOUL, x, center.y + 0.02, z, 1, 0.04, 0.0, 0.04, 0.0);
                sl.sendParticles((ParticleOptions)ParticleTypes.SOUL_FIRE_FLAME, x, center.y + 0.06, z, 1, 0.03, 0.02, 0.03, 0.0);
            }
        }
    }

    private static void renderRepulsionTelegraph(ServerLevel sl, Vec3 center, int tick) {
        double radius = 1.8 + (double)tick * 0.22;
        int points = 12 + tick / 2;
        for (int i = 0; i < points; ++i) {
            double angle = Math.PI * 2 * (double)i / (double)points;
            double x = center.x + Math.cos(angle) * radius;
            double z = center.z + Math.sin(angle) * radius;
            sl.sendParticles((ParticleOptions)ParticleTypes.SOUL, x, center.y + 0.02, z, 1, 0.03, 0.0, 0.03, 0.0);
            if (i % 2 != 0) continue;
            sl.sendParticles((ParticleOptions)ParticleTypes.SCULK_SOUL, x, center.y + 0.08, z, 1, 0.02, 0.02, 0.02, 0.0);
        }
        sl.sendParticles((ParticleOptions)ParticleTypes.REVERSE_PORTAL, center.x, center.y + 0.15, center.z, 2, 0.2, 0.05, 0.2, 0.0);
    }

    private static void renderRepulsionAftershock(ServerLevel sl, Vec3 center, int waveIndex) {
        double radius = 4.0 + (double)waveIndex * 0.9;
        int points = 18 + waveIndex * 2;
        for (int i = 0; i < points; ++i) {
            double angle = Math.PI * 2 * (double)i / (double)points;
            double x = center.x + Math.cos(angle) * radius;
            double z = center.z + Math.sin(angle) * radius;
            sl.sendParticles((ParticleOptions)ParticleTypes.SONIC_BOOM, x, center.y + 0.05, z, 1, 0.0, 0.0, 0.0, 0.0);
            if (i % 3 != 0) continue;
            sl.sendParticles((ParticleOptions)ParticleTypes.SMOKE, x, center.y + 0.02, z, 1, 0.02, 0.0, 0.02, 0.0);
        }
    }

    private static void renderRepulsionReleaseFlash(ServerLevel sl, Vec3 center) {
        sl.sendParticles((ParticleOptions)ParticleTypes.EXPLOSION, center.x, center.y + 0.1, center.z, 1, 0.1, 0.1, 0.1, 0.0);
        sl.sendParticles((ParticleOptions)ParticleTypes.SCULK_SOUL, center.x, center.y + 0.1, center.z, 10, 0.6, 0.08, 0.6, 0.02);
        sl.sendParticles((ParticleOptions)ParticleTypes.SOUL_FIRE_FLAME, center.x, center.y + 0.14, center.z, 12, 0.75, 0.12, 0.75, 0.01);
        for (int ring = 0; ring < 4; ++ring) {
            double radius = 1.2 + (double)ring * 1.45;
            int points = 14 + ring * 4;
            for (int i = 0; i < points; ++i) {
                double angle = Math.PI * 2 * (double)i / (double)points;
                double x = center.x + Math.cos(angle) * radius;
                double z = center.z + Math.sin(angle) * radius;
                sl.sendParticles((ParticleOptions)ParticleTypes.SONIC_BOOM, x, center.y + 0.03, z, 1, 0.0, 0.0, 0.0, 0.0);
                if ((i + ring) % 2 != 0) continue;
                sl.sendParticles((ParticleOptions)ParticleTypes.SCULK_SOUL, x, center.y + 0.08, z, 1, 0.02, 0.02, 0.02, 0.0);
            }
        }
    }
}

