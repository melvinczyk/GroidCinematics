package com.groid.cinematics.added.abyssal.entity.ai.module.epic;

import com.groid.cinematics.added.abyssal.config.AbyssalConfig;
import com.groid.cinematics.added.abyssal.entity.ai.AbyssalEffects;
import com.groid.cinematics.added.abyssal.entity.ai.module.SkillCastHelper;
import com.groid.cinematics.added.abyssal.entity.custom.TideSourcerEntity;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class MirageExecution {
    public static final int IDENTIFY_TICKS = 60;
    private static final int BARRAGE_PREP_TICKS = 14;
    private static final int RELEASE_TICK = 74;
    private static final int FINISH_TICKS = 92;
    private static final int SECOND_TAUNT_TICK = 67;
    private static final int CLONE_TOTAL = 8;
    private static final double CLONE_RADIUS = 15.0;
    private static final float CLONE_SHOT_DAMAGE = 6.0f;
    private static final float FINAL_SHOT_DAMAGE = 24.0f;
    private static final DustParticleOptions TRUE_BODY_PULSE = new DustParticleOptions(new Vector3f(1.0f, 0.16f, 0.2f), 1.0f);
    private static final DustParticleOptions CLONE_DECAY_PULSE = new DustParticleOptions(new Vector3f(0.16f, 0.74f, 0.86f), 0.72f);

    public static void handle(TideSourcerEntity boss, ServerLevel sl) {
        LivingEntity target = boss.getTarget();
        if (target == null) {
            boss.interruptEncounter();
            return;
        }
        if (boss.attackTick == 1) {
            boss.mirageFailed = false;
            boss.mirageSuccess = false;
            boss.mirageFinalShotFired = false;
            boss.cleanupMirageClones();
            boss.playSound(SoundEvents.ENDERMAN_SCREAM, 2.0f, 0.5f);
            int trueIndex = sl.random.nextInt(8);
            for (int i = 0; i < 8; ++i) {
                double spawnY;
                double angle = Math.toRadians(i * 45);
                double px = target.getX() + Math.cos(angle) * 15.0;
                double pz = target.getZ() + Math.sin(angle) * 15.0;
                Vec3 anchor = SkillCastHelper.findStandablePosition(boss, sl, px, target.getY(), pz, 8);
                double d = spawnY = anchor != null ? anchor.y : target.getY();
                if (i == trueIndex) {
                    boss.teleportTo(px, spawnY, pz);
                    boss.setDeltaMovement(Vec3.ZERO);
                    boss.hasImpulse = true;
                    boss.hurtMarked = true;
                    boss.getLookControl().setLookAt((Entity)target);
                    continue;
                }
                TideSourcerEntity clone = new TideSourcerEntity((EntityType<? extends Monster>)boss.getType(), (Level)sl);
                clone.setPos(px, spawnY, pz);
                clone.getLookControl().setLookAt((Entity)target);
                clone.isClone = true;
                clone.mainBoss = boss;
                clone.setHealth(1.0f);
                sl.addFreshEntity((Entity)clone);
                boss.activeClones.add(clone);
            }
        }
        if (boss.attackTick > 1 && boss.attackTick < 60) {
            AbyssalEffects.spawnCharge(sl, boss.position().add(0.0, 0.2, 0.0), 0.35, 0.08);
            if (boss.attackTick % 6 == 0) {
                for (TideSourcerEntity clone : boss.activeClones) {
                    if (clone == null || !clone.isAlive()) continue;
                    AbyssalEffects.spawnCharge(sl, clone.position().add(0.0, 0.2, 0.0), 0.22, 0.05);
                }
            }
            MirageExecution.emitMirageReadabilityCues(boss, sl, false);
            if (boss.mirageFailed) {
                boss.attackTick = 60;
            } else if (boss.mirageSuccess) {
                boss.playSound(SoundEvents.GLASS_BREAK, 2.0f, 1.5f);
                boss.cleanupMirageClones();
                boss.resetAttack();
                return;
            }
        }
        if (boss.attackTick == 60) {
            boss.mirageFinalShotFired = false;
            MirageExecution.triggerMirageTaunt(boss);
        }
        if (boss.attackTick > 60 && boss.attackTick < 74) {
            MirageExecution.holdMirageFormation(boss, target);
            if (boss.attackTick == 67) {
                MirageExecution.triggerMirageTaunt(boss);
            }
            MirageExecution.pulseMirageCharge(boss, sl);
            MirageExecution.emitMirageReadabilityCues(boss, sl, true);
        }
        if (boss.attackTick == 74 && !boss.mirageFinalShotFired) {
            MirageExecution.fireSimultaneousVolley(boss, sl, target);
            boss.mirageFinalShotFired = true;
        }
        if (boss.attackTick >= 92) {
            boss.resetAttack();
        }
    }

    private static void triggerMirageTaunt(TideSourcerEntity boss) {
        LivingEntity target = boss.getTarget();
        if (target != null) {
            boss.getLookControl().setLookAt((Entity)target, 30.0f, 30.0f);
        }
        boss.triggerAnim("attack_controller", "attack7");
        boss.playSound(SoundEvents.WARDEN_HEARTBEAT, 1.9f, 0.74f);
        for (TideSourcerEntity clone : boss.activeClones) {
            if (clone == null || !clone.isAlive()) continue;
            if (target != null) {
                clone.getLookControl().setLookAt((Entity)target, 30.0f, 30.0f);
            }
            clone.setDeltaMovement(Vec3.ZERO);
            clone.hasImpulse = true;
            clone.triggerAnim("attack_controller", "attack7");
        }
    }

    private static void holdMirageFormation(TideSourcerEntity boss, LivingEntity target) {
        boss.getNavigation().stop();
        boss.setDeltaMovement(Vec3.ZERO);
        boss.hasImpulse = true;
        if (target != null) {
            boss.getLookControl().setLookAt((Entity)target, 30.0f, 30.0f);
        }
        for (TideSourcerEntity clone : boss.activeClones) {
            if (clone == null || !clone.isAlive()) continue;
            clone.setDeltaMovement(Vec3.ZERO);
            clone.hasImpulse = true;
            if (target == null) continue;
            clone.getLookControl().setLookAt((Entity)target, 30.0f, 30.0f);
        }
    }

    private static void pulseMirageCharge(TideSourcerEntity boss, ServerLevel sl) {
        AbyssalEffects.spawnCharge(sl, boss.position().add(0.0, 1.0, 0.0), 0.28, 0.16);
        if (boss.attackTick % 4 == 0) {
            for (TideSourcerEntity clone : boss.activeClones) {
                if (clone == null || !clone.isAlive()) continue;
                AbyssalEffects.spawnCharge(sl, clone.position().add(0.0, 1.0, 0.0), 0.16, 0.08);
            }
        }
    }

    private static void emitMirageReadabilityCues(TideSourcerEntity boss, ServerLevel sl, boolean barragePrep) {
        int clonePulseRate;
        int realPulseRate;
        int n = realPulseRate = barragePrep ? 3 : 5;
        if (boss.attackTick % realPulseRate == 0) {
            MirageExecution.spawnTrueBodyCue(boss, sl, barragePrep);
        }
        int n2 = clonePulseRate = barragePrep ? 7 : 9;
        if (boss.attackTick % clonePulseRate == 0) {
            for (TideSourcerEntity clone : boss.activeClones) {
                if (clone == null || !clone.isAlive()) continue;
                MirageExecution.spawnCloneCue(clone, sl, barragePrep);
            }
        }
    }

    private static void spawnTrueBodyCue(TideSourcerEntity boss, ServerLevel sl, boolean barragePrep) {
        Vec3 crown = boss.position().add(0.0, (double)boss.getBbHeight() * 0.88, 0.0);
        Vec3 lateral = MirageExecution.horizontalSideVector(boss).scale(0.34);
        Vec3 leftHorn = crown.add(lateral).add(0.0, 0.18, 0.0);
        Vec3 rightHorn = crown.subtract(lateral).add(0.0, 0.18, 0.0);
        sl.sendParticles((ParticleOptions)TRUE_BODY_PULSE, crown.x, crown.y, crown.z, barragePrep ? 7 : 4, 0.18, 0.08, 0.18, 0.0);
        sl.sendParticles((ParticleOptions)ParticleTypes.SCULK_SOUL, leftHorn.x, leftHorn.y, leftHorn.z, barragePrep ? 3 : 2, 0.03, 0.04, 0.03, 0.0);
        sl.sendParticles((ParticleOptions)ParticleTypes.SCULK_SOUL, rightHorn.x, rightHorn.y, rightHorn.z, barragePrep ? 3 : 2, 0.03, 0.04, 0.03, 0.0);
        sl.sendParticles((ParticleOptions)ParticleTypes.SOUL_FIRE_FLAME, crown.x, crown.y + 0.08, crown.z, barragePrep ? 4 : 2, 0.1, 0.06, 0.1, 0.0);
        if (barragePrep) {
            sl.sendParticles((ParticleOptions)ParticleTypes.DAMAGE_INDICATOR, crown.x, crown.y + 0.04, crown.z, 2, 0.08, 0.04, 0.08, 0.0);
        }
    }

    private static void spawnCloneCue(TideSourcerEntity clone, ServerLevel sl, boolean barragePrep) {
        Vec3 chest = clone.position().add(0.0, (double)clone.getBbHeight() * 0.74, 0.0);
        sl.sendParticles((ParticleOptions)CLONE_DECAY_PULSE, chest.x, chest.y, chest.z, barragePrep ? 2 : 1, 0.08, 0.05, 0.08, 0.0);
        sl.sendParticles((ParticleOptions)ParticleTypes.ASH, chest.x, chest.y + 0.02, chest.z, barragePrep ? 2 : 1, 0.12, 0.08, 0.12, 0.0);
    }

    private static Vec3 horizontalSideVector(TideSourcerEntity entity) {
        Vec3 look = entity.getLookAngle().multiply(1.0, 0.0, 1.0);
        look = look.lengthSqr() < 1.0E-4 ? new Vec3(0.0, 0.0, 1.0) : look.normalize();
        return new Vec3(-look.z, 0.0, look.x);
    }

    private static void fireSimultaneousVolley(TideSourcerEntity boss, ServerLevel sl, LivingEntity target) {
        Vec3 targetPos = target.position().add(0.0, 1.0, 0.0);
        MirageExecution.cleanupInactiveClones(boss);
        for (TideSourcerEntity clone : boss.activeClones) {
            if (clone == null || !clone.isAlive()) continue;
            Vec3 start = clone.position().add(0.0, 1.5, 0.0);
            Vec3 dir = targetPos.subtract(start).normalize();
            AbyssalEffects.play(sl, clone.position(), SoundEvents.WARDEN_SONIC_BOOM, 1.7f, 0.9f);
            MirageExecution.spawnSonicBoomPath(sl, start, dir, 10, 1.6);
            target.hurt(boss.damageSources().magic(), AbyssalConfig.scaledDamage(6.0f));
            AbyssalEffects.spawnImpact(sl, clone.position().add(0.0, 1.0, 0.0), 0.28, 0.28);
            clone.discard();
        }
        Vec3 trueBodyStart = boss.position().add(0.0, 1.7, 0.0);
        Vec3 trueBodyDir = targetPos.subtract(trueBodyStart).normalize();
        boss.playSound(SoundEvents.WARDEN_SONIC_BOOM, 3.2f, 0.78f);
        MirageExecution.spawnSonicBoomPath(sl, trueBodyStart, trueBodyDir, 14, 1.7);
        target.hurt(boss.damageSources().magic(), AbyssalConfig.scaledDamage(24.0f));
        boss.cleanupMirageClones();
    }

    private static void cleanupInactiveClones(TideSourcerEntity boss) {
        boss.activeClones.removeIf(clone -> clone == null || !clone.isAlive());
    }

    private static void spawnSonicBoomPath(ServerLevel sl, Vec3 start, Vec3 direction, int steps, double spacing) {
        Vec3 normalized = direction.normalize();
        for (int i = 1; i <= steps; ++i) {
            Vec3 pos = start.add(normalized.scale((double)i * spacing));
            sl.sendParticles((ParticleOptions)ParticleTypes.SONIC_BOOM, pos.x, pos.y, pos.z, 1, 0.0, 0.0, 0.0, 0.0);
        }
    }
}

