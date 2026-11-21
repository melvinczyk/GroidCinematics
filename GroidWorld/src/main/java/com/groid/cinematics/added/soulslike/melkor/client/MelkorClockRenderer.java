package com.groid.cinematics.added.soulslike.melkor.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.groid.cinematics.added.soulslike.melkor.client.MelkorClockGlowLayer;
import com.groid.cinematics.added.soulslike.melkor.client.MelkorClockModel;
import com.groid.cinematics.added.soulslike.melkor.entity.MelkorClockEntity;
import com.groid.cinematics.added.soulslike.melkor.entity.MelkorEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;
import software.bernie.geckolib.renderer.GeoRenderer;

public class MelkorClockRenderer
extends GeoEntityRenderer<MelkorClockEntity> {
    public MelkorClockRenderer(EntityRendererProvider.Context context) {
        super(context, (GeoModel)new MelkorClockModel());
        this.shadowRadius = 0.0f;
        this.addRenderLayer(new MelkorClockGlowLayer((GeoRenderer<MelkorClockEntity>)this));
    }

    public void render(MelkorClockEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        MelkorEntity boss = entity.owner();
        if (entity.isInvisible() || boss != null && boss.hiddenFromView()) {
            return;
        }
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }

    public void preRender(PoseStack poseStack, MelkorClockEntity animatable, BakedGeoModel model, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        if (!isReRender) {
            this.followBossThisFrame(poseStack, animatable, partialTick);
        }
        super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
    }

    private void followBossThisFrame(PoseStack poseStack, MelkorClockEntity clock, float partialTick) {
        MelkorEntity boss = clock.owner();
        if (boss == null) {
            poseStack.mulPose(Axis.YP.rotationDegrees(-Mth.rotLerp((float)partialTick, (float)clock.yRotO, (float)clock.getYRot())));
            return;
        }
        double[] off = clock.followOffset();
        float bossYaw = Mth.rotLerp((float)partialTick, (float)boss.yRotO, (float)boss.getYRot());
        double yawRad = Math.toRadians(bossYaw);
        double wantX = Mth.lerp((double)partialTick, (double)boss.xo, (double)boss.getX()) - Math.sin(yawRad) * off[1];
        double wantY = Mth.lerp((double)partialTick, (double)boss.yo, (double)boss.getY()) + off[0];
        double wantZ = Mth.lerp((double)partialTick, (double)boss.zo, (double)boss.getZ()) + Math.cos(yawRad) * off[1];
        double haveX = Mth.lerp((double)partialTick, (double)clock.xo, (double)clock.getX());
        double haveY = Mth.lerp((double)partialTick, (double)clock.yo, (double)clock.getY());
        double haveZ = Mth.lerp((double)partialTick, (double)clock.zo, (double)clock.getZ());
        poseStack.translate(wantX - haveX, wantY - haveY, wantZ - haveZ);
        poseStack.mulPose(Axis.YP.rotationDegrees(-(bossYaw + (float)off[2])));
    }
}

