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

import com.groid.cinematics.added.lab.api.utils.TOGeneralUtils;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.ZaevorathBossEntity;
import com.groid.cinematics.added.lab.particle.glowing_enchantment.GlowingEnchantmentParticleOptions;
import com.groid.cinematics.added.lab.iron.MagicManager;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import org.joml.Vector3f;

public class ZaevorathRiftOfWaningMoonAnimatedParticle {
    private static final Vector3f COLOR_DARK = TOGeneralUtils.hexToVector3f(11513559);
    private static final Vector3f COLOR_MEDIUM = TOGeneralUtils.hexToVector3f(13618148);
    private static final Vector3f COLOR_LIGHT = TOGeneralUtils.hexToVector3f(15854289);
    private static final double PORTAL_Y = 21.0;

    public static void riftChargeAnimation(ZaevorathBossEntity zaevorath, int animTick) {
        if (zaevorath.level().isClientSide) {
            return;
        }
        RandomSource random = zaevorath.getRandom();
        if (animTick <= 65) {
            double progress = Math.min(1.0, (double)(animTick - 1) / 64.0);
            GlowingEnchantmentParticleOptions dark = new GlowingEnchantmentParticleOptions(COLOR_DARK, 0.17f, false, 10);
            GlowingEnchantmentParticleOptions medium = new GlowingEnchantmentParticleOptions(COLOR_MEDIUM, 0.13f, false, 7);
            GlowingEnchantmentParticleOptions light = new GlowingEnchantmentParticleOptions(COLOR_LIGHT, 0.1f, false, 5);
            ZaevorathRiftOfWaningMoonAnimatedParticle.spawnDescendingCurtain(zaevorath, progress, animTick, (ParticleOptions)dark, (ParticleOptions)medium, random);
            ZaevorathRiftOfWaningMoonAnimatedParticle.spawnPortalVortex(zaevorath, progress, animTick, (ParticleOptions)dark, (ParticleOptions)medium);
            ZaevorathRiftOfWaningMoonAnimatedParticle.spawnGravitationalArcs(zaevorath, progress, animTick, (ParticleOptions)medium, (ParticleOptions)light, random);
            ZaevorathRiftOfWaningMoonAnimatedParticle.spawnMidAirTidalRings(zaevorath, progress, animTick, (ParticleOptions)dark, (ParticleOptions)medium);
        }
        if (animTick > 65 && animTick <= 85) {
            GlowingEnchantmentParticleOptions dark = new GlowingEnchantmentParticleOptions(COLOR_DARK, 0.17f, false, 18);
            GlowingEnchantmentParticleOptions medium = new GlowingEnchantmentParticleOptions(COLOR_MEDIUM, 0.14f, false, 12);
            GlowingEnchantmentParticleOptions light = new GlowingEnchantmentParticleOptions(COLOR_LIGHT, 0.11f, false, 8);
            ZaevorathRiftOfWaningMoonAnimatedParticle.spawnWaveLaunchBurst(zaevorath, animTick, (ParticleOptions)dark, (ParticleOptions)medium, (ParticleOptions)light, random);
        }
    }

