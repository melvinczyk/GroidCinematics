package com.groid.cinematics.added.soulslike.melkor.client;

import com.groid.cinematics.added.soulslike.melkor.client.MelkorEffectFrames;
import com.groid.cinematics.added.soulslike.melkor.entity.MelkorFireWaveEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class MelkorFireWaveModel
extends GeoModel<MelkorFireWaveEntity> {
    private static final ResourceLocation MODEL = MelkorFireWaveModel.path("geo/effect/melkor_fire_wave.geo.json");
    private static final ResourceLocation ANIMATIONS = MelkorFireWaveModel.path("animations/effect/melkor_fire_wave.animation.json");

    private static ResourceLocation path(String p) {
        return com.groid.cinematics.added.soulslike.SoulsLikeBoot.res(p);
    }

    public ResourceLocation getModelResource(MelkorFireWaveEntity animatable) {
        return MODEL;
    }

    public ResourceLocation getTextureResource(MelkorFireWaveEntity animatable) {
        int frame = MelkorEffectFrames.frameAt(MelkorEffectFrames.WAVE, animatable.age());
        return MelkorFireWaveModel.path("textures/entity/melkor_fire_wave/" + (frame < 0 ? 1 : frame) + ".png");
    }

    public ResourceLocation getAnimationResource(MelkorFireWaveEntity animatable) {
        return ANIMATIONS;
    }
}

