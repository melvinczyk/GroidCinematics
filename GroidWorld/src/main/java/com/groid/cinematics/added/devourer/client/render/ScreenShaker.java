package com.groid.cinematics.added.devourer.client.render;

import com.groid.cinematics.added.devourer.DogConfig;
import com.groid.cinematics.added.devourer.client.render.Phase2TransitionEffects;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

public final class ScreenShaker {
    private static final double BREATH_FOV_DEG = 2.0;
    private static final double BREATH_PERIOD_SECONDS = 3.5;
    private static final float ROLL_DRIFT_DEG = 0.8f;
    private static final double ROLL_PERIOD_SECONDS = 5.2;
    private static final double PUNCH_FOV_DEG = 9.0;
    private static final float PUNCH_DECAY_TICKS = 30.0f;
    private static float kickAmplitudeDeg = 0.0f;
    private static float kickTicksTotal = 0.0f;
    private static float kickStartTime = 0.0f;
    private static float punchStartTime = -1.0f;

    private ScreenShaker() {
    }

    public static void kick(float amplitudeDeg, int ticks) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || !((Boolean)DogConfig.CLIENT.screenShakeEnabled.get()).booleanValue()) {
            return;
        }
        kickAmplitudeDeg = amplitudeDeg;
        kickTicksTotal = ticks;
        punchStartTime = kickStartTime = (float)minecraft.level.getGameTime();
    }

    public static void tremor(float amplitudeDeg, int ticks) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || kickAmplitudeDeg > amplitudeDeg || !((Boolean)DogConfig.CLIENT.screenShakeEnabled.get()).booleanValue()) {
            return;
        }
        kickAmplitudeDeg = amplitudeDeg;
        kickTicksTotal = ticks;
        kickStartTime = minecraft.level.getGameTime();
    }

    @SubscribeEvent
    public static void onComputeCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        float grip;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        float now = (float)minecraft.level.getGameTime() + (float)event.getPartialTick();
        if (kickAmplitudeDeg > 0.0f && kickTicksTotal > 0.0f) {
            float age = now - kickStartTime;
            if (age >= 0.0f && age < kickTicksTotal) {
                float envelope = 1.0f - age / kickTicksTotal;
                float strength = kickAmplitudeDeg * envelope * envelope;
                event.setYaw(event.getYaw() + strength * (float)Math.sin((double)age * 2.17));
                event.setPitch(event.getPitch() + strength * (float)Math.sin((double)age * 1.13 + 1.7));
                event.setRoll(event.getRoll() + strength * 0.8f * (float)Math.sin((double)age * 1.61 + 0.6));
            } else if (age >= kickTicksTotal) {
                kickAmplitudeDeg = 0.0f;
            }
        }
        if ((grip = Phase2TransitionEffects.ambientIntensity()) > 0.0f) {
            double seconds = (double)now / 20.0;
            event.setRoll(event.getRoll() + grip * 0.8f * (float)Math.sin(seconds * (Math.PI * 2) / 5.2));
        }
    }

    @SubscribeEvent
    public static void onComputeFov(ViewportEvent.ComputeFov event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        float now = (float)minecraft.level.getGameTime() + (float)event.getPartialTick();
        double fov = event.getFOV();
        float grip = Phase2TransitionEffects.ambientIntensity();
        if (grip > 0.0f) {
            double seconds = (double)now / 20.0;
            fov += (double)grip * 2.0 * Math.sin(seconds * (Math.PI * 2) / 3.5);
        }
        if (punchStartTime >= 0.0f) {
            float age = now - punchStartTime;
            if (age >= 0.0f && age < 30.0f) {
                float envelope = 1.0f - age / 30.0f;
                fov += 9.0 * (double)envelope * (double)envelope * (double)envelope;
            } else if (age >= 30.0f) {
                punchStartTime = -1.0f;
            }
        }
        if (fov != event.getFOV()) {
            event.setFOV(Mth.clamp((double)fov, (double)10.0, (double)170.0));
        }
    }
}

