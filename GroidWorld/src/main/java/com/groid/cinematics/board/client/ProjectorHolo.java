package com.groid.cinematics.board.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.board.BoardFeed;
import com.groid.cinematics.boss.BossRules;
import com.groid.cinematics.core.net.CineNetwork;
import com.groid.cinematics.solo.SoloBoard;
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

import static com.groid.cinematics.board.client.SpaceFx.*;

/**
 * The screen a projector throws in the world: drawn with the same GUI fills and font as the opened projector into a texture of its own, once a
 * frame while a projector is in view (before the level is drawn), then laid on a quad by {@code BulletinRenderer}. A 9:5 page, opaque: the
 * left 30% is left clear for the champion, who stands in it; on the right their name, score and four numbers, then the three chasing them
 * with how far behind each is; along the foot a ticker of the newest records ({@link BoardFeed}). Every number has a column of its own and
 * every name is shrunk or cut to its box, so nothing overlaps. A new record anywhere flashes it gold.
 */
public final class ProjectorHolo {
    public static final int W = 288, H = 160, SCALE = 4;
    /** Where the champion stands, as fractions of the page: the left column's centre, and the floor of light above the ticker. */
    public static final float CHAMP_U = 0.155f, FLOOR_V = 0.83f;
    public static final ResourceLocation TEXTURE = new ResourceLocation(GroidCinematics.MOD_ID, "dynamic/projector_screen");
    private static final int X = 96, R = W - 8, TICK_Y = 141;
    private static RenderTarget target;
    private static long wanted = -1, flashed = -1;

    private ProjectorHolo() {}

    /** A projector was drawn this frame: keep the screen fresh. */
    public static void want() {
        wanted = Util.getMillis();
    }

