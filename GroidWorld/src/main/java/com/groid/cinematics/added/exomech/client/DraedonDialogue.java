/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.Gui
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.multiplayer.ClientLevel
 *  net.minecraft.client.resources.sounds.SimpleSoundInstance
 *  net.minecraft.client.resources.sounds.SoundInstance
 *  net.minecraft.network.chat.Component
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.util.Mth
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.event.RenderGuiEvent$Post
 *  net.minecraftforge.client.gui.overlay.ForgeGui
 *  net.minecraftforge.event.TickEvent$ClientTickEvent
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 */
package com.groid.cinematics.added.exomech.client;

import com.groid.cinematics.added.exomech.DialogueRules;
import com.groid.cinematics.added.exomech.GeneratedMod;
import com.groid.cinematics.added.exomech.SelectionNetwork;
import com.groid.cinematics.added.exomech.client.ArrivalTypography;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="groidcinematics", bus=Mod.EventBusSubscriber.Bus.FORGE, value={Dist.CLIENT})
public final class DraedonDialogue {
    private static final Deque<Page> queue = new ArrayDeque<Page>();
    private static final Set<Integer> received = new HashSet<Integer>();
    private static UUID encounter;
    private static ClientLevel level;
    private static Page current;
    private static String[] sentences;
    private static List<String[]> lines;
    private static int age;
    private static int total;
    private static int duration;
    private static int layoutWidth;
    private static float scale;
    private static SimpleSoundInstance sound;
    private static boolean victory;

    private DraedonDialogue() {
    }

    private static void stopSound(Minecraft mc) {
        if (sound != null) {
            mc.getSoundManager().stop((SoundInstance)sound);
            sound = null;
        }
    }

    private static void reset(Minecraft mc) {
        DraedonDialogue.stopSound(mc);
        queue.clear();
        received.clear();
        encounter = null;
        current = null;
        victory = false;
        lines = List.of();
        layoutWidth = -1;
    }

    public static void accept(SelectionNetwork.Dialogue message) {
      if (true) return;   // GROID: no text on screen
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || !DialogueRules.valid(message.event())) {
            return;
        }
        if (level != mc.level) {
            DraedonDialogue.reset(mc);
            level = mc.level;
        }
        if (message.event() == 0) {
            if (message.encounter().equals(encounter)) {
                DraedonDialogue.reset(mc);
            }
            return;
        }
        if (message.event() == 1) {
            DraedonDialogue.reset(mc);
            encounter = message.encounter();
            return;
        }
        if (!message.encounter().equals(encounter)) {
            DraedonDialogue.reset(mc);
            encounter = message.encounter();
        }
        if (victory) {
            return;
        }
        int event = message.event();
        if (event == 9) {
            if (current != null && current.event() == event || queue.stream().anyMatch(p -> p.event() == event)) {
                return;
            }
            if (current != null) {
                queue.addFirst(current);
                current = null;
                DraedonDialogue.stopSound(mc);
            }
            queue.addFirst(new Page(event, 0));
        } else {
            if (!received.add(event)) {
                return;
            }
            queue.clear();
            current = null;
            DraedonDialogue.stopSound(mc);
            if (event == 8) {
                victory = true;
            }
            for (int page = 0; page < DialogueRules.pages(event); ++page) {
                queue.addLast(new Page(event, page));
            }
        }
        if (current == null) {
            DraedonDialogue.next(mc);
        }
    }

    private static void next(Minecraft mc) {
        DraedonDialogue.stopSound(mc);
        current = queue.pollFirst();
        age = 0;
        layoutWidth = -1;
        if (current == null) {
            return;
        }
        sentences = (String[])Arrays.stream(DialogueRules.keys(current.event(), current.index())).map(k -> Component.translatable((String)k).getString()).toArray(String[]::new);
        total = Arrays.stream(sentences).mapToInt(s -> s.codePointCount(0, s.length())).sum();
        duration = DialogueRules.duration(total);
        if (!mc.options.hideGui) {
            sound = SimpleSoundInstance.forUI((SoundEvent)((SoundEvent)GeneratedMod.TEXT_REVEAL.get()), (float)1.0f, (float)0.7f);
            mc.getSoundManager().play((SoundInstance)sound);
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.level != level || !mc.player.isAlive() || mc.player.isSpectator()) {
            DraedonDialogue.reset(mc);
            level = mc.level;
            return;
        }
        if (mc.isPaused()) {
            return;
        }
        if (current != null && ++age >= duration) {
            DraedonDialogue.next(mc);
        }
    }

    private static void layout(Minecraft mc, GuiGraphics g) {
        if (layoutWidth == g.guiWidth()) {
            return;
        }
        layoutWidth = g.guiWidth();
        scale = Mth.clamp((float)((float)g.guiWidth() / 500.0f), (float)1.0f, (float)1.35f);
        float max = (float)(g.guiWidth() - 28) / scale;
        ArrayList<String[]> wrapped = new ArrayList<String[]>();
        for (String sentence : sentences) {
            ArrayList<String> row = new ArrayList<String>();
            float width = 0.0f;
            for (String glyph : ArrivalTypography.glyphs(sentence)) {
                float advance = (float)mc.font.width(glyph) + 0.5f;
                if (!row.isEmpty() && width + advance > max) {
                    wrapped.add((String[])row.toArray(String[]::new));
                    row.clear();
                    width = 0.0f;
                }
                row.add(glyph);
                width += advance;
            }
            if (row.isEmpty()) continue;
            wrapped.add((String[])row.toArray(String[]::new));
        }
        lines = wrapped;
    }

    @SubscribeEvent
    public static void render(RenderGuiEvent.Post event) {
      if (true) return;   // GROID: no text on screen
        int n;
        Minecraft mc = Minecraft.getInstance();
        if (current == null || mc.player == null || mc.options.hideGui) {
            return;
        }
        GuiGraphics g = event.getGuiGraphics();
        DraedonDialogue.layout(mc, g);
        float time = (float)age + event.getPartialTick();
        float alpha = Math.min(Mth.clamp((float)(time / 8.0f), (float)0.0f, (float)1.0f), Mth.clamp((float)(((float)duration - time) / 20.0f), (float)0.0f, (float)1.0f));
        float dissolve = Mth.clamp((float)((time - (float)duration + 20.0f) / 20.0f), (float)0.0f, (float)1.0f);
        float revealed = Math.max(0.0f, (time - 6.0f) / 1.15f);
        Gui gui = mc.gui;
        if (gui instanceof ForgeGui) {
            ForgeGui forge = (ForgeGui)gui;
            n = Math.max(forge.leftHeight, forge.rightHeight);
        } else {
            n = 49;
        }
        int hud = n;
        float bottom = g.guiHeight() - Math.max(68, hud + 16);
        float gap = 14.0f * scale;
        float top = bottom - (float)(lines.size() - 1) * gap - 9.0f * scale;
        for (String[] row : lines) {
            ArrivalTypography.line(g, mc.font, row, (float)g.guiWidth() / 2.0f, top, scale, alpha, dissolve, Mth.clamp((float)(revealed / (float)(row.length + 2)), (float)0.0f, (float)1.0f));
            revealed -= (float)row.length;
            top += gap;
        }
        g.flush();
    }

    static {
        sentences = new String[0];
        lines = List.of();
        layoutWidth = -1;
    }

    private record Page(int event, int index) {
    }
}

