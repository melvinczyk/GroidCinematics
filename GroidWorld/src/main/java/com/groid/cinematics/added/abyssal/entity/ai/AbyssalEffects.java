package com.groid.cinematics.added.abyssal.entity.ai;

import com.groid.cinematics.added.abyssal.config.AbyssalConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public final class AbyssalEffects {
    private static final DustParticleOptions DANGER_RED = new DustParticleOptions(new Vector3f(0.95f, 0.08f, 0.1f), 1.0f);
    private static final DustParticleOptions CONTROL_BLUE = new DustParticleOptions(new Vector3f(0.1f, 0.48f, 0.82f), 0.9f);
    private static final DustParticleOptions ABYSS_BLACK_RED = new DustParticleOptions(new Vector3f(0.28f, 0.02f, 0.06f), 1.0f);
    private static final DustParticleOptions CHARGE_CYAN = new DustParticleOptions(new Vector3f(0.3f, 0.92f, 0.86f), 1.05f);

    private AbyssalEffects() {
    }

    public static void spawnCharge(ServerLevel sl, Vec3 pos, double horizontalSpread, double verticalSpread) {
        AbyssalEffects.send(sl, (ParticleOptions)ParticleTypes.SOUL_FIRE_FLAME, pos, 3, horizontalSpread, verticalSpread, horizontalSpread, 0.01);
        AbyssalEffects.send(sl, (ParticleOptions)ParticleTypes.SOUL, pos, 2, horizontalSpread, verticalSpread, horizontalSpread, 0.02);
        AbyssalEffects.send(sl, (ParticleOptions)ParticleTypes.ASH, pos, 2, horizontalSpread, verticalSpread, horizontalSpread, 0.01);
        AbyssalEffects.send(sl, (ParticleOptions)ParticleTypes.SMOKE, pos, 1, horizontalSpread, verticalSpread, horizontalSpread, 0.02);
    }

    public static void spawnInfectionCloud(ServerLevel sl, Vec3 pos, double horizontalSpread, double verticalSpread) {
        AbyssalEffects.send(sl, (ParticleOptions)ParticleTypes.REVERSE_PORTAL, pos, 4, horizontalSpread, verticalSpread, horizontalSpread, 0.06);
        AbyssalEffects.send(sl, (ParticleOptions)ParticleTypes.SQUID_INK, pos, 3, horizontalSpread, verticalSpread, horizontalSpread, 0.0);
        AbyssalEffects.send(sl, (ParticleOptions)ParticleTypes.LARGE_SMOKE, pos, 2, horizontalSpread, verticalSpread, horizontalSpread, 0.02);
        AbyssalEffects.send(sl, (ParticleOptions)ParticleTypes.ASH, pos, 2, horizontalSpread, verticalSpread, horizontalSpread, 0.01);
    }

    public static void spawnFearBurst(ServerLevel sl, Vec3 pos, double horizontalSpread, double verticalSpread) {
        AbyssalEffects.send(sl, (ParticleOptions)ParticleTypes.SOUL, pos, 4, horizontalSpread, verticalSpread, horizontalSpread, 0.03);
        AbyssalEffects.send(sl, (ParticleOptions)ParticleTypes.SOUL_FIRE_FLAME, pos, 2, horizontalSpread, verticalSpread, horizontalSpread, 0.01);
        AbyssalEffects.send(sl, (ParticleOptions)ParticleTypes.SMOKE, pos, 3, horizontalSpread, verticalSpread, horizontalSpread, 0.04);
        AbyssalEffects.send(sl, (ParticleOptions)ParticleTypes.DAMAGE_INDICATOR, pos, 1, horizontalSpread, verticalSpread, horizontalSpread, 0.02);
    }

    public static void spawnImpact(ServerLevel sl, Vec3 pos, double horizontalSpread, double verticalSpread) {
        AbyssalEffects.send(sl, (ParticleOptions)ParticleTypes.EXPLOSION, pos, 1, horizontalSpread * 0.25, verticalSpread * 0.25, horizontalSpread * 0.25, 0.0);
        AbyssalEffects.send(sl, (ParticleOptions)ParticleTypes.LARGE_SMOKE, pos, 4, horizontalSpread, verticalSpread, horizontalSpread, 0.03);
        AbyssalEffects.send(sl, (ParticleOptions)ParticleTypes.ASH, pos, 5, horizontalSpread, verticalSpread, horizontalSpread, 0.02);
        AbyssalEffects.send(sl, (ParticleOptions)ParticleTypes.DAMAGE_INDICATOR, pos, 2, horizontalSpread, verticalSpread, horizontalSpread, 0.02);
    }

    public static void spawnRiftPillar(ServerLevel sl, double x, double y, double z) {
        for (int h = 0; h < 10; h += 2) {
            AbyssalEffects.send(sl, (ParticleOptions)ParticleTypes.SOUL_FIRE_FLAME, x, y + (double)h, z, 1, 0.3, 0.6, 0.3, 0.01);
            AbyssalEffects.send(sl, (ParticleOptions)ParticleTypes.SMOKE, x, y + (double)h, z, 1, 0.35, 0.6, 0.35, 0.02);
            AbyssalEffects.send(sl, (ParticleOptions)ParticleTypes.ASH, x, y + (double)h, z, 1, 0.4, 0.7, 0.4, 0.01);
        }
        AbyssalEffects.send(sl, (ParticleOptions)ParticleTypes.REVERSE_PORTAL, x, y + 5.0, z, 1, 0.25, 0.6, 0.25, 0.03);
    }

    public static void spawnBeam(ServerLevel sl, Vec3 start, Vec3 direction, int steps, double spacing) {
        Vec3 dir = direction.normalize();
        for (int i = 1; i <= steps; ++i) {
            Vec3 pos = start.add(dir.scale((double)i * spacing));
            AbyssalEffects.send(sl, (ParticleOptions)ParticleTypes.SOUL_FIRE_FLAME, pos, 1, 0.1, 0.1, 0.1, 0.01);
            AbyssalEffects.send(sl, (ParticleOptions)ParticleTypes.REVERSE_PORTAL, pos, 1, 0.15, 0.15, 0.15, 0.02);
            AbyssalEffects.send(sl, (ParticleOptions)ParticleTypes.SMOKE, pos, 1, 0.12, 0.12, 0.12, 0.01);
            if (i % 6 != 0) continue;
            AbyssalEffects.send(sl, (ParticleOptions)ParticleTypes.ASH, pos, 1, 0.15, 0.15, 0.15, 0.01);
        }
    }

    public static void spawnMeleeTelegraph(ServerLevel sl, Vec3 origin, Vec3 direction, double reach, double arcHalfWidth) {
        Vec3 forward = AbyssalEffects.horizontal(direction);
        Vec3 side = new Vec3(-forward.z, 0.0, forward.x);
        int points = 10;
        for (int i = -points; i <= points; ++i) {
            double ratio = (double)i / (double)points;
            Vec3 point = origin.add(forward.scale(reach)).add(side.scale(ratio * arcHalfWidth)).add(0.0, 0.12, 0.0);
            AbyssalEffects.send(sl, (ParticleOptions)DANGER_RED, point, 1, 0.02, 0.01, 0.02, 0.0);
            if (i % 4 != 0) continue;
            AbyssalEffects.send(sl, (ParticleOptions)ABYSS_BLACK_RED, point.add(0.0, 0.04, 0.0), 1, 0.02, 0.01, 0.02, 0.0);
        }
    }

    public static void spawnGroundCrackTelegraph(ServerLevel sl, Vec3 center, double radius, int age, int totalTicks) {
        double progress = totalTicks <= 0 ? 1.0 : Math.min(1.0, (double)age / (double)totalTicks);
        double ringRadius = Math.max(0.35, radius * (1.0 - progress * 0.55));
        int points = Math.max(12, (int)Math.ceil(radius * 8.0));
        for (int i = 0; i < points; ++i) {
            double angle = Math.PI * 2 * (double)i / (double)points;
            double x = center.x + Math.cos(angle) * ringRadius;
            double z = center.z + Math.sin(angle) * ringRadius;
            AbyssalEffects.send(sl, (ParticleOptions)DANGER_RED, x, center.y + 0.05, z, 1, 0.025, 0.0, 0.025, 0.0);
            if (i % 3 != 0) continue;
            AbyssalEffects.send(sl, (ParticleOptions)ParticleTypes.SMOKE, x, center.y + 0.04, z, 1, 0.025, 0.0, 0.025, 0.0);
        }
        AbyssalEffects.send(sl, (ParticleOptions)ABYSS_BLACK_RED, center.add(0.0, 0.08, 0.0), 3, radius * 0.18, 0.02, radius * 0.18, 0.0);
    }

    public static void spawnControlMist(ServerLevel sl, Vec3 center, double radius, double height) {
        AbyssalEffects.send(sl, (ParticleOptions)CONTROL_BLUE, center, 4, radius, height, radius, 0.0);
        AbyssalEffects.send(sl, (ParticleOptions)ParticleTypes.SCULK_SOUL, center, 3, radius * 0.7, height * 0.7, radius * 0.7, 0.01);
        AbyssalEffects.send(sl, (ParticleOptions)ParticleTypes.SQUID_INK, center, 2, radius * 0.85, height * 0.65, radius * 0.85, 0.0);
    }

    public static void spawnRangedCharge(ServerLevel sl, Vec3 start, Vec3 direction, double length) {
        Vec3 forward = direction.normalize();
        int samples = Math.max(4, (int)Math.ceil(length / 1.6));
        AbyssalEffects.send(sl, (ParticleOptions)CHARGE_CYAN, start, 4, 0.12, 0.12, 0.12, 0.0);
        for (int i = 1; i <= samples; ++i) {
            Vec3 point = start.add(forward.scale((double)i * (length / (double)samples)));
            AbyssalEffects.send(sl, (ParticleOptions)CHARGE_CYAN, point, 1, 0.035, 0.035, 0.035, 0.0);
            if (i % 3 != 0) continue;
            AbyssalEffects.send(sl, (ParticleOptions)DANGER_RED, point, 1, 0.025, 0.025, 0.025, 0.0);
        }
    }

    public static void spawnAftershock(ServerLevel sl, Vec3 center, double radius) {
        int points = Math.max(10, (int)Math.ceil(radius * 6.0));
        for (int i = 0; i < points; ++i) {
            double angle = Math.PI * 2 * (double)i / (double)points;
            double x = center.x + Math.cos(angle) * radius;
            double z = center.z + Math.sin(angle) * radius;
            AbyssalEffects.send(sl, (ParticleOptions)ParticleTypes.SONIC_BOOM, x, center.y + 0.04, z, 1, 0.0, 0.0, 0.0, 0.0);
            if (i % 2 != 0) continue;
            AbyssalEffects.send(sl, (ParticleOptions)ParticleTypes.ASH, x, center.y + 0.02, z, 1, 0.03, 0.0, 0.03, 0.0);
        }
    }

    public static void send(ServerLevel sl, ParticleOptions particle, Vec3 pos, int count, double xSpread, double ySpread, double zSpread, double speed) {
        AbyssalEffects.send(sl, particle, pos.x, pos.y, pos.z, count, xSpread, ySpread, zSpread, speed);
    }

    public static void send(ServerLevel sl, ParticleOptions particle, double x, double y, double z, int count, double xSpread, double ySpread, double zSpread, double speed) {
        int scaledCount = AbyssalConfig.scaledParticleCount(count);
        if (scaledCount <= 0) {
            return;
        }
        sl.sendParticles(particle, x, y, z, scaledCount, xSpread, ySpread, zSpread, speed);
    }

    public static void play(ServerLevel sl, Vec3 pos, SoundEvent sound, float volume, float pitch) {
        sl.playSound(null, BlockPos.containing((Position)pos), sound, SoundSource.HOSTILE, volume, pitch);
    }

    private static Vec3 horizontal(Vec3 direction) {
        Vec3 horizontal = new Vec3(direction.x, 0.0, direction.z);
        if (horizontal.lengthSqr() < 1.0E-4) {
            return new Vec3(0.0, 0.0, 1.0);
        }
        return horizontal.normalize();
    }
}

