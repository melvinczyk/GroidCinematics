package com.groid.cinematics.added.soulslike.melkor.client;

import com.groid.cinematics.added.soulslike.melkor.entity.MelkorEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class MelkorModel
extends GeoModel<MelkorEntity> {
    private static final ResourceLocation MODEL = MelkorModel.path("geo/melkor.geo.json");
    private static final ResourceLocation ANIMATIONS = MelkorModel.path("animations/melkor.animation.json");
    private static final ResourceLocation DEFAULT = MelkorModel.path("textures/entity/melkor.png");
    private static final ResourceLocation SPINNING = MelkorModel.path("textures/entity/melkor_spinning.png");

    private static ResourceLocation path(String path) {
        return com.groid.cinematics.added.soulslike.SoulsLikeBoot.res(path);
    }

    public ResourceLocation getModelResource(MelkorEntity animatable) {
        return MODEL;
    }

    public ResourceLocation getTextureResource(MelkorEntity animatable) {
        return animatable.isSpinningVisible() ? SPINNING : DEFAULT;
    }

    public ResourceLocation getAnimationResource(MelkorEntity animatable) {
        return ANIMATIONS;
    }
}

