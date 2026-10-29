package com.groid.cinematics.board.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.board.BoardFeed;
import com.groid.cinematics.core.net.CineNetwork;
import com.groid.cinematics.solo.client.SoloHud;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexSorting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;
import net.minecraftforge.event.TickEvent;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

import java.util.List;

import static com.groid.cinematics.board.client.ForgeFx.*;

/**
 * The face of the board the champion's forge raises: drawn with the same GUI fills and font as the Hall of Champions into a texture of its
 * own, once a frame while a forge is in view (before the level is drawn), then laid on the board by {@code BulletinRenderer}. A 9:5 page of
 * sooty iron with molten cracks in it, in a riveted bezel. On the left an arched alcove glowing with heat, where the champion stands on their
 * dais (the dais and the champion are 3D, in front of the page); on the right their name hot off the anvil, their reign, the score in a
 * plate of its own, their records, solos, kills and first blood on one strip, then the three chasing them with how far behind each is, and
 * along the foot a channel of the newest records ({@link BoardFeed}). Every number has a column of its own and every name is shrunk or cut
 * to its box, so nothing overlaps. A new record anywhere flashes it white-hot.
 */
public final class ProjectorHolo {
    public static final int W = 288, H = 160, SCALE = 4;
    /** Where the champion stands, as fractions of the page: the alcove's centre, and the top of the dais. */
    public static final float CHAMP_U = 0.177f, FLOOR_V = 0.80f;
    /** The alcove, in page pixels: its left and right walls. */
    public static final int NICHE_X0 = 12, NICHE_X1 = 90;
    public static final ResourceLocation TEXTURE = new ResourceLocation(GroidCinematics.MOD_ID, "dynamic/projector_screen");
    private static final int X = 100, R = W - 10, BEZEL = 5, TICK_Y = 138;
    private static final int[] MEDAL = {0xFFD24A, 0xD6DDE4, 0xD08A4A, 0x9A8A80};
    private static RenderTarget target;
    private static long wanted = -1, flashed = -1;

    private ProjectorHolo() {}

    /** A forge was drawn this frame: keep the board fresh. */
    public static void want() {
        wanted = Util.getMillis();
    }

    /** A new record: every board flashes white-hot. */
    public static void flash() {
        flashed = Util.getMillis();
    }

    public static void renderTick(TickEvent.RenderTickEvent e) {
        if (e.phase != TickEvent.Phase.START || Util.getMillis() - wanted > 1000) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        if (target == null) {
            target = new TextureTarget(W * SCALE, H * SCALE, true, Minecraft.ON_OSX);
            target.setFilterMode(GL11.GL_NEAREST);
            mc.getTextureManager().register(TEXTURE, new Texture());
        }
        target.setClearColor(0, 0, 0, 1);
        target.clear(Minecraft.ON_OSX);
        target.bindWrite(true);
        Matrix4f proj = RenderSystem.getProjectionMatrix();
        VertexSorting sort = RenderSystem.getVertexSorting();
        RenderSystem.setProjectionMatrix(new Matrix4f().setOrtho(0, W, H, 0, 1000, 21000), VertexSorting.ORTHOGRAPHIC_Z);
        PoseStack mv = RenderSystem.getModelViewStack();
        mv.pushPose();
        mv.setIdentity();
        mv.translate(0, 0, -11000);
        RenderSystem.applyModelViewMatrix();
        GuiGraphics g = new GuiGraphics(mc, mc.renderBuffers().bufferSource());
        offscreen = true;
        try {
            draw(g, Util.getMillis());
            g.flush();
        } finally {
            offscreen = false;
        }
        mv.popPose();
        RenderSystem.applyModelViewMatrix();
        RenderSystem.setProjectionMatrix(proj, sort);
        mc.getMainRenderTarget().bindWrite(true);
    }

