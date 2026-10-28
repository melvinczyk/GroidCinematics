package com.groid.cinematics.board.client;

import com.groid.cinematics.GroidCinematics;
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

import static com.groid.cinematics.board.client.SpaceFx.*;

/**
 * The screen a projector throws in the world: drawn with the same GUI fills and font as the opened projector into a texture of its own, once a
 * frame while a projector is in view (before the level is drawn), then laid on a quad by {@code BulletinRenderer}. The champion's name and
 * score, four numbers and the three chasing them, on a space panel; the left third is left clear for the champion, who stands in it.
 */
public final class ProjectorHolo {
    public static final int W = 240, H = 136, SCALE = 4;
    public static final ResourceLocation TEXTURE = new ResourceLocation(GroidCinematics.MOD_ID, "dynamic/projector_screen");
    private static RenderTarget target;
    private static long wanted = -1;

    private ProjectorHolo() {}

    /** A projector was drawn this frame: keep the screen fresh. */
    public static void want() {
        wanted = Util.getMillis();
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
        target.setClearColor(0, 0, 0, 0);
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
        fill(g, 1, 1, W - 1, H - 1, 0x0B0918, .82f);
        nebula(g, 2, 2, W - 4, H - 4, now, .6f, 41);
        stars(g, 2, 2, W - 4, H - 4, now, 90, 977, .8f, 4);
        glow(g, 4, 4, W - 8, H - 8, VIOLET, .75f + .25f * Mth.sin(now / 2800f * Mth.TWO_PI));
        frame(g, 4, 4, W - 8, H - 8, 1, FRAME, 1);
        sheen(g, 4, 4, W - 8, H - 8, SHEEN, (now / 5000f) % 1, .6f);
        for (int k = 0; k < 6; k++) fill(g, 14 + k * 2, 112 - k, 64 - k * 2, 113 - k, VIOLET, .08f + k * .03f);   // the floor of light the champion stands on
        int x = 82;
        if (ch == null) {
            shimmer(g, "Champion", x, 12, 0xC9B8FF, 0xFFFFFF, clock, 1);
            big(g, "Unclaimed", x, 30, 2, 0x8F86B8, 1);
            return;
        }
        var font = font();
        shimmer(g, "Champion", x, 12, 0xC9B8FF, 0xFFFFFF, clock, 1);
        g.pose().pushPose();
        g.pose().translate(x - 2, 24, 0);
        g.pose().scale(1.5f, 1.5f, 1);
        SoloHud.rankText(g, font, ch.name(), 2, 0, 0, clock, true, 0);
        g.pose().popPose();
        String sc = String.valueOf(ch.score());
        g.pose().pushPose();
        g.pose().translate(W - 12 - font.width(sc) * 3, 10, 0);
        g.pose().scale(3, 3, 1);
        shimmer(g, sc, 0, 0, 0xFFC21E, 0xFFFBE0, clock * 1.3f, 1);
        g.pose().popPose();
        Object[][] cells = {{"Records", ch.records(), 0xFFD24A}, {"Solos", ch.solos(), 0xFFFFFF}, {"Kills", ch.kills(), 0xFFFFFF}, {"First blood", ch.firsts(), 0xFF8A8A}};
        for (int i = 0; i < cells.length; i++) {
            int cx = x + i % 2 * 74, cy = 42 + i / 2 * 22;
            fill(g, cx, cy, cx + 70, cy + 19, 0x140F2C, .85f);
            frame(g, cx, cy, 70, 19, 1, 0x3A2F78, 1);
            text(g, (String) cells[i][0], cx + 3, cy + 2, 0x8F86B8, 1);
            textR(g, String.valueOf(cells[i][1]), cx + 67, cy + 10, (Integer) cells[i][2], 1);
        }
        List<CineNetwork.Standing> st = BoardClient.data().standings();                               // the three chasing them
        for (int i = 1; i < Math.min(4, st.size()); i++) {
            var p = st.get(i);
            int ry = 88 + (i - 1) * 14;
            g.pose().pushPose();
            g.pose().translate(x - 2, 0, 0);
            SoloHud.rankRow(g, font, i, ry, 150, 13, clock, SoloHud.skin(p.id(), p.name()));
            SoloHud.rankText(g, font, cut(p.name(), 90), 28, ry + 3, i, clock + i * 9, true, 0xDDDDDD);
            String s = String.valueOf(p.score());
            SoloHud.rankText(g, font, s, 147 - font.width(s) - (i < 3 ? 1 : 0), ry + 3, i, clock, false, 0xBBBBBB);
            g.pose().popPose();
        }
        float band = 30, top = -band + (now / 3200f % 1) * (H + band);                              // a scan band rolling down
        for (int k = 0; k < band; k += 2) fill(g, 4, Math.max(4, top + k), W - 4, Math.max(4, top + k + 2), 0xA08CFF, .08f * Mth.sin(k / band * Mth.PI));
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
