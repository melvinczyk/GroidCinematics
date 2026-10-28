package com.groid.cinematics.board.client;

import com.groid.cinematics.board.BulletinEntity;
import com.groid.cinematics.core.net.CineNetwork;
import com.groid.cinematics.solo.SoloBoard;
import com.groid.cinematics.solo.client.SoloHud;
import com.groid.cinematics.trophy.Trophies;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

/**
 * The bulletin board's screen, 5 by 3 blocks in front of the panel, readable from afar and with no click: the top kills ranking, then each
 * boss with records in turn (a page every 8 seconds). Gold, silver and bronze mark the first three rows.
 */
public class BulletinRenderer implements BlockEntityRenderer<BulletinEntity> {
    private static final int W = 320, H = 192, ROW = 17, ROWS = 7, PAGE_TICKS = 160;
    private static final int[] RANK = {0xFFC93A, 0xC7D1DD, 0xC4702F};

    public BulletinRenderer(BlockEntityRendererProvider.Context c) {}

    public BulletinRenderer() {}

    @Override
    public int getViewDistance() {
        return 96;
    }

    @Override
    public void render(BulletinEntity be, float partial, PoseStack pose, MultiBufferSource buf, int light, int overlay) {
        Minecraft mc = Minecraft.getInstance();
        Font font = mc.font;
        Direction f = be.getBlockState().getValue(HorizontalDirectionalBlock.FACING);
        CineNetwork.BoardData d = BoardClient.data();
        List<CineNetwork.BossBoard> bosses = new ArrayList<>();
        for (var b : d.bosses()) if (!b.rows().isEmpty()) bosses.add(b);
        int pages = 1 + bosses.size();
        int page = (int) (mc.level.getGameTime() / PAGE_TICKS % pages);
        float k = 1f / 64;
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-((f.toYRot() + 180) % 360)));
        pose.translate(0, 1.5, 0.375 - 0.02);                                                          // top of the screen, just in front of the panel
        pose.scale(-k, -k, k);
        pose.translate(-W / 2f, 0, 0);
        int full = LightTexture.FULL_BRIGHT;
        VertexConsumer q = buf.getBuffer(RenderType.gui());
        Matrix4f m = pose.last().pose();
        quad(q, m, -4, -4, W + 4, H + 4, 0.2f, 0xB8862B);                                              // frame
        quad(q, m, 0, 0, W, H, 0f, 0x15110E);
        quad(q, m, 0, 26, W, 27, -0.1f, 0xB8862B);
        if (page == 0) {
            text(font, pose, buf, "TOP KILLS", W / 2 - font.width("TOP KILLS") / 2, 9, 0xFFD24A, full);
            text(font, pose, buf, "most bosses held at the fastest solo", W / 2 - font.width("most bosses held at the fastest solo") / 2 + 0, 29, 0x887766, full);
            List<SoloBoard.Stat> rows = d.overall();
            if (rows.isEmpty()) text(font, pose, buf, "Nobody has soloed a boss yet.", 14, 52, 0x888888, full);
            for (int i = 0; i < Math.min(rows.size(), ROWS); i++) {
                int y = 42 + i * ROW;
                row(buf, q, m, pose, font, i, y);
                face(buf, pose, rows.get(i), y + 1);
                text(font, pose, buf, rows.get(i).name(), 34, y + 4, color(i), full);
                String n = rows.get(i).kills() + (rows.get(i).kills() == 1 ? " record" : " records");
                text(font, pose, buf, n, W - 12 - font.width(n), y + 4, color(i), full);
            }
        } else {
            CineNetwork.BossBoard b = bosses.get(page - 1);
            Trophies.Row tr = Trophies.of(new ResourceLocation(b.boss()));
            String name = Trophies.bossName(b.boss());
            text(font, pose, buf, name.toUpperCase(), W / 2 - font.width(name.toUpperCase()) / 2, 9, 0xFFD24A, full);
            text(font, pose, buf, "Player", 34, 31, 0xB8862B, full);
            text(font, pose, buf, "Kills", 160, 31, 0xB8862B, full);
            text(font, pose, buf, "Best", 200, 31, 0xB8862B, full);
            text(font, pose, buf, "Solo", 260, 31, 0xB8862B, full);
            for (int i = 0; i < Math.min(b.rows().size(), ROWS - 1); i++) {
                var r = b.rows().get(i);
                int y = 42 + i * ROW;
                row(buf, q, m, pose, font, i, y);
                face(buf, pose, r, y + 1);
                text(font, pose, buf, r.name(), 34, y + 4, color(i), full);
                text(font, pose, buf, String.valueOf(r.kills()), 160, y + 4, 0xBBBBBB, full);
                text(font, pose, buf, r.best() < 0 ? "-" : SoloBoard.time(r.best()), 200, y + 4, 0xBBBBBB, full);
                text(font, pose, buf, r.solo() < 0 ? "-" : SoloBoard.time(r.solo()), 260, y + 4, r.solo() < 0 ? 0x777777 : 0xFFC93A, full);
            }
        }
        String foot = (page + 1) + " / " + pages;
        text(font, pose, buf, foot, W - 8 - font.width(foot), H - 11, 0x887766, full);
        pose.popPose();
    }

    private static int color(int i) {
        return i < RANK.length ? RANK[i] : 0xDDDDDD;
    }

    /** A rank row's backdrop strip (gold, silver, bronze tint for the first three, faint for the rest). */
    private static void row(MultiBufferSource buf, VertexConsumer q, Matrix4f m, PoseStack pose, Font font, int i, int y) {
        quad(q, m, 6, y, W - 6, y + ROW - 1, -0.1f, i < RANK.length ? RANK[i] & 0x555555 | 0x222222 : 0x1F1A16);
    }

    /** A player's face from their skin, 14 px. */
    private static void face(MultiBufferSource buf, PoseStack pose, SoloBoard.Stat s, int y) {
        ResourceLocation skin = SoloHud.skin(s.id(), s.name());
        Matrix4f m = pose.last().pose();
        VertexConsumer v = buf.getBuffer(RenderType.text(skin));
        float x0 = 12, x1 = 12 + 14, y0 = y, y1 = y + 14, z = -0.3f;
        for (int layer = 0; layer < 2; layer++) {                                                       // face, then the hat layer over it
            float u0 = layer == 0 ? 8 / 64f : 40 / 64f, u1 = u0 + 8 / 64f, v0 = 8 / 64f, v1 = 16 / 64f, zz = z - layer * 0.05f;
            for (int side = 0; side < 2; side++) {                                                      // both windings: no cull to worry about
                float[][] c = {{x0, y1, u0, v1}, {x1, y1, u1, v1}, {x1, y0, u1, v0}, {x0, y0, u0, v0}};
                if (side == 1) c = new float[][]{c[3], c[2], c[1], c[0]};
                for (float[] p : c) v.vertex(m, p[0], p[1], zz).color(255, 255, 255, 255).uv(p[2], p[3]).uv2(LightTexture.FULL_BRIGHT).endVertex();
            }
        }
    }

    private static void quad(VertexConsumer q, Matrix4f m, float x0, float y0, float x1, float y1, float z, int rgb) {
        int r = rgb >> 16 & 255, g = rgb >> 8 & 255, b = rgb & 255;
        z -= 0f;
        q.vertex(m, x0, y1, z).color(r, g, b, 255).endVertex();
        q.vertex(m, x1, y1, z).color(r, g, b, 255).endVertex();
        q.vertex(m, x1, y0, z).color(r, g, b, 255).endVertex();
        q.vertex(m, x0, y0, z).color(r, g, b, 255).endVertex();
        q.vertex(m, x0, y0, z).color(r, g, b, 255).endVertex();
        q.vertex(m, x1, y0, z).color(r, g, b, 255).endVertex();
        q.vertex(m, x1, y1, z).color(r, g, b, 255).endVertex();
        q.vertex(m, x0, y1, z).color(r, g, b, 255).endVertex();
    }

    private static void text(Font font, PoseStack pose, MultiBufferSource buf, String s, int x, int y, int color, int light) {
        font.drawInBatch(s, x, y, 0xFF000000 | color, false, pose.last().pose(), buf, Font.DisplayMode.POLYGON_OFFSET, 0, light);
    }
}
