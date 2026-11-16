/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.groid.cinematics.added.lab.iron.MagicManager
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.level.Level
 *  org.joml.Vector3f
 */
package com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.animated_particle;

import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.ZaevorathBossEntity;
import com.groid.cinematics.added.lab.particle.glowing_enchantment.GlowingEnchantmentParticleOptions;
import com.groid.cinematics.added.lab.iron.MagicManager;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import org.joml.Vector3f;

public class ZaevorathDescentOfDecayAnimatedParticle {
    public static void descentChargeAnimation(ZaevorathBossEntity zaevorath, int animTick) {
        if (zaevorath.level().isClientSide) {
            return;
        }
        RandomSource random = zaevorath.getRandom();
        Vector3f color = zaevorath.getShieldColorVector3f();
        if (animTick <= 65) {
            double progress = Math.min(1.0, (double)(animTick - 1) / 64.0);
            GlowingEnchantmentParticleOptions glowParticle = new GlowingEnchantmentParticleOptions(color, 0.17f, false, 10);
            GlowingEnchantmentParticleOptions glowParticleShort = new GlowingEnchantmentParticleOptions(color, 0.12f, false, 6);
            ZaevorathDescentOfDecayAnimatedParticle.spawnGroundRing(zaevorath, progress, animTick, (ParticleOptions)glowParticle, (ParticleOptions)glowParticleShort, random);
            ZaevorathDescentOfDecayAnimatedParticle.spawnRisingStreaks(zaevorath, progress, animTick, (ParticleOptions)glowParticle, random);
            ZaevorathDescentOfDecayAnimatedParticle.spawnOrbitingRing(zaevorath, progress, animTick, (ParticleOptions)glowParticle, (ParticleOptions)glowParticleShort);
            ZaevorathDescentOfDecayAnimatedParticle.spawnUpwardBeam(zaevorath, progress, animTick, (ParticleOptions)glowParticle, (ParticleOptions)glowParticleShort, random);
        }
        if (animTick > 65 && animTick <= 85) {
            GlowingEnchantmentParticleOptions castParticle = new GlowingEnchantmentParticleOptions(color, 0.17f, false, 18);
            GlowingEnchantmentParticleOptions castParticleShort = new GlowingEnchantmentParticleOptions(color, 0.14f, false, 12);
            ZaevorathDescentOfDecayAnimatedParticle.spawnCastAnimation(zaevorath, animTick, (ParticleOptions)castParticle, (ParticleOptions)castParticleShort, random);
        }
    }

