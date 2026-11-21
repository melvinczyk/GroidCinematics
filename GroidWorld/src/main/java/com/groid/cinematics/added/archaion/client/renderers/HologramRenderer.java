package com.groid.cinematics.added.archaion.client.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.groid.cinematics.added.archaion.block.HologramBlockEntity;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class HologramRenderer
implements BlockEntityRenderer<HologramBlockEntity> {
    private final Font font;

    public HologramRenderer(BlockEntityRendererProvider.Context context) {
        this.font = Minecraft.getInstance().font;
    }

    public void render(HologramBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        int maxWidth = 160;
        float height = 1.5f + Mth.sin((float)(((float)blockEntity.clientTicks + partialTick) * 0.1f)) * 0.1f;
        int light = 0xF000F0;
        if (blockEntity.getText().isEmpty()) {
            return;
        }
        List<FormattedCharSequence> lines = this.font.split((FormattedText)Component.translatable((String)blockEntity.getText()), maxWidth);
        if (lines.isEmpty()) {
            return;
        }
        float distance = (float)Minecraft.getInstance().player.position().distanceTo(Vec3.atCenterOf((Vec3i)blockEntity.getBlockPos()).add(0.0, (double)height - 0.5, 0.0));
        double nearest = 2.0;
        double furthest = 6.0;
        float alpha = (float)Mth.clamp((furthest - (double)distance) / (furthest - nearest), 0.0, 1.0);
        int color = HologramRenderer.applyAlpha(blockEntity.getTextColor(), alpha);
        int outlineColor = HologramRenderer.applyAlpha(143928, alpha);
        if (alpha > 0.0f) {
            float scale = 0.02f;
            float yRot = Minecraft.getInstance().gameRenderer.getMainCamera().getYRot();
            poseStack.pushPose();
            poseStack.translate(0.5, (double)height, 0.5);
            poseStack.mulPose(Axis.YP.rotationDegrees(-yRot + 180.0f));
            poseStack.translate(0.0, 0.0, 0.01);
            poseStack.scale(scale, -scale, scale);
            float maxLineWidth = 0.0f;
            for (FormattedCharSequence line : lines) {
                maxLineWidth = Math.max(maxLineWidth, (float)this.font.width(line));
            }
            int n = lines.size();
            Objects.requireNonNull(this.font);
            float totalHeight = n * 9;
            float x = -maxLineWidth / 2.0f;
            float y = -totalHeight;
            for (FormattedCharSequence line : lines) {
                float lineX = x + (maxLineWidth - (float)this.font.width(line)) / 2.0f;
                this.font.drawInBatch8xOutline(line, lineX, y, color, outlineColor, poseStack.last().pose(), buffer, light);
                Objects.requireNonNull(this.font);
                y += 9.0f;
            }
            poseStack.popPose();
            poseStack.pushPose();
            poseStack.translate(0.5, 0.5, 0.5);
            poseStack.mulPose(Axis.YP.rotationDegrees(-yRot));
            float r = (float)(color >> 16 & 0xFF) / 255.0f;
            float g = (float)(color >> 8 & 0xFF) / 255.0f;
            float b = (float)(color & 0xFF) / 255.0f;
            int segments = 8;
            float halfAngle = (float)Math.toRadians(60.0);
            float radius = 2.0f;
            VertexConsumer consumer = buffer.getBuffer(RenderType.debugQuads());
            for (int i = 0; i < segments; ++i) {
                float angleA = -halfAngle + 2.0f * halfAngle * ((float)i / (float)segments);
                float angleB = -halfAngle + 2.0f * halfAngle * ((float)(i + 1) / (float)segments);
                float xA = (float)Math.sin(angleA) * radius;
                float yA = (float)Math.cos(angleA) * radius;
                float xB = (float)Math.sin(angleB) * radius;
                float yB = (float)Math.cos(angleB) * radius;
                consumer.vertex(poseStack.last().pose(), 0.0f, 0.0f, 0.0f).color(r, g, b, alpha).endVertex();
                consumer.vertex(poseStack.last().pose(), xA, yA, 0.0f).color(r, g, b, 0.0f).endVertex();
                consumer.vertex(poseStack.last().pose(), xB, yB, 0.0f).color(r, g, b, 0.0f).endVertex();
                consumer.vertex(poseStack.last().pose(), xB, yB, 0.0f).color(r, g, b, 0.0f).endVertex();
            }
            poseStack.popPose();
        }
    }

    public static int applyAlpha(int argb, float alpha) {
        int a = (int)(255.0f * Mth.clamp(alpha, 0.0f, 1.0f));
        return argb & 0xFFFFFF | a << 24;
    }

    public boolean shouldRenderOffScreen(HologramBlockEntity blockEntity) {
        return true;
    }

    public int getViewDistance() {
        return 128;
    }

    public boolean shouldRender(HologramBlockEntity blockEntity, Vec3 cameraPosition) {
        return true;
    }

    public AABB getRenderBoundingBox(HologramBlockEntity blockEntity) {
        BlockPos pos = blockEntity.getBlockPos();
        return new AABB((double)pos.getX() - 1.0, (double)pos.getY(), (double)pos.getZ() - 1.0, (double)pos.getX() + 2.0, (double)pos.getY() + 4.0, (double)pos.getZ() + 2.0);
    }
}

