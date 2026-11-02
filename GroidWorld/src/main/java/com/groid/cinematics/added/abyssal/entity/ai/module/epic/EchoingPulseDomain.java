package com.groid.cinematics.added.abyssal.entity.ai.module.epic;

import com.groid.cinematics.added.abyssal.config.AbyssalConfig;
import com.groid.cinematics.added.abyssal.entity.ai.AbyssalEffects;
import com.groid.cinematics.added.abyssal.entity.ai.module.SkillCastHelper;
import com.groid.cinematics.added.abyssal.entity.custom.TideSourcerEntity;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class EchoingPulseDomain {
    private static final int DOMAIN_RADIUS = 20;
    private static final int WALL_RADIUS = 22;
    private static final int WALL_HEIGHT = 9;
    private static final int CAST_TICKS = 30;
    private static final int ACTIVE_TICKS = 900;
    private static final int FLASH_TICKS = 10;
    private static final int CONFUSION_TICKS = 12;
    private static final DustParticleOptions PLAYER_RIPPLE = new DustParticleOptions(new Vector3f(0.24f, 0.82f, 1.0f), 1.1f);
    private static final DustParticleOptions BOSS_RIPPLE = new DustParticleOptions(new Vector3f(1.0f, 0.22f, 0.22f), 1.1f);
    private static final DustParticleOptions HORN_GLOW = new DustParticleOptions(new Vector3f(1.0f, 0.18f, 0.18f), 0.9f);

    public static void handle(TideSourcerEntity boss, ServerLevel sl) {
        LivingEntity target = boss.getTarget();
        if (!SkillCastHelper.snapCasterToGround(boss, sl, 3.5)) {
            boss.resetAttack();
            return;
        }
        if (boss.attackTick == 1) {
            boss.echoDomainCenter = EchoingPulseDomain.chooseDomainCenter(boss, target, sl);
            boss.echoDomainConfusionTick = 0;
            EchoingPulseDomain.placeCombatantsInsideDomain(boss, target, sl);
            boss.playSound(SoundEvents.WARDEN_ROAR, 3.2f, 0.7f);
            boss.playSound(SoundEvents.WARDEN_SONIC_CHARGE, 2.2f, 0.75f);
            EchoingPulseDomain.applyDarkFlash(boss, sl);
            if (((Boolean)AbyssalConfig.COMMON.allowTerrainChanges.get()).booleanValue()) {
                EchoingPulseDomain.spreadCatalystFloor(boss, sl);
            }
        }
        if (boss.echoDomainCenter == null) {
            boss.echoDomainCenter = EchoingPulseDomain.chooseDomainCenter(boss, target, sl);
        }
        boss.getNavigation().stop();
        boss.setDeltaMovement(Vec3.ZERO);
        boss.hasImpulse = true;
        if (((Boolean)AbyssalConfig.COMMON.allowTerrainChanges.get()).booleanValue()) {
            EchoingPulseDomain.raiseArenaWalls(boss, sl, Math.min(9, Math.max(1, boss.attackTick / 2)));
        }
        EchoingPulseDomain.renderCastingField(boss, sl);
        if (boss.attackTick >= 8) {
            boss.setInvisible(true);
        }
        if (boss.attackTick % 4 == 0 && boss.echoDomainCenter != null) {
            AbyssalEffects.spawnControlMist(sl, boss.echoDomainCenter.add(0.0, 1.0, 0.0), 2.2, 0.55);
        }
        if (boss.attackTick >= 30) {
            boss.echoDomainActiveTick = 900;
            boss.setInvisible(true);
            boss.resetAttack();
        }
    }

    public static void tickActiveDomain(TideSourcerEntity boss, ServerLevel sl) {
        if (boss.echoDomainCenter == null) {
            EchoingPulseDomain.collapseDomain(boss, sl);
            return;
        }
        if (boss.echoDomainActiveTick == 0) {
            EchoingPulseDomain.collapseDomain(boss, sl);
            return;
        }
        boss.setInvisible(true);
        EchoingPulseDomain.renderDomainAmbience(boss, sl);
        EchoingPulseDomain.emitPlayerRipples(boss, sl);
        EchoingPulseDomain.emitBossRipples(boss, sl);
        EchoingPulseDomain.emitHornGlow(boss, sl);
        if (boss.tickCount % 20 == 0) {
            AbyssalEffects.play(sl, boss.echoDomainCenter, SoundEvents.WARDEN_HEARTBEAT, 3.0f, 0.82f);
        }
    }

    private static Vec3 chooseDomainCenter(TideSourcerEntity boss, LivingEntity target, ServerLevel sl) {
        Vec3 anchor = boss.position();
        if (target != null && target.isAlive()) {
            anchor = boss.position().lerp(target.position(), 0.5);
        }
        BlockPos anchorPos = BlockPos.containing((Position)anchor);
        int floorY = sl.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, anchorPos.getX(), anchorPos.getZ()) - 1;
        return new Vec3((double)anchorPos.getX() + 0.5, (double)floorY + 1.0, (double)anchorPos.getZ() + 0.5);
    }

    private static void placeCombatantsInsideDomain(TideSourcerEntity boss, LivingEntity target, ServerLevel sl) {
        Vec3 center = boss.echoDomainCenter;
        if (center == null) {
            return;
        }
        Vec3 bossBias = target != null && target.isAlive() ? boss.position().subtract(target.position()) : boss.getLookAngle();
        Vec3 targetBias = target != null && target.isAlive() ? target.position().subtract(boss.position()) : bossBias.scale(-1.0);
        EchoingPulseDomain.moveEntityInsideDomain((LivingEntity)boss, center, bossBias, sl, 15.0);
        boss.getNavigation().stop();
        if (target != null && target.isAlive()) {
            EchoingPulseDomain.moveEntityInsideDomain(target, center, targetBias, sl, 15.0);
        }
    }

    private static void moveEntityInsideDomain(LivingEntity entity, Vec3 center, Vec3 bias, ServerLevel sl, double maxRadius) {
        Vec3 horizontal = new Vec3(entity.getX() - center.x, 0.0, entity.getZ() - center.z);
        if (horizontal.lengthSqr() < 1.0E-4) {
            horizontal = new Vec3(bias.x, 0.0, bias.z);
        }
        if (horizontal.lengthSqr() < 1.0E-4) {
            horizontal = new Vec3(1.0, 0.0, 0.0);
        }
        double currentRadius = Math.sqrt(horizontal.x * horizontal.x + horizontal.z * horizontal.z);
        Vec3 direction = horizontal.normalize();
        double clampedRadius = Math.min(currentRadius, maxRadius);
        Vec3 destination = center.add(direction.scale(clampedRadius));
        int floorY = sl.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, Mth.floor((double)destination.x), Mth.floor((double)destination.z)) - 1;
        entity.teleportTo(destination.x, (double)floorY + 1.0, destination.z);
        entity.setDeltaMovement(Vec3.ZERO);
        entity.hasImpulse = true;
        entity.hurtMarked = true;
    }

    private static void applyDarkFlash(TideSourcerEntity boss, ServerLevel sl) {
        Vec3 center = boss.echoDomainCenter;
        if (center == null) {
            return;
        }
        AABB arena = EchoingPulseDomain.createArenaBounds(center, 23.0, 8.0);
        List<Player> players = sl.getEntitiesOfClass(Player.class, arena, LivingEntity::isAlive);
        for (Player player : players) {
            player.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 10, 0, false, false, false));
        }
        sl.sendParticles((ParticleOptions)ParticleTypes.SQUID_INK, center.x, center.y + 1.0, center.z, 6, 1.8, 0.4, 1.8, 0.01);
        sl.sendParticles((ParticleOptions)ParticleTypes.REVERSE_PORTAL, center.x, center.y + 0.1, center.z, 7, 2.2, 0.1, 2.2, 0.04);
    }

    private static void spreadCatalystFloor(TideSourcerEntity boss, ServerLevel sl) {
        if (boss.echoDomainCenter == null) {
            return;
        }
        int centerX = BlockPos.containing((Position)boss.echoDomainCenter).getX();
        int centerZ = BlockPos.containing((Position)boss.echoDomainCenter).getZ();
        for (int x = centerX - 20; x <= centerX + 20; ++x) {
            for (int z = centerZ - 20; z <= centerZ + 20; ++z) {
                int surfaceY;
                BlockPos floorPos;
                BlockState currentState;
                double dx = (double)x - boss.echoDomainCenter.x;
                double dz = (double)z - boss.echoDomainCenter.z;
                if (dx * dx + dz * dz > 400.0 || (currentState = sl.getBlockState(floorPos = new BlockPos(x, surfaceY = sl.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1, z))).isAir() || !currentState.getFluidState().isEmpty() || currentState.hasBlockEntity() || currentState.is(Blocks.BEDROCK) || currentState.is(Blocks.SCULK_CATALYST)) continue;
                EchoingPulseDomain.replaceTrackedBlock(boss.savedEchoDomainBlocks, sl, floorPos, Blocks.SCULK_CATALYST.defaultBlockState());
            }
        }
    }

    private static void raiseArenaWalls(TideSourcerEntity boss, ServerLevel sl, int currentHeight) {
        if (boss.echoDomainCenter == null) {
            return;
        }
        int centerX = BlockPos.containing((Position)boss.echoDomainCenter).getX();
        int centerY = BlockPos.containing((Position)boss.echoDomainCenter).getY() - 1;
        int centerZ = BlockPos.containing((Position)boss.echoDomainCenter).getZ();
        double innerRadiusSq = 420.25;
        double outerRadiusSq = 506.25;
        for (int x = centerX - 22 - 1; x <= centerX + 22 + 1; ++x) {
            for (int z = centerZ - 22 - 1; z <= centerZ + 22 + 1; ++z) {
                double dx = (double)x - boss.echoDomainCenter.x;
                double dz = (double)z - boss.echoDomainCenter.z;
                double distanceSq = dx * dx + dz * dz;
                if (distanceSq < innerRadiusSq || distanceSq > outerRadiusSq) continue;
                int surfaceY = sl.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z) - 1;
                int baseY = Math.max(centerY - 1, surfaceY);
                for (int yOffset = 1; yOffset <= currentHeight; ++yOffset) {
                    BlockPos wallPos = new BlockPos(x, baseY + yOffset, z);
                    BlockState currentState = sl.getBlockState(wallPos);
                    if (!currentState.isAir() && !currentState.getCollisionShape((BlockGetter)sl, wallPos).isEmpty() && !currentState.is(Blocks.REINFORCED_DEEPSLATE)) continue;
                    EchoingPulseDomain.replaceTrackedBlock(boss.savedEchoDomainBlocks, sl, wallPos, Blocks.REINFORCED_DEEPSLATE.defaultBlockState());
                }
                if (boss.attackTick % 4 != 0) continue;
                sl.sendParticles((ParticleOptions)ParticleTypes.SOUL, (double)x + 0.5, (double)(baseY + currentHeight) + 0.2, (double)z + 0.5, 1, 0.06, 0.06, 0.06, 0.0);
            }
        }
    }

    private static void renderCastingField(TideSourcerEntity boss, ServerLevel sl) {
        Vec3 center = boss.echoDomainCenter;
        if (center == null) {
            return;
        }
        AbyssalEffects.spawnCharge(sl, boss.position().add(0.0, 2.1, 0.0), 0.35, 0.55);
        if (boss.attackTick % 5 == 0) {
            double radius = 4.0 + (double)boss.attackTick * 0.45;
            EchoingPulseDomain.spawnRipple(sl, center.add(0.0, 0.08, 0.0), PLAYER_RIPPLE, Math.min(radius, 19.0), 14);
        }
    }

    private static void renderDomainAmbience(TideSourcerEntity boss, ServerLevel sl) {
        Vec3 center = boss.echoDomainCenter;
        if (center == null) {
            return;
        }
        if (boss.tickCount % 8 == 0) {
            double angle = sl.random.nextDouble() * Math.PI * 2.0;
            double radius = 5.0 + sl.random.nextDouble() * 15.0;
            double x = center.x + Math.cos(angle) * radius;
            double z = center.z + Math.sin(angle) * radius;
            int floorX = BlockPos.containing((double)x, (double)center.y, (double)z).getX();
            int floorZ = BlockPos.containing((double)x, (double)center.y, (double)z).getZ();
            int floorY = sl.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, floorX, floorZ) - 1;
            sl.sendParticles((ParticleOptions)ParticleTypes.SOUL_FIRE_FLAME, x, (double)floorY + 1.05, z, 1, 0.08, 0.02, 0.08, 0.0);
            sl.sendParticles((ParticleOptions)ParticleTypes.SOUL, x, (double)floorY + 1.05, z, 1, 0.08, 0.02, 0.08, 0.0);
        }
    }

    private static void emitPlayerRipples(TideSourcerEntity boss, ServerLevel sl) {
        Vec3 center = boss.echoDomainCenter;
        if (center == null) {
            return;
        }
        AABB arena = EchoingPulseDomain.createArenaBounds(center, 22.0, 8.0);
        List<Player> players = sl.getEntitiesOfClass(Player.class, arena, LivingEntity::isAlive);
        for (Player player : players) {
            int interval;
            boolean attacking;
            if (!EchoingPulseDomain.isInsideArena(center, player.position(), 21.0)) continue;
            if (player.isCrouching()) {
                boss.echoDomainConfusionTick = Math.max(boss.echoDomainConfusionTick, 12);
                continue;
            }
            boolean moving = player.getDeltaMovement().horizontalDistanceSqr() > 0.0025;
            boolean sprinting = player.isSprinting() && moving;
            boolean bl = attacking = player.getAttackAnim(0.0f) > 0.05f;
            if (!moving && !attacking || boss.tickCount % (interval = sprinting || attacking ? 3 : 5) != 0) continue;
            double radius = sprinting ? 1.95 : (attacking ? 1.6 : 1.2);
            int points = sprinting ? 14 : 10;
            EchoingPulseDomain.spawnRipple(sl, player.position().add(0.0, 0.05, 0.0), PLAYER_RIPPLE, radius, points);
        }
    }

    private static void emitBossRipples(TideSourcerEntity boss, ServerLevel sl) {
        double horizontalSpeed = boss.getDeltaMovement().horizontalDistanceSqr();
        if (boss.echoDomainConfusionTick > 0) {
            if (boss.tickCount % 10 == 0) {
                EchoingPulseDomain.spawnRipple(sl, boss.position().add(0.0, 0.05, 0.0), BOSS_RIPPLE, 0.9, 6);
            }
            return;
        }
        if (horizontalSpeed <= 0.002 && boss.attackState == 0) {
            return;
        }
        if (boss.tickCount % 4 != 0) {
            return;
        }
        double radius = boss.attackState == 0 ? 1.35 : 1.8;
        int points = boss.attackState == 0 ? 8 : 12;
        EchoingPulseDomain.spawnRipple(sl, boss.position().add(0.0, 0.05, 0.0), BOSS_RIPPLE, radius, points);
    }

    private static void emitHornGlow(TideSourcerEntity boss, ServerLevel sl) {
        Vec3 forward = boss.getLookAngle();
        Vec3 side = new Vec3(-forward.z, 0.0, forward.x);
        side = side.lengthSqr() < 1.0E-4 ? new Vec3(0.35, 0.0, 0.0) : side.normalize().scale(0.35);
        Vec3 headPos = boss.position().add(0.0, (double)boss.getBbHeight() * 0.92, 0.0);
        Vec3 leftHorn = headPos.add(side).add(0.0, 0.18, 0.0);
        Vec3 rightHorn = headPos.subtract(side).add(0.0, 0.18, 0.0);
        sl.sendParticles((ParticleOptions)HORN_GLOW, leftHorn.x, leftHorn.y, leftHorn.z, 1, 0.04, 0.04, 0.04, 0.0);
        sl.sendParticles((ParticleOptions)HORN_GLOW, rightHorn.x, rightHorn.y, rightHorn.z, 1, 0.04, 0.04, 0.04, 0.0);
        if (boss.tickCount % 6 == 0) {
            sl.sendParticles((ParticleOptions)ParticleTypes.SMOKE, leftHorn.x, leftHorn.y, leftHorn.z, 1, 0.03, 0.04, 0.03, 0.0);
            sl.sendParticles((ParticleOptions)ParticleTypes.SMOKE, rightHorn.x, rightHorn.y, rightHorn.z, 1, 0.03, 0.04, 0.03, 0.0);
        }
    }

    private static void spawnRipple(ServerLevel sl, Vec3 center, DustParticleOptions particle, double radius, int points) {
        for (int i = 0; i < points; ++i) {
            double angle = Math.PI * 2 * (double)i / (double)points;
            double x = center.x + Math.cos(angle) * radius;
            double z = center.z + Math.sin(angle) * radius;
            sl.sendParticles((ParticleOptions)particle, x, center.y, z, 1, 0.02, 0.0, 0.02, 0.0);
        }
    }

    private static boolean isInsideArena(Vec3 center, Vec3 pos, double radius) {
        double dx = pos.x - center.x;
        double dz = pos.z - center.z;
        return dx * dx + dz * dz <= radius * radius;
    }

    private static AABB createArenaBounds(Vec3 center, double radius, double height) {
        return new AABB(center.x - radius, center.y - 2.0, center.z - radius, center.x + radius, center.y + height, center.z + radius);
    }

    private static void replaceTrackedBlock(Map<BlockPos, BlockState> savedBlocks, ServerLevel sl, BlockPos pos, BlockState newState) {
        if (!((Boolean)AbyssalConfig.COMMON.allowTerrainChanges.get()).booleanValue()) {
            return;
        }
        BlockPos immutablePos = pos.immutable();
        savedBlocks.putIfAbsent(immutablePos, sl.getBlockState(immutablePos));
        sl.setBlock(immutablePos, newState, 3);
    }

    private static void collapseDomain(TideSourcerEntity boss, ServerLevel sl) {
        if (boss.echoDomainCenter != null) {
            AbyssalEffects.play(sl, boss.echoDomainCenter, SoundEvents.SCULK_SHRIEKER_SHRIEK, 2.5f, 0.85f);
            AbyssalEffects.spawnImpact(sl, boss.echoDomainCenter.add(0.0, 1.0, 0.0), 1.2, 0.8);
        }
        for (Map.Entry<BlockPos, BlockState> entry : boss.savedEchoDomainBlocks.entrySet()) {
            sl.setBlock(entry.getKey(), entry.getValue(), 3);
        }
        boss.savedEchoDomainBlocks.clear();
        boss.echoDomainActiveTick = 0;
        boss.echoDomainConfusionTick = 0;
        boss.echoDomainCenter = null;
        boss.setInvisible(false);
    }
}

