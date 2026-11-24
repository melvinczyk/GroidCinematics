package com.groid.cinematics.memory.client.ui;

import com.groid.cinematics.core.net.CineNetwork;
import com.groid.cinematics.core.net.CineNetwork.PickCard;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.ArrayList;
import java.util.List;

import static com.groid.cinematics.board.client.ForgeFx.*;

/**
 * The Memory Hall smith's screen, in the forge's look (iron plates, embers, heat), with its own icons ({@code textures/gui/smith/}, {@code tools/icons/smith_icons.js}).
 * Two tabs, the server's ({@code OpenPick.skip}): <b>Wares</b>, plates with a price in Ashes; and <b>Sockets</b>: the socketed pieces the player carries on the left (the held one
 * selected, {@code OpenPick.reroll}), the chosen piece on the anvil with its sockets in a row (an empty socket shows its tier's dark setting, a gem a crystal of the tier),
 * and under them one card: the chosen socket's tier, the next, the price and a Raise button. The server owns every number ({@code SmithShop}); a click only names an offer.
 */
public class SmithScreen extends Screen {
    private record Hit(float x0, float y0, float x1, float y1, Runnable act) {}

    private static final int[] TIER_RGB = {0xB8B8B8, 0x5FD35F, 0x4FA8FF, 0xB560FF, 0xFFA030, 0xFF6AD5};
    private static final String[] TIER = {"Common", "Uncommon", "Rare", "Epic", "Mythic", "Ancient"};
    private static final int BAD = 0xE06F5F;
    private static final int W = 352, SHOP_H = 230, RACK = 4;
    /** What the player last chose here, kept across the reopen that follows every purchase. */
    private static int lastCard = -1, lastSock = -1;

    private final CineNetwork.OpenPick m;
    private final int tab;
    private final List<Hit> hits = new ArrayList<>();
    private final long opened = Util.getMillis();
    private float k = 1, X, Y, H, mx = -1, my = -1;
    private int sel, sock = -1, rackTop;
    private boolean done;
    private List<Component> tip;

    private SmithScreen(CineNetwork.OpenPick m) {
        super(Component.literal(m.title()));
        this.m = m;
        this.tab = m.skip() == 1 ? 1 : 0;
        this.sel = Math.max(0, Math.min(m.cards().size() - 1, m.reroll()));
        if (sel == lastCard) sock = lastSock;
        rackTop = Math.max(0, Math.min(sel, Math.max(0, m.cards().size() - RACK)));
    }

    /** From the server (a first card of look {@code shop} or {@code forge}). */
    public static void open(CineNetwork.OpenPick m) {
        Minecraft.getInstance().setScreen(new SmithScreen(m));
    }

    private boolean empty() {
        return m.cards().size() == 1 && !m.cards().get(0).note().isEmpty() && m.cards().get(0).tier() == Integer.MAX_VALUE;
    }

    @Override
    protected void init() {
        int n = m.cards().size();
        H = empty() ? 80 : tab == 1 ? SHOP_H : 34 + ((n + 2) / 3) * 44 + 8;
        k = Math.min(1, Math.min(width / (W + 8f), height / (H + 8f)));
        X = (width / k - W) / 2;
        Y = (height / k - H) / 2;
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return true;
    }

    @Override
    public void onClose() {
        if (!done) {
            done = true;
            CineNetwork.CHANNEL.sendToServer(new CineNetwork.PickChoice(m.id(), -1));
        }
        super.onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void renderBackground(GuiGraphics g) {}

    @Override
    public boolean mouseScrolled(double x, double y, double d) {
        if (tab == 1 && m.cards().size() > RACK) rackTop = Math.max(0, Math.min(m.cards().size() - RACK, rackTop - (int) Math.signum(d)));
        return true;
    }

    private static void snd(SoundEvent e, float pitch, float vol) {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(e, pitch, vol));
    }

