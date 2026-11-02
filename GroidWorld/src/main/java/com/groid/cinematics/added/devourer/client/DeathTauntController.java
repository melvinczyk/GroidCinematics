package com.groid.cinematics.added.devourer.client;

import com.groid.cinematics.added.devourer.client.overlay.BossQuoteOverlay;
import com.groid.cinematics.added.devourer.client.screen.DeathTauntScreen;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

public final class DeathTauntController {
    private static final long DELAY_MS = 2500L;
    private static final long FADE_IN_MS = 650L;
    private static long holdUntil = 0L;
    private static Screen pendingDeathScreen = null;
    private static long deathScreenOpenedAt = 0L;

    private DeathTauntController() {
    }

    public static void arm() {
        holdUntil = Util.getMillis() + 2500L;
        deathScreenOpenedAt = 0L;
        Minecraft mc = Minecraft.getInstance();
        Screen screen = mc.screen;
        if (screen instanceof DeathScreen) {
            DeathScreen ds = (DeathScreen)screen;
            pendingDeathScreen = ds;
        }
        mc.setScreen((Screen)new DeathTauntScreen());
    }

    @SubscribeEvent
    public static void onScreenRender(ScreenEvent.Render.Post event) {
        BossQuoteOverlay.renderDeathTauntOverScreen(event.getGuiGraphics(), event.getScreen().width, event.getScreen().height);
    }

    @SubscribeEvent
    public static void onScreenOpening(ScreenEvent.Opening event) {
        Screen screen = event.getNewScreen();
        if (!(screen instanceof DeathScreen)) {
            return;
        }
        DeathScreen ds = (DeathScreen)screen;
        if (Util.getMillis() >= holdUntil) {
            return;
        }
        event.setCanceled(true);
        pendingDeathScreen = ds;
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        Minecraft mc = Minecraft.getInstance();
        boolean showingGloat = mc.screen instanceof DeathTauntScreen;
        if (event.phase != TickEvent.Phase.END || !showingGloat && pendingDeathScreen == null) {
            return;
        }
        if (mc.level == null) {
            pendingDeathScreen = null;
            holdUntil = 0L;
            mc.setScreen(null);
            return;
        }
        if (Util.getMillis() < holdUntil) {
            return;
        }
        if (pendingDeathScreen != null) {
            mc.setScreen(pendingDeathScreen);
            pendingDeathScreen = null;
            deathScreenOpenedAt = Util.getMillis();
        } else if (showingGloat) {
            mc.setScreen(null);
        }
    }

    @SubscribeEvent
    public static void onDeathScreenRender(ScreenEvent.Render.Post event) {
        if (deathScreenOpenedAt == 0L || !(event.getScreen() instanceof DeathScreen)) {
            return;
        }
        long since = Util.getMillis() - deathScreenOpenedAt;
        if (since < 0L || since >= 650L) {
            return;
        }
        int alpha = (int)(255.0f * (1.0f - (float)since / 650.0f));
        int w = event.getScreen().width;
        int h = event.getScreen().height;
        event.getGuiGraphics().fill(0, 0, w, h, alpha << 24);
    }
}

