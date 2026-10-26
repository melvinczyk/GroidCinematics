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

/** "Soloed by" with each soloist's face and name, top left, while a boss someone has soloed is near. */
public final class SoloHud {
    private static List<String> names = List.of();
    private static List<UUID> ids = List.of();

    private SoloHud() {}

    public static void set(String boss, List<String> n, List<UUID> u) {
        names = n;
        ids = u;
    }

    public static void register(RegisterGuiOverlaysEvent e) {
        e.registerAbove(VanillaGuiOverlay.HOTBAR.id(), "solo_board", (gui, g, partial, w, h) -> draw(g));
    }

    private static void draw(GuiGraphics g) {
        Minecraft mc = Minecraft.getInstance();
        if (names.isEmpty() || mc.player == null || mc.options.hideGui || ClientScenes.running() || !CineConfig.SOLO_HUD.get()) return;
        int x = 6, y = 6;
        g.drawString(mc.font, "Soloed by", x, y, 0xFFD24A, true);
        y += 12;
        for (int i = 0; i < names.size() && i < 10; i++) {
            var skin = mc.getSkinManager().getInsecureSkinLocation(new GameProfile(ids.get(i), names.get(i)));
            net.minecraft.client.gui.components.PlayerFaceRenderer.draw(g, skin, x, y, 10);
            g.drawString(mc.font, names.get(i), x + 14, y + 1, 0xFFFFFF, true);
            y += 12;
        }
        if (names.size() > 10) g.drawString(mc.font, "+" + (names.size() - 10) + " more", x, y, 0xAAAAAA, true);
    }
}
