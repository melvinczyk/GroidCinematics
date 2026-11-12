package com.groid.cinematics.added.antarchy.client.renderer;

import com.groid.cinematics.added.antarchy.brain.AntPropEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/** GROID: draws an {@link AntPropEntity}: its model by name, turned to its yaw, pitch and roll, scaled. */
public class AntPropRenderer extends GeoEntityRenderer<AntPropEntity> {
    private static ResourceLocation rl(String path) {
        return new ResourceLocation("groidcinematics", path);
    }

    public AntPropRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new GeoModel<>() {
            @Override
            public ResourceLocation getModelResource(AntPropEntity e) {
                return rl("geo/antarchy/prop/" + e.model() + ".geo.json");
            }

            @Override
            public ResourceLocation getTextureResource(AntPropEntity e) {
                return rl("textures/antarchy/prop/" + e.texture() + ".png");
            }

            @Override
            public ResourceLocation getAnimationResource(AntPropEntity e) {
                return rl("animations/antarchy/prop/" + e.model() + ".animation.json");
            }
        });
        this.shadowRadius = 0;
    }

    @Override
    public boolean shouldRender(AntPropEntity e, Frustum f, double x, double y, double z) {
        return !e.model().isEmpty();
    }

    @Override
    public RenderType getRenderType(AntPropEntity e, ResourceLocation texture, MultiBufferSource buffers, float pt) {
        return e.translucent() ? RenderType.entityTranslucent(texture) : RenderType.entityCutoutNoCull(texture);
    }

    @Override
    protected int getBlockLightLevel(AntPropEntity e, BlockPos pos) {
        return e.bright() ? 15 : super.getBlockLightLevel(e, pos);
    }

    @Override
    protected void applyRotations(AntPropEntity e, PoseStack pose, float age, float yaw, float pt) {
        pose.mulPose(Axis.YP.rotationDegrees(180F - Mth.rotLerp(pt, e.yRotO, e.getYRot())));     // the models' front is north (-z), as a mob's
        pose.mulPose(Axis.XP.rotationDegrees(Mth.lerp(pt, e.xRotO, e.getXRot())));
        pose.mulPose(Axis.ZP.rotationDegrees(Mth.lerp(pt, e.rollO, e.roll())));
    }

    @Override
    public void preRender(PoseStack pose, AntPropEntity e, BakedGeoModel model, MultiBufferSource buffers, VertexConsumer buffer, boolean isReRender, float pt, int light, int overlay, float r, float g, float b, float a) {
        this.scaleHeight = e.scale();
        this.scaleWidth = e.scale();
        super.preRender(pose, e, model, buffers, buffer, isReRender, pt, light, overlay, r, g, b, a);
    }
}
