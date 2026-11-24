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
    private static final int W = 352, SHOP_H = 248, RACK = 4;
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
        String bal = String.valueOf(tab == 1 ? shownWallet(raising()) : m.wallet());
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

    // ------------------------------------------------------------------ the sockets tab

    /** Where the tab's parts stand, from the panel's left edge: the gear rack, the forge (the piece, its anvil, its sockets) and the tier ladder with the Raise button. */
    private static final float FORGE_X = 64, FORGE_W = 190, LADDER_X = 260, LADDER_W = 84, SOCK_Y = 138;
    /** The raise, in ms from the click: three hammer blows land at 120, 370 and 620; the socket bursts into its new tier at 750; it is over at 1400. */
    private static final int[] BLOWS = {120, 370, 620};
    private static final int BURST = 750, RAISE_END = 1400;

    /** A raise being played: kept across the reopen the server sends back, so the blows and the burst play out on the new screen. */
    private record Raise(int card, int sock, int from, int to, long start, int wallet) {
        long age() {
            return Util.getMillis() - start;
        }
    }

    private static @org.jetbrains.annotations.Nullable Raise raising;
    private long played = -1;                                                                // the last moment of the raise this screen has sounded

    /** The raise still playing on this screen's piece, or null. */
    private @org.jetbrains.annotations.Nullable Raise raising() {
        Raise r = raising;
        if (r == null) return null;
        if (r.age() > RAISE_END || r.card != sel) return raising = null;
        return r;
    }

    /** The tier the socket is shown at: the old one until the burst of a raise playing on it. */
    private int shownTier(PickCard c, int j) {
        Raise r = raising();
        int t = tierOf(c.tags().get(j));
        return r != null && r.sock == j && r.age() < BURST ? r.from : t;
    }

    /** A line of small text (three quarters of the font). */
    private void small(GuiGraphics g, String s, float x, float y, int rgb, int align) {
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().scale(.75f, .75f, 1);
        if (align == 0) text(g, s, 0, 0, rgb, 1);
        else if (align == 1) textC(g, s, 0, 0, rgb, 1);
        else textR(g, s, 0, 0, rgb, 1);
        g.pose().popPose();
    }

    /** The sockets tab: gear on the left; the piece floating over a hot anvil with its sockets set in a row under it; the tier ladder and the Raise button on the right. */
    private void sockets(GuiGraphics g) {
        long now = Util.getMillis();
        int n = m.cards().size();
        rack(g, n);
        PickCard c = m.cards().get(Math.max(0, Math.min(n - 1, sel)));
        int cnt = c.tags().size();
        if (sock < 0 || sock >= cnt) {                                                        // the socket the screen speaks of: the first that can still rise
            sock = 0;
            for (int j = 0; j < cnt; j++) if (tierOf(c.tags().get(j)) < cap(c)) {
                sock = j;
                break;
            }
        }
        Raise r = raising();
        if (r != null && r.age() > 200 && r.sock < cnt && tierOf(c.tags().get(r.sock)) != r.to && r.age() > BURST - 60) raising = r = null;   // the server did not raise it: no burst
        sounds(r);
        float fx = X + FORGE_X, cx = fx + FORGE_W / 2f, top = Y + 30, bottom = Y + H - 6;
        int tier = shownTier(c, sock);
        // the forge: a dark recess, a bed of coals along its foot, embers rising
        fill(g, fx, top, fx + FORGE_W, bottom, SOOT, 1);
        frame(g, fx, top, FORGE_W, bottom - top, 1, SEAM, 1);
        heatGlow(g, fx + 1, bottom - 26, FORGE_W - 2, 25, now, .8f);
        for (int i = 0; i < 24; i++) {
            float x = fx + 3 + i * (FORGE_W - 6) / 24f, fl = .5f + .5f * Mth.sin(now / 300f + i * 1.7f);
            fill(g, x, bottom - 6, x + (FORGE_W - 6) / 24f - 1, bottom - 2, heat(.35f + .45f * fl), 1);
        }
        embers(g, fx + 2, top + 2, FORGE_W - 4, bottom - top - 4, now, 26, 41, 1);
        textC(g, cut(c.name(), (int) FORGE_W - 10), cx, Y + 36, HOT, 1);
        // the anvil, shaken by a blow
        float shake = 0;
        if (r != null) for (int b : BLOWS) if (r.age() >= b && r.age() < b + 90) shake = (hash((int) (now / 16)) - .5f) * 3;
        g.pose().pushPose();
        g.pose().translate(shake, 0, 0);
        float ay = Y + 102;
        halo(g, cx, ay, 34, EMBER, .45f + .2f * pulse(260));
        fill(g, cx - 36, ay, cx + 36, ay + 8, 0x4A4038, 1);
        fill(g, cx - 36, ay, cx + 36, ay + 1, 0x8A7A6C, 1);
        fill(g, cx - 44, ay + 1, cx - 36, ay + 5, 0x4A4038, 1);                                    // the horn
        fill(g, cx - 20, ay + 8, cx + 20, ay + 17, 0x342B25, 1);
        fill(g, cx - 28, ay + 17, cx + 28, ay + 22, 0x4A4038, 1);
        if (r != null) for (int b : BLOWS) strike(g, cx - 36, ay, 72, 8, r.age() - b);
        // the piece, floating over it in its socket's light
        float bob = Mth.sin(now / 500f) * 2;
        halo(g, cx, Y + 74 + bob, 26, TIER_RGB[tier], .3f);
        DelveUi.item(g, c.icon(), cx - 24, Y + 50 + bob, 48);
        if (r != null && r.age() < BURST) hammer(g, cx + 28, Y + 64, r.age());
        g.pose().popPose();
                // the sockets, each an iron setting spilling its tier's light
        int size = slotSize(cnt);
        float sy = 0;
        for (int j = 0; j < cnt; j++) {
            String[] f = c.tags().get(j).split(";", -1);
            int t = shownTier(c, j);
            boolean filled = f[2].equals("1"), on = j == sock;
            float x = slotX(j, cnt);
            sy = slotY(j, cnt);
            boolean hov = over(x, sy, x + size, sy + size + 10);
            halo(g, x + size / 2f, sy + size / 2f, on ? 22 : 14, TIER_RGB[t], on ? .55f + .25f * pulse(200) : .25f);
            fill(g, x, sy, x + size, sy + size, 0x1A1310, 1);
            frame(g, x, sy, size, size, on ? 2 : 1, on ? HOT : hov ? TIER_RGB[t] : 0x5A4A3C, 1);
            int prong = on ? HOT : 0x7A6A5C;                                                      // the setting's four prongs
            fill(g, x, sy, x + 3, sy + 3, prong, 1);
            fill(g, x + size - 3, sy, x + size, sy + 3, prong, 1);
            fill(g, x, sy + size - 3, x + 3, sy + size, prong, 1);
            fill(g, x + size - 3, sy + size - 3, x + size, sy + size, prong, 1);
            icon(g, (filled ? "gem_" : "socket_") + t, x + 3, sy + 3, size - 6);
            small(g, TIER[t], x + size / 2f, sy + size + 3, on ? TIER_RGB[t] : FAINT, 1);
            if (on) fill(g, x + size / 2f, sy - 7, x + size / 2f + 1, sy, HOT, .8f);
            if (r != null && r.sock == j && r.age() >= BURST) burstRing(g, x, sy, size, r);
            if (hov) {
                String gemName = f.length > 4 ? f[4] : "";
                tip = List.of(Component.literal(filled ? (gemName.isEmpty() ? "Gem" : gemName) + " in a " + TIER[t] + " socket" : "Empty " + TIER[t] + " socket"));
            }
            final int idx = j;
            hits.add(new Hit(x, sy, x + size, sy + size + 10, () -> {
                if (ready() && raising() == null) {
                    sock = idx;
                    snd(SoundEvents.UI_STONECUTTER_SELECT_RECIPE, 1.4f, .5f);
                }
            }));
        }
        small(g, tier >= TIER.length - 1 ? "Fits every gem" : "Fits gems up to " + TIER[tier], cx, slotY(cnt - 1, cnt) + size + 13, DIM, 1);
        ladder(g, c, tier, r);
        sparks(g, now);
    }

    /** The sockets' settings under the anvil: one row of up to five (30 across), two rows of up to four for six to eight (26 across), each row centred. */
    private static int slotSize(int n) {
        return n > 5 ? 26 : 30;
    }

    private static int perRow(int n) {
        return n > 5 ? (n + 1) / 2 : n;
    }

    private float slotX(int j, int n) {
        int size = slotSize(n), row = perRow(n), inRow = j < row ? row : n - row, col = j < row ? j : j - row;
        float gap = n > 5 ? 10 : 12, cx = X + FORGE_X + FORGE_W / 2f;
        return cx - (inRow * size + (inRow - 1) * gap) / 2f + col * (size + gap);
    }

    private float slotY(int j, int n) {
        return Y + SOCK_Y + (n > 5 ? (j < perRow(n) ? -6 : 34) : 4);
    }

    /** The socketed pieces the player carries, a column of plates with a pip per socket in its tier's colour. */
    private void rack(GuiGraphics g, int n) {
        icon(g, "armor", X + 10, Y + 31, 12);
        text(g, "Gear", X + 25, Y + 34, DIM, 1);
        for (int k = 0; k < RACK && rackTop + k < n; k++) {
            int i = rackTop + k;
            PickCard c = m.cards().get(i);
            float sx = X + 8, sy = Y + 46 + k * 44;
            boolean hov = over(sx, sy, sx + 50, sy + 40), on = i == sel;
            plate(g, sx, sy, 50, 40, on || hov ? PLATE_HI : PLATE, 1);
            if (on) frame(g, sx, sy, 50, 40, 2, EMBER, 1);
            else if (hov) frame(g, sx, sy, 50, 40, 1, EDGE, 1);
            DelveUi.item(g, c.icon(), sx + 11, sy + 3, 28);
            int cn = c.tags().size();
            float pip = Math.min(7, 44f / Math.max(1, cn));                                    // up to eight pips across the plate
            for (int j = 0; j < cn; j++) fill(g, sx + 25 - cn * pip / 2 + j * pip, sy + 34, sx + 25 - cn * pip / 2 + j * pip + pip - 2, sy + 37, TIER_RGB[tierOf(c.tags().get(j))], 1);
            if (hov) tip = lines(c.icon());
            hits.add(new Hit(sx, sy, sx + 50, sy + 40, () -> {
                if (!ready() || i == sel || raising() != null) return;
                sel = i;
                sock = -1;
            }));
        }
        if (n > RACK) textC(g, (rackTop + 1) + "-" + Math.min(n, rackTop + RACK) + " of " + n, X + 33, Y + H - 14, FAINT, 1);
    }

    /**
     * The tier ladder: a slim rail from Common at the foot to Ancient at the top, a node per tier (its socket icon). The rail is filled in the tiers' colours up to
     * this socket's tier, whose node glows with its name lit; the next tier's name and price stand clear, the ones after are faint. Under it the Raise button (or the lock).
     */
    private void ladder(GuiGraphics g, PickCard c, int tier, @org.jetbrains.annotations.Nullable Raise r) {
        long now = Util.getMillis();
        float lx = X + LADDER_X, lw = LADDER_W, rail = lx + 10, foot = Y + 192, step = 26;
        boolean locked = !c.note().isEmpty();
        text(g, "Tier", lx, Y + 34, DIM, 1);
        String[] f = c.tags().get(sock).split(";", -1);
        int flat = Integer.parseInt(f[0]), price = Integer.parseInt(f[3]);
        int wallet = shownWallet(r);
        float fill = tier;                                                                      // how far up the rail is lit, rising through the burst
        if (r != null && r.sock == sock && r.age() >= BURST) fill = r.from + clamp01((r.age() - BURST) / 300f) * (r.to - r.from);
        fill(g, rail - 1, foot - (TIER.length - 1) * step, rail + 1, foot, SEAM, .7f);          // the bare rail
        for (int i = 0; i < TIER.length - 1; i++) {                                            // lit up to the tier reached
            float k = clamp01(fill - i);
            if (k > 0) fill(g, rail - 1, foot - i * step - k * step, rail + 1, foot - i * step, TIER_RGB[Math.min(TIER.length - 1, i + 1)], .9f);
        }
        int cap = cap(c);
        if (cap < TIER.length - 1) fill(g, rail - 6, foot - cap * step - step / 2f, rail + 6, foot - cap * step - step / 2f + 1, FAINT, 1);   // the piece's ceiling
        for (int i = 0; i < TIER.length; i++) {
            float y = foot - i * step;
            boolean cur = i == tier, next = i == tier + 1 && i <= cap, reached = i <= tier, over = i > cap;
            if (cur) {
                fill(g, lx, y - 10, lx + lw, y + 10, TIER_RGB[i], .10f);
                halo(g, rail, y, 12, TIER_RGB[i], .5f + .2f * pulse(240));
            }
            fill(g, rail - 5, y - 5, rail + 5, y + 5, 0x1A1310, 1);                                // the node's setting
            frame(g, rail - 5, y - 5, 10, 10, 1, reached ? TIER_RGB[i] : next && !locked ? lerp(SEAM, HOT, .4f + .4f * pulse(220)) : SEAM, reached ? .9f : 1);
            icon(g, "socket_" + i, rail - 4, y - 4, 8, reached || next ? 1f : over ? .15f : .35f);
            if (cur) {
                text(g, TIER[i], lx + 20, y - 4, TIER_RGB[i], 1);
            } else if (next && !locked) {
                small(g, TIER[i], lx + 20, y - 6, ASH, 0);
                int cost = price(c, i);
                icon(g, "ashes", lx + 20, y + 1, 7);
                small(g, String.valueOf(cost), lx + 29, y + 2, wallet >= cost ? ASH : BAD, 0);
            } else {
                small(g, TIER[i], lx + 20, y - 3, reached ? lerp(TIER_RGB[i], FAINT, .4f) : over ? 0x3A2E26 : 0x5A4A3C, 0);
                if (over) icon(g, "lock", lx + lw - 10, y - 4, 8, .5f);                              // past this piece's rarity
                else if (!reached) small(g, String.valueOf(price(c, i)), lx + lw - 2, y - 3, 0x4A3C30, 2);
            }
        }
        boolean maxed = tier >= cap, can = !locked && !maxed && m.wallet() >= price && r == null;
        float by = Y + H - 30, bh = 24;
        if (locked) {
            fill(g, lx, by, lx + lw, by + bh, 0x1A1310, 1);
            frame(g, lx, by, lw, bh, 1, SEAM, 1);
            icon(g, "lock", lx + 5, by + 4, 16);
            String[] b = c.note().split("/");
            small(g, c.note() + " bosses", lx + 24, by + 5, BAD, 0);
            float k = b.length == 2 ? Mth.clamp(Integer.parseInt(b[0]) / Math.max(1f, Integer.parseInt(b[1])), 0, 1) : 0;
            fill(g, lx + 24, by + 15, lx + 78, by + 17, SEAM, 1);
            fill(g, lx + 24, by + 15, lx + 24 + 54 * k, by + 17, BAD, 1);
        } else {
            boolean hov = can && over(lx, by, lx + lw, by + bh);
            if (can) glow(g, lx, by, lw, bh, EMBER, (.5f + .25f * pulse(180)) * (hov ? 1.2f : .7f));
            fill(g, lx, by, lx + lw, by + bh, can ? (hov ? 0xE0701F : 0xA83C0E) : 0x1A1310, 1);
            fill(g, lx, by, lx + lw, by + 1, can ? 0xFFB070 : SEAM, can ? .8f : 1);                   // a lit top edge, no heavy frame
            fill(g, lx, by + bh - 1, lx + lw, by + bh, 0x000000, .5f);
            icon(g, "hammer", lx + 6, by + 4, 16, can ? 1f : .4f);
            text(g, maxed ? "Max" : "Raise", lx + 26, by + 4, can ? HOT : FAINT, 1);
            if (!maxed) {
                icon(g, "ashes", lx + 26, by + 14, 7, can ? 1f : .5f);
                small(g, String.valueOf(price), lx + 35, by + 15, can ? HOT : m.wallet() < price ? BAD : FAINT, 0);
            }
        }
        hits.add(new Hit(lx, by, lx + lw, by + bh, () -> {
            if (raising() != null) return;
            if (maxed || locked || m.wallet() < price) {
                if (ready()) snd(SoundEvents.VILLAGER_NO, 1f, .6f);
            } else if (ready()) {
                raising = new Raise(sel, sock, tier, tier + 1, Util.getMillis(), m.wallet());
                played = -1;
                send(flat, SoundEvents.UI_BUTTON_CLICK.get(), .5f);
            }
        }));
    }

    /** The highest tier this piece's sockets may reach, by its rarity (Artifact: Rare, Heirloom: Mythic, Esoteric: Ancient; carried in every socket's tag). */
    private static int cap(PickCard c) {
        String[] f = c.tags().isEmpty() ? new String[0] : c.tags().get(0).split(";", -1);
        return f.length > 6 ? Integer.parseInt(f[6]) : TIER.length - 1;
    }

    /** Ashes to raise a socket to tier {@code i} (the server's {@code socket_prices}, carried in every socket's tag). */
    private static int price(PickCard c, int i) {
        String[] f = c.tags().isEmpty() ? new String[0] : c.tags().get(0).split(";", -1);
        if (f.length > 5) {
            String[] p = f[5].split(",");
            if (i >= 1 && i <= p.length) return Integer.parseInt(p[i - 1]);
        }
        return 0;
    }

    /** The Ashes shown: during a raise they count down from what the player had to what is left, once the hammer has fallen. */
    private int shownWallet(@org.jetbrains.annotations.Nullable Raise r) {
        if (r == null) return m.wallet();
        float k = clamp01((r.age() - BLOWS[0]) / (float) (BURST - BLOWS[0]));
        int left = r.wallet - price(m.cards().get(Math.max(0, Math.min(m.cards().size() - 1, sel))), r.to);
        return Math.round(r.wallet + (left - r.wallet) * k);
    }

    /** The smith's hammer: raised, then brought down on each blow. */
    private static void hammer(GuiGraphics g, float x, float y, long age) {
        float swing = -1.2f;
        for (int b : BLOWS) {
            long d = age - (b - 120);
            if (d >= 0 && d < 250) swing = d < 120 ? -1.2f + 1.5f * (d / 120f) * (d / 120f) : .3f - 1.5f * ((d - 120) / 130f);
        }
        g.pose().pushPose();
        g.pose().translate(x, y, 0);
        g.pose().mulPose(com.mojang.math.Axis.ZP.rotation(swing));
        icon(g, "hammer", -4, -16, 20);
        g.pose().popPose();
    }

    /** The burst: a white flash over the socket, a ring opening in the new tier's colour, the tier's name rising off it. */
    private void burstRing(GuiGraphics g, float x, float y, int size, Raise r) {
        float k = clamp01((r.age() - BURST) / (float) (RAISE_END - BURST)), cx = x + size / 2f, cy = y + size / 2f;
        int rgb = TIER_RGB[r.to];
        if (k < .25f) fill(g, x, y, x + size, y + size, 0xFFFFFF, .9f * (1 - k * 4));
        float rad = 6 + k * 34;
        for (int i = 0; i < 48; i++) {
            float a = i / 48f * Mth.TWO_PI;
            fill(g, cx + Mth.cos(a) * rad, cy + Mth.sin(a) * rad, cx + Mth.cos(a) * rad + 1.5f, cy + Mth.sin(a) * rad + 1.5f, rgb, 1 - k);
        }
        big(g, TIER[r.to], cx - font.width(TIER[r.to]) * .625f, y - 16 - k * 14, 1.25f, rgb, 1 - k * k);
    }

    /** The raise's sounds and sparks, each once, as their moment passes. */
    private void sounds(@org.jetbrains.annotations.Nullable Raise r) {
        if (r == null) return;
        long age = r.age();
        float cx = X + FORGE_X + FORGE_W / 2f;
        for (int b : BLOWS)
            if (played < b && age >= b) {
                snd(SoundEvents.ANVIL_LAND, 1.1f + .1f * b / 620f, .35f);
                burst(cx, Y + 102, HOT, 14);
            }
        if (played < BURST && age >= BURST) {
            snd(SoundEvents.AMETHYST_CLUSTER_BREAK, .7f + .12f * r.to, 1f);
            snd(SoundEvents.AMETHYST_BLOCK_CHIME, .6f + .15f * r.to, 1f);
            if (r.to >= 4) snd(SoundEvents.PLAYER_LEVELUP, 1.2f, .35f);
            int n = m.cards().get(Math.max(0, Math.min(m.cards().size() - 1, sel))).tags().size(), size = slotSize(n);
            burst(slotX(r.sock, n) + size / 2f, slotY(r.sock, n) + size / 2f, TIER_RGB[r.to], 30);
        }
        played = age;
    }
}
