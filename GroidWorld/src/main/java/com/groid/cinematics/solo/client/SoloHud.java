package com.groid.cinematics.solo.client;

import com.groid.cine.client.ClientScenes;
import com.groid.cinematics.CineConfig;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.minecraft.MinecraftProfileTexture;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * "Soloed by" with each soloist's face (their real skin), name and best solo time (mm:ss:ms), fastest first, top left. Slides in when a
 * fight with a soloed boss starts and again when it ends or the player leaves, holds a few seconds, slides out; the clock stops during
 * cutscenes. The higher the rank the grander the row: gold, silver and bronze get a glowing backdrop, a framed face and a rippling bold
 * name; gold also glints with sparkles; the rest are plain white.
 */
public final class SoloHud {
    private static final int IN = 10, OUT = 10, STAGGER = 0, ROWS = 10, ROW_H = 14;
    /** Per rank: dark, mid, light, glint, and sparkles; gold, silver, bronze, the rest. */
    private static final int[][] RANK = {
            {0xC27C00, 0xFFC93A, 0xFFF0A0, 0xFFFFFF, 5},
            {0x7D8A9C, 0xC7D1DD, 0xF3F7FB, 0xFFFFFF, 2},
            {0x7E3F14, 0xC4702F, 0xF0AE76, 0xFFE3C8, 0},
            {0xBBBBBB, 0xDDDDDD, 0xEEEEEE, 0xFFFFFF, 0}};
    private static final Map<UUID, ResourceLocation> SKINS = new ConcurrentHashMap<>();
    private static final Map<UUID, String> MODELS = new ConcurrentHashMap<>();
    /** When each skin was last asked for: a fetch that fails (offline, rate limited) is tried again a minute later. */
    private static final Map<UUID, Long> ASKED = new ConcurrentHashMap<>();
    private static List<String> names = List.of();
    private static List<UUID> ids = List.of();
    private static List<Long> times = List.of();
    private static boolean soloed = true;
    private static int hold, age = -1;

    private SoloHud() {}

    public static void set(String boss, List<String> n, List<UUID> u, List<Long> t, int seconds, boolean solo) {
        soloed = solo;
        names = n;
        ids = u;
        times = t;
        hold = seconds * 20;
        age = 0;
        for (int i = 0; i < n.size(); i++) skin(u.get(i), n.get(i));                                   // start the fetches while it slides in
    }

    public static void register(RegisterGuiOverlaysEvent e) {
        e.registerAbove(VanillaGuiOverlay.HOTBAR.id(), "solo_board", (gui, g, partial, w, h) -> draw(g, partial));
        e.registerAbove(VanillaGuiOverlay.HOTBAR.id(), "fight_result", (gui, g, partial, w, h) -> FightResultHud.draw(g, partial, w, h));
        e.registerAbove(VanillaGuiOverlay.HOTBAR.id(), "trophy_stats", (gui, g, partial, w, h) -> com.groid.cinematics.trophy.client.TrophyStatsHud.draw(g, partial, w, h));
        MinecraftForge.EVENT_BUS.addListener(SoloHud::tick);
    }

    private static void tick(TickEvent.ClientTickEvent e) {
        Minecraft mc = Minecraft.getInstance();
        if (e.phase != TickEvent.Phase.END || mc.isPaused()) return;
        com.groid.cinematics.trophy.client.TrophyStatsHud.tick();
        if (ClientScenes.running()) return;
        if (age >= 0 && ++age > IN + hold + OUT + STAGGER * ROWS) age = -1;
        FightResultHud.tick();
    }

