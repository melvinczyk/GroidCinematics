package com.groid.cinematics.added.soulslike.melkor.client;

import com.groid.cinematics.added.soulslike.melkor.client.MelkorEffectFrames;
import com.groid.cinematics.added.soulslike.melkor.entity.MelkorFirePillarEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class MelkorFirePillarModel
extends GeoModel<MelkorFirePillarEntity> {
    private static final ResourceLocation MODEL = MelkorFirePillarModel.path("geo/effect/melkor_fire_pillar.geo.json");
    private static final ResourceLocation ANIMATIONS = MelkorFirePillarModel.path("animations/effect/melkor_fire_pillar.animation.json");
    private static final int BLANK_FRAME = 1;

    private static ResourceLocation path(String p) {
        return com.groid.cinematics.added.soulslike.SoulsLikeBoot.res(p);
    }

    public static ResourceLocation frameTexture(int frame) {
        return MelkorFirePillarModel.path("textures/entity/melkor_fire_pillar/" + (frame < 0 ? 1 : frame) + ".png");
    }

    public ResourceLocation getModelResource(MelkorFirePillarEntity animatable) {
        return MODEL;
    }

    public ResourceLocation getTextureResource(MelkorFirePillarEntity animatable) {
        return MelkorFirePillarModel.frameTexture(MelkorEffectFrames.frameAt(animatable.pillarFrames(), animatable.age()));
    }

    public ResourceLocation getAnimationResource(MelkorFirePillarEntity animatable) {
        return ANIMATIONS;
    }
}

