/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceLocation
 *  software.bernie.geckolib.model.GeoModel
 */
package com.groid.cinematics.added.mechmonstrosity.entity.model;

import com.groid.cinematics.added.mechmonstrosity.entity.MBA14Entity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class MBA14Model
extends GeoModel<MBA14Entity> {
    public ResourceLocation getAnimationResource(MBA14Entity entity) {
        return new ResourceLocation("groidcinematics", "animations/mechmonstrosity/mba14.animation.json");
    }

    public ResourceLocation getModelResource(MBA14Entity entity) {
        return new ResourceLocation("groidcinematics", "geo/mechmonstrosity/mba14.geo.json");
    }

    public ResourceLocation getTextureResource(MBA14Entity entity) {
        return new ResourceLocation("groidcinematics", "textures/mechmonstrosity/entities/" + entity.getTexture() + ".png");
    }
}