    private boolean ready() {
        return !done && Util.getMillis() - opened > 200;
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

    private boolean over(float x0, float y0, float x1, float y1) {
        return mx >= x0 && mx < x1 && my >= y0 && my < y1;
    }

    private void send(int index, SoundEvent s, float pitch) {
        if (!ready()) return;
        done = true;
        lastCard = sel;
        lastSock = sock;
        snd(s, 1f, pitch);
        CineNetwork.CHANNEL.sendToServer(new CineNetwork.PickChoice(m.id(), index));
    }

    private List<Component> lines(ItemStack s) {
        return s.getTooltipLines(Minecraft.getInstance().player, TooltipFlag.Default.NORMAL);
    }

    private String cut(String s, int w) {
        if (font.width(s) <= w) return s;
        while (s.length() > 1 && font.width(s + "..") > w) s = s.substring(0, s.length() - 1);
        return s + "..";
    }

    /** The pulse of a live ember: 0..1 and back. */
    private static float pulse(float speed) {
        return .5f + .5f * Mth.sin(Util.getMillis() / speed);
    }

    /** One of the smith's own icons ({@code textures/gui/smith/<name>.png}, 16 by 16) at {@code size}, {@code a} opaque. */
    private static void icon(GuiGraphics g, String name, float x, float y, float size, float a) {
        RenderSystem.enableBlend();
        RenderSystem.setShaderColor(1f, 1f, 1f, a);
        int frames = name.equals("ashes") ? 8 : 1;                                            // the Ashes are a strip of 8 frames, a new one every 120 ms
        float v = frames > 1 ? (int) (Util.getMillis() / 120 % frames) * 16 : 0;
        g.blit(new ResourceLocation("groidcinematics", "textures/gui/smith/" + name + ".png"), Math.round(x), Math.round(y), Math.round(size), Math.round(size), 0f, v, 16, 16, 16, 16 * frames);
        RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
    }

    private static void icon(GuiGraphics g, String name, float x, float y, float size) {
        icon(g, name, x, y, size, 1f);
    }

    private static int tierOf(String tag) {
        return Math.max(0, Math.min(5, Integer.parseInt(tag.split(";", -1)[1])));
    }

    // ------------------------------------------------------------------ drawing

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partial) {
        mx = mouseX / k;
        my = mouseY / k;
        hits.clear();
        tip = null;
        g.pose().pushPose();
        g.pose().scale(k, k, 1);
        DelveUi.panel(g, Math.round(width / k), Math.round(height / k), X, Y, W, H, EMBER);
        rivet(g, X + 3, Y + 3, 1);
        rivet(g, X + W - 6, Y + 3, 1);
        rivet(g, X + 3, Y + H - 6, 1);
        rivet(g, X + W - 6, Y + H - 6, 1);
        icon(g, "anvil", X + 8, Y + 5, 16);
        text(g, "SMITH", X + 28, Y + 9, HOT, 1);
        tab(g, 0, "bag", "Wares", X + 92);
        tab(g, 1, "gem_3", "Sockets", X + 92 + 70);
        String bal = String.valueOf(m.wallet());
        textR(g, bal, X + W - 10, Y + 9, ASH, 1);
        icon(g, "ashes", X + W - 10 - font.width(bal) - 15, Y + 5, 14);
        fill(g, X + 6, Y + 26, X + W - 6, Y + 27, SEAM, 1);
        if (empty()) textC(g, m.cards().get(0).name(), X + W / 2f, Y + 46, FAINT, 1);
        else if (tab == 1) sockets(g);
        else wares(g);
        g.pose().popPose();
        if (tip != null) g.renderComponentTooltip(font, tip, mouseX, mouseY);
    }

    private void tab(GuiGraphics g, int t, String ic, String label, float x) {
        boolean on = tab == t, hov = over(x, Y + 5, x + 66, Y + 21);
        fill(g, x, Y + 5, x + 66, Y + 21, on || hov ? PLATE_HI : PLATE, 1);
        frame(g, x, Y + 5, 66, 16, on ? 2 : 1, on ? EMBER : hov ? EDGE : SEAM, 1);
        icon(g, ic, x + 4, Y + 6, 14, on ? 1f : .7f);
        text(g, label, x + 22, Y + 10, on ? HOT : hov ? ASH : DIM, 1);
        hits.add(new Hit(x, Y + 5, x + 66, Y + 21, () -> {
            if (!on) send(-100 - t, SoundEvents.UI_BUTTON_CLICK.get(), .8f);
        }));
    }

