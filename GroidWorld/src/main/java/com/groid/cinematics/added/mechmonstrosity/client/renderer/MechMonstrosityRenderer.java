package com.groid.cinematics.added.mechmonstrosity.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.groid.cinematics.added.mechmonstrosity.entity.MechMonstrosityEntity;
import com.groid.cinematics.added.mechmonstrosity.entity.layer.MechMonstrosityLayer;
import com.groid.cinematics.added.mechmonstrosity.entity.model.MechMonstrosityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.GeoRenderer;

public class MechMonstrosityRenderer
extends GeoEntityRenderer<MechMonstrosityEntity> {
    public MechMonstrosityRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, (GeoModel)new MechMonstrosityModel());
        this.shadowRadius = 2.0f;
        this.addRenderLayer(new MechMonstrosityLayer((GeoRenderer<MechMonstrosityEntity>)this));
    }

    public RenderType getRenderType(MechMonstrosityEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityTranslucent((ResourceLocation)this.getTextureLocation(animatable));
    }

    public void preRender(PoseStack poseStack, MechMonstrosityEntity entity, BakedGeoModel model, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        this.scaleHeight = 2.1f;
        this.scaleWidth = 2.1f;
        super.preRender(poseStack, entity, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
    }

    protected float getDeathMaxRotation(MechMonstrosityEntity entityLivingBaseIn) {
        return 0.0f;
    }

    public boolean shouldRender(MechMonstrosityEntity entity, Frustum frustum, double x, double y, double z) {
        return true;
    }
}