    /** A new record: every screen flashes gold. */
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
        var font = font();
        CineNetwork.Standing ch = BoardClient.champion();
        fill(g, 0, 0, W, H, 0x0B0918, 1);                                                               // opaque: nothing behind shows through
        nebula(g, 2, 2, W - 4, H - 4, now, .6f, 41);
        stars(g, 2, 2, W - 4, H - 4, now, 110, 977, .8f, 4);
        glow(g, 3, 3, W - 6, H - 6, VIOLET, .75f + .25f * Mth.sin(now / 2800f * Mth.TWO_PI));
        frame(g, 3, 3, W - 6, H - 6, 1, FRAME, 1);
        sheen(g, 3, 3, W - 6, H - 6, SHEEN, (now / 5000f) % 1, .6f);
        int floor = Math.round(H * FLOOR_V);
        for (int k = 0; k < 6; k++) fill(g, 12 + k * 3, floor - k, 84 - k * 3, floor + 1 - k, 0xFFC21E, .06f + k * .035f);   // the floor of light the champion stands on
        if (ch == null) {
            shimmer(g, "CHAMPION", X, 14, 0xC9B8FF, 0xFFFFFF, clock, 1);
            fit(g, "Unclaimed", X, 28, R - X, 2.5f, 0x8F86B8, false, clock);
            text(g, "Solo a boss faster than anyone to take the crown.", X, 56, 0xC9B8FF, 1);
            ticker(g, now);
            flash(g, now);
            return;
        }
        // name and score, apart
        long since = crowned(ch);
        shimmer(g, since > 0 ? "♛ CHAMPION · " + days(now, since) : "♛ CHAMPION", X, 9, 0xFFC21E, 0xFFF3C0, clock, 1);
        String sc = String.valueOf(ch.score());
        float sk = Math.min(2.5f, 40f / font.width(sc));
        int bw = 52, bx = R - bw;
        fill(g, bx, 7, R, 39, 0x2A1D08, .9f);
        frame(g, bx, 7, bw, 32, 1, 0xC27C00, 1);
        text(g, "SCORE", bx + 4, 10, 0xC9A050, 1);
        g.pose().pushPose();
        g.pose().translate(R - 4 - font.width(sc) * sk, 37 - 8 * sk, 0);
        g.pose().scale(sk, sk, 1);
        shimmer(g, sc, 0, 0, 0xFFC21E, 0xFFFBE0, clock * 1.3f, 1);
        g.pose().popPose();
        fit(g, ch.name(), X - 1, 20, bx - X - 6, 2f, 0, true, clock);
        // four numbers, a box each
        Object[][] cells = {{"Records", ch.records(), 0xFFD24A}, {"Solos", ch.solos(), 0xFFFFFF}, {"Kills", ch.kills(), 0xFFFFFF}, {"First blood", ch.firsts(), 0xFF8A8A}};
        int cw = (R - X - 9) / 4;
        for (int i = 0; i < cells.length; i++) {
            int cx = X + i * (cw + 3), cy = 44;
            fill(g, cx, cy, cx + cw, cy + 22, 0x140F2C, 1);
            frame(g, cx, cy, cw, 22, 1, 0x3A2F78, 1);
            g.pose().pushPose();                                                                        // the label small, so it never runs into the number
            g.pose().translate(cx + 3, cy + 2, 0);
            g.pose().scale(.75f, .75f, 1);
            text(g, cut((String) cells[i][0], Math.round((cw - 6) / .75f)), 0, 0, 0x8F86B8, 1);
            g.pose().popPose();
            String v = String.valueOf(cells[i][1]);
            float vk = Math.min(1.5f, (cw - 6f) / font.width(v));
            g.pose().pushPose();
            g.pose().translate(cx + cw - 3 - font.width(v) * vk, cy + 20 - 8 * vk, 0);
            g.pose().scale(vk, vk, 1);
            text(g, v, 0, 0, (Integer) cells[i][2], 1);
            g.pose().popPose();
        }
        // the three chasing them: rank, face, name | score | behind
        text(g, "CHASING", X, 71, 0x8F86B8, 1);
        List<CineNetwork.Standing> st = BoardClient.data().standings();
        int rw = R - X, scoreR = X + rw - 34, gapR = X + rw - 3;
        for (int i = 1; i < Math.min(4, st.size()); i++) {
            var p = st.get(i);
            if (p.score() <= 0) break;
            int ry = 81 + (i - 1) * 16;
            g.pose().pushPose();
            g.pose().translate(X - 2, 0, 0);
            SoloHud.rankRow(g, font, i, ry, rw + 2, 14, clock, SoloHud.skin(p.id(), p.name()));
            g.pose().popPose();
            String s = String.valueOf(p.score()), gap = "-" + (ch.score() - p.score());
            SoloHud.rankText(g, font, cut(p.name(), scoreR - font.width(s) - 6 - (X + 26), i), X + 26, ry + 3, i, clock + i * 9, true, 0xDDDDDD);
            textR(g, s, scoreR, ry + 3, i == 1 ? 0xC7D1DD : i == 2 ? 0xD08A4A : 0xBBBBBB, 1);
            textR(g, gap, gapR, ry + 3, 0xFF6E8A, 1);
        }
        ticker(g, now);
        float band = 30, top = -band + (now / 3200f % 1) * (H + band);                              // a scan band rolling down
        for (int k = 0; k < band; k += 2) fill(g, 4, Math.max(4, top + k), W - 4, Math.min(H - 4, Math.max(4, top + k + 2)), 0xA08CFF, .06f * Mth.sin(k / band * Mth.PI));
        flash(g, now);
    }

    /** {@code s} at up to {@code max} times size, shrunk to fit {@code w}; in the champion's gold ripple or plain {@code col}. */
    private static void fit(GuiGraphics g, String s, float x, float y, int w, float max, int col, boolean champ, float clock) {
        var font = font();
        int sw = font.width(s) + (champ ? s.length() : 0);                                            // the champion's name is drawn bold
        float k = Math.min(max, w / (float) Math.max(1, sw));
        if (k < 1) {
            s = cut(s, w, champ ? 0 : 3);
            k = 1;
        }
        g.pose().pushPose();
        g.pose().translate(x, y + (max - k) * 4, 0);
        g.pose().scale(k, k, 1);
        if (champ) SoloHud.rankText(g, font, s, 0, 0, 0, clock, true, 0);
        else text(g, s, 0, 0, col, 1);
        g.pose().popPose();
    }

    /** The newest records, first kills and crowns, rolling right to left along the foot. */
    private static void ticker(GuiGraphics g, long now) {
        var font = font();
        fill(g, 8, TICK_Y - 3, W - 8, TICK_Y - 2, 0x3A2F78, 1);
        List<BoardFeed.Event> feed = BoardClient.data().feed();
        if (feed.isEmpty()) {
            text(g, "No records yet. Solo a boss to set the first.", 10, TICK_Y + 2, 0x8F86B8, 1);
            return;
        }
        StringBuilder sb = new StringBuilder();
        List<int[]> spans = new java.util.ArrayList<>();                                               // {start, end, colour} of each tag
        for (int i = 0; i < Math.min(8, feed.size()); i++) {
            var e = feed.get(i);
            String tag = switch (e.kind()) { case BoardFeed.FIRST -> "FIRST BLOOD"; case BoardFeed.CHAMPION -> "♛ NEW CHAMPION"; default -> "NEW RECORD"; };
            int col = e.kind() == BoardFeed.FIRST ? 0xFF6E8A : 0xFFC21E;
            spans.add(new int[]{sb.length(), sb.length() + tag.length(), col});
            sb.append(tag).append("  ").append(e.who());
            if (e.kind() == BoardFeed.RECORD) sb.append(" · ").append(name(e.boss())).append(" · ").append(clock(e.ms())).append(e.from().isEmpty() ? "" : " (took it from " + e.from() + ")");
            else if (e.kind() == BoardFeed.FIRST) sb.append(" · ").append(name(e.boss()));
            else if (!e.from().isEmpty()) sb.append(" took the crown from ").append(e.from());
            sb.append("      ");
        }
        String line = sb.toString();
        int lw = font.width(line), span = W - 16;
        float x = 8 + span - (now / 28f) % (lw + span);
        int at = 0;
        for (int[] sp : spans) {                                                                        // plain text, then the coloured tag, in turn
            if (sp[0] > at) {
                text(g, line.substring(at, sp[0]), x, TICK_Y + 2, 0xC9B8FF, 1);
                x += font.width(line.substring(at, sp[0]));
            }
            String tag = line.substring(sp[0], sp[1]);
            text(g, tag, x, TICK_Y + 2, sp[2], 1);
            x += font.width(tag);
            at = sp[1];
        }
        text(g, line.substring(at), x, TICK_Y + 2, 0xC9B8FF, 1);
        fill(g, 0, TICK_Y - 1, 8, TICK_Y + 12, 0x0B0918, 1);                                          // the ticker's ends, cut clean
        fill(g, W - 8, TICK_Y - 1, W, TICK_Y + 12, 0x0B0918, 1);
        fill(g, 3, TICK_Y - 1, 4, TICK_Y + 12, FRAME, 1);
        fill(g, W - 4, TICK_Y - 1, W - 3, TICK_Y + 12, FRAME, 1);
    }

    private static void flash(GuiGraphics g, long now) {
        float t = (now - flashed) / 1600f;
        if (flashed < 0 || t > 1) return;
        fill(g, 0, 0, W, H, 0xFFC21E, .45f * (1 - t) * (1 - t));
        frame(g, 3, 3, W - 6, H - 6, 2, 0xFFE27A, 1 - t);
    }

    /** When the champion took the crown, from the feed, or -1. */
    private static long crowned(CineNetwork.Standing ch) {
        for (var e : BoardClient.data().feed()) if (e.kind() == BoardFeed.CHAMPION) return e.id().equals(ch.id()) ? e.at() : -1;
        return -1;
    }

    private static String days(long now, long since) {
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
