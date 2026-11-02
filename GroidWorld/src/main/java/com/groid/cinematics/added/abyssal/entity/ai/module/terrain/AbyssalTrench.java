package com.groid.cinematics.added.abyssal.entity.ai.module.terrain;

import com.groid.cinematics.added.abyssal.config.AbyssalConfig;
import com.groid.cinematics.added.abyssal.entity.ai.AbyssalEffects;
import com.groid.cinematics.added.abyssal.entity.custom.TideSourcerEntity;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class AbyssalTrench {
    private static final int CAST_TICKS = 40;
    private static final int ACTIVE_TICKS = 160;
    private static final double HEART_HEIGHT = 8.0;
    private static final double PULL_RADIUS = 28.0;

    public static void handle(TideSourcerEntity boss, ServerLevel sl) {
        LivingEntity target = boss.getTarget();
        if (boss.attackTick == 1) {
            boss.singularityPos = AbyssalTrench.chooseSingularityPos(boss, target);
            boss.playSound(SoundEvents.WARDEN_ROAR, 3.0f, 0.6f);
            boss.playSound(SoundEvents.ENDERMAN_TELEPORT, 1.8f, 0.55f);
        }
        if (boss.singularityPos == null) {
            boss.singularityPos = AbyssalTrench.chooseSingularityPos(boss, target);
        }
        if (target != null && target.isAlive() && boss.attackTick < 40) {
            Vec3 desired = target.position().add(0.0, 8.0, 0.0);
            boss.singularityPos = boss.singularityPos.lerp(desired, 0.08);
        }
        boss.setDeltaMovement(Vec3.ZERO);
        boss.hasImpulse = true;
        if (boss.attackTick % 5 == 0) {
            AbyssalEffects.spawnControlMist(sl, boss.singularityPos, 1.2, 0.8);
        }
        AbyssalTrench.renderChargingRift(boss, sl);
        if (boss.attackTick == 40) {
            AbyssalEffects.play(sl, boss.singularityPos, SoundEvents.WARDEN_HEARTBEAT, 3.4f, 0.8f);
            boss.singularityActiveTick = 160;
            boss.resetAttack();
        }
    }

    public static void tickActiveTrench(TideSourcerEntity boss, ServerLevel sl) {
        if (boss.singularityPos == null) {
            boss.singularityActiveTick = 0;
            return;
        }
        if (boss.singularityActiveTick == 0) {
            AbyssalTrench.collapseSingularity(boss, sl);
            return;
        }
        int age = 160 - boss.singularityActiveTick;
        boolean heartbeat = boss.singularityActiveTick % 20 == 0;
        AbyssalTrench.renderActiveSingularity(sl, boss.singularityPos, age, heartbeat);
        AbyssalTrench.pullLivingEntities(boss, sl, heartbeat);
        AbyssalTrench.pullWorldEntities(boss, sl);
        AbyssalTrench.bendBossProjectiles(boss, sl);
        AbyssalTrench.spawnDebrisTrails(sl, boss.singularityPos, age);
        if (heartbeat) {
            AbyssalEffects.play(sl, boss.singularityPos, SoundEvents.WARDEN_HEARTBEAT, 3.6f, 0.78f);
        }
    }

    private static Vec3 chooseSingularityPos(TideSourcerEntity boss, LivingEntity target) {
        if (target != null && target.isAlive()) {
            return target.position().add(0.0, 8.0, 0.0);
        }
        return boss.position().add(boss.getLookAngle().scale(10.0)).add(0.0, 8.0, 0.0);
    }

    private static void renderChargingRift(TideSourcerEntity boss, ServerLevel sl) {
        Vec3 chestPos = boss.position().add(0.0, 2.4, 0.0);
        Vec3 singularityPos = boss.singularityPos;
        Vec3 direction = singularityPos.subtract(chestPos);
        int steps = Math.max(4, (int)(direction.length() / 1.2));
        AbyssalEffects.spawnBeam(sl, chestPos, direction, steps, 1.0);
        AbyssalTrench.renderActiveSingularity(sl, singularityPos, boss.attackTick, false);
    }

    private static void renderActiveSingularity(ServerLevel sl, Vec3 corePos, int age, boolean heartbeat) {
        double pulse = 1.0 + Math.sin((double)age * 0.35) * 0.18;
        double ringRadius = heartbeat ? 3.2 : 2.5 + pulse;
        sl.sendParticles((ParticleOptions)ParticleTypes.REVERSE_PORTAL, corePos.x, corePos.y, corePos.z, heartbeat ? 6 : 3, 0.45, 0.45, 0.45, 0.02);
        sl.sendParticles((ParticleOptions)ParticleTypes.LARGE_SMOKE, corePos.x, corePos.y, corePos.z, heartbeat ? 6 : 4, 0.35, 0.35, 0.35, 0.01);
        sl.sendParticles((ParticleOptions)ParticleTypes.SOUL_FIRE_FLAME, corePos.x, corePos.y, corePos.z, heartbeat ? 5 : 3, 0.25, 0.25, 0.25, 0.01);
        for (int i = 0; i < 10; ++i) {
            double angle = 0.6283185307179586 * (double)i + (double)age * 0.08;
            double x = corePos.x + Math.cos(angle) * ringRadius;
            double z = corePos.z + Math.sin(angle) * ringRadius;
            double y = corePos.y + Math.sin(angle * 2.0) * 0.4;
            sl.sendParticles((ParticleOptions)ParticleTypes.SOUL, x, y, z, 1, 0.03, 0.03, 0.03, 0.0);
            if (!heartbeat || i % 2 != 0) continue;
            sl.sendParticles((ParticleOptions)ParticleTypes.ASH, x, y, z, 1, 0.05, 0.02, 0.05, 0.0);
        }
    }

    private static void pullLivingEntities(TideSourcerEntity boss, ServerLevel sl, boolean heartbeat) {
        AABB area = new AABB(boss.singularityPos.x - 28.0, boss.singularityPos.y - 14.0, boss.singularityPos.z - 28.0, boss.singularityPos.x + 28.0, boss.singularityPos.y + 14.0, boss.singularityPos.z + 28.0);
        List<LivingEntity> entities = sl.getEntitiesOfClass(LivingEntity.class, area, entity -> entity != boss && entity.isAlive());
        for (LivingEntity entity2 : entities) {
            Vec3 towardCore = boss.singularityPos.subtract(entity2.position());
            double distance = towardCore.length();
            if (distance < 1.0 || distance > 28.0) continue;
            double normalized = 1.0 - distance / 28.0;
            double strength = heartbeat ? 0.24 : 0.045;
            Vec3 pull = towardCore.normalize().scale(strength * (0.35 + normalized));
            entity2.setDeltaMovement(entity2.getDeltaMovement().add(pull.x, heartbeat ? 0.02 : 0.0, pull.z));
            entity2.hasImpulse = true;
            entity2.hurtMarked = true;
            if (!heartbeat || !(distance < 6.0)) continue;
            entity2.hurt(boss.damageSources().magic(), AbyssalConfig.scaledDamage(10.0f));
            AbyssalEffects.spawnImpact(sl, entity2.position().add(0.0, 1.0, 0.0), 0.4, 0.4);
        }
    }

    private static void pullWorldEntities(TideSourcerEntity boss, ServerLevel sl) {
        AABB area = new AABB(boss.singularityPos.x - 28.0, boss.singularityPos.y - 14.0, boss.singularityPos.z - 28.0, boss.singularityPos.x + 28.0, boss.singularityPos.y + 14.0, boss.singularityPos.z + 28.0);
        for (ItemEntity item : sl.getEntitiesOfClass(ItemEntity.class, area, entity -> entity.isAlive())) {
            AbyssalTrench.pullEntityToward(item.position(), (Entity)item, boss.singularityPos, 0.08);
        }
        for (ExperienceOrb orb : sl.getEntitiesOfClass(ExperienceOrb.class, area, entity -> entity.isAlive())) {
            AbyssalTrench.pullEntityToward(orb.position(), (Entity)orb, boss.singularityPos, 0.11);
        }
    }

    private static void bendBossProjectiles(TideSourcerEntity boss, ServerLevel sl) {
        AABB area = new AABB(boss.singularityPos.x - 34.0, boss.singularityPos.y - 14.0, boss.singularityPos.z - 34.0, boss.singularityPos.x + 34.0, boss.singularityPos.y + 14.0, boss.singularityPos.z + 34.0);
        List<Projectile> projectiles = sl.getEntitiesOfClass(Projectile.class, area, projectile -> projectile.isAlive() && projectile.getOwner() == boss);
        for (Projectile projectile2 : projectiles) {
            Vec3 towardCore = boss.singularityPos.subtract(projectile2.position());
            double distance = towardCore.length();
            if (distance < 1.0 || distance > 34.0) continue;
            Vec3 curve = towardCore.normalize().scale(0.055);
            projectile2.setDeltaMovement(projectile2.getDeltaMovement().add(curve));
            projectile2.hasImpulse = true;
        }
    }

    private static void spawnDebrisTrails(ServerLevel sl, Vec3 corePos, int age) {
        if (age % 6 != 0) {
            return;
        }
        for (int i = 0; i < 2; ++i) {
            double angle = sl.random.nextDouble() * Math.PI * 2.0;
            double radius = 8.0 + sl.random.nextDouble() * 6.0;
            Vec3 samplePos = new Vec3(corePos.x + Math.cos(angle) * radius, corePos.y - 7.0 + sl.random.nextDouble() * 2.0, corePos.z + Math.sin(angle) * radius);
            BlockPos blockPos = BlockPos.containing((Position)samplePos);
            BlockState state = sl.getBlockState(blockPos);
            if (!state.isAir()) {
                sl.sendParticles((ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, state), samplePos.x, samplePos.y, samplePos.z, 2, 0.1, 0.1, 0.1, 0.01);
                AbyssalEffects.spawnBeam(sl, samplePos, corePos.subtract(samplePos), 5, 0.6);
                continue;
            }
            sl.sendParticles((ParticleOptions)ParticleTypes.ASH, samplePos.x, samplePos.y, samplePos.z, 2, 0.08, 0.08, 0.08, 0.01);
        }
    }

    private static void collapseSingularity(TideSourcerEntity boss, ServerLevel sl) {
        AbyssalEffects.play(sl, boss.singularityPos, SoundEvents.GLASS_BREAK, 2.4f, 0.7f);
        AbyssalEffects.spawnImpact(sl, boss.singularityPos, 1.6, 1.6);
        boss.singularityPos = null;
    }

    private static void pullEntityToward(Vec3 entityPos, Entity entity, Vec3 corePos, double strength) {
        Vec3 pull = corePos.subtract(entityPos);
        double distance = pull.length();
        if (distance < 0.5) {
            return;
        }
        Vec3 motion = pull.normalize().scale(strength);
        entity.setDeltaMovement(entity.getDeltaMovement().add(motion));
        entity.hasImpulse = true;
    }
}

