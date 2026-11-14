/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  net.minecraft.client.Minecraft
 *  net.minecraft.client.gui.GuiGraphics
 *  net.minecraft.client.multiplayer.ClientLevel
 *  net.minecraft.network.chat.Component
 *  net.minecraft.network.chat.FormattedText
 *  net.minecraft.network.chat.MutableComponent
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraftforge.api.distmarker.Dist
 *  net.minecraftforge.client.event.RenderGuiEvent$Post
 *  net.minecraftforge.event.TickEvent$ClientTickEvent
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber
 *  net.minecraftforge.fml.common.Mod$EventBusSubscriber$Bus
 */
package com.groid.cinematics.added.exomech.client;

import com.groid.cinematics.added.exomech.MechClientConfig;
import com.groid.cinematics.added.exomech.MechEntity;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid="groidcinematics", bus=Mod.EventBusSubscriber.Bus.FORGE, value={Dist.CLIENT})
public final class MechBossHud {
    private static final Map<UUID, Entry> entries = new LinkedHashMap<UUID, Entry>();
    private static ClientLevel level;
    private static int scan;
    private static final int WIDTH = 252;
    private static final int HEIGHT = 42;
    private static final String[] DIGITS;

    @SubscribeEvent
    public static void tick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != level) {
            entries.clear();
            level = mc.level;
            scan = 0;
        }
        if (mc.level == null || mc.player == null) {
            entries.clear();
            return;
        }
        if (mc.isPaused()) {
            return;
        }
        if (--scan <= 0) {
            scan = 4;
            List<MechEntity> group = mc.level.getEntitiesOfClass(MechEntity.class, mc.player.getBoundingBox().inflate(240.0), m -> !m.isRemoved() && m.preludeTicks() == 0 && m.phase() < 8);
            MechEntity nearest = group.stream().filter(MechEntity::isLeader).min(Comparator.comparingDouble(m -> mc.player.distanceToSqr((Entity)m))).orElse(null);
            if (nearest != null && mc.player.distanceToSqr((Entity)nearest) < 36864.0) {
                group.stream().filter(m -> m.active() && m.arena().equals(nearest.arena())).sorted(Comparator.comparingInt(m -> m.variant() == 3 ? 2 : (m.variant() == 2 ? 3 : m.variant()))).forEach(m -> entries.computeIfAbsent(m.getUUID(), k -> new Entry((MechEntity)(m))));
            }
        }
        entries.values().removeIf(e -> e.mech.isRemoved() || e.mech.level() != mc.level || e.deadTicks >= 24 || e.mech.health() > 0.0f && !e.mech.active() || mc.player.distanceToSqr((Entity)e.mech) >= 36864.0);
        entries.values().forEach(Entry::tick);
    }

    @SubscribeEvent
    public static void render(RenderGuiEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.options.hideGui || entries.isEmpty()) {
            return;
        }
        if (!((Boolean)MechClientConfig.HUD_ENABLED.get()).booleanValue()) {
            return;
        }
        GuiGraphics g = event.getGuiGraphics();
        int gap = (Integer)MechClientConfig.HUD_GAP.get();
        float height = entries.size() * 42 + (entries.size() - 1) * gap;
        float scale = Math.min(((Double)MechClientConfig.HUD_SCALE.get()).floatValue(), Math.min(((float)g.guiWidth() - 8.0f) / 252.0f, ((float)g.guiHeight() - 8.0f) / height));
        if (scale <= 0.0f) {
            return;
        }
        float x = ((float)g.guiWidth() - 252.0f * scale) * ((Double)MechClientConfig.HUD_X.get()).floatValue() + (float)((Integer)MechClientConfig.HUD_OFFSET_X.get()).intValue();
        float y = ((float)g.guiHeight() - height * scale) * ((Double)MechClientConfig.HUD_Y.get()).floatValue() + (float)((Integer)MechClientConfig.HUD_OFFSET_Y.get()).intValue();
        if (((Boolean)MechClientConfig.AVOID_EFFECTS.get()).booleanValue() && !mc.player.getActiveEffects().isEmpty() && (Double)MechClientConfig.HUD_X.get() > 0.65 && (Double)MechClientConfig.HUD_Y.get() < 0.15) {
            y = Math.max(54.0f, y);
        }
        x = Mth.clamp((float)x, (float)0.0f, (float)Math.max(0.0f, (float)g.guiWidth() - 252.0f * scale));
        y = Mth.clamp((float)y, (float)0.0f, (float)Math.max(0.0f, (float)g.guiHeight() - height * scale));
        g.pose().pushPose();
        g.pose().translate(x, y, 0.0f);
        g.pose().scale(scale, scale, 1.0f);
        ArrayList<Entry> sorted = new ArrayList<Entry>(entries.values());
        sorted.sort(Comparator.comparingInt(e -> e.mech.variant() == 3 ? 2 : (e.mech.variant() == 2 ? 3 : e.mech.variant())));
        int rowY = 0;
        for (Entry e2 : sorted) {
            MechBossHud.draw(g, mc, e2, rowY, event.getPartialTick());
            rowY += 42 + gap;
        }
        g.pose().popPose();
    }

    private static void draw(GuiGraphics g, Minecraft mc, Entry entry, int y, float partial) {
        MechEntity m = entry.mech;
        float ratio = m.ratio();
        String percent = String.format(Locale.ROOT, "%.1f%%", Float.valueOf(ratio * 100.0f));
        MechBossHud.digits(g, percent, 5, y + 3);
        MutableComponent title = Component.translatable((String)("hud.starmech.name" + m.variant()));
        float nameScale = 0.8f;
        int nameWidth = mc.font.width((FormattedText)title);
        g.pose().pushPose();
        g.pose().translate(247.0f - (float)nameWidth * nameScale, (float)(y + 7), 0.0f);
        g.pose().scale(nameScale, nameScale, 1.0f);   // GROID: no name
        g.pose().popPose();
        g.fill(4, y + 20, 249, y + 23, -14337738);
        g.fill(5, y + 20, 248, y + 21, -4659992);
        g.fill(5, y + 21, 248, y + 22, -10978176);
        int left = 5;
        int right = 248;
        int end = left + Math.round((float)(right - left) * ratio);
        int trail = left + Math.round((float)(right - left) * Mth.lerp((float)partial, (float)entry.previousTrail, (float)entry.trail));
        g.fill(3, y + 25, 250, y + 33, -6378851);
        g.fill(4, y + 26, 249, y + 32, -13227245);
        if (trail > end) {
            g.fillGradient(end, y + 26, trail, y + 32, -28320, -5952487);
        }
        if (end > left) {
            g.fillGradient(left, y + 26, end, y + 29, -4432, -1065408);
            g.fillGradient(left, y + 29, end, y + 32, -1728229, -6531308);
            g.fill(left, y + 27, end, y + 28, -9369);
        }
        if (m.hitFlash() > 0) {
            g.fill(Math.max(left, end - 2), y + 25, Math.max(left, end), y + 33, -2864);
        }
        String hp = "(" + (int)Math.ceil(m.health()) + " / " + (int)m.maxHealth() + ")";
        g.pose().pushPose();
        g.pose().translate(247.0f - (float)mc.font.width(hp) * 0.7f, (float)(y + 35), 0.0f);
        g.pose().scale(0.7f, 0.7f, 1.0f);   // GROID: no figures
        g.pose().popPose();
    }

    private static void digits(GuiGraphics g, String text, int x, int y) {
        for (char c : text.toCharArray()) {
            int index;
            index = c == '.' ? 10 : c == '%' ? 11 : c - 48;
            if (index < 0 || index >= DIGITS.length) continue;
            String bits = DIGITS[index];
            int cell = 0;
            for (int i = 0; i < bits.length(); ++i) {
                if (bits.charAt(i) == '/') continue;
                int row = cell / 5;
                int col = cell % 5;
                ++cell;
                if (bits.charAt(i) != '1') continue;
                int px = x + col * 2 + (6 - row) / 3;
                int py = y + row * 2;
                g.fill(px, py, px + 2, py + 2, row < 3 ? -9876 : -2314690);
            }
            x += c == '.' ? 7 : 12;
        }
    }

    static {
        DIGITS = new String[]{"11111/10001/10001/10001/10001/10001/11111", "00110/01110/00110/00110/00110/00110/11111", "11111/00001/00001/11111/10000/10000/11111", "11111/00001/00001/01111/00001/00001/11111", "10001/10001/10001/11111/00001/00001/00001", "11111/10000/10000/11111/00001/00001/11111", "11111/10000/10000/11111/10001/10001/11111", "11111/00001/00001/00010/00100/00100/00100", "11111/10001/10001/11111/10001/10001/11111", "11111/10001/10001/11111/00001/00001/11111", "00000/00000/00000/00000/00000/01100/01100", "11001/11010/00100/01000/10011/00011/00000"};
    }

    private static final class Entry {
        final MechEntity mech;
        float previousTrail;
        float trail;
        float health;
        int hold;
        int deadTicks;

        Entry(MechEntity mech) {
            this.mech = mech;
            this.health = mech.health();
            this.trail = this.previousTrail = mech.ratio();
        }

        void tick() {
            this.previousTrail = this.trail;
            if (this.mech.health() < this.health) {
                this.hold = 12;
            }
            this.health = this.mech.health();
            if (this.hold > 0) {
                --this.hold;
            } else {
                this.trail = Math.max(this.mech.ratio(), this.trail - Math.max(0.003f, (this.trail - this.mech.ratio()) * 0.12f));
            }
            this.trail = Math.max(this.trail, this.mech.ratio());
            if (this.mech.health() <= 0.0f) {
                ++this.deadTicks;
            }
        }
    }
}

