package com.groid.cinematics.added.devourer.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.groid.cinematics.added.devourer.DogConfig;
import com.groid.cinematics.added.devourer.client.render.DevourerSegmentModel;
import com.groid.cinematics.added.devourer.client.render.DogDeathEffects;
import com.groid.cinematics.added.devourer.client.render.Phase2TransitionEffects;
import com.groid.cinematics.added.devourer.entity.segment.DevourerSegmentEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.core.animatable.GeoAnimatable;
import software.bernie.geckolib.core.object.Color;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class DevourerSegmentRenderer
extends GeoEntityRenderer<DevourerSegmentEntity> {
    private static final int BURIED_PROBE = 2;
    private static final Vec3i[] BURIED_OFFSETS = new Vec3i[]{new Vec3i(0, 0, 0), new Vec3i(2, 0, 0), new Vec3i(-2, 0, 0), new Vec3i(0, 2, 0), new Vec3i(0, -2, 0), new Vec3i(0, 0, 2), new Vec3i(0, 0, -2)};
    private static final String[] SPIKE_BONES = new String[]{"right_spikes_1", "left_spikes_1"};
    private static final double SPIKE_LOD_DISTANCE = 72.0;

    public DevourerSegmentRenderer(EntityRendererProvider.Context context) {
        super(context, (GeoModel)new DevourerSegmentModel());
        this.withScale(4.0f);
        this.shadowRadius = 0.0f;
    }

    public void render(DevourerSegmentEntity entity, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        if (Phase2TransitionEffects.shouldHide(entity)) {
            return;
        }
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }

    public boolean shouldRender(DevourerSegmentEntity entity, Frustum frustum, double camX, double camY, double camZ) {
        if (!super.shouldRender(entity, frustum, camX, camY, camZ)) {
            return false;
        }
        return !DevourerSegmentRenderer.isBuried(entity, camX, camY, camZ);
    }

    private static boolean isBuried(DevourerSegmentEntity entity, double camX, double camY, double camZ) {
        if (!((Boolean)DogConfig.CLIENT.cullBuriedSegments.get()).booleanValue()) {
            return false;
        }
        Level level = entity.level();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        int bx = Mth.floor((double)entity.getX());
        int by = Mth.floor((double)entity.getY());
        int bz = Mth.floor((double)entity.getZ());
        if (Math.abs(camX - entity.getX()) < 4.0 && Math.abs(camY - entity.getY()) < 4.0 && Math.abs(camZ - entity.getZ()) < 4.0) {
            return false;
        }
        for (Vec3i offset : BURIED_OFFSETS) {
            pos.set(bx + offset.getX(), by + offset.getY(), bz + offset.getZ());
            if (level.getBlockState((BlockPos)pos).isSolidRender((BlockGetter)level, (BlockPos)pos)) continue;
            return false;
        }
        return true;
    }

    public void preRender(PoseStack poseStack, DevourerSegmentEntity animatable, BakedGeoModel model, MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender, float partialTick, int packedLight, int packedOverlay, float red, float green, float blue, float alpha) {
        boolean spikes = this.spikesVisible(animatable, partialTick);
        for (String name : SPIKE_BONES) {
            model.getBone(name).ifPresent(bone -> bone.setHidden(!spikes));
        }
        super.preRender(poseStack, animatable, model, bufferSource, buffer, isReRender, partialTick, packedLight, packedOverlay, red, green, blue, alpha);
    }

    private boolean spikesVisible(DevourerSegmentEntity animatable, float partialTick) {
        double dz;
        double dy;
        double limit = 72.0 * (Double)DogConfig.CLIENT.bodyDetailDistanceScale.get();
        if (limit <= 0.0) {
            return false;
        }
        Vec3 camera = this.entityRenderDispatcher.camera.getPosition();
        double dx = animatable.getX() - camera.x;
        return dx * dx + (dy = animatable.getY() - camera.y) * dy + (dz = animatable.getZ() - camera.z) * dz < limit * limit;
    }

    protected void applyRotations(DevourerSegmentEntity animatable, PoseStack poseStack, float ageInTicks, float rotationYaw, float partialTick) {
        float yaw = Mth.rotLerp((float)partialTick, (float)animatable.yRotO, (float)animatable.getYRot());
        super.applyRotations(animatable, poseStack, ageInTicks, yaw, partialTick);
        poseStack.mulPose(Axis.XP.rotationDegrees(-animatable.getViewXRot(partialTick)));
    }

    public RenderType getRenderType(DevourerSegmentEntity animatable, ResourceLocation texture, MultiBufferSource bufferSource, float partialTick) {
        if (DogDeathEffects.isDying()) {
            return RenderType.entityTranslucent((ResourceLocation)texture);
        }
        return super.getRenderType(animatable, texture, bufferSource, partialTick);
    }

    public Color getRenderColor(DevourerSegmentEntity animatable, float partialTick, int packedLight) {
        if (DogDeathEffects.isDying()) {
            return Color.ofRGBA((float)1.0f, (float)1.0f, (float)1.0f, (float)DogDeathEffects.bodyAlpha());
        }
        return super.getRenderColor(animatable, partialTick, packedLight);
    }

    public int getPackedOverlay(DevourerSegmentEntity animatable, float u) {
        if (animatable.getHurtFlashTicks() > 0) {
            return OverlayTexture.pack((int)OverlayTexture.u((float)u), (int)OverlayTexture.v((boolean)true));
        }
        return super.getPackedOverlay(animatable, u);
    }

    public boolean shouldShowName(DevourerSegmentEntity entity) {
        return false;
    }
}

