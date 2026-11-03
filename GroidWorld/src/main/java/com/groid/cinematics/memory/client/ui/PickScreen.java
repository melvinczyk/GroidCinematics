package com.groid.cinematics.memory.client.ui;

import com.groid.cinematics.core.net.CineNetwork;
import com.groid.cinematics.core.net.CineNetwork.PickCard;
import com.groid.cinematics.memory.delve.DelveItems;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.ArrayList;
import java.util.List;

import static com.groid.cinematics.board.client.ForgeFx.*;

/**
 * A Delve pick on the player's screen, in the Hall of Champions' forge theme ({@link com.groid.cinematics.board.client.ForgeFx}): cards that drop in one after another, each in
 * its rarity's colour and sound, with what it does, how it compares with what you wear, and the tags that synergies count. Hover for a sound, click (or 1 2 3) to take one;
 * the choice goes to the server, which owns it ({@link CineNetwork.PickChoice}). Esc does not close it: a pick is taken or left.
 */
public class PickScreen extends Screen {
    private static final int GW = 480, GH = 270, PX = 16, PY = 12, PW = 448, PH = 246;
    private static final int CW = 136, CH = 160, CGAP = 12, CY = PY + 40;
    private static final int[] TAG_COLOR = {0xFF7A1F, 0x7FD0E8, 0xFFD24A, 0x9FC6D8, 0xD6401A, 0x5FD35F, 0xB560FF, 0xE070A0, 0xB09680, 0x6FE0A0, 0xE0C040, 0xA0A0A0};
    private static final String[] TAGS = {"fire", "ice", "crit", "fast", "heavy", "sustain", "storm", "bleed", "swarm", "guard", "loot", "ranged"};

    private record Hit(float x0, float y0, float x1, float y1, Runnable act) {}

    private record CompareLine(String text, int rgb) {}

    private final CineNetwork.OpenPick m;
    private final List<Hit> hits = new ArrayList<>();
    private final boolean[] chimed;
    private long opened;
    private float k = 1, ox, oy, mx = -1, my = -1;
    private int hover = -2, chosen = -3;
    private long chosenAt;
    private List<Component> tip;

    private PickScreen(CineNetwork.OpenPick m) {
        super(Component.literal(m.title()));
        this.m = m;
        this.chimed = new boolean[m.cards().size()];
    }

    /** From the server: opens a pick, or (no cards) closes the one on screen. */
    public static void open(CineNetwork.OpenPick m) {
        Minecraft mc = Minecraft.getInstance();
        if (m.cards().isEmpty()) {
            if (mc.screen instanceof PickScreen) mc.setScreen(null);
            return;
        }
        mc.setScreen(new PickScreen(m));
    }

