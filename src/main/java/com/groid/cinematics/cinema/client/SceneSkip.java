package com.groid.cinematics.cinema.client;

import com.groid.cinematics.core.net.CineNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.util.Mth;

import java.util.List;
import java.util.UUID;

/**
 * Hold the drop key to skip a scene. While a scene runs the key does nothing else (its presses are eaten before the game sees them,
 * so nothing is dropped); a ring by the player's face fills while it is held, and a full ring is a vote the server counts: the scene
 * skips only when every viewer is holding.
 */
public final class SceneSkip {
    private static final int HOLD = 30;
    private static final int RING = 11;
    /** Ticks the prompt stays up after a button press. */
    private static final int SHOW = 80;

    private static int sceneId = -1, held, total, shown;
    private static List<UUID> voters = List.of();
    private static boolean voted, holding;

    private SceneSkip() {}

    /** Start of each client tick, before the game reads its keys. */
    static void tick() {
        Minecraft mc = Minecraft.getInstance();
        SceneCtx c = ClientScenes.ctx();
        if (c == null || mc.player == null) {
            sceneId = -1;
            held = 0;
            total = shown = 0;
            voters = List.of();
            voted = holding = false;
            return;
        }
        if (c.id != sceneId) {
            sceneId = c.id;
            held = 0;
            total = shown = 0;
            voters = List.of();
            voted = false;
        }
        if (shown > 0) shown--;
        var key = mc.options.keyDrop;
        while (key.consumeClick()) { /* eaten: the key skips here, it never drops */ }
        holding = mc.screen == null && key.isDown();
        held = holding ? Math.min(HOLD, held + 1) : Math.max(0, held - 2);
        boolean vote = holding && held >= HOLD;
        if (vote != voted) {
            voted = vote;
            CineNetwork.CHANNEL.sendToServer(new CineNetwork.SkipHold(c.id, vote));
        }
    }

    /** A button was pressed: the prompt shows for a while. */
    static void poke() {
        if (ClientScenes.running()) shown = SHOW;
    }

    public static void votes(int id, List<UUID> v, int t) {
        if (id == sceneId) {
            voters = v;
            total = t;
        }
    }

    static void render(GuiGraphics g, int w, int h, int bar) {
        Minecraft mc = Minecraft.getInstance();
        if (!ClientScenes.running() || mc.player == null) return;
        UUID me = mc.player.getUUID();
        boolean others = voters.stream().anyMatch(u -> !u.equals(me));
        if (shown <= 0 && held <= 0 && voters.isEmpty()) return;
        float fill = held / (float) HOLD;
        int cx = 16 + RING + 2, cy = h - Math.max(bar, 0) - 16 - RING - 2;
        float a = holding || held > 0 || others ? 1F : Math.min(1F, shown / 20F) * 0.55F;
        int face = RING * 2 - 6;
        g.fill(cx - RING, cy - RING, cx + RING, cy + RING, 0);
        PlayerFaceRenderer.draw(g, mc.player.getSkinTextureLocation(), cx - face / 2, cy - face / 2, face);
        int steps = 96;
        for (int i = 0; i < steps; i++) {
            double ang = -Math.PI / 2 + i * 2 * Math.PI / steps;
            int x = cx + (int) Math.round(Math.cos(ang) * (RING - 1)), y = cy + (int) Math.round(Math.sin(ang) * (RING - 1));
            boolean on = i < fill * steps;
            int col = on ? 0xFFFFFFFF : ((int) (a * 90) << 24) | 0xFFFFFF;
            g.fill(x - 1, y - 1, x + 1, y + 1, col);
        }
        String key = mc.options.keyDrop.getTranslatedKeyMessage().getString();
        String label = total > 1 ? "Hold " + key + " to skip  " + voters.size() + "/" + total : "Hold " + key + " to skip";
        int tx = cx + RING + 6;
        g.drawString(mc.font, label, tx, cy - 4, ((int) (Mth.clamp(a, 0, 1) * 255) << 24) | 0xE8E4DC, true);
        int fx = tx + mc.font.width(label) + 6, small = 12;
        var conn = mc.getConnection();
        for (UUID u : voters) {
            if (u.equals(me) || conn == null) continue;
            PlayerInfo info = conn.getPlayerInfo(u);
            if (info == null) continue;
            PlayerFaceRenderer.draw(g, info.getSkinLocation(), fx, cy - small / 2, small);
            fx += small + 3;
        }
    }
}
