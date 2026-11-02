package com.groid.cinematics.added.mechmonstrosity.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.groid.cinematics.added.mechmonstrosity.entity.MBA14Entity;
import com.groid.cinematics.added.mechmonstrosity.entity.layer.MBA14Layer;
import com.groid.cinematics.added.mechmonstrosity.entity.model.MBA14Model;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.GeoRenderer;

public class MBA14Renderer
extends GeoEntityRenderer<MBA14Entity> {
    public MBA14Renderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, (GeoModel)new MBA14Model());
        this.shadowRadius = 0.0f;
        this.addRenderLayer(new MBA14Layer((GeoRenderer<MBA14Entity>)this));
    }

    public RenderType getRenderType(MBA14Entity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityTranslucent((ResourceLocation)this.getTextureLocation(animatable));
    }

    public void preRender(PoseStack poseStack, MBA14Entity entity, BakedGeoModel model, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        this.scaleHeight = 1.1f;
        this.scaleWidth = 1.1f;
        super.preRender(poseStack, entity, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
    }

    protected float getDeathMaxRotation(MBA14Entity entityLivingBaseIn) {
        return 0.0f;
    }

    public boolean shouldRender(MBA14Entity entity, Frustum frustum, double x, double y, double z) {
        return true;
    }
}
