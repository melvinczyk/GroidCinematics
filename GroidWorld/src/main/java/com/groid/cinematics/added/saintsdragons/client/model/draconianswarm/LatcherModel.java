package com.groid.cinematics.added.saintsdragons.client.model.draconianswarm;

import com.groid.cinematics.added.saintsdragons.server.entity.draconianswarm.Latcher;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.core.state.BoneSnapshot;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class LatcherModel extends GeoModel<Latcher> {
    private static final ResourceLocation MODEL = new ResourceLocation("groidcinematics", "geo/saintsdragons/latcher.geo.json");
    private static final ResourceLocation TEXTURE = new ResourceLocation("groidcinematics", "textures/saintsdragons/latcher.png");
    private static final ResourceLocation ANIMATIONS = new ResourceLocation("groidcinematics", "animations/saintsdragons/latcher.animation.json");

    public ResourceLocation getModelResource(Latcher animatable) {
        return MODEL;
    }

    public ResourceLocation getTextureResource(Latcher animatable) {
        return TEXTURE;
    }

    public ResourceLocation getAnimationResource(Latcher animatable) {
        return ANIMATIONS;
    }

    public void setCustomAnimations(Latcher entity, long instanceId, AnimationState<Latcher> animationState) {
        super.setCustomAnimations(entity, instanceId, animationState);
        if (entity.isAlive()) {
            float partialTick = animationState.getPartialTick();
            float pitchRad = Mth.clamp(entity.getFlightPitchRadians(partialTick), -0.95F, 0.95F);
            float speed = Mth.clamp((float)entity.getDeltaMovement().length(), 0.0F, 0.7F);
            float dragYaw = Mth.clamp(entity.getTailDragYawRadians(partialTick), -0.95F, 0.95F);
            float swayYaw = Mth.sin(((float)entity.tickCount + partialTick) * 0.18F) * speed * 0.12F;
            EntityModelData modelData = (EntityModelData)animationState.getData(DataTickets.ENTITY_MODEL_DATA);
            this.applyFlightPitch(pitchRad);
            this.applyLook(modelData);
            this.applyTailDrag("secondrot", dragYaw * 0.85F + swayYaw);
            this.applyTailDrag("thirdrot", dragYaw * 1.25F + swayYaw * 1.25F);
            this.applyTailDrag("forthrot", dragYaw * 1.35F + swayYaw * 1.35F);
        }
    }

    private void applyFlightPitch(float pitchRad) {
        this.getBone("root").ifPresent((bone) -> {
            BoneSnapshot snapshot = bone.getInitialSnapshot();
            bone.setRotX(snapshot.getRotX() + pitchRad);
        });
    }

    private void applyLook(EntityModelData modelData) {
        if (modelData != null) {
            float lookPitchRad = Mth.clamp(modelData.headPitch() * ((float)Math.PI / 180F), -0.65F, 0.65F);
            float lookYawRad = Mth.clamp(modelData.netHeadYaw() * ((float)Math.PI / 180F), -0.85F, 0.85F);
            this.applyLookRotation("neck", lookPitchRad * 0.35F, lookYawRad * 0.4F);
            this.applyLookRotation("head", lookPitchRad * 0.65F, lookYawRad * 0.7F);
        }
    }

    private void applyLookRotation(String boneName, float pitchRad, float yawRad) {
        this.getBone(boneName).ifPresent((bone) -> {
            bone.setRotX(bone.getRotX() + pitchRad);
            bone.setRotY(bone.getRotY() + yawRad);
        });
    }

    private void applyTailDrag(String boneName, float yawRad) {
        this.getBone(boneName).ifPresent((bone) -> {
            BoneSnapshot snapshot = bone.getInitialSnapshot();
            bone.setRotY(snapshot.getRotY() + yawRad);
        });
    }
}
