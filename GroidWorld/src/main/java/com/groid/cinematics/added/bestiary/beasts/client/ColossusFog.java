/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.event.ViewportEvent$ComputeFogColor
 *  net.minecraftforge.client.event.ViewportEvent$RenderFog
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 */
package com.groid.cinematics.added.bestiary.beasts.client;

import com.groid.cinematics.added.bestiary.beasts.IceColossus;
import com.groid.cinematics.added.bestiary.neo.fml.common.EventBusSubscriber;
import com.groid.cinematics.added.bestiary.neo.neoforge.client.event.ClientTickEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

@EventBusSubscriber(modid="bestiary", value={Dist.CLIENT})
public final class ColossusFog {
    private static float shown;

    private ColossusFog() {
    }

    private static float strength() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            return 0.0f;
        }
        float want = 0.0f;
        for (IceColossus c : mc.level.getEntitiesOfClass(IceColossus.class, mc.player.getBoundingBox().inflate(48.0))) {
            float near = 1.0f - Mth.clamp((float)((c.distanceTo((Entity)mc.player) - 24.0f) / 24.0f), (float)0.0f, (float)1.0f);
            want = Math.max(want, c.fog() * near);
        }
        shown += (want - shown) * 0.02f;
        return shown;
    }

    @SubscribeEvent
    public static void fog(ViewportEvent.RenderFog e) {
        float s = ColossusFog.strength();
        if (s < 0.01f) {
            return;
        }
        e.setNearPlaneDistance(Mth.lerp((float)s, (float)e.getNearPlaneDistance(), (float)-4.0f));
        e.setFarPlaneDistance(Mth.lerp((float)s, (float)e.getFarPlaneDistance(), (float)30.0f));
        e.setCanceled(true);
    }

    @SubscribeEvent
    public static void hitboxes(ClientTickEvent.Post e) {
        if (Boolean.getBoolean("bestiary.hitboxes")) {
            Minecraft.getInstance().getEntityRenderDispatcher().setRenderHitBoxes(true);
        }
    }

    @SubscribeEvent
    public static void colour(ViewportEvent.ComputeFogColor e) {
        float s = shown;
        if (s < 0.01f) {
            return;
        }
        e.setRed(Mth.lerp((float)s, (float)e.getRed(), (float)0.8f));
        e.setGreen(Mth.lerp((float)s, (float)e.getGreen(), (float)0.88f));
        e.setBlue(Mth.lerp((float)s, (float)e.getBlue(), (float)0.96f));
    }
}