    /** The player's own skin: from the tab list when online, else fetched once by uuid (Mojang's session server); the default until then. */
    public static ResourceLocation skin(UUID id, String name) {
        Minecraft mc = Minecraft.getInstance();
        PlayerInfo info = mc.getConnection() == null ? null : mc.getConnection().getPlayerInfo(id);
        if (info != null) return info.getSkinLocation();
        ResourceLocation got = SKINS.get(id);
        if (got != null) return got;
        long now = System.currentTimeMillis();
        if (now - ASKED.getOrDefault(id, 0L) > 60_000) {
            ASKED.put(id, now);
            mc.getSkinManager().registerSkins(new GameProfile(id, name), (type, loc, tex) -> {
                if (type != MinecraftProfileTexture.Type.SKIN) return;
                SKINS.put(id, loc);
                MODELS.put(id, "slim".equals(tex.getMetadata("model")) ? "slim" : "default");
            }, false);
        }
        return DefaultPlayerSkin.getDefaultSkin(id);
    }

    /** "slim" or "default", the arms {@link #skin}'s skin is drawn for. */
    public static String model(UUID id) {
        Minecraft mc = Minecraft.getInstance();
        PlayerInfo info = mc.getConnection() == null ? null : mc.getConnection().getPlayerInfo(id);
        if (info != null) return info.getModelName();
        return SKINS.containsKey(id) ? MODELS.getOrDefault(id, "default") : DefaultPlayerSkin.getSkinModelName(id);
    }

    /** 0 hidden, 1 fully in, for a row that starts {@code delay} ticks late. */
    private static float slide(float t, int delay) {
        float in = Mth.clamp((t - delay) / IN, 0, 1);
        float out = Mth.clamp((t - delay - IN - hold) / OUT, 0, 1);
        float e = in * in * (3 - 2 * in);                                                                  // smooth, no overshoot
        return e * (1 - out * out);
    }

    public static float backOut(float x) {
        float c = 1.70158f;
        return 1 + (c + 1) * (float) Math.pow(x - 1, 3) + c * (float) Math.pow(x - 1, 2);
    }

    private static void draw(GuiGraphics g, float partial) {
        Minecraft mc = Minecraft.getInstance();
        if (age < 0 || mc.player == null || mc.options.hideGui || ClientScenes.running() || !CineConfig.SOLO_HUD.get()) return;
        float t = age + partial;
        float clock = mc.player.tickCount + partial;
        Font font = mc.font;
        String title = names.isEmpty() ? "No clears yet" : soloed ? "Soloed by" : "Fastest fights";
        int shown = Math.min(names.size(), ROWS);
        int nameX = 6 + 8 + 14;
        int col = nameX + font.width(title);
        for (int i = 0; i < shown; i++) col = Math.max(col, nameX + font.width(Component.literal(names.get(i)).withStyle(ChatFormatting.BOLD)));
        col += 12;
        int width = col + font.width(Component.literal("00:00:000").withStyle(ChatFormatting.BOLD)) + 8;
        int c = col;
        int bottom = 18 + shown * ROW_H + (names.size() > ROWS ? 12 : 0) + 2;
        row(g, t, 0, width, () -> {
            fade(g, 2, 2, width + 20, bottom, 0x000000, 150);                                         // dark underlay: the colors hold on any sky
            g.drawString(font, title, nameX, 6, 0xFFD24A, true);
            if (!names.isEmpty()) g.drawString(font, "Best time", c, 6, 0xFFD24A, true);
        });
        int y = 18;
        for (int i = 0; i < shown; i++) {
            int yy = y, k = i;
            row(g, t, (i + 1) * STAGGER, width, () -> entry(g, font, k, yy, nameX, c, width, clock));
            y += ROW_H;
        }
        if (names.size() > ROWS) {
            int yy = y + 2;
            row(g, t, (ROWS + 1) * STAGGER, width, () -> g.drawString(font, "+" + (names.size() - ROWS) + " more", nameX, yy, 0xAAAAAA, true));
        }
    }

    /** One soloist's row; {@code y} is its top. */
    private static void entry(GuiGraphics g, Font font, int i, int y, int nameX, int col, int width, float clock) {
        rankRow(g, font, i, y, width, ROW_H, clock, skin(ids.get(i), names.get(i)));
        rankText(g, font, names.get(i), nameX, y + 3, i, clock + i * 9, true, 0xDDDDDD);
        rankText(g, font, time(times.get(i)), col, y + 3, i, clock, i == 0, 0xBBBBBB);
        rankSparkles(g, i, y, width, ROW_H, clock);
    }

