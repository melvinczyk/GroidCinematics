package com.groid.cinematics.added.abyssal.client.model;

import com.groid.cinematics.added.abyssal.entity.custom.TideSourcerEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class TideSourcerModel
extends GeoModel<TideSourcerEntity> {
    public ResourceLocation getModelResource(TideSourcerEntity object) {
        return new ResourceLocation("groidcinematics", "geo/abyssal/abyssal_corrupter.geo.json");
    }

    public ResourceLocation getTextureResource(TideSourcerEntity object) {
        return new ResourceLocation("groidcinematics", "textures/abyssal/entity/abyssal_corrupter.png");
    }

    public ResourceLocation getAnimationResource(TideSourcerEntity object) {
        return new ResourceLocation("groidcinematics", "animations/abyssal/abyssal_corrupter.animation.json");
    }
}

