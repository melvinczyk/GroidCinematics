package com.groid.cinematics.compat.vzling.wraith.client.renderer.wraith;

import com.groid.cinematics.compat.vzling.wraith.client.model.wraith.AncientWraithModel;
import com.groid.cinematics.compat.vzling.wraith.config.AnkaMobsConfig;
import com.groid.cinematics.compat.vzling.wraith.entity.boss.AncientWraithEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;

@OnlyIn(Dist.CLIENT)
public class SmashWarningLayer<T extends AncientWraithEntity> extends RenderLayer<T, AncientWraithModel<T>> {
    private static final Map<Integer, Float> STARTS = new HashMap();
    private static final ResourceLocation WARNING_TEXTURE = ResourceLocation.withDefaultNamespace("textures/misc/white.png");

    public SmashWarningLayer(AncientWraithRenderer<T> renderer) {
        super(renderer);
    }

    public void render(@NotNull PoseStack poseStack, @NotNull MultiBufferSource buffer, int packedLight, @NotNull T entity, float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        if (AnkaMobsConfig.SMASH_WARING.get()) {
            boolean isSmash = entity.isUsingSkill() && entity.getSkillType() == 0;
            boolean isSpin = entity.isUsingSkill() && entity.getSkillType() == 4;
            if (!isSmash && !isSpin) {
                STARTS.remove(entity.getId());
                return;
            }

            if (!STARTS.containsKey(entity.getId())) {
                STARTS.put(entity.getId(), ageInTicks);
            }

            float t = ageInTicks - STARTS.get(entity.getId());
            float grow = Mth.clamp(t / 10.0F, 0.0F, 1.0F);
            float fade;
            if (isSmash) {
                fade = 1.0F - Mth.clamp((t - 40.0F) / 10.0F, 0.0F, 1.0F);
            } else {
                fade = 1.0F - Mth.clamp((t - 85.0F) / 10.0F, 0.0F, 1.0F);
            }

            if (grow <= 0.0F || fade <= 0.0F) {
                return;
            }

            poseStack.pushPose();
            poseStack.scale(2.5F, 2.0F, 1.5F);
            poseStack.translate(0.0F, 0.75F, 0.0F);
            float w = entity.getBbWidth();
            float half = w * 0.5F;
            float length = w * 2.0F * grow;
            int r = AnkaMobsConfig.SMASH_WARNING_R.get();
            int g = AnkaMobsConfig.SMASH_WARNING_G.get();
            int b = AnkaMobsConfig.SMASH_WARNING_B.get();
            int aNear = (int)(0.9F * fade * 255.0F);
            Matrix4f pose = poseStack.last().pose();
            VertexConsumer vc = buffer.getBuffer(RenderType.entityTranslucentEmissive(WARNING_TEXTURE));
            this.vertex(vc, pose, -0.05F, 0.0F, 0.0F, 0.0F, 0.0F, r, g, b, aNear);
            this.vertex(vc, pose, 0.05F, 0.0F, 0.0F, 1.0F, 0.0F, r, g, b, aNear);
            this.vertex(vc, pose, half, 0.0F, -length, 1.0F, 1.0F, r, g, b, 0);
            this.vertex(vc, pose, -half, 0.0F, -length, 0.0F, 1.0F, r, g, b, 0);
            poseStack.popPose();
        }

    }

    private void vertex(VertexConsumer vc, Matrix4f pose, float x, float y, float z, float u, float v, int r, int g, int b, int a) {
        vc.vertex(pose, x, y, z).color(r, g, b, a).uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(15728880).normal(0.0F, 1.0F, 0.0F).endVertex();
    }
}