    /**
     * A ranked row's backdrop, number and framed face, {@code y} its top and {@code h} its height: gold, silver and bronze (ranks 0 to 2) get a
     * glowing backdrop, an accent bar and a glint running round the face's frame; the rest are plain.
     */
    public static void rankRow(GuiGraphics g, Font font, int i, int y, int width, int h, float clock, ResourceLocation face) {
        int r = Math.min(i, 3);
        int[] p = RANK[r];
        boolean medal = r < 3;
        float pulse = 0.5f + 0.5f * Mth.sin(clock * 0.12f + i);
        if (medal) {                                                                                   // backdrop: rank color fading out to the right
            fade(g, 2, y, width, y + h - 1, p[r == 0 ? 1 : 0], (int) ((r == 0 ? 150 : 85) + pulse * (r == 0 ? 60 : 25)));
            g.fill(2, y, 4, y + h - 1, 0xFF000000 | wave(p, clock, i * 3));                             // accent bar
            fade(g, 4, y, width, y + 1, p[2], (int) (120 + pulse * 100));                              // sheen top and bottom
            if (r == 0) fade(g, 4, y + h - 2, width, y + h - 1, p[1], (int) (120 + pulse * 100));
        }
        String num = String.valueOf(i + 1);
        g.drawString(font, Component.literal(num).withStyle(medal ? ChatFormatting.BOLD : ChatFormatting.RESET), 6 + (8 - font.width(num)) / 2, y + 3,
                medal ? p[1] : 0x999999, true);
        int fx = 6 + 8 + 1, fy = y + 2;
        if (medal) {                                                                                   // framed face, a glint running round the frame
            g.fill(fx - 1, fy - 1, fx + 11, fy + 11, 0xFF000000 | p[0]);
            float run = (clock * 0.8f) % 44;
            for (int s = 0; s < 44; s++) {
                float d = Math.abs(s - run);
                if (d > 3) continue;
                int[] xy = perimeter(s, fx - 1, fy - 1, 12);
                g.fill(xy[0], xy[1], xy[0] + 1, xy[1] + 1, (int) (255 * (1 - d / 3)) << 24 | p[3]);
            }
        }
        net.minecraft.client.gui.components.PlayerFaceRenderer.draw(g, face, fx, fy, 10);
    }

    /** Text in rank {@code i}'s colors: a medal's bold, rippling when {@code rippling}; the rest plain in {@code plain}. */
    public static void rankText(GuiGraphics g, Font font, String text, int x, int y, int i, float clock, boolean rippling, int plain) {
        int r = Math.min(i, 3);
        int[] p = RANK[r];
        boolean medal = r < 3;
        if (medal && rippling) ripple(g, font, text, x, y, p, clock, true);
        else g.drawString(font, Component.literal(text).withStyle(medal ? ChatFormatting.BOLD : ChatFormatting.RESET), x, y, medal ? p[1] : plain, true);
    }

    /** Rank {@code i}'s sparkles over its row (gold most, silver a few, none below). */
    public static void rankSparkles(GuiGraphics g, int i, int y, int width, int h, float clock) {
        int[] p = RANK[Math.min(i, 3)];
        for (int s = 0; s < p[4]; s++) sparkle(g, s, 2, y - 2, width - 2, h + 3, clock, p);
    }

    /** A box of {@code rgb} at {@code alpha} on the left, fading out to the right. */
    public static void fade(GuiGraphics g, int x0, int y0, int x1, int y1, int rgb, int alpha) {
        for (int x = x0; x < x1; x += 2) {
            int a = (int) (alpha * Math.pow(1 - (x - x0) / (float) (x1 - x0), 1.4));
            if (a > 2) g.fill(x, y0, Math.min(x + 2, x1), y1, Math.min(a, 255) << 24 | rgb & 0xFFFFFF);
        }
    }

