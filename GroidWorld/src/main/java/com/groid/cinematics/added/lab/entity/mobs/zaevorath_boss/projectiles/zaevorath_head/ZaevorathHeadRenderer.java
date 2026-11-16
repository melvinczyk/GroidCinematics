/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.blaze3d.vertex.VertexConsumer
 *  com.mojang.math.Axis
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.world.entity.Entity
 *  org.joml.Vector3d
 *  software.bernie.geckolib.cache.object.BakedGeoModel
 *  software.bernie.geckolib.model.GeoModel
 *  software.bernie.geckolib.renderer.GeoEntityRenderer
 *  software.bernie.geckolib.renderer.GeoRenderer
 */
package com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.zaevorath_head;

import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.zaevorath_head.ZaevorathHeadEmissiveLayer;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.zaevorath_head.ZaevorathHeadEntity;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.zaevorath_head.ZaevorathHeadModel;
import com.groid.cinematics.added.lab.LabParticles;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.entity.Entity;
import org.joml.Vector3d;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.GeoRenderer;

public class ZaevorathHeadRenderer
extends GeoEntityRenderer<ZaevorathHeadEntity> {
    private int currentTick = -1;

    public ZaevorathHeadRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, (GeoModel)new ZaevorathHeadModel());
        this.addRenderLayer(new ZaevorathHeadEmissiveLayer((GeoRenderer<ZaevorathHeadEntity>)this));
        this.shadowRadius = 0.0f;
    }

    public void render(ZaevorathHeadEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        poseStack.pushPose();
        float scale = 1.0f;
        poseStack.scale(scale, scale, scale);
        poseStack.mulPose(Axis.YP.rotationDegrees(-entityYaw));
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
        poseStack.popPose();
    }

    public void renderFinal(PoseStack poseStack, ZaevorathHeadEntity animatable, BakedGeoModel model, MultiBufferSource bufferSource, VertexConsumer buffer, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        if (this.currentTick < 0 || this.currentTick != animatable.tickCount) {
            this.currentTick = animatable.tickCount;
            this.spawnSalivaParticles(animatable);
        }
        super.renderFinal(poseStack, animatable, model, bufferSource, buffer, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
    }

    private void spawnSalivaParticles(ZaevorathHeadEntity animatable) {
        if (animatable.getRandom().nextInt(2) > 0) {
            return;
        }
        for (int i = 0; i < 2; ++i) {
            float roll = animatable.getRandom().nextFloat();
            int emitterIndex = roll < 0.3f ? 5 : (roll < 0.6f ? 6 : (roll < 0.75f ? 1 : (roll < 0.9f ? 2 : (roll < 0.95f ? 3 : 4))));
            String boneName = "saliva_emitter" + emitterIndex;
            this.model.getBone(boneName).ifPresent(emitterBone -> {
                Vector3d emitterPos = emitterBone.getWorldPosition();
                int element = animatable.getElement();
                double offsetX = (animatable.getRandom().nextDouble() - 0.5) * 0.1;
                double offsetZ = (animatable.getRandom().nextDouble() - 0.5) * 0.1;
                switch (element) {
                    case 1: {
                        animatable.getCommandSenderWorld().addParticle((ParticleOptions)LabParticles.LAVA_DROP_ENERGY_PARTICLE.get(), emitterPos.x() + offsetX, emitterPos.y(), emitterPos.z() + offsetZ, 0.0, 0.0, 0.0);
                        break;
                    }
                    case 0: {
                        animatable.getCommandSenderWorld().addParticle((ParticleOptions)LabParticles.ACID_DROP_ENERGY_PARTICLE.get(), emitterPos.x() + offsetX, emitterPos.y(), emitterPos.z() + offsetZ, 0.0, 0.0, 0.0);
                        break;
                    }
                    case 2: {
                        animatable.getCommandSenderWorld().addParticle((ParticleOptions)LabParticles.WATER_DROP_ENERGY_PARTICLE.get(), emitterPos.x() + offsetX, emitterPos.y(), emitterPos.z() + offsetZ, 0.0, 0.0, 0.0);
                    }
                }
            });
        }
    }
}

