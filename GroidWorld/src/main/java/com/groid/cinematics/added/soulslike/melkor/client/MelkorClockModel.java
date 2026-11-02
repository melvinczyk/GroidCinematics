package com.groid.cinematics.added.soulslike.melkor.client;

import com.groid.cinematics.added.soulslike.melkor.entity.MelkorClockEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class MelkorClockModel
extends GeoModel<MelkorClockEntity> {
    private static final ResourceLocation MODEL = MelkorClockModel.path("geo/melkor_clock.geo.json");
    private static final ResourceLocation ANIMATIONS = MelkorClockModel.path("animations/melkor_clock.animation.json");
    private static final ResourceLocation IDLE = MelkorClockModel.path("textures/entity/melkor_clock.png");
    private static final ResourceLocation APPEARING = MelkorClockModel.path("textures/entity/melkor_clock_appearing.png");
    private static final ResourceLocation HIDDEN = MelkorClockModel.path("textures/entity/melkor_clock_invisible.png");

    private static ResourceLocation path(String path) {
        return com.groid.cinematics.added.soulslike.SoulsLikeBoot.res(path);
    }

    public ResourceLocation getModelResource(MelkorClockEntity animatable) {
        return MODEL;
    }

    public ResourceLocation getTextureResource(MelkorClockEntity animatable) {
        return switch (animatable.getVisual()) {
            case 1 -> APPEARING;
            case 2 -> HIDDEN;
            default -> IDLE;
        };
    }

    public ResourceLocation getAnimationResource(MelkorClockEntity animatable) {
        return ANIMATIONS;
    }
}

