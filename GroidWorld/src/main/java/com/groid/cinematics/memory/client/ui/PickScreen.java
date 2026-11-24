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
import static com.groid.cinematics.memory.client.ui.DelveUi.*;

/**
 * A choice on the player's screen, the server owning it ({@link CineNetwork.PickChoice}). Three looks, by what is on offer, so each reads as what it is: cards for a boon, a relic or a piece of gear;
 * rows of cost and gain for an event; columns of gain and cost for a class or a trade-off. Click, or press a card's number. Esc does not close it: a pick is taken or left.
 */
public class PickScreen extends Screen {
    private record Hit(float x0, float y0, float x1, float y1, Runnable act) {}

    private record Line(String text, int rgb) {}

    private static final int CARD_W = 104, CARD_H = 122, GAP = 6;
    /** The Memory Hall smith's wares (look {@code shop}): tiles in rows, the price (in {@code tier}) under each. */
    private static final int TILE_W = 76, TILE_H = 62, PER_ROW = 6;

    private final CineNetwork.OpenPick m;
    private final String look;
    private final List<Hit> hits = new ArrayList<>();
    private final long opened = Util.getMillis();
    private float k = 1, X, Y, W, H, mx = -1, my = -1;
    private int hover = -2;
    private boolean done;
    private List<Component> tip;

