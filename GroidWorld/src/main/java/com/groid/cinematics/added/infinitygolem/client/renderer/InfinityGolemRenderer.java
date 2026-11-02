package com.groid.cinematics.added.infinitygolem.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.groid.cinematics.added.infinitygolem.entity.InfinityGolemEntity;
import com.groid.cinematics.added.infinitygolem.entity.layer.InfinityGolemLayer;
import com.groid.cinematics.added.infinitygolem.entity.model.InfinityGolemModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.GeoRenderer;

public class InfinityGolemRenderer
extends GeoEntityRenderer<InfinityGolemEntity> {
    int prevTick;

    public InfinityGolemRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, (GeoModel)new InfinityGolemModel());
        this.shadowRadius = 2.0f;
        this.addRenderLayer(new InfinityGolemLayer((GeoRenderer<InfinityGolemEntity>)this));
    }

    public void postRender(PoseStack poseStack, InfinityGolemEntity animatable, BakedGeoModel model, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        super.postRender(poseStack, animatable, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
        animatable.particlePos = ((GeoBone)model.getBone("core").get()).getWorldPosition();
        if (this.prevTick != animatable.tickCount) {
            ++animatable.count;
            if (animatable.count == 4) {
                animatable.getCommandSenderWorld().addParticle((ParticleOptions)ParticleTypes.LAVA, animatable.particlePos.x, animatable.particlePos.y, animatable.particlePos.z, 0.0, 0.0, 0.0);
                animatable.count = 0;
            }
        }
        this.prevTick = animatable.tickCount;
    }

    public RenderType getRenderType(InfinityGolemEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
        return RenderType.entityTranslucent((ResourceLocation)this.getTextureLocation(animatable));
    }

    public void preRender(PoseStack poseStack, InfinityGolemEntity entity, BakedGeoModel model, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        float scale;
        this.scaleHeight = scale = 1.0f;
        this.scaleWidth = scale;
        super.preRender(poseStack, entity, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
    }

    protected float getDeathMaxRotation(InfinityGolemEntity entityLivingBaseIn) {
        return 0.0f;
    }
}

