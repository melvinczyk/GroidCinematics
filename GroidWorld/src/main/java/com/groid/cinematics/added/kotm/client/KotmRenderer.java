package com.groid.cinematics.added.kotm.client;

import com.groid.cinematics.added.kotm.KotmBeast;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

/** GROID: a ported KOTM renderer: the original's scale and shadow, and its {@code _e} glow texture as an eyes layer if it has one. */
public class KotmRenderer<T extends KotmBeast> extends GeoEntityRenderer<T> {
    private final float scale;

    public KotmRenderer(EntityRendererProvider.Context ctx, GeoModel<T> model, float scale, float shadow, ResourceLocation glow) {
        super(ctx, model);
        this.scale = scale;
        this.shadowRadius = shadow;
        addRenderLayer(new com.groid.cinematics.added.beast.HuntWounds<>(this));   // GROID: where a calamity is hurt (only the beasts with a Hunt profile show any)
        if (glow != null) {
            addRenderLayer(new GeoRenderLayer<>(this) {
                @Override
                public void render(PoseStack pose, T animatable, BakedGeoModel baked, RenderType type, MultiBufferSource buffers, VertexConsumer buffer, float partialTick, int light, int overlay) {
                    RenderType eyes = RenderType.eyes(glow);
                    getRenderer().reRender(getDefaultBakedModel(animatable), pose, buffers, animatable, eyes, buffers.getBuffer(eyes), partialTick, light, OverlayTexture.NO_OVERLAY, 1, 1, 1, 1);
                }
            });
        }
    }

    @Override
    public RenderType getRenderType(T animatable, ResourceLocation texture, MultiBufferSource buffers, float partialTick) {
        return RenderType.entityTranslucent(texture);
    }

    @Override
    public void preRender(PoseStack pose, T animatable, BakedGeoModel model, MultiBufferSource buffers, VertexConsumer buffer, boolean isReRender, float partialTick, int light, int overlay, float red, float green, float blue, float alpha) {
        this.scaleHeight = scale;
        this.scaleWidth = scale;
        super.preRender(pose, animatable, model, buffers, buffer, isReRender, partialTick, light, overlay, red, green, blue, alpha);
    }

    @Override
    protected float getDeathMaxRotation(T animatable) {
        return 0;   // the deaths are animated, or the body just goes
    }
}
