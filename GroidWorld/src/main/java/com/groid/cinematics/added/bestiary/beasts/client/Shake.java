/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.util.Mth
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.event.ViewportEvent$ComputeCameraAngles
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 */
package com.groid.cinematics.added.bestiary.beasts.client;

import com.groid.cinematics.added.bestiary.neo.fml.common.EventBusSubscriber;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

@EventBusSubscriber(modid="bestiary", value={Dist.CLIENT})
public final class Shake {
    private static float strength;
    private static long until;
    private static long from;

    private Shake() {
    }

    public static void add(double x, double y, double z, float power, float radius, int ticks) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return;
        }
        double d = mc.player.position().distanceTo(new Vec3(x, y, z));
        if (d > (double)radius) {
            return;
        }
        float s = power * (float)(1.0 - d / (double)radius);
        long now = mc.level.getGameTime();
        if (now < until && s <= Shake.currentStrength(now)) {
            return;
        }
        strength = Math.min(1.5f, s);
        from = now;
        until = now + (long)Math.max(4, ticks);
    }

    private static float currentStrength(long now) {
        if (now >= until) {
            return 0.0f;
        }
        float t = (float)(now - from) / (float)Math.max(1L, until - from);
        return strength * (1.0f - t) * (1.0f - t);
    }

    @SubscribeEvent
    public static void camera(ViewportEvent.ComputeCameraAngles e) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        long now = mc.level.getGameTime();
        float s = Shake.currentStrength(now);
        if (s <= 0.001f) {
            return;
        }
        float t = (float)((double)now + e.getPartialTick());
        e.setPitch(e.getPitch() + s * 1.6f * (Mth.sin((float)(t * 2.9f)) + 0.5f * Mth.sin((float)(t * 5.3f))));
        e.setYaw(e.getYaw() + s * 1.2f * (Mth.sin((float)(t * 3.7f + 1.3f)) + 0.4f * Mth.sin((float)(t * 6.1f))));
        e.setRoll(e.getRoll() + s * 1.1f * Mth.sin((float)(t * 4.3f + 2.1f)));
    }
}

