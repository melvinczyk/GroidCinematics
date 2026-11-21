/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.groid.cinematics.added.lab.iron.MagicManager
 *  com.groid.cinematics.added.lab.iron.ParticleHelper
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Direction
 *  net.minecraft.core.Direction$Axis
 *  net.minecraft.core.particles.BlockParticleOption
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.util.Mth
 *  net.minecraft.util.RandomSource
 *  net.minecraft.world.effect.MobEffect
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.ai.attributes.Attributes
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.BlockGetter
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.level.block.Blocks
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.level.levelgen.Heightmap$Types
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 *  net.minecraft.world.phys.shapes.VoxelShape
 *  org.joml.Vector3f
 */
package com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss;

import com.groid.cinematics.added.lab.entity.extended_projectiles.extended_wave.ExtendedWaveEntity;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.ZaevorathBossEntity;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.misc.IZaevorathDiscardable;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.misc.ZaevorathTargetVelocityTracker;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.catalytic_bolt.CatalyticBoltHomingEntity;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.catalytic_portal.CatalyticPortalEntity;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.catalytic_rain_field.CatalyticRainFieldEntity;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.catalytic_strike.CatalyticStrikeEntity;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.eruption_fireball.EruptionFireballEntity;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.rising_magma_rock.RisingMagmaRockEntity;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.rising_magma_spike.RisingMagmaSpikeEntity;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.zaevorath_head.ZaevorathHeadEntity;
import com.groid.cinematics.added.lab.entity.visual.attack_indicator.AttackIndicatorPathEntity;
import com.groid.cinematics.added.lab.entity.visual.attack_indicator.AttackIndicatorRadiusEntity;
import com.groid.cinematics.added.lab.entity.visual.flying_block_visual.TOFlyingBlockVisualEntity;
import com.groid.cinematics.added.lab.LabEffects;
import com.groid.cinematics.added.lab.LabEntities;
import com.groid.cinematics.added.lab.particle.animated_star.AnimatedStarAquaParticleOptions;
import com.groid.cinematics.added.lab.particle.animated_star.AnimatedStarFireParticleOptions;
import com.groid.cinematics.added.lab.particle.animated_star.AnimatedStarNatureParticleOptions;
import com.groid.cinematics.added.lab.particle.charging_trail.ChargingTrailParticleOptions;
import com.groid.cinematics.added.lab.particle.custom_cozy_smoke.CustomCozySmokeParticleOptions;
import com.groid.cinematics.added.lab.particle.glowing_enchantment.GlowingEnchantmentParticleOptions;
import com.groid.cinematics.added.lab.util.TravelopticsEffectBypass;
import com.groid.cinematics.added.lab.iron.MagicManager;
import com.groid.cinematics.added.lab.iron.ParticleHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Vector3f;

public class ZaevorathAttackHelper {
    private static int boltSpawnIndex = 0;
    private static int burrowedHeadIndex = 0;
    private static int burrowedBoltIndex = 0;
    private static final float catalyticStrikeDamageMultiplier = 0.15f;
    private static final float catalyticStrikeHpDamage = 0.15f;
    private static final float tailStompCatalyticPortalDamageMultiplier = 0.1f;
    private static final float tailStompCatalyticPortalHpDamage = 0.05f;
    private static final float homingCatalyticBoltDamageMultiplier = 0.1f;
    private static final float homingCatalyticBoltHpDamage = 0.1f;
    private static final float burrowedHeadDamageMultiplier = 0.25f;
    private static final float burrowedHeadHpDamage = 0.15f;
    private static final float burrowedStrikeBoltDamageMultiplier = 0.05f;
    private static final float burrowedStrikeBoltHpDamage = 0.05f;
    private static final float reappearanceOfRuinEruptionDamageMultiplier = 1.0f;
    private static final float eruptionRingHpDamage = 1.0f;
    private static final float eruptionLineArmsHpDamage = 0.5f;
    private static final float delugeRainFieldDamageMultiplier = 0.075f;
    private static final float delugeRainFieldHpDamage = 0.05f;
    private static final float tsunamiWaveDamageMultiplier = 0.5f;
    private static final float magmaRockDamageMultiplier = 0.3f;
    private static final float magmaRockHpDamage = 0.25f;
    private static final float magmaSpikeDamageMultiplier = 0.5f;
    private static final float magmaSpikeHpDamage = 0.35f;

    public static void spawnHeadSwipeFlyingBlocks(ZaevorathBossEntity zaevorath, int direction) {
        if (zaevorath.level().isClientSide) {
            return;
        }
        ArrayList<BlockState> nearbyBlocks = new ArrayList<BlockState>();
        BlockPos centerPos = new BlockPos((int)zaevorath.getX(), (int)zaevorath.getY(), (int)zaevorath.getZ());
        int searchRadius = 3;
        for (int x = -searchRadius; x <= searchRadius; ++x) {
            for (int z = -searchRadius; z <= searchRadius; ++z) {
                BlockPos checkPos = centerPos.offset(x, -1, z);
                BlockState blockState = zaevorath.level().getBlockState(checkPos);
                if (blockState.isAir() || blockState.liquid()) continue;
                nearbyBlocks.add(blockState);
            }
        }
        if (nearbyBlocks.isEmpty()) {
            return;
        }
        Vec3 bossPos = zaevorath.position();
        Vec3 lookDir = zaevorath.getLookAngle();
        Vec3 forward = new Vec3(lookDir.x, 0.0, lookDir.z).normalize();
        Vec3 right = forward.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
        double sideOffset = (double)direction * 8.0;
        double forwardOffset = direction == 0 ? 5.0 : 3.0;
        double heightOffset = 2.5 + zaevorath.getRandom().nextDouble() * 1.5;
        Vec3 spawnBase = bossPos.add(forward.scale(forwardOffset)).add(right.scale(sideOffset)).add(0.0, heightOffset, 0.0);
        int blockCount = direction == 0 ? 8 : 12;
        for (int i = 0; i < blockCount; ++i) {
            Vec3 sweepDir;
            BlockState randomBlock = (BlockState)nearbyBlocks.get(zaevorath.getRandom().nextInt(nearbyBlocks.size()));
            TOFlyingBlockVisualEntity flyingBlock = new TOFlyingBlockVisualEntity((EntityType)LabEntities.FLYING_BLOCK.get(), zaevorath.level(), 45 + zaevorath.getRandom().nextInt(35), randomBlock, true, 2, 1);
            double spawnX = spawnBase.x + (zaevorath.getRandom().nextDouble() - 0.5) * 4.0;
            double spawnY = spawnBase.y + (zaevorath.getRandom().nextDouble() - 0.5) * 1.5;
            double spawnZ = spawnBase.z + (zaevorath.getRandom().nextDouble() - 0.5) * 4.0;
            flyingBlock.setPos(spawnX, spawnY, spawnZ);
            double sweepSpeed = 0.5 + zaevorath.getRandom().nextDouble() * 0.7;
            double upwardSpeed = 0.4 + zaevorath.getRandom().nextDouble() * 0.5;
            double forwardDrift = (zaevorath.getRandom().nextDouble() - 0.3) * 0.4;
            if (direction == 0) {
                double randomSide = (zaevorath.getRandom().nextDouble() - 0.5) * 2.0;
                sweepDir = right.scale(randomSide * sweepSpeed).add(forward.scale(forwardDrift + 0.3)).add(0.0, upwardSpeed, 0.0);
            } else {
                sweepDir = right.scale((double)direction * sweepSpeed).add(forward.scale(forwardDrift)).add(0.0, upwardSpeed, 0.0);
                sweepDir = sweepDir.add((zaevorath.getRandom().nextDouble() - 0.5) * 0.3, (zaevorath.getRandom().nextDouble() - 0.5) * 0.2, (zaevorath.getRandom().nextDouble() - 0.5) * 0.3);
            }
            flyingBlock.setDeltaMovement(sweepDir.x, sweepDir.y, sweepDir.z);
            zaevorath.level().addFreshEntity(flyingBlock);
        }
    }

