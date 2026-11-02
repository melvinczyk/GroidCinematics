package com.groid.cinematics.added.archaion.client.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.groid.cinematics.added.archaion.Archaion;
import com.groid.cinematics.added.archaion.block.TeleporterBlock;
import com.groid.cinematics.added.archaion.block.TeleporterBlockEntity;
import com.groid.cinematics.added.archaion.block.TeleporterColor;
import java.text.DecimalFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class TeleporterRenderer
implements BlockEntityRenderer<TeleporterBlockEntity> {
    public static final ResourceLocation BEAM_LOCATION = Archaion.prefix("textures/entity/teleporter_beam.png");

    public TeleporterRenderer(BlockEntityRendererProvider.Context context) {
    }

    public void render(TeleporterBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        BlockState blockState = blockEntity.getBlockState();
        int colorArgb = ((TeleporterColor)((Object)blockState.getValue(TeleporterBlock.COLOR))).argb();
        boolean disabled = blockEntity.getCooldownTicks() > 0;
        float ageInTicks = (float)blockEntity.tickCount + partialTick;
        int maxHeight = blockEntity.maxHeight;
        int cooldown = blockEntity.getCooldownTicks();
        if (disabled) {
            Font font = Minecraft.getInstance().font;
            float height = 1.5f + Mth.sin((float)(ageInTicks * 0.1f)) * 0.1f;
            float scale = 0.05f;
            int light = 0xF000F0;
            poseStack.pushPose();
            poseStack.translate(0.5, (double)height, 0.5);
            poseStack.mulPose(Axis.YP.rotationDegrees(-Minecraft.getInstance().gameRenderer.getMainCamera().getYRot() + 180.0f));
            poseStack.translate(0.0, 0.0, 0.01);
            poseStack.scale(scale, -scale, scale);
            DecimalFormat format = new DecimalFormat("0.0");
            MutableComponent input = Component.literal((String)(format.format((float)cooldown / 20.0f) + "s"));
            float x = (float)(-font.width((FormattedText)input)) / 2.0f;
            font.drawInBatch8xOutline(input.getVisualOrderText(), x, 0.0f, colorArgb, -16633288, poseStack.last().pose(), buffer, light);
            poseStack.popPose();
        } else {
            float beamRadius = 0.25f + Mth.cos((float)(ageInTicks * 0.1f)) * 0.05f;
            float beamGlowRadius = 0.3f + Mth.sin((float)(ageInTicks * 0.1f)) * 0.1f;
            BeaconRenderer.renderBeaconBeam((PoseStack)poseStack, (MultiBufferSource)buffer, (ResourceLocation)BEAM_LOCATION, (float)1.0f, (float)(ageInTicks * 2.0f), (long)0L, (int)0, (int)maxHeight, new float[]{((colorArgb >> 16) & 255) / 255.0f, ((colorArgb >> 8) & 255) / 255.0f, (colorArgb & 255) / 255.0f}, (float)beamRadius, (float)beamGlowRadius);
        }
    }

    public boolean shouldRenderOffScreen(TeleporterBlockEntity blockEntity) {
        return true;
    }

    public int getViewDistance() {
        return 128;
    }

    public boolean shouldRender(TeleporterBlockEntity blockEntity, Vec3 cameraPosition) {
        return true;
    }

    public AABB getRenderBoundingBox(TeleporterBlockEntity blockEntity) {
        BlockPos pos = blockEntity.getBlockPos();
        return new AABB((double)pos.getX() - 1.0, (double)pos.getY(), (double)pos.getZ() - 1.0, (double)pos.getX() + 2.0, (double)(pos.getY() + blockEntity.maxHeight) + 1.0, (double)pos.getZ() + 2.0);
    }
}

