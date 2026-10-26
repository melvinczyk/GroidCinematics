package com.groid.cinematics.compat.alexscaves.tremorzilla.client;

import com.github.alexmodguy.alexscaves.client.model.TremorzillaBeamModel;
import com.github.alexmodguy.alexscaves.client.render.ACRenderTypes;
import com.groid.cinematics.compat.alexscaves.tremorzilla.TremorPower;
import com.groid.cinematics.gear.armor.power.Moving;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.joml.Matrix3f;
import org.joml.Matrix4f;

import java.util.HashMap;
import java.util.Map;

/**
 * The Tremorzilla armor's Atomic Beam ({@link TremorPower}), drawn out of the wearer's open jaw along their look to the first block, the
 * way Alex's Caves draws the Tremorzilla's own (TremorzillaRenderer#renderBeam: its inner and outer beam textures on its own beam render
 * type, its beam-end model where it lands), at the size of a mouth. Shown for every wearer in the {@code tremor_beam} move.
 */
public final class TremorArmorBeam {
    private static final ResourceLocation INNER = tex("tremorzilla_beam_inner"), OUTER = tex("tremorzilla_beam_outer");
    private static final ResourceLocation[] END = {tex("tremorzilla_beam_end_0"), tex("tremorzilla_beam_end_1"), tex("tremorzilla_beam_end_2")};
    /** The beam's width at full (the mob's is 1.5 at its size). */
    private static final float WIDTH = 0.42F;
    private static TremorzillaBeamModel endModel;
    /** When each wearer's beam began (client ticks), to swell it in. */
    private static final Map<Integer, Integer> SINCE = new HashMap<>();

    private TremorArmorBeam() {}

    private static ResourceLocation tex(String name) {
        return new ResourceLocation("alexscaves", "textures/entity/tremorzilla/" + name + ".png");
    }

    @SubscribeEvent
    public static void render(RenderLevelStageEvent e) {
        if (e.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return;
        float pt = e.getPartialTick();
        Vec3 cam = e.getCamera().getPosition();
        MultiBufferSource.BufferSource buffers = mc.renderBuffers().bufferSource();
        boolean any = false;
        for (Player p : mc.level.players()) {
            if (!Moving.of(p).equals("tremor_beam") || p.distanceToSqr(cam) > 128 * 128) {
                SINCE.remove(p.getId());
                continue;
            }
            int since = SINCE.computeIfAbsent(p.getId(), k -> p.tickCount);
            float grow = Mth.clamp((p.tickCount - since + pt) / 5F, 0F, 1F);
            Vec3 dir = p.getViewVector(pt);
            Vec3 from = TremorPower.mouth(p, pt);
            // the wearer's own beam, seen from inside their head, starts a little ahead so it does not fill the screen
            if (p == mc.getCameraEntity() && mc.options.getCameraType().isFirstPerson()) from = from.add(dir.scale(0.6));
            HitResult hit = mc.level.clip(new ClipContext(from, from.add(dir.scale(40)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
            Vec3 to = hit.getType() == HitResult.Type.MISS ? from.add(dir.scale(40)) : hit.getLocation();
            draw(e.getPoseStack(), buffers, from.subtract(cam), to.subtract(from), p.tickCount + pt, WIDTH * grow);
            any = true;
        }
        if (any) buffers.endBatch();
    }

    /** As TremorzillaRenderer turns its beam: from {@code at}, along {@code ray}, its inner and outer tubes, the end on the far end. */
    private static void draw(PoseStack pose, MultiBufferSource buffers, Vec3 at, Vec3 ray, float age, float width) {
        float length = (float) ray.length();
        Vec3 d = ray.normalize();
        float xRot = (float) Math.acos(d.y), yRot = (float) Math.atan2(d.z, d.x);
        pose.pushPose();
        pose.translate(at.x + Math.sin(age * 4F) * 0.02, at.y + Math.sin(age * 4F + 1.2F) * 0.02, at.z + Math.sin(age * 4F + 2.4F) * 0.02);
        pose.mulPose(Axis.YP.rotationDegrees((Mth.HALF_PI - yRot) * Mth.RAD_TO_DEG));
        pose.mulPose(Axis.XP.rotationDegrees((-Mth.HALF_PI + xRot) * Mth.RAD_TO_DEG));
        pose.mulPose(Axis.ZP.rotationDegrees(45F));
        tube(pose, buffers.getBuffer(ACRenderTypes.getTremorzillaBeam(INNER, false)), age, width, length, true);
        tube(pose, buffers.getBuffer(ACRenderTypes.getTremorzillaBeam(OUTER, false)), age, width + 0.08F, length, false);
        if (endModel == null) endModel = new TremorzillaBeamModel();
        pose.pushPose();
        pose.translate(0, 0, length - 0.5F);
        pose.mulPose(Axis.ZP.rotationDegrees(45F));
        pose.mulPose(Axis.XP.rotationDegrees(90F));
        pose.scale(width, width, width);
        endModel.resetToDefaultPose();
        endModel.renderToBuffer(pose, buffers.getBuffer(ACRenderTypes.getTremorzillaBeam(END[(int) (age / 2) % 3], false)), 240, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
        pose.popPose();
        pose.popPose();
    }

    private static void tube(PoseStack pose, VertexConsumer vc, float age, float width, float length, boolean inner) {
        int sides = inner ? 4 : 8;
        float v = age * -0.25F * (inner ? 0.5F : 1F);
        float v1 = v + length * (inner ? 0.5F : 0.15F);
        float endAlpha = inner ? 1F : 0F;
        float x0 = -width, y0 = 0, u0 = 0;
        PoseStack.Pose last = pose.last();
        Matrix4f m = last.pose();
        Matrix3f n = last.normal();
        for (int j = 0; j <= sides; j++) {
            float x1 = Mth.cos(Mth.PI + j * Mth.TWO_PI / sides) * width, y1 = Mth.sin(Mth.PI + j * Mth.TWO_PI / sides) * width, u1 = j + 1F;
            vc.vertex(m, x0 * 0.55F, y0 * 0.55F, 0).color(1F, 1F, 1F, 1F).uv(u0, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(240).normal(n, 0, -1, 0).endVertex();
            vc.vertex(m, x0, y0, length).color(1F, 1F, 1F, endAlpha).uv(u0, v1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(240).normal(n, 0, -1, 0).endVertex();
            vc.vertex(m, x1, y1, length).color(1F, 1F, 1F, endAlpha).uv(u1, v1).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(240).normal(n, 0, -1, 0).endVertex();
            vc.vertex(m, x1 * 0.55F, y1 * 0.55F, 0).color(1F, 1F, 1F, 1F).uv(u1, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(240).normal(n, 0, -1, 0).endVertex();
            x0 = x1;
            y0 = y1;
            u0 = u1;
        }
    }
}
