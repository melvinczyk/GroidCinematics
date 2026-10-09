package com.groid.cinematics.client;

import com.groid.cinematics.GroidCinematics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Helvar's ledger opens in the corner of the screen and one of his kept is written into it, in ink, a letter at a time. */
@Mod.EventBusSubscriber(modid = GroidCinematics.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class LedgerClient {
    private static final String[] PLACE = {"the upper fields", "the burning country", "the outer dark"};
    private static final String[] FORMS = {
            "Entered: %s, %s. Struck.", "%s, kept a long while. Released early.", "One %s. %s. Written off.",
            "Margin: %s fell, %s. Not by my hand.", "%s. %s. The page is filled.", "Entered: %s. A line short, now."};
    private static final String[] ROGUE = {"Entered: %s, risen for a bearer of my pages. Returned to me, then.", "Returned: %s. The pages are carried onward."};
    private static final int OPEN = 12, HOLD = 110, CLOSE = 14, TYPE_PER_TICK_X10 = 7;
    private static final Random RNG = new Random();
    private static final List<String> HISTORY = new ArrayList<>();
    private static String line = "";
    private static int age = -1, lastChars;

    private LedgerClient() {}

    public static void write(String mobKey, int place, boolean rogue) {
        if (ClientScenes.running()) return;
        String mob = Component.translatable(mobKey).getString();
        if (age >= 0 && age < OPEN + HOLD && !line.isEmpty()) HISTORY.add(line);
        while (HISTORY.size() > 3) HISTORY.remove(0);
        line = rogue ? String.format(ROGUE[RNG.nextInt(ROGUE.length)], mob)
                : String.format(FORMS[RNG.nextInt(FORMS.length)], mob, PLACE[Math.min(PLACE.length - 1, place)]);
        age = 0;
        lastChars = 0;
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOOK_PAGE_TURN, 0.8F, 0.8F));
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END || age < 0 || Minecraft.getInstance().isPaused()) return;
        age++;
        int shown = Math.min(line.length(), Math.max(0, (age - OPEN) * TYPE_PER_TICK_X10 / 10));
        if (shown > lastChars && shown % 3 == 0)
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BRUSH_GENERIC, 1.7F + RNG.nextFloat() * 0.3F, 0.25F));
        lastChars = shown;
        if (age > OPEN + HOLD + CLOSE) age = -1;
    }

    @SubscribeEvent
    public static void render(RenderGuiEvent.Post e) {
        if (age < 0 || ClientScenes.running()) return;
        float slide = age < OPEN ? (age + e.getPartialTick()) / OPEN : age > OPEN + HOLD ? Math.max(0, 1 - (age - OPEN - HOLD + e.getPartialTick()) / CLOSE) : 1F;
        slide = 1 - (1 - slide) * (1 - slide);
        GuiGraphics g = e.getGuiGraphics();
        Font f = Minecraft.getInstance().font;
        int bw = 176, bh = 96, x = g.guiWidth() - bw - 10, y = g.guiHeight() - 24 - (int) (bh * slide);
        g.fill(x - 3, y - 3, x + bw + 3, y + bh + 3, 0xFF2A1A12);           // cover
        g.fill(x, y, x + bw / 2 - 1, y + bh, 0xFFD8C7A0);                    // left page
        g.fill(x + bw / 2 + 1, y, x + bw, y + bh, 0xFFDCCCA6);               // right page
        g.fill(x + bw / 2 - 1, y, x + bw / 2 + 1, y + bh, 0xFF3B2A1C);       // spine
        for (int ly = y + 14; ly < y + bh - 4; ly += 11) {
            g.fill(x + 5, ly + 9, x + bw / 2 - 6, ly + 10, 0x33503C28);
            g.fill(x + bw / 2 + 6, ly + 9, x + bw - 5, ly + 10, 0x33503C28);
        }
        int shown = Math.min(line.length(), Math.max(0, (age - OPEN) * TYPE_PER_TICK_X10 / 10));
        int col = x + bw / 2 + 6, w = bw / 2 - 12, ty = y + 6;
        // earlier entries, faded, on the left page
        int hy = y + 6;
        for (String h : HISTORY) {
            var lines = f.split(Component.literal(h), bw / 2 - 12);
            for (var l : lines) {
                if (hy > y + bh - 12) break;
                g.drawString(f, l, x + 6, hy, 0x887A5A, false);
                hy += 11;
            }
        }
        var lines = f.split(Component.literal(line.substring(0, shown)).withStyle(net.minecraft.ChatFormatting.ITALIC), w);
        int last = ty;
        for (var l : lines) {
            g.drawString(f, l, col, ty, 0x2A2118, false);
            last = ty;
            ty += 11;
        }
        if (shown < line.length() && !lines.isEmpty()) {            // the quill
            int qx = col + f.width(lines.get(lines.size() - 1)) + 1;
            g.fill(qx, last - 2, qx + 1, last + 8, 0xFF1B1410);
            g.fill(qx + 1, last - 4, qx + 3, last - 2, 0xFFEFE6D0);
        }
    }
}
