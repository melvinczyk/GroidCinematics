package com.groid.cinematics.added.devourer.client.render;

import com.groid.cinematics.added.devourer.client.overlay.SpaceFractureOverlay;
import com.groid.cinematics.added.devourer.client.render.Phase2TransitionEffects;
import com.groid.cinematics.added.devourer.client.render.ScreenShaker;
import com.groid.cinematics.added.devourer.client.sound.DogBossMusic;
import com.groid.cinematics.added.devourer.entity.boss.DevourerHeadEntity;
import com.groid.cinematics.added.devourer.entity.boss.DevourerPhase;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

public final class DogIntroEffects {
    private static boolean introHiding = false;
    private static double hideAboveY = 0.0;

    private DogIntroEffects() {
    }

    public static void onStage(byte stage, double x, double y, double z) {
        switch (stage) {
            case 15: {
                Phase2TransitionEffects.worldBurst(x, y, z, 14.0f, 2, 0.7f);
                ScreenShaker.tremor(0.6f, 12);
                break;
            }
            case 16: {
                Phase2TransitionEffects.worldBurst(x, y, z, 42.0f, 3, 0.95f);
                SpaceFractureOverlay.flash();
                ScreenShaker.kick(2.4f, 40);
                break;
            }
            case 17: {
                introHiding = true;
                hideAboveY = y;
                DogBossMusic.requestIntroStart();
                break;
            }
            case 18: {
                introHiding = false;
                break;
            }
        }
    }

    public static boolean hidesInSky(Entity entity) {
        return introHiding && entity.getY() > hideAboveY;
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !introHiding) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            introHiding = false;
            return;
        }
        for (Entity entity : mc.level.entitiesForRendering()) {
            DevourerHeadEntity head;
            if (!(entity instanceof DevourerHeadEntity) || (head = (DevourerHeadEntity)entity).getPhase() != DevourerPhase.INTRO) continue;
            return;
        }
        introHiding = false;
    }
}

