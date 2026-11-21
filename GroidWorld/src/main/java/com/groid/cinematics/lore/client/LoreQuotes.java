package com.groid.cinematics.lore.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import com.groid.cinematics.GroidCinematics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** A line from the world's documents on the death and loading screens. Picked once per screen. */
public final class LoreQuotes {
    private static final Random RNG = new Random();
    private static List<String[]> quotes, regardQuotes;
    /** Helvar's Regard is on (the Hadean Enforcer has fallen): the quotes are the post-Enforcer pool. */
    private static boolean regard;
    private static Screen last;
    private static String[] pick;

    private LoreQuotes() {}

    public static void setRegard(boolean on) {
        regard = on;
    }

    private static List<String[]> read(String path) {
        List<String[]> out = new ArrayList<>();
        try (var r = new InputStreamReader(Minecraft.getInstance().getResourceManager()
                .open(GroidCinematics.id(path)), StandardCharsets.UTF_8)) {
            JsonArray a = JsonParser.parseReader(r).getAsJsonArray();
            a.forEach(e -> out.add(new String[]{e.getAsJsonObject().get("t").getAsString(), e.getAsJsonObject().get("s").getAsString()}));
        } catch (Exception e) {
            GroidCinematics.LOG.warn("Could not load lore quotes " + path, e);
        }
        return out;
    }

    private static void load() {
        quotes = read("lore/quotes.json");
        regardQuotes = read("lore/quotes_regard.json");
    }

    @SubscribeEvent
    public static void render(ScreenEvent.Render.Post e) {
        Screen s = e.getScreen();
        if (!(s instanceof DeathScreen) && !(s instanceof ReceivingLevelScreen)) return;
        if (quotes == null) load();
        List<String[]> pool = regard && !regardQuotes.isEmpty() ? regardQuotes : quotes;
        if (pool.isEmpty()) return;
        if (s != last) { last = s; pick = pool.get(RNG.nextInt(pool.size())); }
        Font f = Minecraft.getInstance().font;
        int w = Math.min(s.width - 40, 260), y = s.height - 54;
        var lines = f.split(Component.literal("“" + pick[0] + "”"), w);
        int top = y - lines.size() * 10;
        for (int i = 0; i < lines.size(); i++) {
            e.getGuiGraphics().drawCenteredString(f, Component.empty().append(
                    Component.literal(lineText(lines.get(i))).withStyle(net.minecraft.ChatFormatting.ITALIC)), s.width / 2, top + i * 10, 0x9A97AB);
        }
        e.getGuiGraphics().drawCenteredString(f, "— " + pick[1], s.width / 2, y + 2, 0x6F6C80);
    }

    private static String lineText(net.minecraft.util.FormattedCharSequence seq) {
        StringBuilder sb = new StringBuilder();
        seq.accept((i, st, cp) -> { sb.appendCodePoint(cp); return true; });
        return sb.toString();
    }
}
