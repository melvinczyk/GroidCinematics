/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.renderer.FogRenderer$FogMode
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.Holder
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.event.ViewportEvent$ComputeFogColor
 *  net.minecraftforge.client.event.ViewportEvent$RenderFog
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 */
package com.groid.cinematics.added.bestiary.beasts.client;

import com.groid.cinematics.added.bestiary.neo.fml.common.EventBusSubscriber;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

@EventBusSubscriber(modid="bestiary", value={Dist.CLIENT})
public final class RotmireFog {
    private static final ResourceLocation ROTMIRE = new ResourceLocation("bestiary", "rotmire");
    private static float in;
    private static long last;
    private static final ResourceLocation EDGE;
    private static float share;

    private RotmireFog() {
    }

    private static float amount() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            return 0.0f;
        }
        long now = mc.level.getGameTime();
        if (now != last) {
            last = now;
            if (now % 5L == 0L) {
                float sum = 0.0f;
                int n = 0;
                BlockPos at = mc.player.blockPosition();
                for (int dx = -24; dx <= 24; dx += 12) {
                    for (int dz = -24; dz <= 24; dz += 12) {
                        Holder b = mc.level.getBiome(at.offset(dx, 0, dz));
                        sum += b.is(ROTMIRE) ? 1.0f : (b.is(EDGE) ? 0.45f : 0.0f);
                        ++n;
                    }
                }
                share = sum / (float)n;
            }
            in += (share - in) * 0.03f;
        }
        return in;
    }

    @SubscribeEvent
    public static void fog(ViewportEvent.RenderFog e) {
        float k = RotmireFog.amount();
        if (k < 0.01f || e.getMode() != FogRenderer.FogMode.FOG_TERRAIN) {
            return;
        }
        float end = Mth.lerp((float)k, (float)e.getFarPlaneDistance(), (float)Math.min(e.getFarPlaneDistance(), 72.0f));
        e.setFarPlaneDistance(end);
        e.setNearPlaneDistance(Mth.lerp((float)k, (float)e.getNearPlaneDistance(), (float)(end * 0.2f)));
        e.setCanceled(true);
    }

    @SubscribeEvent
    public static void colour(ViewportEvent.ComputeFogColor e) {
        float k = RotmireFog.amount() * 0.45f;
        if (k < 0.01f) {
            return;
        }
        e.setRed(Mth.lerp((float)k, (float)e.getRed(), (float)0.46f));
        e.setGreen(Mth.lerp((float)k, (float)e.getGreen(), (float)0.52f));
        e.setBlue(Mth.lerp((float)k, (float)e.getBlue(), (float)0.34f));
    }

    static {
        EDGE = new ResourceLocation("bestiary", "rotmire_edge");
    }
}

