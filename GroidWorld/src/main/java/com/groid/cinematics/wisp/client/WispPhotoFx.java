package com.groid.cinematics.wisp.client;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.client.CameraType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * "Take a picture": the camera swings round to look at the player from the front with the HUD hidden, a screenshot is taken a few ticks later (once the new view has been
 * drawn), and everything goes back. The file lands in the usual screenshots folder.
 */
@Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class WispPhotoFx {
    private static int t = -1;
    private static CameraType camera;
    private static boolean hidden;

    private WispPhotoFx() {}

    public static void start() {
        var mc = Minecraft.getInstance();
        if (t >= 0 || mc.level == null) return;
        camera = mc.options.getCameraType();
        hidden = mc.options.hideGui;
        mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
        mc.options.hideGui = true;
        t = 0;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END || t < 0) return;
        var mc = Minecraft.getInstance();
        if (mc.level == null) {
            t = -1;
            return;
        }
        t++;
        if (t == 8) Screenshot.grab(mc.gameDirectory, mc.getMainRenderTarget(), msg -> mc.execute(() -> mc.gui.getChat().addMessage(msg)));
        if (t >= 12) {
            mc.options.setCameraType(camera);
            mc.options.hideGui = hidden;
            t = -1;
        }
    }
}