    /** The {@code s}th pixel walking clockwise round a square of side {@code n} at (x, y). */
    private static int[] perimeter(int s, int x, int y, int n) {
        int e = n - 1;
        if (s < e) return new int[]{x + s, y};
        if (s < 2 * e) return new int[]{x + e, y + s - e};
        if (s < 3 * e) return new int[]{x + e - (s - 2 * e), y + e};
        return new int[]{x, y + e - (s - 3 * e)};
    }

    /** A four-point twinkle that fades in and out somewhere in the box, moving each cycle. */
    private static void sparkle(GuiGraphics g, int s, int x, int y, int w, int h, float clock, int[] p) {
        float period = 34 + s * 7, ph = clock + s * 13;
        int cycle = (int) (ph / period);
        float f = (ph % period) / period;
        float b = Mth.sin(f * Mth.PI);
        if (b < 0.05f) return;
        int hash = (cycle * 73856093) ^ (s * 19349663);
        int sx = x + Math.floorMod(hash, Math.max(1, w)), sy = y + Math.floorMod(hash >> 8, Math.max(1, h));
        int a = (int) (255 * b);
        g.fill(sx, sy, sx + 1, sy + 1, a << 24 | 0xFFFFFF);
        if (b > 0.5f) {
            int arm = (int) ((b - 0.5f) * 2 * 160) << 24 | p[2];
            g.fill(sx - 1, sy, sx, sy + 1, arm);
            g.fill(sx + 1, sy, sx + 2, sy + 1, arm);
            g.fill(sx, sy - 1, sx + 1, sy, arm);
            g.fill(sx, sy + 1, sx + 1, sy + 2, arm);
        }
    }

    /** The rank's dark-mid-light gradient, rippling along with a bright glint sweeping through. */
    private static int wave(int[] p, float clock, float i) {
        float v = 0.5f + 0.5f * Mth.sin(clock * 0.13f - i * 0.5f);
        return v < 0.5f ? lerp(p[0], p[1], v * 2) : lerp(p[1], p[2], (v - 0.5f) * 2);
    }

    private static void ripple(GuiGraphics g, Font font, String text, int x, int y, int[] p, float clock, boolean bold) {
        float sweep = (clock * 0.45f) % (text.length() + 16) - 5;
        for (int i = 0; i < text.length(); i++) {
            float k = Mth.clamp(1 - Math.abs(i - sweep) / 2.5f, 0, 1);
            Component ch = Component.literal(String.valueOf(text.charAt(i))).withStyle(bold ? ChatFormatting.BOLD : ChatFormatting.RESET);
            g.drawString(font, ch, x, y, lerp(wave(p, clock, i), p[3], k), true);
            x += font.width(ch);
        }
    }

    /** Draws one row slid in from the left edge by its progress. */
    private static void row(GuiGraphics g, float t, int delay, int width, Runnable body) {
        float s = slide(t, delay);
        if (s <= 0.001f) return;
        g.pose().pushPose();
        g.pose().translate((s - 1) * (width + 4), 0, 0);
        body.run();
        g.pose().popPose();
    }

    /** Text with a highlight sweeping across it, letter by letter ({@code alpha} 6..255). */
    static void shimmer(GuiGraphics g, Font font, String text, int x, int y, int base, int hi, float t, int alpha) {
        float sweep = (t * 0.5f) % (text.length() + 14) - 5;
        for (int i = 0; i < text.length(); i++) {
            float k = Mth.clamp(1 - Math.abs(i - sweep) / 3f, 0, 1);
            String ch = String.valueOf(text.charAt(i));
            g.drawString(font, ch, x, y, alpha << 24 | lerp(base, hi, k), true);
            x += font.width(ch);
        }
    }

    static int lerp(int a, int b, float k) {
        int r = (int) Mth.lerp(k, a >> 16 & 255, b >> 16 & 255), gr = (int) Mth.lerp(k, a >> 8 & 255, b >> 8 & 255), bl = (int) Mth.lerp(k, a & 255, b & 255);
        return r << 16 | gr << 8 | bl;
    }

    static String time(long ms) {
        return com.groid.cinematics.solo.SoloBoard.time(ms);
    }
}