    public static void spawnHeadSwipeSmokeTrailContinuous(ZaevorathBossEntity zaevorath, double interpolatedSide) {
        if (zaevorath.level().isClientSide) {
            return;
        }
        Vec3 bossPos = zaevorath.position();
        Vec3 lookDir = zaevorath.getLookAngle();
        Vec3 forward = new Vec3(lookDir.x, 0.0, lookDir.z).normalize();
        Vec3 right = forward.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
        double normalizedSide = interpolatedSide / 8.0;
        double curvedForward = 8.0 - normalizedSide * normalizedSide * 3.5;
        Vec3 smokeBase = bossPos.add(forward.scale(curvedForward)).add(right.scale(interpolatedSide)).add(0.0, 0.1, 0.0);
        int smokeCount = 2 + zaevorath.getRandom().nextInt(2);
        for (int i = 0; i < smokeCount; ++i) {
            float size = 2.1f + zaevorath.getRandom().nextFloat() * 1.8f;
            float gravity = 0.008f + zaevorath.getRandom().nextFloat() * 0.012f;
            int age = 25 + zaevorath.getRandom().nextInt(15);
            double swipeDir = Math.signum(interpolatedSide);
            double velX = right.x * (swipeDir * (0.08 + zaevorath.getRandom().nextDouble() * 0.1)) + (zaevorath.getRandom().nextDouble() - 0.5) * 0.06;
            double velY = 0.02 + zaevorath.getRandom().nextDouble() * 0.04;
            double velZ = right.z * (swipeDir * (0.08 + zaevorath.getRandom().nextDouble() * 0.1)) + (zaevorath.getRandom().nextDouble() - 0.5) * 0.06;
            CustomCozySmokeParticleOptions smokeOptions = new CustomCozySmokeParticleOptions(size, gravity, age);
            MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)smokeOptions, (double)(smokeBase.x + (zaevorath.getRandom().nextDouble() - 0.5) * 2.0), (double)smokeBase.y, (double)(smokeBase.z + (zaevorath.getRandom().nextDouble() - 0.5) * 2.0), (int)1, (double)velX, (double)velY, (double)velZ, (double)0.0, (boolean)false);
        }
    }

    public static void spawnHeadSwipeFinalSmokeBurst(ZaevorathBossEntity zaevorath, int finalDirection) {
        if (zaevorath.level().isClientSide) {
            return;
        }
        Vec3 bossPos = zaevorath.position();
        Vec3 lookDir = zaevorath.getLookAngle();
        Vec3 forward = new Vec3(lookDir.x, 0.0, lookDir.z).normalize();
        Vec3 right = forward.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
        Vec3 burstCenter = bossPos.add(forward.scale(4.5)).add(right.scale((double)finalDirection * 8.0)).add(0.0, 0.1, 0.0);
        int smokeCount = 8 + zaevorath.getRandom().nextInt(5);
        for (int i = 0; i < smokeCount; ++i) {
            float size = 2.7f + zaevorath.getRandom().nextFloat() * 2.1f;
            float gravity = 0.005f + zaevorath.getRandom().nextFloat() * 0.01f;
            int age = 45 + zaevorath.getRandom().nextInt(30);
            double velX = right.x * ((double)finalDirection * (0.08 + zaevorath.getRandom().nextDouble() * 0.12)) + forward.x * (0.05 + zaevorath.getRandom().nextDouble() * 0.1) + (zaevorath.getRandom().nextDouble() - 0.5) * 0.1;
            double velY = 0.02 + zaevorath.getRandom().nextDouble() * 0.05;
            double velZ = right.z * ((double)finalDirection * (0.08 + zaevorath.getRandom().nextDouble() * 0.12)) + forward.z * (0.05 + zaevorath.getRandom().nextDouble() * 0.1) + (zaevorath.getRandom().nextDouble() - 0.5) * 0.1;
            CustomCozySmokeParticleOptions smokeOptions = new CustomCozySmokeParticleOptions(size, gravity, age);
            MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)smokeOptions, (double)(burstCenter.x + (zaevorath.getRandom().nextDouble() - 0.5) * 5.0), (double)burstCenter.y, (double)(burstCenter.z + (zaevorath.getRandom().nextDouble() - 0.5) * 5.0), (int)1, (double)velX, (double)velY, (double)velZ, (double)0.0, (boolean)false);
        }
    }

    public static void spawnTailStompFlyingBlocksBurst(ZaevorathBossEntity zaevorath, Vec3 tailPos) {
        if (zaevorath.level().isClientSide) {
            return;
        }
        ArrayList<BlockState> nearbyBlocks = new ArrayList<BlockState>();
        BlockPos centerPos = new BlockPos((int)tailPos.x, (int)tailPos.y - 1, (int)tailPos.z);
        int searchRadius = 3;
        for (int x = -searchRadius; x <= searchRadius; ++x) {
            for (int z = -searchRadius; z <= searchRadius; ++z) {
                for (int y = -1; y <= 1; ++y) {
                    BlockPos checkPos = centerPos.offset(x, y, z);
                    BlockState blockState = zaevorath.level().getBlockState(checkPos);
                    if (blockState.isAir() || blockState.liquid()) continue;
                    nearbyBlocks.add(blockState);
                }
            }
        }
        if (nearbyBlocks.isEmpty()) {
            return;
        }
        int blockCount = 20 + zaevorath.getRandom().nextInt(20);
        for (int i = 0; i < blockCount; ++i) {
            BlockState randomBlock = (BlockState)nearbyBlocks.get(zaevorath.getRandom().nextInt(nearbyBlocks.size()));
            TOFlyingBlockVisualEntity flyingBlock = new TOFlyingBlockVisualEntity((EntityType)LabEntities.FLYING_BLOCK.get(), zaevorath.level(), 40 + zaevorath.getRandom().nextInt(30), randomBlock, true, 3, 2);
            double spawnOffsetX = (zaevorath.getRandom().nextDouble() - 0.5) * 1.5;
            double spawnOffsetZ = (zaevorath.getRandom().nextDouble() - 0.5) * 1.5;
            flyingBlock.setPos(tailPos.x + spawnOffsetX, tailPos.y, tailPos.z + spawnOffsetZ);
            double angle = zaevorath.getRandom().nextDouble() * 2.0 * Math.PI;
            double horizontalSpeed = 0.6 + zaevorath.getRandom().nextDouble() * 0.8;
            double upwardSpeed = 0.7 + zaevorath.getRandom().nextDouble() * 0.6;
            double vx = Math.cos(angle) * horizontalSpeed;
            double vz = Math.sin(angle) * horizontalSpeed;
            double vy = upwardSpeed;
            flyingBlock.setDeltaMovement(vx += (zaevorath.getRandom().nextDouble() - 0.5) * 0.4, vy += (zaevorath.getRandom().nextDouble() - 0.5) * 0.3, vz += (zaevorath.getRandom().nextDouble() - 0.5) * 0.4);
            zaevorath.level().addFreshEntity(flyingBlock);
        }
    }

    public static void spawnTailStompTremorBlockParticles(ZaevorathBossEntity zaevorath, Vec3 tailPos, float radius) {
        if (zaevorath.level().isClientSide()) {
            return;
        }
        ArrayList<BlockState> nearbyBlocks = new ArrayList<BlockState>();
        BlockPos centerBlockPos = new BlockPos((int)tailPos.x, (int)tailPos.y, (int)tailPos.z);
        int searchRadius = (int)Math.ceil(radius) + 2;
        for (int x = -searchRadius; x <= searchRadius; ++x) {
            for (int z = -searchRadius; z <= searchRadius; ++z) {
                BlockPos checkPos = centerBlockPos.offset(x, -1, z);
                BlockState blockState = zaevorath.level().getBlockState(checkPos);
                if (blockState.isAir() || blockState.liquid()) continue;
                nearbyBlocks.add(blockState);
            }
        }
        if (nearbyBlocks.isEmpty()) {
            return;
        }
        int particleCount = 120 + zaevorath.getRandom().nextInt(60);
        for (int i = 0; i < particleCount; ++i) {
            double angle = zaevorath.getRandom().nextDouble() * 2.0 * Math.PI;
            double distance = zaevorath.getRandom().nextDouble() * (double)radius;
            double particleX = tailPos.x + Math.cos(angle) * distance;
            double particleZ = tailPos.z + Math.sin(angle) * distance;
            double particleY = tailPos.y + 0.1;
            BlockState randomBlock = (BlockState)nearbyBlocks.get(zaevorath.getRandom().nextInt(nearbyBlocks.size()));
            double distanceFromCenter = distance / (double)radius;
            double velocityMultiplier = 0.3 + (1.0 - distanceFromCenter) * 0.7;
            double velocityX = Math.cos(angle) * velocityMultiplier * (0.15 + zaevorath.getRandom().nextDouble() * 0.2);
            double velocityY = 0.4 + zaevorath.getRandom().nextDouble() * 0.8;
            double velocityZ = Math.sin(angle) * velocityMultiplier * (0.15 + zaevorath.getRandom().nextDouble() * 0.2);
            MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)new BlockParticleOption(ParticleTypes.BLOCK, randomBlock), (double)particleX, (double)particleY, (double)particleZ, (int)1, (double)velocityX, (double)velocityY, (double)velocityZ, (double)0.05, (boolean)false);
        }
    }

    public static void spawnTailStompCatalyticPortals(ZaevorathBossEntity zaevorath, LivingEntity target) {
        if (zaevorath.level().isClientSide || target == null || !target.isAlive()) {
            return;
        }
        Vec3 targetLook = target.getLookAngle();
        Vec3 targetForward = new Vec3(targetLook.x, 0.0, targetLook.z).normalize();
        Vec3 basePos = target.position().add(targetForward.scale(14.0));
        Vec3 right = targetForward.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
        double baseDamage = zaevorath.getAttributeValue(Attributes.ATTACK_DAMAGE);
        float scaledDamage = zaevorath.getDevourScaledPostAttack((float)baseDamage * 0.1f);
        float hpDamage = 0.05f;
        float portalRadius = 2.0f;
        double verticalOffset = 1.0;
        Vec3 middlePos = basePos.add(0.0, 8.0 + verticalOffset, 0.0);
        CatalyticPortalEntity middlePortal = new CatalyticPortalEntity(zaevorath.level(), middlePos.x, middlePos.y, middlePos.z, (LivingEntity)zaevorath, target, 40, scaledDamage, hpDamage, portalRadius, 1.0f, zaevorath.getShieldElement().value);
        zaevorath.level().addFreshEntity(middlePortal);
        Vec3 leftPos = basePos.add(right.scale(-5.0)).add(0.0, 6.0 + verticalOffset, 0.0);
        CatalyticPortalEntity leftPortal = new CatalyticPortalEntity(zaevorath.level(), leftPos.x, leftPos.y, leftPos.z, (LivingEntity)zaevorath, target, 20, scaledDamage, hpDamage, portalRadius, 1.0f, zaevorath.getShieldElement().value);
        zaevorath.level().addFreshEntity(leftPortal);
        Vec3 rightPos = basePos.add(right.scale(5.0)).add(0.0, 6.0 + verticalOffset, 0.0);
        CatalyticPortalEntity rightPortal = new CatalyticPortalEntity(zaevorath.level(), rightPos.x, rightPos.y, rightPos.z, (LivingEntity)zaevorath, target, 20, scaledDamage, hpDamage, portalRadius, 1.0f, zaevorath.getShieldElement().value);
        zaevorath.level().addFreshEntity(rightPortal);
        Vec3 farLeftPos = basePos.add(right.scale(-10.0)).add(0.0, 4.0 + verticalOffset, 0.0);
        CatalyticPortalEntity farLeftPortal = new CatalyticPortalEntity(zaevorath.level(), farLeftPos.x, farLeftPos.y, farLeftPos.z, (LivingEntity)zaevorath, target, 10, scaledDamage, hpDamage, portalRadius, 1.0f, zaevorath.getShieldElement().value);
        zaevorath.level().addFreshEntity(farLeftPortal);
        Vec3 farRightPos = basePos.add(right.scale(10.0)).add(0.0, 4.0 + verticalOffset, 0.0);
        CatalyticPortalEntity farRightPortal = new CatalyticPortalEntity(zaevorath.level(), farRightPos.x, farRightPos.y, farRightPos.z, (LivingEntity)zaevorath, target, 10, scaledDamage, hpDamage, portalRadius, 1.0f, zaevorath.getShieldElement().value);
        zaevorath.level().addFreshEntity(farRightPortal);
    }

    public static void spawnHeadSlamFlyingBlocks(ZaevorathBossEntity zaevorath) {
        if (zaevorath.level().isClientSide) {
            return;
        }
        ArrayList<BlockState> nearbyBlocks = new ArrayList<BlockState>();
        BlockPos centerPos = new BlockPos((int)zaevorath.getX(), (int)zaevorath.getY(), (int)zaevorath.getZ());
        int searchRadius = 3;
        for (int x = -searchRadius; x <= searchRadius; ++x) {
            for (int z = -searchRadius; z <= searchRadius; ++z) {
                BlockPos checkPos = centerPos.offset(x, -1, z);
                BlockState blockState = zaevorath.level().getBlockState(checkPos);
                if (blockState.isAir() || blockState.liquid()) continue;
                nearbyBlocks.add(blockState);
            }
        }
        if (nearbyBlocks.isEmpty()) {
            return;
        }
        Vec3 bossPos = zaevorath.position();
        Vec3 lookDir = zaevorath.getLookAngle();
        Vec3 forward = new Vec3(lookDir.x, 0.0, lookDir.z).normalize();
        Vec3 right = forward.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
        int blocksPerSide = 10;
        float forwardSpacing = 15.0f / (float)blocksPerSide;
        for (int side = 0; side < 2; ++side) {
            Vec3 sideDir = side == 0 ? right.scale(-1.0) : right;
            double sideOffset = 4.0;
            for (int i = 0; i < blocksPerSide; ++i) {
                BlockState randomBlock = (BlockState)nearbyBlocks.get(zaevorath.getRandom().nextInt(nearbyBlocks.size()));
                TOFlyingBlockVisualEntity flyingBlock = new TOFlyingBlockVisualEntity((EntityType)LabEntities.FLYING_BLOCK.get(), zaevorath.level(), 55 + zaevorath.getRandom().nextInt(35), randomBlock, true, 2, 1);
                Vec3 spawnPos = bossPos.add(forward.scale((double)((float)i * forwardSpacing) + 2.0)).add(sideDir.scale(sideOffset)).add(0.0, 0.5, 0.0);
                double randomX = (zaevorath.getRandom().nextDouble() - 0.5) * 0.8;
                double randomZ = (zaevorath.getRandom().nextDouble() - 0.5) * 0.8;
                flyingBlock.setPos(spawnPos.x + randomX, spawnPos.y, spawnPos.z + randomZ);
                double lateralSpeed = 0.3 + zaevorath.getRandom().nextDouble() * 0.8;
                double upwardSpeed = 0.9 + zaevorath.getRandom().nextDouble() * 0.6;
                double forwardSpeed = (zaevorath.getRandom().nextDouble() - 0.5) * 0.6;
                Vec3 velocity = sideDir.scale(lateralSpeed).add(forward.scale(forwardSpeed)).add(0.0, upwardSpeed, 0.0);
                velocity = velocity.add((zaevorath.getRandom().nextDouble() - 0.5) * 0.5, (zaevorath.getRandom().nextDouble() - 0.5) * 0.3, (zaevorath.getRandom().nextDouble() - 0.5) * 0.5);
                flyingBlock.setDeltaMovement(velocity.x, velocity.y, velocity.z);
                zaevorath.level().addFreshEntity(flyingBlock);
            }
        }
        int frontBlocks = 10;
        double arcAngle = 1.2566370614359172;
        for (int i = 0; i < frontBlocks; ++i) {
            BlockState randomBlock = (BlockState)nearbyBlocks.get(zaevorath.getRandom().nextInt(nearbyBlocks.size()));
            TOFlyingBlockVisualEntity flyingBlock = new TOFlyingBlockVisualEntity((EntityType)LabEntities.FLYING_BLOCK.get(), zaevorath.level(), 40 + zaevorath.getRandom().nextInt(30), randomBlock, true, 2, 1);
            double angleOffset = ((double)i / (double)(frontBlocks - 1) - 0.5) * arcAngle;
            Vec3 arcDirection = forward.yRot((float)angleOffset);
            Vec3 spawnPos = bossPos.add(arcDirection.scale(12.0 + zaevorath.getRandom().nextDouble() * 3.0)).add((zaevorath.getRandom().nextDouble() - 0.5) * 2.0, 0.5, (zaevorath.getRandom().nextDouble() - 0.5) * 2.0);
            flyingBlock.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
            double forwardSpeed = 0.2 + zaevorath.getRandom().nextDouble() * 0.7;
            double upwardSpeed = 0.9 + zaevorath.getRandom().nextDouble() * 0.7;
            Vec3 velocity = arcDirection.scale(forwardSpeed).add(0.0, upwardSpeed, 0.0);
            velocity = velocity.add((zaevorath.getRandom().nextDouble() - 0.5) * 0.5, (zaevorath.getRandom().nextDouble() - 0.5) * 0.2, (zaevorath.getRandom().nextDouble() - 0.5) * 0.5);
            flyingBlock.setDeltaMovement(velocity.x, velocity.y, velocity.z);
            zaevorath.level().addFreshEntity(flyingBlock);
        }
    }

    public static void spawnHeadSlamDustClouds(ZaevorathBossEntity zaevorath) {
        if (zaevorath.level().isClientSide) {
            return;
        }
        Vec3 bossPos = zaevorath.position();
        Vec3 lookDir = zaevorath.getLookAngle();
        Vec3 forward = new Vec3(lookDir.x, 0.0, lookDir.z).normalize();
        Vec3 right = forward.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
        int dustPerSide = 10;
        float forwardSpacing = 15.0f / (float)dustPerSide;
        for (int side = 0; side < 2; ++side) {
            Vec3 sideDir = side == 0 ? right.scale(-1.0) : right;
            double sideOffset = 4.0;
            for (int i = 0; i < dustPerSide; ++i) {
                Vec3 spawnPos = bossPos.add(forward.scale((double)((float)i * forwardSpacing) + 2.0)).add(sideDir.scale(sideOffset)).add((zaevorath.getRandom().nextDouble() - 0.5) * 2.5, 0.3, (zaevorath.getRandom().nextDouble() - 0.5) * 2.5);
                int particleCount = 3 + zaevorath.getRandom().nextInt(4);
                for (int p = 0; p < particleCount; ++p) {
                    float size = 1.8f + zaevorath.getRandom().nextFloat() * 3.2f;
                    float gravity = 0.015f + zaevorath.getRandom().nextFloat() * 0.035f;
                    int age = 45 + zaevorath.getRandom().nextInt(40);
                    double velX = sideDir.x * (0.15 + zaevorath.getRandom().nextDouble() * 0.2);
                    double velY = 0.04 + zaevorath.getRandom().nextDouble() * 0.12;
                    double velZ = sideDir.z * (0.15 + zaevorath.getRandom().nextDouble() * 0.2);
                    CustomCozySmokeParticleOptions smokeOptions = new CustomCozySmokeParticleOptions(size, gravity, age);
                    MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)smokeOptions, (double)spawnPos.x, (double)spawnPos.y, (double)spawnPos.z, (int)1, (double)(velX += (zaevorath.getRandom().nextDouble() - 0.5) * 0.1), (double)velY, (double)(velZ += (zaevorath.getRandom().nextDouble() - 0.5) * 0.1), (double)0.0, (boolean)false);
                }
            }
        }
        int interiorDustCount = 25;
        for (int i = 0; i < interiorDustCount; ++i) {
            double forwardDist = zaevorath.getRandom().nextDouble() * 14.0 + 2.0;
            double sideDist = (zaevorath.getRandom().nextDouble() - 0.5) * 7.0;
            Vec3 spawnPos = bossPos.add(forward.scale(forwardDist)).add(right.scale(sideDist)).add((zaevorath.getRandom().nextDouble() - 0.5) * 1.5, 0.3, (zaevorath.getRandom().nextDouble() - 0.5) * 1.5);
            int particleCount = 2 + zaevorath.getRandom().nextInt(3);
            for (int p = 0; p < particleCount; ++p) {
                float size = 1.5f + zaevorath.getRandom().nextFloat() * 2.8f;
                float gravity = 0.02f + zaevorath.getRandom().nextFloat() * 0.03f;
                int age = 40 + zaevorath.getRandom().nextInt(35);
                double velX = 0.0;
                double velY = 0.03 + zaevorath.getRandom().nextDouble() * 0.08;
                double velZ = 0.0;
                CustomCozySmokeParticleOptions smokeOptions = new CustomCozySmokeParticleOptions(size, gravity, age);
                MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)smokeOptions, (double)spawnPos.x, (double)spawnPos.y, (double)spawnPos.z, (int)1, (double)velX, (double)velY, (double)velZ, (double)0.0, (boolean)false);
            }
        }
        int backDustCount = 8;
        for (int i = 0; i < backDustCount; ++i) {
            Vec3 spawnPos = bossPos.add(forward.scale(zaevorath.getRandom().nextDouble() * 2.0)).add((zaevorath.getRandom().nextDouble() - 0.5) * 5.0, 0.3, (zaevorath.getRandom().nextDouble() - 0.5) * 5.0);
            int particleCount = 3 + zaevorath.getRandom().nextInt(3);
            for (int p = 0; p < particleCount; ++p) {
                float size = 2.2f + zaevorath.getRandom().nextFloat() * 3.5f;
                float gravity = 0.012f + zaevorath.getRandom().nextFloat() * 0.028f;
                int age = 55 + zaevorath.getRandom().nextInt(45);
                double velX = 0.0;
                double velY = 0.03 + zaevorath.getRandom().nextDouble() * 0.09;
                double velZ = 0.0;
                CustomCozySmokeParticleOptions smokeOptions = new CustomCozySmokeParticleOptions(size, gravity, age);
                MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)smokeOptions, (double)spawnPos.x, (double)spawnPos.y, (double)spawnPos.z, (int)1, (double)velX, (double)velY, (double)velZ, (double)0.0, (boolean)false);
            }
        }
        int frontDustCount = 8;
        double arcAngle = 1.2566370614359172;
        for (int i = 0; i < frontDustCount; ++i) {
            double angleOffset = ((double)i / (double)(frontDustCount - 1) - 0.5) * arcAngle;
            Vec3 arcDirection = forward.yRot((float)angleOffset);
            Vec3 spawnPos = bossPos.add(arcDirection.scale(12.0 + zaevorath.getRandom().nextDouble() * 3.5)).add((zaevorath.getRandom().nextDouble() - 0.5) * 3.0, 0.3, (zaevorath.getRandom().nextDouble() - 0.5) * 3.0);
            int particleCount = 4 + zaevorath.getRandom().nextInt(4);
            for (int p = 0; p < particleCount; ++p) {
                float size = 2.0f + zaevorath.getRandom().nextFloat() * 3.5f;
                float gravity = 0.015f + zaevorath.getRandom().nextFloat() * 0.035f;
                int age = 50 + zaevorath.getRandom().nextInt(40);
                double velX = arcDirection.x * (0.18 + zaevorath.getRandom().nextDouble() * 0.22);
                double velY = 0.05 + zaevorath.getRandom().nextDouble() * 0.14;
                double velZ = arcDirection.z * (0.18 + zaevorath.getRandom().nextDouble() * 0.22);
                CustomCozySmokeParticleOptions smokeOptions = new CustomCozySmokeParticleOptions(size, gravity, age);
                MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)smokeOptions, (double)spawnPos.x, (double)spawnPos.y, (double)spawnPos.z, (int)1, (double)(velX += (zaevorath.getRandom().nextDouble() - 0.5) * 0.12), (double)velY, (double)(velZ += (zaevorath.getRandom().nextDouble() - 0.5) * 0.12), (double)0.0, (boolean)false);
            }
        }
    }

    public static void spawnTailStompDustClouds(ZaevorathBossEntity zaevorath, Vec3 tailPos) {
        CustomCozySmokeParticleOptions smokeOptions;
        double velZ;
        double velY;
        double velX;
        float gravity;
        if (zaevorath.level().isClientSide()) {
            return;
        }
        float radius = 9.5f;
        int dustRingCount = 18;
        for (int i = 0; i < dustRingCount; ++i) {
            double angle = Math.PI * 2 / (double)dustRingCount * (double)i;
            double distance = 3.0 + zaevorath.getRandom().nextDouble() * 3.5;
            Vec3 spawnPos = tailPos.add(Math.cos(angle) * distance, 0.2, Math.sin(angle) * distance);
            int particleCount = 1 + zaevorath.getRandom().nextInt(2);
            for (int p = 0; p < particleCount; ++p) {
                float size = 1.5f + zaevorath.getRandom().nextFloat() * 1.5f;
                gravity = 0.02f + zaevorath.getRandom().nextFloat() * 0.03f;
                int age = 50 + zaevorath.getRandom().nextInt(40);
                velX = Math.cos(angle) * (0.2 + zaevorath.getRandom().nextDouble() * 0.25);
                velY = 0.05 + zaevorath.getRandom().nextDouble() * 0.15;
                velZ = Math.sin(angle) * (0.2 + zaevorath.getRandom().nextDouble() * 0.25);
                smokeOptions = new CustomCozySmokeParticleOptions(size, gravity, age);
                MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)smokeOptions, (double)spawnPos.x, (double)spawnPos.y, (double)spawnPos.z, (int)1, (double)velX, (double)velY, (double)velZ, (double)0.0, (boolean)false);
            }
        }
        int centerDustCount = 12;
        for (int i = 0; i < centerDustCount; ++i) {
            Vec3 spawnPos = tailPos.add((zaevorath.getRandom().nextDouble() - 0.5) * 2.5, 0.1, (zaevorath.getRandom().nextDouble() - 0.5) * 2.5);
            int particleCount = 2 + zaevorath.getRandom().nextInt(2);
            for (int p = 0; p < particleCount; ++p) {
                float size = 1.8f + zaevorath.getRandom().nextFloat() * 2.2f;
                float gravity2 = 0.015f + zaevorath.getRandom().nextFloat() * 0.025f;
                int age = 60 + zaevorath.getRandom().nextInt(45);
                double velX2 = (zaevorath.getRandom().nextDouble() - 0.5) * 0.15;
                double velY2 = 0.08 + zaevorath.getRandom().nextDouble() * 0.2;
                double velZ2 = (zaevorath.getRandom().nextDouble() - 0.5) * 0.15;
                CustomCozySmokeParticleOptions smokeOptions2 = new CustomCozySmokeParticleOptions(size, gravity2, age);
                MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)smokeOptions2, (double)spawnPos.x, (double)spawnPos.y, (double)spawnPos.z, (int)1, (double)velX2, (double)velY2, (double)velZ2, (double)0.0, (boolean)false);
            }
        }
        int scatteredCount = 25;
        for (int i = 0; i < scatteredCount; ++i) {
            double angle = zaevorath.getRandom().nextDouble() * 2.0 * Math.PI;
            double distance = zaevorath.getRandom().nextDouble() * (double)radius;
            Vec3 spawnPos = tailPos.add(Math.cos(angle) * distance, 0.15, Math.sin(angle) * distance);
            float size = 2.0f + zaevorath.getRandom().nextFloat() * 1.5f;
            gravity = 0.025f + zaevorath.getRandom().nextFloat() * 0.035f;
            int age = 45 + zaevorath.getRandom().nextInt(35);
            velX = (zaevorath.getRandom().nextDouble() - 0.5) * 0.1;
            velY = 0.04 + zaevorath.getRandom().nextDouble() * 0.1;
            velZ = (zaevorath.getRandom().nextDouble() - 0.5) * 0.1;
            smokeOptions = new CustomCozySmokeParticleOptions(size, gravity, age);
            MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)smokeOptions, (double)spawnPos.x, (double)spawnPos.y, (double)spawnPos.z, (int)1, (double)velX, (double)velY, (double)velZ, (double)0.0, (boolean)false);
        }
    }

    public static void spawnRandomCatalyticStrike(ZaevorathBossEntity zaevorath) {
        if (zaevorath.level().isClientSide) {
            return;
        }
        Vec3 bossPos = zaevorath.position();
        LivingEntity target = zaevorath.getTarget();
        double MIN_RADIUS = 8.0;
        double MAX_RADIUS = 32.0;
        double TARGET_EXCLUSION_RADIUS = 8.0;
        Vec3 strikePos = null;
        for (int attempt = 0; attempt < 5; ++attempt) {
            double distanceToTarget;
            double angle = zaevorath.getRandom().nextDouble() * Math.PI * 2.0;
            double distance = 8.0 + zaevorath.getRandom().nextDouble() * 24.0;
            double offsetX = Math.cos(angle) * (distance += (zaevorath.getRandom().nextDouble() - 0.5) * 3.0);
            double offsetZ = Math.sin(angle) * distance;
            offsetX = (double)Math.round(offsetX / 2.5) * 2.5 + (zaevorath.getRandom().nextDouble() - 0.5);
            offsetZ = (double)Math.round(offsetZ / 2.5) * 2.5 + (zaevorath.getRandom().nextDouble() - 0.5);
            Vec3 potentialPos = new Vec3(bossPos.x + offsetX, zaevorath.getY(), bossPos.z + offsetZ);
            if (target != null && target.isAlive() && (distanceToTarget = potentialPos.distanceTo(target.position())) < 8.0) continue;
            strikePos = potentialPos;
            break;
        }
        if (strikePos == null) {
            return;
        }
        CatalyticStrikeEntity strike = new CatalyticStrikeEntity((EntityType)LabEntities.CATALYTIC_STRIKE.get(), zaevorath.level());
        strike.setPos(strikePos.x, strikePos.y, strikePos.z);
        strike.setElement(zaevorath.getShieldElement().value);
        strike.setOwner((LivingEntity)zaevorath);
        double baseDamage = zaevorath.getAttributeValue(Attributes.ATTACK_DAMAGE);
        float scaledDamage = zaevorath.getDevourScaledPostAttack((float)baseDamage * 0.15f);
        strike.setDamage(scaledDamage);
        strike.setHpDamage(0.15f);
        strike.setWidth(3.5f);
        strike.setHeight(48.0f);
        strike.setBaseAmplifier(0);
        zaevorath.level().addFreshEntity(strike);
    }

    public static void spawnCatalyticStrike(ZaevorathBossEntity zaevorath, LivingEntity target) {
        if (zaevorath.level().isClientSide || target == null) {
            return;
        }
        Vec3 predictedPos = ZaevorathAttackHelper.calculatePredictedStrikePosition(zaevorath, target);
        CatalyticStrikeEntity strike = new CatalyticStrikeEntity((EntityType)LabEntities.CATALYTIC_STRIKE.get(), zaevorath.level());
        strike.setPos(predictedPos.x, zaevorath.getY(), predictedPos.z);
        strike.setElement(zaevorath.getShieldElement().value);
        strike.setOwner((LivingEntity)zaevorath);
        double baseDamage = zaevorath.getAttributeValue(Attributes.ATTACK_DAMAGE);
        float attackDamage = (float)(baseDamage * (double)0.15f);
        float scaledDamage = zaevorath.getDevourScaledPostAttack(attackDamage);
        strike.setDamage(scaledDamage);
        strike.setHpDamage(0.15f);
        strike.setWidth(3.0f);
        strike.setHeight(32.0f);
        strike.setBaseAmplifier(0);
        zaevorath.level().addFreshEntity(strike);
    }

    private static Vec3 calculatePredictedStrikePosition(ZaevorathBossEntity zaevorath, LivingEntity target) {
        Vec3 currentPos = target.position();
        Vec3 averageVelocity = ZaevorathTargetVelocityTracker.getAverageTargetVelocity(zaevorath);
        Vec3 basePrediction = currentPos.add(averageVelocity.scale(15.0));
        double currentSpeed = averageVelocity.length() * 20.0;
        double accuracyMultiplier = currentSpeed < 2.0 ? 1.0 : (currentSpeed < 5.0 ? 0.95 : (currentSpeed < 8.0 ? 0.85 : 0.75));
        Vec3 predictionOffset = basePrediction.subtract(currentPos).scale(accuracyMultiplier);
        Vec3 finalPrediction = currentPos.add(predictionOffset);
        Vec3 offsetFromCurrent = finalPrediction.subtract(currentPos);
        double distance = offsetFromCurrent.length();
        if (distance > 12.0) {
            offsetFromCurrent = offsetFromCurrent.normalize().scale(12.0);
            finalPrediction = currentPos.add(offsetFromCurrent);
        }
        return finalPrediction;
    }

    public static void spawnLaserAimParticle(ZaevorathBossEntity zaevorath) {
        if (zaevorath.level().isClientSide) {
            return;
        }
        Vec3 eyePos = zaevorath.getEyePosition();
        Vec3 lookDir = zaevorath.getLookAngle();
        Vec3 particlePos = eyePos.add(lookDir.scale(4.0)).add(0.0, 1.5, 0.0);
        float size = 3.0f;
        int lifetime = 15;
        Object particle = switch (zaevorath.getShieldElement().value) {
            case 0 -> new AnimatedStarNatureParticleOptions(size, lifetime);
            case 1 -> new AnimatedStarFireParticleOptions(size, lifetime);
            case 2 -> new AnimatedStarAquaParticleOptions(size, lifetime);
            default -> new AnimatedStarFireParticleOptions(size, lifetime);
        };
        MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)particle, (double)particlePos.x, (double)particlePos.y, (double)particlePos.z, (int)1, (double)0.0, (double)0.0, (double)0.0, (double)0.0, (boolean)false);
    }

    public static void spawnHomingCatalyticBolt(ZaevorathBossEntity zaevorath, LivingEntity target) {
        if (zaevorath.level().isClientSide || target == null || !target.isAlive()) {
            return;
        }
        Vec3 bossPos = zaevorath.position();
        Vec3 lookDir = zaevorath.getLookAngle();
        Vec3 right = new Vec3(lookDir.x, 0.0, lookDir.z).normalize().cross(new Vec3(0.0, 1.0, 0.0)).normalize();
        double[] heights = new double[]{10.0, 8.0, 6.0, 4.0};
        double yOffset = heights[boltSpawnIndex / 2];
        Vec3 sideDir = right.scale(boltSpawnIndex % 2 == 0 ? -1.0 : 1.0);
        Vec3 spawnPos = bossPos.add(sideDir.scale(6.0)).add(0.0, yOffset, 0.0);
        Object particle = switch (zaevorath.getShieldElement().value) {
            case 0 -> new AnimatedStarNatureParticleOptions(1.5f, 15);
            case 2 -> new AnimatedStarAquaParticleOptions(1.5f, 15);
            default -> new AnimatedStarFireParticleOptions(1.5f, 15);
        };
        MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)particle, (double)spawnPos.x, (double)spawnPos.y, (double)spawnPos.z, (int)1, (double)0.0, (double)0.0, (double)0.0, (double)0.0, (boolean)false);
        double distToTarget = bossPos.distanceTo(target.position());
        double speed = 0.8;
        float indicatorRad = 2.5f;
        float explosionRad = 2.2f;
        if (distToTarget < 8.0) {
            float scale = (float)(distToTarget / 8.0);
            speed = 0.4 + 0.4 * (double)scale;
            indicatorRad = 1.5f + 1.0f * scale;
            explosionRad = 1.2f + 1.0f * scale;
        }
        Vec3 predictedPos = ZaevorathAttackHelper.calculateSmartTargetPosition(zaevorath, target, spawnPos, boltSpawnIndex, speed);
        int indicatorDuration = (int)Math.ceil(spawnPos.distanceTo(predictedPos) / speed) + 5;
        AttackIndicatorRadiusEntity indicator = new AttackIndicatorRadiusEntity((EntityType<? extends AttackIndicatorRadiusEntity>)((EntityType)LabEntities.ATTACK_INDICATOR_RADIUS.get()), zaevorath.level());
        indicator.setPos(predictedPos.x, predictedPos.y - 0.5, predictedPos.z);
        indicator.setRadius(indicatorRad);
        indicator.setDuration(indicatorDuration);
        indicator.setColor(zaevorath.getShieldColorHex());
        indicator.setFading(true, true);
        zaevorath.level().addFreshEntity(indicator);
        CatalyticBoltHomingEntity bolt = new CatalyticBoltHomingEntity(zaevorath.level(), (LivingEntity)zaevorath);
        bolt.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
        bolt.setElement(zaevorath.getShieldElement().value);
        bolt.setDamage(zaevorath.getDevourScaledPostAttack((float)zaevorath.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.1f));
        bolt.setHpDamage(0.1f);
        bolt.setExplosionRadius(explosionRad);
        bolt.setMaxAge(120);
        bolt.setTargetPosition(predictedPos);
        if (target instanceof Player) {
            bolt.setHitEntity(false);
        }
        bolt.homingStrength = 0.15f;
        Vec3 arcDir = sideDir.scale(0.5).add(predictedPos.subtract(spawnPos).normalize().scale(0.5)).normalize();
        bolt.setDeltaMovement(arcDir.scale(speed));
        zaevorath.level().addFreshEntity(bolt);
        boltSpawnIndex = (boltSpawnIndex + 1) % 8;
    }

    private static Vec3 calculateSmartTargetPosition(ZaevorathBossEntity zaevorath, LivingEntity target, Vec3 spawnPos, int boltIndex, double speed) {
        Vec3 currentPos = target.position().add(0.0, (double)target.getBbHeight() * 0.5, 0.0);
        Vec3 velocity = ZaevorathTargetVelocityTracker.getAverageTargetVelocity(zaevorath);
        double travelTime = spawnPos.distanceTo(currentPos) / speed;
        if (target.getY() - zaevorath.getY() > 1.5) {
            return currentPos.add(velocity.scale(travelTime * 1.2)).add(velocity.normalize().scale(4.0));
        }
        double targetY = target.getY() + 0.5;
        Vec3 basePrediction = currentPos.add(velocity.scale(travelTime));
        Vec3 groundPrediction = new Vec3(basePrediction.x, targetY, basePrediction.z);
        boolean isMovingFast = velocity.length() * 20.0 > 3.0;
        return switch (boltIndex % 4) {
            case 0 -> {
                if (isMovingFast) {
                    Vec3 predicted = groundPrediction.add(velocity.normalize().scale(3.0));
                    yield new Vec3(predicted.x, targetY, predicted.z);
                }
                yield groundPrediction;
            }
            case 1 -> new Vec3(currentPos.x, targetY, currentPos.z);
            case 2 -> {
                if (isMovingFast) {
                    Vec3 perp = new Vec3(-velocity.z, 0.0, velocity.x).normalize();
                    Vec3 predicted = groundPrediction.add(perp.scale(2.5));
                    yield new Vec3(predicted.x, targetY, predicted.z);
                }
                yield groundPrediction.add((zaevorath.getRandom().nextDouble() - 0.5) * 2.0, 0.0, (zaevorath.getRandom().nextDouble() - 0.5) * 2.0);
            }
            case 3 -> {
                Vec3 half = currentPos.add(velocity.scale(travelTime * 0.5));
                yield new Vec3(half.x, targetY, half.z);
            }
            default -> groundPrediction;
        };
    }

    public static void spawnBurrowedHead(ZaevorathBossEntity zaevorath, LivingEntity target) {
        if (zaevorath.level().isClientSide || target == null || !target.isAlive()) {
            return;
        }
        Vec3 targetPos = ZaevorathAttackHelper.calculateBurrowedHeadPosition(zaevorath, target, burrowedHeadIndex);
        targetPos = new Vec3(targetPos.x, zaevorath.getY(), targetPos.z);
        double baseDamage = zaevorath.getAttributeValue(Attributes.ATTACK_DAMAGE);
        float scaledDamage = zaevorath.getDevourScaledPostAttack((float)baseDamage * 0.25f);
        float hpDamage = 0.15f;
        float damageRadius = 5.0f;
        float randomYaw = zaevorath.getRandom().nextFloat() * 360.0f;
        ZaevorathHeadEntity head = new ZaevorathHeadEntity(zaevorath.level(), targetPos.x, targetPos.y, targetPos.z, randomYaw, (LivingEntity)zaevorath, scaledDamage, hpDamage, damageRadius, zaevorath.getShieldElement().value);
        zaevorath.level().addFreshEntity(head);
        if (++burrowedHeadIndex >= 6) {
            burrowedHeadIndex = 0;
        }
    }

    private static Vec3 calculateBurrowedHeadPosition(ZaevorathBossEntity zaevorath, LivingEntity target, int headIndex) {
        Vec3 currentTargetPos = target.position();
        Vec3 averageVelocity = ZaevorathTargetVelocityTracker.getAverageTargetVelocity(zaevorath);
        double windupTime = 25.0;
        double targetSpeed = averageVelocity.length() * 20.0;
        boolean isMovingFast = targetSpeed > 4.0;
        int patternIndex = headIndex % 6;
        switch (patternIndex) {
            case 0: {
                return currentTargetPos;
            }
            case 1: {
                if (isMovingFast) {
                    Vec3 prediction = currentTargetPos.add(averageVelocity.scale(windupTime));
                    Vec3 leadDirection = averageVelocity.normalize();
                    return prediction.add(leadDirection.scale(3.0));
                }
                return currentTargetPos.add(averageVelocity.scale(windupTime));
            }
            case 2: {
                if (isMovingFast) {
                    Vec3 prediction = currentTargetPos.add(averageVelocity.scale(windupTime * 0.7));
                    Vec3 perpendicular = new Vec3(-averageVelocity.z, 0.0, averageVelocity.x).normalize();
                    return prediction.add(perpendicular.scale(4.0));
                }
                return currentTargetPos.add((zaevorath.getRandom().nextDouble() - 0.5) * 3.0, 0.0, (zaevorath.getRandom().nextDouble() - 0.5) * 3.0);
            }
            case 3: {
                return currentTargetPos.add(averageVelocity.scale(windupTime * 0.5));
            }
            case 4: {
                if (isMovingFast) {
                    Vec3 prediction = currentTargetPos.add(averageVelocity.scale(windupTime * 1.2));
                    Vec3 leadDirection = averageVelocity.normalize();
                    return prediction.add(leadDirection.scale(5.0));
                }
                return currentTargetPos.add(averageVelocity.scale(windupTime * 0.8));
            }
            case 5: {
                if (isMovingFast) {
                    Vec3 reverseDirection = averageVelocity.normalize().scale(-1.0);
                    return currentTargetPos.add(reverseDirection.scale(4.0));
                }
                return currentTargetPos.add((zaevorath.getRandom().nextDouble() - 0.5) * 4.0, 0.0, (zaevorath.getRandom().nextDouble() - 0.5) * 4.0);
            }
        }
        return currentTargetPos;
    }

    public static void spawnBurrowedStrikeBolt(ZaevorathBossEntity zaevorath, LivingEntity target) {
        if (zaevorath.level().isClientSide || target == null || !target.isAlive()) {
            return;
        }
        Vec3 bossPos = zaevorath.position();
        Vec3 lookDir = zaevorath.getLookAngle();
        Vec3 flatLook = new Vec3(lookDir.x, 0.0, lookDir.z).normalize();
        Vec3 right = flatLook.cross(new Vec3(0.0, 1.0, 0.0)).normalize();
        double[] heights = new double[]{10.0, 8.0, 6.0, 4.0};
        double sideOffset = 6.0;
        int heightIndex = burrowedBoltIndex / 2;
        boolean isLeft = burrowedBoltIndex % 2 == 0;
        double yOffset = heights[heightIndex];
        Vec3 sideDir = isLeft ? right.scale(-1.0) : right;
        Vec3 spawnPos = bossPos.add(sideDir.scale(sideOffset)).add(0.0, yOffset, 0.0);
        float size = 1.5f;
        int lifetime = 15;
        Object particle = switch (zaevorath.getShieldElement().value) {
            case 0 -> new AnimatedStarNatureParticleOptions(size, lifetime);
            case 1 -> new AnimatedStarFireParticleOptions(size, lifetime);
            case 2 -> new AnimatedStarAquaParticleOptions(size, lifetime);
            default -> new AnimatedStarFireParticleOptions(size, lifetime);
        };
        MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)particle, (double)spawnPos.x, (double)spawnPos.y, (double)spawnPos.z, (int)1, (double)0.0, (double)0.0, (double)0.0, (double)0.0, (boolean)true);
        Vec3 predictedTargetPos = ZaevorathAttackHelper.calculateBurrowedStrikeBoltTarget(zaevorath, target, spawnPos, burrowedBoltIndex);
        double projectileSpeed = 0.8;
        double distanceToTarget = spawnPos.distanceTo(predictedTargetPos);
        double travelTime = distanceToTarget / projectileSpeed;
        int indicatorDuration = (int)Math.ceil(travelTime) + 5;
        AttackIndicatorRadiusEntity indicator = new AttackIndicatorRadiusEntity((EntityType<? extends AttackIndicatorRadiusEntity>)((EntityType)LabEntities.ATTACK_INDICATOR_RADIUS.get()), zaevorath.level());
        indicator.setPos(predictedTargetPos.x, predictedTargetPos.y - 0.5, predictedTargetPos.z);
        indicator.setRadius(2.0f);
        indicator.setDuration(indicatorDuration);
        indicator.setColor(zaevorath.getShieldColorHex());
        indicator.setFading(true, true);
        zaevorath.level().addFreshEntity(indicator);
        double heightDifference = Math.abs(target.getY() - zaevorath.getY());
        float explosionRadius = heightDifference > 5.0 ? 8.0f : 3.0f;
        CatalyticBoltHomingEntity bolt = new CatalyticBoltHomingEntity(zaevorath.level(), (LivingEntity)zaevorath);
        bolt.setPos(spawnPos.x, spawnPos.y, spawnPos.z);
        bolt.setElement(zaevorath.getShieldElement().value);
        double baseDamage = zaevorath.getAttributeValue(Attributes.ATTACK_DAMAGE);
        float scaledDamage = zaevorath.getDevourScaledPostAttack((float)baseDamage * 0.05f);
        bolt.setDamage(scaledDamage);
        bolt.setHpDamage(0.05f);
        bolt.setExplosionRadius(explosionRadius);
        bolt.setMaxAge(120);
        bolt.setTargetPosition(predictedTargetPos);
        if (target instanceof Player) {
            bolt.setHitEntity(false);
        }
        Vec3 arcDirection = sideDir.scale(0.5).add(predictedTargetPos.subtract(spawnPos).normalize().scale(0.5)).normalize();
        bolt.setDeltaMovement(arcDirection.scale(0.8));
        bolt.homingStrength = 0.15f;
        zaevorath.level().addFreshEntity(bolt);
        if (++burrowedBoltIndex >= 8) {
            burrowedBoltIndex = 0;
        }
    }

    private static Vec3 calculateBurrowedStrikeBoltTarget(ZaevorathBossEntity zaevorath, LivingEntity target, Vec3 spawnPos, int boltIndex) {
        boolean isFlying;
        Vec3 currentTargetPos = target.position().add(0.0, (double)target.getBbHeight() * 0.5, 0.0);
        Vec3 averageVelocity = ZaevorathTargetVelocityTracker.getAverageTargetVelocity(zaevorath);
        double projectileSpeed = 0.8;
        double heightDifference = target.getY() - zaevorath.getY();
        boolean bl = isFlying = heightDifference > 3.5;
        if (isFlying) {
            double initialDistance = spawnPos.distanceTo(currentTargetPos);
            double initialTravelTime = initialDistance / projectileSpeed;
            Vec3 prediction1 = currentTargetPos.add(averageVelocity.scale(initialTravelTime));
            double distance2 = spawnPos.distanceTo(prediction1);
            double travelTime2 = distance2 / projectileSpeed;
            Vec3 prediction2 = currentTargetPos.add(averageVelocity.scale(travelTime2));
            double distance3 = spawnPos.distanceTo(prediction2);
            double travelTime3 = distance3 / projectileSpeed;
            return currentTargetPos.add(averageVelocity.scale(travelTime3));
        }
        double targetY = target.getY() + 0.5;
        double initialDistance = spawnPos.distanceTo(currentTargetPos);
        double travelTime = initialDistance / projectileSpeed;
        Vec3 predictedPos = currentTargetPos.add(averageVelocity.scale(travelTime));
        double predictedDistance = spawnPos.distanceTo(predictedPos);
        double refinedTravelTime = predictedDistance / projectileSpeed;
        Vec3 basePrediction = currentTargetPos.add(averageVelocity.scale(refinedTravelTime));
        double angle = zaevorath.getRandom().nextDouble() * 2.0 * Math.PI;
        double distance = 6.0 + zaevorath.getRandom().nextDouble() * 12.0;
        double offsetX = Math.cos(angle) * distance;
        double offsetZ = Math.sin(angle) * distance;
        Vec3 confusionTarget = basePrediction.add(offsetX, 0.0, offsetZ);
        return new Vec3(confusionTarget.x, targetY, confusionTarget.z);
    }

    public static void spawnInvisParticles(ZaevorathBossEntity zaevorath) {
        if (zaevorath.level().isClientSide) {
            return;
        }
        Vec3 pos = zaevorath.position();
        double width = zaevorath.getBbWidth();
        double height = zaevorath.getBbHeight();
        Vector3f color = zaevorath.getShieldColorVector3f();
        int particleCount = 160;
        for (int i = 0; i < particleCount; ++i) {
            int lifetime = 25 + zaevorath.getRandom().nextInt(26);
            GlowingEnchantmentParticleOptions glowParticle = new GlowingEnchantmentParticleOptions(color, 0.17f, true, lifetime);
            double xOffset = (zaevorath.getRandom().nextDouble() - 0.5) * width * 2.5;
            double yOffset = zaevorath.getRandom().nextDouble() * height * 1.3;
            double zOffset = (zaevorath.getRandom().nextDouble() - 0.5) * width * 2.5;
            double x = pos.x + xOffset;
            double y = pos.y + yOffset;
            double z = pos.z + zOffset;
            double dx = (zaevorath.getRandom().nextDouble() - 0.5) * 0.15;
            double dy = (zaevorath.getRandom().nextDouble() - 0.5) * 0.15;
            double dz = (zaevorath.getRandom().nextDouble() - 0.5) * 0.15;
            MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)glowParticle, (double)x, (double)y, (double)z, (int)1, (double)dx, (double)dy, (double)dz, (double)0.4, (boolean)true);
        }
    }

    public static void spawnEruptionRing(ZaevorathBossEntity zaevorath) {
        double angle;
        int i;
        if (zaevorath.level().isClientSide) {
            return;
        }
        double baseDamage = zaevorath.getAttributeValue(Attributes.ATTACK_DAMAGE);
        float scaledDamage = zaevorath.getDevourScaledPostAttack((float)baseDamage * 1.0f);
        float hpDamage = 1.0f;
        int windupTime = 25;
        Vec3 bossPos = zaevorath.position();
        for (i = 0; i < 12; ++i) {
            angle = 0.5235987755982988 * (double)i;
            ZaevorathAttackHelper.spawnEruptionFireball(zaevorath, bossPos, angle, 12.0, scaledDamage, hpDamage, windupTime);
        }
        for (i = 0; i < 8; ++i) {
            angle = 0.7853981633974483 * (double)i;
            ZaevorathAttackHelper.spawnEruptionFireball(zaevorath, bossPos, angle, 6.0, scaledDamage, hpDamage, windupTime);
        }
    }

    public static void spawnEruptionLineArms(ZaevorathBossEntity zaevorath, double ... armAnglesDegrees) {
        if (zaevorath.level().isClientSide) {
            return;
        }
        double baseDamage = zaevorath.getAttributeValue(Attributes.ATTACK_DAMAGE);
        float scaledDamage = zaevorath.getDevourScaledPostAttack((float)baseDamage * 1.0f);
        float hpDamage = 0.5f;
        int windupTime = 25;
        Vec3 bossPos = zaevorath.position();
        double[] lineDistances = new double[]{14.0, 17.5, 21.0, 25.0};
        for (double angleDeg : armAnglesDegrees) {
            double angle = Math.toRadians(angleDeg);
            for (double dist : lineDistances) {
                ZaevorathAttackHelper.spawnEruptionFireball(zaevorath, bossPos, angle, dist, scaledDamage, hpDamage, windupTime);
            }
        }
    }

    private static void spawnEruptionFireball(ZaevorathBossEntity zaevorath, Vec3 bossPos, double angle, double dist, float damage, float hpDamage, int windupTime) {
        EruptionFireballEntity fireball = new EruptionFireballEntity(zaevorath.level(), (LivingEntity)zaevorath, damage, hpDamage, 0.5f, windupTime);
        fireball.setPos(bossPos.x + Math.cos(angle) * dist, bossPos.y + 15.0, bossPos.z + Math.sin(angle) * dist);
        fireball.setDeltaMovement(0.0, -fireball.getSpeed(), 0.0);
        fireball.setOwner(zaevorath);
        zaevorath.level().addFreshEntity(fireball);
    }

    public static void spawnReappearanceImpactEffects(ZaevorathBossEntity zaevorath) {
        double angle;
        int i;
        if (zaevorath.level().isClientSide) {
            return;
        }
        Vec3 bossPos = zaevorath.position();
        for (i = 0; i < 16; ++i) {
            angle = 0.39269908169872414 * (double)i;
            double spawnX = bossPos.x + Math.cos(angle) * 8.0;
            double spawnZ = bossPos.z + Math.sin(angle) * 8.0;
            int particleCount = 3 + zaevorath.getRandom().nextInt(4);
            for (int p = 0; p < particleCount; ++p) {
                float size = 1.8f + zaevorath.getRandom().nextFloat() * 3.2f;
                float gravity = 0.012f + zaevorath.getRandom().nextFloat() * 0.028f;
                int age = 50 + zaevorath.getRandom().nextInt(40);
                double velX = Math.cos(angle) * (0.15 + zaevorath.getRandom().nextDouble() * 0.2) + (zaevorath.getRandom().nextDouble() - 0.5) * 0.08;
                double velY = 0.05 + zaevorath.getRandom().nextDouble() * 0.12;
                double velZ = Math.sin(angle) * (0.15 + zaevorath.getRandom().nextDouble() * 0.2) + (zaevorath.getRandom().nextDouble() - 0.5) * 0.08;
                MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)new CustomCozySmokeParticleOptions(size, gravity, age), (double)(spawnX + (zaevorath.getRandom().nextDouble() - 0.5) * 2.0), (double)(bossPos.y + 0.3), (double)(spawnZ + (zaevorath.getRandom().nextDouble() - 0.5) * 2.0), (int)1, (double)velX, (double)velY, (double)velZ, (double)0.0, (boolean)false);
            }
        }
        for (i = 0; i < 16; ++i) {
            angle = zaevorath.getRandom().nextDouble() * 2.0 * Math.PI;
            double dist = zaevorath.getRandom().nextDouble() * 5.0;
            float size = 2.2f + zaevorath.getRandom().nextFloat() * 3.5f;
            float gravity = 0.01f + zaevorath.getRandom().nextFloat() * 0.02f;
            int age = 55 + zaevorath.getRandom().nextInt(45);
            double velX = Math.cos(angle) * (0.05 + zaevorath.getRandom().nextDouble() * 0.1);
            double velY = 0.04 + zaevorath.getRandom().nextDouble() * 0.1;
            double velZ = Math.sin(angle) * (0.05 + zaevorath.getRandom().nextDouble() * 0.1);
            MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)new CustomCozySmokeParticleOptions(size, gravity, age), (double)(bossPos.x + Math.cos(angle) * dist), (double)(bossPos.y + 0.3), (double)(bossPos.z + Math.sin(angle) * dist), (int)1, (double)velX, (double)velY, (double)velZ, (double)0.0, (boolean)false);
        }
        ArrayList<BlockState> nearbyBlocks = new ArrayList<BlockState>();
        BlockPos centerPos = new BlockPos((int)zaevorath.getX(), (int)zaevorath.getY(), (int)zaevorath.getZ());
        for (int x = -3; x <= 3; ++x) {
            for (int z = -3; z <= 3; ++z) {
                BlockPos checkPos = centerPos.offset(x, -1, z);
                BlockState blockState = zaevorath.level().getBlockState(checkPos);
                if (blockState.isAir() || blockState.liquid()) continue;
                nearbyBlocks.add(blockState);
            }
        }
        if (!nearbyBlocks.isEmpty()) {
            for (int i2 = 0; i2 < 20; ++i2) {
                BlockState randomBlock = (BlockState)nearbyBlocks.get(zaevorath.getRandom().nextInt(nearbyBlocks.size()));
                TOFlyingBlockVisualEntity flyingBlock = new TOFlyingBlockVisualEntity((EntityType)LabEntities.FLYING_BLOCK.get(), zaevorath.level(), 40 + zaevorath.getRandom().nextInt(30), randomBlock, true, 1, 1);
                double angle2 = zaevorath.getRandom().nextDouble() * 2.0 * Math.PI;
                double spawnDist = 1.0 + zaevorath.getRandom().nextDouble() * 4.0;
                flyingBlock.setPos(bossPos.x + Math.cos(angle2) * spawnDist, bossPos.y + 0.5 + zaevorath.getRandom().nextDouble() * 2.0, bossPos.z + Math.sin(angle2) * spawnDist);
                flyingBlock.setDeltaMovement(Math.cos(angle2) * (0.6 + zaevorath.getRandom().nextDouble() * 0.8) + (zaevorath.getRandom().nextDouble() - 0.5) * 0.3, 0.5 + zaevorath.getRandom().nextDouble() * 0.7, Math.sin(angle2) * (0.6 + zaevorath.getRandom().nextDouble() * 0.8) + (zaevorath.getRandom().nextDouble() - 0.5) * 0.3);
                zaevorath.level().addFreshEntity(flyingBlock);
            }
        }
    }

    public static void spawnDelugeRainFields(ZaevorathBossEntity zaevorath) {
        double[][] offsets;
        Vec3 bossPos = zaevorath.position();
        double spawnDist = 14.0;
        double fieldRadius = 8.0;
        int duration = 200;
        double baseDamage = zaevorath.getAttributeValue(Attributes.ATTACK_DAMAGE);
        float damage = zaevorath.getDevourScaledPostAttack((float)baseDamage * 0.075f);
        float hpDamage = 0.05f;
        float explosionRadius = 3.0f;
        int element = 2;
        float yawRad = (float)((double)zaevorath.yHeadRot * Math.PI / 180.0);
        double fwdX = -Math.sin(yawRad);
        double fwdZ = Math.cos(yawRad);
        double rgtX = Math.cos(yawRad);
        double rgtZ = Math.sin(yawRad);
        for (double[] offset : offsets = new double[][]{{fwdX * spawnDist, fwdZ * spawnDist}, {-fwdX * spawnDist, -fwdZ * spawnDist}, {rgtX * spawnDist, rgtZ * spawnDist}, {-rgtX * spawnDist, -rgtZ * spawnDist}}) {
            CatalyticRainFieldEntity field = new CatalyticRainFieldEntity(zaevorath.level(), (LivingEntity)zaevorath, bossPos.x + offset[0], bossPos.y, bossPos.z + offset[1], (float)fieldRadius, duration, element, damage, hpDamage, explosionRadius);
            zaevorath.level().addFreshEntity(field);
        }
    }

    public static void spawnTsunamiRingIndicators(ZaevorathBossEntity zaevorath, int waveCount, int duration) {
        Vec3 bossPos = zaevorath.position();
        double spawnRadius = 25.0;
        for (int i = 0; i < waveCount; ++i) {
            double angle = Math.PI * 2 / (double)waveCount * (double)i;
            double spawnX = bossPos.x + Math.cos(angle) * spawnRadius;
            double spawnZ = bossPos.z + Math.sin(angle) * spawnRadius;
            double dirX = bossPos.x - spawnX;
            double dirZ = bossPos.z - spawnZ;
            double len = Math.sqrt(dirX * dirX + dirZ * dirZ);
            float yaw = (float)Math.toDegrees(Math.atan2(dirZ /= len, dirX /= len)) - 90.0f;
            AttackIndicatorPathEntity indicator = new AttackIndicatorPathEntity((EntityType<? extends AttackIndicatorPathEntity>)((EntityType)LabEntities.ATTACK_INDICATOR_PATH.get()), zaevorath.level(), yaw);
            indicator.setPos(spawnX, bossPos.y, spawnZ);
            indicator.setFixedYaw(yaw);
            indicator.setOwner(zaevorath);
            indicator.setDimensions(22.0f, 8.5f);
            indicator.setDuration(duration);
            indicator.setColor(13618148);
            indicator.setFading(true, true);
            indicator.setFollowOwner(false);
            zaevorath.level().addFreshEntity(indicator);
        }
    }

    public static void spawnTsunamiRing(ZaevorathBossEntity zaevorath, int waveCount) {
        if (zaevorath.level().isClientSide) {
            return;
        }
        Vec3 bossPos = zaevorath.position();
        double spawnRadius = 25.0;
        float waveDamage = zaevorath.getDevourScaledPostAttack((float)zaevorath.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.5f);
        for (int i = 0; i < waveCount; ++i) {
            double angle = Math.PI * 2 / (double)waveCount * (double)i;
            double spawnX = bossPos.x + Math.cos(angle) * spawnRadius;
            double spawnZ = bossPos.z + Math.sin(angle) * spawnRadius;
            double dirX = bossPos.x - spawnX;
            double dirZ = bossPos.z - spawnZ;
            double len = Math.sqrt(dirX * dirX + dirZ * dirZ);
            float yaw = (float)Math.toDegrees(Math.atan2(dirZ /= len, dirX /= len)) - 90.0f;
            ExtendedWaveEntity wave = new ExtendedWaveEntity(zaevorath.level(), (LivingEntity)zaevorath);
            wave.setPos(spawnX, bossPos.y, spawnZ);
            wave.setLifespan(20);
            wave.setDamageAmount(waveDamage);
            wave.setWetAmplifier(2);
            wave.setWaveScale(6.0f);
            wave.setYRot(yaw);
            zaevorath.level().addFreshEntity(wave);
        }
    }

    public static void spawnDelugeBlockBlast(ZaevorathBossEntity zaevorath) {
        Level level = zaevorath.level();
        double cx = zaevorath.getX();
        double cy = zaevorath.getY();
        double cz = zaevorath.getZ();
        double scanY = cy + 19.0;
        int scanRadius = 24;
        int spawnRadius = 15;
        int scanHeight = 6;
        int spawnCount = 80;
        Random rng = new Random(level.getGameTime());
        ArrayList<BlockPos> foundBlocks = new ArrayList<BlockPos>();
        for (int dx = -scanRadius; dx <= scanRadius; ++dx) {
            block1: for (int dz = -scanRadius; dz <= scanRadius; ++dz) {
                if (dx * dx + dz * dz > scanRadius * scanRadius) continue;
                for (int dy = 0; dy < scanHeight; ++dy) {
                    BlockPos pos = BlockPos.containing((double)(cx + (double)dx), (double)(scanY + (double)dy), (double)(cz + (double)dz));
                    BlockState state = level.getBlockState(pos);
                    if (state.isAir() || state.getCollisionShape((BlockGetter)level, pos).isEmpty()) continue;
                    foundBlocks.add(pos);
                    continue block1;
                }
            }
        }
        boolean useFallback = foundBlocks.isEmpty();
        BlockState fallback = Blocks.DEEPSLATE.defaultBlockState();
        for (int i = 0; i < spawnCount; ++i) {
            double angle = rng.nextDouble() * 2.0 * Math.PI;
            double dist = Math.sqrt(rng.nextDouble()) * (double)spawnRadius;
            double spawnX = cx + Math.cos(angle) * dist + (rng.nextDouble() - 0.5) * 2.0;
            double spawnZ = cz + Math.sin(angle) * dist + (rng.nextDouble() - 0.5) * 2.0;
            double spawnY = scanY + rng.nextDouble() * (double)scanHeight;
            BlockState blockToUse = useFallback ? fallback : level.getBlockState((BlockPos)foundBlocks.get(rng.nextInt(foundBlocks.size())));
            int blockDuration = 120 + rng.nextInt(81);
            TOFlyingBlockVisualEntity flying = new TOFlyingBlockVisualEntity((EntityType)LabEntities.FLYING_BLOCK.get(), level, blockDuration, blockToUse, true, 2, 0);
            flying.setPos(spawnX, spawnY, spawnZ);
            double outwardAngle = angle + (rng.nextDouble() - 0.5) * 0.6;
            double horizontalSpeed = 0.4 + rng.nextDouble() * 0.8;
            flying.setDeltaMovement(Math.cos(outwardAngle) * horizontalSpeed, 0.0, Math.sin(outwardAngle) * horizontalSpeed);
            level.addFreshEntity(flying);
        }
        ZaevorathAttackHelper.spawnDelugeBlastDustClouds(level, cx, scanY, cz, scanRadius, rng);
    }

    private static void spawnDelugeBlastDustClouds(Level level, double cx, double scanY, double cz, int scanRadius, Random rng) {
        double angle;
        int i;
        for (i = 0; i < 26; ++i) {
            angle = 0.13659098493868665 * (double)i;
            double ringDist = (double)scanRadius * (0.4 + rng.nextDouble() * 0.6);
            double spawnX = cx + Math.cos(angle) * ringDist;
            double spawnZ = cz + Math.sin(angle) * ringDist;
            int particleCount = 4 + rng.nextInt(5);
            for (int p = 0; p < particleCount; ++p) {
                float size = 3.5f + rng.nextFloat() * 3.5f;
                float gravity = 0.0f;
                int age = 30 + rng.nextInt(30);
                double velX = Math.cos(angle) * (0.25 + rng.nextDouble() * 0.35) + (rng.nextDouble() - 0.5) * 0.12;
                double velY = 0.06 + rng.nextDouble() * 0.18;
                double velZ = Math.sin(angle) * (0.25 + rng.nextDouble() * 0.35) + (rng.nextDouble() - 0.5) * 0.12;
                MagicManager.spawnParticles((Level)level, (ParticleOptions)new CustomCozySmokeParticleOptions(size, gravity, age), (double)(spawnX + (rng.nextDouble() - 0.5) * 3.0), (double)scanY, (double)(spawnZ + (rng.nextDouble() - 0.5) * 3.0), (int)1, (double)velX, (double)velY, (double)velZ, (double)0.0, (boolean)false);
            }
        }
        for (i = 0; i < 35; ++i) {
            angle = rng.nextDouble() * 2.0 * Math.PI;
            double dist = rng.nextDouble() * (double)scanRadius;
            float size = 4.5f + rng.nextFloat() * 4.5f;
            float gravity = 0.0f;
            int age = 40 + rng.nextInt(40);
            double velX = Math.cos(angle) * (0.08 + rng.nextDouble() * 0.15);
            double velY = 0.06 + rng.nextDouble() * 0.14;
            double velZ = Math.sin(angle) * (0.08 + rng.nextDouble() * 0.15);
            MagicManager.spawnParticles((Level)level, (ParticleOptions)new CustomCozySmokeParticleOptions(size, gravity, age), (double)(cx + Math.cos(angle) * dist), (double)scanY, (double)(cz + Math.sin(angle) * dist), (int)1, (double)velX, (double)velY, (double)velZ, (double)0.0, (boolean)false);
        }
    }

    public static void spawnMagmaStompFireVisuals(ZaevorathBossEntity zaevorath, Vec3 stompPos) {
        if (zaevorath.level().isClientSide()) {
            return;
        }
        RandomSource random = zaevorath.getRandom();
        float radius = 8.5f;
        double baseY = stompPos.y + 2.0;
        int fireRingCount = 20;
        for (int i = 0; i < fireRingCount; ++i) {
            double angle = Math.PI * 2 / (double)fireRingCount * (double)i;
            double distance = 2.5 + random.nextDouble() * 4.0;
            double sx = stompPos.x + Math.cos(angle) * distance;
            double sz = stompPos.z + Math.sin(angle) * distance;
            double velX = Math.cos(angle) * (0.12 + random.nextDouble() * 0.2);
            double velY = 0.3 + random.nextDouble() * 0.6;
            double velZ = Math.sin(angle) * (0.12 + random.nextDouble() * 0.2);
            MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)ParticleHelper.EMBERS, (double)sx, (double)baseY, (double)sz, (int)1, (double)velX, (double)velY, (double)velZ, (double)0.03, (boolean)false);
            MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)ParticleHelper.FIERY_SMOKE, (double)sx, (double)baseY, (double)sz, (int)1, (double)velX, (double)velY, (double)velZ, (double)0.05, (boolean)false);
            MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)ParticleTypes.LAVA, (double)sx, (double)baseY, (double)sz, (int)1, (double)velX, (double)velY, (double)velZ, (double)0.0, (boolean)false);
        }
        int centerCount = 16;
        for (int i = 0; i < centerCount; ++i) {
            double sx = stompPos.x + (random.nextDouble() - 0.5) * 3.0;
            double sz = stompPos.z + (random.nextDouble() - 0.5) * 3.0;
            double velX = (random.nextDouble() - 0.5) * 0.2;
            double velY = 0.4 + random.nextDouble() * 0.8;
            double velZ = (random.nextDouble() - 0.5) * 0.2;
            MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)ParticleHelper.EMBERS, (double)sx, (double)baseY, (double)sz, (int)1, (double)(velX * 0.8), (double)velY, (double)(velZ * 0.8), (double)0.03, (boolean)false);
            MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)ParticleHelper.FIERY_SMOKE, (double)sx, (double)baseY, (double)sz, (int)1, (double)velX, (double)velY, (double)velZ, (double)0.03, (boolean)false);
            MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)ParticleTypes.LAVA, (double)sx, (double)baseY, (double)sz, (int)1, (double)velX, (double)(velY * 1.2), (double)velZ, (double)0.0, (boolean)false);
        }
        int scatterCount = 22;
        for (int i = 0; i < scatterCount; ++i) {
            double angle = random.nextDouble() * 2.0 * Math.PI;
            double distance = random.nextDouble() * (double)radius;
            double sx = stompPos.x + Math.cos(angle) * distance;
            double sz = stompPos.z + Math.sin(angle) * distance;
            double velX = Math.cos(angle) * (0.06 + random.nextDouble() * 0.14);
            double velY = 0.2 + random.nextDouble() * 0.5;
            double velZ = Math.sin(angle) * (0.06 + random.nextDouble() * 0.14);
            MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)ParticleHelper.EMBERS, (double)sx, (double)baseY, (double)sz, (int)1, (double)(velX * 0.9), (double)(velY * 1.1), (double)(velZ * 0.9), (double)0.03, (boolean)false);
            if (random.nextInt(3) != 0) {
                MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)ParticleHelper.FIERY_SMOKE, (double)sx, (double)baseY, (double)sz, (int)1, (double)velX, (double)velY, (double)velZ, (double)0.02, (boolean)false);
            }
            if (random.nextInt(3) == 0) continue;
            MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)ParticleTypes.LAVA, (double)sx, (double)baseY, (double)sz, (int)1, (double)velX, (double)velY, (double)velZ, (double)0.0, (boolean)false);
        }
    }

    public static void spawnMagmaStompRockFan(ZaevorathBossEntity zaevorath) {
        double rockSpacing = 5.0;
        double firstRowDist = 4.0;
        double rowStep = 5.0;
        int baseWarmup = 10;
        int warmupPerRow = 6;
        int[] rocksPerRow = new int[]{1, 2, 2, 3, 4};
        float yawRad = zaevorath.getYRot() * ((float)Math.PI / 180);
        double fwdX = -Math.sin(yawRad);
        double fwdZ = Math.cos(yawRad);
        double rightX = Math.cos(yawRad);
        double rightZ = Math.sin(yawRad);
        double bx = zaevorath.getX();
        double by = zaevorath.getY();
        double bz = zaevorath.getZ();
        for (int row = 0; row < rocksPerRow.length; ++row) {
            double forwardDist = firstRowDist + (double)row * rowStep;
            int warmupTicks = baseWarmup + row * warmupPerRow;
            int count = rocksPerRow[row];
            double rowHalfSpan = ((double)count / 2.0 - 0.5) * rockSpacing;
            for (int col = 0; col < count; ++col) {
                double sideDist = -rowHalfSpan + (double)col * rockSpacing;
                ZaevorathAttackHelper.spawnRock(zaevorath, bx, by, bz, fwdX, fwdZ, rightX, rightZ, forwardDist, sideDist, warmupTicks);
            }
        }
    }

    private static void spawnRock(ZaevorathBossEntity zaevorath, double bx, double by, double bz, double fwdX, double fwdZ, double rightX, double rightZ, double forwardDist, double sideDist, int warmupTicks) {
        double x = bx + fwdX * forwardDist + rightX * sideDist;
        double z = bz + fwdZ * forwardDist + rightZ * sideDist;
        double y = ZaevorathAttackHelper.scanGround(zaevorath.level(), x, by, z);
        if (y == Double.MIN_VALUE) {
            return;
        }
        float damage = zaevorath.getDevourScaledPostAttack((float)zaevorath.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.3f);
        float hpDamage = 0.25f;
        float randomYaw = zaevorath.getRandom().nextFloat() * 360.0f;
        RisingMagmaRockEntity rock = new RisingMagmaRockEntity(zaevorath.level(), x, y, z, randomYaw, warmupTicks, damage, hpDamage, zaevorath.getShieldElement().ordinal(), (LivingEntity)zaevorath);
        zaevorath.level().addFreshEntity(rock);
    }

    public static void spawnMagmaStompSpikeCrescent(ZaevorathBossEntity zaevorath) {
        double crescentRadius = 17.0;
        int spikeCount = 9;
        double arcSpanDegrees = 260.0;
        int baseWarmup = 40;
        int warmupPerStep = 5;
        float yawRad = zaevorath.getYRot() * ((float)Math.PI / 180);
        double fwdX = -Math.sin(yawRad);
        double fwdZ = Math.cos(yawRad);
        double backAngle = Math.atan2(-fwdZ, -fwdX);
        double bx = zaevorath.getX();
        double by = zaevorath.getY();
        double bz = zaevorath.getZ();
        float damage = zaevorath.getDevourScaledPostAttack((float)zaevorath.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.5f);
        float hpDamage = 0.35f;
        double arcSpanRad = Math.toRadians(arcSpanDegrees);
        double halfSpan = arcSpanRad / 2.0;
        for (int i = 0; i < spikeCount; ++i) {
            double t = spikeCount == 1 ? 0.5 : (double)i / (double)(spikeCount - 1);
            double spawnAngle = backAngle + (-halfSpan + t * arcSpanRad);
            double x = bx + crescentRadius * Math.cos(spawnAngle);
            double z = bz + crescentRadius * Math.sin(spawnAngle);
            double y = ZaevorathAttackHelper.scanGround(zaevorath.level(), x, by, z);
            if (y == Double.MIN_VALUE) continue;
            int distFromEdge = Math.min(i, spikeCount - 1 - i);
            int warmupTicks = baseWarmup + distFromEdge * warmupPerStep;
            float randomYaw = zaevorath.getRandom().nextFloat() * 360.0f;
            RisingMagmaSpikeEntity spike = new RisingMagmaSpikeEntity(zaevorath.level(), x, y, z, randomYaw, warmupTicks, damage, hpDamage, zaevorath.getShieldElement().ordinal(), (LivingEntity)zaevorath);
            zaevorath.level().addFreshEntity(spike);
        }
    }

    private static double scanGround(Level level, double x, double startY, double z) {
        BlockState state;
        BlockPos below;
        int attempts;
        BlockPos pos = new BlockPos((int)x, (int)startY, (int)z);
        for (attempts = 0; attempts < 16; ++attempts) {
            below = pos.below();
            state = level.getBlockState(below);
            if (state.isFaceSturdy((BlockGetter)level, below, Direction.UP)) {
                VoxelShape shape;
                double surfaceOffset = 0.0;
                BlockState atPos = level.getBlockState(pos);
                if (!atPos.isAir() && !(shape = atPos.getCollisionShape((BlockGetter)level, pos)).isEmpty()) {
                    surfaceOffset = shape.max(Direction.Axis.Y);
                }
                return (double)pos.getY() + surfaceOffset;
            }
            pos = below;
        }
        pos = new BlockPos((int)x, (int)startY, (int)z);
        for (attempts = 0; attempts < 8; ++attempts) {
            below = pos.below();
            state = level.getBlockState(below);
            if (state.isFaceSturdy((BlockGetter)level, below, Direction.UP)) {
                return pos.getY();
            }
            pos = pos.above();
        }
        return Double.MIN_VALUE;
    }

    public static void spawnChargingTrailSphere(ZaevorathBossEntity zaevorath, int particleCount, double innerRadius, double outerRadius) {
        if (zaevorath.level().isClientSide) {
            return;
        }
        Vector3f shieldColor = zaevorath.getShieldColorVector3f();
        float r = shieldColor.x;
        float g = shieldColor.y;
        float b = shieldColor.z;
        Vec3 center = zaevorath.position().add(0.0, (double)zaevorath.getBbHeight() * 0.5, 0.0);
        for (int i = 0; i < particleCount; ++i) {
            double theta = zaevorath.getRandom().nextDouble() * 2.0 * Math.PI;
            double phi = Math.acos(2.0 * zaevorath.getRandom().nextDouble() - 1.0);
            double sinPhi = Math.sin(phi);
            double spawnX = center.x + innerRadius * sinPhi * Math.cos(theta);
            double spawnY = center.y + innerRadius * sinPhi * Math.sin(theta);
            double spawnZ = center.z + innerRadius * Math.cos(phi);
            double destX = center.x + outerRadius * sinPhi * Math.cos(theta);
            double destY = center.y + outerRadius * sinPhi * Math.sin(theta);
            double destZ = center.z + outerRadius * Math.cos(phi);
            MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)new ChargingTrailParticleOptions(r, g, b, 6, true, false, 1.8f), (double)spawnX, (double)spawnY, (double)spawnZ, (int)0, (double)destX, (double)destY, (double)destZ, (double)1.0, (boolean)false);
        }
    }

    public static void spawnFallingBlockSingle(ZaevorathBossEntity zaevorath) {
        Level level = zaevorath.level();
        double cx = zaevorath.getX();
        double cy = zaevorath.getY();
        double cz = zaevorath.getZ();
        double scanY = cy + 19.0;
        int scanRadius = 24;
        int scanHeight = 6;
        RandomSource rng = zaevorath.getRandom();
        ArrayList<BlockPos> foundBlocks = new ArrayList<BlockPos>();
        for (int dx = -scanRadius; dx <= scanRadius; ++dx) {
            block1: for (int dz = -scanRadius; dz <= scanRadius; ++dz) {
                if (dx * dx + dz * dz > scanRadius * scanRadius) continue;
                for (int dy = 0; dy < scanHeight; ++dy) {
                    BlockPos pos = BlockPos.containing((double)(cx + (double)dx), (double)(scanY + (double)dy), (double)(cz + (double)dz));
                    BlockState state = level.getBlockState(pos);
                    if (state.isAir() || state.getCollisionShape((BlockGetter)level, pos).isEmpty()) continue;
                    foundBlocks.add(pos);
                    continue block1;
                }
            }
        }
        boolean useFallback = foundBlocks.isEmpty();
        BlockState fallback = Blocks.DEEPSLATE.defaultBlockState();
        double angle = rng.nextDouble() * 2.0 * Math.PI;
        double dist = Math.sqrt(rng.nextDouble()) * (double)scanRadius;
        double spawnX = cx + Math.cos(angle) * dist;
        double spawnZ = cz + Math.sin(angle) * dist;
        double spawnY = scanY + rng.nextDouble() * (double)scanHeight;
        BlockState blockToUse = useFallback ? fallback : level.getBlockState((BlockPos)foundBlocks.get(rng.nextInt(foundBlocks.size())));
        int blockDuration = 40 + rng.nextInt(40);
        TOFlyingBlockVisualEntity flying = new TOFlyingBlockVisualEntity((EntityType)LabEntities.FLYING_BLOCK.get(), level, blockDuration, blockToUse, true, 2, 0);
        flying.setPos(spawnX, spawnY, spawnZ);
        flying.setDeltaMovement(0.0, 0.0, 0.0);
        level.addFreshEntity(flying);
    }

    public static void spawnBurrowEarthquakeParticles(ZaevorathBossEntity zaevorath) {
        int blockZ;
        int topY;
        Level level = zaevorath.level();
        double cx = zaevorath.getX();
        double cy = zaevorath.getY();
        double cz = zaevorath.getZ();
        int radius = 26;
        RandomSource rng = zaevorath.getRandom();
        double angle = rng.nextDouble() * 2.0 * Math.PI;
        double dist = Math.sqrt(rng.nextDouble()) * (double)radius;
        double spawnX = cx + Math.cos(angle) * dist;
        double spawnZ = cz + Math.sin(angle) * dist;
        double spawnY = cy + 0.5;
        int blockX = Mth.floor((double)spawnX);
        BlockPos groundPos = new BlockPos(blockX, (topY = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, blockX, blockZ = Mth.floor((double)spawnZ))) - 1, blockZ);
        BlockState groundState = level.getBlockState(groundPos);
        if (groundState.isAir() || groundState.getCollisionShape((BlockGetter)level, groundPos).isEmpty()) {
            groundState = Blocks.DEEPSLATE.defaultBlockState();
        }
        BlockParticleOption particleOption = new BlockParticleOption(ParticleTypes.BLOCK, groundState);
        int particleCount = 8 + rng.nextInt(8);
        for (int i = 0; i < particleCount; ++i) {
            double offsetX = (rng.nextDouble() - 0.5) * 0.6;
            double offsetZ = (rng.nextDouble() - 0.5) * 0.6;
            double velX = (rng.nextDouble() - 0.5) * 0.15;
            double velZ = (rng.nextDouble() - 0.5) * 0.15;
            double velY = 0.35 + rng.nextDouble() * 0.35;
            if (!(level instanceof ServerLevel)) continue;
            ServerLevel serverLevel = (ServerLevel)level;
            serverLevel.sendParticles((ParticleOptions)particleOption, spawnX + offsetX, spawnY, spawnZ + offsetZ, 0, velX, velY, velZ, 1.0);
        }
    }

    public static void spawnInwardChargingTrailSphere(ZaevorathBossEntity zaevorath, Vec3 center, int particleCount, double innerRadius, double outerRadius, Vector3f color) {
        if (zaevorath.level().isClientSide) {
            return;
        }
        float r = color.x;
        float g = color.y;
        float b = color.z;
        for (int i = 0; i < particleCount; ++i) {
            double theta = zaevorath.getRandom().nextDouble() * 2.0 * Math.PI;
            double phi = Math.acos(2.0 * zaevorath.getRandom().nextDouble() - 1.0);
            double sinPhi = Math.sin(phi);
            double spawnX = center.x + outerRadius * sinPhi * Math.cos(theta);
            double spawnY = center.y + outerRadius * sinPhi * Math.sin(theta);
            double spawnZ = center.z + outerRadius * Math.cos(phi);
            double destX = center.x + innerRadius * sinPhi * Math.cos(theta);
            double destY = center.y + innerRadius * sinPhi * Math.sin(theta);
            double destZ = center.z + innerRadius * Math.cos(phi);
            MagicManager.spawnParticles((Level)zaevorath.level(), (ParticleOptions)new ChargingTrailParticleOptions(r, g, b, 6, true, false, 1.8f), (double)spawnX, (double)spawnY, (double)spawnZ, (int)0, (double)destX, (double)destY, (double)destZ, (double)1.0, (boolean)false);
        }
    }

    public static void clearDevourEffectInRange(ZaevorathBossEntity zaevorath) {
        AABB area = zaevorath.getBoundingBox().inflate(64.0);
        for (LivingEntity entity : zaevorath.level().getEntitiesOfClass(LivingEntity.class, area)) {
            if (!entity.hasEffect((MobEffect)LabEffects.ZAEVORATH_DEVOUR.get())) continue;
            TravelopticsEffectBypass.runWithBypass(() -> entity.removeEffect((MobEffect)LabEffects.ZAEVORATH_DEVOUR.get()));
        }
    }

    public static void clearZaevorathEntitiesInRange(ZaevorathBossEntity zaevorath) {
        if (zaevorath.level().isClientSide) {
            return;
        }
        AABB area = zaevorath.getBoundingBox().inflate(64.0);
        var entities = zaevorath.level().getEntitiesOfClass(Entity.class, area, entity -> entity instanceof IZaevorathDiscardable);
        for (Entity entity2 : entities) {
            entity2.discard();
        }
    }
}

