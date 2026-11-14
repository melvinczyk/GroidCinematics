/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.multiplayer.ClientLevel
 *  net.minecraft.client.resources.sounds.SimpleSoundInstance
 *  net.minecraft.client.resources.sounds.SoundInstance
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.FormattedText
 *  net.minecraft.network.chat.MutableComponent
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.event.RenderGuiEvent$Post
 *  net.minecraftforge.event.TickEvent$ClientTickEvent
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 */
package com.groid.cinematics.added.exomech.client;

import com.groid.cinematics.added.exomech.GeneratedMod;
import com.groid.cinematics.added.exomech.SelectionNetwork;
import java.util.ArrayDeque;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="groidcinematics", bus=Mod.EventBusSubscriber.Bus.FORGE, value={Dist.CLIENT})
public final class HitFeedback {
    private static final ArrayDeque<Entry> entries = new ArrayDeque();
    private static ClientLevel level;
    private static int tick;
    private static int soundAt;
    private static int marker;

    public static void accept(SelectionNetwork.Hit hit) {
        Entry last;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || !Float.isFinite(hit.amount()) || hit.amount() <= 0.0f || hit.variant() < 0 || hit.variant() > 3) {
            return;
        }
        if (level != mc.level) {
            entries.clear();
            level = mc.level;
            tick = 0;
            soundAt = -100;
        }
        if ((last = entries.peekFirst()) != null && last.entity == hit.entity() && last.absorbed == hit.absorbed() && tick - last.born < 10) {
            last.amount = Math.min(Float.MAX_VALUE, last.amount + hit.amount());
            last.touched = tick;
        } else {
            entries.addFirst(new Entry(hit));
            while (entries.size() > 3) {
                entries.removeLast();
            }
        }
        marker = 7;
        if (tick - soundAt >= 4) {
            soundAt = tick;
            mc.getSoundManager().play((SoundInstance)SimpleSoundInstance.forUI((SoundEvent)((SoundEvent)GeneratedMod.HIT_CONFIRM.get()), (float)(hit.absorbed() ? 1.08f : 0.94f + mc.player.getRandom().nextFloat() * 0.1f), (float)0.78f));
        }
    }

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != level || mc.player == null) {
            entries.clear();
            level = mc.level;
            marker = 0;
            tick = 0;
            soundAt = -100;
            return;
        }
        if (mc.isPaused()) {
            return;
        }
        ++tick;
        if (marker > 0) {
            --marker;
        }
        entries.removeIf(e -> tick - e.touched > 30);
    }

    @SubscribeEvent
    public static void render(RenderGuiEvent.Post event) {
      if (true) return;   // GROID: no text on screen
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || entries.isEmpty()) {
            return;
        }
        GuiGraphics g = event.getGuiGraphics();
        int cx = g.guiWidth() / 2;
        int cy = g.guiHeight() / 2;
        if (marker > 0) {
            for (int x : new int[]{-1, 1}) {
                for (int y : new int[]{-1, 1}) {
                    for (int i = 5; i < 9; ++i) {
                        g.fill(cx + x * i, cy + y * i, cx + x * i + 1, cy + y * i + 1, -3540481);
                    }
                }
            }
        }
        int line = 0;
        for (Entry entry : entries) {
            int age = tick - entry.touched;
            int alpha = Math.min(255, Math.max(5, (30 - age) * 26));
            String amount = String.format(Locale.ROOT, entry.amount >= 100.0f ? "%.0f" : "%.1f", Float.valueOf(entry.amount));
            MutableComponent text = Component.translatable((String)(entry.absorbed ? "hud.starmech.hit_absorbed" : "hud.starmech.hit"), (Object[])new Object[]{Component.translatable((String)("hud.starmech.name" + entry.variant)), amount});
            float scale = Math.min(0.85f, ((float)g.guiWidth() - 24.0f) / (float)Math.max(1, mc.font.width((FormattedText)text)));
            g.pose().pushPose();
            g.pose().translate((float)cx - (float)mc.font.width((FormattedText)text) * scale / 2.0f, (float)(cy + 18 + line * 11), 0.0f);
            g.pose().scale(scale, scale, 1.0f);
            g.drawString(mc.font, (Component)text, 0, 0, alpha << 24 | 0xA8F4FF, false);
            g.pose().popPose();
            ++line;
        }
    }

    private HitFeedback() {
    }

    static {
        soundAt = -100;
    }

    private static final class Entry {
        final int entity;
        final int variant;
        final int born;
        final boolean absorbed;
        float amount;
        int touched;

        Entry(SelectionNetwork.Hit hit) {
            this.entity = hit.entity();
            this.variant = hit.variant();
            this.amount = hit.amount();
            this.absorbed = hit.absorbed();
            this.born = this.touched = tick;
        }
    }
}

