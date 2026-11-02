package com.groid.cinematics.added.abyssal.entity.ai.module.basic;

import com.groid.cinematics.added.abyssal.config.AbyssalConfig;
import com.groid.cinematics.added.abyssal.entity.ai.AbyssalEffects;
import com.groid.cinematics.added.abyssal.entity.ai.module.SkillCastHelper;
import com.groid.cinematics.added.abyssal.entity.custom.TideSourcerEntity;
import java.util.HashSet;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class SunkenTitanAttack4 {
    private static final int RAY_CHARGE_TICKS = 20;
    private static final int RAY_END_TICKS = 80;
    private static final double RAY_RANGE = 36.0;
    private static final double RAY_RADIUS = 1.35;
    private static final float RAY_DAMAGE = 8.0f;

    public static void handle(TideSourcerEntity boss, ServerLevel sl) {
        if (boss.attackVariant == 1) {
            LivingEntity target = boss.getTarget();
            if (target == null) {
                return;
            }
            if (boss.attackTick == 10) {
                boss.playSound(SoundEvents.PHANTOM_SWOOP, 1.5f, 0.6f);
            }
            if (boss.attackTick == 20 && boss.distanceToSqr((Entity)target) <= 400.0) {
                boss.playSound(SoundEvents.ENDERMAN_SCREAM, 1.5f, 0.8f);
                Vec3 toBoss = boss.position().subtract(target.position()).normalize();
                target.setDeltaMovement(toBoss.x * 3.5, 0.6, toBoss.z * 3.5);
                target.hurtMarked = true;
                target.hasImpulse = true;
                AbyssalEffects.spawnInfectionCloud(sl, target.position().add(0.0, 1.0, 0.0), 0.8, 0.6);
            }
            if (boss.attackTick >= 30 && boss.attackTick < 75 && boss.distanceToSqr((Entity)target) <= 400.0) {
                Vec3 lookDir = boss.getLookAngle().normalize();
                double lockX = boss.getX() + lookDir.x * 1.5;
                double lockZ = boss.getZ() + lookDir.z * 1.5;
                target.teleportTo(lockX, boss.getY(), lockZ);
                target.setDeltaMovement(0.0, -0.1, 0.0);
                target.hasImpulse = true;
                target.hurtMarked = true;
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 10, 10, false, false, false));
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 10, 10, false, false, false));
                if (boss.attackTick % 10 == 0) {
                    target.hurt(boss.damageSources().mobAttack((LivingEntity)boss), AbyssalConfig.scaledDamage(6.0f));
                    target.addEffect(new MobEffectInstance(MobEffects.WITHER, 60, 0, false, false, false));
                    AbyssalEffects.spawnFearBurst(sl, target.position().add(0.0, 1.0, 0.0), 0.3, 0.3);
                    boss.playSound(SoundEvents.SOUL_ESCAPE, 1.0f, 1.1f);
                } else if (boss.attackTick % 6 == 0) {
                    AbyssalEffects.spawnControlMist(sl, target.position().add(0.0, 0.8, 0.0), 0.55, 0.7);
                }
            }
            if (boss.attackTick == 75 && boss.distanceToSqr((Entity)target) <= 400.0) {
                target.hurt(boss.damageSources().mobAttack((LivingEntity)boss), AbyssalConfig.scaledDamage(22.0f));
                boss.playSound(SoundEvents.WARDEN_ATTACK_IMPACT, 2.0f, 0.8f);
                boss.playSound(SoundEvents.GENERIC_EXPLODE, 1.15f, 0.82f);
                AbyssalEffects.spawnImpact(sl, target.position().add(0.0, 1.0, 0.0), 0.8, 0.8);
                Vec3 pushDir = target.position().subtract(boss.position()).normalize();
                target.setDeltaMovement(pushDir.x * 2.0, 1.2, pushDir.z * 2.0);
                target.hasImpulse = true;
                target.hurtMarked = true;
            }
            if (boss.attackTick >= 90) {
                boss.resetAttack();
            }
        } else if (boss.attackVariant == 2) {
            if (boss.attackTick == 20) {
                boss.playSound(SoundEvents.WITHER_SHOOT, 2.0f, 0.5f);
                Vec3 dir = boss.getLookAngle().normalize();
                AbyssalEffects.spawnRangedCharge(sl, boss.position().add(0.0, 1.6, 0.0), dir, 15.0);
                for (int i = 1; i <= 15; ++i) {
                    double px = boss.getX() + dir.x * (double)i;
                    double py = boss.getY() + 1.5;
                    double pz = boss.getZ() + dir.z * (double)i;
                    AbyssalEffects.spawnInfectionCloud(sl, new Vec3(px, py, pz), (double)i * 0.3, 1.0);
                }
                AABB hitBox = boss.getBoundingBox().inflate(15.0);
                List<LivingEntity> targets = sl.getEntitiesOfClass(LivingEntity.class, hitBox, e -> e != boss && e.isAlive());
                for (LivingEntity e2 : targets) {
                    Vec3 toTarget = e2.position().subtract(boss.position()).normalize();
                    if (!(toTarget.dot(dir) > 0.3) || !(boss.distanceToSqr((Entity)e2) <= 225.0)) continue;
                    e2.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 2));
                    e2.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 1));
                    e2.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 0));
                }
            }
            if (boss.attackTick >= 60) {
                boss.resetAttack();
            }
        } else if (boss.attackVariant == 3) {
            LivingEntity target = boss.getTarget();
            if (!SkillCastHelper.snapCasterToGround(boss, sl, 3.5)) {
                boss.resetAttack();
                return;
            }
            boss.getNavigation().stop();
            boss.setDeltaMovement(Vec3.ZERO);
            boss.hasImpulse = true;
            if (boss.attackTick == 10) {
                boss.playSound(SoundEvents.ELDER_GUARDIAN_CURSE, 2.0f, 0.8f);
                boss.playSound(SoundEvents.BEACON_ACTIVATE, 1.6f, 0.68f);
            }
            if (boss.attackTick >= 1 && boss.attackTick < 20 && target != null && target.isAlive()) {
                SunkenTitanAttack4.trackRayTarget(boss, target, 4.0f, 2.5f);
                if (boss.attackTick % 3 == 0) {
                    Vec3 direction = boss.getLookAngle().normalize();
                    AbyssalEffects.spawnRangedCharge(sl, boss.position().add(0.0, 2.3, 0.0).add(direction.scale(1.2)), direction, 36.0);
                }
            }
            if (boss.attackTick == 20) {
                boss.playSound(SoundEvents.WARDEN_SONIC_BOOM, 3.2f, 0.86f);
            }
            if (boss.attackTick >= 20 && boss.attackTick <= 80) {
                if (target != null && target.isAlive()) {
                    SunkenTitanAttack4.trackRayTarget(boss, target, 3.2f, 2.0f);
                }
                if ((boss.attackTick - 20) % 8 == 0) {
                    boss.playSound(SoundEvents.BEACON_AMBIENT, 1.4f, 0.62f);
                }
                SunkenTitanAttack4.fireAbyssalRay(boss, sl);
            }
            if (boss.attackTick == 81) {
                boss.playSound(SoundEvents.BEACON_DEACTIVATE, 1.8f, 0.6f);
            }
            if (boss.attackTick >= 100) {
                boss.resetAttack();
            }
        }
    }

    private static void trackRayTarget(TideSourcerEntity boss, LivingEntity target, float maxYawChange, float maxPitchChange) {
        Vec3 origin = boss.position().add(0.0, 2.3, 0.0);
        Vec3 targetPos = target.position().add(0.0, (double)target.getBbHeight() * 0.55, 0.0);
        Vec3 delta = targetPos.subtract(origin);
        double horizontal = Math.sqrt(delta.x * delta.x + delta.z * delta.z);
        float targetYaw = (float)(Mth.atan2((double)delta.z, (double)delta.x) * 57.29577951308232) - 90.0f;
        float targetPitch = (float)(-(Mth.atan2((double)delta.y, (double)horizontal) * 57.29577951308232));
        float nextYaw = Mth.approachDegrees((float)boss.getYRot(), (float)targetYaw, (float)maxYawChange);
        float nextPitch = Mth.approachDegrees((float)boss.getXRot(), (float)targetPitch, (float)maxPitchChange);
        boss.setYRot(nextYaw);
        boss.setYHeadRot(nextYaw);
        boss.yBodyRot = nextYaw;
        boss.setXRot(Mth.clamp((float)nextPitch, (float)-35.0f, (float)30.0f));
    }

    private static void fireAbyssalRay(TideSourcerEntity boss, ServerLevel sl) {
        Vec3 desiredEnd;
        Vec3 direction = boss.getLookAngle().normalize();
        Vec3 start = boss.position().add(0.0, 2.3, 0.0).add(direction.scale(1.2));
        BlockHitResult blockHit = sl.clip(new ClipContext(start, desiredEnd = start.add(direction.scale(36.0)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, (Entity)boss));
        Vec3 end = blockHit.getType() == HitResult.Type.MISS ? desiredEnd : blockHit.getLocation();
        int steps = Math.max(1, Mth.ceil((double)(start.distanceTo(end) / 0.75)));
        HashSet<LivingEntity> hits = new HashSet<>();
        for (int i = 0; i <= steps; ++i) {
            Vec3 sample = start.lerp(end, (double)i / (double)steps);
            AABB hitBox = new AABB(sample.x - 1.35, sample.y - 1.35, sample.z - 1.35, sample.x + 1.35, sample.y + 1.35, sample.z + 1.35);
            hits.addAll(sl.getEntitiesOfClass(LivingEntity.class, hitBox, entity -> entity != boss && entity.isAlive()));
        }
        for (LivingEntity hit : hits) {
            hit.hurt(boss.damageSources().magic(), AbyssalConfig.scaledDamage(8.0f));
            hit.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 12, 1, false, false, false));
            Vec3 push = direction.scale(0.22);
            hit.setDeltaMovement(hit.getDeltaMovement().add(push.x, 0.02, push.z));
            hit.hasImpulse = true;
            hit.hurtMarked = true;
        }
    }
}

