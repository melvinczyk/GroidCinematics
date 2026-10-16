package com.groid.cinematics.helvar.client;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * The dream of the ledger (bible III.7.7, see {@code helvar.eye.Dawn}): on waking after the Eye's night, before the morning comes back, nine wordless seconds. The
 * screen goes dark; a page of the ledger, rows of marks that are not names; and at the bottom the player's own name, written by a hand you cannot see, half done, still wet,
 * the stroke trailing off. Then it is morning.
 */
@Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class DreamFx {
    private static final int LIFE = 20 * 11, IN = 28, OUT = 40, WRITE_FROM = 70, WRITE_TO = 150;
    private static int age = -1;
    private static String name = "";

    private DreamFx() {}

    public static void start(String who) {
        age = 0;
        name = who == null ? "" : who;
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END || age < 0) return;
        var mc = Minecraft.getInstance();
        if (mc.level == null) {
            age = -1;
            return;
        }
        if (mc.isPaused()) return;
        if (age == 36) mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 0.55F, 0.7F));
        if (age >= WRITE_FROM && age < WRITE_TO && age % 5 == 0) mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BRUSH_GENERIC, 1.7F + (age % 3) * 0.1F, 0.18F));
        if (age == WRITE_TO + 6) mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.SOUL_ESCAPE, 0.5F, 0.7F));
        if (++age >= LIFE) age = -1;
    }

    private static int hash(int a, int b) {
        int h = a * 0x45D9F3B + b * 0x27D4EB2F + 0x165667B1;
        h ^= h >>> 15;
        h *= 0x2C1B3C6D;
        h ^= h >>> 12;
        return h & 0x7FFFFFFF;
    }

    @SubscribeEvent
    public static void draw(RenderGuiEvent.Post e) {
        if (age < 0) return;
        float t = age + e.getPartialTick();
        float dark = Mth.clamp(Math.min(t / IN, (LIFE - t) / OUT), 0F, 1F);
        var g = e.getGuiGraphics();
        var font = Minecraft.getInstance().font;
        int w = e.getWindow().getGuiScaledWidth(), h = e.getWindow().getGuiScaledHeight();
        g.fill(0, 0, w, h, ((int) (dark * 245) << 24) | 0x010208);
        float page = Mth.clamp((t - 24F) / 30F, 0F, 1F) * Mth.clamp((LIFE - 18F - t) / 24F, 0F, 1F);
        if (page <= 0.01F) return;
        int pw = Math.min(150, w - 40), ph = Math.min(200, h - 30), x0 = (w - pw) / 2, y0 = (h - ph) / 2;
        int pa = (int) (page * 235);
        g.fill(x0 - 2, y0 - 2, x0 + pw + 2, y0 + ph + 2, ((int) (page * 150) << 24) | 0x3A6A9A);              // a cold edge
        g.fill(x0, y0, x0 + pw, y0 + ph, (pa << 24) | 0x0D1119);
        int rows = Math.max(4, (ph - 40) / 15);
        for (int r = 0; r < rows; r++) {                                                                           // rows of other marks: not names
            int y = y0 + 16 + r * 15, x = x0 + 12, end = x0 + pw - 12 - hash(r, 3) % 30;
            while (x < end) {
                int len = 6 + hash(x, r) % 22;
                if (hash(x, r + 9) % 5 != 0) g.fill(x, y, Math.min(end, x + len), y + 2, ((int) (page * 120) << 24) | 0x5E86AE);
                x += len + 5;
            }
        }
        int y = y0 + ph - 26, x = x0 + 12;
        g.fill(x - 2, y + 11, x0 + pw - 12, y + 12, ((int) (page * 70) << 24) | 0x5E86AE);                            // the ruled line
        float write = Mth.clamp((t - WRITE_FROM) / (WRITE_TO - WRITE_FROM), 0F, 1F);
        int total = Math.max(1, name.length()), shown = (int) Math.floor(write * Math.ceil(total * 0.55F));           // only half of it is ever written
        String done = name.substring(0, Math.min(total, shown));
        int tw = font.width(done);
        float wet = 0.75F + 0.25F * Mth.sin(t * 0.25F);
        int col = ((int) (page * 255 * wet) << 24) | 0x86D8FF;
        g.drawString(font, Component.literal(done).withStyle(net.minecraft.ChatFormatting.ITALIC), x, y, col, false);
        if (write > 0.02F) {
            int tail = (int) (write * 14);                                                                         // the stroke runs on past the last letter and stops
            g.fill(x + tw + 1, y + 8, x + tw + 1 + tail, y + 9, ((int) (page * 200 * wet) << 24) | 0x86D8FF);
            int drip = (int) (Mth.clamp((t - WRITE_TO) / 28F, 0F, 1F) * 9);                                         // and a drop of it runs down: still wet
            g.fill(x + tw + 1 + tail, y + 9, x + tw + 3 + tail, y + 10 + drip, ((int) (page * 190) << 24) | 0x86D8FF);
        }
    }
}
