/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.client.renderer.texture.OverlayTexture
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.SimpleParticleType
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.entity.Entity
 *  org.joml.Vector3d
 *  software.bernie.geckolib.cache.object.BakedGeoModel
 *  software.bernie.geckolib.core.animatable.GeoAnimatable
 *  software.bernie.geckolib.model.GeoModel
 *  software.bernie.geckolib.renderer.GeoEntityRenderer
 *  software.bernie.geckolib.renderer.layer.GeoRenderLayer
 */
package com.groid.cinematics.added.lab.entity.mobs.confluct;

import com.groid.cinematics.added.lab.entity.mobs.confluct.ConfluctAcidEntity;
import com.groid.cinematics.added.lab.entity.mobs.confluct.ConfluctAcidModel;
import com.groid.cinematics.added.lab.LabParticles;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import org.joml.Vector3d;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.layer.GeoRenderLayer;

public class ConfluctAcidRenderer
extends GeoEntityRenderer<ConfluctAcidEntity> {
    public ConfluctAcidRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, (GeoModel)new ConfluctAcidModel());
        this.addRenderLayer(new ConfluctAcidEmissiveLayer(this));
        this.shadowRadius = 0.5f;
    }

    public void render(ConfluctAcidEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        float scale = 1.2f;
        poseStack.pushPose();
        poseStack.scale(scale, scale, scale);
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
        poseStack.popPose();
    }

    protected float getDeathMaxRotation(ConfluctAcidEntity animatable) {
        return 0.0f;
    }

    public void renderFinal(PoseStack poseStack, ConfluctAcidEntity animatable, BakedGeoModel model, MultiBufferSource bufferSource, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        if (animatable.pendingDripBone != null) {
            this.spawnDripParticles(animatable, animatable.pendingDripBone);
            animatable.pendingDripBone = null;
        }
        super.renderFinal(poseStack, animatable, model, bufferSource, buffer, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
    }

    private void spawnDripParticles(ConfluctAcidEntity animatable, String boneName) {
        this.model.getBone(boneName).ifPresent(dripBone -> {
            Vector3d pos = dripBone.getWorldPosition();
            double offsetX = (animatable.getRandom().nextDouble() - 0.5) * 0.1;
            double offsetZ = (animatable.getRandom().nextDouble() - 0.5) * 0.1;
            SimpleParticleType particle = switch (animatable.getElement()) {
                default -> throw new IncompatibleClassChangeError();
                case FIRE -> (SimpleParticleType)LabParticles.LAVA_DROP_ENERGY_PARTICLE.get();
                case AQUA -> (SimpleParticleType)LabParticles.WATER_DROP_ENERGY_PARTICLE.get();
                case NATURE -> (SimpleParticleType)LabParticles.ACID_DROP_ENERGY_PARTICLE.get();
            };
            animatable.getCommandSenderWorld().addParticle((ParticleOptions)particle, pos.x() + offsetX, pos.y(), pos.z() + offsetZ, 0.0, 0.0, 0.0);
        });
    }

    private static class ConfluctAcidEmissiveLayer
    extends GeoRenderLayer<ConfluctAcidEntity> {
        private static final ResourceLocation LAYER_NATURE = ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"textures/entity/confluct/confluct_acid_layer.png");
        private static final ResourceLocation LAYER_FIRE = ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"textures/entity/confluct/confluct_fire_layer.png");
        private static final ResourceLocation LAYER_AQUA = ResourceLocation.fromNamespaceAndPath((String)"traveloptics", (String)"textures/entity/confluct/confluct_aqua_layer.png");

        public ConfluctAcidEmissiveLayer(GeoEntityRenderer<ConfluctAcidEntity> renderer) {
            super(renderer);
        }

        public void render(PoseStack poseStack, ConfluctAcidEntity animatable, BakedGeoModel bakedModel, RenderType renderType, MultiBufferSource bufferSource, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay) {
            ResourceLocation layerTex = switch (animatable.getElement()) {
                default -> throw new IncompatibleClassChangeError();
                case FIRE -> LAYER_FIRE;
                case AQUA -> LAYER_AQUA;
                case NATURE -> LAYER_NATURE;
            };
            RenderType glowType = RenderType.eyes((ResourceLocation)layerTex);
            this.getRenderer().reRender(this.getDefaultBakedModel(animatable), poseStack, bufferSource, animatable, glowType, bufferSource.getBuffer(glowType), partialTick, packedLight, OverlayTexture.NO_OVERLAY, 1.0f, 1.0f, 1.0f, 1.0f);
        }
    }
}

