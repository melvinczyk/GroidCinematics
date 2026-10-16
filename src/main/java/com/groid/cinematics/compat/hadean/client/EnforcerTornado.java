package com.groid.cinematics.compat.hadean.client;

import com.groid.cinematics.gear.armor.power.Moving;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.event.RenderPlayerEvent;
import vzling.hadean.breathe.client.model.entity.FlameTornadoModel;

/**
 * The Enforcer's flame tornado (Hadean Breathe's own model and texture, as its FlameTornadoLayer draws it round him) round a wearer of his
 * armor while their spin turns: faded in and out, translucent, full bright.
 */
public final class EnforcerTornado {
    private static final ResourceLocation TEXTURE = new ResourceLocation("hadean_breathe", "textures/entity/flame_tornado.png");
    private static FlameTornadoModel<Player> model;
    private static final java.util.Map<Integer, Integer> SINCE = new java.util.HashMap<>();

    private EnforcerTornado() {}

    public static void render(RenderPlayerEvent.Post e) {
        Player p = e.getEntity();
        if (!Moving.of(p).equals("enforcer_spin")) {
            SINCE.remove(p.getId());
            return;
        }
        if (model == null) {
            try {
                model = new FlameTornadoModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(FlameTornadoModel.LAYER_LOCATION));
            } catch (Exception ex) {
                return;
            }
        }
        int start = SINCE.computeIfAbsent(p.getId(), k -> p.tickCount);
        float t = p.tickCount - start + e.getPartialTick();
        float alpha = Mth.clamp(Math.min(t / 10F, (80F - t) / 10F), 0, 1) * 0.75F;
        if (alpha <= 0) return;
        PoseStack pose = e.getPoseStack();
        pose.pushPose();
        // the living renderer's own space (the layer is drawn in it): turned with the body, flipped, lifted
        pose.mulPose(Axis.YP.rotationDegrees(180F - Mth.rotLerp(e.getPartialTick(), p.yBodyRotO, p.yBodyRot)));
        pose.scale(-1, -1, 1);
        pose.translate(0, -1.501, 0);
        pose.translate(0, 1.5, 0);
        pose.scale(1.25F, 1.25F, 1.25F);
        pose.translate(0, -1.5, 0);
        model.setupAnim(p, 0, 0, p.tickCount + e.getPartialTick(), 0, 0);
        var consumer = e.getMultiBufferSource().getBuffer(RenderType.entityTranslucentEmissive(TEXTURE));
        model.renderToBuffer(pose, consumer, 0xF000F0, OverlayTexture.NO_OVERLAY, 1, 1, 1, alpha);
        pose.popPose();
    }
}
