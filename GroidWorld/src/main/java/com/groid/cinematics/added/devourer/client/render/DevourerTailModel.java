package com.groid.cinematics.added.devourer.client.render;

import com.groid.cinematics.added.devourer.entity.segment.DevourerTailEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class DevourerTailModel
extends GeoModel<DevourerTailEntity> {
    public ResourceLocation getModelResource(DevourerTailEntity animatable) {
        return animatable.getGeoModelResource();
    }

    public ResourceLocation getTextureResource(DevourerTailEntity animatable) {
        return animatable.getGeoTextureResource();
    }

    public ResourceLocation getAnimationResource(DevourerTailEntity animatable) {
        return animatable.getGeoAnimationResource();
    }
}

