package com.groid.cinematics.solo.client;

import com.groid.cine.client.ClientScenes;
import com.groid.cinematics.CineConfig;
import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;

import java.util.List;
import java.util.UUID;

/** "Soloed by" with each soloist's face, name and best solo time (mm:ss:ms), top left, while a boss someone has soloed is near. */
public final class SoloHud {
    private static List<String> names = List.of();
    private static List<UUID> ids = List.of();
    private static List<Long> times = List.of();

    private SoloHud() {}

    public static void set(String boss, List<String> n, List<UUID> u, List<Long> t) {
        names = n;
        ids = u;
        times = t;
    }

    public static void register(RegisterGuiOverlaysEvent e) {
        e.registerAbove(VanillaGuiOverlay.HOTBAR.id(), "solo_board", (gui, g, partial, w, h) -> draw(g));
    }

    private static void draw(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (names.isEmpty() || mc.player == null || mc.options.hideGui || ClientScenes.running() || !CineConfig.SOLO_HUD.get()) return;
        int x = 6, y = 6;
        int shown = Math.min(names.size(), 10);
        int col = x + 14 + mc.font.width("Soloed by");
        for (int i = 0; i < shown; i++) col = Math.max(col, x + 14 + mc.font.width(names.get(i)));
        col += 10;
        g.drawString(mc.font, "Soloed by", x, y, 0xFFD24A, true);
        g.drawString(mc.font, "Best time", col, y, 0xFFD24A, true);
        y += 12;
        for (int i = 0; i < shown; i++) {
            var skin = mc.getSkinManager().getInsecureSkinLocation(new GameProfile(ids.get(i), names.get(i)));
            net.minecraft.client.gui.components.PlayerFaceRenderer.draw(g, skin, x, y, 10);
            g.drawString(mc.font, names.get(i), x + 14, y + 1, 0xFFFFFF, true);
            g.drawString(mc.font, time(times.get(i)), col, y + 1, 0xCCCCCC, true);
            y += 12;
        }
        if (names.size() > 10) g.drawString(mc.font, "+" + (names.size() - 10) + " more", x, y, 0xAAAAAA, true);
    }

    /** mm:ss:ms (ms as three digits), or "--:--:---" for a fight logged without a clock. */
    static String time(long ms) {
        if (ms < 0) return "--:--:---";
        return String.format("%02d:%02d:%03d", ms / 60000, ms / 1000 % 60, ms % 1000);
    }
}
