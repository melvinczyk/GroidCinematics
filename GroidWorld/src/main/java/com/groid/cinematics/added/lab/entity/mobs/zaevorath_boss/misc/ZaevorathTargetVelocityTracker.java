/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.phys.Vec3
 */
package com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.misc;

import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.ZaevorathBossEntity;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class ZaevorathTargetVelocityTracker {
    private static final Map<UUID, BossTrackingData> bossTrackers = new HashMap<UUID, BossTrackingData>();
    private static final int VELOCITY_HISTORY_SIZE = 5;

    public static void trackTargetMovement(ZaevorathBossEntity zaevorath) {
        LivingEntity target = zaevorath.getTarget();
        if (target == null || !target.isAlive()) {
            return;
        }
        UUID bossId = zaevorath.getUUID();
        BossTrackingData data = bossTrackers.computeIfAbsent(bossId, k -> new BossTrackingData());
        ++data.velocityTrackingTicks;
        if (data.velocityTrackingTicks % 2 == 0) {
            Vec3 currentPos = target.position();
            if (!data.lastTargetPosition.equals(Vec3.ZERO)) {
                Vec3 actualVelocity = currentPos.subtract(data.lastTargetPosition).scale(0.5);
                data.velocityHistory.add(actualVelocity);
                if (data.velocityHistory.size() > 5) {
                    data.velocityHistory.remove(0);
                }
                if (!data.velocityHistory.isEmpty()) {
                    Vec3 sum = Vec3.ZERO;
                    double totalWeight = 0.0;
                    for (int i = 0; i < data.velocityHistory.size(); ++i) {
                        double weight = i + 1;
                        sum = sum.add(data.velocityHistory.get(i).scale(weight));
                        totalWeight += weight;
                    }
                    data.averageTargetVelocity = sum.scale(1.0 / totalWeight);
                }
            }
            data.lastTargetPosition = currentPos;
        }
    }

    public static Vec3 getAverageTargetVelocity(ZaevorathBossEntity zaevorath) {
        UUID bossId = zaevorath.getUUID();
        BossTrackingData data = bossTrackers.get(bossId);
        return data != null ? data.averageTargetVelocity : Vec3.ZERO;
    }

    public static void clearHistory(ZaevorathBossEntity zaevorath) {
        UUID bossId = zaevorath.getUUID();
        BossTrackingData data = bossTrackers.get(bossId);
        if (data != null) {
            data.velocityHistory.clear();
            data.averageTargetVelocity = Vec3.ZERO;
            data.lastTargetPosition = Vec3.ZERO;
            data.velocityTrackingTicks = 0;
        }
    }

    public static void removeBossTracker(ZaevorathBossEntity zaevorath) {
        UUID bossId = zaevorath.getUUID();
        bossTrackers.remove(bossId);
    }

    private static class BossTrackingData {
        Vec3 lastTargetPosition = Vec3.ZERO;
        Vec3 averageTargetVelocity = Vec3.ZERO;
        int velocityTrackingTicks = 0;
        List<Vec3> velocityHistory = new ArrayList<Vec3>();

        private BossTrackingData() {
        }
    }
}

