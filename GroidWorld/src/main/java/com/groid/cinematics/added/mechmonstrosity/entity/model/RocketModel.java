/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceLocation
 *  software.bernie.geckolib.model.GeoModel
 */
package com.groid.cinematics.added.mechmonstrosity.entity.model;

import com.groid.cinematics.added.mechmonstrosity.entity.RocketEntity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class RocketModel
extends GeoModel<RocketEntity> {
    public ResourceLocation getAnimationResource(RocketEntity entity) {
        return new ResourceLocation("groidcinematics", "animations/mechmonstrosity/rocket.animation.json");
    }

    public ResourceLocation getModelResource(RocketEntity entity) {
        return new ResourceLocation("groidcinematics", "geo/mechmonstrosity/rocket.geo.json");
    }

    public ResourceLocation getTextureResource(RocketEntity entity) {
        return new ResourceLocation("groidcinematics", "textures/mechmonstrosity/entities/" + entity.getTexture() + ".png");
    }
}

