package com.groid.cinematics.compat.azazel.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.compat.azazel.SkyWheel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.joml.Matrix4f;

/**
 * Draws the Chariot's wheel in the Nether sky ({@link SkyWheel}): a crimson rim, twelve spokes and a gilded hub with the count of Apex bosses still standing,
 * hung far off in the direction of the Mansion and turning slowly, always facing the viewer. Drawn with the sky (behind everything), geometry only: one
 * additive pass of a few dozen quads.
 */
public final class SkyWheelRenderer {
    private static final ResourceLocation GLOW = GroidCinematics.id("textures/entity/hand/vfx/fx_glow.png");
    private static final ResourceLocation BEAM = GroidCinematics.id("textures/entity/hand/vfx/fx_beam.png");
    private static volatile SkyWheel.Show show = new SkyWheel.Show(false, 0, 0, 0, false);

    private SkyWheelRenderer() {}

    public static void set(SkyWheel.Show s) {
        show = s;
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent e) {
        SkyWheel.Show s = show;
        Minecraft mc = Minecraft.getInstance();
        if (!s.on() || e.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS || mc.level == null || mc.level.dimension() != Level.NETHER && !s.anywhere()) return;
        Vec3 cam = e.getCamera().getPosition();
        Vec3 to = new Vec3(s.x() + 0.5 - cam.x, 0, s.z() + 0.5 - cam.z);
        if (to.lengthSqr() < 1) to = new Vec3(0, 0, 1);
        Vec3 dir = to.normalize();
        double dist = 130;
        Vec3 c = dir.scale(dist).add(0, 70, 0);                            // camera-relative: far off toward the Mansion, high in the sky
        Vec3 fwd = c.normalize().scale(-1);
        Vec3 right = new Vec3(0, 1, 0).cross(fwd).normalize(), up = fwd.cross(right).normalize();
        float time = (mc.level.getGameTime() % 24000L + e.getPartialTick()) * 0.004F;
        PoseStack pose = e.getPoseStack();
        MultiBufferSource.BufferSource buf = mc.renderBuffers().bufferSource();
        Matrix4f m = pose.last().pose();
        float fogStart = com.mojang.blaze3d.systems.RenderSystem.getShaderFogStart(), fogEnd = com.mojang.blaze3d.systems.RenderSystem.getShaderFogEnd();
        com.mojang.blaze3d.systems.RenderSystem.setShaderFogStart(Float.MAX_VALUE);          // the Nether's fog would swallow it; it hangs in the sky past the fog
        com.mojang.blaze3d.systems.RenderSystem.setShaderFogEnd(Float.MAX_VALUE);
        VertexConsumer v = buf.getBuffer(RenderType.entityTranslucentEmissive(BEAM));   // blended, not added: it must read against the bright fog
        double R = 52, w = 7.0;
        int seg = 36;
        for (int i = 0; i < seg; i++) {                                   // the rim
            double a0 = time + i * Math.PI * 2 / seg, a1 = time + (i + 1) * Math.PI * 2 / seg;
            Vec3 o0 = c.add(right.scale(Math.cos(a0) * R)).add(up.scale(Math.sin(a0) * R)), o1 = c.add(right.scale(Math.cos(a1) * R)).add(up.scale(Math.sin(a1) * R));
            Vec3 i0 = c.add(right.scale(Math.cos(a0) * (R - w))).add(up.scale(Math.sin(a0) * (R - w))), i1 = c.add(right.scale(Math.cos(a1) * (R - w))).add(up.scale(Math.sin(a1) * (R - w)));
            quad(m, v, i0, o0, o1, i1, 0.62F, 0.03F, 0.05F);
        }
        for (int i = 0; i < 12; i++) {                                    // the spokes
            double a = time + i * Math.PI / 6;
            Vec3 d = right.scale(Math.cos(a)).add(up.scale(Math.sin(a))), side = right.scale(-Math.sin(a)).add(up.scale(Math.cos(a))).scale(1.6);
            Vec3 a0 = c.add(d.scale(8)), a1 = c.add(d.scale(R - w));
            quad(m, v, a0.subtract(side), a0.add(side), a1.add(side), a1.subtract(side), 0.45F, 0.02F, 0.03F);
        }
        buf.endBatch(RenderType.entityTranslucentEmissive(BEAM));
        VertexConsumer g = buf.getBuffer(RenderType.entityTranslucentEmissive(GLOW));          // the hub
        quad(m, g, c.add(right.scale(-11)).add(up.scale(-11)), c.add(right.scale(11)).add(up.scale(-11)), c.add(right.scale(11)).add(up.scale(11)), c.add(right.scale(-11)).add(up.scale(11)), 1F, 0.62F, 0.15F);
        buf.endBatch(RenderType.entityTranslucentEmissive(GLOW));
        // the count, on the hub
        String n = Integer.toString(s.left());
        Font font = mc.font;
        pose.pushPose();
        pose.translate(c.x + fwd.x * 0.5, c.y + fwd.y * 0.5, c.z + fwd.z * 0.5);
        pose.mulPose(e.getCamera().rotation());
        pose.scale(-0.9F, -0.9F, 0.9F);
        font.drawInBatch(n, -font.width(n) / 2F, -4, 0xFF2A0A08, false, pose.last().pose(), buf, Font.DisplayMode.SEE_THROUGH, 0, 0xF000F0);
        pose.popPose();
        buf.endBatch();
        com.mojang.blaze3d.systems.RenderSystem.setShaderFogStart(fogStart);
        com.mojang.blaze3d.systems.RenderSystem.setShaderFogEnd(fogEnd);
    }

    private static void quad(Matrix4f m, VertexConsumer v, Vec3 p0, Vec3 p1, Vec3 p2, Vec3 p3, float r, float g, float b) {
        for (Vec3[] q : new Vec3[][]{{p0, p1, p2, p3}, {p3, p2, p1, p0}}) {
            v.vertex(m, (float) q[0].x, (float) q[0].y, (float) q[0].z).color(r, g, b, 0.95F).uv(0, 0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(0xF000F0).normal(0, 1, 0).endVertex();
            v.vertex(m, (float) q[1].x, (float) q[1].y, (float) q[1].z).color(r, g, b, 0.95F).uv(1, 0).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(0xF000F0).normal(0, 1, 0).endVertex();
            v.vertex(m, (float) q[2].x, (float) q[2].y, (float) q[2].z).color(r, g, b, 0.95F).uv(1, 1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(0xF000F0).normal(0, 1, 0).endVertex();
            v.vertex(m, (float) q[3].x, (float) q[3].y, (float) q[3].z).color(r, g, b, 0.95F).uv(0, 1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(0xF000F0).normal(0, 1, 0).endVertex();
        }
    }
}