    private static void draw(GuiGraphics g, long now) {
        float clock = now / 50f;
        CineNetwork.Standing ch = BoardClient.champion();
        // the iron: soot, scale, molten cracks, heat from below, embers; then the bezel over its edge
        fill(g, 0, 0, W, H, SOOT, 1);                                                                   // opaque: nothing behind shows through
        scale(g, BEZEL, BEZEL, W - 2 * BEZEL, H - 2 * BEZEL, 211, 1);
        cracks(g, X - 4, BEZEL + 1, R - X + 8, H - 2 * BEZEL - 2, now, 4, 977, .35f);
        heatGlow(g, BEZEL, H * .45f, W - 2 * BEZEL, H * .55f - BEZEL, now, .8f);
        niche(g, now, ch != null);
        embers(g, BEZEL + 2, BEZEL + 2, W - 2 * BEZEL - 4, H - 2 * BEZEL - 4, now, 46, 401, .85f);
        bezel(g, 0, 0, W, H, BEZEL, now, 1);
        if (ch == null) {
            shimmer(g, "♛ CHAMPION", X, 14, EMBER, HOT, clock, 1);
            fit(g, "Unclaimed", X, 28, R - X, 2.5f, FAINT, false, clock);
            text(g, "Hold a boss record to take the crown", X, 54, DIM, 1);
            ticker(g, now);
            flash(g, now);
            return;
        }
        // the header and the name, the score in its plate apart
        shimmer(g, "♛ CHAMPION", X, 11, EMBER, HOT, clock, 1);
        int bw = 58, bx = R - bw;
        fit(g, ch.name(), X, 22, bx - X - 6, 2f, 0, true, clock);
        long since = crowned(ch);
        if (since > 0) {
            text(g, "REIGN", X, 41, DIM, 1);
            text(g, days(since), X + font().width("REIGN ") + 2, 41, ASH, 1);
        }
        plate(g, bx, 8, bw, 37, PLATE_HI, 1);
        heatGlow(g, bx + 1, 9, bw - 2, 35, now, 1.4f);
        small(g, "SCORE", bx + bw / 2f, 12, DIM, true);
        String sc = String.valueOf(ch.score());
        float sk = Math.min(2.25f, (bw - 10f) / font().width(sc));
        molten(g, sc, bx + bw / 2f - font().width(sc) * sk / 2, 41 - 8 * sk, sk, clock, .35f, 1);
        rule(g, X, 50, R);
        // four numbers on one strip, seams between them
        Object[][] cells = {{"RECORDS", ch.records(), -1}, {"SOLOS", ch.solos(), ASH}, {"KILLS", ch.kills(), ASH}, {"FIRST BLOOD", ch.firsts(), 0xFF6A4A}};
        float cw = (R - X) / 4f;
        for (int i = 0; i < cells.length; i++) {
            float cx = X + i * cw, mid = cx + cw / 2;
            if (i > 0) {
                fill(g, cx, 56, cx + 1, 82, 0x000000, .6f);
                fill(g, cx + 1, 56, cx + 2, 82, SEAM, .7f);
            }
            String v = String.valueOf(cells[i][1]);
            float vk = Math.min(1.75f, (cw - 8) / font().width(v));
            int col = (Integer) cells[i][2];
            if (col < 0) molten(g, v, mid - font().width(v) * vk / 2, 58, vk, clock + i * 7, .3f, 1);
            else big(g, v, mid - font().width(v) * vk / 2, 58, vk, col, 1);
            small(g, (String) cells[i][0], mid, 75, DIM, true);
        }
        rule(g, X, 86, R);
        // the three chasing them: rank, face, name | score | behind
        small(g, "CHASING", X, 90, DIM, false);
        List<CineNetwork.Standing> st = BoardClient.data().standings();
        int scoreR = R - 30, gapR = R - 3;
        for (int i = 1; i < Math.min(4, st.size()); i++) {
            var p = st.get(i);
            if (p.score() <= 0) break;
            int ry = 97 + (i - 1) * 13, medal = MEDAL[i];
            plate(g, X, ry, R - X, 12, PLATE, 1);
            fill(g, X, ry, X + 2, ry + 12, medal, 1);
            text(g, String.valueOf(i + 1), X + 5, ry + 2, medal, 1);
            net.minecraft.client.gui.components.PlayerFaceRenderer.draw(g, SoloHud.skin(p.id(), p.name()), X + 14, ry + 2, 8);
            String s = String.valueOf(p.score()), gap = "-" + (ch.score() - p.score());
            text(g, cut(p.name(), scoreR - font().width(s) - 8 - (X + 25)), X + 25, ry + 2, lerp(medal, ASH, .45f), 1);
            textR(g, s, scoreR, ry + 2, ASH, 1);
            textR(g, gap, gapR, ry + 2, heat(.6f), 1);
        }
        ticker(g, now);
        flash(g, now);
    }

