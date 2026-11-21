package com.groid.cinematics.added.devourer.client.render;

import com.groid.cinematics.added.devourer.entity.boss.DevourerHeadEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class DevourerHeadModel
extends GeoModel<DevourerHeadEntity> {
    public ResourceLocation getModelResource(DevourerHeadEntity animatable) {
        return new ResourceLocation("groidcinematics", "geo/devourer/devourer_head.geo.json");
    }

    public ResourceLocation getTextureResource(DevourerHeadEntity animatable) {
        return new ResourceLocation("groidcinematics", "textures/devourer/entity/devourer_of_gods.png");
    }

    public ResourceLocation getAnimationResource(DevourerHeadEntity animatable) {
        return new ResourceLocation("groidcinematics", "animations/devourer/devourer_head.animation.json");
    }
}

