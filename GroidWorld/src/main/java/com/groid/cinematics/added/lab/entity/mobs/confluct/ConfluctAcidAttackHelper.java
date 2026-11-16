/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.groid.cinematics.added.lab.iron.MagicManager
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Position
 *  net.minecraft.core.particles.BlockParticleOption
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.core.particles.SimpleParticleType
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.phys.Vec3
 *  org.joml.Vector3f
 */
package com.groid.cinematics.added.lab.entity.mobs.confluct;

import com.groid.cinematics.added.lab.api.utils.TOGeneralUtils;
import com.groid.cinematics.added.lab.entity.mobs.confluct.ConfluctAcidEntity;
import com.groid.cinematics.added.lab.entity.visual.flying_block_visual.TOFlyingBlockVisualEntity;
import com.groid.cinematics.added.lab.LabEntities;
import com.groid.cinematics.added.lab.LabParticles;
import com.groid.cinematics.added.lab.particle.charging_trail_depth.ChargingTrailDepthParticleOptions;
import com.groid.cinematics.added.lab.particle.custom_cozy_smoke.CustomCozySmokeParticleOptions;
import com.groid.cinematics.added.lab.iron.MagicManager;
import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class ConfluctAcidAttackHelper {
    public static final Vector3f ACID_GREEN = TOGeneralUtils.hexToVector3f(7591680);

    public static void spawnSlamFlyingBlocks(ConfluctAcidEntity entity, Vec3 impactPos) {
        if (entity.level().isClientSide) {
            return;
        }
        ArrayList<BlockState> nearbyBlocks = new ArrayList<BlockState>();
        BlockPos centerPos = BlockPos.containing((Position)impactPos).below();
        int searchRadius = 3;
        for (int x = -searchRadius; x <= searchRadius; ++x) {
            for (int z = -searchRadius; z <= searchRadius; ++z) {
                for (int y = -1; y <= 1; ++y) {
                    BlockPos checkPos = centerPos.offset(x, y, z);
                    BlockState blockState = entity.level().getBlockState(checkPos);
                    if (blockState.isAir() || blockState.liquid()) continue;
                    nearbyBlocks.add(blockState);
                }
            }
        }
        if (nearbyBlocks.isEmpty()) {
            return;
        }
        RandomSource rand = entity.getRandom();
        int blockCount = 10 + rand.nextInt(10);
        for (int i = 0; i < blockCount; ++i) {
            BlockState randomBlock = (BlockState)nearbyBlocks.get(rand.nextInt(nearbyBlocks.size()));
            TOFlyingBlockVisualEntity flyingBlock = new TOFlyingBlockVisualEntity((EntityType)LabEntities.FLYING_BLOCK.get(), entity.level(), 35 + rand.nextInt(20), randomBlock, true, 2, 1);
            double spawnOffsetX = (rand.nextDouble() - 0.5) * 2.0;
            double spawnOffsetZ = (rand.nextDouble() - 0.5) * 2.0;
            flyingBlock.setPos(impactPos.x + spawnOffsetX, impactPos.y, impactPos.z + spawnOffsetZ);
            double angle = rand.nextDouble() * 2.0 * Math.PI;
            double vx = Math.cos(angle) * (0.4 + rand.nextDouble() * 0.6) + (rand.nextDouble() - 0.5) * 0.3;
            double vy = 0.6 + rand.nextDouble() * 0.5 + (rand.nextDouble() - 0.5) * 0.2;
            double vz = Math.sin(angle) * (0.4 + rand.nextDouble() * 0.6) + (rand.nextDouble() - 0.5) * 0.3;
            flyingBlock.setDeltaMovement(vx, vy, vz);
            entity.level().addFreshEntity(flyingBlock);
        }
    }

    public static void spawnSlamBlockParticles(ConfluctAcidEntity entity, Vec3 impactPos, float radius) {
        if (entity.level().isClientSide) {
            return;
        }
        ArrayList<BlockState> nearbyBlocks = new ArrayList<BlockState>();
        BlockPos centerPos = BlockPos.containing((Position)impactPos);
        int searchRadius = (int)Math.ceil(radius) + 1;
        for (int x = -searchRadius; x <= searchRadius; ++x) {
            for (int z = -searchRadius; z <= searchRadius; ++z) {
                BlockPos checkPos = centerPos.offset(x, -1, z);
                BlockState blockState = entity.level().getBlockState(checkPos);
                if (blockState.isAir() || blockState.liquid()) continue;
                nearbyBlocks.add(blockState);
            }
        }
        if (nearbyBlocks.isEmpty()) {
            return;
        }
        RandomSource rand = entity.getRandom();
        int particleCount = 40 + rand.nextInt(40);
        for (int i = 0; i < particleCount; ++i) {
            double angle = rand.nextDouble() * 2.0 * Math.PI;
            double distance = rand.nextDouble() * (double)radius;
            double px = impactPos.x + Math.cos(angle) * distance;
            double py = impactPos.y + 0.1;
            double pz = impactPos.z + Math.sin(angle) * distance;
            BlockState randomBlock = (BlockState)nearbyBlocks.get(rand.nextInt(nearbyBlocks.size()));
            double distanceFraction = distance / (double)radius;
            double velocityMultiplier = 0.3 + (1.0 - distanceFraction) * 0.7;
            double vx = Math.cos(angle) * velocityMultiplier * (0.1 + rand.nextDouble() * 0.15);
            double vy = 0.35 + rand.nextDouble() * 0.65;
            double vz = Math.sin(angle) * velocityMultiplier * (0.1 + rand.nextDouble() * 0.15);
            MagicManager.spawnParticles((Level)entity.level(), (ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, randomBlock), (double)px, (double)py, (double)pz, (int)1, (double)vx, (double)vy, (double)vz, (double)0.05, (boolean)false);
        }
    }

    public static void spawnSlamElementBubbles(ConfluctAcidEntity entity, Vec3 impactPos, float radius) {
        if (entity.level().isClientSide) {
            return;
        }
        RandomSource rand = entity.getRandom();
        SimpleParticleType particle = switch (entity.getElement()) {
            default -> throw new IncompatibleClassChangeError();
            case FIRE -> ParticleTypes.LAVA;
            case AQUA -> (SimpleParticleType)LabParticles.WATER_BUBBLE_ENERGY_PARTICLE.get();
            case NATURE -> (SimpleParticleType)LabParticles.ACID_BUBBLE_ENERGY_PARTICLE.get();
        };
        int burstCount = 35 + rand.nextInt(20);
        for (int i = 0; i < burstCount; ++i) {
            double angle = rand.nextDouble() * 2.0 * Math.PI;
            double distance = rand.nextDouble() * (double)radius;
            double px = impactPos.x + Math.cos(angle) * distance;
            double py = impactPos.y + 0.1;
            double pz = impactPos.z + Math.sin(angle) * distance;
            double vx = (rand.nextDouble() - 0.5) * 0.15;
            double vy = 0.4 + rand.nextDouble() * 0.6;
            double vz = (rand.nextDouble() - 0.5) * 0.15;
            MagicManager.spawnParticles((Level)entity.level(), (ParticleOptions)particle, (double)px, (double)py, (double)pz, (int)1, (double)vx, (double)vy, (double)vz, (double)0.15, (boolean)false);
        }
        int ringCount = 20;
        for (int i = 0; i < ringCount; ++i) {
            double angle = Math.PI * 2 / (double)ringCount * (double)i;
            double px = impactPos.x + Math.cos(angle) * (double)radius;
            double py = impactPos.y + 0.15;
            double pz = impactPos.z + Math.sin(angle) * (double)radius;
            double vx = Math.cos(angle) * (0.08 + rand.nextDouble() * 0.1);
            double vy = 0.35 + rand.nextDouble() * 0.45;
            double vz = Math.sin(angle) * (0.08 + rand.nextDouble() * 0.1);
            MagicManager.spawnParticles((Level)entity.level(), (ParticleOptions)particle, (double)px, (double)py, (double)pz, (int)1, (double)vx, (double)vy, (double)vz, (double)0.1, (boolean)false);
        }
    }

    public static void spawnSlamDustClouds(ConfluctAcidEntity entity, Vec3 impactPos, float radius) {
        if (entity.level().isClientSide) {
            return;
        }
        RandomSource rand = entity.getRandom();
        int ringCount = 15;
        for (int i = 0; i < ringCount; ++i) {
            double angle = Math.PI * 2 / (double)ringCount * (double)i;
            double distance = (double)radius * 0.6 + rand.nextDouble() * ((double)radius * 0.4);
            Vec3 spawnPos = impactPos.add(Math.cos(angle) * distance, 0.2, Math.sin(angle) * distance);
            float size = 0.75f + rand.nextFloat() * 1.5f;
            float gravity = 0.02f + rand.nextFloat() * 0.025f;
            int age = 25 + rand.nextInt(20);
            double velX = Math.cos(angle) * (0.15 + rand.nextDouble() * 0.2);
            double velY = 0.05 + rand.nextDouble() * 0.1;
            double velZ = Math.sin(angle) * (0.15 + rand.nextDouble() * 0.2);
            MagicManager.spawnParticles((Level)entity.level(), (ParticleOptions)new CustomCozySmokeParticleOptions(size, gravity, age), (double)spawnPos.x, (double)spawnPos.y, (double)spawnPos.z, (int)1, (double)velX, (double)velY, (double)velZ, (double)0.0, (boolean)true);
        }
        int innerCount = 8;
        for (int i = 0; i < innerCount; ++i) {
            double angle = rand.nextDouble() * 2.0 * Math.PI;
            double distance = 1.5 + rand.nextDouble() * 1.0;
            Vec3 spawnPos = impactPos.add(Math.cos(angle) * distance, 0.1, Math.sin(angle) * distance);
            float size = 0.5f + rand.nextFloat() * 0.6f;
            float gravity = 0.018f + rand.nextFloat() * 0.02f;
            int age = 35 + rand.nextInt(25);
            double velX = (rand.nextDouble() - 0.5) * 0.1;
            double velY = 0.06 + rand.nextDouble() * 0.12;
            double velZ = (rand.nextDouble() - 0.5) * 0.1;
            MagicManager.spawnParticles((Level)entity.level(), (ParticleOptions)new CustomCozySmokeParticleOptions(size, gravity, age), (double)spawnPos.x, (double)spawnPos.y, (double)spawnPos.z, (int)1, (double)velX, (double)velY, (double)velZ, (double)0.0, (boolean)true);
        }
    }

    public static void spawnSwipeTrail(ConfluctAcidEntity entity, float progress, boolean rightSwipe) {
        if (entity.level().isClientSide) {
            return;
        }
        double swipeRadius = 3.5;
        float smokeMaxSize = 2.5f;
        float smokeMinSize = 1.25f;
        int smokeBaseCount = 2;
        int smokeExtraRandom = 2;
        int blockBaseCount = 12;
        int blockExtraRandom = 8;
        Vec3 entityPos = entity.position();
        Vec3 lookDir = entity.getLookAngle();
        Vec3 forward = new Vec3(lookDir.x, 0.0, lookDir.z).normalize();
        Vec3 right = forward.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
        double startAngle = rightSwipe ? 1.5707963267948966 : -1.5707963267948966;
        double angle = startAngle + (0.0 - startAngle) * (double)progress;
        double localX = Math.sin(angle) * swipeRadius;
        double localZ = Math.cos(angle) * swipeRadius;
        Vec3 trailPos = entityPos.add(right.scale(localX)).add(forward.scale(localZ)).add(0.0, 0.1, 0.0);
        RandomSource rand = entity.getRandom();
        float currentSize = smokeMaxSize - (smokeMaxSize - smokeMinSize) * progress;
        int smokeCount = smokeBaseCount + rand.nextInt(smokeExtraRandom);
        for (int i = 0; i < smokeCount; ++i) {
            float size = currentSize * (0.85f + rand.nextFloat() * 0.3f);
            float gravity = 0.015f + rand.nextFloat() * 0.015f;
            int age = 18 + rand.nextInt(12);
            double swipeDir = rightSwipe ? 1.0 : -1.0;
            double velX = right.x * (swipeDir * (0.06 + rand.nextDouble() * 0.08)) + (rand.nextDouble() - 0.5) * 0.05;
            double velY = 0.02 + rand.nextDouble() * 0.04;
            double velZ = right.z * (swipeDir * (0.06 + rand.nextDouble() * 0.08)) + (rand.nextDouble() - 0.5) * 0.05;
            MagicManager.spawnParticles((Level)entity.level(), (ParticleOptions)new CustomCozySmokeParticleOptions(size, gravity, age), (double)(trailPos.x + (rand.nextDouble() - 0.5) * 0.6), (double)trailPos.y, (double)(trailPos.z + (rand.nextDouble() - 0.5) * 0.6), (int)1, (double)velX, (double)velY, (double)velZ, (double)0.0, (boolean)false);
        }
        ConfluctAcidAttackHelper.spawnSwipeBlockParticles(entity, trailPos, blockBaseCount, blockExtraRandom);
    }

    private static void spawnSwipeBlockParticles(ConfluctAcidEntity entity, Vec3 trailPos, int baseCount, int extraRandom) {
        ArrayList<BlockState> nearbyBlocks = new ArrayList<BlockState>();
        BlockPos centerPos = BlockPos.containing((Position)trailPos).below();
        for (int x = -1; x <= 1; ++x) {
            for (int z = -1; z <= 1; ++z) {
                BlockPos checkPos = centerPos.offset(x, 0, z);
                BlockState blockState = entity.level().getBlockState(checkPos);
                if (blockState.isAir() || blockState.liquid()) continue;
                nearbyBlocks.add(blockState);
            }
        }
        if (nearbyBlocks.isEmpty()) {
            return;
        }
        RandomSource rand = entity.getRandom();
        int particleCount = baseCount + rand.nextInt(extraRandom);
        Vec3 entityCenter = entity.position().add(0.0, 0.1, 0.0);
        Vec3 outwardDir = trailPos.subtract(entityCenter);
        outwardDir = new Vec3(outwardDir.x, 0.0, outwardDir.z).normalize();
        for (int i = 0; i < particleCount; ++i) {
            BlockState randomBlock = (BlockState)nearbyBlocks.get(rand.nextInt(nearbyBlocks.size()));
            double horizontalSpeed = 0.55 + rand.nextDouble() * 0.65;
            double velX = outwardDir.x * horizontalSpeed + (rand.nextDouble() - 0.5) * 0.12;
            double velY = 0.35 + rand.nextDouble() * 0.45;
            double velZ = outwardDir.z * horizontalSpeed + (rand.nextDouble() - 0.5) * 0.5;
            MagicManager.spawnParticles((Level)entity.level(), (ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, randomBlock), (double)(trailPos.x + (rand.nextDouble() - 0.5) * 0.5), (double)trailPos.y, (double)(trailPos.z + (rand.nextDouble() - 0.5) * 0.5), (int)1, (double)velX, (double)velY, (double)velZ, (double)0.0, (boolean)false);
        }
    }

    public static void spawnLaserChargingParticles(ConfluctAcidEntity confluctAcid) {
        RandomSource rand = confluctAcid.getRandom();
        Vector3f c = confluctAcid.getElementColorVector3f();
        double radius = 4.0;
        int particleCount = 2;
        double targetX = confluctAcid.getX();
        double targetY = confluctAcid.getY() + (double)confluctAcid.getBbHeight() / 2.0;
        double targetZ = confluctAcid.getZ();
        for (int i = 0; i < particleCount; ++i) {
            double theta = rand.nextDouble() * 2.0 * Math.PI;
            double phi = Math.acos(2.0 * rand.nextDouble() - 1.0);
            double offsetX = radius * Math.sin(phi) * Math.cos(theta);
            double offsetY = radius * Math.sin(phi) * Math.sin(theta);
            double offsetZ = radius * Math.cos(phi);
            double spawnX = confluctAcid.getX() + offsetX;
            double spawnY = targetY + offsetY;
            double spawnZ = confluctAcid.getZ() + offsetZ;
            Level level = confluctAcid.level();
            if (!(level instanceof ServerLevel)) continue;
            ServerLevel serverLevel = (ServerLevel)level;
            serverLevel.sendParticles((ParticleOptions)new ChargingTrailDepthParticleOptions(c.x, c.y, c.z, 10, true, false, 0.85f), spawnX, spawnY, spawnZ, 0, targetX, targetY, targetZ, 1.0);
        }
    }

    public static void spawnLaserReleaseParticles(ConfluctAcidEntity confluctAcid) {
        RandomSource rand = confluctAcid.getRandom();
        Vector3f c = confluctAcid.getElementColorVector3f();
        double radius = 8.0;
        int particleCount = 3;
        double spawnX = confluctAcid.getX();
        double spawnY = confluctAcid.getY() + (double)confluctAcid.getBbHeight() / 2.0;
        double spawnZ = confluctAcid.getZ();
        for (int i = 0; i < particleCount; ++i) {
            double theta = rand.nextDouble() * 2.0 * Math.PI;
            double phi = Math.acos(2.0 * rand.nextDouble() - 1.0);
            double offsetX = radius * Math.sin(phi) * Math.cos(theta);
            double offsetY = radius * Math.sin(phi) * Math.sin(theta);
            double offsetZ = radius * Math.cos(phi);
            double targetX = confluctAcid.getX() + offsetX;
            double targetY = spawnY + offsetY;
            double targetZ = confluctAcid.getZ() + offsetZ;
            Level level = confluctAcid.level();
            if (!(level instanceof ServerLevel)) continue;
            ServerLevel serverLevel = (ServerLevel)level;
            serverLevel.sendParticles((ParticleOptions)new ChargingTrailDepthParticleOptions(c.x, c.y, c.z, 7, false, false, 0.85f), spawnX, spawnY, spawnZ, 0, targetX, targetY, targetZ, 1.0);
        }
    }

    public static void spawnSpinParticles(ConfluctAcidEntity entity, int animTick) {
        int s;
        double tanZ;
        double tanX;
        int age;
        float gravity;
        float size;
        Vec3 pos;
        double z;
        double x;
        double a;
        int i;
        if (entity.level().isClientSide) {
            return;
        }
        RandomSource rand = entity.getRandom();
        Vec3 center = entity.position().add(0.0, 0.1, 0.0);
        for (i = 0; i < 4; ++i) {
            a = Math.toRadians((double)(animTick - i * 2) * -18.0);
            x = center.x + Math.cos(a) * 3.0;
            z = center.z + Math.sin(a) * 3.0;
            pos = new Vec3(x, center.y, z);
            size = (1.0f - (float)i * 0.1f) * (0.85f + rand.nextFloat() * 0.3f);
            gravity = 0.015f + rand.nextFloat() * 0.015f;
            age = 10 + rand.nextInt(5);
            tanX = -Math.sin(a) * (0.06 + rand.nextDouble() * 0.04);
            tanZ = Math.cos(a) * (0.06 + rand.nextDouble() * 0.04);
            for (s = 0; s < 2 + rand.nextInt(2); ++s) {
                MagicManager.spawnParticles((Level)entity.level(), (ParticleOptions)new CustomCozySmokeParticleOptions(size, gravity, age), (double)(x + (rand.nextDouble() - 0.5) * 0.4), (double)pos.y, (double)(z + (rand.nextDouble() - 0.5) * 0.4), (int)1, (double)tanX, (double)(0.01 + rand.nextDouble() * 0.02), (double)tanZ, (double)0.0, (boolean)false);
            }
            ConfluctAcidAttackHelper.spawnSpinBlockParticles(entity, pos, 2, 2);
        }
        for (i = 0; i < 6; ++i) {
            a = Math.toRadians((double)(animTick - i * 2) * -27.0);
            x = center.x + Math.cos(a) * 5.0;
            z = center.z + Math.sin(a) * 5.0;
            pos = new Vec3(x, center.y, z);
            size = (1.4f - (float)i * 0.08f) * (0.85f + rand.nextFloat() * 0.3f);
            gravity = 0.015f + rand.nextFloat() * 0.015f;
            age = 10 + rand.nextInt(10);
            tanX = -Math.sin(a) * (0.08 + rand.nextDouble() * 0.06);
            tanZ = Math.cos(a) * (0.08 + rand.nextDouble() * 0.06);
            for (s = 0; s < 2 + rand.nextInt(3); ++s) {
                MagicManager.spawnParticles((Level)entity.level(), (ParticleOptions)new CustomCozySmokeParticleOptions(size, gravity, age), (double)(x + (rand.nextDouble() - 0.5) * 0.6), (double)pos.y, (double)(z + (rand.nextDouble() - 0.5) * 0.6), (int)1, (double)tanX, (double)(0.01 + rand.nextDouble() * 0.02), (double)tanZ, (double)0.0, (boolean)true);
            }
            ConfluctAcidAttackHelper.spawnSpinBlockParticles(entity, pos, 3, 3);
        }
    }

    private static void spawnSpinBlockParticles(ConfluctAcidEntity entity, Vec3 trailPos, int baseCount, int extraRandom) {
        ArrayList<BlockState> nearbyBlocks = new ArrayList<BlockState>();
        BlockPos centerPos = BlockPos.containing((Position)trailPos).below();
        for (int x = -1; x <= 1; ++x) {
            for (int z = -1; z <= 1; ++z) {
                BlockPos checkPos = centerPos.offset(x, 0, z);
                BlockState blockState = entity.level().getBlockState(checkPos);
                if (blockState.isAir() || blockState.liquid()) continue;
                nearbyBlocks.add(blockState);
            }
        }
        if (nearbyBlocks.isEmpty()) {
            return;
        }
        RandomSource rand = entity.getRandom();
        int particleCount = baseCount + rand.nextInt(extraRandom);
        Vec3 entityCenter = entity.position().add(0.0, 0.1, 0.0);
        Vec3 outwardDir = new Vec3(trailPos.subtract((Vec3)entityCenter).x, 0.0, trailPos.subtract((Vec3)entityCenter).z).normalize();
        for (int i = 0; i < particleCount; ++i) {
            BlockState randomBlock = (BlockState)nearbyBlocks.get(rand.nextInt(nearbyBlocks.size()));
            double horizontalSpeed = 0.55 + rand.nextDouble() * 0.65;
            double velX = outwardDir.x * horizontalSpeed + (rand.nextDouble() - 0.5) * 0.12;
            double velY = 0.35 + rand.nextDouble() * 0.45;
            double velZ = outwardDir.z * horizontalSpeed + (rand.nextDouble() - 0.5) * 0.5;
            MagicManager.spawnParticles((Level)entity.level(), (ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, randomBlock), (double)(trailPos.x + (rand.nextDouble() - 0.5) * 0.5), (double)trailPos.y, (double)(trailPos.z + (rand.nextDouble() - 0.5) * 0.5), (int)1, (double)velX, (double)velY, (double)velZ, (double)0.0, (boolean)false);
        }
    }

    public static void spawnSpinFlingBlocks(ConfluctAcidEntity entity) {
        if (entity.level().isClientSide) {
            return;
        }
        ArrayList<BlockState> nearbyBlocks = new ArrayList<BlockState>();
        BlockPos centerPos = BlockPos.containing((Position)entity.position()).below();
        for (int x = -2; x <= 2; ++x) {
            for (int z = -2; z <= 2; ++z) {
                BlockPos checkPos = centerPos.offset(x, 0, z);
                BlockState blockState = entity.level().getBlockState(checkPos);
                if (blockState.isAir() || blockState.liquid()) continue;
                nearbyBlocks.add(blockState);
            }
        }
        if (nearbyBlocks.isEmpty()) {
            return;
        }
        RandomSource rand = entity.getRandom();
        int blockCount = 1 + rand.nextInt(2);
        for (int i = 0; i < blockCount; ++i) {
            BlockState randomBlock = (BlockState)nearbyBlocks.get(rand.nextInt(nearbyBlocks.size()));
            TOFlyingBlockVisualEntity flyingBlock = new TOFlyingBlockVisualEntity((EntityType)LabEntities.FLYING_BLOCK.get(), entity.level(), 35 + rand.nextInt(20), randomBlock, true, 2, 1);
            double spawnAngle = rand.nextDouble() * 2.0 * Math.PI;
            double spawnX = entity.getX() + Math.cos(spawnAngle) * 3.0;
            double spawnZ = entity.getZ() + Math.sin(spawnAngle) * 3.0;
            flyingBlock.setPos(spawnX, entity.getY(), spawnZ);
            double outX = Math.cos(spawnAngle) * (0.5 + rand.nextDouble() * 0.5);
            double outZ = Math.sin(spawnAngle) * (0.5 + rand.nextDouble() * 0.5);
            double vy = 0.4 + rand.nextDouble() * 0.4;
            flyingBlock.setDeltaMovement(outX, vy, outZ);
            entity.level().addFreshEntity(flyingBlock);
        }
    }
}

