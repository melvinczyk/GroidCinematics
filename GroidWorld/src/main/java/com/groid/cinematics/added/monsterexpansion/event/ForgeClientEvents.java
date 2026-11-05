package com.groid.cinematics.added.monsterexpansion.event;

import com.groid.cinematics.added.monsterexpansion.client.RoarShakeHandler;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** GROID: cut to the camera shake of the original's client events (the rider input, quest and mouse handling are not ported). Registered by MonsterExpansionBoot. */
@OnlyIn(Dist.CLIENT)
public class ForgeClientEvents {
    @SubscribeEvent
    public static void onCameraSetup(ViewportEvent.ComputeCameraAngles event) {
        RoarShakeHandler.onRenderCamera(event);
    }

    @SubscribeEvent
    public static void onClientTickShake(TickEvent.ClientTickEvent event) {
        RoarShakeHandler.onClientTick(event);
    }
}
