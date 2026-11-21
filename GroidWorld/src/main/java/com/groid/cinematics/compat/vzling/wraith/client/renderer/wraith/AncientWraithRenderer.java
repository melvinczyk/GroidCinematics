package com.groid.cinematics.compat.vzling.wraith.client.renderer.wraith;

import com.groid.cinematics.compat.vzling.wraith.client.model.wraith.AncientWraithModel;
import com.groid.cinematics.compat.vzling.wraith.config.AnkaMobsConfig;
import com.groid.cinematics.compat.vzling.wraith.entity.boss.AncientWraithEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;

@OnlyIn(Dist.CLIENT)
public class AncientWraithRenderer<T extends AncientWraithEntity> extends MobRenderer<T, AncientWraithModel<T>> {
    private static final float HALF_SQRT_3 = (float)(Math.sqrt(3.0D) / 2.0D);

    public AncientWraithRenderer(EntityRendererProvider.Context context) {
        super(context, new AncientWraithModel(context.bakeLayer(AncientWraithModel.LAYER_LOCATION)), 1.125F);
        this.addLayer(new AlphaItemInHandLayer(this, context.getItemInHandRenderer()));
        this.addLayer(new WraithHeartLayer<>(this, context.getItemRenderer()));
        this.addLayer(new SmashWarningLayer<>(this));
    }

    public @NotNull ResourceLocation getTextureLocation(@NotNull T entity) {
        return ResourceLocation.fromNamespaceAndPath("groidcinematics", "textures/anka/ancient_wraith.png");
    }

    public void scale(T entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(1.5F, 1.5F, 1.5F);
    }

    protected @Nullable RenderType getRenderType(@NotNull T livingEntity, boolean bodyVisible, boolean translucent, boolean glowing) {
        return RenderType.entityTranslucent(this.getTextureLocation(livingEntity));
    }

    public void render(@NotNull T entity, float entityYaw, float partialTicks, @NotNull PoseStack stack, @NotNull MultiBufferSource bufferSource, int light) {
        float retireAlpha = 1.0F;
        if (entity.updateRetire && entity.retireTick >= 40) {
            retireAlpha = Math.max(0.0F, 1.0F - ((float)entity.retireTick - 40.0F + partialTicks) / 25.0F);
        }

        if (!(retireAlpha <= 0.0F)) {
            ((AncientWraithModel)this.getModel()).alpha = retireAlpha;
            super.render(entity, entityYaw, partialTicks, stack, bufferSource, light);
            ((AncientWraithModel)this.getModel()).alpha = 1.0F;
            if (entity.deathTime > 20) {
                float deathProgress = ((float)entity.deathTime - 20.0F + partialTicks) / 70.0F;
                deathProgress = Math.min(deathProgress, 1.0F);
                float fadeOut = 1.0F;
                if (entity.deathTime >= 80) {
                    fadeOut = Math.max(0.0F, 1.0F - ((float)entity.deathTime - 80.0F + partialTicks) / 15.0F);
                }

                RandomSource randomSource = RandomSource.create(432L);
                VertexConsumer vertexConsumer = bufferSource.getBuffer(RenderType.lightning());
                stack.pushPose();
                stack.translate(0.0F, 1.5F, 0.0F);
                float beamCount = deathProgress * deathProgress * 30.0F;

                for(int n = 0; (float)n < beamCount; ++n) {
                    stack.mulPose(Axis.XP.rotationDegrees(randomSource.nextFloat() * 360.0F));
                    stack.mulPose(Axis.YP.rotationDegrees(randomSource.nextFloat() * 360.0F));
                    stack.mulPose(Axis.ZP.rotationDegrees(randomSource.nextFloat() * 360.0F));
                    stack.mulPose(Axis.XP.rotationDegrees(randomSource.nextFloat() * 360.0F));
                    stack.mulPose(Axis.YP.rotationDegrees(randomSource.nextFloat() * 360.0F));
                    stack.mulPose(Axis.ZP.rotationDegrees(randomSource.nextFloat() * 360.0F + deathProgress * 90.0F));
                    float length = randomSource.nextFloat() * 20.0F + 5.0F;
                    float width = randomSource.nextFloat() * 2.0F + 1.0F;
                    Matrix4f matrix4f = stack.last().pose();
                    int alpha = (int)(255.0F * fadeOut);
                    vertex01(vertexConsumer, matrix4f, alpha);
                    vertex2(vertexConsumer, matrix4f, length, width);
                    vertex3(vertexConsumer, matrix4f, length, width);
                    vertex01(vertexConsumer, matrix4f, alpha);
                    vertex3(vertexConsumer, matrix4f, length, width);
                    vertex4(vertexConsumer, matrix4f, length, width);
                    vertex01(vertexConsumer, matrix4f, alpha);
                    vertex4(vertexConsumer, matrix4f, length, width);
                    vertex2(vertexConsumer, matrix4f, length, width);
                }

                stack.popPose();
            }

        }
    }

    protected float getWhiteOverlayProgress(T entity, float partialTick) {
        return 0.0F;
    }

    protected float getFlipDegrees(T entity) {
        return 0.0F;
    }

    private static void vertex01(VertexConsumer vertexConsumer, Matrix4f matrix4f, int alpha) {
        vertexConsumer.vertex(matrix4f, 0.0F, 0.0F, 0.0F).color(255, 255, 255, alpha).endVertex();
    }

    private static void vertex2(VertexConsumer vertexConsumer, Matrix4f matrix4f, float length, float width) {
        vertexConsumer.vertex(matrix4f, -HALF_SQRT_3 * width, length, -0.5F * width).color(100, 150, 255, 0).endVertex();
    }

    private static void vertex3(VertexConsumer vertexConsumer, Matrix4f matrix4f, float length, float width) {
        vertexConsumer.vertex(matrix4f, HALF_SQRT_3 * width, length, -0.5F * width).color(100, 150, 255, 0).endVertex();
    }

    private static void vertex4(VertexConsumer vertexConsumer, Matrix4f matrix4f, float length, float width) {
        vertexConsumer.vertex(matrix4f, 0.0F, length, width).color(100, 150, 255, 0).endVertex();
    }
}
