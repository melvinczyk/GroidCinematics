package com.groid.cinematics.added.abyssal.entity.ai.module.terrain;

import com.groid.cinematics.added.abyssal.config.AbyssalConfig;
import com.groid.cinematics.added.abyssal.entity.ai.AbyssalEffects;
import com.groid.cinematics.added.abyssal.entity.ai.module.SkillCastHelper;
import com.groid.cinematics.added.abyssal.entity.custom.TideSourcerEntity;
import java.util.List;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class CoralTomb {
    private static final int CHARGE_TICKS = 40;
    private static final int NOVA_TICKS = 60;
    private static final int HIT_COOLDOWN_TICKS = 20;
    private static final int WAVE_COUNT = 16;
    private static final double WAVE_RANGE = 34.0;
    private static final double WAVE_SPACING = 1.9;
    private static final double WAVE_WIDTH = 0.9;
    private static final float WAVE_DAMAGE = 28.0f;
    private static final DustParticleOptions WARNING_RING = new DustParticleOptions(new Vector3f(1.0f, 0.14f, 0.14f), 1.0f);
    private static final DustParticleOptions CHEST_GLOW = new DustParticleOptions(new Vector3f(0.28f, 0.84f, 1.0f), 1.15f);

    public static void handle(TideSourcerEntity boss, ServerLevel sl) {
        LivingEntity target = boss.getTarget();
        if (!SkillCastHelper.snapCasterToGround(boss, sl, 3.5)) {
            boss.resetAttack();
            return;
        }
        boss.getNavigation().stop();
        boss.setDeltaMovement(Vec3.ZERO);
        boss.hasImpulse = true;
        if (boss.attackTick == 1) {
            boss.coralBaseAngle = boss.getRandom().nextDouble() * 0.39269908169872414;
            boss.coralHitTicks.clear();
            boss.playSound(SoundEvents.WARDEN_ATTACK_IMPACT, 2.3f, 0.68f);
            boss.playSound(SoundEvents.WARDEN_SONIC_CHARGE, 2.8f, 0.72f);
            boss.playSound(SoundEvents.ELDER_GUARDIAN_CURSE, 1.8f, 0.55f);
        }
        if (boss.attackTick <= 40) {
            CoralTomb.renderChestPulse(boss, sl);
            CoralTomb.renderShrinkingWarning(target, sl, boss.attackTick);
            if (boss.attackTick % 5 == 0) {
                AbyssalEffects.spawnGroundCrackTelegraph(sl, SkillCastHelper.groundCenter(boss, sl, 1.5), 5.5, boss.attackTick, 40);
            }
            CoralTomb.playChargeAudio(boss, sl);
            return;
        }
        int novaTick = boss.attackTick - 40;
        if (novaTick <= 60) {
            CoralTomb.emitSonicNova(boss, sl, novaTick);
            return;
        }
        boss.coralHitTicks.clear();
        boss.resetAttack();
    }

    private static void renderChestPulse(TideSourcerEntity boss, ServerLevel sl) {
        Vec3 chest = boss.position().add(0.0, 2.2, 0.0);
        sl.sendParticles((ParticleOptions)CHEST_GLOW, chest.x, chest.y, chest.z, 2, 0.12, 0.12, 0.12, 0.0);
        if (boss.attackTick % 4 == 0) {
            sl.sendParticles((ParticleOptions)ParticleTypes.SOUL_FIRE_FLAME, chest.x, chest.y, chest.z, 1, 0.12, 0.12, 0.12, 0.0);
        }
    }

    private static void renderShrinkingWarning(LivingEntity target, ServerLevel sl, int tick) {
        if (target == null || !target.isAlive()) {
            return;
        }
        double radius = 2.6 - (double)(tick - 1) / 40.0 * 2.0;
        radius = Math.max(0.6, radius);
        Vec3 center = target.position().add(0.0, 0.05, 0.0);
        for (int i = 0; i < 10; ++i) {
            double angle = Math.PI * 2 * (double)i / 10.0;
            double x = center.x + Math.cos(angle) * radius;
            double z = center.z + Math.sin(angle) * radius;
            sl.sendParticles((ParticleOptions)WARNING_RING, x, center.y, z, 1, 0.02, 0.0, 0.02, 0.0);
        }
    }

    private static void playChargeAudio(TideSourcerEntity boss, ServerLevel sl) {
        float pitch;
        if (boss.attackTick % 8 == 0) {
            pitch = 0.74f + (float)boss.attackTick / 40.0f * 0.32f;
            AbyssalEffects.play(sl, boss.position(), SoundEvents.WARDEN_HEARTBEAT, 2.6f, pitch);
        }
        if (boss.attackTick % 10 == 0) {
            pitch = 0.78f + (float)boss.attackTick / 40.0f * 0.22f;
            boss.playSound(SoundEvents.RESPAWN_ANCHOR_CHARGE, 1.5f, pitch);
        }
    }

    private static void emitSonicNova(TideSourcerEntity boss, ServerLevel sl, int novaTick) {
        Vec3 center = SkillCastHelper.groundCenter(boss, sl, 1.5);
        double baseAngle = boss.coralBaseAngle;
        double angleStep = 0.39269908169872414;
        double currentDistance = 34.0 * (double)novaTick / 60.0;
        if (novaTick == 1) {
            boss.playSound(SoundEvents.WARDEN_SONIC_BOOM, 4.2f, 0.82f);
            boss.playSound(SoundEvents.GENERIC_EXPLODE, 1.8f, 0.72f);
        }
        for (int wave = 0; wave < 16; ++wave) {
            double angle = baseAngle + angleStep * (double)wave;
            Vec3 dir = new Vec3(Math.cos(angle), 0.0, Math.sin(angle));
            int segmentSamples = Math.max(1, (int)Math.ceil(currentDistance / 0.8));
            for (int sampleIndex = 0; sampleIndex <= segmentSamples; ++sampleIndex) {
                double distance = currentDistance * ((double)sampleIndex / (double)segmentSamples);
                Vec3 sample = center.add(dir.scale(distance));
                sl.sendParticles((ParticleOptions)ParticleTypes.SONIC_BOOM, sample.x, sample.y, sample.z, 1, 0.0, 0.0, 0.0, 0.0);
            }
        }
        AABB hitBox = new AABB(center.x - 36.0, center.y - 2.5, center.z - 36.0, center.x + 36.0, center.y + 2.5, center.z + 36.0);
        List<LivingEntity> targets = sl.getEntitiesOfClass(LivingEntity.class, hitBox, entity -> entity != boss && entity.isAlive());
        for (LivingEntity entity2 : targets) {
            int lastHitTick = boss.coralHitTicks.getOrDefault(entity2.getUUID(), -20);
            if (novaTick - lastHitTick < 20 || !CoralTomb.isInsideActiveRay(entity2, center, baseAngle, angleStep, currentDistance)) continue;
            boss.coralHitTicks.put(entity2.getUUID(), novaTick);
            entity2.hurt(boss.damageSources().magic(), AbyssalConfig.scaledDamage(28.0f));
            Vec3 launch = entity2.position().subtract(boss.position());
            if (launch.lengthSqr() < 1.0E-4) {
                launch = new Vec3(0.0, 0.0, 1.0);
            }
            launch = launch.normalize().scale(1.35);
            entity2.setDeltaMovement(launch.x, 0.55, launch.z);
            entity2.hasImpulse = true;
            entity2.hurtMarked = true;
        }
    }

    private static boolean isInsideActiveRay(LivingEntity entity, Vec3 center, double baseAngle, double angleStep, double currentDistance) {
        double targetRadius;
        Vec3 offset = entity.position().subtract(center);
        double horizontalDistance = Math.sqrt(offset.x * offset.x + offset.z * offset.z);
        if (horizontalDistance > 34.0 || horizontalDistance < 0.45) {
            return false;
        }
        double distancePadding = 0.9 + (double)entity.getBbWidth() * 0.5;
        if (horizontalDistance > currentDistance + distancePadding) {
            return false;
        }
        if (Math.abs(offset.y) > 2.2) {
            return false;
        }
        double angle = Math.atan2(offset.z, offset.x);
        double normalized = CoralTomb.wrapRadians(angle - baseAngle);
        double nearestDiff = Math.min(normalized % angleStep, angleStep - normalized % angleStep);
        double lateralOffset = Math.sin(nearestDiff) * horizontalDistance;
        return lateralOffset <= (targetRadius = 0.9 + (double)entity.getBbWidth() * 0.5);
    }

    private static double wrapRadians(double angle) {
        double full = Math.PI * 2;
        double wrapped = angle % full;
        return wrapped < 0.0 ? wrapped + full : wrapped;
    }
}

