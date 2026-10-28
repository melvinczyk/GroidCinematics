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
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import org.joml.Matrix4f;

import java.util.List;

/**
 * The bulletin board's screen, 8 by 5 blocks standing on the panel, readable from afar with no click. Left: the medal table (gold is the
 * fastest solo of a boss, silver the second, bronze the third) and, in front of it, a hologram of the leader. Right: every boss with the
 * holder of its record and their time, 14 to a page, a page every 7 seconds.
 */
public class BulletinRenderer implements BlockEntityRenderer<BulletinEntity> {
    private static final int W = 512, H = 320, PER_PAGE = 14, PAGE_TICKS = 140;
    private static final int LEFT = 8, LEFT_W = 168, GRID_X = 184, TILE_W = 160, TILE_H = 33, TILE_STEP = 36, GRID_Y = 38;
    private static final int[] RANK = {0xFFC93A, 0xC7D1DD, 0xC4702F};
    private final PlayerModel<AbstractClientPlayer> wide, slim;

    public BulletinRenderer(BlockEntityRendererProvider.Context c) {
        wide = new PlayerModel<>(c.bakeLayer(ModelLayers.PLAYER), false);
        slim = new PlayerModel<>(c.bakeLayer(ModelLayers.PLAYER_SLIM), true);
    }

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
        List<CineNetwork.BossBoard> bosses = d.bosses();
        int pages = Math.max(1, (bosses.size() + PER_PAGE - 1) / PER_PAGE);
        float time = mc.level.getGameTime() + partial;
        int page = (int) (mc.level.getGameTime() / PAGE_TICKS % pages);
        float k = 1f / 64;
        pose.pushPose();
        pose.translate(0.5, 0.5, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-((f.toYRot() + 180) % 360)));
        pose.translate(0, -0.5 + H * k, 0.375 - 0.02);                                                 // the screen stands on the panel's foot, just in front of it
        SoloBoard.Stat champ = d.overall().isEmpty() ? null : d.overall().get(0);
        if (champ != null) {
            pose.pushPose();
            hologram(champ, pose, buf, time);
            pose.popPose();
        }
        pose.scale(-k, -k, k);
        pose.translate(-W / 2f, 0, 0);
        int full = LightTexture.FULL_BRIGHT;
        VertexConsumer q = buf.getBuffer(RenderType.gui());
        Matrix4f m = pose.last().pose();
        quad(q, m, -4, -4, W + 4, H + 4, 0.2f, 0xB8862B);                                              // frame
        quad(q, m, 0, 0, W, H, 0f, 0x15110E);
        quad(q, m, 0, 30, W, 31, -0.1f, 0xB8862B);
        big(font, pose, buf, "HALL OF RECORDS", W / 2f, 8, 2f, 0xFFD24A, full);
        text(font, pose, buf, "fastest solo of every boss", W - 8 - font.width("fastest solo of every boss"), 12, 0x887766, full);

        // left: the champion and the medal table
        quad(q, m, LEFT, 38, LEFT + LEFT_W, H - 8, -0.05f, 0x1B1613);
        quad(q, m, LEFT, 38, LEFT + LEFT_W, 39, -0.1f, 0xB8862B);
        List<SoloBoard.Stat> medals = d.overall();
        if (champ == null) {
            center(font, pose, buf, "No record yet.", LEFT + LEFT_W / 2, 120, 0x888888, full);
            center(font, pose, buf, "Solo a boss to take", LEFT + LEFT_W / 2, 136, 0x666055, full);
            center(font, pose, buf, "the first place.", LEFT + LEFT_W / 2, 146, 0x666055, full);
        } else {
            center(font, pose, buf, "CHAMPION", LEFT + LEFT_W / 2, 44, 0xB8862B, full);
            float shine = 0.5f + 0.5f * Mth.sin(time * 0.12f);
            int name = lerp(0xFFC93A, 0xFFF3C0, shine);
            center(font, pose, buf, champ.name(), LEFT + LEFT_W / 2, 200, name, full);
            medalLine(font, pose, buf, champ, LEFT + LEFT_W / 2, 212, full);
            quad(q, m, LEFT + 6, 226, LEFT + LEFT_W - 6, 227, -0.1f, 0x4A3B22);
            for (int i = 1; i < Math.min(medals.size(), 5); i++) {
                var r = medals.get(i);
                int y = 232 + (i - 1) * 17;
                quad(q, m, LEFT + 4, y, LEFT + LEFT_W - 4, y + 15, -0.1f, i < RANK.length ? RANK[i] & 0x555555 | 0x222222 : 0x1F1A16);
                face(buf, pose, r, LEFT + 7, y + 2, 11);
                text(font, pose, buf, font.plainSubstrByWidth(r.name(), 78), LEFT + 21, y + 4, color(i), full);
                medalCounts(font, pose, buf, r, LEFT + LEFT_W - 6, y + 4, full);
            }
        }

        // right: every boss's record
        for (int i = 0; i < PER_PAGE; i++) {
            int idx = page * PER_PAGE + i;
            if (idx >= bosses.size()) break;
            tile(font, pose, buf, q, m, bosses.get(idx), GRID_X + i % 2 * (TILE_W + 4), GRID_Y + i / 2 * TILE_STEP, full);
        }
        for (int i = 0; i < pages; i++)                                                                // page dots
            quad(q, m, W - 12 - (pages - 1 - i) * 8, H - 14, W - 8 - (pages - 1 - i) * 8, H - 10, -0.1f, i == page ? 0xFFC93A : 0x4A3B22);
        pose.popPose();
    }

    /** One boss: its name, then the holder of its fastest solo with their face and time (the fastest fight, dimmer, when nobody soloed it). */
    private static void tile(Font font, PoseStack pose, MultiBufferSource buf, VertexConsumer q, Matrix4f m, CineNetwork.BossBoard b, int x, int y, int full) {
        var rows = b.rows();
        SoloBoard.Stat r = rows.isEmpty() ? null : rows.get(0);
        boolean solo = r != null && r.solo() >= 0;
        quad(q, m, x, y, x + TILE_W, y + TILE_H, -0.05f, solo ? 0x2A2117 : 0x1B1613);
        quad(q, m, x, y, x + 3, y + TILE_H, -0.1f, solo ? RANK[0] : r != null ? 0x887766 : 0x332E28);
        text(font, pose, buf, font.plainSubstrByWidth(Trophies.bossName(b.boss()), TILE_W - 12), x + 8, y + 4, solo ? 0xFFD24A : r != null ? 0xBBAA88 : 0x77705F, full);
        if (r == null) {
            text(font, pose, buf, "Unclaimed", x + 8, y + 18, 0x665F52, full);
            return;
        }
        face(buf, pose, r, x + 8, y + 18, 11);
        String t = solo ? SoloBoard.time(r.solo()) : r.best() >= 0 ? SoloBoard.time(r.best()) : "-";
        text(font, pose, buf, font.plainSubstrByWidth(r.name(), TILE_W - 26 - font.width(t) - 4), x + 22, y + 20, solo ? 0xFFFFFF : 0x99998F, full);
        text(font, pose, buf, t, x + TILE_W - 6 - font.width(t), y + 20, solo ? 0xFFC93A : 0x8A8A80, full);
    }

    /**
     * The leader as a projection: their skin on the player model, cyan and see-through, swaying over a lit disc with a faint beam up from it.
     * The pose is at the screen's top centre, the way out is -z.
     */
    private void hologram(SoloBoard.Stat champ, PoseStack pose, MultiBufferSource buf, float time) {
        float k = 1f / 64;
        float bob = Mth.sin(time * 0.08f) * 0.03f;
        pose.translate(-(LEFT + LEFT_W / 2f - W / 2f) * k, -194 * k, -0.6);                           // the feet, over the champion panel
        Matrix4f m = pose.last().pose();
        VertexConsumer v = buf.getBuffer(RenderType.lightning());
        float pulse = 0.6f + 0.2f * Mth.sin(time * 0.15f);
        int seg = 20;
        for (int i = 0; i < seg; i++) {                                                                // the disc, bright in the middle
            float a0 = Mth.TWO_PI * i / seg, a1 = Mth.TWO_PI * (i + 1) / seg;
            float x0 = Mth.cos(a0) * 0.8f, z0 = Mth.sin(a0) * 0.8f, x1 = Mth.cos(a1) * 0.8f, z1 = Mth.sin(a1) * 0.8f;
            for (int side = 0; side < 2; side++) {
                float y = 0.01f;
                if (side == 0) {
                    v.vertex(m, 0, y, 0).color(120, 240, 255, (int) (pulse * 150)).endVertex();
                    v.vertex(m, x0, y, z0).color(60, 200, 255, 0).endVertex();
                    v.vertex(m, x1, y, z1).color(60, 200, 255, 0).endVertex();
                    v.vertex(m, 0, y, 0).color(120, 240, 255, (int) (pulse * 150)).endVertex();
                } else {
                    v.vertex(m, 0, y, 0).color(120, 240, 255, (int) (pulse * 150)).endVertex();
                    v.vertex(m, x1, y, z1).color(60, 200, 255, 0).endVertex();
                    v.vertex(m, x0, y, z0).color(60, 200, 255, 0).endVertex();
                    v.vertex(m, 0, y, 0).color(120, 240, 255, (int) (pulse * 150)).endVertex();
                }
            }
        }
        for (int i = 0; i < seg; i++) {                                                                // the beam
            float a0 = Mth.TWO_PI * i / seg, a1 = Mth.TWO_PI * (i + 1) / seg, r = 0.6f, hgt = 2.6f;
            float x0 = Mth.cos(a0) * r, z0 = Mth.sin(a0) * r, x1 = Mth.cos(a1) * r, z1 = Mth.sin(a1) * r;
            int lo = (int) (pulse * 60);
            v.vertex(m, x0, 0, z0).color(80, 220, 255, lo).endVertex();
            v.vertex(m, x1, 0, z1).color(80, 220, 255, lo).endVertex();
            v.vertex(m, x1, hgt, z1).color(80, 220, 255, 0).endVertex();
            v.vertex(m, x0, hgt, z0).color(80, 220, 255, 0).endVertex();
            v.vertex(m, x0, hgt, z0).color(80, 220, 255, 0).endVertex();
            v.vertex(m, x1, hgt, z1).color(80, 220, 255, 0).endVertex();
            v.vertex(m, x1, 0, z1).color(80, 220, 255, lo).endVertex();
            v.vertex(m, x0, 0, z0).color(80, 220, 255, lo).endVertex();
        }
        pose.translate(0, 0.15 + bob, 0);
        pose.mulPose(Axis.YP.rotationDegrees(Mth.sin(time * 0.035f) * 35f));
        pose.scale(1.2f, 1.2f, 1.2f);
        pose.scale(-1, -1, 1);                                                                         // as an entity is drawn
        pose.translate(0, -1.501, 0);
        ResourceLocation skin = SoloHud.skin(champ.id(), champ.name());
        PlayerInfo info = Minecraft.getInstance().getConnection() == null ? null : Minecraft.getInstance().getConnection().getPlayerInfo(champ.id());
        boolean thin = (info != null ? info.getModelName() : DefaultPlayerSkin.getSkinModelName(champ.id())).equals("slim");
        PlayerModel<AbstractClientPlayer> model = thin ? slim : wide;
        model.young = false;
        model.rightArm.xRot = Mth.sin(time * 0.06f) * 0.05f;
        model.leftArm.xRot = -model.rightArm.xRot;
        float flick = Mth.sin(time * 1.7f) > 0.96f ? 0.35f : 0.62f;                                    // the odd flicker of a projection
        model.renderToBuffer(pose, buf.getBuffer(RenderType.entityTranslucent(skin)), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0.55f, 0.95f, 1f, flick);
    }

    private static int color(int i) {
        return i < RANK.length ? RANK[i] : 0xDDDDDD;
    }

    private static int lerp(int a, int b, float t) {
        int r = (int) Mth.lerp(t, a >> 16 & 255, b >> 16 & 255), g = (int) Mth.lerp(t, a >> 8 & 255, b >> 8 & 255), bl = (int) Mth.lerp(t, a & 255, b & 255);
        return r << 16 | g << 8 | bl;
    }

    /** "5 gold  2 silver  1 bronze", centred. */
    private static void medalLine(Font font, PoseStack pose, MultiBufferSource buf, SoloBoard.Stat s, int cx, int y, int light) {
        String[] part = {s.kills() + " G", (int) s.best() + " S", (int) s.solo() + " B"};
        int total = font.width(part[0]) + font.width(part[1]) + font.width(part[2]) + 16, x = cx - total / 2;
        for (int i = 0; i < 3; i++) {
            text(font, pose, buf, part[i], x, y, RANK[i], light);
            x += font.width(part[i]) + 8;
        }
    }

    /** The three counts, right aligned to {@code right}. */
    private static void medalCounts(Font font, PoseStack pose, MultiBufferSource buf, SoloBoard.Stat s, int right, int y, int light) {
        int[] n = {s.kills(), (int) s.best(), (int) s.solo()};
        int x = right;
        for (int i = 2; i >= 0; i--) {
            String t = String.valueOf(n[i]);
            x -= font.width(t);
            text(font, pose, buf, t, x, y, n[i] == 0 ? 0x554F44 : RANK[i], light);
            x -= 7;
        }
    }

    /** A player's face from their skin, {@code size} px. */
    private static void face(MultiBufferSource buf, PoseStack pose, SoloBoard.Stat s, int x, int y, int size) {
        ResourceLocation skin = SoloHud.skin(s.id(), s.name());
        Matrix4f m = pose.last().pose();
        VertexConsumer v = buf.getBuffer(RenderType.text(skin));
        float x0 = x, x1 = x + size, y0 = y, y1 = y + size, z = -0.3f;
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

    private static void center(Font font, PoseStack pose, MultiBufferSource buf, String s, int cx, int y, int color, int light) {
        text(font, pose, buf, s, cx - font.width(s) / 2, y, color, light);
    }

    /** Text at {@code scale}, centred on {@code cx}. */
    private static void big(Font font, PoseStack pose, MultiBufferSource buf, String s, float cx, int y, float scale, int color, int light) {
        pose.pushPose();
        pose.translate(cx - font.width(s) * scale / 2, y, 0);
        pose.scale(scale, scale, 1);
        text(font, pose, buf, s, 0, 0, color, light);
        pose.popPose();
    }
}