    private static void snd(SoundEvent e, float pitch, float vol) {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(e, pitch, vol));
    }

    @Override
    protected void init() {
        k = Math.min(1, Math.min(width / (float) GW, height / (float) GH));
        ox = (width - GW * k) / 2;
        oy = (height - GH * k) / 2;
        if (opened == 0) {
            opened = Util.getMillis();
            burst(PX + PW / 2f, PY, EMBER, 26);
            snd(SoundEvents.ANVIL_PLACE, 1.25f, .45f);
        }
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics g) {}

    // ------------------------------------------------------------------ input

    private boolean over(float x0, float y0, float x1, float y1) {
        return mx >= x0 && mx < x1 && my >= y0 && my < y1;
    }

    private float cardX(int i) {
        int n = m.cards().size();
        return PX + (PW - (n * CW + (n - 1) * CGAP)) / 2f + i * (CW + CGAP);
    }

    private void take(int i) {
        if (chosen != -3) return;
        chosen = i;
        chosenAt = Util.getMillis();
        if (i >= 0) {
            PickCard c = m.cards().get(i);
            burst(cardX(i) + CW / 2f, CY + 30, c.color(), 22 + c.tier() * 8);
            snd(SoundEvents.ANVIL_USE, 1.15f, .5f);
            snd(!c.kind().equals("boon") ? SoundEvents.ENCHANTMENT_TABLE_USE : SoundEvents.AMETHYST_CLUSTER_BREAK, .9f + c.tier() * .08f, .9f);
            if (c.tier() >= 3) snd(SoundEvents.BEACON_POWER_SELECT, 1.4f, .5f);
        } else snd(SoundEvents.UI_BUTTON_CLICK.get(), .8f, .6f);
    }

    private void reroll() {
        if (chosen != -3) return;
        if (m.wallet() < m.reroll()) {
            snd(SoundEvents.VILLAGER_NO, 1f, .6f);
            return;
        }
        snd(SoundEvents.GRINDSTONE_USE, 1.2f, .45f);
        CineNetwork.CHANNEL.sendToServer(new CineNetwork.PickChoice(m.id(), -2));
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        float vx = (float) ((x - ox) / k), vy = (float) ((y - oy) / k);
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit h = hits.get(i);
            if (vx >= h.x0 && vx < h.x1 && vy >= h.y0 && vy < h.y1) {
                h.act.run();
                return true;
            }
        }
        return super.mouseClicked(x, y, button);
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key >= 49 && key < 49 + m.cards().size() && Util.getMillis() - opened > 300 + 170L * (key - 49) + 420) {
            take(key - 49);
            return true;
        }
        if (key == 82 && m.reroll() > 0 && Util.getMillis() - opened > 900) {
            reroll();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public void tick() {
        if (chosen != -3 && chosen != -4 && Util.getMillis() - chosenAt > 520) {
            int i = chosen;
            chosen = -4;
            CineNetwork.CHANNEL.sendToServer(new CineNetwork.PickChoice(m.id(), i));
            if (Minecraft.getInstance().screen == this) onClose();
        }
    }

    // ------------------------------------------------------------------ drawing

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        long now = Util.getMillis(), age = now - opened;
        float clock = now / 50f;
        mx = (mouseX - ox) / k;
        my = (mouseY - oy) / k;
        hits.clear();
        tip = null;
        g.fill(0, 0, width, height, 0xE0080503);
        heatGlow(g, 0, height * .4f, width, height * .6f, now, 1);
        embers(g, 0, 0, width, height, now, Math.min(120, width * height / 1800), 733, .8f);
        g.pose().pushPose();
        g.pose().translate(ox, oy, 0);
        g.pose().scale(k, k, 1);
        float t = clamp01(age / 480f), s = popScale(t), cx = PX + PW / 2f, cy = PY + PH / 2f;
        g.pose().pushPose();
        g.pose().translate(cx, cy, 0);
        g.pose().scale(s, s, 1);
        g.pose().translate(-cx, -cy, 0);
        glow(g, PX - 4, PY - 4, PW + 8, PH + 8, EMBER, .5f * (.75f + .25f * Mth.sin(now / 2800f * Mth.TWO_PI)));
        fill(g, PX, PY, PX + PW, PY + PH, SOOT, .96f);
        scale(g, PX, PY, PW, PH, 311, 1);
        cracks(g, PX + 4, PY + 4, PW - 8, PH - 8, now, 6, 421, .28f);
        heatGlow(g, PX, PY + PH * .5f, PW, PH * .5f, now, .6f);
        bezel(g, PX - 4, PY - 4, PW + 8, PH + 8, 4, now, 1);
        strike(g, PX, PY, PW, PH, age);
        header(g, clock);
        int over = -2;
        for (int i = 0; i < m.cards().size(); i++) over = card(g, i, now, age, over);
        if (hover != over) {
            if (over >= 0 && chosen == -3) snd(SoundEvents.UI_STONECUTTER_SELECT_RECIPE, 1.5f, .35f);
            hover = over;
        }
        buttons(g, age);
        textC(g, "Click a card or press its number", PX + PW / 2f, PY + PH - 10, FAINT, .7f);
        g.pose().popPose();
        showers(PX, PY - 4, PW, now);
        sparks(g, now);
        g.pose().popPose();
        if (tip != null) g.renderComponentTooltip(font, tip, mouseX, mouseY);
    }

    private void header(GuiGraphics g, float clock) {
        molten(g, m.title(), PX + 10, PY + 9, 1.6f, clock, .6f, 1);
        float right = PX + PW - 10;
        textR(g, m.wallet() + " Fragments", right - 18, PY + 12, ASH, 1);
        g.pose().pushPose();
        g.pose().translate(right - 16, PY + 8, 0);
        g.pose().scale(.9f, .9f, 1);
        g.renderItem(DelveItems.fragment(1), 0, 0);
        g.pose().popPose();
        line(g, PX + 8, PY + 32, PX + PW - 8, PY + 32, SEAM, 1);
    }

    /** One card; returns the index under the mouse, or {@code over} unchanged. */
    private int card(GuiGraphics g, int i, long now, long age, int over) {
        PickCard c = m.cards().get(i);
        float x = cardX(i), start = 300 + 170f * i, p = clamp01((age - start) / 420f);
        if (p <= 0) return over;
        if (!chimed[i]) {
            chimed[i] = true;
            snd(SoundEvents.AMETHYST_BLOCK_CHIME, .75f + c.tier() * .16f, .6f);
            if (c.tier() >= 3) snd(SoundEvents.ENCHANTMENT_TABLE_USE, 1.3f, .35f);
            burst(x + CW / 2f, CY + 4, c.color(), 6 + c.tier() * 4);
        }
        boolean mine = chosen == i, fade = chosen >= 0 && !mine || chosen == -1;
        float a = p * (fade ? Math.max(.12f, 1 - (now - chosenAt) / 400f) : 1);
        float y = CY + (1 - easeOutBack(p)) * 40;
        boolean ready = p >= 1 && chosen == -3, hov = ready && over(x, y, x + CW, y + CH);
        if (hov) {
            y -= 4;
            over = i;
        }
        if (mine) y -= 6 + 2 * Mth.sin((now - chosenAt) / 40f);
        int col = c.color();
        if (ready) hits.add(new Hit(x, y, x + CW, y + CH, () -> take(i)));
        glow(g, x, y, CW, CH, col, (hov || mine ? .9f : .35f) * a);
        plate(g, x, y, CW, CH, PLATE, a);
        fill(g, x + 2, y + 2, x + CW - 2, y + 46, lerp(PLATE, col, .18f), a * .8f);
        frame(g, x, y, CW, CH, hov || mine ? 2 : 1, col, a);
        if (c.tier() >= 3) cracks(g, x + 2, y + 2, CW - 4, CH - 4, now, 3, 90 + i, .22f * a);
        halo(g, x + CW / 2f, y + 26, 34, col, .5f * a);
        g.pose().pushPose();
        g.pose().translate(x + CW / 2f - 20, y + 6, 0);
        g.pose().scale(2.5f, 2.5f, 1);
        g.renderItem(c.icon(), 0, 0);
        g.pose().popPose();
        if (c.tier() >= 3) glint(g, x + CW / 2f + 14 * Mth.sin(now / 700f + i), y + 14, now);
        if (ready && !c.kind().equals("boon") && !c.icon().isEmpty() && over(x + CW / 2f - 22, y + 4, x + CW / 2f + 22, y + 50))
            tip = c.icon().getTooltipLines(Minecraft.getInstance().player, TooltipFlag.Default.NORMAL);
        List<FormattedCharSequence> name = font.split(Component.literal(c.name()), CW - 10);
        float ty = y + 52;
        for (int n = 0; n < Math.min(2, name.size()); n++, ty += 10)
            g.drawString(font, name.get(n), Math.round(x + CW / 2f - font.width(name.get(n)) / 2f), Math.round(ty), argb(col, a), true);
        textC(g, c.label(), x + CW / 2f, ty, DIM, a);
        line(g, x + 10, ty + 11, x + CW - 10, ty + 11, SEAM, a);
        float by = ty + 16, limit = y + CH - 31;
        for (CompareLine l : compare(c)) {
            if (by + 9 > limit) break;
            text(g, l.text, x + 8, by, l.rgb, a);
            by += 10;
        }
        List<FormattedCharSequence> body = body(c);
        for (int n = 0; n < body.size(); n++) {
            if (by + 9 > limit) {
                text(g, "...", x + 8, by - 1, FAINT, a);
                break;
            }
            g.drawString(font, body.get(n), Math.round(x + 8), Math.round(by), argb(ASH, a), true);
            by += 9;
        }
        float tx = x + 7, tyy = y + CH - 26;
        for (String tag : c.tags()) {
            int idx = java.util.Arrays.asList(TAGS).indexOf(tag), tc = idx < 0 ? DIM : TAG_COLOR[idx], w = font.width(tag) + 6;
            if (tx + w > x + CW - 6) break;
            fill(g, tx, tyy, tx + w, tyy + 11, tc, .22f * a);
            frame(g, tx, tyy, w, 11, 1, tc, .7f * a);
            text(g, tag, tx + 3, tyy + 2, tc, a);
            tx += w + 3;
        }
        textC(g, c.note(), x + CW / 2f, y + CH - 12, FAINT, a);
        if (hov) brackets(g, x - 2, y - 2, CW + 4, CH + 4, col, 1);
        return over;
    }

    private List<FormattedCharSequence> body(PickCard c) {
        List<FormattedCharSequence> out = new ArrayList<>();
        if (!c.text().isEmpty()) out.addAll(font.split(Component.literal(c.text()), CW - 14));
        else if (!c.icon().isEmpty()) {
            List<Component> lines = c.icon().getTooltipLines(Minecraft.getInstance().player, TooltipFlag.Default.NORMAL);
            for (int i = 1; i < lines.size(); i++) {
                if (lines.get(i).getString().isBlank()) continue;
                out.addAll(font.split(lines.get(i), CW - 14));
            }
        }
        return out;
    }

    // ------------------------------------------------------------------ comparing with what you wear

    private static double stat(ItemStack s, EquipmentSlot slot, Attribute a, double base) {
        double v = base;
        for (AttributeModifier mod : s.getAttributeModifiers(slot).get(a))
            if (mod.getOperation() == AttributeModifier.Operation.ADDITION) v += mod.getAmount();
        return v;
    }

    private static CompareLine diff(String name, double now, double then) {
        boolean same = Math.abs(then - now) < 0.05;
        return new CompareLine(String.format(java.util.Locale.ROOT, "%s %.1f%s%.1f", name, now, same ? " = " : then > now ? " > " : " < ", then),
                same ? DIM : then > now ? 0x6FE06F : 0xE06F5F);
    }

    /** What you wear against this card: attack damage and speed for a weapon, armour for armour. */
    private static List<CompareLine> compare(PickCard c) {
        List<CompareLine> out = new ArrayList<>();
        var p = Minecraft.getInstance().player;
        if (p == null || !c.kind().equals("gear") || c.icon().isEmpty()) return out;
        ItemStack s = c.icon();
        EquipmentSlot slot = LivingEntity.getEquipmentSlotForItem(s);
        ItemStack worn = p.getItemBySlot(slot);
        if (slot == EquipmentSlot.MAINHAND) {
            out.add(diff("Damage", stat(worn, slot, Attributes.ATTACK_DAMAGE, 1), stat(s, slot, Attributes.ATTACK_DAMAGE, 1)));
            out.add(diff("Speed", stat(worn, slot, Attributes.ATTACK_SPEED, 4), stat(s, slot, Attributes.ATTACK_SPEED, 4)));
        } else {
            out.add(diff("Armour", stat(worn, slot, Attributes.ARMOR, 0), stat(s, slot, Attributes.ARMOR, 0)));
            double a = stat(worn, slot, Attributes.ARMOR_TOUGHNESS, 0), b = stat(s, slot, Attributes.ARMOR_TOUGHNESS, 0);
            if (a > 0 || b > 0) out.add(diff("Toughness", a, b));
        }
        return out;
    }

    // ------------------------------------------------------------------ buttons

    private void buttons(GuiGraphics g, long age) {
        float a = clamp01((age - 700) / 300f), y = PY + PH - 30, x = PX + PW / 2f;
        boolean[] kinds = m.reroll() > 0 && m.skip() >= 0 ? new boolean[]{true, false} : m.reroll() > 0 ? new boolean[]{true} : m.skip() >= 0 ? new boolean[]{false} : new boolean[0];
        float w = 150, gap = 14, left = x - (kinds.length * w + (kinds.length - 1) * gap) / 2f;
        for (int n = 0; n < kinds.length; n++) {
            boolean rr = kinds[n];
            float bx = left + n * (w + gap);
            boolean can = !rr || m.wallet() >= m.reroll(), ready = a >= 1 && chosen == -3, hov = ready && over(bx, y, bx + w, y + 18);
            plate(g, bx, y, w, 18, hov ? PLATE_HI : PLATE, a);
            frame(g, bx, y, w, 18, 1, hov ? EMBER : can ? EDGE : SEAM, a);
            textC(g, rr ? "Reroll  -" + m.reroll() + " Fragments  [R]" : "Leave them  +" + m.skip() + " Fragments", bx + w / 2f, y + 5, can ? hov ? HOT : ASH : FAINT, a);
            if (ready) hits.add(new Hit(bx, y, bx + w, y + 18, rr ? this::reroll : () -> take(-1)));
        }
    }
}
