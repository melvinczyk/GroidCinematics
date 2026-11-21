package com.groid.cinematics.added.saintsdragons.client.model.draconianswarm;

import com.groid.cinematics.added.saintsdragons.server.entity.draconianswarm.Winged;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.model.data.EntityModelData;

public class WingedModel extends GeoModel<Winged> {
    private static final ResourceLocation MODEL = new ResourceLocation("groidcinematics", "geo/saintsdragons/winged.geo.json");
    private static final ResourceLocation TEXTURE = new ResourceLocation("groidcinematics", "textures/saintsdragons/winged.png");
    private static final ResourceLocation ANIMATIONS = new ResourceLocation("groidcinematics", "animations/saintsdragons/winged.animation.json");

    public ResourceLocation getModelResource(Winged animatable) {
        return MODEL;
    }

    public ResourceLocation getTextureResource(Winged animatable) {
        return TEXTURE;
    }

    public ResourceLocation getAnimationResource(Winged animatable) {
        return ANIMATIONS;
    }

    public void setCustomAnimations(Winged entity, long instanceId, AnimationState<Winged> animationState) {
        super.setCustomAnimations(entity, instanceId, animationState);
        if (entity.isAlive()) {
            float pitch = Mth.clamp(entity.getFlightPitchRadians(animationState.getPartialTick()), -0.95F, 0.95F);
            this.getBone("root").ifPresent((bone) -> bone.setRotX(bone.getInitialSnapshot().getRotX() + pitch));
            EntityModelData modelData = (EntityModelData)animationState.getData(DataTickets.ENTITY_MODEL_DATA);
            if (modelData != null) {
                float lookPitch = Mth.clamp(modelData.headPitch() * ((float)Math.PI / 180F), -0.55F, 0.55F);
                float lookYaw = Mth.clamp(modelData.netHeadYaw() * ((float)Math.PI / 180F), -0.75F, 0.75F);
                this.getBone("head").ifPresent((bone) -> {
                    bone.setRotX(bone.getRotX() + lookPitch);
                    bone.setRotY(bone.getRotY() + lookYaw);
                });
            }

        }
    }
}
