package com.groid.cinematics.openhand.client;

import com.groid.cinematics.GroidCinematics;
import com.groid.cinematics.openhand.calling.AltarStatue;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.model.DefaultedEntityGeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

/** An altar's statue of Azazel, at its synced scale. */
public final class AltarStatueRenderer extends GeoEntityRenderer<AltarStatue> {
    public AltarStatueRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new DefaultedEntityGeoModel<>(GroidCinematics.id("hand/statue")));
        shadowRadius = 0F;
    }

    @Override
    public void preRender(PoseStack pose, AltarStatue s, BakedGeoModel model, MultiBufferSource buffers, VertexConsumer buffer, boolean reRender, float partialTick,
                          int light, int overlay, float r, float g, float b, float a) {
        if (!reRender) pose.scale(s.scale(), s.scale(), s.scale());
        super.preRender(pose, s, model, buffers, buffer, reRender, partialTick, light, overlay, r, g, b, a);
    }
}
