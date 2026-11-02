/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceLocation
 *  software.bernie.geckolib.model.GeoModel
 */
package com.groid.cinematics.added.mechmonstrosity.entity.model;

import com.groid.cinematics.added.mechmonstrosity.entity.MBA05Entity;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class MBA05Model
extends GeoModel<MBA05Entity> {
    public ResourceLocation getAnimationResource(MBA05Entity entity) {
        return new ResourceLocation("groidcinematics", "animations/mechmonstrosity/a05.animation.json");
    }

    public ResourceLocation getModelResource(MBA05Entity entity) {
        return new ResourceLocation("groidcinematics", "geo/mechmonstrosity/a05.geo.json");
    }

    public ResourceLocation getTextureResource(MBA05Entity entity) {
        return new ResourceLocation("groidcinematics", "textures/mechmonstrosity/entities/" + entity.getTexture() + ".png");
    }
}

