package com.groid.cinematics.added.devourer.client.render;

import com.groid.cinematics.added.devourer.entity.projectile.DogLaserVolleyEntity;
import java.util.LinkedHashSet;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

public final class LaserCameraShake {
    private static final float SHAKE_DURATION_TICKS = 6.0f;
    private static final float SHAKE_AMPLITUDE_DEG = 0.9f;
    private static final double SHAKE_RANGE = 90.0;
    private static final Set<DogLaserVolleyEntity> ACTIVE = new LinkedHashSet<DogLaserVolleyEntity>();

    private LaserCameraShake() {
    }

    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        Entity entity;
        if (event.getLevel().isClientSide && (entity = event.getEntity()) instanceof DogLaserVolleyEntity) {
            DogLaserVolleyEntity volley = (DogLaserVolleyEntity)entity;
            ACTIVE.add(volley);
        }
    }

    @SubscribeEvent
    public static void onEntityLeave(EntityLeaveLevelEvent event) {
        Entity entity = event.getEntity();
        if (entity instanceof DogLaserVolleyEntity) {
            DogLaserVolleyEntity volley = (DogLaserVolleyEntity)entity;
            ACTIVE.remove(volley);
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END && !ACTIVE.isEmpty()) {
            if (Minecraft.getInstance().level == null) {
                ACTIVE.clear();
            } else {
                ACTIVE.removeIf(volley -> volley.isRemoved() || volley.level() != Minecraft.getInstance().level);
            }
        }
    }

    @SubscribeEvent
    public static void onComputeCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        if (ACTIVE.isEmpty()) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null || minecraft.isPaused()) {
            return;
        }
        float strongest = 0.0f;
        for (DogLaserVolleyEntity volley : ACTIVE) {
            double distance;
            float sinceFire = (float)volley.tickCount + (float)event.getPartialTick() - (float)volley.getTelegraphTicks();
            if (sinceFire <= 0.0f || sinceFire >= 6.0f || (distance = (double)minecraft.player.distanceTo((Entity)volley)) >= 90.0) continue;
            float falloff = 1.0f - (float)(distance / 90.0);
            float envelope = 1.0f - sinceFire / 6.0f;
            strongest = Math.max(strongest, 0.9f * falloff * envelope);
        }
        if (strongest <= 0.0f) {
            return;
        }
        float t = (float)(((double)minecraft.level.getGameTime() + event.getPartialTick()) * 2.4);
        event.setYaw(event.getYaw() + strongest * (float)Math.sin(t * 1.13f));
        event.setPitch(event.getPitch() + strongest * (float)Math.sin(t * 1.71f + 1.3f));
        event.setRoll(event.getRoll() + strongest * 0.6f * (float)Math.sin(t * 2.31f + 2.6f));
    }
}

