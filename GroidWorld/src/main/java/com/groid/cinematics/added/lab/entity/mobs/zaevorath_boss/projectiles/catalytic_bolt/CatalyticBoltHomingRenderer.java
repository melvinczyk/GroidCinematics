/*
 * Decompiled with CFR 0.1.1 (FabricMC 57d88659).
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.vertex.PoseStack
 *  com.mojang.math.Axis
 *  net.minecraft.client.renderer.MultiBufferSource
 *  net.minecraft.client.renderer.RenderType
 *  net.minecraft.client.renderer.entity.EntityRendererProvider$Context
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.phys.Vec3
 *  software.bernie.geckolib.model.GeoModel
 *  software.bernie.geckolib.renderer.GeoEntityRenderer
 */
package com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.catalytic_bolt;

import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.catalytic_bolt.CatalyticBoltHomingEntity;
import com.groid.cinematics.added.lab.entity.mobs.zaevorath_boss.projectiles.catalytic_bolt.CatalyticBoltHomingModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class CatalyticBoltHomingRenderer
extends GeoEntityRenderer<CatalyticBoltHomingEntity> {
    public CatalyticBoltHomingRenderer(EntityRendererProvider.Context renderManager) {
        super(renderManager, (GeoModel)new CatalyticBoltHomingModel());
    }

    public RenderType getRenderType(CatalyticBoltHomingEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
        return RenderType.eyes((ResourceLocation)texture);
    }

    public void render(CatalyticBoltHomingEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        poseStack.pushPose();
        float scale = 1.5f;
        poseStack.scale(scale, scale, scale);
        Vec3 motion = entity.getDeltaMovement();
        double horizontalDistance = Math.sqrt(motion.x * motion.x + motion.z * motion.z);
        float yaw = (float)(Mth.atan2((double)motion.x, (double)motion.z) * 57.29577951308232);
        float pitch = (float)(Mth.atan2((double)motion.y, (double)horizontalDistance) * 57.29577951308232);
        poseStack.mulPose(Axis.YP.rotationDegrees(yaw));
        poseStack.mulPose(Axis.XP.rotationDegrees(-pitch));
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
        poseStack.popPose();
    }
}