    private static void spawnDescendingCurtain(ZaevorathBossEntity zaevorath, double progress, int animTick, ParticleOptions dark, ParticleOptions medium, RandomSource random) {
        double portalY = zaevorath.getY() + 21.0;
        int curtainCount = 6 + (int)(progress * 6.0);
        double curtainRadius = 6.0 + progress * 14.0;
        for (int c = 0; c < curtainCount; ++c) {
            double baseAngle = (double)c / (double)curtainCount * Math.PI * 2.0 + (double)animTick * 0.03;
            double x = zaevorath.getX() + curtainRadius * Math.cos(baseAngle);
            double z = zaevorath.getZ() + curtainRadius * Math.sin(baseAngle);
            int strandHeight = 6 + (int)(progress * 14.0);
            for (int h = 0; h < strandHeight; ++h) {
                double heightOffset = ((double)animTick * 0.6 + (double)h * 1.4) % 23.0;
                double y = portalY - heightOffset;
                if (y < zaevorath.getY()) continue;
                double wobble = Math.sin((double)h * 0.7 + (double)animTick * 0.12 + (double)c) * 0.3;
                ParticleOptions p = h % 3 == 0 ? dark : medium;
                MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)p, (double)(x + wobble), (double)y, (double)(z + wobble), (int)1, (double)0.0, (double)(-0.07 - random.nextDouble() * 0.04), (double)0.0, (double)0.09, (boolean)true);
            }
        }
    }

    private static void spawnPortalVortex(ZaevorathBossEntity zaevorath, double progress, int animTick, ParticleOptions dark, ParticleOptions medium) {
        double portalY = zaevorath.getY() + 21.0;
        double vortexRadius = 3.0 + progress * 5.0;
        double spinSpeed = 0.18 + progress * 0.14;
        int vortexCount = 22 + (int)(progress * 18.0);
        for (int i = 0; i < vortexCount; ++i) {
            double angle = (double)i / (double)vortexCount * Math.PI * 2.0 + (double)animTick * spinSpeed;
            double spiralIn = vortexRadius * (1.0 - ((double)animTick * 0.08 + (double)i / (double)vortexCount) % 1.0 * 0.6);
            double x = zaevorath.getX() + spiralIn * Math.cos(angle);
            double z = zaevorath.getZ() + spiralIn * Math.sin(angle);
            double y = portalY + Math.sin(angle * 2.0 + (double)animTick * 0.1) * 1.2;
            ParticleOptions p = i % 5 == 0 ? dark : medium;
            MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)p, (double)x, (double)y, (double)z, (int)1, (double)0.0, (double)0.0, (double)0.0, (double)0.12, (boolean)true);
        }
        if (progress > 0.3) {
            double outerRadius = vortexRadius + 4.0 + progress * 4.0;
            int outerCount = 18 + (int)(progress * 12.0);
            for (int i = 0; i < outerCount; ++i) {
                double angle = (double)i / (double)outerCount * Math.PI * 2.0 - (double)animTick * spinSpeed * 0.7;
                double x = zaevorath.getX() + outerRadius * Math.cos(angle);
                double z = zaevorath.getZ() + outerRadius * Math.sin(angle);
                double y = portalY + Math.cos(angle + (double)animTick * 0.08) * 1.8;
                MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)dark, (double)x, (double)y, (double)z, (int)1, (double)0.0, (double)0.0, (double)0.0, (double)0.1, (boolean)true);
            }
        }
    }

    private static void spawnGravitationalArcs(ZaevorathBossEntity zaevorath, double progress, int animTick, ParticleOptions medium, ParticleOptions light, RandomSource random) {
        if (progress < 0.2) {
            return;
        }
        double arcProgress = (progress - 0.2) / 0.8;
        int arcCount = 4 + (int)(arcProgress * 4.0);
        double midHeight = 8.0 + arcProgress * 6.0;
        for (int a = 0; a < arcCount; ++a) {
            double arcBaseAngle = (double)a / (double)arcCount * Math.PI * 2.0 + (double)animTick * 0.04;
            double arcStartRadius = 3.0 + arcProgress * 5.0;
            int arcSteps = 8 + (int)(arcProgress * 8.0);
            for (int s = 0; s < arcSteps; ++s) {
                double t = (double)s / (double)arcSteps;
                double radius = arcStartRadius + t * (8.0 + arcProgress * 10.0);
                double heightAlongArc = midHeight * (1.0 - Math.pow(t - 0.5, 2.0) * 2.0);
                double angle = arcBaseAngle + t * 0.4;
                double x = zaevorath.getX() + radius * Math.cos(angle);
                double z = zaevorath.getZ() + radius * Math.sin(angle);
                double y = zaevorath.getY() + Math.max(0.1, heightAlongArc);
                double velX = Math.cos(angle) * 0.04;
                double velZ = Math.sin(angle) * 0.04;
                double velY = (0.5 - t) * 0.06;
                ParticleOptions p = s % 3 == 0 ? light : medium;
                MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)p, (double)x, (double)y, (double)z, (int)1, (double)velX, (double)velY, (double)velZ, (double)0.09, (boolean)true);
            }
        }
    }

    private static void spawnMidAirTidalRings(ZaevorathBossEntity zaevorath, double progress, int animTick, ParticleOptions dark, ParticleOptions medium) {
        if (progress < 0.35) {
            return;
        }
        double ringProgress = (progress - 0.35) / 0.65;
        int ringLayers = 2 + (int)(ringProgress * 3.0);
        for (int layer = 0; layer < ringLayers; ++layer) {
            double layerT = (double)layer / (double)ringLayers;
            double layerHeight = 4.0 + layerT * 17.0;
            double layerRadius = 4.0 + ringProgress * 9.0 + layerT * 3.0;
            double spinDir = layer % 2 == 0 ? 1.0 : -1.0;
            double spinOffset = (double)animTick * 0.09 * spinDir;
            int layerCount = 20 + (int)(ringProgress * 14.0);
            for (int i = 0; i < layerCount; ++i) {
                double angle = (double)i / (double)layerCount * Math.PI * 2.0 + spinOffset;
                double x = zaevorath.getX() + layerRadius * Math.cos(angle);
                double z = zaevorath.getZ() + layerRadius * Math.sin(angle);
                double y = zaevorath.getY() + layerHeight + Math.sin(angle * 3.0 + (double)animTick * 0.1) * 0.6;
                ParticleOptions p = i % 4 == 0 ? dark : medium;
                MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)p, (double)x, (double)y, (double)z, (int)1, (double)0.0, (double)0.0, (double)0.0, (double)0.11, (boolean)true);
            }
        }
    }

    private static void spawnWaveLaunchBurst(ZaevorathBossEntity zaevorath, int animTick, ParticleOptions dark, ParticleOptions medium, ParticleOptions light, RandomSource random) {
        double castProgress = (double)(animTick - 65) / 20.0;
        double portalY = zaevorath.getY() + 21.0;
        int heightLayers = 5;
        for (int layer = 0; layer < heightLayers; ++layer) {
            double layerT = (double)layer / (double)heightLayers;
            double layerHeight = layerT * 21.0;
            double expandRadius = 3.0 + castProgress * (12.0 + layerT * 10.0);
            double spinOffset = (double)animTick * (0.15 + layerT * 0.08) * (double)(layer % 2 == 0 ? 1 : -1);
            int layerCount = 20 + (int)(castProgress * 16.0);
            for (int i = 0; i < layerCount; ++i) {
                double angle = (double)i / (double)layerCount * Math.PI * 2.0 + spinOffset;
                double x = zaevorath.getX() + expandRadius * Math.cos(angle);
                double z = zaevorath.getZ() + expandRadius * Math.sin(angle);
                double y = zaevorath.getY() + layerHeight;
                double velX = Math.cos(angle) * (0.06 + castProgress * 0.08);
                double velZ = Math.sin(angle) * (0.06 + castProgress * 0.08);
                double velY = (layerT - 0.5) * 0.04;
                ParticleOptions p = layer % 3 == 0 ? dark : (layer % 3 == 1 ? medium : light);
                MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)p, (double)x, (double)y, (double)z, (int)1, (double)velX, (double)velY, (double)velZ, (double)0.1, (boolean)true);
            }
        }
        double edgeRadius = 14.0 + Math.sin((double)animTick * 0.4) * 3.0;
        int edgeCount = 24 + (int)(castProgress * 12.0);
        for (int i = 0; i < edgeCount; ++i) {
            double angle = (double)i / (double)edgeCount * Math.PI * 2.0 + (double)animTick * 0.2;
            double x = zaevorath.getX() + edgeRadius * Math.cos(angle);
            double z = zaevorath.getZ() + edgeRadius * Math.sin(angle);
            double velX = Math.cos(angle) * 0.05;
            double velZ = Math.sin(angle) * 0.05;
            double velY = -0.05 - random.nextDouble() * 0.06;
            MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)dark, (double)x, (double)portalY, (double)z, (int)1, (double)velX, (double)velY, (double)velZ, (double)0.11, (boolean)true);
        }
        if (castProgress > 0.5) {
            double cascadeProgress = (castProgress - 0.5) / 0.5;
            int cascadeCount = 8 + (int)(cascadeProgress * 14.0);
            for (int i = 0; i < cascadeCount; ++i) {
                double angle = random.nextDouble() * Math.PI * 2.0;
                double radius = 5.0 + random.nextDouble() * 16.0;
                double x = zaevorath.getX() + radius * Math.cos(angle);
                double z = zaevorath.getZ() + radius * Math.sin(angle);
                double startY = zaevorath.getY() + 4.0 + random.nextDouble() * 17.0;
                double velX = Math.cos(angle) * (0.04 + cascadeProgress * 0.06);
                double velZ = Math.sin(angle) * (0.04 + cascadeProgress * 0.06);
                ParticleOptions p = random.nextBoolean() ? medium : light;
                MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)p, (double)x, (double)startY, (double)z, (int)1, (double)velX, (double)(-0.1 - random.nextDouble() * 0.06), (double)velZ, (double)0.1, (boolean)true);
            }
        }
    }
}

