package com.groid.cinematics.openhand.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.openhand.paimon.Paimon;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.core.object.Color;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

/** Paimon: the True one at full size and colour; an Echo smaller, greyed and a little see-through, as ash holding his shape. */
public final class PaimonRenderer extends GeoEntityRenderer<Paimon> {
    public PaimonRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new DefaultedEntityGeoModel<>(GroidCinematics.id("hand/paimon"), true));
        addRenderLayer(new AutoGlowingGeoLayer<>(this));
        shadowRadius = 1.3F;
    }

    @Override
    public void preRender(PoseStack pose, Paimon p, BakedGeoModel model, MultiBufferSource buffers, VertexConsumer buffer, boolean reRender, float partialTick,
                          int light, int overlay, float r, float g, float b, float a) {
        float s = p.scale();
        if (!reRender) pose.scale(s, s, s);
        super.preRender(pose, p, model, buffers, buffer, reRender, partialTick, light, overlay, r, g, b, a);
    }

    @Override
    public Color getRenderColor(Paimon p, float partialTick, int light) {
        return p.isTrue() ? Color.WHITE : Color.ofRGBA(0.72F, 0.68F, 0.66F, 0.86F);
    }

    @Override
    public RenderType getRenderType(Paimon p, net.minecraft.resources.ResourceLocation texture, MultiBufferSource buffers, float partialTick) {
        return p.isTrue() ? super.getRenderType(p, texture, buffers, partialTick) : RenderType.entityTranslucent(texture);
    }

    @Override
    protected float getDeathMaxRotation(Paimon p) {
        return 0F;
    }
}
