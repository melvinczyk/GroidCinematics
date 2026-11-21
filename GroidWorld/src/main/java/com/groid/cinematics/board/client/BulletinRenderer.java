package com.groid.cinematics.board.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.board.BulletinEntity;
import com.groid.cinematics.core.net.CineNetwork;
import com.groid.cinematics.solo.client.SoloHud;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.logging.LogUtils;
import com.mojang.math.Axis;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * The champion's forge in the world: a neck of iron rises from the hearth and holds up the board, a slab of riveted iron in a frame of its
 * own (posts, a sill, a cornice with a stepped crest and a coal at its heart), as big as the forge is set to ({@link BulletinEntity#width}).
 * Its face is the page {@link ProjectorHolo} draws, lit by itself and seen from far off. Out of the face's lower left juts a stepped dais
 * on a corbel, a seam of molten metal across its front, and on it the champion stands, scaled to the board, in the gear they last wore,
 * drawn by the game's own player renderer, still and facing out: in front of the board, so nothing of them shows through its back. Embers
 * rise past the face.
 */
public class BulletinRenderer implements BlockEntityRenderer<BulletinEntity> {
    /** The board's face: its foot above the block's floor, in blocks. */
    public static final float FOOT = 1.45f;
    /** The champion's height as a share of the board's. */
    private static final float CHAMP_H = 0.6f;
    private static final ResourceLocation IRON = new ResourceLocation(GroidCinematics.MOD_ID, "textures/entity/champion_forge_iron.png");
    private static boolean broken;
    private final PlayerModel<AbstractClientPlayer> wide, slim;

    public BulletinRenderer(BlockEntityRendererProvider.Context c) {
        wide = new PlayerModel<>(c.bakeLayer(ModelLayers.PLAYER), false);
        slim = new PlayerModel<>(c.bakeLayer(ModelLayers.PLAYER_SLIM), true);
    }

    @Override
    public int getViewDistance() {
        return 128;
    }

    @Override
    public boolean shouldRenderOffScreen(BulletinEntity be) {
        return true;
    }

    /** The champion's scale (a player is 1.8 tall) on a board {@code sh} high. */
    private static float champScale(float sh) {
        return CHAMP_H * sh / 1.8f;
    }

    /** How far the champion stands out from the face: clear of it with a shield or a sword held back at their side. */
    private static float champZ(float sh) {
        return 0.05f + 0.45f * champScale(sh);
    }

    /** How far the dais's top reaches out from the face: under the champion's toes. */
    private static float daisDepth(float sh) {
        return champZ(sh) + 0.2f * champScale(sh);
    }

    @Override
    public void render(BulletinEntity be, float partial, PoseStack pose, MultiBufferSource buf, int light, int overlay) {
        Minecraft mc = Minecraft.getInstance();
        ProjectorHolo.want();
        Direction f = be.getBlockState().getValue(HorizontalDirectionalBlock.FACING);
        BlockPos pos = be.getBlockPos();
        long now = Util.getMillis();
        float sw = be.width(), sh = be.height(), s = sh / 5, floor = FOOT + sh * (1 - ProjectorHolo.FLOOR_V);
        int lit = be.getLevel() == null ? light : LevelRenderer.getLightColor(be.getLevel(), pos.above(2));
        lit = LightTexture.pack(Math.max(9, LightTexture.block(lit)), LightTexture.sky(lit));            // the forge's own glow on its iron
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-f.toYRot()));                                            // +z is the front, +x the viewer's right
        iron(pose, buf.getBuffer(RenderType.entityCutout(IRON)), sw, sh, s, floor, lit);
        page(pose, buf, sw, sh);
        glow(pose, buf.getBuffer(RenderType.lightning()), now, sw, sh, s, floor);
        pose.popPose();
        CineNetwork.Standing champ = BoardClient.champion();
        if (champ == null) return;
        // the champion on the dais, in front of the alcove in the board's left column
        float scale = champScale(sh);
        org.joml.Vector3f at = new org.joml.Vector3f(-sw / 2 + sw * ProjectorHolo.CHAMP_U, 0, champZ(sh)).rotateY(-f.toYRot() * Mth.DEG_TO_RAD);
        pose.pushPose();
        pose.translate(0.5 + at.x, floor, 0.5 + at.z);
        pose.scale(scale, scale, scale);
        if (broken) plain(champ, f, pose, buf);
        else statue(mc, champ, f, pos, floor, partial, pose, buf);
        pose.popPose();
    }

    /** Everything of iron: the neck, the slab, its frame and crest, the dais and its corbel. */
    private static void iron(PoseStack pose, VertexConsumer v, float sw, float sh, float s, float floor, int light) {
        float hw = sw / 2, top = FOOT + sh, d = 0.1f + 0.22f * s, post = 0.16f * s, sill = 0.16f * s, corn = 0.2f * s;
        box(v, pose, -0.36f, 1, -0.36f, 0.36f, 1.08f, 0.36f, light);                                     // a collar on the hearth
        box(v, pose, -0.22f, 1.08f, -0.22f, 0.22f, FOOT - sill, 0.22f, light);                           // the neck
        box(v, pose, -hw, FOOT, -d, hw, top, -0.002f, light);                                            // the slab behind the face
        box(v, pose, -hw, FOOT - sill, -d - 0.04f, hw, FOOT, 0.08f * s, light);                          // the sill
        box(v, pose, -hw - post, FOOT - sill, -d - 0.06f, -hw, top + corn, 0.1f * s, light);             // the posts
        box(v, pose, hw, FOOT - sill, -d - 0.06f, hw + post, top + corn, 0.1f * s, light);
        float cw = hw + post + 0.08f * s;
        box(v, pose, -cw, top, -d - 0.08f, cw, top + corn, 0.16f * s, light);                           // the cornice
        float[][] crest = {{0.9f, 0.14f}, {0.55f, 0.13f}, {0.22f, 0.12f}};                                // a stepped crest on it
        float y = top + corn;
        for (float[] c : crest) {
            box(v, pose, -c[0] * s, y, -d + 0.02f, c[0] * s, y + c[1] * s, 0.07f * s, light);
            y += c[1] * s;
        }
        // the dais: two treads out of the face, a corbel under them stepping back into the slab
        float cx = -hw + sw * ProjectorHolo.CHAMP_U, nw = sw * (ProjectorHolo.NICHE_X1 - ProjectorHolo.NICHE_X0) / ProjectorHolo.W / 2;
        float dz = daisDepth(sh), t1 = 0.14f * s, t2 = 0.16f * s, step = 0.18f * s;
        box(v, pose, cx - nw * 0.82f, floor - t1, 0, cx + nw * 0.82f, floor, dz, light);
        box(v, pose, cx - nw, floor - t1 - t2, 0, cx + nw, floor - t1, dz + step, light);
        float cy = floor - t1 - t2;
        for (int i = 1; i <= 3; i++) {
            float k = 1 - i * 0.25f, h = 0.15f * s;
            box(v, pose, cx - nw * (0.85f - i * 0.1f), cy - h, 0, cx + nw * (0.85f - i * 0.1f), cy, (dz + step) * k, light);
            cy -= h;
        }
    }

    /** The page, on the slab's face, lit by itself. */
    private static void page(PoseStack pose, MultiBufferSource buf, float sw, float sh) {
        Matrix4f m = pose.last().pose();
        Matrix3f n = pose.last().normal();
        float x0 = -sw / 2, x1 = sw / 2, y0 = FOOT, y1 = FOOT + sh;
        int full = LightTexture.FULL_BRIGHT;
        VertexConsumer v = buf.getBuffer(RenderType.entityCutout(ProjectorHolo.TEXTURE));
        v.vertex(m, x0, y0, 0).color(255, 255, 255, 255).uv(0, 0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(full).normal(n, 0, 0, 1).endVertex();
        v.vertex(m, x1, y0, 0).color(255, 255, 255, 255).uv(1, 0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(full).normal(n, 0, 0, 1).endVertex();
        v.vertex(m, x1, y1, 0).color(255, 255, 255, 255).uv(1, 1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(full).normal(n, 0, 0, 1).endVertex();
        v.vertex(m, x0, y1, 0).color(255, 255, 255, 255).uv(0, 1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(full).normal(n, 0, 0, 1).endVertex();
    }

    /** What glows: the seam across the dais, the coal in the crest, the neck's hot joints, and embers rising past the face. */
    private static void glow(PoseStack pose, VertexConsumer v, long now, float sw, float sh, float s, float floor) {
        Matrix4f m = pose.last().pose();
        float hw = sw / 2, breathe = .75f + .25f * Mth.sin(now / 700f);
        int a = (int) (200 * breathe);
        float cx = -hw + sw * ProjectorHolo.CHAMP_U, nw = sw * (ProjectorHolo.NICHE_X1 - ProjectorHolo.NICHE_X0) / ProjectorHolo.W / 2;
        float t1 = 0.14f * s, z = daisDepth(sh) + 0.18f * s + 0.003f, sy = floor - t1 - 0.1f * s;
        quad(v, m, cx - nw, sy, z, cx + nw, sy, z, cx + nw, sy + 0.035f * s, z, cx - nw, sy + 0.035f * s, z, 255, 120, 30, a, a);
        float top = FOOT + sh + 0.2f * s + 0.14f * s + 0.065f * s, cz = 0.07f * s + 0.003f, r = 0.07f * s;    // the coal in the crest's middle step
        quad(v, m, -r, top - r, cz, r, top - r, cz, r, top + r, cz, -r, top + r, cz, 255, 170, 60, a, a);
        for (float y : new float[]{1.08f, FOOT - 0.16f * s - 0.03f})                                           // hot joints round the neck
            for (int side = -1; side <= 1; side += 2) {
                float zz = side * 0.223f;
                quad(v, m, -0.22f, y, zz, 0.22f, y, zz, 0.22f, y + 0.03f, zz, -0.22f, y + 0.03f, zz, 255, 110, 25, a / 2, a / 2);
            }
        int count = Math.round(10 + 3 * sw);                                                                   // embers rising past the face
        for (int i = 0; i < count; i++) {
            float life = 2.6f + ForgeFx.hash(i) * 2.4f, ph = (now / 1000f / life + ForgeFx.hash(i + 40)) % 1;
            float y = FOOT - 0.1f + (sh + 0.6f * s) * ph, x = (ForgeFx.hash(i + 80) - .5f) * (sw + 0.4f) + Mth.sin(now / 600f + i) * 0.08f * s;
            float zz = 0.06f + ForgeFx.hash(i + 9) * 0.5f * s, e = 0.018f * (0.7f + s * 0.5f);
            int ea = (int) ((ph < .1f ? ph / .1f : 1 - ph) * 230), g = (int) (200 - 140 * ph);
            quad(v, m, x - e, y - e, zz, x + e, y - e, zz, x + e, y + e, zz, x - e, y + e, zz, 255, g, 40, ea, ea);
        }
    }

    /** One quad, drawn both ways round; {@code a0} is the alpha at its first edge, {@code a1} at the far one. */
    private static void quad(VertexConsumer v, Matrix4f m, float x0, float y0, float z0, float x1, float y1, float z1, float x2, float y2, float z2,
                             float x3, float y3, float z3, int r, int g, int b, int a0, int a1) {
        for (int side = 0; side < 2; side++) {
            float[][] p = {{x0, y0, z0, a0}, {x1, y1, z1, a0}, {x2, y2, z2, a1}, {x3, y3, z3, a1}};
            if (side == 1) p = new float[][]{p[3], p[2], p[1], p[0]};
            for (float[] q : p) v.vertex(m, q[0], q[1], q[2]).color(r, g, b, (int) q[3]).endVertex();
        }
    }

    /** A box of the forge's iron, its plates a block each whatever its size; every face wound to face out. */
    private static void box(VertexConsumer v, PoseStack pose, float x0, float y0, float z0, float x1, float y1, float z1, int light) {
        Matrix4f m = pose.last().pose();
        Matrix3f n = pose.last().normal();
        face(v, m, n, light, 0, 0, 1, x0, y0, z1, x0, -y0, x1, y0, z1, x1, -y0, x1, y1, z1, x1, -y1, x0, y1, z1, x0, -y1);
        face(v, m, n, light, 0, 0, -1, x1, y0, z0, -x1, -y0, x0, y0, z0, -x0, -y0, x0, y1, z0, -x0, -y1, x1, y1, z0, -x1, -y1);
        face(v, m, n, light, 1, 0, 0, x1, y0, z1, -z1, -y0, x1, y0, z0, -z0, -y0, x1, y1, z0, -z0, -y1, x1, y1, z1, -z1, -y1);
        face(v, m, n, light, -1, 0, 0, x0, y0, z0, z0, -y0, x0, y0, z1, z1, -y0, x0, y1, z1, z1, -y1, x0, y1, z0, z0, -y1);
        face(v, m, n, light, 0, 1, 0, x0, y1, z1, x0, z1, x1, y1, z1, x1, z1, x1, y1, z0, x1, z0, x0, y1, z0, x0, z0);
        face(v, m, n, light, 0, -1, 0, x0, y0, z0, x0, z0, x1, y0, z0, x1, z0, x1, y0, z1, x1, z1, x0, y0, z1, x0, z1);
    }

    private static void face(VertexConsumer v, Matrix4f m, Matrix3f n, int light, float nx, float ny, float nz, float... p) {
        for (int i = 0; i < 4; i++)
            v.vertex(m, p[i * 5], p[i * 5 + 1], p[i * 5 + 2]).color(255, 255, 255, 255).uv(p[i * 5 + 3], p[i * 5 + 4])
                    .overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light).normal(n, nx, ny, nz).endVertex();
    }

    /** The champion as the game draws a player: skin, armor, held items. */
    private void statue(Minecraft mc, CineNetwork.Standing champ, Direction f, BlockPos pos, float y, float partial, PoseStack pose, MultiBufferSource buf) {
        Statue t = BoardClient.statue(champ);
        float front = f.toYRot();
        t.moveTo(pos.getX() + 0.5, pos.getY() + y, pos.getZ() + 0.5, front, 0);
        t.yBodyRot = t.yBodyRotO = front;
        t.yHeadRot = t.yHeadRotO = front;
        t.tickCount = (int) mc.level.getGameTime();
        EntityRenderDispatcher d = mc.getEntityRenderDispatcher();
        try {
            d.setRenderShadow(false);
            d.render(t, 0, 0, 0, front, partial, pose, buf, LightTexture.FULL_BRIGHT);
        } catch (RuntimeException ex) {
            broken = true;                                                                              // some mod's player layer cannot take a statue: the plain body from now on
            LogUtils.getLogger().error("[forge] the champion cannot be drawn with the player renderer; drawing the plain body", ex);
        } finally {
            d.setRenderShadow(mc.options.entityShadows().get());
        }
    }

    /** The fallback: the skin on the bare player model, no gear. */
    private void plain(CineNetwork.Standing champ, Direction f, PoseStack pose, MultiBufferSource buf) {
        pose.mulPose(Axis.YP.rotationDegrees(180 - f.toYRot()));
        pose.scale(-0.9375f, -0.9375f, 0.9375f);
        pose.translate(0, -1.501, 0);
        PlayerModel<AbstractClientPlayer> m = "slim".equals(SoloHud.model(champ.id())) ? slim : wide;
        m.young = false;
        m.setAllVisible(true);
        m.head.yRot = m.hat.yRot = 0;
        m.head.xRot = m.hat.xRot = 0;
        m.renderToBuffer(pose, buf.getBuffer(RenderType.entityCutoutNoCull(SoloHud.skin(champ.id(), champ.name()))), LightTexture.FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
    }
}