    /**
     * The alcove the champion stands in: an arch let into the iron, darker than it, its far wall glowing with the forge's heat, lit on its
     * lower lip, the crown hung at its top when there is a champion.
     */
    private static void niche(GuiGraphics g, long now, boolean crowned) {
        int top = BEZEL + 5, floor = Math.round(H * FLOOR_V), r = (NICHE_X1 - NICHE_X0) / 2, cx = NICHE_X0 + r;
        for (int y = top; y < floor; y++) {
            float dy = top + r - y, half = dy <= 0 ? r : (float) Math.sqrt(Math.max(0, r * r - dy * dy));
            float d = (y - top) / (float) (floor - top);
            fill(g, cx - half, y, cx + half, y + 1, lerp(0x050302, 0x2A0E06, d * d), .95f);           // darker at the top, hotter down by the coals
            fill(g, cx - half, y, cx - half + 1, y + 1, 0x000000, .7f);                               // its walls: the left in shadow,
            fill(g, cx + half - 1, y, cx + half, y + 1, 0x6E4A36, .6f);                               // the right catching the glow
        }
        float breathe = .8f + .2f * Mth.sin(now / 1300f);
        halo(g, cx, floor - 30, 34, EMBER, .5f * breathe);
        halo(g, cx, floor - 6, 26, 0xFFB347, .45f * breathe);
        embers(g, cx - r + 3, top + r / 2f, 2 * r - 6, floor - top - r / 2f, now, 18, 733, 1);
        if (crowned) {
            String crown = "♛";
            molten(g, crown, cx - font().width(crown) * .75f, top + 3, 1.5f, now / 50f, .2f, 1);
        }
    }

    /** A forged rule: a dark groove, lit under, a rivet at each end. */
    private static void rule(GuiGraphics g, float x0, float y, float x1) {
        fill(g, x0, y, x1, y + 1, 0x000000, .7f);
        fill(g, x0, y + 1, x1, y + 2, SEAM, .8f);
        rivet(g, x0 - 1, y - 1, 1);
        rivet(g, x1 - 2, y - 1, 1);
    }

    /** Small capitals for labels, three quarters of the font's size; centred on {@code x} or starting there. */
    private static void small(GuiGraphics g, String s, float x, float y, int col, boolean centred) {
        g.pose().pushPose();
        g.pose().translate(centred ? x - font().width(s) * .375f : x, y, 0);
        g.pose().scale(.75f, .75f, 1);
        text(g, s, 0, 0, col, 1);
        g.pose().popPose();
    }

    /** {@code s} at up to {@code max} times size, shrunk to fit {@code w}; hot off the anvil (the champion's name) or plain {@code col}. */
    private static void fit(GuiGraphics g, String s, float x, float y, int w, float max, int col, boolean champ, float clock) {
        float k = Math.min(max, w / (float) Math.max(1, font().width(s)));
        if (k < 1) {
            s = cut(s, w);
            k = 1;
        }
        if (champ) molten(g, s, x, y + (max - k) * 4, k, clock, .55f, 1);
        else big(g, s, x, y + (max - k) * 4, k, col, 1);
    }

