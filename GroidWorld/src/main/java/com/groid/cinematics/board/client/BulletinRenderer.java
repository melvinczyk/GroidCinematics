package com.groid.cinematics.board.client;

import com.groid.cinematics.board.BulletinEntity;
import com.groid.cinematics.core.net.CineNetwork;
import com.groid.cinematics.solo.client.SoloHud;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.logging.LogUtils;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.LevelRenderer;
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

/**
 * The champion's plinth: the champion (rank 1 of the standings, once they hold a record) standing on it life-size in the gear they last wore,
 * drawn by the game's own player renderer. They turn their head, a little and slowly, toward whoever comes close. Their name and score are cut
 * into the plinth's front; "Unclaimed" until someone holds a record. Nothing glows or moves beyond that.
 */
public class BulletinRenderer implements BlockEntityRenderer<BulletinEntity> {
    private static final double LOOK = 10;
    private static final float HEAD_YAW = 50, HEAD_PITCH = 25, EASE = 0.06f;
    private static boolean broken;
    private final PlayerModel<AbstractClientPlayer> wide, slim;

    public BulletinRenderer(BlockEntityRendererProvider.Context c) {
        wide = new PlayerModel<>(c.bakeLayer(ModelLayers.PLAYER), false);
        slim = new PlayerModel<>(c.bakeLayer(ModelLayers.PLAYER_SLIM), true);
    }

    @Override
    public int getViewDistance() {
        return 64;
    }

    @Override
    public void render(BulletinEntity be, float partial, PoseStack pose, MultiBufferSource buf, int light, int overlay) {
        Minecraft mc = Minecraft.getInstance();
        Direction f = be.getBlockState().getValue(HorizontalDirectionalBlock.FACING);
        BlockPos pos = be.getBlockPos();
        CineNetwork.Standing champ = BoardClient.champion();
        engrave(mc.font, champ, f, pose, buf, LevelRenderer.getLightColor(mc.level, pos.relative(f)));
        if (champ == null) return;
        look(be, f, pos, mc.gameRenderer.getMainCamera().getPosition());
        int lit = LevelRenderer.getLightColor(mc.level, pos.above());
        pose.pushPose();
        pose.translate(0.5, 1, 0.5);
        if (broken) plain(champ, f, be, pose, buf, lit);
        else statue(mc, champ, f, be, pos, partial, pose, buf, lit);
        pose.popPose();
    }

    /** The name, and the score under it, cut into the front of the column. */
    private static void engrave(Font font, CineNetwork.Standing champ, Direction f, PoseStack pose, MultiBufferSource buf, int light) {
        pose.pushPose();
        pose.translate(0.5, 0, 0.5);
        pose.mulPose(Axis.YP.rotationDegrees(-f.toYRot()));                                            // +z is the front
        pose.translate(0, 0.66, 6 / 16f + 0.002f);
        String name = champ == null ? "Unclaimed" : champ.name();
        float k = Math.min(1 / 110f, 0.66f / Math.max(1, font.width(name)));
        pose.pushPose();
        pose.scale(k, -k, k);
        text(font, pose, buf, name, -font.width(name) / 2f, 0, champ == null ? 0x8A8478 : 0xE8C25A, light);
        pose.popPose();
        if (champ != null) {
            String sc = champ.score() + (champ.score() == 1 ? " point" : " points");
            float k2 = 1 / 190f;
            pose.translate(0, -0.13, 0);
            pose.scale(k2, -k2, k2);
            text(font, pose, buf, sc, -font.width(sc) / 2f, 0, 0xB8B0A0, light);
        }
        pose.popPose();
    }

    private static void text(Font font, PoseStack pose, MultiBufferSource buf, String s, float x, float y, int color, int light) {
        font.drawInBatch(s, x, y, 0xFF000000 | color, false, pose.last().pose(), buf, Font.DisplayMode.POLYGON_OFFSET, 0, light);
    }

    /** Eases the head toward the camera when it is close and in front, back to straight ahead when not. */
    private static void look(BulletinEntity be, Direction f, BlockPos pos, Vec3 cam) {
        double dx = cam.x - (pos.getX() + 0.5), dy = cam.y - (pos.getY() + 2.62), dz = cam.z - (pos.getZ() + 0.5);
        float yaw = 0, pitch = 0;
        if (dx * dx + dy * dy + dz * dz < LOOK * LOOK) {
            float rel = Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(-dx, dz)) - f.toYRot());
            if (Math.abs(rel) < 100) {                                                                // never over the shoulder
                yaw = Mth.clamp(rel, -HEAD_YAW, HEAD_YAW);
                pitch = Mth.clamp((float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz))), -HEAD_PITCH, HEAD_PITCH);
            }
        }
        be.headYaw += (yaw - be.headYaw) * EASE;
        be.headPitch += (pitch - be.headPitch) * EASE;
    }

    /** The champion as the game draws a player: skin, armor, held items. */
    private void statue(Minecraft mc, CineNetwork.Standing champ, Direction f, BulletinEntity be, BlockPos pos, float partial, PoseStack pose, MultiBufferSource buf, int light) {
        Statue t = BoardClient.statue(champ);
        float front = f.toYRot();
        t.moveTo(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5, front, be.headPitch);
        t.yBodyRot = t.yBodyRotO = front;
        t.yHeadRot = t.yHeadRotO = front + be.headYaw;
        t.tickCount = (int) mc.level.getGameTime();                                                   // the idle breathing of the arms
        EntityRenderDispatcher d = mc.getEntityRenderDispatcher();
        try {
            d.setRenderShadow(false);
            d.render(t, 0, 0, 0, front, partial, pose, buf, light);
        } catch (RuntimeException ex) {
            broken = true;                                                                              // some mod's player layer cannot take a statue: the plain body from now on
            LogUtils.getLogger().error("[board] the champion statue cannot be drawn with the player renderer; drawing the plain body", ex);
        } finally {
            d.setRenderShadow(mc.options.entityShadows().get());
        }
    }

    /** The fallback: the skin on the bare player model, no gear. */
    private void plain(CineNetwork.Standing champ, Direction f, BulletinEntity be, PoseStack pose, MultiBufferSource buf, int light) {
        pose.mulPose(Axis.YP.rotationDegrees(180 - f.toYRot()));
        pose.scale(-0.9375f, -0.9375f, 0.9375f);                                                      // as the player renderer scales
        pose.translate(0, -1.501, 0);
        PlayerModel<AbstractClientPlayer> m = "slim".equals(SoloHud.model(champ.id())) ? slim : wide;
        m.young = false;
        m.setAllVisible(true);
        m.head.yRot = m.hat.yRot = be.headYaw * Mth.DEG_TO_RAD;
        m.head.xRot = m.hat.xRot = be.headPitch * Mth.DEG_TO_RAD;
        m.renderToBuffer(pose, buf.getBuffer(RenderType.entityCutoutNoCull(SoloHud.skin(champ.id(), champ.name()))), light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
    }
}
