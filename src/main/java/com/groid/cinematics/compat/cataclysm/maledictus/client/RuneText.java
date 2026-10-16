package com.groid.cinematics.compat.cataclysm.maledictus.client;

import com.groid.cinematics.cinema.client.SceneCtx;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

/** Runes (Elder Futhark, in the game's own font) standing in the world, centred on a point, facing the scene's front. */
final class RuneText {
    private RuneText() {}

    static void draw(PoseStack pose, MultiBufferSource.BufferSource buffers, Vec3 cam, SceneCtx c, Vec3 at, String text, float scale, int rgb, float alpha) {
        if (alpha <= 0.01F || text.isEmpty()) return;
        Font font = Minecraft.getInstance().font;
        pose.pushPose();
        pose.translate(at.x - cam.x, at.y - cam.y, at.z - cam.z);
        pose.mulPose(Axis.YP.rotationDegrees((float) (-Mth.atan2(-c.front.x, c.front.z) * Mth.RAD_TO_DEG)));
        pose.scale(scale, -scale, scale);
        Component line = Component.literal(text);
        pose.translate(-font.width(line) / 2F, -4F, 0);
        int al = Mth.clamp((int) (255 * alpha), 4, 255);
        font.drawInBatch(line, 0, 0, (al << 24) | rgb, false, pose.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
        buffers.endBatch();
        pose.popPose();
    }
}