    private PickScreen(CineNetwork.OpenPick m) {
        super(Component.literal(m.title()));
        this.m = m;
        this.look = m.cards().isEmpty() ? "boon" : m.cards().get(0).kind();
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

    private boolean buttons() {
        return m.reroll() > 0 || m.skip() >= 0;
    }

    @Override
    protected void init() {
        int n = m.cards().size();
        switch (look) {
            case "event" -> {
                W = 240;
                H = 30 + n * 28;
            }
            case "choice" -> {
                W = Math.max(170, n * 74 + (n - 1) * 4 + 12);
                H = 112;
            }
            case "shop" -> {
                int cols = Math.max(1, Math.min(PER_ROW, n)), rows = (n + PER_ROW - 1) / PER_ROW;
                W = Math.max(236, cols * TILE_W + (cols - 1) * 4 + 12);
                H = 24 + rows * (TILE_H + 4) + 22;
            }
            default -> {
                W = Math.max(180, n * CARD_W + (n - 1) * GAP + 12);
                H = 20 + CARD_H + (buttons() ? 26 : 6);
            }
        }
        k = Math.min(1, Math.min(width / (W + 8), height / (H + 8)));
        X = (width / k - W) / 2;
        Y = (height / k - H) / 2;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return look.equals("shop");                                                                     // a shop is browsed and left; a pick is taken or left
    }

    @Override
    public void onClose() {
        if (look.equals("shop") && !done) {
            done = true;
            CineNetwork.CHANNEL.sendToServer(new CineNetwork.PickChoice(m.id(), -1));
        }
        super.onClose();
    }

    /** The currency of the Memory Hall smith: Ashes. */
    private static ItemStack ash() {
        return icon(net.minecraftforge.registries.ForgeRegistries.ITEMS.containsKey(new net.minecraft.resources.ResourceLocation("supplementaries", "ash")) ? "supplementaries:ash" : "groidcinematics:rune_b_phoenix_ash");
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics g) {}

    // ------------------------------------------------------------------ input

    private boolean ready() {
        return !done && Util.getMillis() - opened > 200;
    }

    private void take(int i) {
        if (!ready()) return;
        if (i >= 0 && look.equals("shop")) {                                                          // a buy: the server sends the shop again with the new balance
            if (m.wallet() < m.cards().get(i).tier() || !m.cards().get(i).note().isEmpty()) {
                snd(SoundEvents.VILLAGER_NO, 1f, .6f);
                return;
            }
            done = true;
            snd(SoundEvents.AMETHYST_CLUSTER_BREAK, 1f, .8f);
            CineNetwork.CHANNEL.sendToServer(new CineNetwork.PickChoice(m.id(), i));
            return;
        }
        if (i >= 0 && look.equals("event") && !m.cards().get(i).note().isEmpty()) {
            snd(SoundEvents.VILLAGER_NO, 1f, .6f);
            return;
        }
        done = true;
        snd(i >= 0 ? SoundEvents.AMETHYST_CLUSTER_BREAK : SoundEvents.UI_BUTTON_CLICK.get(), 1f, .8f);
        CineNetwork.CHANNEL.sendToServer(new CineNetwork.PickChoice(m.id(), i));
        if (Minecraft.getInstance().screen == this) onClose();
    }

    private void reroll() {
        if (!ready()) return;
        if (m.wallet() < m.reroll()) {
            snd(SoundEvents.VILLAGER_NO, 1f, .6f);
            return;
        }
        snd(SoundEvents.GRINDSTONE_USE, 1.2f, .45f);
        CineNetwork.CHANNEL.sendToServer(new CineNetwork.PickChoice(m.id(), -2));
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        float vx = (float) x / k, vy = (float) y / k;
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
        if (look.equals("shop")) return super.keyPressed(key, scan, mods);
        if (key >= 49 && key < 49 + m.cards().size()) {
            take(key - 49);
            return true;
        }
        if (key == 82 && m.reroll() > 0) {
            reroll();
            return true;
        }
        return super.keyPressed(key, scan, mods);
    }

    private boolean over(float x0, float y0, float x1, float y1) {
        return mx >= x0 && mx < x1 && my >= y0 && my < y1;
    }

    // ------------------------------------------------------------------ drawing

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        mx = mouseX / k;
        my = mouseY / k;
        hits.clear();
        tip = null;
        int was = hover;
        hover = -2;
        g.pose().pushPose();
        g.pose().scale(k, k, 1);
        int edge = switch (look) {
            case "curio" -> BLUE;
            case "event" -> 0xE0C080;
            case "choice" -> 0xD6401A;
            case "shop" -> EMBER;
            default -> EDGE;
        };
        panel(g, Math.round(width / k), Math.round(height / k), X, Y, W, H, edge);
        boolean withIcon = look.equals("event") && m.cards().get(0).tags().size() > 2;
        if (withIcon) draw(g, m.cards().get(0).tags().get(2), X + 6, Y + 5, 20);
        if (!look.equals("shop")) text(g, cut(m.title().toUpperCase(java.util.Locale.ROOT), (int) W - 60), withIcon ? X + 30 : X + 6, withIcon ? Y + 11 : Y + 6, look.equals("curio") ? BLUE : look.equals("event") ? 0xE0C080 : look.equals("choice") ? RED : HOT, 1);
        if (look.equals("shop")) {
            amount(g, ash(), String.valueOf(m.wallet()), X + W - 6, Y + 6, ASH);
            text(g, "THE SMITH", X + 6, Y + 6, HOT, 1);
            tab(g, 0, "Wares", X + 74);
            tab(g, 1, "Forge", X + 74 + 46);
        }
        else if (!look.equals("choice")) amount(g, DelveItems.fragment(5), String.valueOf(m.wallet()), X + W - 6, withIcon ? Y + 11 : Y + 6, SPARK);
        for (int i = 0; i < m.cards().size(); i++) {
            switch (look) {
                case "event" -> row(g, i);
                case "choice" -> column(g, i);
                case "shop" -> ware(g, i);
                default -> card(g, i);
            }
        }
        if (look.equals("shop")) textC(g, m.skip() == 1 ? m.title().replace("The Smith: ", "Works gear up to ") + ". Esc to leave" : "Esc to leave", X + W / 2f, Y + H - 13, FAINT, 1);
        else if (!look.equals("event") && !look.equals("choice")) buttonRow(g);
        g.pose().popPose();
        if (hover != was && hover >= 0) snd(SoundEvents.UI_STONECUTTER_SELECT_RECIPE, 1.5f, .3f);
        if (tip != null) g.renderComponentTooltip(font, tip, mouseX, mouseY);
    }

