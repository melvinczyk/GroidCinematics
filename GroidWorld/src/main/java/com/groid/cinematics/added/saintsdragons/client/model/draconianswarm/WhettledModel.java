package com.groid.cinematics.added.saintsdragons.client.model.draconianswarm;

import com.groid.cinematics.added.saintsdragons.server.entity.draconianswarm.Whettled;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

public class WhettledModel extends GeoModel<Whettled> {
    private static final ResourceLocation MODEL = new ResourceLocation("groidcinematics", "geo/saintsdragons/whettled.geo.json");
    private static final ResourceLocation TEXTURE = new ResourceLocation("groidcinematics", "textures/saintsdragons/whettled.png");
    private static final ResourceLocation ANIMATIONS = new ResourceLocation("groidcinematics", "animations/saintsdragons/whettled.animation.json");

    public ResourceLocation getModelResource(Whettled animatable) {
        return MODEL;
    }

    public ResourceLocation getTextureResource(Whettled animatable) {
        return TEXTURE;
    }

    public ResourceLocation getAnimationResource(Whettled animatable) {
        return ANIMATIONS;
    }

    public void setCustomAnimations(Whettled entity, long instanceId, AnimationState<Whettled> animationState) {
        super.setCustomAnimations(entity, instanceId, animationState);
        if (entity.isAlive()) {
            float partialTick = animationState.getPartialTick();
            float pitch = Mth.clamp(entity.getFlightPitchRadians(partialTick), -0.95F, 0.95F);
            float drag = Mth.clamp(entity.getTailDragYawRadians(partialTick), -0.95F, 0.95F);
            this.getBone("root").ifPresent((bone) -> bone.setRotX(bone.getInitialSnapshot().getRotX() + pitch));
            this.applyTailDrag("tail1rot", drag * 0.7F);
            this.applyTailDrag("tail2rot", drag * 1.0F);
            this.applyTailDrag("tail3rot", drag * 1.3F);
        }
    }

    private void applyTailDrag(String boneName, float yaw) {
        this.getBone(boneName).ifPresent((bone) -> bone.setRotY(bone.getInitialSnapshot().getRotY() + yaw));
    }
}
