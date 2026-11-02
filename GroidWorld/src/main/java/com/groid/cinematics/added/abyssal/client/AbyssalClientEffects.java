package com.groid.cinematics.added.abyssal.client;

import com.groid.cinematics.added.abyssal.config.AbyssalConfig;
import com.groid.cinematics.added.abyssal.entity.custom.TideSourcerEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.client.event.ViewportEvent;

public final class AbyssalClientEffects {
    private AbyssalClientEffects() {
    }

    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        if (!((Boolean)AbyssalConfig.CLIENT.screenShakeEnabled.get()).booleanValue()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null) {
            return;
        }
        TideSourcerEntity closestBoss = null;
        double closestDistanceSqr = Double.MAX_VALUE;
        AABB searchArea = minecraft.player.getBoundingBox().inflate(72.0);
        for (TideSourcerEntity boss : minecraft.level.getEntitiesOfClass(TideSourcerEntity.class, searchArea, entity -> !entity.isClone && entity.isAlive())) {
            double distanceSqr = boss.distanceToSqr((Entity)minecraft.player);
            if (!(distanceSqr < closestDistanceSqr)) continue;
            closestDistanceSqr = distanceSqr;
            closestBoss = boss;
        }
        if (closestBoss == null) {
            return;
        }
        float intensity = AbyssalClientEffects.getShakeIntensity(closestBoss);
        if (intensity <= 0.0f) {
            return;
        }
        float distanceFactor = (float)Mth.clamp((double)(1.0 - Math.sqrt(closestDistanceSqr) / 72.0), (double)0.0, (double)1.0);
        float strength = ((Double)AbyssalConfig.CLIENT.screenShakeStrength.get()).floatValue();
        float time = (float)minecraft.player.tickCount + (float)event.getPartialTick();
        float shake = intensity * distanceFactor * strength;
        event.setPitch(event.getPitch() + Mth.sin((float)(time * 1.73f)) * shake * 0.55f);
        event.setYaw(event.getYaw() + Mth.sin((float)(time * 1.21f + 1.7f)) * shake * 0.35f);
        event.setRoll(event.getRoll() + Mth.sin((float)(time * 2.07f + 0.4f)) * shake * 0.8f);
    }

    private static float getShakeIntensity(TideSourcerEntity boss) {
        int entranceTicks = boss.getSyncedEntranceTicks();
        if (entranceTicks > 0) {
            return 1.1f;
        }
        int state = boss.getSyncedAttackState();
        int tick = boss.getSyncedAttackTick();
        float phaseBonus = boss.isSyncedPhaseTwo() ? 0.08f : 0.0f;
        return switch (state) {
            case 2 -> {
                if (AbyssalClientEffects.isNear(tick, 35, 6) || AbyssalClientEffects.isNear(tick, 50, 8)) {
                    yield 1.25f + phaseBonus;
                }
                yield 0.18f;
            }
            case 3 -> {
                if (AbyssalClientEffects.isNear(tick, 20, 7) || AbyssalClientEffects.isNear(tick, 75, 8)) {
                    yield 0.9f + phaseBonus;
                }
                yield 0.12f;
            }
            case 4 -> {
                if (tick >= 20 && tick <= 80) {
                    yield 0.24f + phaseBonus;
                }
                yield 0.08f;
            }
            case 5 -> {
                if (tick <= 8) {
                    yield 0.45f + phaseBonus;
                }
                yield 0.0f;
            }
            case 6, 9, 10 -> 0.35f + phaseBonus;
            case 100 -> 0.75f;
            default -> phaseBonus * 0.35f;
        };
    }

    private static boolean isNear(int value, int target, int window) {
        return Math.abs(value - target) <= window;
    }
}