    private void card(GuiGraphics g, int i) {
        PickCard c = m.cards().get(i);
        int n = m.cards().size();
        float x = X + (W - (n * CARD_W + (n - 1) * GAP)) / 2f + i * (CARD_W + GAP), y = Y + 20;
        boolean hov = over(x, y, x + CARD_W, y + CARD_H);
        if (hov) hover = i;
        hits.add(new Hit(x, y, x + CARD_W, y + CARD_H, () -> take(i)));
        fill(g, x, y, x + CARD_W, y + CARD_H, hov ? PLATE_HI : PLATE, 1);
        frame(g, x, y, CARD_W, CARD_H, hov ? 2 : 1, c.color(), 1);
        item(g, c.icon(), x + CARD_W / 2f - 16, y + 7, 32);
        float ty = y + 44;
        List<FormattedCharSequence> name = font.split(Component.literal(c.name()), CARD_W - 8);
        for (int l = 0; l < Math.min(2, name.size()); l++, ty += 10)
            g.drawString(font, name.get(l), Math.round(x + CARD_W / 2f - font.width(name.get(l)) / 2f), Math.round(ty), 0xFF000000 | c.color(), true);
        ty += 5;
        for (Line l : compare(c)) {
            textC(g, l.text, x + CARD_W / 2f, ty, l.rgb, 1);
            ty += 10;
        }
        List<FormattedCharSequence> body = body(c);
        for (FormattedCharSequence l : body) {
            if (ty + 9 > y + CARD_H - 3) break;
            g.drawString(font, l, Math.round(x + CARD_W / 2f - font.width(l) / 2f), Math.round(ty), 0xFF000000 | ASH, true);
            ty += 10;
        }
        if (hov && !c.kind().equals("boon") && !c.icon().isEmpty()) tip = clean(c.icon());
    }

    /** A tab of the smith's screen (0 the wares, 1 the forge); the server sends the other one as {@code -100 - t}. The open one is lit ({@code skip} carries it). */
    private void tab(GuiGraphics g, int t, String label, float x) {
        boolean on = m.skip() == t, hov = over(x, Y + 3, x + 42, Y + 17);
        hits.add(new Hit(x, Y + 3, x + 42, Y + 17, () -> {
            if (!ready() || on) return;
            done = true;
            snd(SoundEvents.UI_BUTTON_CLICK.get(), 1f, .8f);
            CineNetwork.CHANNEL.sendToServer(new CineNetwork.PickChoice(m.id(), -100 - t));
        }));
        fill(g, x, Y + 3, x + 42, Y + 17, on ? PLATE_HI : PLATE, 1);
        if (on || hov) frame(g, x, Y + 3, 42, 14, 1, on ? EMBER : SEAM, 1);
        textC(g, label, x + 21, Y + 7, on ? HOT : hov ? ASH : DIM, 1);
    }

    /** One of the smith's wares: its icon, its name in its rarity's colour, its price in Ashes (red when the player cannot pay). */
    private void ware(GuiGraphics g, int i) {
        PickCard c = m.cards().get(i);
        int n = m.cards().size(), cols = Math.max(1, Math.min(PER_ROW, n));
        float x = X + (W - (cols * TILE_W + (cols - 1) * 4)) / 2f + (i % PER_ROW) * (TILE_W + 4), y = Y + 22 + (i / PER_ROW) * (TILE_H + 4);
        boolean can = m.wallet() >= c.tier(), hov = over(x, y, x + TILE_W, y + TILE_H);
        if (hov) hover = i;
        hits.add(new Hit(x, y, x + TILE_W, y + TILE_H, () -> take(i)));
        fill(g, x, y, x + TILE_W, y + TILE_H, hov ? PLATE_HI : PLATE, 1);
        frame(g, x, y, TILE_W, TILE_H, hov ? 2 : 1, hov ? c.color() : SEAM, 1);
        item(g, c.icon(), x + TILE_W / 2f - 12, y + 5, 24);
        List<FormattedCharSequence> name = font.split(Component.literal(c.name()), TILE_W - 6);
        float ty = y + 32;
        for (int l = 0; l < Math.min(2, name.size()); l++, ty += 9)
            g.drawString(font, name.get(l), Math.round(x + TILE_W / 2f - font.width(name.get(l)) / 2f), Math.round(ty), 0xFF000000 | c.color(), true);
        if (!c.note().isEmpty()) {                                                                    // nothing to buy here: a word where the price would be
            textC(g, c.note(), x + TILE_W / 2f, y + TILE_H - 11, FAINT, 1);
            return;
        }
        String price = String.valueOf(c.tier());
        float pw = font.width(price) + 12;
        amount(g, ash(), price, x + TILE_W / 2f + pw / 2f, y + TILE_H - 11, can ? ASH : BAD);
        if (hov && !c.icon().isEmpty()) tip = clean(c.icon());
    }

