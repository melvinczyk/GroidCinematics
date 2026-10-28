package com.groid.cinematics.view.client;

import com.groid.cine.client.ClientScenes;
import com.groid.cinematics.GroidCinematics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Battle view, for the one viewed: a small eye bottom right with how many are watching them now (sent by {@code view/BattleView}). */
@Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class WatchedEye {
    /** The eye, 9 by 5: 1 white, 2 the iris, 3 the pupil. */
    private static final String[] EYE = {
            "..11111..",
            ".1122211.",
            "112232211",
            ".1122211.",
            "..11111.."};
    private static int count;

    private WatchedEye() {}

    public static void set(int c) {
        count = c;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        if (Minecraft.getInstance().level == null) count = 0;                                         // a new world, a new audience
    }

    @SubscribeEvent
    public static void render(RenderGuiEvent.Post e) {
        Minecraft mc = Minecraft.getInstance();
        if (count <= 0 || mc.options.hideGui || ClientScenes.running()) return;
        GuiGraphics g = e.getGuiGraphics();
        String n = String.valueOf(count);
        int w = e.getWindow().getGuiScaledWidth(), h = e.getWindow().getGuiScaledHeight();
        int x = w - 4 - mc.font.width(n) - 2 - EYE[0].length() * 2, y = h - 4 - EYE.length * 2;
        // a slow blink: the eye shuts to its middle row for a few ticks every five seconds
        boolean shut = mc.player != null && mc.player.tickCount % 100 < 4;
        for (int r = 0; r < EYE.length; r++) {
            if (shut && r != 2) continue;
            for (int c = 0; c < EYE[r].length(); c++) {
                char k = EYE[r].charAt(c);
                if (k == '.') continue;
                int col = shut ? 0xFFDDDDDD : k == '1' ? 0xFFEEEEEE : k == '2' ? 0xFFB0302A : 0xFF101010;
                g.fill(x + c * 2, y + r * 2, x + c * 2 + 2, y + r * 2 + 2, col);
            }
        }
        g.drawString(mc.font, n, x + EYE[0].length() * 2 + 2, y + 1, 0xFFFFFF, true);
    }
}
