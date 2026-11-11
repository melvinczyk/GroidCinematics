package com.groid.cinematics.added.antarchy.client.renderer;

import com.groid.cinematics.added.antarchy.fx.AntarchyProp;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.core.object.Color;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

/**
 * GROID: draws an {@link AntarchyProp}: its model by name (front +z, up +y), turned to its yaw and pitch, scaled by its size and stretched by its
 * length along y, translucent when it fades, with its glow texture as an emissive layer when it has one.
 */
public class AntarchyPropRenderer extends GeoEntityRenderer<AntarchyProp> {
    private static final Map<String, ResourceLocation> GLOW = new HashMap<>();
    private static final ResourceLocation NONE = rl("none");

    static ResourceLocation rl(String path) {
        return new ResourceLocation("groidcinematics", path);
    }

    public AntarchyPropRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new GeoModel<>() {
            @Override
            public ResourceLocation getModelResource(AntarchyProp e) {
                return rl("geo/antarchy/prop/" + e.model() + ".geo.json");
            }

            @Override
            public ResourceLocation getTextureResource(AntarchyProp e) {
                return rl("textures/antarchy/prop/" + e.model() + ".png");
            }

            @Override
            public ResourceLocation getAnimationResource(AntarchyProp e) {
                return rl("animations/antarchy/prop/" + e.model() + ".animation.json");
            }

            @Override
            public void setCustomAnimations(AntarchyProp e, long id, software.bernie.geckolib.core.animation.AnimationState<AntarchyProp> state) {
                var root = getAnimationProcessor().getBone("root");     // a prop's length stretches its "root" along y (never animated in scale)
                if (root != null && e.length() != 1F) root.setScaleY(e.length());
            }
        });
        this.shadowRadius = 0;
        addRenderLayer(new GeoRenderLayer<>(this) {
            @Override
            public void render(PoseStack pose, AntarchyProp e, BakedGeoModel baked, RenderType type, MultiBufferSource buffers, VertexConsumer buffer, float pt, int light, int overlay) {
                ResourceLocation g = GLOW.computeIfAbsent(e.model(), m -> {
                    ResourceLocation r = rl("textures/antarchy/prop/" + m + "_glow.png");
                    return Minecraft.getInstance().getResourceManager().getResource(r).isPresent() ? r : NONE;
                });
                if (g == NONE) return;
                float a = e.alpha(pt);
                RenderType eyes = RenderType.eyes(g);
                getRenderer().reRender(baked, pose, buffers, e, eyes, buffers.getBuffer(eyes), pt, 15728880, OverlayTexture.NO_OVERLAY, a, a, a, 1);
            }
        });
    }

    @Override
    public boolean shouldRender(AntarchyProp e, Frustum f, double x, double y, double z) {
        return !e.model().isEmpty();
    }

    @Override
    public RenderType getRenderType(AntarchyProp e, ResourceLocation texture, MultiBufferSource buffers, float pt) {
        return e.translucent() ? RenderType.entityTranslucent(texture) : RenderType.entityCutoutNoCull(texture);
    }

    @Override
    public Color getRenderColor(AntarchyProp e, float pt, int light) {
        return Color.ofRGBA(1F, 1F, 1F, e.alpha(pt));
    }

    @Override
    protected void applyRotations(AntarchyProp e, PoseStack pose, float age, float yaw, float pt) {
        pose.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp(pt, e.yRotO, e.getYRot())));
        pose.mulPose(Axis.XP.rotationDegrees(Mth.lerp(pt, e.xRotO, e.getXRot())));
    }

    @Override
    public void preRender(PoseStack pose, AntarchyProp e, BakedGeoModel model, MultiBufferSource buffers, VertexConsumer buffer, boolean isReRender, float pt, int light, int overlay, float r, float g, float b, float a) {
        this.scaleWidth = e.size();
        this.scaleHeight = e.size();
        super.preRender(pose, e, model, buffers, buffer, isReRender, pt, light, overlay, r, g, b, a);
    }
}