    /** A boon's few words; a relic or a piece of gear says it with its own tooltip's first lines. */
    private List<FormattedCharSequence> body(PickCard c) {
        List<FormattedCharSequence> out = new ArrayList<>();
        if (!c.text().isEmpty()) return font.split(Component.literal(c.text()), CARD_W - 8);
        if (c.kind().equals("gear") || c.icon().isEmpty()) return out;
        List<Component> lines = clean(c.icon());
        for (int i = 1; i < Math.min(lines.size(), 3); i++) out.addAll(font.split(lines.get(i), CARD_W - 8));
        return out;
    }

    /** An item's tooltip without what the screen has no use for: empty lines, and the slot it goes in and "when worn" headers the mods add. */
    private static List<Component> clean(ItemStack s) {
        List<Component> out = new ArrayList<>();
        for (Component c : s.getTooltipLines(Minecraft.getInstance().player, TooltipFlag.Default.NORMAL)) {
            String t = c.getString().trim();
            if (t.isEmpty() || t.startsWith("Slot:") || t.startsWith("When ") && t.endsWith(":") || t.startsWith("Curio") || t.startsWith("Hold ")) continue;
            out.add(c);
        }
        return out;
    }

    /** An event's option: what it costs, then what it gives. */
    private void row(GuiGraphics g, int i) {
        PickCard c = m.cards().get(i);
        boolean can = c.note().isEmpty();
        float x = X + 6, y = Y + 30 + i * 28, x1 = X + W - 6;
        boolean hov = can && over(x, y, x1, y + 26);
        if (hov) hover = i;
        hits.add(new Hit(x, y, x1, y + 26, () -> take(i)));
        fill(g, x, y, x1, y + 26, hov ? PLATE_HI : PLATE, 1);
        if (hov) frame(g, x, y, x1 - x, 26, 1, 0xE0C080, 1);
        if (c.tags().isEmpty() && c.label().isEmpty()) {                                               // the free way out
            text(g, c.name(), x + 6, y + 9, hov ? ASH : DIM, 1);
            return;
        }
        draw(g, c.tags().get(0), x + 4, y + 5, 16);
        text(g, c.name(), x + 24, y + 9, can ? c.color() : FAINT, 1);
        float gx = x + 84;
        text(g, ">", gx, y + 9, FAINT, 1);
        draw(g, c.tags().get(1), gx + 10, y + 5, 16);
        text(g, cut(c.label(), (int) (x1 - gx - 34)), gx + 30, y + 9, can ? GOOD : FAINT, 1);
    }

    /** A class or a trade-off: an icon, its name, what you gain in green, what it costs in red. */
    private void column(GuiGraphics g, int i) {
        PickCard c = m.cards().get(i);
        int n = m.cards().size();
        float w = 74, x = X + (W - (n * w + (n - 1) * 4)) / 2f + i * (w + 4), y = Y + 20, h = 86;
        boolean hov = over(x, y, x + w, y + h), on = c.tier() >= 3;
        if (hov) hover = i;
        hits.add(new Hit(x, y, x + w, y + h, () -> take(i)));
        fill(g, x, y, x + w, y + h, hov || on ? PLATE_HI : PLATE, 1);
        frame(g, x, y, w, h, 1, on ? GOLD : hov ? RED : SEAM, 1);
        draw(g, c.tags().isEmpty() ? "" : c.tags().get(0), x + w / 2 - 12, y + 5, 24);
        textC(g, cut(c.name(), (int) w - 4), x + w / 2, y + 33, HOT, 1);
        float ty = y + 46;
        for (FormattedCharSequence l : font.split(Component.literal(c.text()), (int) w - 4)) {
            if (ty > y + h - 20) break;
            g.drawString(font, l, Math.round(x + w / 2 - font.width(l) / 2f), Math.round(ty), 0xFF000000 | GOOD, true);
            ty += 9;
        }
        if (!c.note().isEmpty()) for (FormattedCharSequence l : font.split(Component.literal(c.note()), (int) w - 4)) {
            if (ty > y + h - 9) break;
            g.drawString(font, l, Math.round(x + w / 2 - font.width(l) / 2f), Math.round(ty), 0xFF000000 | BAD, true);
            ty += 9;
        }
    }

