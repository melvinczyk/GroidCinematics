package com.groid.cinematics.added.kotm.client.fx;

import com.groid.cinematics.added.kotm.fx.KotmPropEntity;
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
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

/** GROID: draws a {@link KotmPropEntity}: its model by name, turned to its yaw and pitch, scaled, with its glow texture as an eyes layer when it has one. */
public class KotmPropRenderer extends GeoEntityRenderer<KotmPropEntity> {
    private static final Map<String, ResourceLocation> GLOW = new HashMap<>();

    static ResourceLocation rl(String path) {
        return new ResourceLocation("groidcinematics", path);
    }

    public KotmPropRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new GeoModel<>() {
            @Override
            public ResourceLocation getModelResource(KotmPropEntity e) {
                return rl("geo/kotm/prop/" + e.model() + ".geo.json");
            }

            @Override
            public ResourceLocation getTextureResource(KotmPropEntity e) {
                return rl("textures/kotm/prop/" + e.model() + ".png");
            }

            @Override
            public ResourceLocation getAnimationResource(KotmPropEntity e) {
                return rl("animations/kotm/prop/" + e.model() + ".animation.json");
            }
        });
        this.shadowRadius = 0;
        addRenderLayer(new GeoRenderLayer<>(this) {
            @Override
            public void render(PoseStack pose, KotmPropEntity e, BakedGeoModel baked, RenderType type, MultiBufferSource buffers, VertexConsumer buffer, float pt, int light, int overlay) {
                ResourceLocation g = GLOW.computeIfAbsent(e.model(), m -> {
                    ResourceLocation r = rl("textures/kotm/prop/" + m + "_glow.png");
                    return Minecraft.getInstance().getResourceManager().getResource(r).isPresent() ? r : rl("none");
                });
                if (g.getPath().equals("none")) return;
                RenderType eyes = RenderType.eyes(g);
                getRenderer().reRender(baked, pose, buffers, e, eyes, buffers.getBuffer(eyes), pt, light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
            }
        });
    }

    @Override
    public boolean shouldRender(KotmPropEntity e, Frustum f, double x, double y, double z) {
        return !e.model().isEmpty();
    }

    /** Props drawn see-through (water): translucent, at this alpha. */
    private static final java.util.Map<String, Integer> SEE_THROUGH = java.util.Map.of("tide_wall", 170);

    @Override
    public RenderType getRenderType(KotmPropEntity e, ResourceLocation texture, MultiBufferSource buffers, float pt) {
        return SEE_THROUGH.containsKey(e.model()) ? RenderType.entityTranslucent(texture) : RenderType.entityCutoutNoCull(texture);
    }

    @Override
    public software.bernie.geckolib.core.object.Color getRenderColor(KotmPropEntity e, float pt, int light) {
        Integer a = SEE_THROUGH.get(e.model());
        return a == null ? super.getRenderColor(e, pt, light) : software.bernie.geckolib.core.object.Color.ofRGBA(255, 255, 255, a);
    }

    @Override
    protected void applyRotations(KotmPropEntity e, PoseStack pose, float age, float yaw, float pt) {
        pose.mulPose(Axis.YP.rotationDegrees(180F + Mth.rotLerp(pt, e.yRotO, e.getYRot())));     // the models' nose is north (-z): the half turn points it down its flight
        pose.mulPose(Axis.XP.rotationDegrees(Mth.lerp(pt, e.xRotO, e.getXRot())));
    }

    @Override
    public void preRender(PoseStack pose, KotmPropEntity e, BakedGeoModel model, MultiBufferSource buffers, VertexConsumer buffer, boolean isReRender, float pt, int light, int overlay, float r, float g, float b, float a) {
        this.scaleHeight = e.scale();
        this.scaleWidth = e.scale();
        super.preRender(pose, e, model, buffers, buffer, isReRender, pt, light, overlay, r, g, b, a);
    }
}