    /** The wares: iron plates three across, the item in a slot on the left, its name over its price in Ashes. */
    private void wares(GuiGraphics g) {
        for (int i = 0; i < m.cards().size(); i++) {
            PickCard c = m.cards().get(i);
            float x = X + 8 + (i % 3) * 112, y = Y + 34 + (i / 3) * 44;
            boolean can = m.wallet() >= c.tier(), hov = over(x, y, x + 108, y + 40);
            plate(g, x, y, 108, 40, hov ? PLATE_HI : PLATE, 1);
            if (hov) {
                frame(g, x, y, 108, 40, 1, can ? EMBER : BAD, 1);
                tip = lines(c.icon());
            }
            fill(g, x + 5, y + 8, x + 29, y + 32, SOOT, 1);
            frame(g, x + 5, y + 8, 24, 24, 1, SEAM, 1);
            DelveUi.item(g, c.icon(), x + 9, y + 12, 16);
            text(g, cut(c.name(), 70), x + 33, y + 9, c.color() == 0 ? ASH : c.color(), 1);
            icon(g, "ashes", x + 33, y + 21, 12);
            text(g, String.valueOf(c.tier()), x + 48, y + 24, can ? ASH : BAD, 1);
            final int idx = i;
            hits.add(new Hit(x, y, x + 108, y + 40, () -> {
                if (can) send(idx, SoundEvents.AMETHYST_CLUSTER_BREAK, .8f);
                else if (ready()) snd(SoundEvents.VILLAGER_NO, 1f, .6f);
            }));
        }
    }

