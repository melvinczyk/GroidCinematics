package com.groid.cinematics.board.client;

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
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

/**
 * The champions projector in the world: a column of light rises from its top and throws a screen above it ({@link ProjectorHolo}), as big as
 * the projector is set to ({@link BulletinEntity#width}), opaque and drawn from far off. The champion stands as a statue in the screen's left
 * column, scaled to the screen, in the gear they last wore, drawn by the game's own player renderer; their head turns slowly toward whoever
 * comes close. From behind the screen is a dark pane.
 */
public class BulletinRenderer implements BlockEntityRenderer<BulletinEntity> {
    /** The screen's foot above the block's floor, in blocks. */
    public static final float FOOT = 1.45f;
    /** The champion's height as a share of the screen's. */
    private static final float LENS = 1.0f, CHAMP_H = 0.66f, LOOK = 16, HEAD_YAW = 50, HEAD_PITCH = 25, EASE = 0.06f;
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

    @Override
    public void render(BulletinEntity be, float partial, PoseStack pose, MultiBufferSource buf, int light, int overlay) {
        Minecraft mc = Minecraft.getInstance();
        ProjectorHolo.want();
        Direction f = be.getBlockState().getValue(HorizontalDirectionalBlock.FACING);
        BlockPos pos = be.getBlockPos();
        long now = Util.getMillis();
        Vec3 cam = mc.gameRenderer.getMainCamera().getPosition();
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-f.toYRot()));                                            // +z is the front
        float sw = be.width(), sh = be.height();
        beam(pose, buf, now, sw);
        Vec3 rel = cam.subtract(pos.getX() + 0.5, 0, pos.getZ() + 0.5);
        boolean front = rel.x * f.getStepX() + rel.z * f.getStepZ() > 0;
        screen(pose, buf, front, sw, sh);
        pose.popPose();
        CineNetwork.Standing champ = BoardClient.champion();
        if (champ == null) return;
        // the champion, standing in the screen's left column (the viewer's left) on its floor of light, as tall as most of the screen
        float scale = CHAMP_H * sh / 1.9f, y = FOOT + sh * (1 - ProjectorHolo.FLOOR_V);
        look(be, f, pos, cam, y + 1.62f * scale);
        org.joml.Vector3f at = new org.joml.Vector3f(-sw / 2 + sw * ProjectorHolo.CHAMP_U, 0, 0.1f + 0.15f * scale).rotateY(-f.toYRot() * Mth.DEG_TO_RAD);
        pose.pushPose();
        pose.translate(0.5 + at.x, y, 0.5 + at.z);
        pose.scale(scale, scale, scale);
        if (broken) plain(champ, f, be, pose, buf);
        else statue(mc, champ, f, be, pos, y, partial, pose, buf);
        pose.popPose();
    }

    /** Light widening up from the lens to the screen's foot, breathing, with motes rising in it. */
    private static void beam(PoseStack pose, MultiBufferSource buf, long now, float sw) {
        Matrix4f m = pose.last().pose();
        VertexConsumer v = buf.getBuffer(RenderType.lightning());
        float bottom = LENS, top = FOOT, a = 0.10f + 0.04f * Mth.sin(now / 300f);
        float r0 = 0.2f, rx = sw * 0.45f, rz = 0.08f;
        int ca = (int) (a * 255);
        quad(v, m, -r0, bottom, -r0 * .3f, r0, bottom, -r0 * .3f, rx, top, -rz, -rx, top, -rz, 138, 91, 255, ca, ca / 3);  // back
        quad(v, m, -r0, bottom, r0 * .3f, r0, bottom, r0 * .3f, rx, top, rz, -rx, top, rz, 138, 91, 255, ca, ca / 3);    // front
        for (int i = 0; i < 24; i++) {
            float ph = (now / 1000f * (.4f + SpaceFx.hash(i) * .5f) + SpaceFx.hash(i + 40)) % 1, y = bottom + (top - bottom) * ph;
            float spread = r0 + (rx - r0) * ph, x = (SpaceFx.hash(i + 80) - .5f) * 2 * spread, z = (SpaceFx.hash(i + 9) - .5f) * 2 * rz * ph, s = 0.015f;
            int ma = (int) ((1 - ph) * 200);
            quad(v, m, x - s, y, z, x + s, y, z, x + s, y + s * 2.5f, z, x - s, y + s * 2.5f, z, 237, 231, 255, ma, ma);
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

    /** The thrown screen, opaque and lit by itself; from behind, a dark pane (one texel of the screen's border, darkened). */
    private static void screen(PoseStack pose, MultiBufferSource buf, boolean front, float sw, float sh) {
        Matrix4f m = pose.last().pose();
        Matrix3f n = pose.last().normal();
        float x0 = -sw / 2, x1 = sw / 2, y0 = FOOT, y1 = FOOT + sh;
        int full = LightTexture.FULL_BRIGHT;
        VertexConsumer v = buf.getBuffer(RenderType.entityCutout(ProjectorHolo.TEXTURE));
        if (front) {
            v.vertex(m, x0, y0, 0).color(255, 255, 255, 255).uv(0, 0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(full).normal(n, 0, 0, 1).endVertex();
            v.vertex(m, x1, y0, 0).color(255, 255, 255, 255).uv(1, 0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(full).normal(n, 0, 0, 1).endVertex();
            v.vertex(m, x1, y1, 0).color(255, 255, 255, 255).uv(1, 1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(full).normal(n, 0, 0, 1).endVertex();
            v.vertex(m, x0, y1, 0).color(255, 255, 255, 255).uv(0, 1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(full).normal(n, 0, 0, 1).endVertex();
        } else {
            float u = 0.001f, w = 0.5f;
            v.vertex(m, x0, y1, -0.01f).color(90, 80, 140, 255).uv(u, w).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(full).normal(n, 0, 0, -1).endVertex();
            v.vertex(m, x1, y1, -0.01f).color(90, 80, 140, 255).uv(u, w).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(full).normal(n, 0, 0, -1).endVertex();
            v.vertex(m, x1, y0, -0.01f).color(90, 80, 140, 255).uv(u, w).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(full).normal(n, 0, 0, -1).endVertex();
            v.vertex(m, x0, y0, -0.01f).color(90, 80, 140, 255).uv(u, w).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(full).normal(n, 0, 0, -1).endVertex();
        }
    }

    /** Eases the head toward the camera when it is close and in front, back to straight ahead when not. */
    private static void look(BulletinEntity be, Direction f, BlockPos pos, Vec3 cam, float eye) {
        double dx = cam.x - (pos.getX() + 0.5), dy = cam.y - (pos.getY() + eye), dz = cam.z - (pos.getZ() + 0.5);
        float yaw = 0, pitch = 0;
        if (dx * dx + dy * dy + dz * dz < LOOK * LOOK) {
            float rel = Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-dx, dz)) - f.toYRot());
            if (Math.abs(rel) < 100) {
                yaw = Mth.clamp(rel, -HEAD_YAW, HEAD_YAW);
                pitch = Mth.clamp((float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz))), -HEAD_PITCH, HEAD_PITCH);
            }
        }
        be.headYaw += (yaw - be.headYaw) * EASE;
        be.headPitch += (pitch - be.headPitch) * EASE;
    }

    /** The champion as the game draws a player: skin, armor, held items. */
    private void statue(Minecraft mc, CineNetwork.Standing champ, Direction f, BulletinEntity be, BlockPos pos, float y, float partial, PoseStack pose, MultiBufferSource buf) {
        Statue t = BoardClient.statue(champ);
        float front = f.toYRot();
        t.moveTo(pos.getX() + 0.5, pos.getY() + y, pos.getZ() + 0.5, front, be.headPitch);
        t.yBodyRot = t.yBodyRotO = front;
        t.yHeadRot = t.yHeadRotO = front + be.headYaw;
        t.tickCount = (int) mc.level.getGameTime();
        EntityRenderDispatcher d = mc.getEntityRenderDispatcher();
        try {
            d.setRenderShadow(false);
            d.render(t, 0, 0, 0, front, partial, pose, buf, LightTexture.FULL_BRIGHT);
        } catch (RuntimeException ex) {
            broken = true;                                                                              // some mod's player layer cannot take a statue: the plain body from now on
            LogUtils.getLogger().error("[projector] the champion cannot be drawn with the player renderer; drawing the plain body", ex);
        } finally {
            d.setRenderShadow(mc.options.entityShadows().get());
        }
    }

    /** The fallback: the skin on the bare player model, no gear. */
    private void plain(CineNetwork.Standing champ, Direction f, BulletinEntity be, PoseStack pose, MultiBufferSource buf) {
        pose.mulPose(Axis.YP.rotationDegrees(180 - f.toYRot()));
        pose.scale(-0.9375f, -0.9375f, 0.9375f);
        pose.translate(0, -1.501, 0);
        PlayerModel<AbstractClientPlayer> m = "slim".equals(SoloHud.model(champ.id())) ? slim : wide;
        m.young = false;
        m.setAllVisible(true);
        m.head.yRot = m.hat.yRot = be.headYaw * Mth.DEG_TO_RAD;
        m.head.xRot = m.hat.xRot = be.headPitch * Mth.DEG_TO_RAD;
        m.renderToBuffer(pose, buf.getBuffer(RenderType.entityCutoutNoCull(SoloHud.skin(champ.id(), champ.name()))), LightTexture.FULL_BRIGHT,
                OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
    }
}
