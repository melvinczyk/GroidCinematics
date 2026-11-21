/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.damagesource.DamageSource
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.phys.Vec3
 */
package com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.anti_cheese;

import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.ZaevorathBossEntity;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class ZaevorathContainmentHandler {
    private static final double SAFE_RADIUS = 25.0;
    private static final double OUTER_RADIUS = 40.0;
    private static final double TELEPORT_INSET = 1.5;
    private static final int SUSTAINED_VIOLATION_TICKS = 60;
    private static final int COMBAT_TELEPORT_DELAY_TICKS = 60;
    private static final double MAX_Y_OFFSET_UP = 8.0;
    private static final double MAX_Y_OFFSET_DOWN = -2.5;
    private final Map<UUID, Integer> pushViolationTicks = new HashMap<UUID, Integer>();
    private final Map<UUID, Integer> pendingCombatTeleportTicks = new HashMap<UUID, Integer>();

    public void tick(ZaevorathBossEntity boss) {
        if (boss.level().isClientSide) {
            return;
        }
        Vec3 bossPos = boss.position();
        var nearby = boss.level().getEntitiesOfClass(LivingEntity.class, boss.getBoundingBox().inflate(40.0));
        boolean doYCheck = boss.tickCount % 2 == 0;
        for (LivingEntity entity : nearby) {
            double yDiff;
            if (!this.isContainable(boss, entity)) continue;
            double distance = this.horizontalDistance(bossPos, entity.position());
            if (doYCheck && distance <= 25.0 && ((yDiff = entity.getY() - bossPos.y) > 8.0 || yDiff < -2.5) && boss.hasLineOfSight(entity)) {
                entity.teleportTo(entity.getX(), bossPos.y, entity.getZ());
                entity.setDeltaMovement(entity.getDeltaMovement().multiply(1.0, 0.0, 1.0));
            }
            if (distance <= 25.0 || distance > 40.0 || !boss.hasLineOfSight(entity)) {
                this.pushViolationTicks.remove(entity.getUUID());
                continue;
            }
            this.pushEntityInward(entity, bossPos, distance);
            int violationTicks = this.pushViolationTicks.merge(entity.getUUID(), 1, Integer::sum);
            if (violationTicks < 60) continue;
            this.teleportToSafeZone(entity, bossPos);
            this.pushViolationTicks.remove(entity.getUUID());
        }
        this.tickPendingCombatTeleports(boss, bossPos);
    }

    public void onBossDamaged(ZaevorathBossEntity boss, DamageSource source) {
        if (boss.level().isClientSide) {
            return;
        }
        Entity entity = source.getEntity();
        if (!(entity instanceof LivingEntity)) {
            return;
        }
        LivingEntity attacker = (LivingEntity)entity;
        if (!this.isContainable(boss, attacker)) {
            return;
        }
        Vec3 bossPos = boss.position();
        if (this.horizontalDistance(bossPos, attacker.position()) <= 25.0) {
            return;
        }
        if (boss.hasLineOfSight(attacker)) {
            this.pendingCombatTeleportTicks.put(attacker.getUUID(), 60);
        } else {
            this.teleportToSafeZone(attacker, bossPos);
            this.pendingCombatTeleportTicks.remove(attacker.getUUID());
        }
    }

    private void tickPendingCombatTeleports(ZaevorathBossEntity boss, Vec3 bossPos) {
        if (this.pendingCombatTeleportTicks.isEmpty()) {
            return;
        }
        ServerLevel level = (ServerLevel)boss.level();
        this.pendingCombatTeleportTicks.entrySet().removeIf(entry -> {
            LivingEntity attacker;
            Entity entity = level.getEntity((UUID)entry.getKey());
            if (!(entity instanceof LivingEntity) || !(attacker = (LivingEntity)entity).isAlive()) {
                return true;
            }
            if (this.horizontalDistance(bossPos, attacker.position()) <= 25.0) {
                return true;
            }
            int remaining = (Integer)entry.getValue() - 1;
            if (remaining <= 0) {
                this.teleportToSafeZone(attacker, bossPos);
                return true;
            }
            entry.setValue(remaining);
            return false;
        });
    }

    private void pushEntityInward(LivingEntity entity, Vec3 bossPos, double distance) {
        Vec3 entityPos = entity.position();
        double dx = bossPos.x - entityPos.x;
        double dz = bossPos.z - entityPos.z;
        double length = Math.sqrt(dx * dx + dz * dz);
        if (length < 0.001) {
            return;
        }
        double bandProgress = (distance - 25.0) / 15.0;
        float pushStrength = (float)(1.75 + bandProgress);
        Vec3 currentMotion = entity.getDeltaMovement();
        entity.setDeltaMovement(dx / length * (double)pushStrength, currentMotion.y, dz / length * (double)pushStrength);
        entity.hurtMarked = true;
    }

    private void teleportToSafeZone(LivingEntity entity, Vec3 bossPos) {
        Vec3 entityPos = entity.position();
        double dx = entityPos.x - bossPos.x;
        double dz = entityPos.z - bossPos.z;
        double length = Math.sqrt(dx * dx + dz * dz);
        double dirX = length < 0.001 ? 1.0 : dx / length;
        double dirZ = length < 0.001 ? 0.0 : dz / length;
        double targetDistance = 23.5;
        entity.teleportTo(bossPos.x + dirX * targetDistance, bossPos.y, bossPos.z + dirZ * targetDistance);
        entity.setDeltaMovement(Vec3.ZERO);
    }

    private boolean isContainable(ZaevorathBossEntity boss, LivingEntity entity) {
        Player player;
        if (entity == boss || !entity.isAlive()) {
            return false;
        }
        return !(entity instanceof Player) || !(player = (Player)entity).isSpectator() && !player.isCreative();
    }

    private double horizontalDistance(Vec3 a, Vec3 b) {
        double dx = a.x - b.x;
        double dz = a.z - b.z;
        return Math.sqrt(dx * dx + dz * dz);
    }

    public static double getSafeRadius() {
        return 25.0;
    }
}