    /** The sockets tab: gear on the left; the piece on its anvil with its sockets in a row; under them the raise card. */
    private void sockets(GuiGraphics g) {
        int n = m.cards().size();
        // left: the socketed pieces carried
        icon(g, "armor", X + 10, Y + 31, 12);
        text(g, "Gear", X + 25, Y + 34, DIM, 1);
        for (int r = 0; r < RACK && rackTop + r < n; r++) {
            int i = rackTop + r;
            PickCard c = m.cards().get(i);
            float sx = X + 8, sy = Y + 46 + r * 44;
            boolean hov = over(sx, sy, sx + 50, sy + 40), on = i == sel;
            fill(g, sx, sy, sx + 50, sy + 40, on || hov ? PLATE_HI : PLATE, 1);
            frame(g, sx, sy, 50, 40, on ? 2 : 1, on ? EMBER : hov ? EDGE : SEAM, 1);
            DelveUi.item(g, c.icon(), sx + 9, sy + 4, 32);
            int cn = c.tags().size();
            for (int j = 0; j < cn; j++) fill(g, sx + 25 - cn * 3 + j * 6, sy + 36, sx + 25 - cn * 3 + j * 6 + 4, sy + 38, TIER_RGB[tierOf(c.tags().get(j))], 1);
            if (hov) tip = lines(c.icon());
            final int idx = i;
            hits.add(new Hit(sx, sy, sx + 50, sy + 40, () -> {
                if (!ready() || idx == sel) return;
                sel = idx;
                sock = -1;
            }));
        }
        if (n > RACK) textC(g, (rackTop + 1) + "-" + Math.min(n, rackTop + RACK) + " of " + n, X + 33, Y + H - 14, FAINT, 1);
        PickCard c = m.cards().get(Math.max(0, Math.min(n - 1, sel)));
        int cnt = c.tags().size();
        boolean locked = !c.note().isEmpty();
        if (sock < 0 || sock >= cnt) {                                                        // the socket the card speaks of: the first that can still rise
            sock = 0;
            for (int j = 0; j < cnt; j++) if (tierOf(c.tags().get(j)) < TIER.length - 1) {
                sock = j;
                break;
            }
        }
        float cx = X + 64 + (W - 64) / 2f;
        // the piece on its anvil
        glow(g, cx - 38, Y + 62, 76, 6, EMBER, .5f + .4f * pulse(260));
        fill(g, cx - 38, Y + 66, cx + 38, Y + 73, 0x4A4038, 1);
        fill(g, cx - 38, Y + 66, cx + 38, Y + 67, 0x8A7A6C, 1);
        fill(g, cx - 22, Y + 73, cx + 22, Y + 80, 0x342B25, 1);
        fill(g, cx - 30, Y + 80, cx + 30, Y + 84, 0x4A4038, 1);
        DelveUi.item(g, c.icon(), cx - 15, Y + 34, 30);
        textC(g, cut(c.name(), 210), cx, Y + 90, HOT, 1);
        // the sockets of that piece
        icon(g, "socket_" + tierOf(c.tags().get(sock)), cx - 130, Y + 103, 10);
        text(g, "Sockets: pick one", cx - 117, Y + 105, DIM, 1);
        int size = 36, gap = 14;
        float sx0 = cx - (cnt * size + (cnt - 1) * gap) / 2f, sy = Y + 117;
        for (int j = 0; j < cnt; j++) {
            String[] f = c.tags().get(j).split(";", -1);
            int tier = tierOf(c.tags().get(j));
            boolean filled = f[2].equals("1"), on = j == sock;
            int rgb = TIER_RGB[tier];
            float x = sx0 + j * (size + gap);
            boolean hov = over(x, sy, x + size, sy + size + 11);
            fill(g, x, sy, x + size, sy + size, on || hov ? PLATE_HI : SOOT, 1);
            frame(g, x, sy, size, size, on ? 2 : 1, on ? HOT : hov ? rgb : SEAM, 1);
            if (on) glow(g, x, sy, size, size, rgb, .6f);
            icon(g, (filled ? "gem_" : "socket_") + tier, x + 4, sy + 4, 28);
            textC(g, TIER[tier], x + size / 2f, sy + size + 3, on ? rgb : DIM, 1);
            if (hov) {
                String gemName = f.length > 4 ? f[4] : "";
                tip = List.of(Component.literal(filled ? (gemName.isEmpty() ? "Gem" : gemName) + " in a " + TIER[tier] + " socket" : "Empty " + TIER[tier] + " socket"));
            }
            final int idx = j;
            hits.add(new Hit(x, sy, x + size, sy + size + 11, () -> {
                if (ready()) {
                    sock = idx;
                    snd(SoundEvents.UI_STONECUTTER_SELECT_RECIPE, 1.4f, .5f);
                }
            }));
        }
        // the raise card: this socket's tier, the next, the price, the button
        String[] f = c.tags().get(sock).split(";", -1);
        int flat = Integer.parseInt(f[0]), tier = tierOf(c.tags().get(sock)), price = Integer.parseInt(f[3]);
        boolean maxed = tier >= TIER.length - 1;
        float by = Y + 172, bh = 46, bx = X + 68, bw = W - 76;
        plate(g, bx, by, bw, bh, PLATE, 1);
        boolean can = !locked && !maxed && m.wallet() >= price;
        if (maxed) {
            icon(g, "gem_5", bx + 10, by + 15, 16);
            text(g, "Ancient: nothing higher", bx + 34, by + 19, FAINT, 1);
        } else if (locked) {
            icon(g, "lock", bx + 10, by + 15, 16);
            text(g, "Locked: beat " + com.groid.cinematics.memory.SmithShop.SOCKET_UNLOCK + " bosses", bx + 34, by + 12, BAD, 1);
            text(g, "You have beaten " + c.note(), bx + 34, by + 25, FAINT, 1);
        } else {
            icon(g, "socket_" + tier, bx + 16, by + 6, 20);
            textC(g, TIER[tier], bx + 26, by + 30, TIER_RGB[tier], 1);
            icon(g, "arrow", bx + 54, by + 11, 16);
            icon(g, "socket_" + (tier + 1), bx + 86, by + 6, 20);
            textC(g, TIER[tier + 1], bx + 96, by + 30, TIER_RGB[tier + 1], 1);
            String ps = String.valueOf(price);
            icon(g, "ashes", bx + 128, by + 16, 14);
            text(g, ps, bx + 145, by + 20, can ? ASH : BAD, 1);
            // the Raise button, heated when it can be pressed
            float rx = bx + bw - 76, ry = by + 6, rw = 70, rh = 34;
            boolean hov = can && over(rx, ry, rx + rw, ry + rh);
            if (can) glow(g, rx, ry, rw, rh, EMBER, (.7f + .3f * pulse(180)) * (hov ? 1.3f : .8f));
            fill(g, rx, ry, rx + rw, ry + rh, can ? (hov ? 0xFF8A2A : 0xB8420F) : SOOT, 1);
            frame(g, rx, ry, rw, rh, 2, can ? lerp(EMBER, HOT, hov ? .6f : .2f) : SEAM, 1);
            icon(g, "hammer", rx + rw / 2f - 8, ry + 3, 16, can ? 1f : .4f);
            textC(g, "Raise", rx + rw / 2f, ry + 22, can ? HOT : FAINT, 1);
        }
        boolean button = !maxed && !locked;                                                   // a click only counts on the Raise button itself
        hits.add(new Hit(button ? bx + bw - 76 : bx, button ? by + 6 : by, bx + bw - (button ? 6 : 0), button ? by + 40 : by + bh, () -> {
            if (maxed || locked || m.wallet() < price) {
                if (ready()) snd(SoundEvents.VILLAGER_NO, 1f, .6f);
            } else send(flat, SoundEvents.ANVIL_USE, .9f);
        }));
    }
}