    /** The newest records, first kills and crowns, flowing right to left along a channel at the foot, letters cut clean at its ends. */
    private static void ticker(GuiGraphics g, long now) {
        int x0 = X - 2, x1 = R + 2, y0 = TICK_Y, y1 = TICK_Y + 14;
        fill(g, x0, y0, x1, y1, 0x070403, 1);
        fill(g, x0, y0, x1, y0 + 1, 0x000000, 1);
        fill(g, x0, y1 - 1, x1, y1, SEAM, 1);
        fill(g, x0 + 1, y1 - 3, x1 - 1, y1 - 1, EMBER, .25f + .1f * Mth.sin(now / 500f));            // molten metal along the channel's floor
        List<BoardFeed.Event> feed = BoardClient.data().feed();
        if (feed.isEmpty()) {
            text(g, "No records yet", x0 + 4, y0 + 3, FAINT, 1);
            return;
        }
        List<String> parts = new java.util.ArrayList<>();                                              // each entry in its colour: a record gold,
        List<Integer> cols = new java.util.ArrayList<>();                                              // first blood red, a new champion white-hot
        for (int i = 0; i < Math.min(8, feed.size()); i++) {
            var e = feed.get(i);
            parts.add(switch (e.kind()) {
                case BoardFeed.FIRST -> e.who() + "  " + name(e.boss());
                case BoardFeed.CHAMPION -> "♛ " + e.who();
                default -> e.who() + "  " + name(e.boss()) + "  " + clock(e.ms());
            });
            cols.add(e.kind() == BoardFeed.FIRST ? 0xFF5A4A : e.kind() == BoardFeed.CHAMPION ? HOT : 0xFFC24A);
        }
        String gap = "   •   ";
        int lw = 0, span = x1 - x0;
        for (String p : parts) lw += font().width(p + gap);
        float x = x0 + span - (now / 28f) % (lw + span);
        for (int i = 0; i < parts.size(); i++) {
            String s = parts.get(i) + gap;
            for (int c = 0; c < s.length(); c++) {
                String one = String.valueOf(s.charAt(c));
                int cw = font().width(one);
                float edge = Math.min(x - x0 - 2, x1 - 2 - cw - x);
                if (edge >= 0) text(g, one, x, y0 + 3, c >= parts.get(i).length() ? FAINT : cols.get(i), clamp01(edge / 10f));
                x += cw;
            }
        }
    }

    private static void flash(GuiGraphics g, long now) {
        float t = (now - flashed) / 1600f;
        if (flashed < 0 || t > 1) return;
        fill(g, 0, 0, W, H, HOT, .45f * (1 - t) * (1 - t));
        frame(g, BEZEL, BEZEL, W - 2 * BEZEL, H - 2 * BEZEL, 2, 0xFFFFFF, 1 - t);
    }

    /** When the champion took the crown, from the feed, or -1. */
    private static long crowned(CineNetwork.Standing ch) {
        for (var e : BoardClient.data().feed()) if (e.kind() == BoardFeed.CHAMPION) return e.id().equals(ch.id()) ? e.at() : -1;
        return -1;
    }

    private static String days(long since) {
        long d = (System.currentTimeMillis() - since) / 86_400_000L;
        return d < 1 ? "TODAY" : d + (d == 1 ? " DAY" : " DAYS");
    }

    static String name(String boss) {
        for (var b : BoardClient.data().bosses()) if (b.boss().equals(boss)) return b.name();
        return boss;
    }

    static String clock(long ms) {
        return ms < 0 || ms == Long.MAX_VALUE ? "-" : ms / 60000 + ":" + String.format("%02d", ms / 1000 % 60);
    }

    /** The target's colour buffer as a texture the level's render types can bind by name. */
    private static final class Texture extends AbstractTexture {
        @Override
        public void load(ResourceManager rm) {}

        @Override
        public int getId() {
            return target == null ? 0 : target.getColorTextureId();
        }

        @Override
        public void releaseId() {}
    }
}