    private static void spawnGroundRing(ZaevorathBossEntity zaevorath, double progress, int animTick, ParticleOptions particle, ParticleOptions shortParticle, RandomSource random) {
        double ringRadius = 4.0 + progress * 9.0;
        double pulse = Math.sin((double)animTick * 0.4) * 0.7;
        ringRadius += pulse;
        int particlesInRing = 24 + (int)(progress * 18.0);
        for (int i = 0; i < particlesInRing; ++i) {
            double angle = (double)i / (double)particlesInRing * Math.PI * 2.0;
            double x = zaevorath.getX() + ringRadius * Math.cos(angle);
            double z = zaevorath.getZ() + ringRadius * Math.sin(angle);
            double y = zaevorath.getY() + 0.1;
            double velY = 0.04 + random.nextDouble() * 0.05;
            MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)particle, (double)x, (double)y, (double)z, (int)1, (double)0.0, (double)velY, (double)0.0, (double)0.1, (boolean)true);
        }
        if (progress > 0.3) {
            double innerRadius = 3.0 + progress * 4.0;
            double rotationOffset = (double)animTick * 0.12;
            int innerCount = 14 + (int)(progress * 10.0);
            for (int i = 0; i < innerCount; ++i) {
                double angle = (double)i / (double)innerCount * Math.PI * 2.0 - rotationOffset;
                double x = zaevorath.getX() + innerRadius * Math.cos(angle);
                double z = zaevorath.getZ() + innerRadius * Math.sin(angle);
                double y = zaevorath.getY() + 0.15;
                MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)shortParticle, (double)x, (double)y, (double)z, (int)1, (double)0.0, (double)0.03, (double)0.0, (double)0.08, (boolean)true);
            }
        }
    }

    private static void spawnRisingStreaks(ZaevorathBossEntity zaevorath, double progress, int animTick, ParticleOptions particle, RandomSource random) {
        if (progress < 0.2) {
            return;
        }
        int streakCount = 4 + (int)(progress * 4.0);
        double streakRadius = 5.0 + progress * 6.0;
        double maxHeight = 6.0 + progress * 17.0;
        for (int s = 0; s < streakCount; ++s) {
            double baseAngle = (double)s / (double)streakCount * Math.PI * 2.0 + (double)animTick * 0.06;
            double x = zaevorath.getX() + streakRadius * Math.cos(baseAngle);
            double z = zaevorath.getZ() + streakRadius * Math.sin(baseAngle);
            double segmentTop = maxHeight * ((double)(animTick % 10) / 10.0 + progress);
            int heightSteps = (int)(Math.min(segmentTop, maxHeight) / 1.2);
            for (int h = 0; h < heightSteps; ++h) {
                double y = zaevorath.getY() + (double)h * 1.2;
                double wobble = Math.sin((double)h * 0.8 + (double)animTick * 0.15) * 0.4;
                MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)particle, (double)(x + wobble), (double)y, (double)(z + wobble), (int)1, (double)0.0, (double)(0.05 + random.nextDouble() * 0.04), (double)0.0, (double)0.12, (boolean)true);
            }
        }
    }

    private static void spawnOrbitingRing(ZaevorathBossEntity zaevorath, double progress, int animTick, ParticleOptions particle, ParticleOptions shortParticle) {
        double orbitRadius = 6.0 + progress * 4.0;
        double orbitSpeed = 0.08 + progress * 0.1;
        double tiltAngle = 0.5235987755982988;
        double verticalCenter = 4.0 + progress * 3.0;
        int orbitParticles = 26 + (int)(progress * 14.0);
        for (int i = 0; i < orbitParticles; ++i) {
            double angle = (double)i / (double)orbitParticles * Math.PI * 2.0 + (double)animTick * orbitSpeed;
            double flatX = orbitRadius * Math.cos(angle);
            double flatZ = orbitRadius * Math.sin(angle);
            double flatY = orbitRadius * Math.sin(angle) * Math.sin(tiltAngle);
            double x = zaevorath.getX() + flatX;
            double y = zaevorath.getY() + verticalCenter + flatY;
            double z = zaevorath.getZ() + flatZ * Math.cos(tiltAngle);
            MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)particle, (double)x, (double)y, (double)z, (int)1, (double)0.0, (double)0.0, (double)0.0, (double)0.15, (boolean)true);
        }
        if (progress > 0.5) {
            double innerOrbitRadius = 4.0 + progress * 2.0;
            int innerCount = 18 + (int)(progress * 10.0);
            for (int i = 0; i < innerCount; ++i) {
                double angle = (double)i / (double)innerCount * Math.PI * 2.0 - (double)animTick * orbitSpeed * 1.3;
                double x = zaevorath.getX() + innerOrbitRadius * Math.cos(angle);
                double y = zaevorath.getY() + verticalCenter + 2.0 + innerOrbitRadius * 0.3 * Math.sin(angle);
                double z = zaevorath.getZ() + innerOrbitRadius * Math.sin(angle);
                MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)shortParticle, (double)x, (double)y, (double)z, (int)1, (double)0.0, (double)0.0, (double)0.0, (double)0.1, (boolean)true);
            }
        }
    }

    private static void spawnUpwardBeam(ZaevorathBossEntity zaevorath, double progress, int animTick, ParticleOptions particle, ParticleOptions shortParticle, RandomSource random) {
        if (progress < 0.4) {
            return;
        }
        double beamProgress = (progress - 0.4) / 0.6;
        double beamHeight = beamProgress * 21.0;
        int segments = (int)(beamHeight / 1.2);
        for (int s = 0; s < segments; ++s) {
            double y = zaevorath.getY() + (double)s * 1.2;
            double wobbleAngle = (double)s * 0.5 + (double)animTick * 0.2;
            double wobbleRadius = 0.6 - (double)s / (beamHeight + 1.0) * 0.5;
            double x = zaevorath.getX() + wobbleRadius * Math.cos(wobbleAngle);
            double z = zaevorath.getZ() + wobbleRadius * Math.sin(wobbleAngle);
            if (s % 2 == 0) {
                MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)particle, (double)x, (double)y, (double)z, (int)1, (double)0.0, (double)0.06, (double)0.0, (double)0.1, (boolean)true);
                continue;
            }
            MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)shortParticle, (double)x, (double)y, (double)z, (int)1, (double)0.0, (double)0.05, (double)0.0, (double)0.08, (boolean)true);
        }
        if (beamProgress > 0.7 && random.nextInt(3) == 0) {
            double tipY = zaevorath.getY() + beamHeight;
            for (int i = 0; i < 4; ++i) {
                double sparkX = zaevorath.getX() + (random.nextDouble() - 0.5) * 2.5;
                double sparkZ = zaevorath.getZ() + (random.nextDouble() - 0.5) * 2.5;
                MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)particle, (double)sparkX, (double)tipY, (double)sparkZ, (int)1, (double)((random.nextDouble() - 0.5) * 0.12), (double)0.09, (double)((random.nextDouble() - 0.5) * 0.12), (double)0.15, (boolean)true);
            }
        }
    }

    private static void spawnCastAnimation(ZaevorathBossEntity zaevorath, int animTick, ParticleOptions particle, ParticleOptions shortParticle, RandomSource random) {
        double castProgress = (double)(animTick - 65) / 20.0;
        double collapsingRadius = 13.0 * (1.0 - castProgress);
        if (collapsingRadius > 0.5) {
            int ringCount = 30;
            for (int i = 0; i < ringCount; ++i) {
                double angle = (double)i / (double)ringCount * Math.PI * 2.0 + (double)animTick * 0.2;
                double x = zaevorath.getX() + collapsingRadius * Math.cos(angle);
                double z = zaevorath.getZ() + collapsingRadius * Math.sin(angle);
                double y = zaevorath.getY() + 0.2;
                double velX = (zaevorath.getX() - x) * 0.04;
                double velZ = (zaevorath.getZ() - z) * 0.04;
                double velY = 0.08 + castProgress * 0.12;
                MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)particle, (double)x, (double)y, (double)z, (int)1, (double)velX, (double)velY, (double)velZ, (double)0.1, (boolean)true);
            }
        }
        double orbitRadius = 10.0 * (1.0 - castProgress * 0.8);
        double orbitSpeed = 0.25 + castProgress * 0.3;
        int orbitCount = 22;
        for (int i = 0; i < orbitCount; ++i) {
            double angle = (double)i / (double)orbitCount * Math.PI * 2.0 + (double)animTick * orbitSpeed;
            double x = zaevorath.getX() + orbitRadius * Math.cos(angle);
            double z = zaevorath.getZ() + orbitRadius * Math.sin(angle);
            double y = zaevorath.getY() + 4.0 + castProgress * 10.0;
            double velX = (zaevorath.getX() - x) * 0.05;
            double velZ = (zaevorath.getZ() - z) * 0.05;
            double velY = 0.12 + castProgress * 0.18;
            MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)particle, (double)x, (double)y, (double)z, (int)1, (double)velX, (double)velY, (double)velZ, (double)0.12, (boolean)true);
        }
        int beamSegments = 18;
        for (int s = 0; s < beamSegments; ++s) {
            double y = zaevorath.getY() + (double)s * 1.2;
            double wobbleAngle = (double)s * 0.5 + (double)animTick * 0.35;
            double wobbleRadius = 0.6 * (1.0 - castProgress * 0.7);
            double x = zaevorath.getX() + wobbleRadius * Math.cos(wobbleAngle);
            double z = zaevorath.getZ() + wobbleRadius * Math.sin(wobbleAngle);
            MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)(s % 2 == 0 ? particle : shortParticle), (double)x, (double)y, (double)z, (int)1, (double)0.0, (double)(0.07 + castProgress * 0.05), (double)0.0, (double)0.12, (boolean)true);
        }
        if (castProgress > 0.5) {
            int i;
            double burstProgress = (castProgress - 0.5) / 0.5;
            double portalY = zaevorath.getY() + 21.0;
            int burstCount = 12 + (int)(burstProgress * 16.0);
            for (i = 0; i < burstCount; ++i) {
                double angle = (double)i / (double)burstCount * Math.PI * 2.0 + (double)animTick * 0.15;
                double burstRadius = 2.0 + burstProgress * 8.0;
                double x = zaevorath.getX() + burstRadius * Math.cos(angle);
                double z = zaevorath.getZ() + burstRadius * Math.sin(angle);
                double velX = Math.cos(angle) * (0.08 + burstProgress * 0.1);
                double velZ = Math.sin(angle) * (0.08 + burstProgress * 0.1);
                double velY = (random.nextDouble() - 0.5) * 0.06;
                MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)particle, (double)x, (double)portalY, (double)z, (int)1, (double)velX, (double)velY, (double)velZ, (double)0.15, (boolean)true);
            }
            if (random.nextInt(2) == 0) {
                for (i = 0; i < 3; ++i) {
                    double sparkX = zaevorath.getX() + (random.nextDouble() - 0.5) * 3.0;
                    double sparkZ = zaevorath.getZ() + (random.nextDouble() - 0.5) * 3.0;
                    MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)shortParticle, (double)sparkX, (double)portalY, (double)sparkZ, (int)1, (double)((random.nextDouble() - 0.5) * 0.15), (double)((random.nextDouble() - 0.5) * 0.1), (double)((random.nextDouble() - 0.5) * 0.15), (double)0.18, (boolean)true);
                }
            }
        }
    }
}