    private void buttonRow(GuiGraphics g) {
        if (!buttons()) return;
        float y = Y + H - 20, h = 15, w = 72, gap = 6, x = X + W / 2f - ((m.reroll() > 0 ? w : 0) + (m.skip() >= 0 ? w : 0) + (m.reroll() > 0 && m.skip() >= 0 ? gap : 0)) / 2f;
        if (m.reroll() > 0) {
            boolean can = m.wallet() >= m.reroll(), hov = over(x, y, x + w, y + h);
            fill(g, x, y, x + w, y + h, hov ? PLATE_HI : PLATE, 1);
            frame(g, x, y, w, h, 1, hov ? EMBER : EDGE, 1);
            text(g, "Reroll", x + 4, y + 4, can ? ASH : FAINT, 1);
            amount(g, DelveItems.fragment(5), String.valueOf(m.reroll()), x + w - 4, y + 4, can ? SPARK : FAINT);
            hits.add(new Hit(x, y, x + w, y + h, this::reroll));
            x += w + gap;
        }
        if (m.skip() >= 0) {
            boolean hov = over(x, y, x + w, y + h);
            fill(g, x, y, x + w, y + h, hov ? PLATE_HI : PLATE, 1);
            frame(g, x, y, w, h, 1, hov ? EMBER : EDGE, 1);
            text(g, "Skip", x + 4, y + 4, ASH, 1);
            if (m.skip() > 0) amount(g, DelveItems.fragment(5), "+" + m.skip(), x + w - 4, y + 4, SPARK);
            hits.add(new Hit(x, y, x + w, y + h, () -> take(-1)));
        }
    }

    // ------------------------------------------------------------------ comparing with what you wear

    private static double stat(ItemStack s, EquipmentSlot slot, Attribute a, double base) {
        double v = base;
        for (AttributeModifier mod : s.getAttributeModifiers(slot).get(a))
            if (mod.getOperation() == AttributeModifier.Operation.ADDITION) v += mod.getAmount();
        return v;
    }

    private static Line diff(String name, double now, double then) {
        boolean same = Math.abs(then - now) < 0.05;
        return new Line(String.format(java.util.Locale.ROOT, "%s %.1f%s%.1f", name, now, same ? " = " : " > ", then), same ? DIM : then > now ? GOOD : BAD);
    }

    /** A piece of gear against what you wear: attack damage and speed for a weapon, armour for armour. */
    private static List<Line> compare(PickCard c) {
        List<Line> out = new ArrayList<>();
        var p = Minecraft.getInstance().player;
        if (p == null || !c.kind().equals("gear") || c.icon().isEmpty()) return out;
        ItemStack s = c.icon();
        EquipmentSlot slot = LivingEntity.getEquipmentSlotForItem(s);
        ItemStack worn = p.getItemBySlot(slot);
        if (slot == EquipmentSlot.MAINHAND) {
            out.add(diff("Damage", stat(worn, slot, Attributes.ATTACK_DAMAGE, 1), stat(s, slot, Attributes.ATTACK_DAMAGE, 1)));
            out.add(diff("Speed", stat(worn, slot, Attributes.ATTACK_SPEED, 4), stat(s, slot, Attributes.ATTACK_SPEED, 4)));
        } else {
            out.add(diff("Armor", stat(worn, slot, Attributes.ARMOR, 0), stat(s, slot, Attributes.ARMOR, 0)));
            double a = stat(worn, slot, Attributes.ARMOR_TOUGHNESS, 0), b = stat(s, slot, Attributes.ARMOR_TOUGHNESS, 0);
            if (a > 0 || b > 0) out.add(diff("Toughness", a, b));
        }
        return out;
    }

    private void textC(GuiGraphics g, String s, float cx, float y, int rgb, float a) {
        com.groid.cinematics.board.client.ForgeFx.textC(g, s, cx, y, rgb, a);
    }
}
