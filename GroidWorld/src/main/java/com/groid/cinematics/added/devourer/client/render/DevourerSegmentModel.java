package com.groid.cinematics.added.devourer.client.render;

import com.groid.cinematics.added.devourer.entity.segment.DevourerSegmentEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class DevourerSegmentModel
extends GeoModel<DevourerSegmentEntity> {
    public ResourceLocation getModelResource(DevourerSegmentEntity animatable) {
        return animatable.getGeoModelResource();
    }

    public ResourceLocation getTextureResource(DevourerSegmentEntity animatable) {
        return animatable.getGeoTextureResource();
    }

    public ResourceLocation getAnimationResource(DevourerSegmentEntity animatable) {
        return animatable.getGeoAnimationResource();
    }
}

